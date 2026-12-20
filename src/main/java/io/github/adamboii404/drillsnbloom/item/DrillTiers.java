package io.github.adamboii404.drillsnbloom.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Ingredient;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.neoforged.neoforge.common.SimpleTier;

/**
 * The drill tiers deliberately follow Minecraft's normal harvest levels,
 * while increasing durability and mining speed at each step.
 */
public final class DrillTiers {
    private DrillTiers() {
    }

    public static final Tier COPPER = new SimpleTier(
            BlockTags.INCORRECT_FOR_STONE_TOOL,
            220,
            5.5F,
            1.5F,
            14,
            () -> Ingredient.of(Items.COPPER_INGOT)
    );

    public static final Tier IRON = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            550,
            8.0F,
            2.0F,
            14,
            () -> Ingredient.of(Items.IRON_INGOT)
    );

    public static final Tier DIAMOND = new SimpleTier(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            1900,
            11.0F,
            2.5F,
            10,
            () -> Ingredient.of(Items.DIAMOND)
    );

    public static final Tier NETHERITE = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            2400,
            14.0F,
            3.0F,
            15,
            () -> Ingredient.of(Items.NETHERITE_INGOT)
    );
}
