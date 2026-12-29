package dev.zoomplus;

import net.minecraft.client.Minecraft;

public interface ExtraTask {
    void run(Minecraft client, boolean actionPressed);
}
