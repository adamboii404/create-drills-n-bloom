package io.github.adamboii404.drillsnbloom.item;

import io.github.adamboii404.drillsnbloom.DrillsNBloom;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DrillItems {
    private DrillItems() {
    }

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(DrillsNBloom.MOD_ID);

    public static final DeferredItem<PickaxeItem> COPPER_DRILL =
            ITEMS.register("copper_drill", () -> createDrill(DrillTiers.COPPER, Rarity.COMMON));

    public static final DeferredItem<PickaxeItem> IRON_DRILL =
            ITEMS.register("iron_drill", () -> createDrill(DrillTiers.IRON, Rarity.UNCOMMON));

    public static final DeferredItem<PickaxeItem> DIAMOND_DRILL =
            ITEMS.register("diamond_drill", () -> createDrill(DrillTiers.DIAMOND, Rarity.RARE));

    public static final DeferredItem<PickaxeItem> NETHERITE_DRILL =
            ITEMS.register("netherite_drill", () -> createDrill(DrillTiers.NETHERITE, Rarity.EPIC));

    private static PickaxeItem createDrill(Tier tier, Rarity rarity) {
        return new PickaxeItem(
                tier,
                new Item.Properties()
                        .rarity(rarity)
                        .attributes(DiggerItem.createAttributes(tier, 1.0F, -2.8F))
        );
    }
}
