#!/usr/bin/env python3
# Copyright (C) 2026 Les contributeurs de Maths11 - https://github.com/toto42perso-droid/Maths11
# Part of Maths11, a derivative work of MathEOS. Distributed under the GNU General Public License
# version 3 with the additional terms of MathEOS (see LICENSE.TXT and LICENSE_FR.TXT).
"""Builds images/icons/maths11.ico, the icon of the Windows launcher Maths11.exe.

The icon file gathers the drawings already delivered in images/icons (maths11-16.png ... maths11-256.png),
each at its own size: nothing is rescaled. Run again after changing one of those drawings:

    python3 scripts/build-windows-icon.py

Requires Pillow.
"""
import io
import struct
from pathlib import Path

from PIL import Image

FOLDER = Path(__file__).resolve().parent.parent / "images" / "icons"
SIZES = [16, 24, 32, 48, 64, 128, 256]


def bitmap_entry(image):
    """Classic icon bitmap (32 bits with alpha, then the 1-bit mask), understood by every Windows tool."""
    size = image.width
    header = struct.pack("<IiiHHIIiiII", 40, size, size * 2, 1, 32, 0, 0, 0, 0, 0, 0)
    blue_green_red_alpha = image.tobytes("raw", "BGRA")
    rows = [blue_green_red_alpha[y * size * 4:(y + 1) * size * 4] for y in range(size)]
    colours = b"".join(reversed(rows))
    row_bytes = ((size + 31) // 32) * 4
    mask_rows = []
    for y in reversed(range(size)):
        bits = bytearray(row_bytes)
        for x in range(size):
            if image.getpixel((x, y))[3] == 0:
                bits[x // 8] |= 0x80 >> (x % 8)
        mask_rows.append(bytes(bits))
    return header + colours + b"".join(mask_rows)


def png_entry(image):
    data = io.BytesIO()
    image.save(data, "PNG", optimize=True)
    return data.getvalue()


def main():
    entries = []
    for size in SIZES:
        image = Image.open(FOLDER / f"maths11-{size}.png").convert("RGBA")
        if image.size != (size, size):
            raise SystemExit(f"maths11-{size}.png is {image.size}, expected {size}x{size}")
        # Windows expects the 256-pixel drawing as PNG and reads the smaller ones as bitmaps.
        entries.append((size, png_entry(image) if size >= 256 else bitmap_entry(image)))
    out = struct.pack("<HHH", 0, 1, len(entries))
    offset = 6 + 16 * len(entries)
    for size, data in entries:
        out += struct.pack("<BBBBHHII", size % 256, size % 256, 0, 0, 1, 32, len(data), offset)
        offset += len(data)
    out += b"".join(data for _, data in entries)
    target = FOLDER / "maths11.ico"
    target.write_bytes(out)
    print(f"{target}: {len(entries)} sizes, {len(out)} bytes")


if __name__ == "__main__":
    main()
