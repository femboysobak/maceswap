package dev.maceswap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

// Если игрок в прицеле закрылся щитом: удар топором и возврат прежнего предмета
class ShieldBreaker {
    private int pause = 0;

    void tick(Minecraft client) {
        if (pause > 0) {
            pause--;
            return;
        }
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) return;
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) return;

        // Только когда в руке оружие, чтобы не мешать еде и стройке
        ItemStack held = player.getMainHandItem();
        if (!held.is(Items.MACE) && !held.is(ItemTags.SWORDS) && !held.is(ItemTags.AXES)) return;

        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof Player target) || !target.isAlive() || !target.isBlocking()) return;
        if (!player.isWithinEntityInteractionRange(target, 0.0)) return;

        int axe = -1;
        for (int slot = 0; slot < 9 && axe < 0; slot++) {
            if (player.getInventory().getItem(slot).is(ItemTags.AXES)) axe = slot;
        }
        if (axe < 0) return;

        int previous = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(axe);
        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
        player.getInventory().setSelectedSlot(previous);
        pause = 10; // ждём, пока сервер сообщит, что щит сбит
    }
}
