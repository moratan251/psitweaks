package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.common.network.MessageAttachmentSync;
import com.moratan251.psitweaks.common.network.MessageAutonomousCasterAction;
import com.moratan251.psitweaks.common.network.MessageAutonomousCasterLog;
import com.moratan251.psitweaks.common.network.MessageDancingBladeThrow;
import com.moratan251.psitweaks.common.network.MessageLightningArcs;
import com.moratan251.psitweaks.common.network.MessageMaterialMutationSync;
import com.moratan251.psitweaks.common.network.MessageMeteorNightShatter;
import com.moratan251.psitweaks.common.network.MessageRegionOutline;
import com.moratan251.psitweaks.common.network.MessageSpellWarningPosition;
import com.moratan251.psitweaks.common.network.MessageSphereFlash;
import com.moratan251.psitweaks.common.network.compat.PayloadRegistrar;

import com.moratan251.psitweaks.client.gui.machine.MessageAutoCasterCustomTickSync;
import com.moratan251.psitweaks.client.gui.machine.MessageFlashRingSync;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import com.moratan251.psitweaks.common.network.MessageSpellUnlockSync;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class NetworkHandler {
    public static final String PROTOCOL_VERSION = "10";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath("psitweaks", "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void registerMessages() {
        int id = 0;
        CHANNEL.registerMessage(
                id++,
                MessageFlashRingSync.class,
                MessageFlashRingSync::encode,
                MessageFlashRingSync::decode,
                MessageFlashRingSync::handle
        );

        CHANNEL.registerMessage(
                id++,
                MessageAutoCasterCustomTickSync.class,
                MessageAutoCasterCustomTickSync::encode,
                MessageAutoCasterCustomTickSync::decode,
                MessageAutoCasterCustomTickSync::handle
        );

        CHANNEL.registerMessage(
                id++,
                MessageSpellUnlockSync.class,
                MessageSpellUnlockSync::write,
                MessageSpellUnlockSync::read,
                MessageSpellUnlockSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        id = com.moratan251.psitweaks.common.network.IdeaStorageNetwork.register(id);
        id = registerPayloads(id);
        MekanismCompat.registerNetworkMessages(id);
    }

    /** Messages written in the 1.21.1 payload shape (see {@code network.compat}). */
    private static int registerPayloads(int firstId) {
        PayloadRegistrar registrar = new PayloadRegistrar(CHANNEL, firstId);
        registrar.playToClient(MessageMaterialMutationSync.class, MessageMaterialMutationSync.STREAM_CODEC,
                MessageMaterialMutationSync::handle);
        registrar.playToClient(MessageSphereFlash.class, MessageSphereFlash.STREAM_CODEC, MessageSphereFlash::handle);
        registrar.playToClient(MessageLightningArcs.class, MessageLightningArcs.STREAM_CODEC, MessageLightningArcs::handle);
        registrar.playToClient(MessageMeteorNightShatter.class, MessageMeteorNightShatter.STREAM_CODEC,
                MessageMeteorNightShatter::handle);
        registrar.playToClient(MessageRegionOutline.class, MessageRegionOutline.STREAM_CODEC, MessageRegionOutline::handle);
        registrar.playToClient(MessageSpellWarningPosition.class, MessageSpellWarningPosition.STREAM_CODEC,
                MessageSpellWarningPosition::handle);
        registrar.playToClient(MessageAttachmentSync.class, MessageAttachmentSync.STREAM_CODEC, MessageAttachmentSync::handle);
        registrar.playToServer(MessageDancingBladeThrow.class, MessageDancingBladeThrow.STREAM_CODEC,
                MessageDancingBladeThrow::handle);
        registrar.playToServer(MessageAutonomousCasterAction.class, MessageAutonomousCasterAction.STREAM_CODEC,
                MessageAutonomousCasterAction::handle);
        registrar.playToClient(MessageAutonomousCasterLog.class, MessageAutonomousCasterLog.STREAM_CODEC,
                MessageAutonomousCasterLog::handle);
        return registrar.nextId();
    }
}
