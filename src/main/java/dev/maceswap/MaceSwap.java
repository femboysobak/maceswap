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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class MaceSwap implements ClientModInitializer {
    // Минимальная высота падения, с которой булава бьёт усиленно
    private static final double MIN_FALL = 1.5;

    private final VaultClicker vault = new VaultClicker();
    private final ShieldBreaker shield = new ShieldBreaker();
    // Самая высокая точка с начала падения
    private double peakY = Double.NaN;

    @Override
    public void onInitializeClient() {
        Settings.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("maceswap", "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));

        KeyMapping mode = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.mode", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (mode.consumeClick()) {
                fallOnly = !fallOnly;
                if (client.player != null) {
                    client.player.sendSystemMessage(Component.literal(
                            "MaceSwap: " + (fallOnly ? "только в падении" : "всегда")));
                }
            }
            while (menu.consumeClick()) {
                client.gui.setScreen(new SettingsScreen());
            }
            while (mode.consumeClick()) {
                Settings.fallOnly = !Settings.fallOnly;
                Settings.save();
                if (client.player != null) {
                    client.player.sendSystemMessage(Component.literal(
                            "MaceSwap: " + (Settings.fallOnly ? "только в падении" : "всегда")));
                }
            }
            if (Settings.shield) shield.tick(client); // сначала щит, потом булава
            tick(client);
            if (Settings.vault) vault.tick(client);
        });
    }

    private void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            peakY = Double.NaN;
            return;
        }

        // Считаем высоту падения сами
        if (player.onGround() || player.isFallFlying() || player.isInWater() || player.onClimbable()) {
            peakY = Double.NaN;
        } else if (Double.isNaN(peakY) || player.getY() > peakY) {
            peakY = player.getY();
        }
        boolean falling = !Double.isNaN(peakY) && player.getDeltaMovement().y < 0
                && peakY - player.getY() > MIN_FALL;
        if (!Settings.mace || (Settings.fallOnly && !falling)) return;

        // Мышь не захвачена = открыто меню, инвентарь или чат
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) return;
        if (!player.getMainHandItem().is(Items.MACE)) return;
        // В падении бонус урона не зависит от перезарядки, поэтому ждём её только на земле
        if (!falling && player.getAttackStrengthScale(0.5F) < 0.9F) return;

        // Бьём игрока или моба, на которого наведён прицел
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (!player.isWithinEntityInteractionRange(target, 0.0)) return;

        client.gameMode.attack(player, target);
        peakY = player.getY(); // после удара высота падения обнуляется
        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
    }
}
