package dev.maceswap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

// Атрибут-свап меч → булава: в полёте на цель в прицеле за один тик
// переключаемся на булаву, бьём и возвращаем меч. Удар получает урон и чары
// булавы, а перезарядку — от меча. Визуально слот не меняется.
class SwordSwap {
    // Полная перезарядка меча, как у обычного удара
    private static final float MIN_CHARGE = 0.9F;

    void tick(Minecraft client, LocalPlayer player, boolean falling) {
        if (!Settings.swap) return;
        if (client.gameMode == null || !client.mouseHandler.isMouseGrabbed() || player.isSpectator()) return;

        // В руке должен быть меч, чтобы зарядить быструю перезарядку
        if (!player.getMainHandItem().is(ItemTags.SWORDS)) return;
        // Летим на цель: на элитрах или в падении
        if (!player.isFallFlying() && !falling) return;
        if (player.getAttackStrengthScale(0.5F) < MIN_CHARGE) return;

        // Бьём любое живое существо, на которое наведён прицел
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (!player.isWithinEntityInteractionRange(target, 0.0)) return;

        int swordSlot = player.getInventory().getSelectedSlot();
        int maceSlot = findMace(player, swordSlot);
        if (maceSlot < 0) return;
        ItemStack mace = player.getInventory().getItem(maceSlot);

        // Меч → булава → удар → меч в одном тике (свап атрибутов)
        player.getInventory().setSelectedSlot(maceSlot);
        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND, mace.getAttackAnimation(), false);
        player.getInventory().setSelectedSlot(swordSlot);
        // Сразу возвращаем меч и на сервере, не дожидаясь следующего тика
        player.connection.send(new ServerboundSetCarriedItemPacket(swordSlot));
    }

    private static int findMace(LocalPlayer player, int exclude) {
        for (int slot = 0; slot < 9; slot++) {
            if (slot != exclude && player.getInventory().getItem(slot).is(Items.MACE)) return slot;
        }
        return -1;
    }
}
