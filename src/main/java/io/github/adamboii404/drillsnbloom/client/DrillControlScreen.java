package io.github.adamboii404.drillsnbloom.client;

import java.util.ArrayList;
import java.util.List;

import io.github.adamboii404.drillsnbloom.machine.DrillControlMenu;
import io.github.adamboii404.drillsnbloom.machine.DrillPowerMode;
import io.github.adamboii404.drillsnbloom.machine.DrillTargetCatalog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Dark sci-fi console for drill power profiles, target selection and its
 * built-in ore buffer. The player's inventory is shown underneath.
 */
public final class DrillControlScreen extends AbstractContainerScreen<DrillControlMenu> {
    private static final int PANEL = 0xE90B1420;
    private static final int PANEL_INNER = 0xFF111F2C;
    private static final int CYAN = 0xFF42D9E8;
    private static final int MUTED = 0xFF8DA8B8;
    private static final int ACTIVE = 0xFF1C6672;

    private final List<Button> powerButtons = new ArrayList<>();

    public DrillControlScreen(DrillControlMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 320;
        this.imageHeight = 372;
        this.inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        powerButtons.clear();
        int y = topPos + 48;
        String[] labels = {"ECO", "STANDARD", "TURBO", "OVERDRIVE"};
        for (int i = 0; i < 4; i++) {
            final int id = i;
            int x = leftPos + 12 + i * 76;
            Button button = Button.builder(Component.literal(labels[i]),
                    ignored -> sendButton(id)).bounds(x, y, 70, 22).build();
            powerButtons.add(button);
            addRenderableWidget(button);
        }

        addRenderableWidget(Button.builder(Component.literal("<"),
                ignored -> sendButton(4)).bounds(leftPos + 76, topPos + 116, 26, 22).build());
        addRenderableWidget(Button.builder(Component.literal(">"),
                ignored -> sendButton(5)).bounds(leftPos + 218, topPos + 116, 26, 22).build());

        addRenderableWidget(Button.builder(Component.literal("START / PAUSE"),
                ignored -> sendButton(6)).bounds(leftPos + 14, topPos + 256, 142, 24).build());
        addRenderableWidget(Button.builder(Component.literal("RESET CYCLE"),
                ignored -> sendButton(7)).bounds(leftPos + 164, topPos + 256, 142, 24).build());
    }

    private void sendButton(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, PANEL);
        graphics.fill(leftPos + 5, topPos + 5, leftPos + imageWidth - 5, topPos + imageHeight - 5, PANEL_INNER);
        graphics.fill(leftPos + 5, topPos + 5, leftPos + imageWidth - 5, topPos + 7, CYAN);
        graphics.fill(leftPos + 12, topPos + 39, leftPos + imageWidth - 12, topPos + 40, 0xFF31505F);
        graphics.fill(leftPos + 12, topPos + 87, leftPos + imageWidth - 12, topPos + 88, 0xFF31505F);
        graphics.fill(leftPos + 12, topPos + 153, leftPos + imageWidth - 12, topPos + 154, 0xFF31505F);
        graphics.fill(leftPos + 12, topPos + 216, leftPos + imageWidth - 12, topPos + 217, 0xFF31505F);
        graphics.fill(leftPos + 12, topPos + 250, leftPos + imageWidth - 12, topPos + 251, 0xFF31505F);
        graphics.fill(leftPos + 12, topPos + 284, leftPos + imageWidth - 12, topPos + 285, 0xFF31505F);

        int selectedX = leftPos + 12 + menu.powerMode() * 76;
        graphics.fill(selectedX, topPos + 46, selectedX + 70, topPos + 71, ACTIVE);
        graphics.fill(selectedX, topPos + 46, selectedX + 70, topPos + 48, CYAN);

        // Nine machine inventory slot backplates.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int x = leftPos + 133 + column * 18;
                int y = topPos + 160 + row * 18;
                graphics.fill(x, y, x + 18, y + 18, 0xFF36515F);
                graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF0A1620);
            }
        }

        int barX = leftPos + 14;
        int barWidth = imageWidth - 28;
        int energyWidth = (int) (barWidth * (menu.energyStored() / (float) menu.energyCapacity()));
        graphics.fill(barX, topPos + 226, barX + barWidth, topPos + 231, 0xFF263C4A);
        graphics.fill(barX, topPos + 226, barX + energyWidth, topPos + 231, CYAN);

        int progressWidth = (int) (barWidth * Math.min(1.0F,
                menu.progress() / (float) menu.requiredProgress()));
        graphics.fill(barX, topPos + 244, barX + barWidth, topPos + 248, 0xFF263C4A);
        graphics.fill(barX, topPos + 244, barX + progressWidth, topPos + 248, 0xFFB6E86C);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "DRILLS N' BLOOM // CONTROL LINK", 13, 13, CYAN, false);
        graphics.drawString(font, "POWER PROFILE", 14, 29, MUTED, false);
        graphics.drawString(font, "TARGET MATERIAL", 14, 96, MUTED, false);
        graphics.drawString(font, "ORE BUFFER // 9 SLOTS", 14, 142, MUTED, false);
        graphics.drawString(font, "ENERGY BUFFER", 14, 216, MUTED, false);
        graphics.drawString(font, "EXTRACTION CYCLE", 14, 234, MUTED, false);
        graphics.drawString(font, "OPERATOR INVENTORY", 79, 287, MUTED, false);

        DrillPowerMode mode = DrillPowerMode.byId(menu.powerMode());
        graphics.drawString(font, "PROFILE: " + mode.label(), 14, 75, CYAN, false);

        Block target = DrillTargetCatalog.getTarget(menu.targetIndex());
        String targetName = target == net.minecraft.world.level.block.Blocks.AIR
                ? "AUTO / RANDOM MATERIAL"
                : target.getName().getString().toUpperCase(java.util.Locale.ROOT);
        int targetTextWidth = font.width(targetName);
        graphics.drawString(font, targetName, (imageWidth - targetTextWidth) / 2, 122, 0xFFE5F6FA, false);
        if (target != net.minecraft.world.level.block.Blocks.AIR) {
            graphics.renderItem(new ItemStack(target.asItem()), 52, 114);
        } else {
            graphics.drawString(font, "*", 58, 119, CYAN, false);
        }

        String status = menu.isRunning() ? "ONLINE / EXTRACTING" : "STANDBY / PAUSED";
        graphics.drawString(font, status, 14, 137, menu.isRunning() ? 0xFF77E6A5 : 0xFFFFC36B, false);
        graphics.drawString(font, "RESOURCES ARE GENERATED DIRECTLY INTO THIS BUFFER",
                14, 151, MUTED, false);

        String energyText = menu.energyStored() + " / " + menu.energyCapacity() + " FE";
        graphics.drawString(font, energyText, imageWidth - 14 - font.width(energyText), 216, 0xFFE5F6FA, false);
        String progressText = menu.progress() + " / " + menu.requiredProgress() + " TICKS";
        graphics.drawString(font, progressText, imageWidth - 14 - font.width(progressText), 234, 0xFFE5F6FA, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        String[] labels = {"ECO", "STANDARD", "TURBO", "OVERDRIVE"};
        for (int i = 0; i < powerButtons.size(); i++) {
            String prefix = menu.powerMode() == i ? "> " : "";
            powerButtons.get(i).setMessage(Component.literal(prefix + labels[i]));
        }
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
