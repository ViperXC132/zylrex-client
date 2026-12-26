package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public class ServerHud extends TextHud {

    public ServerHud() {
        super("server", "Server", "Server address / singleplayer", 356, "play.example.com:25565");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.isInSingleplayer()) return "Singleplayer";
        ServerInfo info = client.getCurrentServerEntry();
        if (info == null) return "Multiplayer";
        String addr = info.address;
        if (addr == null || addr.isEmpty()) return info.name != null ? info.name : "Server";
        return addr.length() > 28 ? addr.substring(0, 25) + "\u2026" : addr;
    }
}
