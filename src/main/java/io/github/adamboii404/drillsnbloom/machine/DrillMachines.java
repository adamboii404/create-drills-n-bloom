package io.github.adamboii404.drillsnbloom.machine;

import java.util.function.Supplier;

import io.github.adamboii404.drillsnbloom.DrillsNBloom;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registries for the four placeable, electrically powered bore drills.
 */
public final class DrillMachines {
    private DrillMachines() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DrillsNBloom.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DrillsNBloom.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DrillsNBloom.MOD_ID);

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<DrillMachineBlock> COPPER_MACHINE = BLOCKS.registerBlock(
            "copper_drill_machine", props -> new DrillMachineBlock(DrillMachineTier.COPPER, props), machineProperties());
    public static final DeferredBlock<DrillMachineBlock> IRON_MACHINE = BLOCKS.registerBlock(
            "iron_drill_machine", props -> new DrillMachineBlock(DrillMachineTier.IRON, props), machineProperties());
    public static final DeferredBlock<DrillMachineBlock> DIAMOND_MACHINE = BLOCKS.registerBlock(
            "diamond_drill_machine", props -> new DrillMachineBlock(DrillMachineTier.DIAMOND, props), machineProperties());
    public static final DeferredBlock<DrillMachineBlock> NETHERITE_MACHINE = BLOCKS.registerBlock(
            "netherite_drill_machine", props -> new DrillMachineBlock(DrillMachineTier.NETHERITE, props), machineProperties());

    public static final DeferredItem<?> COPPER_MACHINE_ITEM = ITEMS.registerSimpleBlockItem("copper_drill_machine", COPPER_MACHINE);
    public static final DeferredItem<?> IRON_MACHINE_ITEM = ITEMS.registerSimpleBlockItem("iron_drill_machine", IRON_MACHINE);
    public static final DeferredItem<?> DIAMOND_MACHINE_ITEM = ITEMS.registerSimpleBlockItem("diamond_drill_machine", DIAMOND_MACHINE);
    public static final DeferredItem<?> NETHERITE_MACHINE_ITEM = ITEMS.registerSimpleBlockItem("netherite_drill_machine", NETHERITE_MACHINE);

    public static final Supplier<BlockEntityType<DrillMachineBlockEntity>> DRILL_MACHINE_ENTITY =
            BLOCK_ENTITY_TYPES.register("drill_machine", () -> BlockEntityType.Builder.of(
                    DrillMachineBlockEntity::new,
                    COPPER_MACHINE.get(), IRON_MACHINE.get(), DIAMOND_MACHINE.get(), NETHERITE_MACHINE.get()
            ).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                DRILL_MACHINE_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getEnergyStorage()
        );
    }
}
