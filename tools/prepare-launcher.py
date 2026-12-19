#!/usr/bin/env python3
"""Copy the launcher changelog snapshot into launcher.json for a release.

The APK bundles app/src/main/assets/launcher-changelog.json. launcher.json is the
online copy read by update checks, so it carries only entries up to its own
versionCode. Run this after bumping launcher.json's versionCode/versionName, then
run with --check to verify the two copies are in sync.
"""
import argparse
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app" / "src" / "main" / "assets" / "launcher-changelog.json"
LAUNCHER = ROOT / "launcher.json"


def load(path: Path):
    with path.open(encoding="utf-8") as stream:
        return json.load(stream)


def validate(entries) -> None:
    if not isinstance(entries, list) or not entries:
        raise ValueError("changelog must be a non-empty list")
    codes = []
    for entry in entries:
        if not isinstance(entry, dict):
            raise ValueError("changelog entries must be objects")
        code = entry.get("versionCode")
        if type(code) is not int or code <= 0:
            raise ValueError("changelog versionCode must be a positive integer")
        if not isinstance(entry.get("version"), str) or not entry["version"].strip():
            raise ValueError("changelog version is required")
        changes = entry.get("changes")
        if not isinstance(changes, dict):
            raise ValueError("changelog changes must be an object")
        for language in ("zh", "en"):
            lines = changes.get(language)
            if not isinstance(lines, list) or not lines:
                raise ValueError(f"changelog {code} is missing {language} changes")
            if any(not isinstance(line, str) or not line.strip() for line in lines):
                raise ValueError(f"changelog {code} has an empty change line")
        codes.append(code)
    if len(codes) != len(set(codes)):
        raise ValueError("changelog has duplicate versionCode entries")
    if codes != sorted(codes, reverse=True):
        raise ValueError("changelog must be newest first")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="verify launcher.json is in sync")
    args = parser.parse_args()

    try:
        asset = load(ASSET)
        validate(asset.get("changelog"))
        document = load(LAUNCHER)
        launcher = document["launcher"]
        version_code = launcher["versionCode"]
        if type(version_code) is not int or version_code <= 0:
            raise ValueError("launcher versionCode must be a positive integer")
        expected = [entry for entry in asset["changelog"] if entry["versionCode"] <= version_code]
        if not expected:
            raise ValueError("no changelog entry exists for this launcher version")

        if args.check:
            if launcher.get("changelog") != expected:
                raise ValueError("launcher.json changelog is out of sync with the embedded snapshot")
            print(f"ok: launcher {launcher['versionName']} has {len(expected)} changelog entries")
            return

        launcher["changelog"] = expected
        LAUNCHER.write_text(
            json.dumps(document, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
            newline="\n",
        )
        print(f"wrote launcher.json changelog: {len(expected)} entries")
    except (OSError, ValueError, KeyError, TypeError) as error:
        sys.exit(f"error: {error}")


if __name__ == "__main__":
    main()
