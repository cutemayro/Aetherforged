"""Zero-dependency helper to write the 16x16 Aether Ore block texture.

Writes:
  src/main/resources/assets/wayfinder/textures/block/aether_ore.png

Run from mod-files/:
  python3 scripts/generate_ore_texture.py
"""

import base64
from pathlib import Path

AETHER_ORE_PNG_B64 = (
    "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAu0lEQVR42pVTwQ0DMQhjrM7QCf"
    "qolBVugfz7yLuDnTpEZ+gnJyJZchyI1Ac6cmCwCbFaa2+tdf+6Hcex+BwvpUxxYwAHM5A2MTiP"
    "23vY63kO27Hgs+EA8Pnrw+6f79ItYjNJ8AIOBJi7giEzGDNQ3Zykxd0WBpE+TcrkTUNUkBbN5J"
    "kOibVGV6w7M0lwYERT2YR7gA6gugMxy0UCEqLu0TAto5mtrw7TdnuevQcesv3zcCKmlnXE/+z6"
    "4F/oL4AeEy/VRAAAAABJRU5ErkJggg=="
)


def main() -> None:
    root = Path(__file__).resolve().parent.parent
    out = root / "src" / "main" / "resources" / "assets" / "wayfinder" / "textures" / "block" / "aether_ore.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_bytes(base64.b64decode(AETHER_ORE_PNG_B64))
    print(f"Wrote {out} ({out.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
