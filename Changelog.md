# Changelog

## 1.2.0 (NeoForge `1.21.4` Port)
- Ported **Aetherforged** (`aetherforged`) from Fabric to **NeoForge `21.4.136`** (Minecraft `1.21.4`, ModDevGradle `2.0.148`, Mojang mappings) to unlock native **FE** (`IEnergyStorage`) and better magic + tech mod compatibility.
- Preserved the previous Fabric `1.2.0` edition on the **`fabric`** branch under the name **Fabricated Aetherforged**.
- Replaced `fabric.mod.json` with `META-INF/neoforge.mods.toml`.
- Added NeoForge biome modifier (`data/aetherforged/neoforge/biome_modifier/aether_ore.json`) for Overworld Aether Ore generation.
- Ported all 5 Java classes (`AetherforgedMod`, `ModBlocks`, `ModItems`, `WayfinderLanternItem`, `HearthstoneItem`) to `DeferredRegister` and NeoForge event bus.
- Kept all existing assets, textures, loot tables, recipes, tags, and `scripts/generate_textures.py` intact.
