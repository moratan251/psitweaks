package com.moratan251.psitweaks.client;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.client.combat.CombatEffectsClient;
import com.moratan251.psitweaks.client.gui.BladePouchScreen;
import com.moratan251.psitweaks.client.gui.machine.GuiPortableCADAssembler;
import com.moratan251.psitweaks.client.gui.machine.ModMenuTypes;
import com.moratan251.psitweaks.client.head.MagiciansHeadClient;
import com.moratan251.psitweaks.client.particles.PsitweaksParticleProviders;
import com.moratan251.psitweaks.client.renderer.DecontaminationRenderer;
import com.moratan251.psitweaks.client.renderer.DryIceProjectileRenderer;
import com.moratan251.psitweaks.client.renderer.EntityTimeAcceleratorRenderer;
import com.moratan251.psitweaks.client.renderer.MolecularDividerRenderer;
import com.moratan251.psitweaks.client.renderer.PhononMaserBeamRenderer;
import com.moratan251.psitweaks.client.renderer.SpellGramCircleRenderer;
import com.moratan251.psitweaks.client.renderer.SpellGramZoneRenderer;
import com.moratan251.psitweaks.client.renderer.TunnelerArrowRenderer;
import com.moratan251.psitweaks.client.renderer.circle.CircleDesigns;
import com.moratan251.psitweaks.client.renderer.combat.AirBulletRenderer;
import com.moratan251.psitweaks.client.renderer.combat.AquaCutterRenderer;
import com.moratan251.psitweaks.client.renderer.combat.DancingBladeRenderer;
import com.moratan251.psitweaks.client.renderer.combat.GroundShockwaveRenderer;
import com.moratan251.psitweaks.client.renderer.combat.MeteorLineBeamRenderer;
import com.moratan251.psitweaks.client.renderer.combat.MeteorLineNightRenderer;
import com.moratan251.psitweaks.client.renderer.combat.MicroBlackHoleRenderer;
import com.moratan251.psitweaks.client.renderer.combat.ParadeDecoyRenderer;
import com.moratan251.psitweaks.client.renderer.combat.PseudoMeteorRenderer;
import com.moratan251.psitweaks.client.renderer.combat.PsiBulletRenderer;
import com.moratan251.psitweaks.common.entities.PsitweaksEntities;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Psitweaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    /** Client-only listeners that are not annotation subscribers. Called from the mod constructor on the client. */
    public static void registerClientEvents(IEventBus modEventBus) {
        MagiciansHeadClient.register(modEventBus);
        CombatEffectsClient.registerEvents(modEventBus);
        SpellGramIntegrityHud.registerEvents(modEventBus);
        PsitweaksParticleProviders.register(modEventBus);
        FilterCardClient.registerEvents();
        BladePouchClient.registerEvents();
        DancingBladeClient.registerEvents();
        SilenceZoneSounds.registerEvents();
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PsitweaksEntities.PHONON_MASER_BEAM.get(), PhononMaserBeamRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.METEOR_LINE_BEAM.get(), MeteorLineBeamRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.METEOR_LINE_NIGHT.get(), MeteorLineNightRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.MOLECULAR_DIVIDER.get(), MolecularDividerRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.TIME_ACCELERATOR.get(), EntityTimeAcceleratorRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.AQUA_CUTTER_PROJECTILE.get(), AquaCutterRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.DRY_ICE_PROJECTILE.get(), DryIceProjectileRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.BLAZE_BALL.get(), context -> new ThrownItemRenderer<>(context, 0.75F, true));
        event.registerEntityRenderer(PsitweaksEntities.FLARE_CIRCLE.get(),
                context -> new SpellGramCircleRenderer<>(context, SpellGramCircleRenderer.FLARE_COLOR));
        event.registerEntityRenderer(PsitweaksEntities.ICE_CIRCLE.get(),
                context -> new SpellGramCircleRenderer<>(context, SpellGramCircleRenderer.ICE_COLOR));
        // 領域の床の魔法陣（図案は CircleDesigns から選ぶ。画像を焼いてある図案だけ: SPIRAL_FLOW、CONSTRUCTION、HEX_CHAIN）。
        event.registerEntityRenderer(PsitweaksEntities.SOAK_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.GRAVITY_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.HEAT_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.FREEZE_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.TURBULENCE_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.INTERFERENCE_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.SILENCE_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.CHARGED_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.ACCELERATION_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        event.registerEntityRenderer(PsitweaksEntities.DECELERATION_ZONE.get(),
                context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        if (PsitweaksEntities.DECONTAMINATION != null) {
            event.registerEntityRenderer(PsitweaksEntities.DECONTAMINATION.get(), DecontaminationRenderer::new);
        }
        if (PsitweaksEntities.CONTAMINATION_ZONE != null) {
            event.registerEntityRenderer(PsitweaksEntities.CONTAMINATION_ZONE.get(),
                    context -> new SpellGramZoneRenderer<>(context, CircleDesigns.SPIRAL_FLOW));
        }
        event.registerEntityRenderer(PsitweaksEntities.TUNNELER_ARROW.get(), TunnelerArrowRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.GROUND_SHOCKWAVE.get(), GroundShockwaveRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.AIR_BULLET.get(), AirBulletRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.PSI_BULLET.get(), PsiBulletRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.DANCING_BLADE.get(), DancingBladeRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.PARADE_DECOY.get(), ParadeDecoyRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.PARADE_CORE.get(), NoopRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.PSEUDO_METEOR.get(), PseudoMeteorRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.MICRO_BLACK_HOLE.get(), MicroBlackHoleRenderer::new);
        event.registerEntityRenderer(PsitweaksEntities.CHAIN_LIGHTNING.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.PORTABLE_SPELL_PROGRAMMER.get(), com.moratan251.psitweaks.client.gui.machine.GuiPortableSpellProgrammer::new);
            MenuScreens.register(ModMenuTypes.IDEASPACE_CONNECTOR.get(), com.moratan251.psitweaks.client.gui.IdeaspaceConnectorScreen::new);
            net.minecraft.client.renderer.item.ItemProperties.register(com.moratan251.psitweaks.common.items.PsitweaksItems.PORTABLE_SPELL_PROGRAMMER.get(), com.moratan251.psitweaks.Psitweaks.location("active"), (stack, level, entity, seed) -> com.moratan251.psitweaks.common.items.ItemPortableSpellProgrammer.getSpellCopy(stack).grid.isEmpty() ? 0F : 1F);
            MenuScreens.register(ModMenuTypes.PORTABLE_CAD_ASSEMBLER.get(), GuiPortableCADAssembler::new);
            MenuScreens.register(ModMenuTypes.IDEA_STORAGE.get(), com.moratan251.psitweaks.client.gui.IdeaStorageScreen::new);
            MenuScreens.register(ModMenuTypes.FILTER_CARD.get(), com.moratan251.psitweaks.client.gui.FilterCardScreen::new);
            MenuScreens.register(ModMenuTypes.BLADE_POUCH.get(), BladePouchScreen::new);
            FilterCardClient.registerItemProperties();
            BladePouchClient.registerItemProperties();
        });
    }
}
