#!/usr/bin/env python3
"""Add Gitee mirror URLs to the same catalog.json / launcher.json served by both platforms.

The canonical `url` stays pointing at GitHub.  `mirrors.gitee` is used by new launchers
according to the download-source setting.  File names on Gitee are the basename of the
GitHub asset, copied under files/ of the mirror repository.

Games with `"giteeMirror": false` are GitHub-only releases: no Gitee mirror is
added for their package or cover (existing mirror entries are removed).
A string `"giteeMirror"` is an explicit HTTPS URL for the package when a large
file must be hosted as a Gitee Release attachment; the cover still uses files/.
"""
import argparse
import json
from pathlib import Path
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_BASE = "https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/files/"


def set_mirror(asset: dict, base: str) -> bool:
    if not isinstance(asset, dict) or not isinstance(asset.get("url"), str):
        return False
    name = Path(unquote(urlsplit(asset["url"]).path)).name
    if not name:
        raise ValueError(f"cannot derive asset name from {asset['url']}")
    mirrors = asset.setdefault("mirrors", {})
    if not isinstance(mirrors, dict):
        raise ValueError("mirrors must be an object")
    mirrors["gitee"] = base + name
    return True


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", default=DEFAULT_BASE, help="Gitee raw base URL ending in /")
    args = parser.parse_args()
    base = args.base if args.base.endswith("/") else args.base + "/"

    catalog_path = ROOT / "catalog.json"
    catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    count = 0
    for game in catalog.get("games", []):
        mirror_policy = game.get("giteeMirror")
        if mirror_policy is False:
            # GitHub-only release: never add (and remove stale) Gitee mirrors.
            for key in ("download", "coverAsset"):
                asset = game.get(key)
                if not isinstance(asset, dict):
                    continue
                mirrors = asset.get("mirrors")
                if isinstance(mirrors, dict):
                    mirrors.pop("gitee", None)
                    if not mirrors:
                        asset.pop("mirrors", None)
            continue
        if isinstance(mirror_policy, str) and mirror_policy:
            download = game.get("download")
            if isinstance(download, dict):
                mirrors = download.setdefault("mirrors", {})
                if not isinstance(mirrors, dict):
                    raise ValueError("mirrors must be an object")
                mirrors["gitee"] = mirror_policy
                count += 1
            if set_mirror(game.get("coverAsset"), base):
                count += 1
            continue
        for key in ("download", "coverAsset"):
            if set_mirror(game.get(key), base):
                count += 1
    catalog_path.write_text(json.dumps(catalog, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")

    launcher_path = ROOT / "launcher.json"
    launcher_doc = json.loads(launcher_path.read_text(encoding="utf-8"))
    launcher = launcher_doc.get("launcher", {})
    if set_mirror(launcher.get("download"), base):
        count += 1
    launcher_path.write_text(json.dumps(launcher_doc, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    print(f"set {count} Gitee mirror URLs (base: {base})")


if __name__ == "__main__":
    main()
