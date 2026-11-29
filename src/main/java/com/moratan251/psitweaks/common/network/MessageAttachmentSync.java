package com.moratan251.psitweaks.common.network;

import com.moratan251.psitweaks.common.attachments.AttachmentType;
import com.moratan251.psitweaks.common.attachments.PsitweaksAttachments;
import com.moratan251.psitweaks.common.network.compat.CustomPacketPayload;
import com.moratan251.psitweaks.common.network.compat.IPayloadContext;
import com.moratan251.psitweaks.common.network.compat.StreamCodec;
import io.netty.buffer.Unpooled;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * One synced entity value from the server ({@link PsitweaksAttachments}); {@code data} is null when the value was
 * removed.
 */
public record MessageAttachmentSync(int entityId, ResourceLocation typeId, @Nullable byte[] data)
        implements CustomPacketPayload {
    public static final Type<MessageAttachmentSync> TYPE = new Type<>(com.moratan251.psitweaks.Psitweaks.location("attachment_sync"));
    public static final StreamCodec<FriendlyByteBuf, MessageAttachmentSync> STREAM_CODEC =
            CustomPacketPayload.codec(MessageAttachmentSync::write, MessageAttachmentSync::read);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeResourceLocation(typeId);
        buffer.writeBoolean(data != null);
        if (data != null) {
            buffer.writeByteArray(data);
        }
    }

    private static MessageAttachmentSync read(FriendlyByteBuf buffer) {
        int entityId = buffer.readVarInt();
        ResourceLocation typeId = buffer.readResourceLocation();
        byte[] data = buffer.readBoolean() ? buffer.readByteArray() : null;
        return new MessageAttachmentSync(entityId, typeId, data);
    }

    public static void handle(MessageAttachmentSync message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            AttachmentType<?> type = PsitweaksAttachments.byId(message.typeId());
            if (player == null || type == null || type.streamCodec() == null) {
                return;
            }
            Entity entity = player.level().getEntity(message.entityId());
            if (entity != null) {
                apply(entity, type, message.data());
            }
        });
    }

    private static <T> void apply(Entity entity, AttachmentType<T> type, @Nullable byte[] data) {
        if (data == null) {
            PsitweaksAttachments.applySynced(entity, type, null);
            return;
        }
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        PsitweaksAttachments.applySynced(entity, type, type.streamCodec().decode(buffer));
    }
}
