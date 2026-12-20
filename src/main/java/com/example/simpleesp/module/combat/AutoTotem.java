package com.example.simpleesp.module.combat;

import com.example.simpleesp.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** Keeps a Totem of Undying in the off-hand. */
public final class AutoTotem extends Module {
    private int delay = 1;
    private int healthThreshold = 20;
    private int cooldown;

    public AutoTotem() {
        super("Auto Totem", "Automatically moves a Totem of Undying into your off-hand (set threshold 20 = always).", Category.COMBAT);
        num("Delay (ticks)", 0, 20, true, () -> delay, v -> delay = (int) v);
        num("Health threshold", 1, 20, true, () -> healthThreshold, v -> healthThreshold = (int) v);
    }

    @Override
    public void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        // only act when no container (chest, furnace...) is open, otherwise the sync id would be wrong
        if (p.currentScreenHandler != p.playerScreenHandler) return;

        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            cooldown = delay;
            return;
        }
        if (p.getHealth() + p.getAbsorptionAmount() > healthThreshold) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        PlayerInventory inv = p.getInventory();
        int slot = -1;
        for (int i = 0; i < 36; i++) {
            if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                slot = i;
                break;
            }
        }
        if (slot == -1) return;

        // inventory index -> screen-handler slot id: hotbar 0..8 => 36..44, main 9..35 => 9..35
        int slotId = slot < 9 ? 36 + slot : slot;
        // SWAP with button 40 = swap the clicked slot with the off-hand
        mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slotId, 40, SlotActionType.SWAP, p);
        cooldown = Math.max(1, delay);
    }
}
