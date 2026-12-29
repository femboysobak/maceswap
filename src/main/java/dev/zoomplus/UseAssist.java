package dev.zoomplus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.phys.BlockHitResult;

class UseAssist {
    private int pause = 0;
    private int wait = -1;

    void tick(Minecraft client) {
        if (pause > 0) {
            pause--;
            return;
        }
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null) {
            wait = -1;
            return;
        }
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) {
            wait = -1;
            return;
        }

        ItemStack key = player.getMainHandItem();
        if (!key.is(Items.TRIAL_KEY) && !key.is(Items.OMINOUS_TRIAL_KEY)) {
            wait = -1;
            return;
        }
        if (!(client.hitResult instanceof BlockHitResult hit)) {
            wait = -1;
            return;
        }
        if (!(client.level.getBlockEntity(hit.getBlockPos()) instanceof VaultBlockEntity block)) {
            wait = -1;
            return;
        }
        if (!isWanted(block.getSharedData().getDisplayItem())) {
            wait = -1;
            return;
        }

        if (wait < 0) wait = Timing.delay(3, 7);
        if (wait > 0) {
            wait--;
            return;
        }
        if (Timing.chance(4)) {
            wait = Timing.delay(1, 3);
            return;
        }

        client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
        wait = -1;
        pause = Timing.delay(30, 50);
    }

    private boolean isWanted(ItemStack stack) {
        if (stack.is(Items.HEAVY_CORE)) return true;
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        return stored.keySet().stream().anyMatch(e -> e.is(Enchantments.WIND_BURST));
    }
}
