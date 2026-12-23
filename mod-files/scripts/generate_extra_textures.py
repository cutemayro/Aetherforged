"""Universal zero-dependency PNG generator for Wayfinder's Lantern.

Scans scripts/textures_b64/ recursively and decodes every .b64 or .txt file
into a matching .png at the same relative path under:
  src/main/resources/assets/wayfinder/

Example:
  scripts/textures_b64/textures/block/aether_ore.b64
  -> src/main/resources/assets/wayfinder/textures/block/aether_ore.png

Run from mod-files/:
  python3 scripts/generate_extra_textures.py
"""

import base64
from pathlib import Path


def main() -> None:
    scripts_dir = Path(__file__).resolve().parent
    mod_root = scripts_dir.parent
    b64_root = scripts_dir / "textures_b64"
    assets_root = mod_root / "src" / "main" / "resources" / "assets" / "wayfinder"

    if not b64_root.exists():
        print(f"No {b64_root} directory found; nothing to generate.")
        return

    files = sorted(
        p for p in b64_root.rglob("*")
        if p.is_file() and p.suffix.lower() in {".b64", ".txt"}
    )
    if not files:
        print(f"No .b64/.txt texture files found in {b64_root}.")
        return

    for src in files:
        rel = src.relative_to(b64_root).with_suffix(".png")
        out = assets_root / rel
        out.parent.mkdir(parents=True, exist_ok=True)
        raw = "".join(src.read_text(encoding="utf-8").split())
        out.write_bytes(base64.b64decode(raw))
        print(f"Wrote {out.relative_to(mod_root)} ({out.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
