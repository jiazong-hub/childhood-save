#!/usr/bin/env python3
"""Install the cover from an unretouched screenshot of the running game.

The source is captured by qa-minesweeper-ui/make-game-cover.mjs after a real Expert win
(real touch events; 381 safe squares revealed, 99 mines auto-flagged, timer 23 s).
No text, borders, mascots or gradients are added here: cover.png is byte-identical
to the captured game region. This is a screenshot of this data-package build, not a
claim that it is a screenshot of the original Windows executable.
"""
from pathlib import Path
import hashlib
import struct

ROOT = Path(__file__).resolve().parents[1]
WORKSPACE = ROOT.parent
SOURCE = WORKSPACE / "qa-minesweeper-ui" / "evidence" / "cover-source-raw.png"
OUT = ROOT / "games-src" / "minesweeper-xp" / "cover.png"
EXPECTED_SHA256 = "393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4"
EXPECTED_DIMENSIONS = (1440, 949)


def main():
    raw = SOURCE.read_bytes()
    if not raw.startswith(b"\x89PNG\r\n\x1a\n"):
        raise SystemExit("cover source is not PNG")
    width, height = struct.unpack(">II", raw[16:24])
    if (width, height) != EXPECTED_DIMENSIONS or hashlib.sha256(raw).hexdigest() != EXPECTED_SHA256:
        raise SystemExit("cover source differs from the verified real-gameplay screenshot")
    OUT.write_bytes(raw)
    print(f"{OUT} | {len(raw)} bytes | {width}x{height} | {hashlib.sha256(raw).hexdigest()}")


if __name__ == "__main__":
    main()
