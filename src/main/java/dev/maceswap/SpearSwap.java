package dev.maceswap;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;

// По клавише: копьё в руку, обычный укол (как клик мышью), прежний предмет обратно.
// Тайминги «человеческие»: случайные задержки и редкие промахи.
class SpearSwap {
    // Вероятность (в процентах), что нажатие вообще не сработает
    private static final int MISS = 10;
    // Вероятность (в процентах), что после свапа не выйдет ударить
    private static final int FUMBLE = 10;

    private static final int IDLE = 0;
    private static final int WAIT_SWAP = 1;
    private static final int WAIT_ATTACK = 2;
    private static final int WAIT_RESTORE = 3;

    private int phase = IDLE;
    private int wait = 0;
    private int restoreSlot = -1;
    private int spearSlot = -1;

    void tick(Minecraft client, KeyMapping bind) {
        boolean pressed = false;
        while (bind.consumeClick()) pressed = true;

        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            reset();
            return;
        }
        // Открыли меню, инвентарь или чат — отменяем начатую последовательность
        if (phase != IDLE && !client.mouseHandler.isMouseGrabbed()) {
            cancel(player);
            return;
        }

        if (phase == IDLE) {
            if (!pressed || !Settings.spear || player.isSpectator()) return;
            if (player.getMainHandItem().is(ItemTags.SPEARS)) return;
            // Иногда просто не успеваем нажать — ничего не делаем
            if (roll(MISS)) return;
            int slot = findSpear(player);
            if (slot < 0) return;
            restoreSlot = player.getInventory().getSelectedSlot();
            spearSlot = slot;
            wait = delay(1, 3); // задержка перед свапом, 50–150 мс
            phase = WAIT_SWAP;
            return;
        }

        if (phase == WAIT_SWAP) {
            // Игрок сам сменил слот — не дёргаем его обратно
            if (player.getInventory().getSelectedSlot() != restoreSlot) {
                cancel(player);
                return;
            }
            if (--wait > 0) return;
            player.getInventory().setSelectedSlot(spearSlot);
            if (roll(FUMBLE)) {
                // Свапнулся, но ударить не успел — возвращаем предмет
                wait = delay(1, 3);
                phase = WAIT_RESTORE;
            } else {
                wait = delay(1, 3); // задержка перед ударом, 50–150 мс
                phase = WAIT_ATTACK;
            }
            return;
        }

        if (phase == WAIT_ATTACK) {
            // Слот сменили вручную или копьё пропало — отменяем
            if (player.getInventory().getSelectedSlot() != spearSlot
                    || !player.getInventory().getItem(spearSlot).is(ItemTags.SPEARS)) {
                cancel(player);
                return;
            }
            if (--wait > 0) return;
            InputConstants.Key attack = KeyMappingHelper.getBoundKeyOf(client.options.keyAttack);
            KeyMapping.click(attack);
            // Обычно возвращаем предмет через 1–4 тика, иногда держим копьё чуть дольше
            wait = roll(15) ? delay(4, 6) : delay(1, 4);
            phase = WAIT_RESTORE;
            return;
        }

        // WAIT_RESTORE
        if (--wait > 0) return;
        if (player.getInventory().getSelectedSlot() == spearSlot) {
            player.getInventory().setSelectedSlot(restoreSlot);
        }
        reset();
    }

    private static int findSpear(LocalPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getItem(slot).is(ItemTags.SPEARS)) return slot;
        }
        return -1;
    }

    // Случайная задержка в тиках с перекосом к середине диапазона, как у человека
    private static int delay(int min, int max) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        int span = max - min;
        return min + (r.nextInt(span + 1) + r.nextInt(span + 1)) / 2;
    }

    private static boolean roll(int percent) {
        return ThreadLocalRandom.current().nextInt(100) < percent;
    }

    private void cancel(LocalPlayer player) {
        if (phase != IDLE && player.getInventory().getSelectedSlot() == spearSlot) {
            player.getInventory().setSelectedSlot(restoreSlot);
        }
        reset();
    }

    private void reset() {
        phase = IDLE;
        wait = 0;
        restoreSlot = -1;
        spearSlot = -1;
    }
}
