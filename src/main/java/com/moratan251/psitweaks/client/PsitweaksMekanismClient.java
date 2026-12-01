package com.moratan251.psitweaks.client;

import com.moratan251.psitweaks.client.gui.machine.GuiAutonomousCaster;
import com.moratan251.psitweaks.client.gui.machine.GuiMaterialMutator;
import com.moratan251.psitweaks.client.gui.machine.GuiProgramResearcher;
import com.moratan251.psitweaks.client.gui.machine.GuiPsionicGenerator;
import com.moratan251.psitweaks.client.gui.machine.GuiSculkEroder;
import com.moratan251.psitweaks.client.gui.machine.GuiTranscendentEnergyCube;
import com.moratan251.psitweaks.client.render.tile.ProgramHologramGlyphs;
import com.moratan251.psitweaks.client.render.tile.RenderAutonomousCaster;
import com.moratan251.psitweaks.client.render.tile.RenderProgramResearcher;
import com.moratan251.psitweaks.client.render.tile.RenderTranscendentEnergyCube;
import com.moratan251.psitweaks.common.caster.VirtualCad;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismContainerTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismTileEntityTypes;
import com.moratan251.psitweaks.common.tile.machine.AutonomousCasterBlockEntity;
import mekanism.client.ClientRegistrationUtil;
import mekanism.client.render.item.TransmitterTypeDecorator;
import mekanism.client.render.transmitter.RenderUniversalCable;
import mekanism.common.util.ItemDataUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class PsitweaksMekanismClient {

    private PsitweaksMekanismClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(PsitweaksMekanismClient::onClientSetup);
        modEventBus.addListener(PsitweaksMekanismClient::registerItemDecorations);
        modEventBus.addListener(PsitweaksMekanismClient::onRegisterRenderers);
        modEventBus.addListener(PsitweaksMekanismClient::onRegisterClientReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(PsitweaksMekanismClient::onItemTooltip);
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistrationUtil.registerScreen(PsitweaksMekanismContainerTypes.SCULK_ERODER, GuiSculkEroder::new);
            ClientRegistrationUtil.registerScreen(PsitweaksMekanismContainerTypes.PROGRAM_RESEARCHER, GuiProgramResearcher::new);
            ClientRegistrationUtil.registerScreen(PsitweaksMekanismContainerTypes.MATERIAL_MUTATOR, GuiMaterialMutator::new);
            ClientRegistrationUtil.registerScreen(PsitweaksMekanismContainerTypes.PSIONIC_GENERATOR, GuiPsionicGenerator::new);
            ClientRegistrationUtil.registerScreen(PsitweaksMekanismContainerTypes.AUTONOMOUS_CASTER, GuiAutonomousCaster::new);
            ClientRegistrationUtil.registerScreen(PsitweaksMekanismContainerTypes.TRANSCENDENT_ENERGY_CUBE, GuiTranscendentEnergyCube::new);
        });
    }

    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        TransmitterTypeDecorator.registerDecorators(event, PsitweaksMekanismBlocks.TRANSCENDENT_CABLE);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PsitweaksMekanismTileEntityTypes.AUTONOMOUS_CASTER.get(), RenderAutonomousCaster::new);
        event.registerBlockEntityRenderer(PsitweaksMekanismTileEntityTypes.PROGRAM_RESEARCHER.get(), RenderProgramResearcher::new);
        event.registerBlockEntityRenderer(PsitweaksMekanismTileEntityTypes.TRANSCENDENT_ENERGY_CUBE.get(), RenderTranscendentEnergyCube::new);
        // Mekanism はケーブルの中身（エネルギー）の描画を tier ごとの型に登録するので、超越ケーブルの型にも登録する。
        event.registerBlockEntityRenderer(PsitweaksMekanismTileEntityTypes.TRANSCENDENT_CABLE.get(), RenderUniversalCable::new);
    }

    private static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(ProgramHologramGlyphs.RELOAD_LISTENER);
    }

    /** 回収した自律詠唱機のブロックアイテムに、残っている内部 Psi・設定・メモリを出す。 */
    private static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.asItem())) {
            return;
        }
        CompoundTag data = ItemDataUtils.getDataMapIfPresent(stack);
        if (data == null) {
            return;
        }
        if (data.contains(AutonomousCasterBlockEntity.TAG_STORED_PSI, Tag.TAG_INT)) {
            event.getToolTip().add(Component.translatable("tooltip.psitweaks.autonomous_caster.psi",
                    data.getInt(AutonomousCasterBlockEntity.TAG_STORED_PSI)).withStyle(ChatFormatting.GRAY));
        }
        if (data.contains(AutonomousCasterBlockEntity.TAG_STORED_SETTINGS, Tag.TAG_COMPOUND)) {
            event.getToolTip().add(Component.translatable("tooltip.psitweaks.autonomous_caster.settings")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (data.contains(AutonomousCasterBlockEntity.TAG_STORED_MEMORY, Tag.TAG_COMPOUND)) {
            int storedValues = VirtualCad.Memory.fromTag(data.getCompound(AutonomousCasterBlockEntity.TAG_STORED_MEMORY))
                    .storedValueCount();
            if (storedValues > 0) {
                event.getToolTip().add(Component.translatable("tooltip.psitweaks.autonomous_caster.memory", storedValues)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
