#!/usr/bin/env python3
"""Validate and pack the Gold Miner classic Flash release candidate.

The original SWF is copied byte-for-byte from the user-provided reference.
This script only writes a deterministic local staging artifact; it never publishes or edits catalogs.
"""
from __future__ import annotations

import hashlib
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "games-src" / "gold-miner"
WORKSPACE = ROOT.parent
OUT = ROOT / "dist" / "gold-miner-1.0.0.csgame"
REPORT = WORKSPACE / "local" / "gold-miner-release-report.json"
EXPECTED_SWF_SHA256 = "7671ca6de3fa447c797544c5199d8f59372e6e9b9cfa8b64eaffd55a403c0bc1"
EXPECTED_SWF_BYTES = 298764
EXPECTED_TOUCH = {
    "schemaVersion": 1,
    "tapKey": "ArrowDown",
    "swipeKeys": {"up": "ArrowUp", "left": "ArrowLeft", "right": "ArrowRight"},
    "playfield": {"x": 0, "y": 68, "width": 550, "height": 332},
    "sceneProbe": {"x": 5, "y": 22, "rgb": [255, 208, 52], "tolerance": 40},
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def fail(errors: list[str]) -> None:
    if errors:
        print(json.dumps({"ok": False, "errors": errors}, ensure_ascii=False, indent=2))
        raise SystemExit(1)


def main() -> None:
    manifest = json.loads((SRC / "manifest.json").read_text(encoding="utf-8"))
    errors: list[str] = []
    if manifest.get("gameId") != "gold-miner" or manifest.get("schemaVersion") != 1:
        errors.append("gameId/schemaVersion mismatch")
    if manifest.get("version") != "1.0.0" or manifest.get("versionCode") != 10000:
        errors.append("expected formal release candidate version 1.0.0 / 10000")
    if manifest.get("runtime") != {"id": "flash-ruffle", "entry": "game/gold-miner.swf"}:
        errors.append("runtime must be the unchanged original SWF via flash-ruffle")
    if manifest.get("display") != {"orientation": "landscape", "aspectRatio": "1.375:1"}:
        errors.append("display must preserve the 550x400 landscape aspect")
    if manifest.get("cover") != "cover.png" or manifest.get("hasSave") is not False:
        errors.append("cover/hasSave mismatch")
    if manifest.get("author") != "Dan Glover / GameRival" or manifest.get("platform") != "Flash" or manifest.get("year") != 2003:
        errors.append("original author/platform/year mismatch")
    if manifest.get("touch") != EXPECTED_TOUCH:
        errors.append("declarative touch config missing or differs from the validated Gold Miner values")
    touch = manifest.get("touch") if isinstance(manifest.get("touch"), dict) else {}
    area = touch.get("playfield") if isinstance(touch.get("playfield"), dict) else {}
    probe = touch.get("sceneProbe") if isinstance(touch.get("sceneProbe"), dict) else {}
    swipes = touch.get("swipeKeys") if isinstance(touch.get("swipeKeys"), dict) else {}
    if area.get("x", -1) < 0 or area.get("y", -1) < 0 or area.get("width", 0) <= 0 or area.get("height", 0) <= 0:
        errors.append("touch playfield must be a positive rectangle inside the 550x400 original stage")
    if area.get("x", 0) + area.get("width", 0) > 550 or area.get("y", 0) + area.get("height", 0) > 400:
        errors.append("touch playfield exceeds original stage")
    rgb = probe.get("rgb") if isinstance(probe.get("rgb"), list) else []
    if len(rgb) != 3 or any(not isinstance(c, int) or isinstance(c, bool) or not 0 <= c <= 255 for c in rgb):
        errors.append("touch sceneProbe.rgb must contain three 8-bit channels")
    if not isinstance(probe.get("tolerance"), int) or isinstance(probe.get("tolerance"), bool) or not 0 <= probe.get("tolerance", -1) <= 255:
        errors.append("touch sceneProbe.tolerance must be in 0..255")
    allowed_arrows = {"ArrowDown", "ArrowUp", "ArrowLeft", "ArrowRight"}
    arrow_values = [touch.get("tapKey")] + list(swipes.values())
    if any(k not in allowed_arrows for k in arrow_values) or "down" in swipes:
        errors.append("touch keys must use allowed arrow keys; downward swipe stays unmapped")

    title = manifest.get("title")
    if not isinstance(title, dict) or title.get("zh-CN") != "Gold Miner" or title.get("en") != "Gold Miner":
        errors.append("title map must include zh-CN and en original title")
    for key in ("subtitle", "description", "intro", "controls"):
        if not isinstance(manifest.get(key), str) or not manifest[key].strip():
            errors.append(f"Chinese base field missing: {key}")
    if manifest.get("locales", {}).get("zh-CN") is not None:
        errors.append("unexpected explicit zh-CN locale override; base fields plus title map are canonical")
    if not manifest.get("highlights") or any(not str(x).strip() for x in manifest["highlights"]):
        errors.append("Chinese highlights missing")
    han = re.compile(r"[\u3400-\u9fff]")
    english = (manifest.get("locales") or {}).get("en") or {}
    for key in ("title", "subtitle", "description", "intro", "controls"):
        value = english.get(key)
        if not isinstance(value, str) or not value.strip() or han.search(value):
            errors.append(f"English field missing or contains Han characters: {key}")
    en_highlights = english.get("highlights")
    if not isinstance(en_highlights, list) or len(en_highlights) < 3 or any(not isinstance(x, str) or not x.strip() or han.search(x) for x in en_highlights):
        errors.append("English highlights missing or invalid")
    if manifest.get("subtitle") != "黄金矿工 · 钩爪淘金":
        errors.append("unexpected Chinese keyword line")
    changelog = manifest.get("changelog") or []
    if not changelog or changelog[0].get("version") != manifest["version"] or changelog[0].get("versionCode") != manifest["versionCode"]:
        errors.append("newest changelog entry must match candidate version")
    for lang in ("zh", "en"):
        lines = ((changelog[0].get("changes") or {}).get(lang) or []) if changelog else []
        if not lines or any(not isinstance(x, str) or not x.strip() for x in lines):
            errors.append(f"newest changelog missing {lang}")
        if len(lines) > 2:
            errors.append(f"formal changelog should stay concise ({lang}: at most two highlights)")
        if any(re.search(r"\btest\b|测试候选|本地候选|test\.2", line, re.IGNORECASE) for line in lines):
            errors.append(f"formal changelog contains test-candidate wording ({lang})")

    swf = (SRC / "game" / "gold-miner.swf").read_bytes()
    if len(swf) != EXPECTED_SWF_BYTES or sha(swf) != EXPECTED_SWF_SHA256:
        errors.append("packaged SWF differs from the user-provided original")
    if swf[:3] != b"FWS" or swf[3] != 5:
        errors.append("original SWF header/version mismatch")
    expected_files = {"manifest.json", "cover.png", "game/gold-miner.swf"}
    actual_files = {p.relative_to(SRC).as_posix() for p in SRC.rglob("*") if p.is_file()}
    if actual_files != expected_files:
        errors.append(f"unexpected source files: {sorted(actual_files ^ expected_files)}")
    fail(errors)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name in sorted(expected_files):
            info = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            archive.writestr(info, (SRC / name).read_bytes())
    with zipfile.ZipFile(OUT) as archive:
        names = archive.namelist()
        if names != sorted(expected_files) or archive.testzip() is not None:
            raise SystemExit("written package failed integrity check")
        if archive.read("game/gold-miner.swf") != swf:
            raise SystemExit("written SWF differs from original")
        if json.loads(archive.read("manifest.json")) != manifest:
            raise SystemExit("written manifest mismatch")
    data = OUT.read_bytes()
    report = {
        "releaseCandidate": OUT.name,
        "published": False,
        "version": manifest["version"],
        "versionCode": manifest["versionCode"],
        "package": {"bytes": len(data), "sha256": sha(data), "entries": len(names)},
        "originalSwf": {"bytes": len(swf), "sha256": sha(swf), "untouched": True},
        "cover": {"bytes": (SRC / "cover.png").stat().st_size, "sha256": sha((SRC / "cover.png").read_bytes())},
        "touch": {
            "declaredByPackage": True,
            "schemaVersion": manifest["touch"]["schemaVersion"],
            "launcherGameSpecificValues": False,
        },
        "errors": [],
    }
    REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
