package dev.zoomplus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

class GuardAssist {
    private int pause = 0;
    private int wait = -1;

    void tick(Minecraft client) {
        if (pause > 0) {
            pause--;
            return;
        }
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            wait = -1;
            return;
        }
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) {
            wait = -1;
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (!held.is(Items.MACE) && !held.is(ItemTags.SWORDS) && !held.is(ItemTags.AXES)) {
            wait = -1;
            return;
        }
        if (player.getAttackStrengthScale(0.5F) < 0.9F) {
            wait = -1;
            return;
        }
        if (!(client.hitResult instanceof EntityHitResult hit)) {
            wait = -1;
            return;
        }
        if (!(hit.getEntity() instanceof Player target) || !target.isAlive() || !target.isBlocking()) {
            wait = -1;
            return;
        }
        if (!player.isWithinEntityInteractionRange(target, 0.0)) {
            wait = -1;
            return;
        }

        int axe = -1;
        for (int slot = 0; slot < 9 && axe < 0; slot++) {
            if (player.getInventory().getItem(slot).is(ItemTags.AXES)) axe = slot;
        }
        if (axe < 0) {
            wait = -1;
            return;
        }

        if (wait < 0) wait = Timing.delay(2, 5);
        if (wait > 0) {
            wait--;
            return;
        }
        if (Timing.chance(5)) {
            wait = Timing.delay(1, 3);
            return;
        }

        int previous = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(axe);
        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
        player.getInventory().setSelectedSlot(previous);
        wait = -1;
        pause = Timing.delay(8, 16);
    }
}
