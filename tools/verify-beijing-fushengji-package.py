#!/usr/bin/env python3
"""Read-only verification of the locally built Beijing Fushengji candidate."""
from __future__ import annotations

import hashlib
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORKSPACE = ROOT.parent
REF = WORKSPACE / ".toolchain" / "refs" / "beijing-fushengji"
PACKAGE = WORKSPACE / "local" / "beijing-fushengji-1.0.1.csgame"
REPORT = WORKSPACE / "local" / "beijing-fushengji-build-report.json"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> None:
    errors: list[str] = []
    with zipfile.ZipFile(PACKAGE) as z:
        bad = z.testzip()
        if bad:
            errors.append(f"ZIP CRC failed: {bad}")
        infos = z.infolist()
        names = [i.filename for i in infos]
        if len(names) != len(set(names)):
            errors.append("duplicate ZIP entries")
        if len(names) > 5000 or sum(i.file_size for i in infos) > 512 * 1024 * 1024:
            errors.append(".csgame limits exceeded")
        for name in names:
            if name.startswith("/") or "\\" in name or ".." in name.split("/"):
                errors.append(f"unsafe path {name}")
        if any(name.lower().endswith((".exe", ".dll", ".swf", ".mjs", ".apk", ".py")) for name in names):
            errors.append("forbidden/unintended runtime file type")
        manifest = json.loads(z.read("manifest.json").decode("utf-8"))
        expect = {
            "schemaVersion": 1,
            "gameId": "beijing-fushengji",
            "version": "1.0.1",
            "versionCode": 10001,
            "cover": "cover.png",
            "hasSave": False,
        }
        for key, value in expect.items():
            if manifest.get(key) != value:
                errors.append(f"manifest {key}: {manifest.get(key)!r} != {value!r}")
        expected_meta = {
            "subtitle": "小二黑进北京 · 40天",
            "platform": "PC",
            "year": 2001,
            "author": "郭祥昊",
        }
        for key, value in expected_meta.items():
            if manifest.get(key) != value:
                errors.append(f"manifest keyword metadata {key}: {manifest.get(key)!r} != {value!r}")
        game_changelog = manifest.get("changelog")
        if not isinstance(game_changelog, list) or not game_changelog or game_changelog[0].get("version") != "1.0.1" or game_changelog[0].get("versionCode") != 10001:
            errors.append("manifest changelog must lead with 1.0.1 / 10001")
        english = (manifest.get("locales") or {}).get("en") or {}
        for key in ("title", "subtitle", "description", "intro", "controls"):
            if not isinstance(english.get(key), str) or not english[key].strip():
                errors.append(f"manifest English locale missing {key}")
        en_highlights = english.get("highlights")
        if not isinstance(en_highlights, list) or len(en_highlights) < 3 or any(not isinstance(x, str) or not x.strip() for x in en_highlights):
            errors.append("manifest English locale highlights must be non-empty")
        newest = game_changelog[0] if isinstance(game_changelog, list) and game_changelog else {}
        if not all(isinstance(newest.get("changes", {}).get(lang), list) and newest["changes"][lang] for lang in ("zh", "en")):
            errors.append("newest manifest changelog must contain zh and en")
        keyword_line = f"{manifest.get('subtitle', '')} · {manifest.get('platform', '')} · {manifest.get('year', '')}"
        if not re.fullmatch(r"[^·，,/()（）]+(?: · [^·，,/()（）]+){3}", keyword_line):
            errors.append(f"keyword line does not follow four-part spaced-interpunct format: {keyword_line!r}")
        if manifest.get("runtime") != {"id": "web-js", "entry": "game/index.html"}:
            errors.append("runtime must be existing web-js / game/index.html")
        if manifest.get("display", {}).get("orientation") != "portrait":
            errors.append("display.orientation must be portrait")
        for required in ("game/index.html", "game/styles.css", "game/js/app.js", "game/js/rules.js",
                         "game/js/data.js", "game/js/archive.js", "game/js/app.js", "cover.png"):
            if required not in names:
                errors.append(f"missing {required}")
        if any(name.startswith("game/licenses/") for name in names):
            errors.append("authorization/license attachments must stay in local development docs, not game package")
        by_name = {i.filename: z.read(i) for i in infos}

        report = json.loads(REPORT.read_text(encoding="utf-8"))
        cover_data = by_name["cover.png"]
        original_pc_screenshot_sha256 = "a3dc1ec5f8652425d60418821456f3f045b34404644256c3d1a3d92e5f16c67c"
        if cover_data == by_name["game/assets/archive/images/cover.png"]:
            errors.append("launcher cover regressed to the blue archive draft")
        if sha(cover_data) != original_pc_screenshot_sha256:
            errors.append("launcher cover must be the user-provided original PC v1.2.2 screenshot")
        if report.get("cover", {}).get("sha256") != sha(cover_data):
            errors.append("launcher cover differs from the original PC screenshot recorded in build report")
        forbidden_runtime_text = ("授权仍需", "未获授权", "已获授权", "再分发授权", "许可范围待确认", "本地候选", "授权待确认")
        for name in ("manifest.json", "game/index.html", "game/js/app.js", "game/js/archive.js"):
            text = by_name[name].decode("utf-8")
            for phrase in forbidden_runtime_text:
                if phrase in text:
                    errors.append(f"authorization/internal-status wording {phrase!r} remains in package file {name}")
        actual_bytes = PACKAGE.stat().st_size
        actual_sha = sha(PACKAGE.read_bytes())
        if report["package"]["bytes"] != actual_bytes or report["package"]["sha256"] != actual_sha:
            errors.append("build report bytes/SHA-256 does not match final package")
        if report["package"]["entries"] != len(names):
            errors.append("build report entry count does not match archive")
        for entry in report["runtimeAudio"]:
            src = REF / "sound" / entry["source"]
            data = by_name.get("game/assets/audio/" + entry["file"])
            if data is None or sha(data) != sha(src.read_bytes()):
                errors.append(f"runtime WAV differs from original: {entry['file']}")
        for entry in report["archiveAudio"]:
            name = entry["file"].split("/", 1)[1]
            candidates = [REF / "sound" / name, REF / "Product" / "sound" / name]
            src = next((p for p in candidates if p.is_file()), None)
            data = by_name.get("game/assets/audio/" + entry["file"])
            if src is None or data is None or sha(data) != sha(src.read_bytes()):
                errors.append(f"archive WAV differs from original: {entry['file']}")
        images = [n for n in names if n.startswith("game/assets/images/") and n.endswith(".png")]
        archive_images = [n for n in names if n.startswith("game/assets/archive/images/")]
        if len(images) != 20:
            errors.append(f"expected 20 runtime image resources, got {len(images)}")
        if len(archive_images) != 13:
            errors.append(f"expected 13 archive images, got {len(archive_images)}")
        for doc in ("game/assets/docs/help.html", "game/assets/docs/old-help-v1.1.html"):
            text = by_name[doc].decode("utf-8")
            if any(x in text.lower() for x in ("<script", "<iframe", "<object", "onerror=", "javascript:")):
                errors.append(f"unsanitized markup in {doc}")
            if "<a " in text.lower():
                errors.append(f"live link remained in {doc}")
        tips = json.loads(by_name["game/assets/docs/tips.json"].decode("utf-8"))
        if {k: len(v) for k, v in tips.items()} != {"root": 20, "product": 24, "release": 22}:
            errors.append("tips snapshots incomplete")
        ticker = by_name["game/assets/docs/ticker.txt"].decode("utf-8")
        if len(ticker) != 1808:
            errors.append(f"ticker decoded length {len(ticker)}")

    result = {
        "ok": not errors,
        "package": str(PACKAGE),
        "bytes": actual_bytes,
        "sha256": actual_sha,
        "entries": len(names),
        "runtimeWav": len(report["runtimeAudio"]),
        "archiveWav": len(report["archiveAudio"]),
        "runtimeImageResources": len(images),
        "archiveImages": len(archive_images),
        "coverSha256": sha(cover_data),
        "coverIsOriginalPcScreenshot": sha(cover_data) == original_pc_screenshot_sha256,
        "coverIsBlueArchiveDraft": cover_data == by_name["game/assets/archive/images/cover.png"],
        "keywordLine": keyword_line,
        "tips": {k: len(v) for k, v in tips.items()},
        "errors": errors,
    }
    print(json.dumps(result, ensure_ascii=False, indent=2))
    if errors:
        raise SystemExit(1)


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
