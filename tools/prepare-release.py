#!/usr/bin/env python3
"""Generate GitHub update metadata from a verified, signed launcher APK."""
import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path


def sdk_output(program: str, *args: object) -> str:
    executable = shutil.which(program)
    if executable is None:
        raise ValueError(f"Android SDK 工具未加入 PATH：{program}")
    command = [executable]
    if program == "apksigner" and os.name == "nt":
        jar = Path(executable).parent / "lib" / "apksigner.jar"
        java_home = os.environ.get("JAVA_HOME")
        java = str(Path(java_home) / "bin" / "java.exe") if java_home else shutil.which("java")
        if java is None or not jar.is_file():
            raise ValueError("找不到 Java 或 Android SDK 的 apksigner.jar")
        command = [java, "-jar", str(jar)]
    command.extend(str(arg) for arg in args)
    return subprocess.check_output(command, encoding="utf-8", errors="replace", stderr=subprocess.STDOUT)


def inspect_apk(apk: Path, expected_certificate: str) -> tuple[int, str]:
    with zipfile.ZipFile(apk) as archive:
        embedded_games = [
            entry for entry in archive.namelist()
            if entry.startswith("assets/") and entry.lower().endswith((".swf", ".csgame"))
        ]
        if embedded_games:
            raise ValueError(f"发现嵌入的游戏文件：{', '.join(embedded_games)}")

    badging = sdk_output("aapt2", "dump", "badging", apk)
    if "application-debuggable" in badging:
        raise ValueError("APK 是可调试构建")
    package = re.search(
        r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'",
        badging,
        re.MULTILINE,
    )
    if not package or package[1] != "com.childhoodsave.app" or int(package[2]) < 1:
        raise ValueError("APK 应用标识或版本无效")

    signing = sdk_output("apksigner", "verify", "--print-certs", apk)
    signers = re.findall(r"^Signer #\d+ certificate SHA-256 digest: ([0-9a-f]{64})$", signing, re.MULTILINE)
    if signers != [expected_certificate]:
        raise ValueError("APK 的签名证书与指定的发行证书不一致")
    return int(package[2]), package[3]


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("--repo", required=True, help="GitHub OWNER/REPO")
    parser.add_argument("--tag", required=True, help="GitHub release tag, e.g. v1.0.0")
    parser.add_argument("--certificate", required=True, help="Expected release signer SHA-256")
    parser.add_argument("--out", required=True, type=Path)
    args = parser.parse_args()
    certificate = args.certificate.replace(":", "").lower()
    if not re.fullmatch(r"[0-9a-f]{64}", certificate):
        parser.error("certificate must be a SHA-256 fingerprint")
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", args.repo):
        parser.error("repo must use OWNER/REPO")
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.-]*", args.tag):
        parser.error("invalid release tag")
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.-]*\.apk", args.apk.name):
        parser.error("use an APK filename with ASCII letters, digits, dots, dashes or underscores")

    try:
        code, version = inspect_apk(args.apk, certificate)
        with args.apk.open("rb") as file:
            sha256 = hashlib.file_digest(file, "sha256").hexdigest()
        repo = f"https://github.com/{args.repo}/releases"
        launcher = {
            "versionCode": code,
            "versionName": version,
            "releaseUrl": f"{repo}/tag/{args.tag}",
            "download": {
                "url": f"{repo}/download/{args.tag}/{args.apk.name}",
                "bytes": args.apk.stat().st_size,
                "sha256": sha256,
            },
        }
        with args.out.open("x", encoding="utf-8") as output:
            json.dump({"launcher": launcher}, output, indent=2, ensure_ascii=False)
            output.write("\n")
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        sys.exit(str(error))
    except subprocess.CalledProcessError as error:
        sys.exit(error.output.strip())

    print(f"{args.apk.name}  {sha256}")


if __name__ == "__main__":
    main()
