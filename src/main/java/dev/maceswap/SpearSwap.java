package dev.maceswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;

// По клавише: копьё в руку, обычный укол (как клик мышью), прежний предмет обратно
class SpearSwap {
    private int restoreSlot = -1;

    void tick(Minecraft client, KeyMapping bind) {
        boolean pressed = false;
        while (bind.consumeClick()) pressed = true;

        LocalPlayer player = client.player;
        if (player == null) {
            restoreSlot = -1;
            return;
        }
        // Удар уже прошёл в этом тике, возвращаем предмет
        if (restoreSlot >= 0) {
            player.getInventory().setSelectedSlot(restoreSlot);
            restoreSlot = -1;
            return;
        }
        if (!pressed || !Settings.spear || player.isSpectator()) return;
        if (player.getMainHandItem().is(ItemTags.SPEARS)) return;

        for (int slot = 0; slot < 9; slot++) {
            if (!player.getInventory().getItem(slot).is(ItemTags.SPEARS)) continue;
            restoreSlot = player.getInventory().getSelectedSlot();
            player.getInventory().setSelectedSlot(slot);
            InputConstants.Key attack = KeyMappingHelper.getBoundKeyOf(client.options.keyAttack);
            KeyMapping.click(attack);
            return;
        }
    }
}
