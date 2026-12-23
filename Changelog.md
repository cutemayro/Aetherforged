# Changelog

All notable changes to **Aetherforged** (formerly *Wayfinder's Lantern*) are documented here.

## [1.2.0] - 2026-12-23
### Changed
- **Rebranded to Aetherforged** (`mod_id: aetherforged`, package `dev.aetherforged`). The **Wayfinder's Lantern** remains in the mod as one of its signature relics.
- **Aether Shard** is now obtained by smelting **Piece of Aether** instead of crafting.
- Switched GitHub Actions build workflow (`.github/workflows/build.yml`) to manual-only `workflow_dispatch` (excludes `*-sources.jar`).

### Added
- **Aether Ore (`aetherforged:aether_ore`):** Deepslate-only ore generating naturally in the Overworld (`#minecraft:deepslate_ore_replaceables`, vein size `4`, `6` attempts/chunk, trapezoid height peaking deep in deepslate) with subtle glow (`luminance: 4`), XP drops (`2–5`), Fortune/Silk Touch support, and pickaxe + iron-tool mining tags.
- **Piece of Aether (`aetherforged:aether_piece`):** Cloudy cyan/amethyst item dropped randomly (`1–2` per ore) from **Aether Ore**. Smelt in a **Furnace** (`200` ticks) or **Blast Furnace** (`100` ticks) to obtain an **Aether Shard** (`0.7` XP).
- **Block of Aether (`aetherforged:aether_block`):** Luminous storage block (`luminance: 7`, amethyst-block sounds) with a smooth diagonal shard-color gradient texture and reversible crafting (`9× Aether Shard` ↔ `1× Block of Aether`).
- Custom 16×16 pixel-art textures for **Aether Ore**, **Piece of Aether**, and **Block of Aether**, plus universal `.b64`/`.txt` auto-loading in `scripts/generate_textures.py`.

### Removed
- Removed the old shapeless `aether_shard` crafting recipe.

## [1.1.0] - 2026-12-23
### Changed
- **Hearthstone** cooldown reduced from **3 minutes** to **10 seconds**.
- **Hearthstone** now requires **holding Right-Click for 2.5 seconds** to channel the teleport instead of firing instantaneously.

### Added
- Swirling portal and end-rod channeling particles around the player while using the Hearthstone.
- Rising amethyst chime audio cues and a live action-bar countdown (`✦ Recalling... 1.5s`).
- Clean cancellation (`✦ Recall canceled`) with no cooldown triggered if Right-Click is released early.

## [1.0.0] - 2026-12-22
### Added
- Initial release for **Minecraft 1.21.4 (Fabric)**.
- **Aether Shard** crafting ingredient and recipe.
- **Wayfinder's Lantern** with coordinate/dimension binding, glowing Spirit Trail particles, action-bar distance + cardinal direction HUD, and brief Speed I boost.
- **Hearthstone** recall item targeting personal bed/respawn anchor or Overworld world spawn.
- Custom 16×16 pixel-art item textures and 128×128 mod icon.
- GitHub Actions cloud build workflow (`JDK 21` + `Gradle 8.11.1`).
