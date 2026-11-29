package com.moratan251.psitweaks.common.network.compat;

import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * The handling context of a message, in the shape of the 1.21 {@code IPayloadContext}. Handlers run on the network
 * thread; {@link #enqueueWork} moves work to the main thread.
 */
public final class IPayloadContext {
    private final NetworkEvent.Context context;

    IPayloadContext(NetworkEvent.Context context) {
        this.context = context;
    }

    public void enqueueWork(Runnable work) {
        context.enqueueWork(work);
    }

    /** The server player that sent the message, or the local player for a message from the server. */
    public Player player() {
        if (context.getDirection().getReceptionSide().isServer()) {
            return context.getSender();
        }
        Supplier<Player> local = DistExecutor.unsafeCallWhenOn(Dist.CLIENT,
                () -> () -> com.moratan251.psitweaks.client.network.ClientPayloadPlayer::localPlayer);
        return local == null ? null : local.get();
    }

    /** Answers the sender of the message. */
    public void reply(CustomPacketPayload payload) {
        if (context.getDirection().getReceptionSide().isServer()) {
            PacketDistributor.sendToPlayer(context.getSender(), payload);
        } else {
            PacketDistributor.sendToServer(payload);
        }
    }
}
