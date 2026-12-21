#!/usr/bin/env python3
"""Extract the original Windows XP Minesweeper artwork and sounds for local packaging.

Inputs remain outside the repository. Outputs go only to the git-ignored local
games-src/minesweeper-xp/game/assets/ directory. No EXE/DLL is put in the package.
Requires Pillow (already present in the project Python environment).
"""
from __future__ import annotations

import hashlib
import io
import json
import struct
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
WORKSPACE = ROOT.parent
EXE = WORKSPACE / "原始游戏数据" / "Minesweeper-Windows-XP" / "WINMINE.EXE"
ZH = WORKSPACE / "原始游戏数据" / "Minesweeper-Windows-XP-zh-CN"
OUT = ROOT / "games-src" / "minesweeper-xp" / "game" / "assets"
EXPECTED = {
    EXE: ("bcff89311d792f6428468e813ac6929a346a979f907071c302f418d128eaaf41", 119808),
    ZH / "winmine.exe.mui": ("94d10fab4d8e75031ea11bf17ff1ddfc8fe081fdf38dda547fe327d5d588aace", 4608),
    ZH / "winmine.chm": ("41e41c1effcb1df29f6af7c1961fd88f0c08e44fe5ea830829749bbdde3e1ee2", 15509),
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def resources(exe: bytes) -> dict[tuple[str, str], bytes]:
    pe = struct.unpack_from("<I", exe, 0x3C)[0]
    opt = pe + 24
    nsec = struct.unpack_from("<H", exe, pe + 6)[0]
    optsz = struct.unpack_from("<H", exe, pe + 20)[0]
    sections = []
    for i in range(nsec):
        off = opt + optsz + i * 40
        vsize, va, rsize, raw = struct.unpack_from("<IIII", exe, off + 8)
        sections.append((va, max(vsize, rsize), raw))

    def offset(rva: int) -> int:
        for va, size, raw in sections:
            if va <= rva < va + size:
                return raw + rva - va
        raise ValueError(hex(rva))

    rbase = struct.unpack_from("<II", exe, opt + 96 + 16)[0]

    def walk(rel: int, path: tuple[str, ...] = ()) -> list[tuple[tuple[str, ...], int, int]]:
        o = offset(rbase + rel)
        _, _, _, _, names, ids = struct.unpack_from("<IIHHHH", exe, o)
        result = []
        for j in range(names + ids):
            idn, ofs = struct.unpack_from("<II", exe, o + 16 + j * 8)
            ent = ofs & 0x7FFFFFFF
            if idn & 0x80000000:
                so = offset(rbase + (idn & 0x7FFFFFFF))
                n = struct.unpack_from("<H", exe, so)[0]
                label = exe[so + 2 : so + 2 + 2 * n].decode("utf-16le")
            else:
                label = str(idn)
            if ofs & 0x80000000:
                result += walk(ent, path + (label,))
            else:
                drva, dsize, _, _ = struct.unpack_from("<IIII", exe, offset(rbase + ent))
                result.append((path + (label,), drva, dsize))
        return result

    out = {}
    for path, drva, dsize in walk(0):
        if len(path) == 3:
            out[(path[0], path[1])] = exe[offset(drva) : offset(drva) + dsize]
    return out


def dib_png(dib: bytes) -> tuple[bytes, int, int, int]:
    hs, w, h, planes, bpp, compression, _, _, _, used, _ = struct.unpack_from("<IiiHHIIiiII", dib, 0)
    if compression != 0 or hs != 40 or h <= 0:
        raise ValueError("unsupported DIB")
    colors = ((1 << bpp) if used == 0 else used) if bpp <= 8 else 0
    palette = colors * 4
    bmp = b"BM" + struct.pack("<IHHI", 14 + len(dib), 0, 0, 14 + hs + palette) + dib
    im = Image.open(io.BytesIO(bmp)).convert("RGBA")
    # These RT_BITMAP resources are complete sprite strips (16 tiles, 12 digits,
    # 5 faces), not a colour bitmap plus a separate lower-half AND mask.
    real_height = h
    frame_sheet = im.crop((0, 0, w, real_height))
    buf = io.BytesIO()
    frame_sheet.save(buf, format="PNG", optimize=True)
    return buf.getvalue(), w, real_height, bpp


def main() -> None:
    errors = []
    for path, (wanted, size) in EXPECTED.items():
        if not path.is_file():
            errors.append(f"missing {path}")
            continue
        data = path.read_bytes()
        if len(data) != size or sha(data) != wanted:
            errors.append(f"hash/size mismatch: {path}")
    if errors:
        print(json.dumps({"ok": False, "errors": errors}, ensure_ascii=False, indent=2))
        raise SystemExit(1)

    res = resources(EXE.read_bytes())
    (OUT / "sprites").mkdir(parents=True, exist_ok=True)
    (OUT / "sounds").mkdir(parents=True, exist_ok=True)
    outputs = {}
    for rid, name in (("410", "tiles"), ("411", "tiles-mono"), ("420", "digits"), ("421", "digits-mono"), ("430", "faces"), ("431", "faces-mono")):
        png, w, real_h, bpp = dib_png(res[("2", rid)])
        (OUT / "sprites" / f"{name}.png").write_bytes(png)
        outputs[f"sprites/{name}.png"] = {"resource": rid, "width": w, "sourceHeight": real_h, "bpp": bpp, "sha256": sha(png)}
    for rid, name in (("432", "tick.wav"), ("433", "win.wav"), ("434", "lose.wav")):
        wav = res[("WAVE", rid)]
        if not wav.startswith(b"RIFF") or not wav.startswith(b"RIFF", 0):
            errors.append(f"resource {rid} is not WAV")
        (OUT / "sounds" / name).write_bytes(wav)
        outputs[f"sounds/{name}"] = {"resource": rid, "bytes": len(wav), "sha256": sha(wav)}
    if errors:
        print(json.dumps({"ok": False, "errors": errors}, ensure_ascii=False, indent=2))
        raise SystemExit(1)
    report = {
        "ok": True,
        "exe": {"bytes": EXE.stat().st_size, "sha256": sha(EXE.read_bytes())},
        "zhMui": {"bytes": (ZH / "winmine.exe.mui").stat().st_size, "sha256": sha((ZH / "winmine.exe.mui").read_bytes())},
        "zhHelp": {"bytes": (ZH / "winmine.chm").stat().st_size, "sha256": sha((ZH / "winmine.chm").read_bytes())},
        "outputs": outputs,
    }
    (WORKSPACE / "local").mkdir(exist_ok=True)
    (WORKSPACE / "local" / "minesweeper-xp-assets-report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
