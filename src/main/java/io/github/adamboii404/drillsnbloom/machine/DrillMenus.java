package io.github.adamboii404.drillsnbloom.machine;

import java.util.function.Supplier;

import io.github.adamboii404.drillsnbloom.DrillsNBloom;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DrillMenus {
    private DrillMenus() {
    }

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, DrillsNBloom.MOD_ID);

    public static final Supplier<MenuType<DrillControlMenu>> DRILL_CONTROL =
            MENUS.register("drill_control", () ->
                    new MenuType<>(DrillControlMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
