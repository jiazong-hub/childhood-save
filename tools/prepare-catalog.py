#!/usr/bin/env python3
"""Derive a launcher catalog entry from a .csgame manifest."""
import argparse
import hashlib
import json
import re
import zipfile
from pathlib import Path
from urllib.parse import urlsplit


def https_url(value: str) -> str:
    url = urlsplit(value)
    if url.scheme != "https" or not url.hostname or url.username is not None:
        raise argparse.ArgumentTypeError("use an HTTPS asset URL without embedded credentials")
    return value


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("package", type=Path)
    parser.add_argument("--download-url", type=https_url)
    parser.add_argument("--cover-url", type=https_url)
    parser.add_argument("--min-launcher-version-code", type=int, default=1)
    args = parser.parse_args()
    try:
        with zipfile.ZipFile(args.package) as archive:
            manifest_entry = archive.getinfo("manifest.json")
            if not 0 < manifest_entry.file_size <= 1024 * 1024:
                raise ValueError("manifest.json exceeds the supported size")
            manifest = json.loads(archive.read(manifest_entry))
            if manifest.get("schemaVersion") != 1 or not re.fullmatch(
                r"[a-z0-9][a-z0-9-]{1,63}", manifest["gameId"]
            ):
                raise ValueError("invalid v1 manifest or game ID")
            version_code = manifest["versionCode"]
            if type(version_code) is not int or version_code <= 0:
                raise ValueError("versionCode must be a positive integer")
            if args.min_launcher_version_code <= 0:
                raise ValueError("minimum launcher version code must be positive")
            title = manifest["title"]
            title = title.get("zh-CN") or title.get("en") or next(
                (value for value in title.values() if value.strip()), ""
            )
            if not title.strip():
                raise ValueError("manifest title is required")

            fields = ("subtitle", "platform", "year", "version", "versionCode",
                      "description", "author", "controls", "hasSave")
            item = {"id": manifest["gameId"], "title": title}
            item.update((key, manifest[key]) for key in fields if key in manifest)
            if isinstance(manifest.get("intro"), str) and manifest["intro"].strip():
                item["intro"] = manifest["intro"]
            highlights = manifest.get("highlights")
            if isinstance(highlights, list):
                cleaned = [value.strip() for value in highlights
                           if isinstance(value, str) and value.strip()][:6]
                if cleaned:
                    item["highlights"] = cleaned

            if args.download_url:
                size = args.package.stat().st_size
                if not 0 < size <= 512 * 1024 * 1024:
                    raise ValueError("data package exceeds the download limit")
                with args.package.open("rb") as stream:
                    checksum = hashlib.file_digest(stream, "sha256").hexdigest()
                item["download"] = dict(
                    url=args.download_url, bytes=size, sha256=checksum,
                    minLauncherVersionCode=args.min_launcher_version_code,
                )
            if args.cover_url:
                cover = archive.getinfo(manifest["cover"])
                if cover.is_dir() or not 0 < cover.file_size <= 2 * 1024 * 1024:
                    raise ValueError("invalid cover or cover exceeds 2 MiB")
                item["coverAsset"] = dict(
                    url=args.cover_url, bytes=cover.file_size,
                    sha256=hashlib.sha256(archive.read(cover)).hexdigest(),
                )
    except (OSError, ValueError, TypeError, AttributeError, KeyError, zipfile.BadZipFile) as error:
        parser.exit(2, f"{error}\n")

    print(json.dumps({"schema": 1, "games": [item]}, ensure_ascii=True, indent=2))


if __name__ == "__main__":
    main()
