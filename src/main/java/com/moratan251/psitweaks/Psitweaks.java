package com.moratan251.psitweaks;

import vazkii.psi.api.event.PsiEvents;
import vazkii.psi.common.item.base.ModDataComponents;
import com.moratan251.psitweaks.common.handler.SpellUnlockHandler;
import com.moratan251.psitweaks.common.handler.ParadeHandler;
import com.moratan251.psitweaks.common.handler.PlayerPsiEventHandler;
import com.moratan251.psitweaks.common.handler.RegenCooldownHandler;
import com.moratan251.psitweaks.datagen.providers.PsitweaksSpellPieceGroupProvider;
import vazkii.psi.api.spell.PreSpellCastEvent;
import vazkii.psi.api.spell.SpellCastEvent;
import vazkii.psi.api.spell.PieceKnowledgeEvent;

import com.moratan251.psitweaks.client.BladePouchClient;
import com.moratan251.psitweaks.client.DancingBladeClient;
import com.moratan251.psitweaks.client.FilterCardClient;
import com.moratan251.psitweaks.client.SpellUnlockClientEvents;
import com.moratan251.psitweaks.client.combat.CombatEffectsClient;
import com.moratan251.psitweaks.client.config.PsitweaksConfigScreenRegistration;
import com.moratan251.psitweaks.client.config.PsitweaksClientConfig;
import com.moratan251.psitweaks.client.head.MagiciansHeadClient;
import com.moratan251.psitweaks.client.models.PsitweaksClientModels;
import com.moratan251.psitweaks.client.spells.PsitweaksClientSpells;
import com.moratan251.psitweaks.client.gui.BladePouchScreen;
import com.moratan251.psitweaks.client.gui.FilterCardScreen;
import com.moratan251.psitweaks.client.gui.IdeaStorageScreen;
import com.moratan251.psitweaks.client.gui.machine.GuiMaterialMutator;
import com.moratan251.psitweaks.client.gui.machine.GuiProgramResearcher;
import com.moratan251.psitweaks.client.gui.machine.GuiPortableCADAssembler;
import com.moratan251.psitweaks.client.gui.machine.GuiPsionicGenerator;
import com.moratan251.psitweaks.client.gui.machine.GuiSculkEroder;
import com.moratan251.psitweaks.client.gui.machine.GuiTranscendentEnergyCube;
import com.moratan251.psitweaks.client.renderer.DryIceProjectileRenderer;
import com.moratan251.psitweaks.client.renderer.EntityTimeAcceleratorRenderer;
import com.moratan251.psitweaks.client.renderer.SpellGramCircleRenderer;
import com.moratan251.psitweaks.client.renderer.SpellGramZoneRenderer;
import com.moratan251.psitweaks.client.renderer.circle.CircleDesigns;
import com.moratan251.psitweaks.client.renderer.MolecularDividerRenderer;
import com.moratan251.psitweaks.client.renderer.PhononMaserBeamRenderer;
import com.moratan251.psitweaks.client.renderer.TunnelerArrowRenderer;
import com.moratan251.psitweaks.client.renderer.combat.AquaCutterRenderer;
import com.moratan251.psitweaks.client.renderer.combat.DancingBladeRenderer;
import com.moratan251.psitweaks.client.renderer.combat.MicroBlackHoleRenderer;
import com.moratan251.psitweaks.client.renderer.combat.ParadeDecoyRenderer;
import com.moratan251.psitweaks.client.renderer.combat.GroundShockwaveRenderer;
import com.moratan251.psitweaks.client.renderer.combat.AirBulletRenderer;
import com.moratan251.psitweaks.client.renderer.combat.PsiBulletRenderer;
import com.moratan251.psitweaks.client.renderer.combat.MeteorLineBeamRenderer;
import com.moratan251.psitweaks.client.renderer.combat.MeteorLineNightRenderer;
import com.moratan251.psitweaks.client.renderer.combat.PseudoMeteorRenderer;
import com.moratan251.psitweaks.client.render.item.block.RenderTranscendentEnergyCubeItem;
import com.moratan251.psitweaks.common.attachments.PsitweaksAttachments;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributeEvents;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.blocks.PsitweaksBlocks;
import com.moratan251.psitweaks.common.caster.AutonomousCasterRegistry;
import com.moratan251.psitweaks.common.caster.AutonomousCasterSpellHandler;
import com.moratan251.psitweaks.common.caster.VirtualCad;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import com.moratan251.psitweaks.common.chemicals.PsitweaksChemicals;
import com.moratan251.psitweaks.common.config.PsitweaksConfig;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import com.moratan251.psitweaks.common.particles.PsitweaksParticles;
import com.moratan251.psitweaks.client.particles.PsitweaksParticleProviders;
import com.moratan251.psitweaks.common.entities.PsitweaksEntities;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex;
import com.moratan251.psitweaks.common.handler.DimensionalCrystalDropHandler;
import com.moratan251.psitweaks.common.handler.FallConversionHandler;
import com.moratan251.psitweaks.common.handler.FlightPsiCostCaptureHandler;
import com.moratan251.psitweaks.common.handler.MassBlockBreakDropHandler;
import com.moratan251.psitweaks.common.handler.SafetySpellCastHandler;
import com.moratan251.psitweaks.common.handler.SpellPsiRefundCaptureHandler;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.MassBlockBreakScheduler;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.MassHarvestScheduler;
import com.moratan251.psitweaks.common.handler.PsitweaksMekanismGeneratorTweaks;
import com.moratan251.psitweaks.common.items.component.CadBatteryAttributeHandler;
import com.moratan251.psitweaks.common.items.component.ComponentStats;
import com.moratan251.psitweaks.common.items.armor.ArmorSpellDamageAttributeHandler;
import com.moratan251.psitweaks.common.items.armor.PsitweaksArmorMaterials;
import com.moratan251.psitweaks.common.items.ItemGravstringer;
import com.moratan251.psitweaks.common.items.PsitweaksDataComponents;
import com.moratan251.psitweaks.common.items.PsitweaksItemCapabilities;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.items.PsitweaksTabs;
import com.moratan251.psitweaks.common.menu.ModMenuTypes;
import com.moratan251.psitweaks.common.network.PsitweaksNetwork;
import com.moratan251.psitweaks.common.registries.PsitweaksBlockEntityCapabilities;
import com.moratan251.psitweaks.common.registries.PsitweaksBlockEntityTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksIngredientTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismContainerTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismTileEntityTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksModules;
import com.moratan251.psitweaks.common.registries.PsitweaksRecipeSerializers;
import com.moratan251.psitweaks.common.registries.PsitweaksRecipeTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksVillagers;
import com.moratan251.psitweaks.common.spells.PsitweaksListAdapterRegistration;
import com.moratan251.psitweaks.common.spells.PsitweaksSpells;
import com.moratan251.psitweaks.common.spells.translation.DisplayNameTranslationRepository;
import com.moratan251.psitweaks.datagen.providers.PsiCadComponentOverrideProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksFallbackRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.MaterialMutationRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.MysticalAgricultureModelProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksMekanismDataMapProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksLootTableProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksMekanismRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksTagsProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksWorldgenProvider;
import com.moratan251.psitweaks.datagen.providers.ProductiveBeesDataProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksAdvancementProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksBlockStateProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksDamageTypeProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksItemModelProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksLanguageProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksSpellUnlockProvider;
import com.mojang.logging.LogUtils;
import mekanism.client.render.item.TransmitterTypeDecorator;
import mekanism.api.MekanismIMC;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import org.slf4j.Logger;
import vazkii.psi.api.spell.ISpellAcceptor;

@Mod(Psitweaks.MOD_ID)
public class Psitweaks {
    public static final String MOD_ID = "psitweaks";

    private static final Logger LOGGER = LogUtils.getLogger();

    public Psitweaks(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, PsitweaksConfig.COMMON_SPEC, "psitweaks-common.toml");

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(PsitweaksItemCapabilities::registerCapabilities);
        modEventBus.addListener(PsitweaksBlockEntityCapabilities::registerCapabilities);
        modEventBus.addListener(PsitweaksAttributeEvents::onEntityAttributeModification);
        modEventBus.addListener(ParadeHandler::onAttributeCreation);
        modEventBus.addListener(PsitweaksNetwork::registerPayloadHandlers);

        PsitweaksArmorMaterials.register(modEventBus);
        PsitweaksItems.register(modEventBus);
        PsitweaksDataComponents.register(modEventBus);
        PsitweaksBlocks.register(modEventBus);
        PsitweaksEffects.register(modEventBus);
        PsitweaksParticles.register(modEventBus);
        PsitweaksAttributes.register(modEventBus);
        PsitweaksAttachments.register(modEventBus);
        PsitweaksSpells.register(modEventBus);
        PsitweaksListAdapterRegistration.registerBuiltins();
        PsitweaksEntities.register(modEventBus);
        PsitweaksBlockEntityTypes.register(modEventBus);
        PsitweaksRecipeTypes.register(modEventBus);
        PsitweaksRecipeSerializers.register(modEventBus);
        PsitweaksIngredientTypes.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        MekanismCompat.register(modEventBus);
        PsitweaksTabs.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerConfig(
                    ModConfig.Type.CLIENT,
                    PsitweaksClientConfig.CLIENT_SPEC,
                    "psitweaks-client.toml"
            );
            PsitweaksConfigScreenRegistration.register(modContainer);
            PsitweaksClientSpells.register(modEventBus);
            PsitweaksClientModels.register(modEventBus);
            MagiciansHeadClient.register(modEventBus);
            DisplayNameTranslationRepository.registerClientReloadListeners(modEventBus);
            ClientModEvents.register(modEventBus);
            MekanismCompat.registerClient(modEventBus);
            SpellUnlockClientEvents.register();
            FilterCardClient.registerEvents();
            BladePouchClient.registerEvents();
            DancingBladeClient.registerEvents();
            CombatEffectsClient.registerEvents(modEventBus);
            com.moratan251.psitweaks.client.SilenceZoneSounds.registerEvents();
            com.moratan251.psitweaks.client.SpellGramIntegrityHud.registerEvents(modEventBus);
            PsitweaksParticleProviders.register(modEventBus);
        } else {
            DisplayNameTranslationRepository.registerServerReloadListeners(NeoForge.EVENT_BUS);
        }

        PsitweaksVillagers.register(modEventBus);

        modEventBus.addListener(this::registerProviders);

        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MassBlockBreakDropHandler::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MassBlockBreakDropHandler::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.entities.SpellGram.zone.EntityInterferenceZone::onEntityTeleport);
        PsiEvents.register(PreSpellCastEvent.class, SafetySpellCastHandler::onPreSpellCast);
        PsiEvents.register(PreSpellCastEvent.class, SpellPsiRefundCaptureHandler::onPreSpellCast);
        PsiEvents.register(PreSpellCastEvent.class, FlightPsiCostCaptureHandler::onPreSpellCast);
        PsiEvents.register(PreSpellCastEvent.class, DimensionalCrystalDropHandler::onPreSpellCast);
        // 自律詠唱機の Psi 不足判定は他の handler が確定させたコストを見るため最後に登録する。
        PsiEvents.register(PreSpellCastEvent.class, AutonomousCasterSpellHandler::onPreSpellCast);
        PsiEvents.register(SpellCastEvent.class, DimensionalCrystalDropHandler::onSpellCast);
        PsiEvents.register(vazkii.psi.api.cad.CADStatEvent.class, VirtualCad::onCadStat);
        PsiEvents.register(PieceKnowledgeEvent.class, SpellUnlockHandler::onPieceKnowledge);
        PsiEvents.register(vazkii.psi.api.exosuit.PsiArmorEvent.class, PlayerPsiEventHandler::onPsiCurioEvent);
        PsiEvents.register(vazkii.psi.api.cad.RegenPsiEvent.class, RegenCooldownHandler::onRegenPsi);
        NeoForge.EVENT_BUS.addListener(MassBlockBreakScheduler::onServerTick);
        NeoForge.EVENT_BUS.addListener(MassBlockBreakScheduler::onServerStopping);
        NeoForge.EVENT_BUS.addListener(MassHarvestScheduler::onServerTick);
        NeoForge.EVENT_BUS.addListener(MassHarvestScheduler::onServerStopping);
        NeoForge.EVENT_BUS.addListener(AutonomousCasterRegistry::onServerStopped);
        NeoForge.EVENT_BUS.addListener(SpellGramIndex::onServerStopped);
        NeoForge.EVENT_BUS.addListener(FallConversionHandler::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(FallConversionHandler::onEntityTick);
        NeoForge.EVENT_BUS.addListener(CadBatteryAttributeHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(CadBatteryAttributeHandler::onItemTooltip);

        // TODO(port): Re-enable client/server proxy handlers after proxy classes are ported.
        // proxyPsitweaks = dist.isClient() ? new ClientProxyPsitweaks() : new ServerProxyPsitweaks();
        // proxyPsitweaks.registerHandlers();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("PsiTweaks common setup");

        event.enqueueWork(ComponentStats::registerAssemblyStats);
        event.enqueueWork(ComponentStats::registerCoreStats);
        event.enqueueWork(ComponentStats::registerBatteryStats);
        event.enqueueWork(PsitweaksItems::registerCurioItems);
        // 解説書の 作動式: 放射線注入 の項目は、このフラグが真のときだけ出す。
        event.enqueueWork(() -> vazkii.patchouli.api.PatchouliAPI.get().setConfigFlag(
                MekanismCompat.RADIATION_INJECTION_BOOK_FLAG, MekanismCompat.isRadiationInjectionEnabled()));
        MekanismCompat.commonSetup(event);

        // TODO(port): Re-enable after NetworkHandler is ported.
        // NetworkHandler.registerMessages();
    }

    private void registerProviders(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();

        generator.addProvider(event.includeClient(), new PsitweaksBlockStateProvider(packOutput));
        generator.addProvider(event.includeClient(), new PsitweaksItemModelProvider(packOutput));
        if (event.includeClient() && ModList.get().isLoaded("mysticalagriculture")) {
            generator.addProvider(true, new MysticalAgricultureModelProvider(
                    packOutput, ModList.get().isLoaded("mysticalagradditions")));
        }
        generator.addProvider(event.includeClient(), new PsitweaksLanguageProvider(packOutput, "en_us"));
        generator.addProvider(event.includeClient(), new PsitweaksLanguageProvider(packOutput, "ja_jp"));
        generator.addProvider(event.includeServer(), new PsiTweaksLootTableProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsitweaksDamageTypeProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiCadComponentOverrideProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiTweaksTagsProvider(packOutput));
        generator.addProvider(event.includeServer(), new ProductiveBeesDataProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiTweaksRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiTweaksFallbackRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiTweaksMekanismRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiTweaksMekanismDataMapProvider(packOutput));
        generator.addProvider(event.includeServer(), new MaterialMutationRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsitweaksSpellUnlockProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsitweaksSpellPieceGroupProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsiTweaksWorldgenProvider(packOutput));
        generator.addProvider(event.includeServer(), new PsitweaksAdvancementProvider(
                packOutput, event.getLookupProvider(), event.getExistingFileHelper()));
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.debug("PsiTweaks server starting");
    }

    public static class ClientModEvents {
        private static final ResourceLocation ACTIVE_PROPERTY = Psitweaks.location("active");

        private static void register(IEventBus modEventBus) {
            modEventBus.addListener(ClientModEvents::onClientSetup);
            modEventBus.addListener(ClientModEvents::onRegisterMenuScreens);
            modEventBus.addListener(ClientModEvents::onRegisterEntityRenderers);
        }

        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("PsiTweaks client setup");

            event.enqueueWork(() -> {
                registerBowProperties(PsitweaksItems.PSIMETAL_BOW, BowItem.MAX_DRAW_DURATION);
                FilterCardClient.registerItemProperties();
                BladePouchClient.registerItemProperties();
                registerBowProperties(PsitweaksItems.GRAVSTRINGER, ItemGravstringer.FULL_DRAW_TICKS);
                ItemProperties.register(PsitweaksItems.GRAVSTRINGER.get(), Psitweaks.location("tunneler_loaded"),
                        (stack, level, entity, seed) -> entity instanceof Player player
                                && player.getProjectile(stack).is(PsitweaksItems.TUNNELER.get()) ? 1.0F : 0.0F);
                ItemProperties.register(PsitweaksItems.PORTABLE_SPELL_PROGRAMMER.get(), ACTIVE_PROPERTY,
                        (stack, level, entity, seed) -> {
                            var spell = stack.get(ModDataComponents.SPELL.get());
                            // Match Psi's TileProgrammer.isEnabled(), including unfinished spells.
                            return spell != null && !spell.grid.isEmpty() ? 1.0F : 0.0F;
                        });
                registerActiveSpellProperties(
                        PsitweaksItems.ADVANCED_SPELL_BULLET,
                        PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP,
                        PsitweaksItems.ADVANCED_SPELL_BULLET_MINE,
                        PsitweaksItems.ADVANCED_SPELL_BULLET_CHARGE,
                        PsitweaksItems.ADVANCED_SPELL_BULLET_GRENADE,
                        PsitweaksItems.ADVANCED_SPELL_BULLET_PROJECTILE,
                        PsitweaksItems.ADVANCED_SPELL_BULLET_CIRCLE,
                        PsitweaksItems.RESONANT_SPELL_BULLET,
                        PsitweaksItems.RESONANT_SPELL_BULLET_LOOP,
                        PsitweaksItems.RESONANT_SPELL_BULLET_MINE,
                        PsitweaksItems.RESONANT_SPELL_BULLET_CHARGE,
                        PsitweaksItems.RESONANT_SPELL_BULLET_GRENADE,
                        PsitweaksItems.RESONANT_SPELL_BULLET_PROJECTILE,
                        PsitweaksItems.RESONANT_SPELL_BULLET_CIRCLE,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET_MINE,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET_CHARGE,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET_GRENADE,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET_PROJECTILE,
                        PsitweaksItems.SUBLIMATED_SPELL_BULLET_CIRCLE,
                        PsitweaksItems.AWAKENED_SPELL_BULLET,
                        PsitweaksItems.AWAKENED_SPELL_BULLET_LOOP,
                        PsitweaksItems.AWAKENED_SPELL_BULLET_MINE,
                        PsitweaksItems.AWAKENED_SPELL_BULLET_CHARGE,
                        PsitweaksItems.AWAKENED_SPELL_BULLET_GRENADE,
                        PsitweaksItems.AWAKENED_SPELL_BULLET_PROJECTILE,
                        PsitweaksItems.AWAKENED_SPELL_BULLET_CIRCLE,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET_LOOP,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET_MINE,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CHARGE,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET_GRENADE,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET_PROJECTILE,
                        PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CIRCLE
                );
            });
        }

        public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.PORTABLE_CAD_ASSEMBLER.get(), GuiPortableCADAssembler::new);
            event.register(ModMenuTypes.PORTABLE_SPELL_PROGRAMMER.get(), com.moratan251.psitweaks.client.gui.machine.GuiPortableSpellProgrammer::new);
            event.register(ModMenuTypes.IDEA_STORAGE.get(), IdeaStorageScreen::new);
            event.register(ModMenuTypes.FILTER_CARD.get(), FilterCardScreen::new);
            event.register(ModMenuTypes.BLADE_POUCH.get(), BladePouchScreen::new);
            event.register(ModMenuTypes.IDEASPACE_CONNECTOR.get(), com.moratan251.psitweaks.client.gui.IdeaspaceConnectorScreen::new);
        }

        public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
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
                event.registerEntityRenderer(PsitweaksEntities.DECONTAMINATION.get(),
                        com.moratan251.psitweaks.client.renderer.DecontaminationRenderer::new);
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

        @SafeVarargs
        private static void registerActiveSpellProperties(DeferredItem<? extends Item>... items) {
            for (DeferredItem<? extends Item> item : items) {
                ItemProperties.register(item.get(), ACTIVE_PROPERTY, (stack, level, entity, seed) -> hasSpell(stack));
            }
        }

        private static float hasSpell(ItemStack stack) {
            return ISpellAcceptor.hasSpell(stack) ? 1.0F : 0.0F;
        }

        private static void registerBowProperties(DeferredItem<? extends Item> item, float fullDrawTicks) {
            ItemProperties.register(item.get(), ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                            && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(item.get(), ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> {
                        if (entity == null || entity.getUseItem() != stack) {
                            return 0.0F;
                        }
                        return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / fullDrawTicks;
                    });
        }
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
