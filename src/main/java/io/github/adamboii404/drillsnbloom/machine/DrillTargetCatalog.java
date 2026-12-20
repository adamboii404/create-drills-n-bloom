package io.github.adamboii404.drillsnbloom.machine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Shared deterministic target catalogue. Its Auto mode selects a random material
 * each cycle; it also includes common materials and tagged modded ores.
 */
public final class DrillTargetCatalog {
    private static final TagKey<Block> COMMON_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> FORGE_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores"));
    private static final TagKey<Block> NEOFORGE_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores"));

    private DrillTargetCatalog() {
    }

    public static List<Block> getTargets() {
        Set<Block> targets = new LinkedHashSet<>();
        targets.add(Blocks.STONE);
        targets.add(Blocks.DEEPSLATE);
        targets.add(Blocks.COBBLED_DEEPSLATE);
        targets.add(Blocks.COAL_BLOCK);
        targets.add(Blocks.COAL_ORE);
        targets.add(Blocks.DEEPSLATE_COAL_ORE);
        targets.add(Blocks.COPPER_ORE);
        targets.add(Blocks.DEEPSLATE_COPPER_ORE);
        targets.add(Blocks.IRON_ORE);
        targets.add(Blocks.DEEPSLATE_IRON_ORE);
        targets.add(Blocks.GOLD_ORE);
        targets.add(Blocks.DEEPSLATE_GOLD_ORE);
        targets.add(Blocks.REDSTONE_ORE);
        targets.add(Blocks.DEEPSLATE_REDSTONE_ORE);
        targets.add(Blocks.LAPIS_ORE);
        targets.add(Blocks.DEEPSLATE_LAPIS_ORE);
        targets.add(Blocks.DIAMOND_ORE);
        targets.add(Blocks.DEEPSLATE_DIAMOND_ORE);
        targets.add(Blocks.EMERALD_ORE);
        targets.add(Blocks.DEEPSLATE_EMERALD_ORE);
        targets.add(Blocks.NETHER_QUARTZ_ORE);
        targets.add(Blocks.NETHER_GOLD_ORE);
        targets.add(Blocks.ANCIENT_DEBRIS);

        List<Block> moddedOres = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            var state = block.defaultBlockState();
            if (state.is(COMMON_ORES) || state.is(FORGE_ORES) || state.is(NEOFORGE_ORES)) {
                moddedOres.add(block);
            }
        }
        moddedOres.sort(Comparator.comparing(block -> BuiltInRegistries.BLOCK.getKey(block).toString()));
        targets.addAll(moddedOres);

        List<Block> result = new ArrayList<>();
        result.add(Blocks.AIR); // Index zero means Any Block.
        result.addAll(targets);
        return List.copyOf(result);
    }

    public static Block getTarget(int index) {
        List<Block> targets = getTargets();
        return targets.get(Math.floorMod(index, targets.size()));
    }

    public static int getTargetCount() {
        return getTargets().size();
    }

    /**
     * Returns an index for a random ore target, excluding stone and other
     * non-ore materials while retaining tagged modded ores.
     */
    public static int getRandomOreIndex(RandomSource random) {
        List<Block> targets = getTargets();
        List<Integer> oreIndices = new ArrayList<>();

        for (int index = 1; index < targets.size(); index++) {
            Block block = targets.get(index);
            String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
            boolean taggedOre = block.defaultBlockState().is(COMMON_ORES)
                    || block.defaultBlockState().is(FORGE_ORES)
                    || block.defaultBlockState().is(NEOFORGE_ORES);
            if (taggedOre || path.endsWith("_ore") || path.equals("ancient_debris")) {
                oreIndices.add(index);
            }
        }

        return oreIndices.isEmpty() ? 1 : oreIndices.get(random.nextInt(oreIndices.size()));
    }

    public static String getTargetId(int index) {
        Block block = getTarget(index);
        return block == Blocks.AIR ? "any" : BuiltInRegistries.BLOCK.getKey(block).toString();
    }
}
