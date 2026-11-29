package com.moratan251.psitweaks.common.spells.combat;

import com.moratan251.psitweaks.common.entities.SpellGram.marker.EntityMeteorLineNight;
import com.moratan251.psitweaks.common.network.MessageLightningArcs;
import com.moratan251.psitweaks.common.network.MessageMeteorNightShatter;
import com.moratan251.psitweaks.common.network.MessageSphereFlash;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import com.moratan251.psitweaks.common.network.compat.PacketDistributor;

/** Server-side triggers for the client effects of the combat tricks. */
public final class CombatEffects {
    /** Players within this distance of an effect receive it. */
    public static final double EFFECT_RANGE = 96.0;
    /** The pale ice blue of the frost front of Trick: Cocytus's blizzard. */
    public static final int BLIZZARD_COLOR = 0xB4E2FF;

    private CombatEffects() {
    }

    public static void sphereFlash(ServerLevel level, Vec3 position, float radius, int color,
                                   MessageSphereFlash.Style style, float strength) {
        sphereFlash(level, position, radius, color, style, Vec3.ZERO, strength);
    }

    /** A flash that leans towards {@code direction} (the side a hit came from, or where a splash sprays). */
    public static void sphereFlash(ServerLevel level, Vec3 position, float radius, int color,
                                   MessageSphereFlash.Style style, Vec3 direction, float strength) {
        PacketDistributor.sendToPlayersNear(level, null, position.x, position.y, position.z, EFFECT_RANGE,
                new MessageSphereFlash(MessageSphereFlash.NO_ENTITY, position, radius, color, style, direction, strength));
    }

    /**
     * A shock wave thrown from {@code tip} towards {@code direction} through a cone {@code length} blocks long, as wide
     * as Trick: Gram Demolition's.
     */
    public static void coneWave(ServerLevel level, Vec3 tip, Vec3 direction, float length, int color, float strength) {
        sphereFlash(level, tip, length, color, MessageSphereFlash.Style.CONE_WAVE, direction, strength);
    }

    /**
     * A blizzard blown from {@code tip} towards {@code direction} through a cone {@code length} blocks long, as wide as
     * Trick: Gram Demolition's (Trick: Cocytus), in {@link #BLIZZARD_COLOR}.
     */
    public static void coneBlizzard(ServerLevel level, Vec3 tip, Vec3 direction, float length, float strength) {
        sphereFlash(level, tip, length, BLIZZARD_COLOR, MessageSphereFlash.Style.CONE_BLIZZARD, direction, strength);
    }

    /** The arcs of a Trick: Chain Lightning cast, as the tree {@link MessageLightningArcs} describes. */
    public static void lightningArcs(ServerLevel level, List<Vec3> points, List<Integer> parents, int color, long seed) {
        if (points.size() < 2) {
            return;
        }
        Vec3 anchor = points.get(1);
        PacketDistributor.sendToPlayersNear(level, null, anchor.x, anchor.y, anchor.z, EFFECT_RANGE,
                new MessageLightningArcs(points, parents, color, seed));
    }

    /** The night of Trick: Meteor Line ran out of integrity: its dark sphere shatters, as it looks right now. */
    public static void meteorNightShatter(ServerLevel level, EntityMeteorLineNight night) {
        Vec3 center = night.getCenter();
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, EFFECT_RANGE,
                new MessageMeteorNightShatter(center, (float) night.getRadius(), (float) night.getCurrentRadius(0.0F),
                        night.getStrength(0.0F), night.getAge(0.0F), night.getStarSeed(), night.getColor()));
    }

    public static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static void sound(ServerLevel level, Vec3 at, Holder<SoundEvent> sound, float volume, float pitch) {
        sound(level, at, sound.value(), volume, pitch);
    }
}
