# ⚡ Aetherforged

*(formerly Wayfinder's Lantern)*

A Minecraft **1.21.4 (Fabric)** mod about mining, forging, and wielding the Aether—featuring naturally generating **Aether Ore**, smeltable crystal shards, glowing storage blocks, personal waypoints, a channeled Hearthstone recall, and custom 16×16 pixel-art textures.

## ✨ Items, Blocks & Features

### 🪨 Aether Ore (`aetherforged:aether_ore`)
A faintly glowing deepslate-only ore found deep in the Overworld (diamond-like rarity).
- **Spawning:** Deep Overworld deepslate layer (`#minecraft:deepslate_ore_replaceables`, vein size `4`, `6` attempts/chunk).
- **Mining:** Requires an **Iron Pickaxe** or better. Drops **`1–2` Pieces of Aether** + `2–5` XP (supports **Fortune** & **Silk Touch**).

### ☁️ Piece of Aether (`aetherforged:aether_piece`)
Raw, cloudy crystal fragments mined from **Aether Ore**.
- **Smelting:** Furnace (`200` ticks) or Blast Furnace (`100` ticks) → **`1× Aether Shard`** (`0.7` XP).

### 💎 Aether Shard (`aetherforged:aether_shard`)
A luminous refined crystal smelted from **Piece of Aether**, used to forge the mod's relics and storage block.

### 🔷 Block of Aether (`aetherforged:aether_block`)
A smooth, glowing crystalline storage block with amethyst-block sounds (`luminance: 7`).
- **Crafting (Reversible):** `9× Aether Shard` ↔ `1× Block of Aether`.

### 🧭 Wayfinder's Lantern (`aetherforged:wayfinder_lantern`)
Your personal compass relic with spirit particles and speed boost support.
- **Crafting (Shaped):**
  | | | |
  | :---: | :---: | :---: |
  | — | Gold Nugget | — |
  | Gold Nugget | Soul Lantern | Gold Nugget |
  | — | Aether Shard | — |
- **Sneak + Right-Click:** Attune the lantern to your current coordinates and dimension (adds enchantment glint).
- **Right-Click:** Summons a glowing **Spirit Trail** pointing toward your waypoint, displays exact distance and cardinal direction (`N / NE / E / SE / S / SW / W / NW`) on the action bar, and grants **Speed I** for 3 seconds when used on the ground.

### 🌀 Hearthstone (`aetherforged:hearthstone`)
A carved rune stone that safely returns you home—with a satisfying charge-up animation.
- **Crafting (Shaped):**
  | | | |
  | :---: | :---: | :---: |
  | — | Aether Shard | — |
  | Aether Shard | Ender Pearl | Aether Shard |
  | — | Deepslate | — |
- **Hold Right-Click (2.5s):** Channels a swirling portal & end-rod particle ring with rising amethyst chimes and a live action-bar countdown before teleporting you to your bed/respawn anchor (or Overworld spawn).
- **Cancel Anytime:** Releasing early cancels the recall cleanly with **no cooldown**.
- **Cooldown:** 10 seconds after a completed teleport.

---

## 📦 Version Summary
- **Mod ID:** `aetherforged`
- **Minecraft:** `1.21.4`
- **Loader:** Fabric (`>=0.16.9`, tested with `0.17.3`)
- **Dependencies:** Fabric API (`>=0.114.0`, built against `0.119.4+1.21.4`), Java 21
- **Current Release:** `v1.2.0` — see `Changelog.md`

## 📜 License
Released under the **MIT License** — see `License.txt`.
