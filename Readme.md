# 🏮 Wayfinder's Lantern

An atmospheric exploration and survival quality-of-life mod for **Minecraft 1.21.4 (Fabric)**—featuring personal waypoints, glowing spirit trails, a channeled Hearthstone recall, and custom 16×16 pixel-art textures.

## ✨ Items & Features

### 💎 Aether Shard (`wayfinder:aether_shard`)
A luminous crystal crafted from Nether and Amethyst components, used to forge the mod's navigation relics.
- **Crafting (Shapeless → 2×):** `Amethyst Shard` + `Glowstone Dust` + `Blaze Powder`

### 🧭 Wayfinder's Lantern (`wayfinder:wayfinder_lantern`)
Your personal compass relic with spirit particles and speed boost support.
- **Crafting (Shaped):**
  | | | |
  | :---: | :---: | :---: |
  | — | Gold Nugget | — |
  | Gold Nugget | Soul Lantern | Gold Nugget |
  | — | Aether Shard | — |
- **Sneak + Right-Click:** Attune the lantern to your current coordinates and dimension (adds enchantment glint).
- **Right-Click:** Summons a glowing **Spirit Trail** pointing toward your waypoint, displays exact distance and cardinal direction (`N / NE / E / SE / S / SW / W / NW`) on the action bar, and grants **Speed I** for 3 seconds when used on the ground.

### 🪨 Hearthstone (`wayfinder:hearthstone`)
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
- **Minecraft:** `1.21.4`
- **Loader:** Fabric (`>=0.16.9`, tested with `0.17.3`)
- **Dependencies:** Fabric API (`>=0.114.0`, built against `0.119.4+1.21.4`), Java 21
- **Current Release:** `v1.1.0` — see `Changelog.md`

## 📜 License
Released under the **MIT License** — see `License.txt`.
