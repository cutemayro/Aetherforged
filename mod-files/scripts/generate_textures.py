"""
generate_textures.py — Wayfinder's Lantern PNG Texture Restorer
=============================================================

PURPOSE
-------
Writes all 4 binary PNG assets required by the Wayfinder's Lantern Minecraft
1.21.4 (Fabric) mod directly into `src/main/resources/assets/wayfinder/`.

WHY THIS SCRIPT EXISTS
----------------------
This project's files are pushed/managed through text-only APIs/MCP tools that
cannot safely transmit raw binary PNG bytes (raw binary bytes get corrupted by
UTF-8 encoding, and raw base64 strings saved straight as `.png` files become
unreadable text). Storing the exact PNG bytes as base64 strings inside this
Python file lets any developer, CI runner, or AI tool recreate byte-for-byte
identical, lossless RGBA PNG images reliably without manual binary uploads.

REQUIREMENTS
------------
- Python 3.8+ (standard library only: `base64` and `pathlib`)
- NO external packages (no Pillow, no `pip install` required)

HOW TO USE
----------
Run from anywhere inside the repository (or inside a CI/build workflow right
before running `gradle build`):

    python3 mod-files/scripts/generate_textures.py

Because paths are resolved relative to this script's own location (`__file__`),
it works regardless of your current working directory.

FILES WRITTEN
-------------
1. `mod-files/src/main/resources/assets/wayfinder/icon.png`
   - 128x128 RGBA mod icon shown in Mod Menu / Fabric metadata.
2. `mod-files/src/main/resources/assets/wayfinder/textures/item/aether_shard.png`
   - 16x16 RGBA sprite for `wayfinder:aether_shard`.
3. `mod-files/src/main/resources/assets/wayfinder/textures/item/hearthstone.png`
   - 16x16 RGBA sprite for `wayfinder:hearthstone`.
4. `mod-files/src/main/resources/assets/wayfinder/textures/item/wayfinder_lantern.png`
   - 16x16 RGBA sprite for `wayfinder:wayfinder_lantern`.

NOTE
----
Safe to run multiple times: missing parent folders are created automatically,
and existing PNG files at those paths are cleanly overwritten.
"""

import base64
from pathlib import Path

# Resolve `mod-files/src/main/resources/assets/wayfinder/` relative to this script:
#   __file__       -> .../mod-files/scripts/generate_textures.py
#   .parent        -> .../mod-files/scripts
#   .parent.parent -> .../mod-files
ASSETS_DIR = Path(__file__).resolve().parent.parent / "src/main/resources/assets/wayfinder"

# Mapping of:
#   key   = output path relative to ASSETS_DIR
#   value = standard base64-encoded raw bytes of the original PNG file
TEXTURES = {
    "icon.png": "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",
    "textures/item/aether_shard.png": "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAwklEQVR4nL2TIQ+CQACFP50blXQWdoHkCHSZm80RiVa7o/lH7HZp/gjGDzAQCUT+gekswvB2cqCbL97e997b7Q7+ISkiJUWkvobjolZxURtDFjY4uF0JfQFAafDMx8CnpcO9aow+Y4AO5w+6FdYAHbbJuKDfPCmgbdd12WXjF/TbNw4cthnSC+yX2G9vp7dwdXQpkz11U8wGF4S+YO063WwbDPB2KEWkwlWK9AIAKwzaS3wZFaQAlMl5EP6onz7PVD0BNaJVt/uCM74AAAAASUVORK5CYII=",
    "textures/item/hearthstone.png": "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAABJklEQVR4nKWTv2rCUBTGf5GWvEAIIuLUqYQMnToWyVBE8hR5AOkQnBykgzj5AD5FEUlBnDt1CKGTi5IGEV/AqR3sSXNvEhe/Leee78+59wSuhFFVbLXvfqrqWbop9SsFIQ7HMwC+khiAe8cFYDIalISMIrlIjFZrxenZ6ypCInKjRxKyNZ3jOk0A4mRPFAZKGkFDdxe4ThPfNvFtMxcSDMezfFwlgbh3lwt82+Tp9u/ANmG5IOr1Syka+ghFeO9bXr5Pl1ouC0j01/W2tqd0iYK3wwnfNs8f2h3UCshsUa+PNZ3nxDjZcwwD5SkVgSzdGJPRQHmJYxigbsI/Lu6BOKS7nVJvdzold6hZ5YdH75zikAFg2S0APj9WSOJKAV1IR9XPdDV+ATvPalHSYOpTAAAAAElFTkSuQmCC",
    "textures/item/wayfinder_lantern.png": "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAA/ElEQVR4nLWTv2rCUBSHPyWzD1DzABkyX+QO4thHcGin9AmcnMTH6KCTHYNIJ8dMd8ggDh26CA4RFUSCuBTFdFKSeG+qQn/buffw8d0/p4QhTrWSpOvvxa6k69MuOtVKEvQloYoAENKm4SkjxGiwGj8nnx03ydsUGpybg77MrDc8BVwfJVOc1QFCFfH2YQHQezkipH0BpSFlnVaoIuL2hPUsYD0LiNuTy33kowVk8vNVuP03YOvzWg4fBCy7AAxO4n6A2uw5zKcc5lPUZm8EWEUC7qjJU03g2OYeLUBIG3p1hr5F7L/TSj1jPv/zkdIzABTOhNHAlLsG6pb8AqmubBrmd1NHAAAAAElFTkSuQmCC",
}


def main() -> None:
    """Decode each base64 PNG entry and write it byte-for-byte to disk."""
    for rel_path, b64_data in TEXTURES.items():
        # Combine the base assets folder with the relative texture path
        target = ASSETS_DIR / rel_path

        # Ensure parent directories (e.g., textures/item/) exist before writing
        target.parent.mkdir(parents=True, exist_ok=True)

        # Decode base64 text back into the exact raw binary PNG bytes and save
        raw_png_bytes = base64.b64decode(b64_data)
        target.write_bytes(raw_png_bytes)

        print(f"Wrote {target} ({target.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
