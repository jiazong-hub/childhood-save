#!/usr/bin/env python3
"""将指定游戏源码打包为独立 .csgame，输出到工作区的 local 目录，不写入应用资源。"""
import json
import sys
import zipfile
from pathlib import Path

from base_credit import validate_base


def main() -> None:
    root = Path(__file__).resolve().parents[1]
    if len(sys.argv) != 2:
        sys.exit("usage: pack-game.py <game-id>")
    game_id = sys.argv[1]
    src = root / "games-src" / game_id
    if not src.is_dir():
        sys.exit(f"missing source dir: {src}")
    manifest_path = src / "manifest.json"
    if not manifest_path.is_file():
        sys.exit(f"missing manifest: {manifest_path}")
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if "base" not in manifest:
        sys.exit("manifest.json must explicitly contain base (empty string means no external base)")
    try:
        validate_base(manifest["base"])
    except ValueError as error:
        sys.exit(str(error))

    output_dir = root.parent / "local"
    out = output_dir / f"{game_id}.csgame"
    out.parent.mkdir(parents=True, exist_ok=True)

    files = sorted(p for p in src.rglob("*") if p.is_file())
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        for p in files:
            name = str(p.relative_to(src)).replace("\\", "/")
            info = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            z.writestr(info, p.read_bytes())
    print(f"packed {len(files)} files -> {out} ({out.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
