package io.github.adamboii404.drillsnbloom;

import io.github.adamboii404.drillsnbloom.item.DrillItems;
import io.github.adamboii404.drillsnbloom.machine.DrillMachines;
import io.github.adamboii404.drillsnbloom.machine.DrillMenus;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Drills N' Bloom: powered mining machines for Create and Create: New Age.
 */
@Mod(DrillsNBloom.MOD_ID)
public final class DrillsNBloom {
    public static final String MOD_ID = "drillsnbloom";

    public DrillsNBloom(IEventBus modEventBus, ModContainer modContainer) {
        DrillItems.ITEMS.register(modEventBus);
        DrillMachines.register(modEventBus);
        DrillMenus.register(modEventBus);
        modEventBus.addListener(this::addCreativeTabItems);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        DrillMachines.registerCapabilities(event);
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DrillItems.COPPER_DRILL);
            event.accept(DrillItems.IRON_DRILL);
            event.accept(DrillItems.DIAMOND_DRILL);
            event.accept(DrillItems.NETHERITE_DRILL);
            event.accept(DrillMachines.COPPER_MACHINE_ITEM);
            event.accept(DrillMachines.IRON_MACHINE_ITEM);
            event.accept(DrillMachines.DIAMOND_MACHINE_ITEM);
            event.accept(DrillMachines.NETHERITE_MACHINE_ITEM);
        }
    }
}
