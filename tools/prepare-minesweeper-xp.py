#!/usr/bin/env python3
"""Validate and deterministically pack the local Minesweeper XP playtest candidate.

This script does not publish, copy to the remote catalog or alter any release artifacts.
Only the explicitly named local candidate under dist/ and its QA report are written.
"""
from __future__ import annotations

import hashlib
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORKSPACE = ROOT.parent
SRC = ROOT / "games-src" / "minesweeper-xp"
EXPECTED_VERSION = "1.0.0"
EXPECTED_CODE = 10000
OUT = ROOT / "dist" / f"minesweeper-xp-{EXPECTED_VERSION}.csgame"
REPORT = WORKSPACE / "local" / "minesweeper-xp-release-report.json"

ASSET_SHA256 = {
    "game/assets/sprites/tiles.png": "a6c9f195cec837fea46b7d7426538a258242b0462d4e80561ef67c47ac0cf9be",
    "game/assets/sprites/tiles-mono.png": "9bfbdbbc1a87294f57727894dc6b17eea1f5b0d890e9b67477b85e36aa67448f",
    "game/assets/sprites/digits.png": "2bde7d2352c1dbaaa4b4d106e53349327b537ddfee432481e23b661e7ab6c1d9",
    "game/assets/sprites/digits-mono.png": "c1aa6ec15734a68021787d85c638e3f48c01edceb70e72358dfcd711c8ab5506",
    "game/assets/sprites/faces.png": "1bb76ec71454b1f3e3e057391b4f0afd39bb10ee890038cfb2a7e86ba3514dfe",
    "game/assets/sprites/faces-mono.png": "89951296567a6a29a950152567f91c7fc6b32e6d37ddc19e211bc4a7934a673f",
    "game/assets/sounds/tick.wav": "a8689af3b0f5bac05bbee73d90b855ddaee06d9146d1914c053cf4b9102a5bd2",
    "game/assets/sounds/win.wav": "2394cbf4a4f6a15b5662b1b87a1e3119e474597b407518b47741da193583ad45",
    "game/assets/sounds/lose.wav": "d492324891bbfd582a9d230f5720d1ea65bd06b69e10db5c44ddc7d6b172cc75",
}
REQUIRED = [
    "manifest.json", "cover.png", *ASSET_SHA256,
    "game/index.html", "game/styles.css", "game/app.js", "game/engine.js", "game/storage.js",
    "game/assets/help/zh-CN.json",
]


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def fail(errors: list[str]) -> None:
    print(json.dumps({"ok": False, "errors": errors}, ensure_ascii=False, indent=2))
    raise SystemExit(1)


def main() -> None:
    errors: list[str] = []
    manifest_path = SRC / "manifest.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if manifest.get("schemaVersion") != 1 or manifest.get("gameId") != "minesweeper-xp":
        errors.append("schemaVersion/gameId mismatch")
    if manifest.get("version") != EXPECTED_VERSION or manifest.get("versionCode") != EXPECTED_CODE:
        errors.append("expected formal release candidate version 1.0.0 / code10000")
    if manifest.get("runtime") != {"id": "web-js", "entry": "game/index.html", "lifecycle": "host-pause-v1"}:
        errors.append("runtime must be web-js with the validated host-pause-v1 capability")
    if manifest.get("hasSave") is not False or manifest.get("cover") != "cover.png":
        errors.append("hasSave/cover mismatch")
    if manifest.get("author") != "Robert Donner、Curt Johnson / Microsoft":
        errors.append("original authors must be credited")
    if manifest.get("platform") != "PC" or manifest.get("year") != 2001:
        errors.append("platform/year mismatch")
    if manifest.get("subtitle") != "WinMine · 数雷推理":
        errors.append("subtitle must follow the catalog keyword convention")
    en = manifest.get("locales", {}).get("en", {})
    if not isinstance(manifest.get("title", {}).get("zh-CN"), str) or not manifest["title"]["zh-CN"].strip():
        errors.append("missing zh title")
    if not isinstance(manifest.get("title", {}).get("en"), str) or not manifest["title"]["en"].strip():
        errors.append("missing en title")
    for key in ("subtitle", "description", "intro", "controls"):
        if not isinstance(manifest.get(key), str) or not manifest[key].strip():
            errors.append(f"missing zh field {key}")
        if not isinstance(en.get(key), str) or not en[key].strip():
            errors.append(f"missing en field {key}")
        if en.get(key) == manifest.get(key):
            errors.append(f"en field {key} must be a real translation")
    for key in ("highlights",):
        if not isinstance(manifest.get(key), list) or not 1 <= len(manifest[key]) <= 6:
            errors.append(f"{key} must be a nonempty short list")
        if not isinstance(en.get(key), list) or len(en[key]) != len(manifest.get(key, [])):
            errors.append("en highlights must translate each zh highlight")
    changelog = manifest.get("changelog", [])
    if not changelog or changelog[0].get("version") != EXPECTED_VERSION or changelog[0].get("versionCode") != EXPECTED_CODE:
        errors.append("first changelog entry must describe this candidate")
    for item in changelog:
        for lang in ("zh", "en"):
            if not isinstance(item.get("changes", {}).get(lang), list) or not item["changes"][lang]:
                errors.append(f"missing changelog {lang}")

    for name in REQUIRED:
        if not (SRC / name).is_file():
            errors.append(f"missing {name}")
    for name, wanted in ASSET_SHA256.items():
        path = SRC / name
        if path.is_file() and sha(path.read_bytes()) != wanted:
            errors.append(f"original asset hash changed: {name}")
    # Metadata-only original files must not accidentally be bundled.
    for path in SRC.rglob("*"):
        if path.is_file() and path.suffix.lower() in {".exe", ".dll", ".mui", ".chm", ".hlp", ".apk"}:
            errors.append(f"unexpected original executable/help binary in source tree: {path.relative_to(SRC)}")
    if errors:
        fail(errors)

    files = sorted(p for p in SRC.rglob("*") if p.is_file() and "__pycache__" not in p.parts)
    if len(files) > 100:
        errors.append("unexpectedly many files in source tree")
        fail(errors)
    entries = []
    for path in files:
        rel = path.relative_to(SRC).as_posix()
        if rel.startswith("."):
            errors.append(f"unexpected hidden file {rel}")
        data = path.read_bytes()
        entries.append({"name": rel, "bytes": len(data), "sha256": sha(data)})
    if errors:
        fail(errors)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for e in entries:
            zi = zipfile.ZipInfo(e["name"], (2026, 12, 20, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = 0o644 << 16
            z.writestr(zi, (SRC / e["name"]).read_bytes())
    data = OUT.read_bytes()
    # Prove the ZIP is readable, exact, duplicate-free and has its declared entry.
    with zipfile.ZipFile(OUT) as z:
        names = z.namelist()
        if names != sorted(names) or len(names) != len(set(names)):
            errors.append("non-sorted or duplicate ZIP entries")
        if z.read("manifest.json") != manifest_path.read_bytes():
            errors.append("manifest bytes differ inside ZIP")
        if "game/index.html" not in names or "cover.png" not in names:
            errors.append("ZIP is missing runtime entry or cover")
        if z.testzip() is not None:
            errors.append("ZIP CRC check failed")
    if errors:
        fail(errors)
    report = {
        "ok": True,
        "version": manifest["version"], "versionCode": manifest["versionCode"],
        "package": {"path": str(OUT), "bytes": len(data), "sha256": sha(data), "entries": len(entries)},
        "runtime": manifest["runtime"], "hasSave": manifest["hasSave"],
        "cover": {"bytes": (SRC / "cover.png").stat().st_size, "sha256": sha((SRC / "cover.png").read_bytes()), "source": "unretouched screenshot of an actual Expert win in this running game; no added text or artwork"},
        "assets": {e["name"]: {"bytes": e["bytes"], "sha256": e["sha256"]} for e in entries if e["name"].startswith("game/assets/")},
        "entries": entries,
        "errors": [],
    }
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({k: report[k] for k in ("ok", "version", "versionCode", "package", "runtime", "hasSave", "cover")}, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
