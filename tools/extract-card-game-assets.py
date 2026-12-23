#!/usr/bin/env python3
"""Extract original bitmap/WAVE resources from the user-supplied XP Solitaire and Spider files.

Reads only the locked original EXEs/DLL. Writes decoded PNG/WAV to git-ignored local sources.
The PE/RT_BITMAP decoder is local code; no third-party game implementation is used.
"""
from __future__ import annotations
import hashlib, io, json, struct, sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
WS = ROOT.parent
SRC = WS / "原始游戏数据" / "ms_solitaire_windows_xp" / "MS_Solitaire_Windows_XP"
QA = WS / "qa-card-games"
SOL = ROOT / "games-src" / "solitaire-xp" / "original"
SPD = ROOT / "games-src" / "spider-solitaire-xp" / "original"
HASHES = {
    "sol.exe": "a6fc95a5b288593c9559bd177ec43bf9b30d8a98cf19e82bf5a1ba5600857f04",
    "cards.dll": "0fb81e48d8b45e9995ae1e05fd28c1631dbbcdc71180904c1356bfa2c1ead506",
    "spider.exe": "d309a839843ccd8b9edef7a271a611eb7794f83a825b69a87cc259c9ede87288",
}
TYPES = {"1": "cursor", "2": "bitmap", "3": "icon", "4": "menu", "5": "dialog", "6": "string", "9": "accelerator", "10": "rcdata", "12": "group_cursor", "14": "group_icon", "16": "version", "24": "manifest"}


def sha(b: bytes) -> str: return hashlib.sha256(b).hexdigest()


def resources(exe: bytes):
    pe = struct.unpack_from("<I", exe, 0x3c)[0]
    nsec = struct.unpack_from("<H", exe, pe + 6)[0]
    optsize = struct.unpack_from("<H", exe, pe + 20)[0]
    sections = []
    for i in range(nsec):
        off = pe + 24 + optsize + i * 40
        vsize, va, rawsize, raw = struct.unpack_from("<IIII", exe, off + 8)
        sections.append((va, max(vsize, rawsize), raw))
    def offset(rva):
        for va, size, raw in sections:
            if va <= rva < va + size: return raw + rva - va
        raise ValueError(hex(rva))
    rbase = struct.unpack_from("<I", exe, pe + 24 + 96 + 16)[0]
    out = {}
    def walk(rel, path=()):
        o = offset(rbase + rel)
        _, _, _, _, names, ids = struct.unpack_from("<IIHHHH", exe, o)
        for j in range(names + ids):
            idn, ofs = struct.unpack_from("<II", exe, o + 16 + j * 8)
            ent = ofs & 0x7FFFFFFF
            if idn & 0x80000000:
                so = offset(rbase + (idn & 0x7FFFFFFF)); n = struct.unpack_from("<H", exe, so)[0]
                label = exe[so + 2:so + 2 + 2 * n].decode("utf-16le")
            else: label = str(idn)
            if ofs & 0x80000000: walk(ent, path + (label,))
            else:
                drva, dsize = struct.unpack_from("<II", exe, offset(rbase + ent))
                out[(path[0], path[1])] = (drva, dsize, exe[offset(drva):offset(drva)+dsize])
    walk(0)
    return out


def dib_png(dib: bytes):
    hs = struct.unpack_from("<I", dib, 0)[0]
    if hs == 12:
        # Windows 3.x BITMAPCOREHEADER: 16-bit dimensions, 3-byte RGB palette entries.
        _, w, h, planes, bpp = struct.unpack_from("<IHHHH", dib, 0)
        pal = ((1 << bpp) if bpp <= 8 else 0) * 3
        ah = h
    elif hs == 40:
        _, w, h, planes, bpp, comp, _, _, _, used, _ = struct.unpack_from("<IiiHHIIiiII", dib, 0)
        if w <= 0 or h == 0 or comp != 0: raise ValueError(f"unsupported DIB {w}x{h} comp={comp}")
        ah = abs(h)
        pal = (((1 << bpp) if used == 0 else used) * 4) if bpp <= 8 else 0
    else:
        raise ValueError(f"unsupported header {hs}")
    # The DIB includes its own palette. Pillow handles both BITMAPCOREHEADER and BITMAPINFOHEADER.
    bmp = b"BM" + struct.pack("<IHHI", 14 + len(dib), 0, 0, 14 + hs + pal) + dib
    im = Image.open(io.BytesIO(bmp)).convert("RGBA")
    b = io.BytesIO(); im.save(b, "PNG", optimize=True)
    return b.getvalue(), w, ah, bpp


def main():
    errors = []
    for name, wanted in HASHES.items():
        path = SRC / name
        if not path.is_file() or sha(path.read_bytes()) != wanted: errors.append(f"hash mismatch {name}")
    if errors:
        print(json.dumps({"ok": False, "errors": errors}, ensure_ascii=False)); raise SystemExit(1)
    report = {"originals": {}, "solitaire": {}, "spider": {}}
    for name in HASHES:
        p = SRC / name; report["originals"][name] = {"bytes": p.stat().st_size, "sha256": sha(p.read_bytes())}
    res = resources((SRC / "cards.dll").read_bytes())
    (SOL / "cards" / "bitmaps").mkdir(parents=True, exist_ok=True)
    for (typ, ident), (_, _, data) in sorted(res.items(), key=lambda kv: int(kv[0][1])):
        if typ != "2": continue
        try:
            png, w, h, bpp = dib_png(data)
            (SOL / "cards" / "bitmaps" / f"{int(ident):02d}.png").write_bytes(png)
            report["solitaire"][f"bitmap-{int(ident):02d}"] = {"width": w, "height": h, "bpp": bpp, "bytes": len(data)}
        except Exception as e: errors.append(f"cards.dll bitmap {ident}: {e}")
    res = resources((SRC / "spider.exe").read_bytes())
    (SPD / "bitmaps").mkdir(parents=True, exist_ok=True); (SPD / "sounds").mkdir(parents=True, exist_ok=True)
    for (typ, ident), (_, _, data) in sorted(res.items()):
        if typ == "2":
            try:
                png, w, h, bpp = dib_png(data)
                (SPD / "bitmaps" / f"{ident}.png").write_bytes(png)
                report["spider"][f"bitmap-{ident}"] = {"width": w, "height": h, "bpp": bpp, "bytes": len(data)}
            except Exception as e: errors.append(f"spider bitmap {ident}: {e}")
        elif typ == "WAVE":
            if not data.startswith(b"RIFF"): errors.append(f"spider wave {ident} is not RIFF")
            (SPD / "sounds" / f"{ident}.wav").write_bytes(data)
            report["spider"][f"wave-{ident}"] = {"bytes": len(data), "sha256": sha(data)}
    # Inventory menus/dialogs/strings only; interpretation is a separate, reviewed step.
    for name in ("sol.exe", "spider.exe"):
        r = resources((SRC / name).read_bytes()); inv = {}
        for (typ, ident), (_, size, _) in r.items():
            kind = TYPES.get(typ, typ); inv.setdefault(kind, []).append({"id": ident, "bytes": size})
        report["resources-" + name] = inv
    QA.mkdir(exist_ok=True)
    (QA / "original-assets-report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"ok": not errors, "errors": errors, "solBitmaps": sum(k.startswith("bitmap-") for k in report["solitaire"]), "spiderBitmaps": sum(k.startswith("bitmap-") for k in report["spider"]), "spiderWaves": sum(k.startswith("wave-") for k in report["spider"])}, ensure_ascii=False))
    if errors: raise SystemExit(1)


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"): sys.stdout.reconfigure(encoding="utf-8")
    main()
