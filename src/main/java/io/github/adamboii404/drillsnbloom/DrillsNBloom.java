package io.github.adamboii404.drillsnbloom;

import io.github.adamboii404.drillsnbloom.item.DrillItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Drills N' Bloom: a Create and Create: New Age companion mod.
 */
@Mod(DrillsNBloom.MOD_ID)
public final class DrillsNBloom {
    public static final String MOD_ID = "drillsnbloom";

    public DrillsNBloom(IEventBus modEventBus, ModContainer modContainer) {
        DrillItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::addCreativeTabItems);
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DrillItems.COPPER_DRILL);
            event.accept(DrillItems.IRON_DRILL);
            event.accept(DrillItems.DIAMOND_DRILL);
            event.accept(DrillItems.NETHERITE_DRILL);
        }
    }
}
