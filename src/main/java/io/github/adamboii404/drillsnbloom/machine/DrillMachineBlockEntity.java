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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * A powered, directional bore drill. It mines a straight tunnel in front of
 * itself, returning all drops to the machine's output face.
 *
 * New Age electrical connectors can be mounted directly onto any face of this
 * block. The connector sees the NeoForge energy capability registered by
 * DrillMachines and feeds the internal buffer through its wire network.
 */
public final class DrillMachineBlockEntity extends BlockEntity {
    private static final int MAX_BORE_DEPTH = 64;

    private static final TagKey<Block> COMMON_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> FORGE_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores"));
    private static final TagKey<Block> NEOFORGE_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores"));

    private final MachineEnergyStorage energy;

    private boolean running = true;
    private int boreDepth = 1;
    private int progressTicks = 0;
    private String progressBlockId = "";

    public DrillMachineBlockEntity(BlockPos pos, BlockState state) {
        super(DrillMachines.DRILL_MACHINE_ENTITY.get(), pos, state);
        DrillMachineTier tier = getTier(state);
        this.energy = new MachineEnergyStorage(tier.energyCapacity(), tier.maxReceive());
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public void toggleRunning() {
        running = !running;
        setChanged();
    }

    public void resetBore() {
        boreDepth = 1;
        progressTicks = 0;
        progressBlockId = "";
        running = true;
        setChanged();
    }

    public Component getStatusMessage(String prefix) {
        String state = running ? "RUNNING" : "PAUSED";
        String extra = prefix.isEmpty() ? "" : prefix + " | ";
        return Component.literal(extra + state + " | Bore: " + boreDepth + "/" + MAX_BORE_DEPTH
                + " | Energy: " + energy.getEnergyStored() + "/" + energy.getMaxEnergyStored() + " FE");
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DrillMachineBlockEntity machine) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!machine.running || serverLevel.hasNeighborSignal(pos)) {
            return;
        }

        if (machine.boreDepth > MAX_BORE_DEPTH) {
            machine.running = false;
            machine.setChanged();
            return;
        }

        Direction facing = state.getValue(DrillMachineBlock.FACING);
        BlockPos targetPos = pos.relative(facing, machine.boreDepth);

        // Never force-load chunks. The drill waits until the next section is loaded.
        if (!serverLevel.hasChunkAt(targetPos)) {
            return;
        }

        BlockState targetState = serverLevel.getBlockState(targetPos);
        if (targetState.isAir()) {
            machine.advanceBore();
            return;
        }

        // Containers and other block entities are deliberately protected.
        if (targetState.hasBlockEntity() || targetState.getDestroySpeed(serverLevel, targetPos) < 0) {
            machine.running = false;
            machine.setChanged();
            return;
        }

        ResourceLocation targetId = BuiltInRegistries.BLOCK.getKey(targetState.getBlock());
        String targetKey = targetId.toString();
        if (!targetKey.equals(machine.progressBlockId)) {
            machine.progressBlockId = targetKey;
            machine.progressTicks = 0;
        }

        MiningProfile profile = MiningProfile.forBlock(targetState, targetId);
        DrillMachineTier tier = getTier(state);
        int requiredTicks = Math.max(1, (int) Math.ceil(profile.ticks * tier.timeMultiplier()));
        int energyPerTick = Math.max(1, (int) Math.ceil(profile.energyPerTick * tier.energyMultiplier()));

        if (!machine.energy.consume(energyPerTick)) {
            return;
        }

        machine.progressTicks++;
        if (machine.progressTicks >= requiredTicks) {
            machine.mineTarget(serverLevel, targetPos, targetState, facing);
        } else if (machine.progressTicks % 10 == 0) {
            machine.setChanged();
        }
    }

    private void mineTarget(ServerLevel level, BlockPos targetPos, BlockState targetState, Direction facing) {
        ItemStack tool = getMiningTool(getTier(getBlockState()));
        List<ItemStack> drops = Block.getDrops(
                targetState, level, targetPos, level.getBlockEntity(targetPos), null, tool
        );

        // The bore advances from the machine, but all drops are delivered at its output face.
        level.setBlock(targetPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        BlockPos outputPos = worldPosition.relative(facing);
        Vec3 output = Vec3.atCenterOf(outputPos).add(0, 0.25, 0);

        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(level, output.x, output.y, output.z, drop);
                itemEntity.setDefaultPickUpDelay();
                itemEntity.setDeltaMovement(
                        facing.getStepX() * 0.08D,
                        0.12D,
                        facing.getStepZ() * 0.08D
                );
                level.addFreshEntity(itemEntity);
            }
        }

        level.playSound(null, outputPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.6F, 0.85F);
        advanceBore();
    }

    private void advanceBore() {
        boreDepth++;
        progressTicks = 0;
        progressBlockId = "";
        if (boreDepth > MAX_BORE_DEPTH) {
            running = false;
        }
        setChanged();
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
        tag.putInt("BoreDepth", boreDepth);
        tag.putInt("ProgressTicks", progressTicks);
        tag.putString("ProgressBlockId", progressBlockId);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setStored(tag.getInt("Energy"));
        running = !tag.contains("Running") || tag.getBoolean("Running");
        boreDepth = Math.max(1, tag.getInt("BoreDepth"));
        progressTicks = Math.max(0, tag.getInt("ProgressTicks"));
        progressBlockId = tag.getString("ProgressBlockId");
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
            boolean taggedOre = state.is(COMMON_ORES) || state.is(FORGE_ORES) || state.is(NEOFORGE_ORES);
            boolean namedOre = path.startsWith("ore_") || path.contains("_ore") || path.endsWith("ore")
                    || path.equals("ancient_debris");

            if (!taggedOre && !namedOre) {
                return new MiningProfile(12, 5);
            }

            // Rare and modded high-value ores take longer and draw more FE per tick.
            if (containsAny(path, "ancient_debris", "diamond", "emerald", "uranium", "uraninite",
                    "iridium", "platinum", "tungsten", "netherite", "thorium", "debris")) {
                return new MiningProfile(110, 112);
            }
            if (containsAny(path, "gold", "redstone", "lapis", "quartz", "amethyst", "silver",
                    "lead", "zinc", "nickel", "cobalt", "tin", "osmium")) {
                return new MiningProfile(58, 48);
            }
            if (id.getNamespace().equals("minecraft")) {
                return new MiningProfile(34, 20);
            }
            // Unclassified third-party ores default to the middle tier, never to a free mine.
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
