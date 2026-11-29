package com.moratan251.psitweaks.common.network.compat;

import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Registers {@link CustomPacketPayload} messages on a Forge channel, in the shape of the 1.21 registrar.
 * Message IDs follow the order of registration, so client and server must register the same messages in the same order.
 */
public final class PayloadRegistrar {
    private final SimpleChannel channel;
    private int nextId;

    public PayloadRegistrar(SimpleChannel channel, int firstId) {
        this.channel = channel;
        this.nextId = firstId;
    }

    public int nextId() {
        return nextId;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(Class<T> messageClass,
                                                                         StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                         BiConsumer<T, IPayloadContext> handler) {
        return register(messageClass, codec, handler, NetworkDirection.PLAY_TO_CLIENT);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(Class<T> messageClass,
                                                                         StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                         BiConsumer<T, IPayloadContext> handler) {
        return register(messageClass, codec, handler, NetworkDirection.PLAY_TO_SERVER);
    }

    private <T extends CustomPacketPayload> PayloadRegistrar register(Class<T> messageClass,
                                                                      StreamCodec<? super FriendlyByteBuf, T> codec,
                                                                      BiConsumer<T, IPayloadContext> handler,
                                                                      NetworkDirection direction) {
        channel.registerMessage(nextId++, messageClass,
                (message, buffer) -> codec.encode(buffer, message),
                codec::decode,
                (message, contextSupplier) -> {
                    handler.accept(message, new IPayloadContext(contextSupplier.get()));
                    contextSupplier.get().setPacketHandled(true);
                },
                Optional.of(direction));
        return this;
    }
}
