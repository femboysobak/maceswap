package dev.maceswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public class MaceSwap implements ClientModInitializer {
    // Минимальная высота падения, с которой булава бьёт усиленно
    private static final double MIN_FALL = 1.5;

    private boolean enabled = true;
    private int restoreSlot = -1;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("maceswap", "main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendSystemMessage(
                            Component.literal("MaceSwap: " + (enabled ? "вкл" : "выкл")));
                }
            }
            tick(client);
        });
    }

    private void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null) {
            restoreSlot = -1;
            return;
        }

        // Возвращаем меч на следующий тик после удара
        if (restoreSlot >= 0) {
            player.getInventory().setSelectedSlot(restoreSlot);
            restoreSlot = -1;
            return;
        }

        // Мышь не захвачена = открыто меню, инвентарь или чат
        if (!enabled || !client.mouseHandler.isMouseGrabbed()) return;
        if (player.onGround() || player.isFallFlying() || player.fallDistance <= MIN_FALL) return;
        if (!player.getMainHandItem().is(ItemTags.SWORDS)) return;
        if (player.getAttackStrengthScale(0.5F) < 0.9F) return;

        int mace = findMace(player);
        if (mace < 0) return;

        Player target = findTarget(client, player);
        if (target == null) return;

        restoreSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(mace);
        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
    }

    private int findMace(LocalPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getItem(slot).is(Items.MACE)) return slot;
        }
        return -1;
    }

    private Player findTarget(Minecraft client, LocalPlayer player) {
        Player best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Player other : client.level.players()) {
            if (other == player || !other.isAlive() || other.isSpectator() || other.isCreative()) continue;
            if (player.isAlliedTo(other) || other.getY() >= player.getY()) continue;
            if (!player.isWithinEntityInteractionRange(other, 0.0) || !player.hasLineOfSight(other)) continue;
            double distance = player.distanceToSqr(other);
            if (distance < bestDistance) {
                best = other;
                bestDistance = distance;
            }
        }
        return best;
    }
}
