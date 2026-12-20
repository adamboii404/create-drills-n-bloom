package io.github.adamboii404.drillsnbloom.client;

import io.github.adamboii404.drillsnbloom.DrillsNBloom;
import io.github.adamboii404.drillsnbloom.machine.DrillMachines;
import io.github.adamboii404.drillsnbloom.machine.DrillMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = DrillsNBloom.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DrillClientEvents {
    private DrillClientEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(DrillMenus.DRILL_CONTROL.get(), DrillControlScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DrillMachines.DRILL_MACHINE_ENTITY.get(), DrillMachineRenderer::new);
    }
}
