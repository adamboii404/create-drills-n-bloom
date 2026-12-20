package io.github.adamboii404.drillsnbloom.machine;

/**
 * Machine performance and physical drill-head configuration.
 * Visual dimensions are intentionally different between tiers: higher tiers
 * grow from a single compact bit into a multi-head boring assembly.
 */
public enum DrillMachineTier {
    // time, FE/t multiplier, storage, receive, head count, blade count,
    // individual bit radius, head spacing, bit reach, rotation radians/tick
    COPPER(1.45F, 0.70F, 32_000, 512, 1, 3, 0.115F, 0.0F, 0.86F, 0.16F),
    IRON(1.10F, 0.95F, 64_000, 768, 1, 4, 0.165F, 0.0F, 1.08F, 0.24F),
    DIAMOND(0.80F, 1.30F, 128_000, 1024, 3, 5, 0.145F, 0.30F, 1.30F, 0.34F),
    NETHERITE(0.60F, 1.80F, 256_000, 1024, 5, 6, 0.185F, 0.39F, 1.58F, 0.46F);

    private final float timeMultiplier;
    private final float energyMultiplier;
    private final int energyCapacity;
    private final int maxReceive;
    private final int headCount;
    private final int bladeCount;
    private final float headRadius;
    private final float headSpacing;
    private final float drillReach;
    private final float rotationSpeed;

    DrillMachineTier(float timeMultiplier, float energyMultiplier, int energyCapacity, int maxReceive,
                     int headCount, int bladeCount, float headRadius, float headSpacing,
                     float drillReach, float rotationSpeed) {
        this.timeMultiplier = timeMultiplier;
        this.energyMultiplier = energyMultiplier;
        this.energyCapacity = energyCapacity;
        this.maxReceive = maxReceive;
        this.headCount = headCount;
        this.bladeCount = bladeCount;
        this.headRadius = headRadius;
        this.headSpacing = headSpacing;
        this.drillReach = drillReach;
        this.rotationSpeed = rotationSpeed;
    }

    public float timeMultiplier() { return timeMultiplier; }
    public float energyMultiplier() { return energyMultiplier; }
    public int energyCapacity() { return energyCapacity; }
    public int maxReceive() { return maxReceive; }
    public int headCount() { return headCount; }
    public int bladeCount() { return bladeCount; }
    public float headRadius() { return headRadius; }
    public float headSpacing() { return headSpacing; }
    public float drillReach() { return drillReach; }
    public float rotationSpeed() { return rotationSpeed; }
}
