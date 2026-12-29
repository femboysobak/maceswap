package dev.zoomplus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;

// По клавише: нужный предмет в руку, обычное действие (как клик мышью) и возврат обратно.
class SlotAssist {
    private static final int MISS = 2;
    private static final int FUMBLE = 3;

    private static final int IDLE = 0;
    private static final int WAIT_PICK = 1;
    private static final int WAIT_ATTACK = 2;
    private static final int WAIT_RESTORE = 3;

    private int phase = IDLE;
    private int wait = 0;
    private int restoreSlot = -1;
    private int targetSlot = -1;

    void tick(Minecraft client, KeyMapping bind) {
        boolean pressed = false;
        while (bind.consumeClick()) pressed = true;

        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            reset();
            return;
        }
        if (phase != IDLE && !client.mouseHandler.isMouseGrabbed()) {
            cancel(player);
            return;
        }

        if (phase == IDLE) {
            if (!pressed || !Prefs.quickBack || player.isSpectator()) return;
            if (player.getMainHandItem().is(ItemTags.SPEARS)) return;
            if (Timing.chance(MISS)) return;
            int slot = findItem(player);
            if (slot < 0) return;
            restoreSlot = player.getInventory().getSelectedSlot();
            targetSlot = slot;
            wait = Timing.delay(1, 2);
            phase = WAIT_PICK;
            return;
        }

        if (phase == WAIT_PICK) {
            if (player.getInventory().getSelectedSlot() != restoreSlot) {
                cancel(player);
                return;
            }
            if (--wait > 0) return;
            player.getInventory().setSelectedSlot(targetSlot);
            if (Timing.chance(FUMBLE)) {
                wait = Timing.delay(1, 2);
                phase = WAIT_RESTORE;
            } else {
                wait = Timing.delay(1, 2);
                phase = WAIT_ATTACK;
            }
            return;
        }

        if (phase == WAIT_ATTACK) {
            if (player.getInventory().getSelectedSlot() != targetSlot
                    || !player.getInventory().getItem(targetSlot).is(ItemTags.SPEARS)) {
                cancel(player);
                return;
            }
            if (--wait > 0) return;
            InputConstants.Key attack = KeyMappingHelper.getBoundKeyOf(client.options.keyAttack);
            KeyMapping.click(attack);
            wait = Timing.chance(10) ? Timing.delay(3, 5) : Timing.delay(1, 3);
            phase = WAIT_RESTORE;
            return;
        }

        if (--wait > 0) return;
        if (player.getInventory().getSelectedSlot() == targetSlot) {
            player.getInventory().setSelectedSlot(restoreSlot);
        }
        reset();
    }

    private static int findItem(LocalPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getItem(slot).is(ItemTags.SPEARS)) return slot;
        }
        return -1;
    }

    private void cancel(LocalPlayer player) {
        if (phase != IDLE && player.getInventory().getSelectedSlot() == targetSlot) {
            player.getInventory().setSelectedSlot(restoreSlot);
        }
        reset();
    }

    private void reset() {
        phase = IDLE;
        wait = 0;
        restoreSlot = -1;
        targetSlot = -1;
    }
}
