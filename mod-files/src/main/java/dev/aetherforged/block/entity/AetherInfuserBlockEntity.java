package dev.aetherforged.block.entity;

import dev.aetherforged.block.AetherInfuserBlock;
import dev.aetherforged.menu.AetherInfuserMenu;
import dev.aetherforged.recipe.AetherInfuserRecipe;
import dev.aetherforged.recipe.AetherInfuserRecipeInput;
import dev.aetherforged.registry.ModBlockEntities;
import dev.aetherforged.registry.ModRecipes;
import dev.aetherforged.util.SideConfig;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class AetherInfuserBlockEntity extends BlockEntity implements MenuProvider, SideConfig.Configurable {
    public static final int CAPACITY = 50_000;
    public static final int MAX_RECEIVE = 5_000;

    public static final int SLOT_VESSEL = 0;
    public static final int SLOT_CATALYST = 1;
    public static final int SLOT_OUTPUT = 2;

    private static final SideConfig.SideMode[] ALLOWED_MODES = {
            SideConfig.SideMode.NONE,
            SideConfig.SideMode.INPUT,
            SideConfig.SideMode.OUTPUT,
            SideConfig.SideMode.BOTH
    };

    private int progress = 0;
    private int maxProgress = 100;
    private final SideConfig sideConfig = new SideConfig(SideConfig.SideMode.INPUT);
    private final IItemHandler[] sidedItemHandlers = new IItemHandler[6];

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final EnergyStorage energyStorage = new EnergyStorage(CAPACITY, MAX_RECEIVE, 0) {
        @Override
        public boolean canExtract() {
            return false;
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() & 0xFFFF;
                case 1 -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case 2 -> CAPACITY & 0xFFFF;
                case 3 -> (CAPACITY >>> 16) & 0xFFFF;
                case 4 -> progress;
                case 5 -> maxProgress;
                case 6 -> sideConfig.pack();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 7;
        }
    };

    public AetherInfuserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_INFUSER.get(), pos, state);
        for (Direction dir : Direction.values()) {
            this.sidedItemHandlers[dir.ordinal()] = new SidedItemHandler(dir);
        }
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        if (side == null) {
            return itemHandler;
        }
        if (sideConfig.getMode(side) == SideConfig.SideMode.NONE) {
            return null;
        }
        return sidedItemHandlers[side.ordinal()];
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side != null && !sideConfig.getMode(side).allowsInput()) {
            return null;
        }
        return energyStorage;
    }

    @Override
    public SideConfig getSideConfig() {
        return sideConfig;
    }

    @Override
    public Direction getFacing() {
        BlockState state = getBlockState();
        if (state.hasProperty(AetherInfuserBlock.FACING)) {
            return state.getValue(AetherInfuserBlock.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public SideConfig.SideMode[] getAllowedSideModes() {
        return ALLOWED_MODES;
    }

    @Override
    public void onSideConfigChanged(Direction worldSide) {
        setChanged();
        if (this.level != null) {
            this.level.invalidateCapabilities(this.worldPosition);
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    private void consumeEnergyInternal(int amount) {
        int current = energyStorage.getEnergyStored();
        int next = Math.max(0, current - amount);
        CompoundTag tag = new CompoundTag();
        tag.putInt("Energy", next);
        if (this.level != null) {
            energyStorage.deserializeNBT(this.level.registryAccess(), tag.get("Energy"));
        }
    }

    private boolean canAcceptOutput(ItemStack result) {
        ItemStack existing = itemHandler.getStackInSlot(SLOT_OUTPUT);
        if (existing.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(existing, result)) {
            return false;
        }
        return existing.getCount() + result.getCount() <= existing.getMaxStackSize();
    }

    private void ejectOutputItems(Level level, BlockPos pos) {
        ItemStack output = itemHandler.getStackInSlot(SLOT_OUTPUT);
        if (output.isEmpty()) {
            return;
        }
        for (Direction dir : Direction.values()) {
            if (!sideConfig.getMode(dir).allowsOutput()) {
                continue;
            }
            output = itemHandler.getStackInSlot(SLOT_OUTPUT);
            if (output.isEmpty()) {
                break;
            }
            BlockPos targetPos = pos.relative(dir);
            IItemHandler neighbor = level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, dir.getOpposite());
            if (neighbor != null) {
                ItemStack toInsert = output.copy();
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(neighbor, toInsert, false);
                if (remainder.getCount() != output.getCount()) {
                    itemHandler.setStackInSlot(SLOT_OUTPUT, remainder);
                    setChanged();
                }
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherInfuserBlockEntity be) {
        boolean dirty = false;
        boolean wasLit = state.getValue(AetherInfuserBlock.LIT);
        boolean active = false;

        ItemStack vessel = be.itemHandler.getStackInSlot(SLOT_VESSEL);
        ItemStack catalyst = be.itemHandler.getStackInSlot(SLOT_CATALYST);

        if (!vessel.isEmpty() && !catalyst.isEmpty() && level instanceof ServerLevel serverLevel) {
            AetherInfuserRecipeInput input = new AetherInfuserRecipeInput(vessel, catalyst);
            Optional<RecipeHolder<AetherInfuserRecipe>> match =
                    serverLevel.recipeAccess().getRecipeFor(ModRecipes.AETHER_INFUSER_TYPE.get(), input, serverLevel);

            if (match.isPresent()) {
                AetherInfuserRecipe recipe = match.get().value();
                ItemStack result = recipe.result();
                if (be.canAcceptOutput(result)) {
                    be.maxProgress = Math.max(1, recipe.processTime());
                    int energyPerTick = Math.max(1, (int) Math.ceil((double) recipe.energy() / be.maxProgress));
                    if (be.energyStorage.getEnergyStored() >= energyPerTick) {
                        be.consumeEnergyInternal(energyPerTick);
                        be.progress++;
                        active = true;
                        dirty = true;

                        if (be.progress >= be.maxProgress) {
                            be.itemHandler.extractItem(SLOT_VESSEL, 1, false);
                            be.itemHandler.extractItem(SLOT_CATALYST, 1, false);
                            ItemStack existing = be.itemHandler.getStackInSlot(SLOT_OUTPUT);
                            if (existing.isEmpty()) {
                                be.itemHandler.setStackInSlot(SLOT_OUTPUT, result.copy());
                            } else {
                                existing.grow(result.getCount());
                                be.itemHandler.setStackInSlot(SLOT_OUTPUT, existing);
                            }
                            be.progress = 0;
                        }
                    }
                } else if (be.progress > 0) {
                    be.progress = 0;
                    dirty = true;
                }
            } else if (be.progress > 0) {
                be.progress = 0;
                dirty = true;
            }
        } else if (be.progress > 0) {
            be.progress = 0;
            dirty = true;
        }

        if (be.sideConfig.isAutoEject()) {
            be.ejectOutputItems(level, pos);
        }

        if (wasLit != active) {
            level.setBlock(pos, state.setValue(AetherInfuserBlock.LIT, active), Block.UPDATE_ALL);
            dirty = true;
        }

        if (dirty) {
            be.setChanged();
        }
    }

    private class SidedItemHandler implements IItemHandler {
        private final Direction side;

        private SidedItemHandler(Direction side) {
            this.side = side;
        }

        @Override
        public int getSlots() {
            return itemHandler.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return itemHandler.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!sideConfig.getMode(side).allowsInput() || slot == SLOT_OUTPUT) {
                return stack;
            }
            return itemHandler.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!sideConfig.getMode(side).allowsOutput() || slot != SLOT_OUTPUT) {
                return ItemStack.EMPTY;
            }
            return itemHandler.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return itemHandler.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot != SLOT_OUTPUT && sideConfig.getMode(side).allowsInput();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", itemHandler.serializeNBT(registries));
        tag.put("Energy", energyStorage.serializeNBT(registries));
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        sideConfig.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("Energy")) {
            energyStorage.deserializeNBT(registries, tag.get("Energy"));
        }
        progress = tag.getInt("Progress");
        if (tag.contains("MaxProgress")) {
            maxProgress = Math.max(1, tag.getInt("MaxProgress"));
        }
        sideConfig.load(tag);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.aetherforged.aether_infuser");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AetherInfuserMenu(containerId, playerInventory, this, this.data);
    }
}
