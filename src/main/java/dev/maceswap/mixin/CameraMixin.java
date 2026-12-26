package dev.maceswap.mixin;

import dev.maceswap.Zoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void zoom$fov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        float multiplier = Zoom.fovMultiplier(partialTicks);
        if (multiplier != 1.0F) {
            cir.setReturnValue(cir.getReturnValueF() * multiplier);
        }
    }

    @Inject(method = "calculateHudFov", at = @At("RETURN"), cancellable = true)
    private void zoom$hudFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        float multiplier = Zoom.fovMultiplier(partialTicks);
        if (multiplier != 1.0F) {
            cir.setReturnValue(cir.getReturnValueF() * multiplier);
        }
    }
}
