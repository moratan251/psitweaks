package com.moratan251.psitweaks.client.combat;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.entities.combat.EntityMicroBlackHole;
import com.moratan251.psitweaks.common.entities.combat.EntityGroundShockwave;
import com.moratan251.psitweaks.common.network.MessageLightningArcs;
import com.moratan251.psitweaks.common.network.MessageMeteorNightShatter;
import com.moratan251.psitweaks.common.network.MessageSphereFlash;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import org.joml.Matrix4f;

/**
 * Client side of the combat spell effects that are not entities: sphere flashes (barrier honeycomb, shock spheres),
 * the snow of Cocytus's blizzard, chain lightning arcs, the shattering of a Meteor Line night, camera shake, the barrier
 * HUD bar and the darkened view inside a Meteor Line night.
 */
public final class CombatEffectsClient {
    private static final int MAX_FLASHES = 64;
    private static final int MAX_ARCS = 32;
    private static final int MAX_SHATTERS = 8;
    private static final int MAX_BLIZZARDS = 8;
    private static final double RUMBLE_SEARCH = 24.0;
    private static final double SHOCKWAVE_RUMBLE_RANGE = 10.0;

    private static final List<SphereFlashEffect> FLASHES = new ArrayList<>();
    private static final List<LightningArcEffect> ARCS = new ArrayList<>();
    private static final List<MeteorNightShatterEffect> SHATTERS = new ArrayList<>();
    private static final List<ConeBlizzard> BLIZZARDS = new ArrayList<>();

    private CombatEffectsClient() {
    }

    public static void registerEvents(IEventBus modEventBus) {
        modEventBus.addListener(CombatEffectsClient::onRegisterGuiLayers);
        MinecraftForge.EVENT_BUS.addListener(CombatEffectsClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(CombatEffectsClient::onRenderLevelStage);
        MinecraftForge.EVENT_BUS.addListener(CameraShake::onComputeCameraAngles);
        MinecraftForge.EVENT_BUS.addListener(CombatEffectsClient::onLoggingOut);
        CocytusIceRenderer.registerEvents();
        MeteorLineNightView.registerEvents();
        ParadeHiddenPlayers.registerEvents();
    }

    public static void handleSphereFlash(MessageSphereFlash message) {
        if (followsHiddenCaster(message)) {
            // A flash on a Trick: Parade caster hidden from this player (Trick: Barrier's honeycomb) would show where they are.
            return;
        }
        if (FLASHES.size() >= MAX_FLASHES) {
            FLASHES.remove(0);
        }
        FLASHES.add(new SphereFlashEffect(message));
        switch (message.style()) {
            case SHOCKWAVE -> CameraShake.kickFrom(message.position(), 12.0 + message.radius() * 2.0, 0.35F * message.strength());
            case IMPLOSION -> CameraShake.kickFrom(message.position(), 16.0 + message.radius() * 2.0, 0.55F * message.strength());
            case CONE_WAVE -> CameraShake.kickFrom(message.position(), 6.0, 0.3F * message.strength());
            case CONE_BLIZZARD -> {
                CameraShake.kickFrom(message.position(), 6.0, 0.15F * message.strength());
                if (BLIZZARDS.size() >= MAX_BLIZZARDS) {
                    BLIZZARDS.remove(0);
                }
                BLIZZARDS.add(new ConeBlizzard(message.position(), message.impactDirection(), message.radius()));
            }
            default -> {
            }
        }
    }

    private static boolean followsHiddenCaster(MessageSphereFlash message) {
        if (message.entityId() == MessageSphereFlash.NO_ENTITY) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Entity followed = minecraft.level != null ? minecraft.level.getEntity(message.entityId()) : null;
        return followed != null && ParadeHiddenPlayers.isHiddenFromLocalPlayer(followed);
    }

    public static void handleLightningArcs(MessageLightningArcs message) {
        if (message.points().size() < 2) {
            return;
        }
        if (ARCS.size() >= MAX_ARCS) {
            ARCS.remove(0);
        }
        ARCS.add(new LightningArcEffect(message));
    }

    /** The night of Trick: Meteor Line ran out of integrity: its dark sphere shatters. */
    public static void handleMeteorNightShatter(MessageMeteorNightShatter message) {
        if (SHATTERS.size() >= MAX_SHATTERS) {
            SHATTERS.remove(0);
        }
        SHATTERS.add(new MeteorNightShatterEffect(message));
    }

    private static void onRegisterGuiLayers(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.ARMOR_LEVEL.id(), "barrier_shield", (gui, graphics, partialTick, width, height) -> BarrierHudLayer.render(graphics, partialTick));
        event.registerAbove(Psitweaks.location("barrier_shield"), "parade_integrity", (gui, graphics, partialTick, width, height) -> ParadeHudLayer.render(graphics, partialTick));
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            clear();
            return;
        }
        // Like particles, the effects stand still while the game is paused or frozen with /tick freeze.
        if (minecraft.isPaused()) {
            return;
        }
        CameraShake.tick();
        if (minecraft.player != null) {
            rumble(level, minecraft.player);
        }
        Entity camera = minecraft.getCameraEntity() != null ? minecraft.getCameraEntity() : minecraft.player;
        if (camera != null) {
            MeteorLineNightView.tick(level, camera);
        }
        FLASHES.removeIf(flash -> !flash.tick());
        SHATTERS.removeIf(shatter -> !shatter.tick());
        BLIZZARDS.removeIf(blizzard -> !blizzard.tick(level));
        for (Iterator<LightningArcEffect> iterator = ARCS.iterator(); iterator.hasNext(); ) {
            if (!iterator.next().tick(level)) {
                iterator.remove();
            }
        }
    }

    /** Keeps the camera trembling while a ground shockwave front or a charging micro black hole is close by. */
    private static void rumble(ClientLevel level, Player player) {
        AABB area = player.getBoundingBox().inflate(RUMBLE_SEARCH);
        for (EntityGroundShockwave wave : level.getEntitiesOfClass(EntityGroundShockwave.class, area)) {
            if (wave.tickCount > wave.getExpandTicks()) {
                continue;
            }
            double dx = player.getX() - wave.getX();
            double dz = player.getZ() - wave.getZ();
            double fromFront = Math.abs(Math.sqrt(dx * dx + dz * dz) - wave.getRadius(0.0F));
            if (fromFront < SHOCKWAVE_RUMBLE_RANGE && Math.abs(player.getY() - wave.getY()) < 8.0) {
                CameraShake.sustain((float) (0.55 * (1.0 - fromFront / SHOCKWAVE_RUMBLE_RANGE)));
            }
        }
        for (EntityMicroBlackHole well : level.getEntitiesOfClass(EntityMicroBlackHole.class, area)) {
            // 長く振り回している間は揺らさず、最後に呑み込むときだけ揺らす。
            if (well.tickCount >= EntityMicroBlackHole.CHARGE_TICKS || !EntityMicroBlackHole.isSwallowing(well.tickCount)) {
                continue;
            }
            double range = well.getRadius() + 6.0;
            double distance = player.position().distanceTo(well.position());
            if (distance < range) {
                CameraShake.sustain((0.15F + 0.3F * well.getCharge(0.0F)) * (float) (1.0 - distance / range));
            }
        }
    }

    private static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || (FLASHES.isEmpty() && ARCS.isEmpty() && SHATTERS.isEmpty())) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        float partialTick = event.getPartialTick();
        Matrix4f pose = new Matrix4f(event.getPoseStack().last().pose());
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();

        for (SphereFlashEffect flash : FLASHES) {
            flash.render(level, buffers, pose, camera, partialTick);
        }
        for (LightningArcEffect arc : ARCS) {
            arc.render(buffers, pose, camera, partialTick);
        }
        for (MeteorNightShatterEffect shatter : SHATTERS) {
            shatter.render(buffers, pose, camera, partialTick);
        }
        buffers.endBatch(PsitweaksRenderTypes.TRANSLUCENT_COLOR);
        buffers.endBatch(PsitweaksRenderTypes.ADDITIVE_COLOR);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        FLASHES.clear();
        ARCS.clear();
        SHATTERS.clear();
        BLIZZARDS.clear();
        CameraShake.clear();
        MeteorLineNightView.clear();
    }
}
