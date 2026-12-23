# Wayfinder's Lantern

An atmospheric exploration and survival quality-of-life mod for **Minecraft 1.21.4 (Fabric)**—featuring personal waypoints, glowing spirit trails, a channeled Hearthstone recall, and custom 16×16 pixel-art textures.

## Items & Features

### Aether Shard (`wayfinder:aether_shard`)
A luminous crystal crafted from Nether and Amethyst components, used to forge the mod's navigation relics.
- **Crafting (Shapeless → 2×):** `Amethyst Shard` + `Glowstone Dust` + `Blaze Powder`

### Wayfinder's Lantern (`wayfinder:wayfinder_lantern`)
Your personal compass relic with spirit particles and speed boost support.
- **Crafting (Shaped):**
  | | | |
  | :---: | :---: | :---: |
  | — | Gold Nugget | — |
  | Gold Nugget | Soul Lantern | Gold Nugget |
  | — | Aether Shard | — |
- **Sneak + Right-Click:** Attune the lantern to your current coordinates and dimension (adds enchantment glint).
- **Right-Click:** Summons a glowing **Spirit Trail** pointing toward your waypoint, displays exact distance and cardinal direction (`N / NE / E / SE / S / SW / W / NW`) on the action bar, and grants **Speed I** for 3 seconds when used on the ground.

### Hearthstone (`wayfinder:hearthstone`)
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

## Installation (Players)

1. Install **Fabric Loader** for **Minecraft `1.21.4`** from [fabricmc.net/use/installer](https://www.google.com/search?q=https%3A%2F%2Ffabricmc.net%2Fuse%2Finstaller%2F).
2. Download **Fabric API** for **`1.21.4`** from [Modrinth](https://www.google.com/search?q=https%3A%2F%2Fmodrinth.com%2Fmod%2Ffabric-api%2Fversions%3Fg%3D1.21.4) (e.g., `0.119.4+1.21.4`).
3. Download the latest compiled **`wayfinder-*.jar`** from this repository's **Actions** tab (extract the downloaded `wayfinder-jar.zip` artifact first).
4. Place both JARs inside your **`mods`** folder:
   - **Windows:** `%appdata%\.minecraft\mods`
   - **macOS:** `~/Library/Application Support/minecraft/mods`
   - **Linux:** `~/.minecraft/mods`
   - **Android (PojavLauncher / ZalithLauncher):** your `1.21.4` Fabric instance's `mods` folder
5. Launch the **`fabric-loader-1.21.4`** profile and play!

---

## Building from Source (Cloud or Local)

### Cloud Build (GitHub Actions — works from a phone)
1. Upload `wayfinder.zip` to the root of this repository.
2. Add `.github/workflows/build.yml` (configured with **JDK 21** and **Gradle 8.11.1**).
3. Open the **Actions** tab, wait for the green checkmark on **Build Wayfinder Mod JAR**, download the **`wayfinder-jar`** artifact, and extract the `.jar`.

### Local Build (PC)
Requires **JDK 21** and **Gradle 8.11.1+** (or IntelliJ IDEA).
```bash
unzip wayfinder.zip
cd wayfinder-mod
gradle build
```
The compiled JAR will be output to `build/libs/wayfinder-1.1.0.jar` *(ignore `*-sources.jar`)*.

---

## Version Summary
- **Minecraft:** `1.21.4`
- **Loader:** Fabric (`>=0.16.9`, tested with `0.17.3`)
- **Dependencies:** Fabric API (`>=0.114.0`, built against `0.119.4+1.21.4`), Java 21
- **Current Release:** `v1.1.0` — see `CHANGELOG.md`

## License
Released under the **MIT License** — see `LICENSE`.
