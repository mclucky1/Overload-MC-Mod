package org.mc131.overload.event;

import net.minecraft.client.Minecraft;

public class OverloadedClientUiGlitching {
    public static boolean isGlitching() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        return ServerOverloadGlitchManager.isGlitching(mc.player.getUUID());
    }
}
