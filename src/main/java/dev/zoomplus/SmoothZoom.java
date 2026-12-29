package dev.zoomplus;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

// Плавное приближение камеры, пока зажата клавиша
public final class SmoothZoom {
    private static final float HOLD = 0.25F;
    private static final float SPEED = 0.45F;

    private static float oldFactor = 1.0F;
    private static float factor = 1.0F;

    private SmoothZoom() {}

    static void tick(Minecraft client, KeyMapping key) {
        if (client.player == null || client.mouseHandler == null) {
            reset();
            return;
        }
        oldFactor = factor;
        float target = key.isDown() && client.mouseHandler.isMouseGrabbed() ? HOLD : 1.0F;
        factor += (target - factor) * SPEED;
        if (Math.abs(target - factor) < 0.002F) factor = target;
    }

    public static float fovMultiplier(float partialTicks) {
        float value = oldFactor + (factor - oldFactor) * partialTicks;
        return value == 0.0F ? 1.0F : value;
    }

    static void reset() {
        oldFactor = 1.0F;
        factor = 1.0F;
    }
}
