# Aetherforged (`main` branch — NeoForge `1.21.4`)

Magic meets technology in Minecraft `1.21.4`. **Aetherforged** is now powered by **NeoForge** so it can use native **Forge Energy (FE)** (`IEnergyStorage`) and play nicely with major tech & magic mods.

> Looking for the older Fabric version? Check the **`fabric`** branch for **Fabricated Aetherforged** (`v1.2.0`).

## Current Contents (`1.2.0` — NeoForge Port)
- **Aether Ore** (`aetherforged:aether_ore`) — deepslate-only Overworld ore dropping `1–2` Piece of Aether (`2–5` XP, Fortune & Silk Touch), injected via NeoForge biome modifier (`#minecraft:is_overworld`).
- **Piece of Aether** (`aetherforged:aether_piece`) — smelts (`200` ticks) or blasts (`100` ticks) into an Aether Shard.
- **Aether Shard** (`aetherforged:aether_shard`) — core magic-tech crafting component.
- **Block of Aether** (`aetherforged:aether_block`) — glowing storage block (`lightLevel: 7`), reversible `9× Aether Shard` ↔ `1× Block of Aether`.
- **Wayfinder's Lantern** (`aetherforged:wayfinder_lantern`) — bind a waypoint (`Sneak + Right-Click`) and summon a spirit trail with compass distance (`Right-Click`).
- **Hearthstone** (`aetherforged:hearthstone`) — hold `Right-Click` (`2.5s`) to recall to your bed/anchor or Overworld spawn (`10s` cooldown).

## Coming Next
- **Aether Infuser** — FE-powered machine with custom JSON recipes and GUI.

## Building
1. Open the **Actions** tab on GitHub.
2. Select **Build Mod JAR**.
3. Run the workflow on the **`main`** branch.
