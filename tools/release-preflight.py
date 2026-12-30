#!/usr/bin/env python3
"""Release preflight for Childhood Save.

Default (offline): validate the signed launcher APK, embedded online settings,
declared APK and all catalog entries against the final on-disk assets.

--online additionally fetches both public manifests and every declared asset
URL anonymously and compares bytes/SHA-256. Exit 0 only when every check passes.
"""
from __future__ import annotations

import argparse
import copy
import hashlib
import json
import os
import re
import subprocess
import sys
import tempfile
import time
import urllib.parse
import urllib.request
import zipfile
from pathlib import Path

from base_credit import validate_base

ROOT = Path(__file__).resolve().parents[1]
REPO = "jiazong-hub/childhood-save"
MIRROR_BASE = "https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/files/"
MIRROR_RELEASE_BASE = MIRROR_BASE.split("/raw/", 1)[0] + "/releases/download/"
RELEASE_CERT = "673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286"
CATALOG_URL = "https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json"
LAUNCHER_UPDATE_URL = "https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/launcher.json"
GITEE_CATALOG_URL = "https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/catalog.json"
GITEE_LAUNCHER_UPDATE_URL = "https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/launcher.json"
SOURCE_URL = "https://github.com/jiazong-hub/childhood-save"
EMBEDDED_URLS = (CATALOG_URL, LAUNCHER_UPDATE_URL, GITEE_CATALOG_URL, GITEE_LAUNCHER_UPDATE_URL, SOURCE_URL)


class PreflightError(Exception):
    pass


def require(ok: bool, message: str) -> None:
    if not ok:
        raise PreflightError(message)


def sha256(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def load_json(path: Path, label: str):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, ValueError) as error:
        raise PreflightError(f"{label}: cannot read JSON: {error}") from error


def basename(url: str) -> str:
    name = Path(urllib.parse.urlsplit(url).path).name
    require(bool(name) and "/" not in name and "\\" not in name, f"invalid asset URL basename: {url}")
    return name


def validate_https(url: object, label: str) -> str:
    require(isinstance(url, str) and bool(url), f"{label}: missing URL")
    parsed = urllib.parse.urlsplit(url)
    require(parsed.scheme == "https" and bool(parsed.hostname) and parsed.username is None,
            f"{label}: must be an https URL without embedded credentials: {url}")
    return url


def child_env() -> dict[str, str]:
    env = os.environ.copy()
    sdk = env.get("ANDROID_HOME") or env.get("ANDROID_SDK_ROOT")
    require(bool(sdk), "ANDROID_HOME is required to find aapt2/apksigner")
    build_tools = Path(sdk) / "build-tools"
    candidates = sorted([p.parent for p in build_tools.glob("*/aapt2.exe")] +
                        [p.parent for p in build_tools.glob("*/aapt2")], key=lambda p: p.name)
    require(bool(candidates), f"no aapt2 under {build_tools}")
    env["PATH"] = os.pathsep.join([str(candidates[-1]), str(Path(sdk) / "platform-tools"), env.get("PATH", "")])
    return env


def check_launcher(apk: Path, launcher_path: Path, args: argparse.Namespace) -> tuple[dict, int]:
    launcher = load_json(launcher_path, "launcher.json").get("launcher")
    require(isinstance(launcher, dict), "launcher.json: missing launcher object")
    require(apk.is_file(), f"APK not found: {apk}")
    tag = args.tag
    if tag is None:
        match = re.search(r"/tag/([^/]+)/?$", str(launcher.get("releaseUrl", "")))
        require(match is not None, "launcher.json: releaseUrl has no /tag/<tag>")
        tag = match.group(1)
    params = [sys.executable, str(ROOT / "tools" / "prepare-release.py"), str(apk), "--repo", REPO,
              "--tag", tag, "--certificate", RELEASE_CERT]
    with tempfile.TemporaryDirectory(prefix="childhood-preflight-") as tmp:
        out = Path(tmp) / "metadata.json"
        params += ["--out", str(out)]
        result = subprocess.run(params, text=True, encoding="utf-8", errors="replace",
                                capture_output=True, env=child_env())
        require(result.returncode == 0, "prepare-release validation failed:\n" + (result.stdout + result.stderr).strip())
        generated = json.loads(out.read_text(encoding="utf-8"))["launcher"]
    for key in ("versionCode", "versionName", "releaseUrl"):
        require(generated.get(key) == launcher.get(key),
                f"launcher.json {key}={launcher.get(key)!r} != signed APK metadata {generated.get(key)!r}")
    for key in ("url", "bytes", "sha256"):
        require(generated["download"].get(key) == launcher.get("download", {}).get(key),
                f"launcher.json download.{key} does not match signed APK")
    require(basename(launcher["download"]["url"]) == apk.name,
            f"launcher.json download filename != {apk.name}")
    mirror = launcher["download"].get("mirrors", {}).get("gitee")
    expected_mirror = MIRROR_RELEASE_BASE + tag + "/" + apk.name
    require(mirror == expected_mirror, f"launcher.json gitee mirror must be {expected_mirror}")
    require(sha256(apk) == launcher["download"]["sha256"], "APK SHA-256 != launcher.json")
    require(apk.stat().st_size == launcher["download"]["bytes"], "APK bytes != launcher.json")

    with zipfile.ZipFile(apk) as archive:
        names = archive.namelist()
        require(not any(n.startswith("assets/") and n.lower().endswith((".csgame", ".swf")) for n in names),
                "APK embeds a game package or SWF")
        require("assets/catalog.json" not in names, "APK embeds assets/catalog.json")
        require(all(any(u.encode("utf-8") in archive.read(n) for n in names if n.endswith(".dex"))
                    for u in EMBEDDED_URLS), "APK DEX is missing one of the five online URLs")
        require("assets/launcher-changelog.json" in names, "APK is missing embedded changelog")
        embedded = json.loads(archive.read("assets/launcher-changelog.json"))["changelog"]
    require(embedded == launcher.get("changelog"), "launcher.json changelog != APK embedded changelog")
    require(embedded and embedded[0].get("versionCode") == launcher["versionCode"] and
            embedded[0].get("version") == launcher["versionName"], "top changelog entry != launcher version")
    return launcher, int(generated["versionCode"])


def derive_entry(package: Path, item: dict) -> dict:
    params = [sys.executable, str(ROOT / "tools" / "prepare-catalog.py"), str(package),
              "--download-url", item["download"]["url"], "--cover-url", item["coverAsset"]["url"],
              "--min-launcher-version-code", str(item["download"]["minLauncherVersionCode"])]
    result = subprocess.run(params, text=True, encoding="utf-8", errors="replace", capture_output=True)
    require(result.returncode == 0, f"catalog derive failed for {item.get('id')}: {result.stderr.strip()}")
    return json.loads(result.stdout)["games"][0]


def without_mirrors(value):
    if isinstance(value, dict):
        return {k: without_mirrors(v) for k, v in value.items() if k != "mirrors"}
    if isinstance(value, list):
        return [without_mirrors(v) for v in value]
    return value


def check_catalog(catalog_path: Path, assets_dir: Path, launcher_version: int) -> tuple[int, list[tuple[str, str, int, str]]]:
    catalog = load_json(catalog_path, "catalog.json")
    require(catalog.get("schema") == 1, "catalog.json schema != 1")
    games = catalog.get("games")
    require(isinstance(games, list) and bool(games), "catalog.json has no games")
    seen = set()
    assets: list[tuple[str, str, int, str]] = []
    for index, item in enumerate(games):
        gid = item.get("id") if isinstance(item, dict) else None
        require(isinstance(gid, str) and gid and gid not in seen, f"catalog game #{index}: invalid/duplicate id")
        seen.add(gid)
        mirror_policy = item.get("giteeMirror")
        github_only = mirror_policy is False
        if "giteeMirror" in item:
            require(isinstance(mirror_policy, (bool, str)),
                    f"{gid}: giteeMirror must be boolean or an HTTPS attachment URL")
            if isinstance(mirror_policy, str):
                validate_https(mirror_policy, f"{gid}.giteeMirror")
        if "base" in item:
            try:
                validate_base(item["base"])
            except ValueError as error:
                raise PreflightError(f"{gid}: {error}") from error
        for field in ("version", "versionCode", "download", "coverAsset", "highlights", "intro", "description"):
            require(field in item, f"{gid}: missing {field}")
        download, cover = item["download"], item["coverAsset"]
        validate_https(download.get("url"), f"{gid}.download.url")
        validate_https(cover.get("url"), f"{gid}.coverAsset.url")
        require(type(download.get("bytes")) is int and download["bytes"] > 0, f"{gid}: invalid download bytes")
        require(type(cover.get("bytes")) is int and cover["bytes"] > 0, f"{gid}: invalid cover bytes")
        for label, asset in (("download", download), ("coverAsset", cover)):
            sha = asset.get("sha256")
            require(isinstance(sha, str) and re.fullmatch(r"[0-9a-f]{64}", sha), f"{gid}.{label}: invalid sha256")
            mirrors = asset.get("mirrors", {})
            require(isinstance(mirrors, dict), f"{gid}.{label}: mirrors must be an object")
            assets.append((f"{gid}.{label}", asset["url"], asset["bytes"], sha))
            if github_only:
                require("gitee" not in mirrors,
                        f"{gid}.{label}: GitHub-only release must not declare a Gitee mirror")
            else:
                custom_download_mirror = isinstance(mirror_policy, str) and label == "download"
                expected_mirror = mirror_policy if custom_download_mirror else MIRROR_BASE + basename(asset["url"])
                require(mirrors.get("gitee") == expected_mirror,
                        f"{gid}.{label}: Gitee mirror URL is missing or wrong")
                assets.append((f"{gid}.{label}.gitee", mirrors["gitee"], asset["bytes"], sha))
        minimum = download.get("minLauncherVersionCode")
        require(type(minimum) is int and minimum > 0, f"{gid}: invalid minLauncherVersionCode")
        require(minimum <= launcher_version,
                f"{gid}: minLauncherVersionCode {minimum} > current launcher versionCode {launcher_version}")
        package = assets_dir / basename(download["url"])
        cover_file = assets_dir / basename(cover["url"])
        for label, path, expected_bytes, expected_sha in (("download", package, download["bytes"], download["sha256"]),
                                                           ("coverAsset", cover_file, cover["bytes"], cover["sha256"])):
            require(path.is_file(), f"{gid}: local {label} file missing: {path}")
            require(path.stat().st_size == expected_bytes, f"{gid}: {label} bytes != catalog")
            require(sha256(path) == expected_sha, f"{gid}: {label} SHA-256 != catalog")
        with zipfile.ZipFile(package) as archive:
            require(archive.testzip() is None, f"{gid}: ZIP CRC failed")
            require("manifest.json" in archive.namelist(), f"{gid}: package has no manifest.json")
            manifest = json.loads(archive.read("manifest.json"))
            require(manifest.get("gameId") == gid and manifest.get("version") == item["version"] and
                    manifest.get("versionCode") == item["versionCode"], f"{gid}: package manifest != catalog version")
            require(not any(n == "original" or n.startswith("original/") for n in archive.namelist()),
                    f"{gid}: package unexpectedly contains original/ assets")
        generated = derive_entry(package, item)
        require(without_mirrors(item) == generated,
                f"{gid}: catalog entry is not the exact output derived from the final package manifest")
    return len(games), assets


def fetch(url: str, timeout: int, retries: int) -> bytes:
    last = None
    for attempt in range(retries):
        try:
            request = urllib.request.Request(url, headers={"Cache-Control": "no-cache", "User-Agent": "childhood-save-release-preflight"})
            with urllib.request.urlopen(request, timeout=timeout) as response:
                return response.read()
        except Exception as error:  # network errors differ by proxy/platform
            last = error
            if attempt + 1 < retries:
                time.sleep(2)
    raise PreflightError(f"anonymous fetch failed: {url}: {last}")


def check_online(launcher_path: Path, catalog_path: Path, assets_dir: Path, assets: list[tuple[str, str, int, str]], timeout: int, retries: int) -> None:
    root_checks = [
        ("GitHub launcher.json", LAUNCHER_UPDATE_URL, launcher_path),
        ("Gitee launcher.json", GITEE_LAUNCHER_UPDATE_URL, launcher_path),
        ("GitHub catalog.json", CATALOG_URL, catalog_path),
        ("Gitee catalog.json", GITEE_CATALOG_URL, catalog_path),
    ]
    for label, url, local in root_checks:
        remote = fetch(url, timeout, retries)
        require(remote == local.read_bytes(), f"{label}: online content != local file")
    checked = 0
    for label, url, expected_bytes, expected_sha in assets:
        body = fetch(url, timeout, retries)
        require(len(body) == expected_bytes, f"{label}: anonymous download bytes mismatch")
        require(hashlib.sha256(body).hexdigest() == expected_sha, f"{label}: anonymous download SHA-256 mismatch")
        checked += 1
    print(f"ONLINE OK: {checked} declared asset URLs + 4 public manifests downloaded anonymously and matched")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--launcher-json", type=Path, default=ROOT / "launcher.json")
    parser.add_argument("--catalog", type=Path, default=ROOT / "catalog.json")
    parser.add_argument("--assets-dir", type=Path, default=ROOT / "dist")
    parser.add_argument("--apk", type=Path, help="defaults to dist/<filename in launcher.json download.url>")
    parser.add_argument("--tag", help="expected release tag; defaults to the tag in launcher.json releaseUrl")
    parser.add_argument("--online", action="store_true", help="also anonymously download public manifests and assets")
    parser.add_argument("--timeout", type=int, default=30)
    parser.add_argument("--retries", type=int, default=3)
    args = parser.parse_args()
    try:
        if args.apk is None:
            launcher = load_json(args.launcher_json, "launcher.json").get("launcher", {})
            args.apk = args.assets_dir / basename(launcher.get("download", {}).get("url", ""))
        launcher, version_code = check_launcher(args.apk, args.launcher_json, args)
        count, assets = check_catalog(args.catalog, args.assets_dir, version_code)
        apk_download = launcher["download"]
        assets = [
            ("launcher.apk", apk_download["url"], apk_download["bytes"], apk_download["sha256"]),
            ("launcher.apk.gitee", apk_download["mirrors"]["gitee"], apk_download["bytes"], apk_download["sha256"]),
        ] + assets
        print(f"OFFLINE OK: launcher {launcher['versionName']}/{version_code} signed/v2/version/URLs/changelog, {count} catalog entries provable from final packages, {len(assets)} declared downloads/mirrors")
        if args.online:
            check_online(args.launcher_json, args.catalog, args.assets_dir, assets, args.timeout, args.retries)
    except (PreflightError, OSError, ValueError, KeyError, TypeError, zipfile.BadZipFile) as error:
        print(f"PREFLIGHT FAIL: {error}", file=sys.stderr)
        raise SystemExit(1)


if __name__ == "__main__":
    main()
