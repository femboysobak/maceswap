package dev.zoomplus;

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

public class ZoomMod implements ClientModInitializer {
    private static final double MIN_FALL = 1.5;
    private static final float MIN_CHARGE = 0.9F;

    public static KeyMapping menuKey;
    public static KeyMapping modeKey;
    public static KeyMapping actionKey;
    public static KeyMapping zoomKey;

    private final UseAssist useAssist = new UseAssist();
    private final GuardAssist guardAssist = new GuardAssist();
    private final SlotAssist slotAssist = new SlotAssist();
    private final SwapAssist swapAssist = new SwapAssist();
    private final TargetAssist targetAssist = new TargetAssist();
    private double peakY = Double.NaN;

    @Override
    public void onInitializeClient() {
        Prefs.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("zoomplus", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.zoomplus.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));
        modeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.zoomplus.mode", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));
        actionKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.zoomplus.action", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));
        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.zoomplus.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new OptionsScreen());
            }
            while (modeKey.consumeClick()) {
                Prefs.fallOnly = !Prefs.fallOnly;
                Prefs.save();
                if (client.player != null) {
                    client.player.sendSystemMessage(Component.literal(
                            "Zoom: " + (Prefs.fallOnly ? "режим 1" : "режим 2")));
                }
            }
            if (Prefs.shield) guardAssist.tick(client);
            tick(client);
            slotAssist.tick(client, actionKey);
            SmoothZoom.tick(client, zoomKey);
            if (Prefs.vault) useAssist.tick(client);
        });
    }

    public static boolean isHiddenKeybind(KeyMapping key) {
        return key == menuKey || key == modeKey || key == actionKey;
    }

    private void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            peakY = Double.NaN;
            targetAssist.reset();
            return;
        }

        if (player.onGround() || player.isFallFlying() || player.isInWater() || player.onClimbable()) {
            peakY = Double.NaN;
        } else if (Double.isNaN(peakY) || player.getY() > peakY) {
            peakY = player.getY();
        }
        boolean falling = !Double.isNaN(peakY) && player.getDeltaMovement().y < 0
                && peakY - player.getY() > MIN_FALL;

        swapAssist.tick(client, player, falling);

        if (!Prefs.mace || (Prefs.fallOnly && !falling)) {
            targetAssist.reset();
            return;
        }
        if (!client.mouseHandler.isMouseGrabbed() || player.isSpectator()) {
            targetAssist.reset();
            return;
        }
        if (!player.getMainHandItem().is(Items.MACE)) {
            targetAssist.reset();
            return;
        }
        if (player.getAttackStrengthScale(0.5F) < MIN_CHARGE) {
            targetAssist.reset();
            return;
        }
        if (!(client.hitResult instanceof EntityHitResult hit)) {
            targetAssist.reset();
            return;
        }
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) {
            targetAssist.reset();
            return;
        }
        if (!player.isWithinEntityInteractionRange(target, 0.0)) {
            targetAssist.reset();
            return;
        }
        if (!targetAssist.ready()) return;

        client.gameMode.attack(player, target);
        peakY = player.getY();
        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
    }
}
