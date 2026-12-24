#!/usr/bin/env python3
"""
png_to_b64.py — Helper tool for converting human-made PNG textures into the
.b64 format used by mod-files/scripts/generate_textures.py.

This script does NOT run during GitHub Actions builds. It just sits here
for whenever you want to replace or add hand-drawn textures.

Usage examples (from mod-files/scripts/ or anywhere):
    python3 png_to_b64.py my_texture.png
        -> writes my_texture.b64 next to the PNG

    python3 png_to_b64.py my_block.png --type block
        -> writes scripts/textures_b64/textures/block/my_block.b64

    python3 png_to_b64.py my_item.png --type item
        -> writes scripts/textures_b64/textures/item/my_item.b64

    python3 png_to_b64.py path/to/folder/ --type block
        -> converts every .png inside that folder

You can also simply drag-and-drop PNG files onto this script on Windows/macOS.
No extra libraries needed (uses Python standard library only).
"""

import argparse
import base64
from pathlib import Path

PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
SCRIPT_DIR = Path(__file__).resolve().parent
TEXTURES_B64_DIR = SCRIPT_DIR / "textures_b64" / "textures"


def convert_png(png_path: Path, target_type: str | None) -> Path:
    data = png_path.read_bytes()
    if not data.startswith(PNG_SIGNATURE):
        raise ValueError(f"{png_path} is not a valid PNG file.")

    b64_text = base64.b64encode(data).decode("ascii")

    if target_type in ("block", "item"):
        out_path = TEXTURES_B64_DIR / target_type / f"{png_path.stem}.b64"
    else:
        out_path = png_path.with_suffix(".b64")

    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(b64_text, encoding="ascii")
    return out_path


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Convert PNG texture(s) into .b64 files for generate_textures.py."
    )
    parser.add_argument(
        "inputs",
        nargs="+",
        help="PNG file(s) or folder(s) containing PNG files.",
    )
    parser.add_argument(
        "--type",
        choices=["block", "item"],
        default=None,
        help="Optionally write directly into scripts/textures_b64/textures/<block|item>/.",
    )
    args = parser.parse_args()

    converted = 0
    for raw in args.inputs:
        path = Path(raw).expanduser().resolve()
        if not path.exists():
            print(f"[SKIP] Not found: {path}")
            continue

        targets = sorted(path.glob("*.png")) if path.is_dir() else [path]
        for png in targets:
            if png.suffix.lower() != ".png":
                print(f"[SKIP] Not a .png file: {png}")
                continue
            try:
                out_path = convert_png(png, args.type)
                print(f"[OK] {png.name} -> {out_path}")
                converted += 1
            except Exception as exc:
                print(f"[ERROR] {png}: {exc}")

    print(f"Done. Converted {converted} texture(s).")


if __name__ == "__main__":
    main()
