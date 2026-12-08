package com.hamzazengin.shinobi.client.gui;

import net.minecraft.client.Minecraft;

/**
 * Client-only bridge for opening screens from common block/item interaction hooks
 * without referencing client classes during dedicated-server class loading.
 */
public final class ClientScreenBridge {

    private ClientScreenBridge() {
    }

    public static void openMissionsScreen() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gui != null) {
            mc.gui.setScreen(new NinjaMenuScreen(3));
        }
    }
}
