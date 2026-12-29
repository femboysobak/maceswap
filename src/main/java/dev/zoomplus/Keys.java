package dev.zoomplus;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

// Нажатие привязанной клавиши, как при обычном вводе
final class Keys {
    private Keys() {}

    static void tap(Minecraft client, KeyMapping mapping) {
        KeyMapping.click(KeyMappingHelper.getBoundKeyOf(mapping));
    }
}
