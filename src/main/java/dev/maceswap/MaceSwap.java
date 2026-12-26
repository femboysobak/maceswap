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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class MaceSwap implements ClientModInitializer {
    private boolean enabled = true;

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
        if (!enabled || player == null || client.gameMode == null) return;

        // Мышь не захвачена = открыто меню, инвентарь или чат
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) return;
        if (!player.getMainHandItem().is(Items.MACE)) return;
        if (player.getAttackStrengthScale(0.5F) < 0.9F) return;

        // Бьём только игрока, на которого наведён прицел
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof Player target) || !target.isAlive()) return;
        if (!player.isWithinEntityInteractionRange(target, 0.0)) return;

        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
    }
}
