# AGENTS.md

Concise technical guide for AI agents and contributors working on **Aetherforged** (a magic-meets-tech Minecraft mod using NeoForge Energy / FE). Keep this file architecture-focused—do **not** list individual items, blocks, or recipes here to avoid stale docs and token waste.

## Branches

- **`1.21.1-NeoForge`** (default) — Active development (Minecraft `1.21.1`, NeoForge `21.1.268`).
- **`1.21.4-NeoForge`** — Mirror branch (Minecraft `1.21.4`, NeoForge `21.4.136`). Keep features in sync with API adaptations below.
- **`LEGACY-1.21.4-Fabric`** — Archived legacy Fabric edition (`beta-0.1.0`). Do not develop here.

## Repository Layout

All mod source lives under `mod-files/`:

```text
mod-files/
  build.gradle              # Reads mod_version from gradle.properties
  gradle.properties         # Versions, mod_id, NeoForge pins
  scripts/
    generate_textures.py    # Decodes .b64 -> .png during builds
    png_to_b64.py           # Standalone helper (PNG -> .b64) for humans
    textures_b64/textures/  # Base64-encoded 16x16 textures (block/, item/)
  src/main/java/dev/aetherforged/
    AetherforgedMod.java    # Mod entrypoint, creative tabs, capabilities, payloads, client screens
    block/                  # Block classes
    block/entity/           # BlockEntities (ticking, FE/item caps, NBT)
    client/                 # Procedural GUI screens & SideConfigOverlay
    item/                   # Custom items (e.g., wrench, utilities)
    menu/                   # AbstractContainerMenu + ContainerData sync
    network/                # C2S NeoForge CustomPacketPayload records
    recipe/                 # Custom Recipe / RecipeInput classes
    registry/               # DeferredRegister classes (Blocks, Items, BlockEntities, Menus, Recipes)
    util/                   # Shared helpers (SideConfig)
  src/main/resources/
    META-INF/neoforge.mods.toml
    assets/aetherforged/    # blockstates, items/, lang/, models/
    data/                   # recipes, loot_table, tags, worldgen, neoforge/biome_modifier
```

## Build & Texture Pipeline

- **No binary PNGs in Git**: textures are stored as base64 `.b64` text files in `mod-files/scripts/textures_b64/textures/{block,item}/` so text-only/agentic workflows can add or update them.
- `scripts/generate_textures.py` decodes `.b64` files into `assets/aetherforged/textures/...` during GitHub Actions builds.
- `scripts/png_to_b64.py` is **not** part of the build; it exists for the author to convert hand-drawn PNGs back into `.b64`.
- **`neoforge.mods.toml` uses concrete values** (not `${...}` placeholders) to prevent pre-load crashes on NeoForge. Whenever bumping `mod_version` in `gradle.properties`, update `version="..."` in `neoforge.mods.toml` to match.
- `.github/workflows/` may be protected from some automated GitHub integrations (`403`); avoid unnecessary edits there.

## How Key Custom Systems Work

### 1. Sided I/O & Auto-Eject (`util/SideConfig.java`, `client/SideConfigOverlay.java`)
- Used by machines/storage blocks implementing `SideConfig.Configurable`.
- Maps a block's horizontal `FACING` to **relative sides** (`FRONT`, `BACK`, `LEFT`, `RIGHT`, `TOP`, `BOTTOM`) and converts to/from world `Direction`.
- `SideMode` enum: `NONE` (`Off`), `INPUT` (`In`), `OUTPUT` (`Out`), `BOTH` (`I/O`).
- **Sync format (`pack()`):** 13-bit int safe for 16-bit `ContainerData`:
  - Bits `0..11`: 6 sides × 2 bits each.
  - Bit `12` (`1 << 12`): `autoEject` boolean (default `true`).
- **Client → Server:** `CycleSideConfigPayload` (`aetherforged:cycle_side_config`) and `ToggleAutoEjectPayload` (`aetherforged:toggle_auto_eject`), registered on `RegisterPayloadHandlersEvent` (`registrar("1")`).
- On any change, block entities call `setChanged()`, `level.invalidateCapabilities(pos)`, and `level.updateNeighborsAt(...)` so pipes/cables re-query immediately.

### 2. Cable Loop Prevention & Wrench Blocking (`block/entity/AetherCableBlockEntity.java`)
- **`blockedMask`**: 6-bit integer persisted in NBT as `BlockedMask`. When a side is blocked via the wrench, `getEnergyStorage(side)` returns `null` and the wrench mirrors the bit on the adjacent cable (if present), invalidating capabilities on both positions.
- **Anti-ping-pong:** Each cable side uses a `SidedEnergyWrapper` and an `inputCooldown[6]` array (`INPUT_LOCK_TICKS`). Receiving FE on side `s` locks pushing back out of side `s` briefly so adjacent cables don't bounce energy in a loop.

### 3. Procedural Machine GUIs (`client/*Screen.java`)
- Screens draw panels, slots, progress bars, FE bars, and `SideConfigOverlay` directly with `GuiGraphics.fill(...)`—no GUI background PNGs needed.
- Menus split 32-bit FE integers into two 16-bit `ContainerData` slots (low/high 16 bits) to prevent vanilla short truncation.

### 4. Custom Recipes (`recipe/`, `registry/ModRecipes.java`)
- Custom machine recipes live under `data/aetherforged/recipe/` with a matching `RecipeType` and `RecipeSerializer`.
- **Convention:** Only add recipes the user explicitly specifies; do not invent extra/placeholder recipes.

## `1.21.1` vs `1.21.4` NeoForge API Differences

When mirroring changes from `1.21.1-NeoForge` to `1.21.4-NeoForge`, adapt these breaking APIs:

| Area | `1.21.1-NeoForge` | `1.21.4-NeoForge` |
|---|---|---|
| `ModBlockEntities` | `BlockEntityType.Builder.of(...).build(null)` | `new BlockEntityType<>(factory, blocks...)` |
| `Item#useOn` return | `InteractionResult.sidedSuccess(level.isClientSide())` | `InteractionResult.SUCCESS` |
| `Block#updateShape` | Standard 6-param signature | 8-param (`LevelReader`, `ScheduledTickAccess`, ..., `RandomSource`) |
| `Block#neighborChanged` | Standard 6-param (`BlockPos fromPos`) | Uses `@Nullable Orientation` |
| Item models | Only `models/item/*.json` | Also requires `assets/aetherforged/items/*.json` |
| Recipe JSON ingredients | Object (`{"item": "mod:id"}`) | Plain string (`"mod:id"`) |
| Custom `Recipe` class | `Ingredient.CODEC_NONEMPTY`, `canCraftInDimensions`, `getResultItem` | `Ingredient.CODEC`, `isSpecial()`, `placementInfo()`, `recipeBookCategory()` (registered in `Registries.RECIPE_BOOK_CATEGORY`) |
| Recipe lookup | `level.getRecipeManager().getRecipeFor(...)` | `serverLevel.recipeAccess().getRecipeFor(...)` |

## Development Conventions

- Keep commits minimal and scoped to the request.
- Treat `1.21.1-NeoForge` as the source of truth unless the user explicitly targets `1.21.4-NeoForge`.
- Verify JSON syntax and Java `1.21.x` method signatures before pushing, since the author tests builds on mobile (ZalithLauncher) without a local IDE.
- For optional integrations (e.g., JEI), use `compileOnly` dependencies so the mod never hard-crashes when the optional mod is absent.
