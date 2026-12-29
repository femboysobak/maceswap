package dev.zoomplus.mixin;

import dev.zoomplus.SmoothZoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraFovMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void applyFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        float multiplier = SmoothZoom.fovMultiplier(partialTicks);
        if (multiplier != 1.0F) {
            cir.setReturnValue(cir.getReturnValueF() * multiplier);
        }
    }

    @Inject(method = "calculateHudFov", at = @At("RETURN"), cancellable = true)
    private void applyHudFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        float multiplier = SmoothZoom.fovMultiplier(partialTicks);
        if (multiplier != 1.0F) {
            cir.setReturnValue(cir.getReturnValueF() * multiplier);
        }
    }
}
