package pl.xmas.helper;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class SlotLock {
    public static final int OFFHAND = 40;

    /** Czy tego slotu nie wolno teraz ruszać? incoming = item, który miałby do niego trafić. */
    private static boolean protectedSlot(PlayerInventory inv, int index, ItemStack incoming) {
        Config c = Config.INSTANCE;
        if (c.lockedSlots.contains(index)) return true;
        if (index != c.totemSlot) return false;
        ItemStack current = inv.getStack(index);
        if (current.isOf(Items.TOTEM_OF_UNDYING)) return true;          // totem zostaje
        return !incoming.isEmpty() && !incoming.isOf(Items.TOTEM_OF_UNDYING); // wejść może tylko totem
    }

    public static boolean blocksClick(PlayerEntity player, Slot slot, int button, SlotActionType action) {
        if (!Config.INSTANCE.locks) return false;
        PlayerInventory inv = player.getInventory();
        ItemStack cursor = player.currentScreenHandler.getCursorStack();

        // Zamiana klawiszami 1-9 lub F: sprawdzamy oba sloty
        if (action == SlotActionType.SWAP && slot != null) {
            if (button >= 0 && (button < 9 || button == OFFHAND)
                    && protectedSlot(inv, button, slot.getStack())) return true;
            return slot.inventory == inv && protectedSlot(inv, slot.getIndex(), inv.getStack(button));
        }
        // Podwójne kliknięcie nie może wyciągać itemów z zablokowanych slotów
        if (action == SlotActionType.PICKUP_ALL) {
            for (int i = 0; i < inv.size(); i++) {
                if (protectedSlot(inv, i, ItemStack.EMPTY) && ItemStack.areItemsAndComponentsEqual(inv.getStack(i), cursor)) return true;
            }
        }
        if (slot == null || slot.inventory != inv) return false;
        ItemStack incoming = action == SlotActionType.QUICK_MOVE ? ItemStack.EMPTY : cursor;
        return protectedSlot(inv, slot.getIndex(), incoming);
    }

    public static boolean blocksDrop(PlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        return Config.INSTANCE.locks && protectedSlot(inv, inv.selectedSlot, ItemStack.EMPTY);
    }

    public static boolean blocksHandSwap(PlayerEntity player) {
        if (!Config.INSTANCE.locks) return false;
        PlayerInventory inv = player.getInventory();
        return protectedSlot(inv, inv.selectedSlot, inv.getStack(OFFHAND))
                || protectedSlot(inv, OFFHAND, inv.getStack(inv.selectedSlot));
    }
}
