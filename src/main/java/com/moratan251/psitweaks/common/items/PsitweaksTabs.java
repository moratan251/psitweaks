package com.moratan251.psitweaks.common.items;

import com.moratan251.psitweaks.common.blocks.PsitweaksBlocks;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class PsitweaksTabs {

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"psitweaks");

    public static final RegistryObject<CreativeModeTab> PSITWEAKS_TAB = TABS.register("psitweaks",
            () -> CreativeModeTab.builder().
                    title(Component.translatable("creativetabs.psitweaks")).
                    icon(PsitweaksItems.ALLOY_PSION.get()::getDefaultInstance).
                    displayItems((((pParameters, pOutput) -> {
                        pOutput.accept(PsitweaksItems.MOVAL_SUIT_HELMET.get());
                        pOutput.accept(PsitweaksItems.MOVAL_SUIT_CHESTPLATE.get());
                        pOutput.accept(PsitweaksItems.MOVAL_SUIT_LEGGINGS.get());
                        pOutput.accept(PsitweaksItems.MOVAL_SUIT_BOOTS.get());
                        pOutput.accept(PsitweaksItems.MOVAL_SUIT_LEGGINGS_IVORY.get());
                        pOutput.accept(PsitweaksItems.PSIMETAL_BOW.get());
                        pOutput.accept(PsitweaksItems.GRAVSTRINGER.get());
                        pOutput.accept(PsitweaksItems.CURIOS_CONTROLLER.get());
                        pOutput.accept(PsitweaksItems.AUTO_CASTER_SECOND.get());
                        pOutput.accept(PsitweaksItems.AUTO_CASTER_TICK.get());
                        pOutput.accept(PsitweaksItems.AUTO_CASTER_CUSTOM_TICK.get());
                        pOutput.accept(PsitweaksItems.FLASH_CHARM.get());
                        pOutput.accept(PsitweaksItems.FILTER_CARD.get());
                        pOutput.accept(PsitweaksItems.BLADE_POUCH.get());
                        pOutput.accept(PsitweaksItems.ZONE_RECEIVER.get());
                        pOutput.accept(PsitweaksItems.ENRICHED_PSIGEM.get());
                        pOutput.accept(PsitweaksItems.ENRICHED_EBONY.get());
                        pOutput.accept(PsitweaksItems.ENRICHED_IVORY.get());
                        pOutput.accept(PsitweaksItems.ENRICHED_ECHO.get());
                        pOutput.accept(PsitweaksItems.ENRICHED_HYPOSTASIS.get());
                        pOutput.accept(PsitweaksItems.ALLOY_PSION.get());
                        pOutput.accept(PsitweaksItems.ALLOY_PSIONIC_ECHO.get());
                        pOutput.accept(PsitweaksItems.ALLOY_HYPOSTASIS.get());
                        pOutput.accept(PsitweaksItems.PHILOSOPHERS_STONE.get());
                        pOutput.accept(PsitweaksItems.PSIONIC_ECHO.get());

                        pOutput.accept(PsitweaksItems.HEAVY_PSIMETAL_SCRAP.get());
                        pOutput.accept(PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get());
                        pOutput.accept(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get());
                        pOutput.accept(PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get());
                        pOutput.accept(PsitweaksItems.FLASH_RING.get());
                        pOutput.accept(PsitweaksItems.PSIONIC_FACTOR.get());
                        pOutput.accept(PsitweaksItems.PSIONIC_FACTOR_IVORY.get());
                        pOutput.accept(PsitweaksItems.PSIONIC_FACTOR_EBONY.get());
                        pOutput.accept(PsitweaksItems.CHAOTIC_FACTOR.get());
                        pOutput.accept(PsitweaksItems.QUANTUM_FACTOR.get());
                        pOutput.accept(PsitweaksItems.GRAVITON_FACTOR.get());
                        pOutput.accept(PsitweaksItems.HARDENED_CAPSULE.get());
                        pOutput.accept(PsitweaksItems.FLASH_COIL.get());
                        pOutput.accept(PsitweaksItems.FLASH_CHIP.get());
                        pOutput.accept(PsitweaksItems.NANO_REACTOR.get());
                        pOutput.accept(PsitweaksItems.STRING_A.get());
                        pOutput.accept(PsitweaksItems.QUANTIZED_PLATE.get());
                        pOutput.accept(PsitweaksItems.GRAVITIZED_PLATE.get());
                        pOutput.accept(PsitweaksItems.UNFATHOMABLE_COMPONENT.get());
                        pOutput.accept(PsitweaksItems.PHOTON_GLITTER.get());
                        pOutput.accept(PsitweaksItems.WAVE_FRAGMENT.get());
                        pOutput.accept(PsitweaksItems.SUPERSTRING.get());
                        pOutput.accept(PsitweaksItems.QUANTIZE_ARROWHEAD.get());
                        pOutput.accept(PsitweaksItems.TUNNELER.get());
                        pOutput.accept(PsitweaksItems.PSIMETAL_NUGGET.get());
                        pOutput.accept(PsitweaksItems.IVORY_PSIMETAL_NUGGET.get());
                        pOutput.accept(PsitweaksItems.EBONY_PSIMETAL_NUGGET.get());

                        pOutput.accept(PsitweaksItems.CHAOTIC_PSIMETAL.get());
                        pOutput.accept(PsitweaksItems.CHAOTIC_PSIMETAL_NUGGET.get());
                        pOutput.accept(PsitweaksItems.FLASHMETAL.get());
                        pOutput.accept(PsitweaksItems.FLASHMETAL_NUGGET.get());
                        pOutput.accept(PsitweaksItems.HEAVY_PSIMETAL.get());
                        pOutput.accept(PsitweaksItems.HEAVY_PSIMETAL_NUGGET.get());
                        pOutput.accept(PsitweaksItems.ANTINITE_INGOT.get());
                        pOutput.accept(PsitweaksItems.ANTINITE_NUGGET.get());
                        pOutput.accept(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get());
                        pOutput.accept(PsitweaksItems.PSYCHEONIC_METAL_NUGGET.get());

                        pOutput.accept(PsitweaksItems.UNREFINED_FLASHMETAL.get());
                        pOutput.accept(PsitweaksItems.RAW_ANTINITE.get());
                        pOutput.accept(PsitweaksItems.CRYSTAL_ANTINITE.get());
                        pOutput.accept(PsitweaksItems.SHARD_ANTINITE.get());
                        pOutput.accept(PsitweaksItems.CLUMP_ANTINITE.get());
                        pOutput.accept(PsitweaksItems.DIRTY_DUST_ANTINITE.get());
                        pOutput.accept(PsitweaksItems.ANTINITE_DUST.get());

                        pOutput.accept(PsitweaksItems.ECHO_PELLET.get());
                        pOutput.accept(PsitweaksItems.PELLET_NEPTUNIUM.get());
                        pOutput.accept(PsitweaksItems.PELLET_AMERICIUM.get());
                        pOutput.accept(PsitweaksItems.DIMENSIONAL_CRYSTAL.get());
                        pOutput.accept(PsitweaksItems.HYPOSTASIS_GEM.get());
                        pOutput.accept(PsitweaksItems.JADE.get());
                        pOutput.accept(PsitweaksItems.MAGATAMA.get());
                        pOutput.accept(PsitweaksItems.ECHO_SHEET.get());
                        pOutput.accept(PsitweaksItems.MAGICIANS_HEAD.get());

                        pOutput.accept(PsitweaksItems.CAD_ASSEMBLY_ALLOY_PSION.get());
                        pOutput.accept(PsitweaksItems.CAD_ASSEMBLY_CHAOTIC_PSIMETAL.get());
                        pOutput.accept(PsitweaksItems.CAD_ASSEMBLY_FLASHMETAL.get());
                        pOutput.accept(PsitweaksItems.INCOMPLETE_HEAVY_PSIMETAL_ASSEMBLY.get());
                        pOutput.accept(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get());
                        pOutput.accept(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get());
                        pOutput.accept(PsitweaksItems.CAD_ASSEMBLY_PSYCHEONIC_METAL.get());
                        pOutput.accept(PsitweaksItems.CAD_CORE_ABSORPTIVE.get());
                        pOutput.accept(PsitweaksItems.CAD_CORE_ULTRACLOCKED.get());
                        pOutput.accept(PsitweaksItems.CAD_BATTERY_REACTIVE.get());
                        pOutput.accept(PsitweaksItems.CAD_BATTERY_QUANTUM.get());
                        pOutput.accept(PsitweaksItems.PORTABLE_CAD_ASSEMBLER.get());
                        pOutput.accept(PsitweaksItems.PORTABLE_SPELL_PROGRAMMER.get());
                        pOutput.accept(PsitweaksItems.SPELL_MAGAZINE.get());
                        pOutput.accept(PsitweaksItems.INLINE_CASTER.get());
                        pOutput.accept(PsitweaksItems.SECONDARY_CASTER.get());
                        pOutput.accept(PsitweaksItems.PARALLEL_CASTER.get());


                        pOutput.accept(PsitweaksItems.INTERFERENCE_RANGE_EXTENDER.get());
                        pOutput.accept(PsitweaksItems.THIRD_EYE_DEVICE.get());
                        pOutput.accept(PsitweaksItems.SORCERY_BOOSTER.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET_MINE.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET_CHARGE.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET_GRENADE.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET_PROJECTILE.get());
                        pOutput.accept(PsitweaksItems.ADVANCED_SPELL_BULLET_CIRCLE.get());

                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET.get());
                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET_LOOP.get());
                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET_MINE.get());
                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET_CHARGE.get());
                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET_GRENADE.get());
                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET_PROJECTILE.get());
                        pOutput.accept(PsitweaksItems.RESONANT_SPELL_BULLET_CIRCLE.get());

                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET.get());
                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP.get());
                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET_MINE.get());
                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET_CHARGE.get());
                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET_GRENADE.get());
                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET_PROJECTILE.get());
                        pOutput.accept(PsitweaksItems.SUBLIMATED_SPELL_BULLET_CIRCLE.get());

                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET.get());
                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET_LOOP.get());
                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET_MINE.get());
                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET_CHARGE.get());
                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET_GRENADE.get());
                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET_PROJECTILE.get());
                        pOutput.accept(PsitweaksItems.AWAKENED_SPELL_BULLET_CIRCLE.get());

                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET.get());
                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET_LOOP.get());
                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET_MINE.get());
                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CHARGE.get());
                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET_GRENADE.get());
                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET_PROJECTILE.get());
                        pOutput.accept(PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CIRCLE.get());

                        pOutput.accept(PsitweaksItems.PROGRAM_BLANK.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_COCYTUS.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_TIME_ACCELERATE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_FLIGHT.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_PHONON_MASER.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_METEOR_LINE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_DRY_METEOR.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_SUPREME_INFUSION.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_MOLECULAR_DIVIDER.get());
                        if (MekanismCompat.isMekanismLoaded()) {
                            pOutput.accept(PsitweaksItems.PROGRAM_RADIATION_FILTER.get());
                            pOutput.accept(PsitweaksItems.PROGRAM_CURE_RADIATION.get());
                            pOutput.accept(PsitweaksItems.PROGRAM_DECONTAMINATION.get());
                            pOutput.accept(PsitweaksItems.PROGRAM_CONTAMINATION_ZONE.get());
                        }
                        pOutput.accept(PsitweaksItems.PROGRAM_GUILLOTINE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_ACTIVE_AIR_MINE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_DIE_FLEX.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_JUMP_FLEX.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_SWITCH_FLEX.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_MATERIAL_MUTATION.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_MASS_BLOCK_BREAK.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_IDEA_STORAGE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_MASS_HARVEST.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_ENDER_CHEST.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_ZONE_MAGIC.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_ACCELERATION_ZONE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_DECELERATION_ZONE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_CHAIN_LIGHTNING.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_MINE_GENESIS.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_DANCING_BLADES.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_PSEUDO_METEOR.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_BURST.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_MICRO_BLACK_HOLE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_PARADE.get());
                        pOutput.accept(PsitweaksItems.PROGRAM_GRAM_DEMOLITION.get());

                        pOutput.accept(PsitweaksBlocks.CAD_DISASSEMBLER.get());
                        pOutput.accept(PsitweaksBlocks.ORE_ANTINITE.get());
                        pOutput.accept(PsitweaksBlocks.ANTINITE_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.CHAOTIC_PSIMETAL_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.FLASHMETAL_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.HEAVY_PSIMETAL_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.PSYCHEONIC_METAL_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.PSYCHEONIC_METAL_CRUX.get());
                        pOutput.accept(PsitweaksBlocks.HYPOSTASIS_GEM_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.PLUTONIUM_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.POLONIUM_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.RAW_ANTINITE_BLOCK.get());
                        pOutput.accept(PsitweaksBlocks.SPELLMACHINERY_CASING.get());
                        pOutput.accept(PsitweaksBlocks.ZONE_FEEDER.get());
                        MekanismCompat.addCreativeTabContents(pOutput);


                    })))
                    .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }

}
