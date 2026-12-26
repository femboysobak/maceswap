package dev.maceswap;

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

// Вставляет ключ, когда в хранилище показывается навершие или книга "Порыв ветра"
class VaultClicker {
    private int pause = 0;

    void tick(Minecraft client) {
        if (pause > 0) {
            pause--;
            return;
        }
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null) return;
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) return;

        ItemStack key = player.getMainHandItem();
        if (!key.is(Items.TRIAL_KEY) && !key.is(Items.OMINOUS_TRIAL_KEY)) return;
        if (!(client.hitResult instanceof BlockHitResult hit)) return;
        if (!(client.level.getBlockEntity(hit.getBlockPos()) instanceof VaultBlockEntity vault)) return;
        if (!isWanted(vault.getSharedData().getDisplayItem())) return;

        client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
        pause = 40; // не жать повторно 2 секунды
    }

    private boolean isWanted(ItemStack stack) {
        if (stack.is(Items.HEAVY_CORE)) return true;
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        return stored.keySet().stream().anyMatch(e -> e.is(Enchantments.WIND_BURST));
    }
}
