#!/usr/bin/env python3
"""Build the local Road Rash 1.0.0 data package from a Road Rash native-port checkout.

The package contains data, metadata and button artwork only. The native engine,
SDL3 and libc++ are compiled into the launcher APK and are never read from .csgame.
Output goes to the workspace's local directory, not into the launcher repository.
"""
import argparse
import hashlib
import json
import sys
import zipfile
from pathlib import Path

from base_credit import validate_base

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_OUTPUT = ROOT.parent / "local" / "roadrash-1.0.0.csgame"
MAX_ENTRIES = 5000
MAX_UNCOMPRESSED = 1024 * 1024 * 1024

RUNTIME_ID = "native-roadrash-v1"
RUNTIME_ENTRY = "game/ROADRASH/ROADRASH.EXE"


def build_manifest() -> dict:
    return {
        "schemaVersion": 1,
        "gameId": "roadrash",
        "version": "1.0.0",
        "versionCode": 10000,
        "title": {"zh-CN": "暴力摩托", "en": "Road Rash"},
        "runtime": {"id": RUNTIME_ID, "entry": RUNTIME_ENTRY},
        "display": {"orientation": "landscape"},
        "hasSave": True,
        "author": "Electronic Arts",
        "platform": "PC",
        "year": 1996,
        "subtitle": "暴力摩托 · 摩托格斗竞速",
        "description": "由 Electronic Arts 发行、1996 年推出的 PC 版《暴力摩托》，把公路摩托车竞速与近身格斗结合在一起。玩家穿越五条公路赛道，在车流中与对手拳脚相向并甩开警察，用比赛奖金购买、升级摩托车。",
        "base": "arkits/road-rash",
        "giteeMirror": False,
        "intro": "《暴力摩托》（Road Rash）是 Electronic Arts 于 1994 年发行的一款动作竞速游戏，最初登陆 3DO 主机，1996 年由 Electronic Arts 推出 PC 版。游戏以美国公路上的非法摩托车竞速为背景，玩家扮演车手，一边争夺名次，一边与对手发生肢体冲突。\n\n游戏提供「Thrash」街机模式和「Big Game」职业生涯。玩家从八名车手中选择一位，在五条公路上参加共 25 场比赛：不仅要保持领先，还要在高速车流中出拳、踢腿、后击，摆脱对手和警察的纠缠。赢得的奖金可以购买性能更好的摩托车并升级部件，逐步晋级，最终赢得「Road Rash」冠军。",
        "highlights": [
            "在美国五条公路赛道上与车手们高速竞速，途中还要与对手拳脚相向、躲避警车追捕。",
            "Thrash 街机模式与 Big Game 职业生涯：赢取奖金，购买并升级更强的摩托车。",
            "针对触屏重新设计控制：左手掌控方向与油门刹车，右手出拳、踢腿和后击，并带有按压、锁定动画与震动反馈。",
            "原生 Android 版本保留原版画面、音乐与过场动画，横屏全屏即可开始游玩。",
        ],
        "controls": "左下方向盘：按住上方加速、下方刹车，按住左侧或右侧转向。在加速区域向上滑动可锁定油门，松开手指后仍保持加速；在加速区域向下滑动或按下刹车可解除锁定。右下角三个图标按键分别对应出拳、踢腿和后击。左上角 ESC 键打开游戏菜单，手机振动图标开关震动反馈；右上角暂停键暂停或恢复，回车键确认。菜单选项可直接点按。",
        "locales": {
            "en": {
                "title": "Road Rash",
                "subtitle": "Road Rash · Motorcycle combat racing",
                "description": "Published by Electronic Arts for PC in 1996, Road Rash blends highway motorcycle racing with hand-to-hand combat. Riders race across five courses, trading punches and kicks with rivals, evading the police and spending prize money on faster bikes.",
                "intro": "Road Rash is an action racing game released by Electronic Arts in 1994 for the 3DO, with a PC version published by Electronic Arts in 1996. Set against outlaw motorcycle racing on American highways, players race for position while trading blows with rival riders.\n\nThe game offers a Thrash arcade mode and a Big Game career. Pick one of eight riders and contest 25 races across five courses: hold the lead while throwing punches, kicks and backhands at rivals, then fight past opponents and the police. Prize money buys faster motorcycles and upgrades on the way to the Road Rash championship.",
                "highlights": [
                    "Race at speed on five American highways while trading punches and kicks with rivals and outrunning the police.",
                    "Thrash arcade mode and Big Game career: win prize money to buy and upgrade faster motorcycles.",
                    "Redesigned touch controls put steering, throttle and brakes on the left and punch, kick and backhand on the right, with press and lock animations and vibration feedback.",
                    "A native Android release that keeps the original visuals, music and cutscenes, ready to play in landscape fullscreen.",
                ],
                "controls": "Use the driver pad at lower left: hold the top area to accelerate, the bottom area to brake, and the left or right area to steer. Swipe up on the accelerator to lock the throttle; you keep accelerating after lifting your finger. Swipe down on the accelerator or press the brake to release the lock. The three icon buttons at lower right are punch, kick and backhand. Use ESC at upper left to open the game menu and the phone vibration icon to toggle vibration feedback. The Pause button at upper right pauses or resumes, and Enter confirms. Menu options can be tapped directly.",
            }
        },
        "changelog": [
            {
                "versionCode": 10000,
                "version": "1.0.0",
                "changes": {
                    "zh": ["首次发布，收录 1996 年 Windows 版游戏数据与触屏按钮素材。"],
                    "en": ["First release with the 1996 Windows game data and touch-control artwork."],
                },
            }
        ],
        "cover": "cover.png",
    }


def fail(message: str) -> None:
    sys.exit(message)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--roadrash-root",
        required=True,
        type=Path,
        help="Road Rash native-port checkout (the directory containing android/ and assets/).",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=DEFAULT_OUTPUT,
        help=f"output .csgame path (default: {DEFAULT_OUTPUT})",
    )
    args = parser.parse_args()

    try:
        from PIL import Image
    except ImportError:
        fail("Pillow is required to convert the original SPLASH.RRI cover to PNG")

    rr = args.roadrash_root.resolve()
    game_data = rr / "android" / "app" / "src" / "main" / "assets" / "game"
    ui_art = rr / "assets" / "ui" / "road-rash-buttons"
    cover_source = game_data / "IMAGES" / "SPLASH.RRI"
    for path in (game_data, ui_art, cover_source):
        if not path.exists():
            fail(f"missing Road Rash source asset: {path}")

    manifest = build_manifest()
    try:
        validate_base(manifest["base"])
    except ValueError as error:
        fail(str(error))

    output = args.output.resolve()
    staging = output.parent / "roadrash-package"
    staging.mkdir(parents=True, exist_ok=True)
    manifest_path = staging / "manifest.json"
    cover_path = staging / "cover.png"
    manifest_path.write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    # SPLASH.RRI is the original title-screen artwork (JPEG bytes with an RRI extension).
    with Image.open(cover_source) as image:
        image.convert("RGB").save(cover_path, format="PNG", optimize=True)

    files: list[tuple[str, Path]] = [
        ("manifest.json", manifest_path),
        ("cover.png", cover_path),
    ]
    for source, prefix in (
        (game_data, "game/ROADRASH/"),
        (ui_art, "game/road-rash-buttons/"),
    ):
        for path in sorted(p for p in source.rglob("*") if p.is_file()):
            if path.is_symlink():
                fail(f"refusing symlink in data sources: {path}")
            files.append((prefix + path.relative_to(source).as_posix(), path))

    files.sort(key=lambda item: item[0])
    names = [name for name, _ in files]
    if len(names) != len(set(names)):
        fail("duplicate archive names")
    if len(names) > MAX_ENTRIES:
        fail(f"too many entries: {len(names)}")
    if any(name.lower().endswith(".so") for name in names):
        fail("a native library was found in the data sources")
    for required in (RUNTIME_ENTRY, "game/road-rash-buttons/esc/esc.png"):
        if required not in names:
            fail(f"required package file is missing: {required}")
    total = sum(path.stat().st_size for _, path in files)
    if total > MAX_UNCOMPRESSED:
        fail(f"uncompressed size {total} exceeds 1 GiB")

    output.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED, compresslevel=6) as archive:
        for name, path in files:
            info = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            with archive.open(info, "w", force_zip64=False) as target, path.open("rb") as source:
                while chunk := source.read(4 * 1024 * 1024):
                    target.write(chunk)

    digest = hashlib.sha256()
    with output.open("rb") as stream:
        while chunk := stream.read(8 * 1024 * 1024):
            digest.update(chunk)
    with zipfile.ZipFile(output) as archive:
        bad = archive.testzip()
        if bad is not None:
            fail(f"corrupt ZIP entry: {bad}")
        entries = len(archive.infolist())
    print(f"manifest: {manifest_path}")
    print(f"cover: {cover_path}")
    print(f"package: {output}")
    print(f"entries: {entries}")
    print(f"uncompressed bytes: {total} ({total / 1048576:.2f} MiB)")
    print(f"package bytes: {output.stat().st_size}")
    print(f"sha256: {digest.hexdigest()}")


if __name__ == "__main__":
    main()
