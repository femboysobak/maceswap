package dev.zoomplus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ZoomMod implements ClientModInitializer {
    public static KeyMapping menuKey;
    public static KeyMapping modeKey;
    public static KeyMapping actionKey;
    public static KeyMapping zoomKey;

    private ExtraTask extraTask;

    @Override
    public void onInitializeClient() {
        Prefs.load();
        extraTask = Extras.load();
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
                Prefs.hold = !Prefs.hold;
                Prefs.save();
                if (client.player != null) {
                    client.player.sendSystemMessage(Component.literal(
                            "Zoom: " + (Prefs.hold ? "режим 1" : "режим 2")));
                }
            }
            boolean actionPressed = false;
            while (actionKey.consumeClick()) actionPressed = true;
            if (extraTask != null) extraTask.run(client, actionPressed);
            SmoothZoom.tick(client, zoomKey);
        });
    }

    public static boolean isHiddenKeybind(KeyMapping key) {
        return key == menuKey || key == modeKey || key == actionKey;
    }
}
