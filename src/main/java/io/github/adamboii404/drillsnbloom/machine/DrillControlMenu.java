package io.github.adamboii404.drillsnbloom.machine;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * Server-authoritative control menu. Only small button IDs are sent from client;
 * the server validates and applies every setting to the block entity.
 */
public final class DrillControlMenu extends AbstractContainerMenu {
    private static final int DATA_COUNT = 7;

    private final ContainerLevelAccess access;
    private final DrillMachineBlockEntity machine;
    private final ContainerData data;

    public DrillControlMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null, ContainerLevelAccess.NULL, new net.minecraft.world.inventory.SimpleContainerData(DATA_COUNT));
    }

    public DrillControlMenu(int containerId, Inventory playerInventory, DrillMachineBlockEntity machine, ContainerLevelAccess access) {
        this(containerId, playerInventory, machine, access, machine.getMenuData());
    }

    private DrillControlMenu(int containerId, Inventory playerInventory, DrillMachineBlockEntity machine,
                             ContainerLevelAccess access, ContainerData data) {
        super(DrillMenus.DRILL_CONTROL.get(), containerId);
        this.machine = machine;
        this.access = access;
        this.data = data;
        checkContainerDataCount(data, DATA_COUNT);
        addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player,
                machine == null ? net.minecraft.world.level.block.Blocks.AIR : machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (machine == null) {
            return false;
        }
        if (buttonId >= 0 && buttonId <= 3) {
            machine.setPowerMode(buttonId);
            return true;
        }
        return switch (buttonId) {
            case 4 -> { machine.cycleTarget(-1); yield true; }
            case 5 -> { machine.cycleTarget(1); yield true; }
            case 6 -> { machine.toggleRunning(); yield true; }
            case 7 -> { machine.resetBore(); yield true; }
            default -> false;
        };
    }

    public int powerMode() { return data.get(0); }
    public int targetIndex() { return data.get(1); }
    public int energyStored() { return data.get(2); }
    public int energyCapacity() { return Math.max(1, data.get(3)); }
    public int progress() { return data.get(4); }
    public int requiredProgress() { return Math.max(1, data.get(5)); }
    public boolean isRunning() { return data.get(6) != 0; }
}
