package com.moratan251.psitweaks.common.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.network.MessageAttachmentSync;
import com.moratan251.psitweaks.common.network.compat.ByteBufCodecs;
import com.moratan251.psitweaks.common.network.compat.PacketDistributor;
import com.moratan251.psitweaks.common.spells.combat.BarrierShield;
import com.moratan251.psitweaks.common.spells.combat.CocytusFreeze;
import io.netty.buffer.Unpooled;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Data Psitweaks keeps on entities: the 1.21 attachments, rebuilt for Forge 1.20.1.
 * <p>
 * Values live in a map keyed weakly by entity, on each side. A type with a codec is also written into the entity's
 * Forge persistent data, so it is saved with the entity and read back when the entity loads; it is not copied to a
 * respawned player. A type with a stream codec is sent to every player that sees the entity, whenever the server
 * changes it and when a player starts seeing the entity.
 */
public final class PsitweaksAttachments {
    private static final String TAG_PREFIX = Psitweaks.MOD_ID + ":";
    private static final Map<ResourceLocation, AttachmentType<?>> TYPES = new LinkedHashMap<>();
    private static final Map<Entity, Map<AttachmentType<?>, Object>> VALUES =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Shield of Trick: Barrier. Saved with the entity, synced to everyone who sees it (the owner reads it for the HUD)
     * and dropped on death because it is not copied to the respawned player.
     */
    public static final AttachmentType<BarrierShield> BARRIER_SHIELD = register(
            AttachmentType.builder(Psitweaks.location("barrier_shield"), () -> BarrierShield.NONE)
                    .serialize(BarrierShield.CODEC, BarrierShield::isPresent)
                    .sync(BarrierShield.STREAM_CODEC)
                    .build());

    /**
     * Ice of Trick: Cocytus on a mob whose AI it switched off. Saved with the mob and synced to everyone who sees it, so
     * clients draw the ice; removed once the AI comes back on.
     */
    public static final AttachmentType<CocytusFreeze> COCYTUS_FREEZE = register(
            AttachmentType.builder(Psitweaks.location("cocytus_freeze"), () -> CocytusFreeze.DEFAULT)
                    .serialize(CocytusFreeze.CODEC)
                    .sync(CocytusFreeze.STREAM_CODEC)
                    .build());

    /**
     * Game time the wet state of Trick: Aqua Cutter dries (see {@code CombatStatuses}). Synced, so clients agree on
     * {@code isInWaterOrRain} and draw the drops; not saved, as it lasts only seconds.
     */
    public static final AttachmentType<Long> SOAK = register(
            AttachmentType.builder(Psitweaks.location("soak"), () -> 0L)
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    /** Entity id of the player's Trick: Parade lookalike. Server-side bookkeeping only: neither saved nor synced. */
    public static final AttachmentType<Integer> PARADE_DECOY = register(
            AttachmentType.builder(Psitweaks.location("parade_decoy"), () -> -1).build());

    private PsitweaksAttachments() {
    }

    private static <T> AttachmentType<T> register(AttachmentType<T> type) {
        TYPES.put(type.id(), type);
        return type;
    }

    public static void register(IEventBus modEventBus) {
        MinecraftForge.EVENT_BUS.addListener(PsitweaksAttachments::onStartTracking);
        MinecraftForge.EVENT_BUS.addListener(PsitweaksAttachments::onPlayerLoggedIn);
        MinecraftForge.EVENT_BUS.addListener(PsitweaksAttachments::onPlayerChangedDimension);
        MinecraftForge.EVENT_BUS.addListener(PsitweaksAttachments::onPlayerRespawn);
    }

    @Nullable
    public static AttachmentType<?> byId(ResourceLocation id) {
        return TYPES.get(id);
    }

    public static boolean hasData(Entity entity, AttachmentType<?> type) {
        return getExistingDataOrNull(entity, type) != null;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public static <T> T getExistingDataOrNull(Entity entity, AttachmentType<T> type) {
        synchronized (VALUES) {
            Map<AttachmentType<?>, Object> values = VALUES.get(entity);
            if (values != null && values.containsKey(type)) {
                return (T) values.get(type);
            }
        }
        T saved = readSaved(entity, type);
        if (saved != null) {
            synchronized (VALUES) {
                VALUES.computeIfAbsent(entity, key -> new HashMap<>()).put(type, saved);
            }
        }
        return saved;
    }

    public static <T> T getData(Entity entity, AttachmentType<T> type) {
        T value = getExistingDataOrNull(entity, type);
        return value != null ? value : type.defaultValue();
    }

    public static <T> void setData(Entity entity, AttachmentType<T> type, T value) {
        synchronized (VALUES) {
            VALUES.computeIfAbsent(entity, key -> new HashMap<>()).put(type, value);
        }
        writeSaved(entity, type, value);
        sync(entity, type, value);
    }

    public static void removeData(Entity entity, AttachmentType<?> type) {
        synchronized (VALUES) {
            Map<AttachmentType<?>, Object> values = VALUES.get(entity);
            if (values != null) {
                values.remove(type);
            }
        }
        if (type.codec() != null) {
            entity.getPersistentData().remove(TAG_PREFIX + type.id().getPath());
        }
        sync(entity, type, null);
    }

    /** Applies a value the server sent (client side). */
    public static <T> void applySynced(Entity entity, AttachmentType<T> type, @Nullable T value) {
        synchronized (VALUES) {
            if (value == null) {
                Map<AttachmentType<?>, Object> values = VALUES.get(entity);
                if (values != null) {
                    values.remove(type);
                }
            } else {
                VALUES.computeIfAbsent(entity, key -> new HashMap<>()).put(type, value);
            }
        }
    }

    @Nullable
    private static <T> T readSaved(Entity entity, AttachmentType<T> type) {
        Codec<T> codec = type.codec();
        if (codec == null) {
            return null;
        }
        CompoundTag data = entity.getPersistentData();
        String key = TAG_PREFIX + type.id().getPath();
        if (!data.contains(key)) {
            return null;
        }
        DataResult<T> result = codec.parse(NbtOps.INSTANCE, data.get(key));
        return result.result().orElse(null);
    }

    private static <T> void writeSaved(Entity entity, AttachmentType<T> type, T value) {
        Codec<T> codec = type.codec();
        if (codec == null) {
            return;
        }
        String key = TAG_PREFIX + type.id().getPath();
        if (!type.shouldSave(value)) {
            entity.getPersistentData().remove(key);
            return;
        }
        codec.encodeStart(NbtOps.INSTANCE, value).result()
                .ifPresent((Tag tag) -> entity.getPersistentData().put(key, tag));
    }

    private static <T> void sync(Entity entity, AttachmentType<T> type, @Nullable T value) {
        if (type.streamCodec() == null || entity.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, message(entity, type, value));
    }

    private static <T> MessageAttachmentSync message(Entity entity, AttachmentType<T> type, @Nullable T value) {
        if (value == null) {
            return new MessageAttachmentSync(entity.getId(), type.id(), null);
        }
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        type.streamCodec().encode(buffer, value);
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        return new MessageAttachmentSync(entity.getId(), type.id(), bytes);
    }

    private static void sendAll(Entity entity, ServerPlayer receiver) {
        for (AttachmentType<?> type : List.copyOf(TYPES.values())) {
            sendOne(entity, type, receiver);
        }
    }

    private static <T> void sendOne(Entity entity, AttachmentType<T> type, ServerPlayer receiver) {
        if (type.streamCodec() == null) {
            return;
        }
        T value = getExistingDataOrNull(entity, type);
        if (value != null) {
            PacketDistributor.sendToPlayer(receiver, message(entity, type, value));
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendAll(event.getTarget(), player);
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendAll(player, player);
        }
    }

    private static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendAll(player, player);
        }
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendAll(player, player);
        }
    }
}
