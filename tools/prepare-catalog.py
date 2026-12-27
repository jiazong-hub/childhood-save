#!/usr/bin/env python3
"""Derive a launcher catalog entry from a .csgame manifest."""
import argparse
import hashlib
import json
import re
import zipfile
from pathlib import Path
from urllib.parse import urlsplit

from base_credit import validate_base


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
            title_map = manifest["title"]
            title = title_map.get("zh-CN") or title_map.get("en") or next(
                (value for value in title_map.values() if value.strip()), ""
            )
            if not title.strip():
                raise ValueError("manifest title is required")
            if "base" in manifest:
                validate_base(manifest["base"])
            mirror_policy = manifest.get("giteeMirror")
            if "giteeMirror" in manifest and not isinstance(mirror_policy, bool):
                # A custom HTTPS URL is for large packages hosted as a Gitee Release attachment.
                parsed_mirror = urlsplit(mirror_policy) if isinstance(mirror_policy, str) else None
                if (parsed_mirror is None or parsed_mirror.scheme != "https" or
                        not parsed_mirror.hostname or parsed_mirror.username is not None):
                    raise ValueError("giteeMirror must be a boolean or an HTTPS attachment URL")

            fields = ("subtitle", "platform", "year", "version", "versionCode",
                      "description", "author", "base", "controls", "hasSave", "giteeMirror")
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
            localized = _localized_fields(manifest.get("locales")).get("locales", {})
            # title 沿用旧清单的多语言对象；目录的旧 title 字段是字符串，
            # 所以把其中非基础语言的名称放进 locales.<lang>.title。
            for language, value in title_map.items():
                if isinstance(language, str) and isinstance(value, str) and value.strip():
                    localized.setdefault(language, {}).setdefault("title", value)
            if localized:
                item["locales"] = localized
            changelog = _clean_changelog(manifest.get("changelog"))
            if changelog:
                item["changelog"] = changelog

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


def _localized_fields(locales: object) -> dict:
    """Copy the optional v1 `locales` extension verbatim (apart from trimming highlights)."""
    if not isinstance(locales, dict):
        return {}
    result = {}
    for language, values in locales.items():
        if not isinstance(language, str) or not isinstance(values, dict):
            continue
        cleaned = {}
        for key in ("title", "subtitle", "description", "intro", "controls"):
            value = values.get(key)
            if isinstance(value, str) and value.strip():
                cleaned[key] = value
        highlights = values.get("highlights")
        if isinstance(highlights, list):
            entries = [value.strip() for value in highlights
                       if isinstance(value, str) and value.strip()][:6]
            if entries:
                cleaned["highlights"] = entries
        if cleaned:
            result[language] = cleaned
    return {"locales": result} if result else {}


def _clean_changelog(entries: object) -> list:
    """Copy a package's own version history into its catalog entry for pre-download display."""
    if entries is None:
        return []
    if not isinstance(entries, list):
        raise ValueError("manifest changelog must be a list")
    result = []
    for entry in entries:
        if not isinstance(entry, dict):
            raise ValueError("changelog entry must be an object")
        code = entry.get("versionCode")
        version = entry.get("version")
        changes = entry.get("changes")
        if type(code) is not int or code <= 0:
            raise ValueError("changelog versionCode must be a positive integer")
        if not isinstance(version, str) or not version.strip():
            raise ValueError("changelog version is required")
        if not isinstance(changes, dict):
            raise ValueError("changelog changes must be an object")
        cleaned = {}
        for language, lines in changes.items():
            if not isinstance(language, str) or not isinstance(lines, list):
                raise ValueError("changelog changes must map languages to lists")
            values = [line.strip() for line in lines
                      if isinstance(line, str) and line.strip()]
            if len(values) != len(lines):
                raise ValueError("changelog change lines must be non-empty strings")
            if values:
                cleaned[language] = values
        if not cleaned:
            raise ValueError("changelog entry has no change lines")
        result.append({"versionCode": code, "version": version.strip(), "changes": cleaned})
    return result


if __name__ == "__main__":
    main()
