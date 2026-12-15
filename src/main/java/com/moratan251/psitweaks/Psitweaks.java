package com.moratan251.psitweaks;

import com.moratan251.psitweaks.client.proxy.ClientProxyPsitweaks;
import com.moratan251.psitweaks.client.config.PsitweaksClientConfig;
import com.moratan251.psitweaks.client.config.PsitweaksConfigScreenRegistration;
import com.moratan251.psitweaks.client.renderer.EmptyRenderer;
import com.moratan251.psitweaks.client.gui.machine.ModMenuTypes;
import com.moratan251.psitweaks.common.handler.SpellUnlockHandler;
import com.moratan251.psitweaks.common.handler.ParadeHandler;
import com.moratan251.psitweaks.common.handler.PlayerPsiEventHandler;
import com.moratan251.psitweaks.common.handler.RegenCooldownHandler;
import vazkii.psi.api.spell.PreSpellCastEvent;
import vazkii.psi.api.spell.SpellCastEvent;
import vazkii.psi.api.spell.PieceKnowledgeEvent;
import com.moratan251.psitweaks.client.BladePouchClient;
import com.moratan251.psitweaks.client.DancingBladeClient;
import com.moratan251.psitweaks.client.FilterCardClient;
import com.moratan251.psitweaks.client.SpellUnlockClientEvents;
import com.moratan251.psitweaks.client.combat.CombatEffectsClient;
import com.moratan251.psitweaks.client.head.MagiciansHeadClient;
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
import com.moratan251.psitweaks.common.config.PsitweaksConfig;
import com.moratan251.psitweaks.common.handler.NetworkHandler;
import com.moratan251.psitweaks.common.handler.MassBlockBreakDropHandler;
import com.moratan251.psitweaks.common.handler.SafetySpellCastHandler;
import com.moratan251.psitweaks.common.handler.SpellPsiRefundCaptureHandler;
import com.moratan251.psitweaks.common.handler.DimensionalCrystalDropHandler;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import com.moratan251.psitweaks.common.particles.PsitweaksParticles;
import com.moratan251.psitweaks.client.particles.PsitweaksParticleProviders;
import com.moratan251.psitweaks.common.entities.PsitweaksEntities;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.MassBlockBreakScheduler;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.MassHarvestScheduler;
import com.moratan251.psitweaks.common.handler.PsitweaksMekanismGeneratorTweaks;
import com.moratan251.psitweaks.common.items.component.CadBatteryAttributeHandler;
import com.moratan251.psitweaks.common.items.component.ComponentStats;
import com.moratan251.psitweaks.common.items.armor.ArmorSpellDamageAttributeHandler;
import com.moratan251.psitweaks.common.items.ItemGravstringer;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.items.component.CadBatteryAttributeHandler;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import com.moratan251.psitweaks.common.registries.PsitweaksBlockEntityTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksIngredientTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismContainerTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismTileEntityTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksModules;
import com.moratan251.psitweaks.common.registries.PsitweaksRecipeSerializers;
import com.moratan251.psitweaks.common.registries.PsitweaksRecipeTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksVillagers;
import com.mojang.logging.LogUtils;
import com.moratan251.psitweaks.common.items.PsitweaksTabs;
//import com.moratan251.psitweaks.common.registries.PsitweaksModules;
import com.moratan251.psitweaks.common.proxy.IProxyPsitweaks;
import com.moratan251.psitweaks.common.proxy.ServerProxyPsitweaks;
import com.moratan251.psitweaks.common.spells.PsitweaksListAdapterRegistration;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.MassBlockBreakScheduler;
import com.moratan251.psitweaks.common.spells.translation.DisplayNameTranslationRepository;
import com.moratan251.psitweaks.common.entities.PsitweaksEntities;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksFallbackRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.MaterialMutationRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.MysticalAgricultureModelProvider;
import com.moratan251.psitweaks.datagen.providers.ProductiveBeesDataProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksFallbackRecipeProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksBlockStateProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksItemModelProvider;
import com.moratan251.psitweaks.datagen.providers.PsitweaksLanguageProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksLootTableProvider;
import com.moratan251.psitweaks.datagen.providers.PsiTweaksTagsProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.spell.ISpellAcceptor;

import java.lang.reflect.Method;

import static net.minecraftforge.fml.loading.FMLEnvironment.dist;


// The value here should match an entry in the META-INF/mods.toml file
@Mod(Psitweaks.MOD_ID)
public class Psitweaks {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "psitweaks";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    public static IProxyPsitweaks proxyPsitweaks;
    // Create a Deferred Register to hold Blocks which will all be registered under the "examplemod" namespace

    @SuppressWarnings("removal")
    public Psitweaks(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        PsitweaksListAdapterRegistration.registerBuiltins();

        if (dist.isClient()) {
            ModLoadingContext.get().registerConfig(
                    ModConfig.Type.CLIENT,
                    PsitweaksClientConfig.CLIENT_SPEC,
                    "psitweaks-client.toml"
            );
            DisplayNameTranslationRepository.registerClientReloadListeners(modEventBus);
            PsitweaksConfigScreenRegistration.register();
        } else if (dist.isDedicatedServer()) {
            DisplayNameTranslationRepository.registerServerReloadListeners(MinecraftForge.EVENT_BUS);
        }

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, PsitweaksConfig.COMMON_SPEC, "psitweaks-common.toml");

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::enqueueIMC);
        modEventBus.addListener(com.moratan251.psitweaks.common.handler.ParadeHandler::onAttributeCreation);


        PsitweaksItems.register(modEventBus);
        PsitweaksBlocks.register(modEventBus);
        PsitweaksBlockEntityTypes.register(modEventBus);
        MekanismCompat.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);
        PsitweaksRecipeTypes.register(modEventBus);
        PsitweaksRecipeSerializers.register(modEventBus);
        PsitweaksVillagers.register(modEventBus);
        registerTConstructCompat(modEventBus);


        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(ArmorSpellDamageAttributeHandler::onItemAttributeModifier);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MassBlockBreakDropHandler::onEntityJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, SafetySpellCastHandler::onPreSpellCast);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, SpellPsiRefundCaptureHandler::onPreSpellCast);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DimensionalCrystalDropHandler::onPreSpellCast);
        MinecraftForge.EVENT_BUS.addListener(DimensionalCrystalDropHandler::onSpellCast);
        MinecraftForge.EVENT_BUS.addListener(MassBlockBreakScheduler::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(MassBlockBreakScheduler::onServerStopping);
        MinecraftForge.EVENT_BUS.addListener(CadBatteryAttributeHandler::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(CadBatteryAttributeHandler::onItemTooltip);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.entities.SpellGram.zone.EntityInterferenceZone::onEntityTeleport);
        // 自律詠唱機の Psi 不足判定は他の handler が確定させたコストを見るため、同じ優先度の最後に登録する。
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.moratan251.psitweaks.common.caster.AutonomousCasterSpellHandler::onPreSpellCast);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.caster.VirtualCad::onCadStat);
        MinecraftForge.EVENT_BUS.addListener(SpellUnlockHandler::onPieceKnowledge);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.handler.RegenCooldownHandler::onRegenPsi);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.spells.spellpiece.trick.MassHarvestScheduler::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.spells.spellpiece.trick.MassHarvestScheduler::onServerStopping);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.caster.AutonomousCasterRegistry::onServerStopped);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex::onServerStopped);
        MinecraftForge.EVENT_BUS.addListener(com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex::onLevelTickPost);

        // Register the item to a creative tab
        PsitweaksTabs.register(modEventBus);

        if (dist.isClient()) {
            MekanismCompat.registerClient(modEventBus);
            com.moratan251.psitweaks.client.ClientSetup.registerClientEvents(modEventBus);
        }

        PsitweaksEffects.register(modEventBus);
        com.moratan251.psitweaks.common.particles.PsitweaksParticles.register(modEventBus);
        PsitweaksAttributes.register(modEventBus);
        com.moratan251.psitweaks.common.attachments.PsitweaksAttachments.register(modEventBus);
        com.moratan251.psitweaks.common.registries.PsitweaksIngredientTypes.register(modEventBus);

        modEventBus.addListener(this::registerProviders);

        PsitweaksEntities.register(modEventBus);

        proxyPsitweaks = (IProxyPsitweaks) (dist.isClient() ? new ClientProxyPsitweaks() : new ServerProxyPsitweaks());
        proxyPsitweaks.registerHandlers();

        //ComponentStats.onCommonSetup(modEventBus);


    }

    private void commonSetup(final FMLCommonSetupEvent event) {

        NetworkHandler.registerMessages();
        // 解説書の 作動式: 放射線注入 の項目は、このフラグが真のときだけ出す。
        event.enqueueWork(() -> vazkii.patchouli.api.PatchouliAPI.get().setConfigFlag(
                MekanismCompat.RADIATION_INJECTION_BOOK_FLAG, MekanismCompat.isRadiationInjectionEnabled()));
        MekanismCompat.commonSetup(event);

    }

    private void enqueueIMC(final InterModEnqueueEvent event) {
        MekanismCompat.enqueueIMC();
    }

    private static void registerTConstructCompat(IEventBus modEventBus) {
        if (!ModList.get().isLoaded("tconstruct")) {
            return;
        }

        try {
            Class<?> compatClass = Class.forName("com.moratan251.psitweaks.compat.tconstruct.PsitweaksTConstructCompat");
            Method registerMethod = compatClass.getMethod("register", IEventBus.class);
            registerMethod.invoke(null, modEventBus);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Tinker's Construct is not installed or available", e);
        }
    }



    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = "psitweaks", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        private static final ResourceLocation ACTIVE_PROPERTY = Psitweaks.location("active");

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            registerActiveSpellProperties(
                    PsitweaksItems.FLASH_RING,
                    PsitweaksItems.ADVANCED_SPELL_BULLET,
                    PsitweaksItems.ADVANCED_SPELL_BULLET_PROJECTILE,
                    PsitweaksItems.ADVANCED_SPELL_BULLET_CHARGE,
                    PsitweaksItems.ADVANCED_SPELL_BULLET_MINE,
                    PsitweaksItems.ADVANCED_SPELL_BULLET_GRENADE,
                    PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP,
                    PsitweaksItems.ADVANCED_SPELL_BULLET_CIRCLE,
                    PsitweaksItems.RESONANT_SPELL_BULLET,
                    PsitweaksItems.RESONANT_SPELL_BULLET_PROJECTILE,
                    PsitweaksItems.RESONANT_SPELL_BULLET_CHARGE,
                    PsitweaksItems.RESONANT_SPELL_BULLET_MINE,
                    PsitweaksItems.RESONANT_SPELL_BULLET_GRENADE,
                    PsitweaksItems.RESONANT_SPELL_BULLET_LOOP,
                    PsitweaksItems.RESONANT_SPELL_BULLET_CIRCLE,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET_PROJECTILE,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET_CHARGE,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET_MINE,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET_GRENADE,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP,
                    PsitweaksItems.SUBLIMATED_SPELL_BULLET_CIRCLE,
                    PsitweaksItems.AWAKENED_SPELL_BULLET,
                    PsitweaksItems.AWAKENED_SPELL_BULLET_PROJECTILE,
                    PsitweaksItems.AWAKENED_SPELL_BULLET_CHARGE,
                    PsitweaksItems.AWAKENED_SPELL_BULLET_MINE,
                    PsitweaksItems.AWAKENED_SPELL_BULLET_GRENADE,
                    PsitweaksItems.AWAKENED_SPELL_BULLET_LOOP,
                    PsitweaksItems.AWAKENED_SPELL_BULLET_CIRCLE,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET_PROJECTILE,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CHARGE,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET_MINE,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET_GRENADE,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET_LOOP,
                    PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CIRCLE
            );
        }

        @SafeVarargs
        private static void registerActiveSpellProperties(RegistryObject<? extends Item>... items) {
            for (RegistryObject<? extends Item> item : items) {
                ItemProperties.register(item.get(), ACTIVE_PROPERTY,
                        (stack, world, entity, seed) -> hasSpell(stack));
            }
        }

        private static float hasSpell(ItemStack stack) {
            return stack.getCapability(PsiAPI.SPELL_ACCEPTOR_CAPABILITY)
                    .map(ISpellAcceptor::containsSpell)
                    .orElse(false) ? 1f : 0f;
        }

    }


    private void registerProviders(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput packOutput = gen.getPackOutput();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        gen.addProvider(event.includeServer(), new PsiTweaksRecipeProvider(packOutput));
        gen.addProvider(event.includeServer(), new PsiTweaksFallbackRecipeProvider(packOutput));
        gen.addProvider(event.includeServer(), new MaterialMutationRecipeProvider(packOutput));
        gen.addProvider(event.includeServer(), new ProductiveBeesDataProvider(packOutput));
        gen.addProvider(event.includeServer(), new PsiTweaksLootTableProvider(packOutput));
        gen.addProvider(event.includeClient(), new PsitweaksLanguageProvider(packOutput, "en_us"));
        gen.addProvider(event.includeClient(), new PsitweaksLanguageProvider(packOutput, "ja_jp"));
        gen.addProvider(event.includeClient(), new PsitweaksItemModelProvider(packOutput, fileHelper));
        gen.addProvider(event.includeClient(), new PsitweaksBlockStateProvider(packOutput, fileHelper));
        if (event.includeClient() && ModList.get().isLoaded("mysticalagriculture")) {
            gen.addProvider(true, new MysticalAgricultureModelProvider(
                    packOutput,
                    ModList.get().isLoaded("mysticalagradditions")
            ));
        }
        PsiTweaksTagsProvider.Blocks blockTags = new PsiTweaksTagsProvider.Blocks(packOutput, event.getLookupProvider(), fileHelper);
        gen.addProvider(event.includeServer(), blockTags);
        gen.addProvider(event.includeServer(), new PsiTweaksTagsProvider.Items(packOutput, event.getLookupProvider(), blockTags.contentsGetter(), fileHelper));
        gen.addProvider(event.includeServer(), new PsiTweaksTagsProvider.Fluids(packOutput, event.getLookupProvider(), fileHelper));
        gen.addProvider(event.includeServer(), new PsiTweaksTagsProvider.Biomes(packOutput, event.getLookupProvider(), fileHelper));
        gen.addProvider(event.includeServer(), new PsiTweaksTagsProvider.PoiTypes(packOutput, event.getLookupProvider(), fileHelper));
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
