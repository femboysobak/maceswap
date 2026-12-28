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

    // Остаются в options.txt, но в ванильном меню управления виден только зум
    public static KeyMapping menuKey;
    public static KeyMapping modeKey;
    public static KeyMapping spearKey;
    public static KeyMapping zoomKey;

    private final VaultClicker vault = new VaultClicker();
    private final ShieldBreaker shield = new ShieldBreaker();
    private final SpearSwap spear = new SpearSwap();
    private final SwordSwap swordSwap = new SwordSwap();
    // Самая высокая точка с начала падения
    private double peakY = Double.NaN;

    @Override
    public void onInitializeClient() {
        Settings.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("maceswap", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));

        modeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.mode", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));

        spearKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.spear", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));

        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.maceswap.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new SettingsScreen());
            }
            while (modeKey.consumeClick()) {
                Settings.fallOnly = !Settings.fallOnly;
                Settings.save();
                if (client.player != null) {
                    client.player.sendSystemMessage(Component.literal(
                            "Zoom: " + (Settings.fallOnly ? "только в падении" : "всегда")));
                }
            }
            if (Settings.shield) shield.tick(client); // сначала щит, потом булава
            tick(client);
            spear.tick(client, spearKey);
            Zoom.tick(client, zoomKey);
            if (Settings.vault) vault.tick(client);
        });
    }

    // Эти бинды не показываем в ванильном списке клавиш
    public static boolean isHiddenKeybind(KeyMapping key) {
        return key == menuKey || key == modeKey || key == spearKey;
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
        // Свап атрибутов меч → булава в полёте на цель (не зависит от авто-удара булавой)
        swordSwap.tick(client, player, falling);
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
