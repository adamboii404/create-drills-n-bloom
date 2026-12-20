package io.github.adamboii404.drillsnbloom.machine;

/**
 * Four operator-selectable electrical profiles. Faster profiles spend more FE.
 */
public enum DrillPowerMode {
    ECO("ECO", 1.55F, 0.60F),
    STANDARD("STANDARD", 1.00F, 1.00F),
    TURBO("TURBO", 0.78F, 1.45F),
    OVERDRIVE("OVERDRIVE", 0.58F, 2.10F);

    private final String label;
    private final float timeMultiplier;
    private final float energyMultiplier;

    DrillPowerMode(String label, float timeMultiplier, float energyMultiplier) {
        this.label = label;
        this.timeMultiplier = timeMultiplier;
        this.energyMultiplier = energyMultiplier;
    }

    public String label() {
        return label;
    }

    public float timeMultiplier() {
        return timeMultiplier;
    }

    public float energyMultiplier() {
        return energyMultiplier;
    }

    public static DrillPowerMode byId(int id) {
        DrillPowerMode[] modes = values();
        return modes[Math.floorMod(id, modes.length)];
    }
}
