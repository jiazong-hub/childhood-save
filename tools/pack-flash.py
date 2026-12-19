#!/usr/bin/env python3
"""把一个 SWF 打成 .csgame（仅本地使用，不把原版 SWF 提交到仓库）。

示例：
  python tools/pack-flash.py \
    --swf "E:/童年存档/local/snowcraft.swf" \
    --id snowcraft --title SnowCraft \
    --out "E:/童年存档/local/snowcraft.csgame"
"""
import argparse
import json
import pathlib
import shutil
import tempfile
import zipfile


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--swf", required=True, help="SWF 文件路径")
    parser.add_argument("--id", required=True, help="gameId（小写字母/数字/短横线）")
    parser.add_argument("--title", default=None, help="显示标题，默认用 gameId")
    parser.add_argument("--subtitle", default="", help="副标题，例如 打雪仗 · 3v3")
    parser.add_argument("--platform", default="Flash")
    parser.add_argument("--year", type=int, default=0)
    parser.add_argument("--author", default="")
    parser.add_argument("--controls", default="")
    parser.add_argument("--has-save", action="store_true", help="游戏内是否有存档")
    parser.add_argument("--cover", default=None, help="封面 PNG 路径，可选")
    parser.add_argument("--version", default="1.0.0")
    parser.add_argument("--version-code", type=int, default=10000)
    parser.add_argument("--orientation", default="landscape", choices=["landscape", "portrait", "any"])
    parser.add_argument("--aspect", default="4:3")
    parser.add_argument("--description", default="")
    parser.add_argument("--out", required=True, help="输出 .csgame 路径")
    args = parser.parse_args()

    swf = pathlib.Path(args.swf)
    if not swf.is_file():
        raise SystemExit(f"SWF 不存在: {swf}")
    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)

    manifest = {
        "schemaVersion": 1,
        "gameId": args.id,
        "version": args.version,
        "versionCode": args.version_code,
        "title": {"zh-CN": args.title or args.id, "en": args.title or args.id},
        "subtitle": args.subtitle,
        "platform": args.platform,
        "year": args.year,
        "author": args.author,
        "controls": args.controls,
        "hasSave": args.has_save,
        "runtime": {"id": "flash-ruffle", "entry": "game/movie.swf"},
        "display": {"orientation": args.orientation, "aspectRatio": args.aspect},
        "description": args.description,
    }
    cover = pathlib.Path(args.cover) if args.cover else None
    if cover is not None:
        if not cover.is_file():
            raise SystemExit(f"封面不存在: {cover}")
        manifest["cover"] = "cover.png"

    with tempfile.TemporaryDirectory() as tmp:
        root = pathlib.Path(tmp)
        (root / "game").mkdir()
        shutil.copyfile(swf, root / "game" / "movie.swf")
        if cover is not None:
            shutil.copyfile(cover, root / "cover.png")
        (root / "manifest.json").write_text(
            json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8"
        )
        with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
            for p in sorted(root.rglob("*")):
                if not p.is_file():
                    continue
                name = str(p.relative_to(root)).replace("\\", "/")
                info = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                z.writestr(info, p.read_bytes())

    print(f"已生成 {out} ({out.stat().st_size:,} 字节)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
