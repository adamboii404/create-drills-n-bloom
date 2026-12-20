package io.github.adamboii404.drillsnbloom.machine;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/**
 * Server-authoritative control menu with a 9-slot machine output buffer and
 * the operator's inventory for easy manual extraction.
 */
public final class DrillControlMenu extends AbstractContainerMenu {
    private static final int DATA_COUNT = 7;
    private static final int MACHINE_SLOTS = 9;

    private final ContainerLevelAccess access;
    private final DrillMachineBlockEntity machine;
    private final ContainerData data;
    private final SimpleContainer machineInventory;

    public DrillControlMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null, ContainerLevelAccess.NULL,
                new net.minecraft.world.inventory.SimpleContainerData(DATA_COUNT), new SimpleContainer(MACHINE_SLOTS));
    }

    public DrillControlMenu(int containerId, Inventory playerInventory,
                            DrillMachineBlockEntity machine, ContainerLevelAccess access) {
        this(containerId, playerInventory, machine, access, machine.getMenuData(), machine.getInventory());
    }

    private DrillControlMenu(int containerId, Inventory playerInventory, DrillMachineBlockEntity machine,
                             ContainerLevelAccess access, ContainerData data, SimpleContainer machineInventory) {
        super(DrillMenus.DRILL_CONTROL.get(), containerId);
        this.machine = machine;
        this.access = access;
        this.data = data;
        this.machineInventory = machineInventory;
        checkContainerDataCount(data, DATA_COUNT);
        addDataSlots(data);

        // Machine buffer: centered 3x3 grid in the control console.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new Slot(machineInventory, column + row * 3,
                        133 + column * 18, 160 + row * 18));
            }
        }

        // Player inventory and hotbar.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9,
                        79 + column * 18, 294 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column,
                    79 + column * 18, 348));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player,
                machine == null ? net.minecraft.world.level.block.Blocks.AIR : machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }

        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, MACHINE_SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, MACHINE_SLOTS, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return original;
    }

    public int powerMode() { return data.get(0); }
    public int targetIndex() { return data.get(1); }
    public int energyStored() { return data.get(2); }
    public int energyCapacity() { return Math.max(1, data.get(3)); }
    public int progress() { return data.get(4); }
    public int requiredProgress() { return Math.max(1, data.get(5)); }
    public boolean isRunning() { return data.get(6) != 0; }
    public SimpleContainer machineInventory() { return machineInventory; }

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
            case 7 -> { machine.resetCycle(); yield true; }
            default -> false;
        };
    }
}
