package io.github.adamboii404.drillsnbloom.machine;

/**
 * Machine performance. Higher tiers mine faster but have larger power demand.
 */
public enum DrillMachineTier {
    COPPER(1.45F, 0.70F, 32_000, 512),
    IRON(1.10F, 0.95F, 64_000, 768),
    DIAMOND(0.80F, 1.30F, 128_000, 1024),
    NETHERITE(0.60F, 1.80F, 256_000, 1024);

    private final float timeMultiplier;
    private final float energyMultiplier;
    private final int energyCapacity;
    private final int maxReceive;

    DrillMachineTier(float timeMultiplier, float energyMultiplier, int energyCapacity, int maxReceive) {
        this.timeMultiplier = timeMultiplier;
        this.energyMultiplier = energyMultiplier;
        this.energyCapacity = energyCapacity;
        this.maxReceive = maxReceive;
    }

    public float timeMultiplier() {
        return timeMultiplier;
    }

    public float energyMultiplier() {
        return energyMultiplier;
    }

    public int energyCapacity() {
        return energyCapacity;
    }

    public int maxReceive() {
        return maxReceive;
    }
}
