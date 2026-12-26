package dev.maceswap.mixin;

import dev.maceswap.MaceSwap;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(KeyBindsList.class)
public class KeyBindsListMixin {
    // В ванильном меню управления оставляем только зум; остальные бинды — в меню мода (J)
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lorg/apache/commons/lang3/ArrayUtils;clone([Ljava/lang/Object;)[Ljava/lang/Object;"))
    private Object[] zoom$hideKeybinds(Object[] original) {
        KeyMapping[] all = (KeyMapping[]) original;
        return Arrays.stream(all).filter(key -> !MaceSwap.isHiddenKeybind(key)).toArray(KeyMapping[]::new);
    }
}
