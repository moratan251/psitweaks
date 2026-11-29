package com.moratan251.psitweaks.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** The local player for messages from the server. Client only. */
public final class ClientPayloadPlayer {
    private ClientPayloadPlayer() {
    }

    public static Player localPlayer() {
        return Minecraft.getInstance().player;
    }
}
