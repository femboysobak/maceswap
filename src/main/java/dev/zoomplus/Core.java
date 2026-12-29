package dev.zoomplus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class Core implements ExtraTask {
    private static final double MIN_FALL = 1.5;
    private static final float MIN_CHARGE = 0.9F;

    private final UseAssist useAssist = new UseAssist();
    private final GuardAssist guardAssist = new GuardAssist();
    private final SlotAssist slotAssist = new SlotAssist();
    private final ExtraAssist extraAssist = new ExtraAssist();
    private final TargetAssist targetAssist = new TargetAssist();
    private double peakY = Double.NaN;

    public Core() {}

    @Override
    public void run(Minecraft client, boolean actionPressed) {
        if (Prefs.fov) guardAssist.tick(client);
        tick(client);
        slotAssist.tick(client, actionPressed);
        if (Prefs.overlay) useAssist.tick(client);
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

        extraAssist.tick(client, player, falling);

        if (!Prefs.smooth || (Prefs.hold && !falling)) {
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
