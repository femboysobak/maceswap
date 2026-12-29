package dev.zoomplus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

class ExtraAssist {
    private static final float MIN_CHARGE = 0.9F;
    private int wait = -1;

    void tick(Minecraft client, LocalPlayer player, boolean falling) {
        if (!Prefs.extra || client.gameMode == null || !client.mouseHandler.isMouseGrabbed() || player.isSpectator()) {
            wait = -1;
            return;
        }
        if (!player.getMainHandItem().is(ItemTags.SWORDS)) {
            wait = -1;
            return;
        }
        if (!player.isFallFlying() && !falling) {
            wait = -1;
            return;
        }
        if (player.getAttackStrengthScale(0.5F) < MIN_CHARGE) {
            wait = -1;
            return;
        }
        if (!(client.hitResult instanceof EntityHitResult hit)) {
            wait = -1;
            return;
        }
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) {
            wait = -1;
            return;
        }
        if (!player.isWithinEntityInteractionRange(target, 0.0)) {
            wait = -1;
            return;
        }

        int swordSlot = player.getInventory().getSelectedSlot();
        int extraSlot = findExtra(player, swordSlot);
        if (extraSlot < 0) {
            wait = -1;
            return;
        }

        if (wait < 0) wait = Timing.delay(1, 3);
        if (wait > 0) {
            wait--;
            return;
        }
        if (Timing.chance(3)) {
            wait = Timing.delay(1, 3);
            return;
        }

        ItemStack extra = player.getInventory().getItem(extraSlot);
        player.getInventory().setSelectedSlot(extraSlot);
        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND, extra.getAttackAnimation(), false);
        player.getInventory().setSelectedSlot(swordSlot);
        // Обычно слот возвращается сразу, иногда — следующим тиком, как при ручном свапе
        if (Timing.chance(75)) {
            player.connection.send(new ServerboundSetCarriedItemPacket(swordSlot));
        }
        wait = -1;
    }

    private static int findExtra(LocalPlayer player, int exclude) {
        for (int slot = 0; slot < 9; slot++) {
            if (slot != exclude && player.getInventory().getItem(slot).is(Items.MACE)) return slot;
        }
        return -1;
    }
}
