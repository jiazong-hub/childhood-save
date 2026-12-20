#!/usr/bin/env python3
"""Build the local Beijing Fushengji .csgame candidate from source + cleared local assets.

The original Windows assets stay in .toolchain/refs (local, not committed). Generated files go
to the ignored local/ directory. Nothing here pushes, signs, versions or publishes anything.
"""
from __future__ import annotations

import hashlib
import html
import json
import re
import shutil
import sys
import zipfile
from pathlib import Path

from lxml import html as lxml_html
from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
WORKSPACE = ROOT.parent
REF = WORKSPACE / ".toolchain" / "refs" / "beijing-fushengji"
SRC = ROOT / "games-src" / "beijing-fushengji"
LOCAL = WORKSPACE / "local"
STAGE = LOCAL / "beijing-fushengji-stage"
OUT = LOCAL / "beijing-fushengji-1.0.0.csgame"

RUNTIME_AUDIO = {
    "airport.wav", "breath.wav", "buy.wav", "death.wav", "dog.wav", "el.wav",
    "flee.wav", "harley.wav", "hit.wav", "kill.wav", "lan.wav", "level.wav",
    "money.wav", "opendoor.wav", "shutdoor.wav", "vomit.wav",
}

# Output name -> original file. Filenames are deployment names; pixels are not rewritten.
ACTIVE_IMAGES = {
    "news.png": "news.bmp",
    "riji.png": "riji.bmp",
    "email.png": "email.bmp",
    "logo.png": "res/logo.bmp",
    "subway.png": "res/subway.bmp",
    "ticker-dragbar.png": "res/TickerDragBar.bmp",
    "lightbulb.png": "res/litebulb.bmp",
    "money.png": "res/ico00001.ico",
    "hosp.png": "res/icon1.ico",
    "main.png": "res/DualListDemo.ico",
    "hand1.png": "res/32x32x256_Hand.ico",
    "hand2.png": "res/32x32x256_Lamp.ico",
    "house1.png": "res/hand3.ico",
    "hand3.png": "res/ico00003.ico",
    "hand4.png": "res/hand4.ico",
    "hand5.png": "res/hand5.ico",
    "hand6.png": "res/hand6.ico",
    "hand7.png": "res/hand7.ico",
    "hand8.png": "res/hand8.ico",
    "hand9.png": "res/hand9.ico",
}

# Unreferenced-but-original art is exposed only through the in-game archive. No gameplay uses it.
ARCHIVE_IMAGES = {
    "cover.png": "res/cover.bmp",
    "old-cover.png": "old-cover.bmp",
    "red-place.png": "res/RedPlace.bmp",
    "old-map.png": "res/bg.bmp",
    "legacy-background-old.png": "res/game-old.bmp",
    "legacy-background.png": "res/game-backg.bmp",
    "legacy-title-bitmap.png": "res/game1.bmp",
    "legacy-title-ok.png": "res/game-ok.bmp",
    "logo-jpeg.jpg": "res/logo.jpg",
    "ticker-texture.png": "res/tickerbkg2.bmp",
    "prompt-bulb.png": "res/ico00002.ico",
    "highscore-news.jpg": "HighScore/1.jpg",
    "backblue.png": "backblue.gif",
}

# Only present in the Product/sound build; not referenced by any source path.
EXTRA_ARCHIVE_AUDIO = {
    "Airport1.wav": "Product/sound/Airport1.wav",
    "Airport2.wav": "Product/sound/Airport2.wav",
    "el1.wav": "Product/sound/el1.wav",
}

EXPECTED_AUDIO = {
    # From SelectionDlg.cpp / direct PlaySound calls and the event tables.
    "airport.wav": "OnNetwork/OnAirport",
    "breath.wav": "random health event: 沙尘暴",
    "buy.wav": "confirmed purchase",
    "death.wav": "health event / death",
    "dog.wav": "random health event: 工商局追",
    "el.wav": "random health event: 电棍",
    "flee.wav": "random health event: 一群民工",
    "harley.wav": "random health event: 交通",
    "hit.wav": "random health event: 耳光",
    "kill.wav": "random health event / debt penalty",
    "lan.wav": "random health event: 高温",
    "level.wav": "random health event: 没北京户口",
    "money.wav": "confirmed sale",
    "opendoor.wav": "bank / hospital / post office entry",
    "shutdoor.wav": "moving to another station",
    "vomit.wav": "random health event: 臭河",
}

HELP_CSS = """\
html{background:#f7f1d8;color:#211e18}
body{max-width:720px;margin:0 auto;padding:14px 15px 28px;font:15px/1.85 \"Microsoft YaHei\",\"Noto Sans SC\",sans-serif;background:#f7f1d8 url(\"../archive/images/backblue.png\") repeat}
h1{font-size:22px;color:#113e48;border-bottom:3px double #27606a;padding-bottom:8px}
h2{font-size:18px;color:#123f49;margin-top:1.5em;border-left:5px solid #1c6b75;padding-left:8px}
b,strong{color:#163d46}
ul{padding-left:1.4em}
table{width:100%;border-collapse:collapse}
td,th{padding:5px 7px;border:1px solid #9f9883;vertical-align:top}
hr{border:0;border-top:1px solid #aaa38e;margin:1.3em 0}
li{margin:.15em 0}
"""


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def safe_reset_stage() -> None:
    resolved = STAGE.resolve()
    expected_parent = LOCAL.resolve()
    if resolved.parent != expected_parent or resolved.name != "beijing-fushengji-stage":
        raise RuntimeError(f"refusing to clean unexpected path {resolved}")
    if STAGE.exists():
        shutil.rmtree(STAGE)


def convert_image(src: Path, dst: Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    with Image.open(src) as im:
        if dst.suffix.lower() == ".jpg":
            dst.write_bytes(src.read_bytes())
            return
        if im.format == "ICO":
            im = im.convert("RGBA")
        elif im.mode not in ("RGB", "RGBA", "P", "L"):
            im = im.convert("RGBA")
        im.save(dst, format="PNG", optimize=True)


def sanitize_help(raw_html: bytes, title: str) -> str:
    doc = lxml_html.fromstring(raw_html.decode("gb18030", errors="replace"))
    for bad in doc.xpath("//script|//style|//iframe|//object|//embed|//link|//img"):
        bad.drop_tree()
    for anchor in doc.xpath("//a"):
        anchor.drop_tag()
    allowed = {
        "h1", "h2", "h3", "h4", "p", "ul", "ol", "li", "b", "strong", "i", "em",
        "br", "hr", "blockquote", "pre", "code", "table", "thead", "tbody", "tr", "td", "th",
    }
    body = doc.find("body")
    if body is None:
        raise ValueError("decoded help has no body")
    for element in list(body.iterdescendants()):
        tag = str(element.tag).lower() if isinstance(element.tag, str) else ""
        if tag not in allowed:
            element.drop_tag()
            continue
        attrs = {}
        if tag in ("td", "th"):
            for key in ("colspan", "rowspan"):
                val = element.get(key)
                if val and val.isdigit():
                    attrs[key] = val
        element.attrib.clear()
        element.attrib.update(attrs)
    body_html = lxml_html.tostring(body, encoding="unicode", method="html")
    return (
        "<!doctype html>\n<html lang=\"zh-CN\"><head><meta charset=\"utf-8\">"
        "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
        "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; style-src 'self'; img-src 'self'\">"
        f"<title>{html.escape(title)}</title><link rel=\"stylesheet\" href=\"help.css\">"
        "</head>" + body_html + "</html>\n"
    )


def main() -> None:
    needed = [REF / "README.txt", REF / "helpinfo", REF / "News.txt", REF / "Tips.txt"]
    for path in needed:
        if not path.is_file():
            raise FileNotFoundError(f"missing original reference: {path}")
    manifest = json.loads((SRC / "manifest.json").read_text(encoding="utf-8"))
    if manifest["gameId"] != "beijing-fushengji" or OUT.name != "beijing-fushengji-1.0.0.csgame":
        raise RuntimeError("candidate identity mismatch")
    if manifest.get("version") != "1.0.0" or manifest.get("versionCode") != 10000:
        raise RuntimeError("release version mismatch: expected 1.0.0 / 10000")

    LOCAL.mkdir(parents=True, exist_ok=True)
    safe_reset_stage()
    shutil.copytree(SRC, STAGE)
    game = STAGE / "game"
    report = {"candidate": OUT.name, "version": manifest["version"], "versionCode": manifest["versionCode"], "images": [], "runtimeAudio": [], "archiveAudio": [], "checks": []}

    for name, rel in ACTIVE_IMAGES.items():
        src = REF / rel
        dst = game / "assets" / "images" / name
        convert_image(src, dst)
        report["images"].append({"file": f"active/{name}", "source": rel, "bytes": dst.stat().st_size, "pngVisualDerivative": True})

    for name, rel in ARCHIVE_IMAGES.items():
        src = REF / rel
        dst = game / "assets" / "archive" / "images" / name
        convert_image(src, dst)
        report["images"].append({"file": f"archive/{name}", "source": rel, "bytes": dst.stat().st_size, "pngVisualDerivative": dst.suffix != ".jpg"})
    # 启动器封皮采用用户提供的原版 PC v1.2.2 实际界面截图（772×680 PNG），
    # 原样使用，不裁切、不换色、不叠字；原 res/cover.bmp 蓝灰稿仅留资料馆。
    cover_src = SRC / "cover.png"
    if not cover_src.is_file():
        raise FileNotFoundError(f"missing original PC screenshot cover: {cover_src}")
    shutil.copyfile(cover_src, STAGE / "cover.png")
    report["cover"] = {
        "file": "cover.png",
        "source": "games-src/beijing-fushengji/cover.png",
        "bytes": (STAGE / "cover.png").stat().st_size,
        "sha256": sha((STAGE / "cover.png").read_bytes()),
        "note": "用户提供的原版 PC v1.2.2 实际界面截图（772×680），原样使用；原蓝灰稿只在资料馆",
    }

    audio_dir = REF / "sound"
    originals = {p.name.lower(): p for p in audio_dir.iterdir() if p.suffix.lower() == ".wav"}
    active_bytes = 0
    archive_bytes = 0
    for lower, original in sorted(originals.items()):
        raw = original.read_bytes()
        if lower in RUNTIME_AUDIO:
            dst = game / "assets" / "audio" / "runtime" / lower
            dst.parent.mkdir(parents=True, exist_ok=True)
            dst.write_bytes(raw)
            if sha(dst.read_bytes()) != sha(raw):
                raise RuntimeError(f"audio bytes changed: {lower}")
            active_bytes += len(raw)
            report["runtimeAudio"].append({"file": f"runtime/{lower}", "source": original.name, "bytes": len(raw), "sha256": sha(raw), "trigger": EXPECTED_AUDIO[lower]})
        else:
            dst = game / "assets" / "audio" / "archive" / original.name
            dst.parent.mkdir(parents=True, exist_ok=True)
            dst.write_bytes(raw)
            if sha(dst.read_bytes()) != sha(raw):
                raise RuntimeError(f"archive audio bytes changed: {original.name}")
            archive_bytes += len(raw)
            report["archiveAudio"].append({"file": f"archive/{original.name}", "bytes": len(raw), "sha256": sha(raw)})
    if {r["file"].split("/", 1)[1] for r in report["runtimeAudio"]} != RUNTIME_AUDIO:
        raise RuntimeError("runtime audio set mismatch")
    for name, rel in EXTRA_ARCHIVE_AUDIO.items():
        src = REF / rel
        raw = src.read_bytes()
        dst = game / "assets" / "audio" / "archive" / name
        dst.write_bytes(raw)
        if sha(dst.read_bytes()) != sha(raw):
            raise RuntimeError(f"extra archive audio bytes changed: {name}")
        archive_bytes += len(raw)
        report["archiveAudio"].append({"file": f"archive/{name}", "bytes": len(raw), "sha256": sha(raw)})
    if len(report["archiveAudio"]) != 28:
        raise RuntimeError(f"expected 28 unreferenced WAVs, found {len(report['archiveAudio'])}")
    report["checks"].append({"activeWavCount": len(report["runtimeAudio"]), "activeWavBytes": active_bytes})
    report["checks"].append({"archiveWavCount": len(report["archiveAudio"]), "archiveWavBytes": archive_bytes})

    docs = game / "assets" / "docs"
    docs.mkdir(parents=True, exist_ok=True)
    help_bytes = bytes(b ^ 0x52 for b in (REF / "helpinfo").read_bytes())
    (docs / "help.html").write_text(sanitize_help(help_bytes, "北京浮生记 V1.2.2 文档"), encoding="utf-8", newline="\n")
    (docs / "old-help-v1.1.html").write_text(
        sanitize_help((REF / "res" / "html_source.html.htm").read_bytes(), "北京浮生记 v1.1 游戏简介（历史稿）"),
        encoding="utf-8", newline="\n",
    )
    (docs / "help.css").write_text(HELP_CSS, encoding="utf-8", newline="\n")
    ticker_text = bytes(b ^ 0x38 for b in (REF / "News.txt").read_bytes()).decode("gb18030")
    (docs / "ticker.txt").write_text(ticker_text, encoding="utf-8", newline="\n")
    tips = {}
    for key, rel in [("root", "Tips.txt"), ("product", "Product/Tips.txt"), ("release", "Release/Tips.txt")]:
        raw_tips = (REF / rel).read_bytes().decode("gb18030")
        rows = []
        for line in raw_tips.splitlines():
            fields = line.rstrip("\r").split("\t")
            while fields and fields[-1] == "":
                fields.pop()
            if fields and fields[0].strip():
                rows.append([f.strip() for f in fields])
        tips[key] = rows
    (docs / "tips.json").write_text(json.dumps(tips, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    report["docs"] = {"helpChars": len(re.findall(r"<[^>]+>|[^<]+", (docs / "help.html").read_text(encoding="utf-8"))), "tickerChars": len(ticker_text), "tips": {k: len(v) for k, v in tips.items()}}

    files = sorted(p for p in STAGE.rglob("*") if p.is_file())
    if len(files) > 5000 or sum(p.stat().st_size for p in files) > 512 * 1024 * 1024:
        raise RuntimeError("package exceeds .csgame v1 limits")
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for path in files:
            rel = path.relative_to(STAGE).as_posix()
            info = zipfile.ZipInfo(rel, date_time=(2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            z.writestr(info, path.read_bytes())
    report["package"] = {"bytes": OUT.stat().st_size, "sha256": hashlib.sha256(OUT.read_bytes()).hexdigest(), "entries": len(files)}
    (LOCAL / "beijing-fushengji-build-report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"staged {len(files)} files")
    print(f"active WAV {len(report['runtimeAudio'])} / {active_bytes} bytes; archive WAV {len(report['archiveAudio'])} / {archive_bytes} bytes")
    print(f"package {OUT} ({OUT.stat().st_size} bytes) sha256 {report['package']['sha256']}")


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
