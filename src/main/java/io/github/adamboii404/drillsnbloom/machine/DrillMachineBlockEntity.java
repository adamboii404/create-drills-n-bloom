package io.github.adamboii404.drillsnbloom.machine;

import java.util.List;
import java.util.Locale;

import io.github.adamboii404.drillsnbloom.item.DrillItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Powered virtual ore extractor with a persistent 9-slot output buffer.
 * Selected materials are processed into their normal loot without changing
 * terrain. A dropper directly below automatically receives stored items.
 */
public final class DrillMachineBlockEntity extends BlockEntity {

    private static final TagKey<Block> COMMON_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> FORGE_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores"));
    private static final TagKey<Block> NEOFORGE_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores"));

    private final MachineEnergyStorage energy;
    private final SimpleContainer inventory = new SimpleContainer(9) {
        @Override
        public void setChanged() {
            super.setChanged();
            DrillMachineBlockEntity.this.setChanged();
        }
    };

    private boolean running = true;
    private int activeTargetIndex = -1;
    private int progressTicks = 0;
    private int currentRequiredTicks = 1;
    private int powerMode = 1;
    private int targetIndex = 0;
    private int clientAnimationTicks = 0;
    private String progressBlockId = "";

    public DrillMachineBlockEntity(BlockPos pos, BlockState state) {
        super(DrillMachines.DRILL_MACHINE_ENTITY.get(), pos, state);
        DrillMachineTier tier = getTier(state);
        this.energy = new MachineEnergyStorage(tier.energyCapacity(), tier.maxReceive());
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public SimpleContainer getInventory() {
        return inventory;
    }

    public boolean isRunning() {
        return running;
    }

    public int getClientAnimationTicks() {
        return clientAnimationTicks;
    }

    public void clientTick() {
        if (running) {
            clientAnimationTicks++;
        }
    }

    public void toggleRunning() {
        running = !running;
        syncClientState();
    }

    public void resetCycle() {
        progressTicks = 0;
        currentRequiredTicks = 1;
        progressBlockId = "";
        activeTargetIndex = -1;
        running = true;
        syncClientState();
    }

    public void setPowerMode(int mode) {
        powerMode = Math.floorMod(mode, DrillPowerMode.values().length);
        syncClientState();
    }

    public void cycleTarget(int direction) {
        targetIndex = Math.floorMod(targetIndex + direction, DrillTargetCatalog.getTargetCount());
        progressTicks = 0;
        progressBlockId = "";
        activeTargetIndex = -1;
        syncClientState();
    }

    public Block getSelectedTarget() {
        return DrillTargetCatalog.getTarget(targetIndex);
    }

    public ContainerData getMenuData() {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> powerMode;
                    case 1 -> targetIndex;
                    case 2 -> energy.getEnergyStored();
                    case 3 -> energy.getMaxEnergyStored();
                    case 4 -> progressTicks;
                    case 5 -> currentRequiredTicks;
                    case 6 -> running ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                // The server owns all settings; client values are display-only.
            }

            @Override
            public int getCount() {
                return 7;
            }
        };
    }

    private void syncClientState() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DrillMachineBlockEntity machine) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // Export is independent of the drill's running state, so a paused/full
        // machine can continue emptying its buffer into the dropper below.
        machine.transferToDropper(serverLevel);

        if (!machine.running || serverLevel.hasNeighborSignal(pos)) {
            return;
        }

        // Select a resource to synthesize. "Any Block" chooses a random
        // material from the catalogue each cycle; fixed targets stay selected.
        Block targetBlock = machine.getSelectedTarget();
        if (targetBlock == Blocks.AIR) {
            if (machine.activeTargetIndex < 1
                    || machine.activeTargetIndex >= DrillTargetCatalog.getTargetCount()) {
                machine.activeTargetIndex = DrillTargetCatalog.getRandomOreIndex(serverLevel.random);
            }
            targetBlock = DrillTargetCatalog.getTarget(machine.activeTargetIndex);
        } else {
            machine.activeTargetIndex = machine.targetIndex;
        }

        ResourceLocation targetId = BuiltInRegistries.BLOCK.getKey(targetBlock);
        String targetKey = targetId.toString();
        if (!targetKey.equals(machine.progressBlockId)) {
            machine.progressBlockId = targetKey;
            machine.progressTicks = 0;
        }

        // Evaluate the selected block's loot table with a max-tier virtual
        // tool so every machine tier can extract every catalogue ore. Tier
        // balance is handled by processing time and FE cost, not tool gating.
        BlockState targetState = targetBlock.defaultBlockState();
        MiningProfile profile = MiningProfile.forBlock(targetState, targetId);
        DrillMachineTier tier = getTier(state);
        DrillPowerMode mode = DrillPowerMode.byId(machine.powerMode);
        int requiredTicks = Math.max(1,
                (int) Math.ceil(profile.ticks * tier.timeMultiplier() * mode.timeMultiplier()));
        int energyPerTick = Math.max(1,
                (int) Math.ceil(profile.energyPerTick * tier.energyMultiplier() * mode.energyMultiplier()));

        machine.currentRequiredTicks = requiredTicks;
        if (!machine.energy.consume(energyPerTick)) {
            return;
        }

        machine.progressTicks++;
        if (machine.progressTicks >= requiredTicks) {
            machine.generateTarget(serverLevel, targetBlock);
        } else if (machine.progressTicks % 10 == 0) {
            machine.setChanged();
        }
    }

    private void generateTarget(ServerLevel level, Block targetBlock) {
        BlockState generatedState = targetBlock.defaultBlockState();
        List<ItemStack> drops = Block.getDrops(
                generatedState,
                level,
                worldPosition,
                null,
                null,
                getMiningTool(DrillMachineTier.NETHERITE)
        );

        // Do not discard generated items if the output buffer is full.
        if (!canStoreDrops(drops)) {
            running = false;
            syncClientState();
            return;
        }

        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                inventory.addItem(drop.copy());
            }
        }

        // A short completion cue signals that a batch was generated.
        if (!drops.isEmpty()) {
            level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.BLOCKS, 0.35F, 1.35F);
        }

        progressTicks = 0;
        currentRequiredTicks = 1;
        progressBlockId = "";
        if (getSelectedTarget() == Blocks.AIR) {
            activeTargetIndex = -1;
        }
        syncClientState();
    }

    private boolean canStoreDrops(List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return true;
        }

        SimpleContainer simulated = new SimpleContainer(inventory.getContainerSize());
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            simulated.setItem(slot, inventory.getItem(slot).copy());
        }

        for (ItemStack drop : drops) {
            if (!drop.isEmpty() && !simulated.addItem(drop.copy()).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void transferToDropper(ServerLevel level) {
        BlockPos dropperPos = worldPosition.below();
        if (!level.getBlockState(dropperPos).is(Blocks.DROPPER)) {
            return;
        }

        BlockEntity below = level.getBlockEntity(dropperPos);
        if (!(below instanceof Container destination)) {
            return;
        }

        boolean transferred = false;
        for (int sourceSlot = 0; sourceSlot < inventory.getContainerSize(); sourceSlot++) {
            ItemStack source = inventory.getItem(sourceSlot);
            if (source.isEmpty()) {
                continue;
            }
            int originalCount = source.getCount();

            for (int targetSlot = 0; targetSlot < destination.getContainerSize() && !source.isEmpty(); targetSlot++) {
                if (!destination.canPlaceItem(targetSlot, source)) {
                    continue;
                }

                ItemStack existing = destination.getItem(targetSlot);
                int maxStackSize = Math.min(destination.getMaxStackSize(), source.getMaxStackSize());
                if (existing.isEmpty()) {
                    int moved = Math.min(source.getCount(), maxStackSize);
                    ItemStack inserted = source.copy();
                    inserted.setCount(moved);
                    destination.setItem(targetSlot, inserted);
                    source.shrink(moved);
                    transferred = true;
                } else if (ItemStack.isSameItemSameComponents(existing, source)) {
                    int available = Math.min(maxStackSize, existing.getMaxStackSize()) - existing.getCount();
                    if (available > 0) {
                        int moved = Math.min(source.getCount(), available);
                        existing.grow(moved);
                        source.shrink(moved);
                        transferred = true;
                    }
                }
            }

            if (source.getCount() != originalCount) {
                inventory.setItem(sourceSlot, source.isEmpty() ? ItemStack.EMPTY : source);
            }
        }

        if (transferred) {
            destination.setChanged();
            inventory.setChanged();
        }
    }

    private static DrillMachineTier getTier(BlockState state) {
        if (state.getBlock() instanceof DrillMachineBlock machineBlock) {
            return machineBlock.getTier();
        }
        return DrillMachineTier.COPPER;
    }

    private static ItemStack getMiningTool(DrillMachineTier tier) {
        return switch (tier) {
            case COPPER -> new ItemStack(DrillItems.COPPER_DRILL.get());
            case IRON -> new ItemStack(DrillItems.IRON_DRILL.get());
            case DIAMOND -> new ItemStack(DrillItems.DIAMOND_DRILL.get());
            case NETHERITE -> new ItemStack(DrillItems.NETHERITE_DRILL.get());
        };
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putBoolean("Running", running);
        tag.putInt("ActiveTargetIndex", activeTargetIndex);
        tag.putInt("ProgressTicks", progressTicks);
        tag.putInt("RequiredTicks", currentRequiredTicks);
        tag.putInt("PowerMode", powerMode);
        tag.putInt("TargetIndex", targetIndex);
        tag.putString("ProgressBlockId", progressBlockId);
        ContainerHelper.saveAllItems(tag, inventory.getItems(), registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setStored(tag.getInt("Energy"));
        running = !tag.contains("Running") || tag.getBoolean("Running");
        activeTargetIndex = tag.contains("ActiveTargetIndex") ? tag.getInt("ActiveTargetIndex") : -1;
        progressTicks = Math.max(0, tag.getInt("ProgressTicks"));
        currentRequiredTicks = Math.max(1, tag.getInt("RequiredTicks"));
        powerMode = Math.floorMod(tag.getInt("PowerMode"), DrillPowerMode.values().length);
        targetIndex = Math.floorMod(tag.getInt("TargetIndex"), DrillTargetCatalog.getTargetCount());
        progressBlockId = tag.getString("ProgressBlockId");
        ContainerHelper.loadAllItems(tag, inventory.getItems(), registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private static final class MiningProfile {
        private final int ticks;
        private final int energyPerTick;

        private MiningProfile(int ticks, int energyPerTick) {
            this.ticks = ticks;
            this.energyPerTick = energyPerTick;
        }

        private static MiningProfile forBlock(BlockState state, ResourceLocation id) {
            String path = id.getPath().toLowerCase(Locale.ROOT);

            if (state.is(Blocks.STONE)) {
                return new MiningProfile(8, 3);
            }
            if (state.is(Blocks.DEEPSLATE) || state.is(Blocks.COBBLED_DEEPSLATE)) {
                return new MiningProfile(15, 7);
            }

            boolean taggedOre = state.is(COMMON_ORES) || state.is(FORGE_ORES) || state.is(NEOFORGE_ORES);
            boolean namedOre = path.startsWith("ore_") || path.contains("_ore") || path.endsWith("ore")
                    || path.equals("ancient_debris");

            if (!taggedOre && !namedOre) {
                return new MiningProfile(12, 5);
            }

            if (containsAny(path, "ancient_debris", "diamond", "emerald", "uranium", "uraninite",
                    "iridium", "platinum", "tungsten", "netherite", "thorium", "debris")) {
                return new MiningProfile(110, 112);
            }
            if (containsAny(path, "gold", "redstone", "lapis", "quartz", "amethyst", "silver",
                    "lead", "zinc", "nickel", "cobalt", "tin", "osmium")) {
                return new MiningProfile(58, 48);
            }
            if (path.contains("coal") || path.contains("copper") || path.contains("iron")) {
                return new MiningProfile(34, 20);
            }
            if (id.getNamespace().equals("minecraft")) {
                return new MiningProfile(44, 28);
            }
            return new MiningProfile(64, 56);
        }

        private static boolean containsAny(String value, String... terms) {
            for (String term : terms) {
                if (value.contains(term)) {
                    return true;
                }
            }
            return false;
        }
    }

    private final class MachineEnergyStorage extends EnergyStorage {
        private MachineEnergyStorage(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0);
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int accepted = super.receiveEnergy(toReceive, simulate);
            if (accepted > 0 && !simulate) {
                DrillMachineBlockEntity.this.setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return 0;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }

        private boolean consume(int amount) {
            if (energy < amount) {
                return false;
            }
            energy -= amount;
            return true;
        }

        private void setStored(int amount) {
            energy = Math.max(0, Math.min(amount, capacity));
        }
    }
}
