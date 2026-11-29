package com.moratan251.psitweaks.common.items;

import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.eventbus.api.EventPriority;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.items.armor.*;
import com.moratan251.psitweaks.common.items.bullet.*;
import com.moratan251.psitweaks.common.items.curios.ItemAutoCasterCustomTick;
import com.moratan251.psitweaks.common.items.curios.ItemThirdEyeDevice;
import com.moratan251.psitweaks.common.items.curios.ItemAutoCasterSecond;
import com.moratan251.psitweaks.common.items.curios.ItemAutoCasterTick;
import com.moratan251.psitweaks.common.items.curios.ItemCuriosController;
import com.moratan251.psitweaks.common.items.curios.ItemFlashCharm;
import com.moratan251.psitweaks.common.items.curios.ItemInterferenceRangeExtender;
import com.moratan251.psitweaks.common.items.curios.ItemSorceryBooster;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import com.moratan251.psitweaks.common.items.curios.ItemThirdEyeDevice;
import com.moratan251.psitweaks.common.items.armor.ItemMovalSuitBoots;
import com.moratan251.psitweaks.common.items.armor.ItemMovalSuitChestplate;
import com.moratan251.psitweaks.common.items.armor.ItemMovalSuitHelmet;
import com.moratan251.psitweaks.common.items.armor.ItemMovalSuitLeggings;
import com.moratan251.psitweaks.common.blocks.PsitweaksBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.item.StandingAndWallBlockItem;
import top.theillusivec4.curios.api.CuriosApi;
import vazkii.psi.common.item.component.ItemCADAssembly;
import vazkii.psi.common.item.component.ItemCADBattery;
import vazkii.psi.common.item.component.ItemCADCore;


public class PsitweaksItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "psitweaks");

   // public static final RegistryObject<Item> TEST_ITEM = ITEMS.register("test_item", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> MOVAL_SUIT_HELMET = ITEMS.register("moval_suit_helmet",
            () -> new ItemMovalSuitHelmet(ItemMovalSuitArmor.MOVAL_SUIT_MATERIAL,ArmorItem.Type.HELMET, new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> MOVAL_SUIT_CHESTPLATE = ITEMS.register("moval_suit_chestplate",
            () -> new ItemMovalSuitChestplate(ItemMovalSuitArmor.MOVAL_SUIT_MATERIAL,ArmorItem.Type.CHESTPLATE, new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> MOVAL_SUIT_LEGGINGS = ITEMS.register("moval_suit_leggings",
            () -> new ItemMovalSuitLeggings(ItemMovalSuitArmor.MOVAL_SUIT_MATERIAL,ArmorItem.Type.LEGGINGS, new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> MOVAL_SUIT_BOOTS = ITEMS.register("moval_suit_boots",
            () -> new ItemMovalSuitBoots(ItemMovalSuitArmor.MOVAL_SUIT_MATERIAL,ArmorItem.Type.BOOTS, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> MOVAL_SUIT_LEGGINGS_IVORY = ITEMS.register("moval_suit_leggings_ivory",
            () -> new ItemMovalSuitLeggingsP(ItemMovalSuitArmor.MOVAL_SUIT_MATERIAL,ArmorItem.Type.LEGGINGS, new Item.Properties().rarity(Rarity.RARE)));



    //public static final RegistryObject<Item> PSYON_SUPPLY_RING = ITEMS.register("psyon_supply_ring",
     //       () -> new ItemPsyonSupplyRing(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> FLASH_RING = ITEMS.register("flash_ring",
            () -> new ItemFlashRing(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> PSIMETAL_BOW = ITEMS.register("psimetal_bow",
            () -> new ItemPsimetalBow(new Item.Properties()));
    public static final RegistryObject<Item> GRAVSTRINGER = ITEMS.register("gravstringer",
            () -> new ItemGravstringer(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));




    public static final RegistryObject<Item> ALLOY_PSION = ITEMS.register("alloy_psion", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ALLOY_PSIONIC_ECHO = ITEMS.register("alloy_psionic_echo", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> ALLOY_HYPOSTASIS = ITEMS.register("alloy_hypostasis", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> PHILOSOPHERS_STONE = ITEMS.register("philosophers_stone", () -> new ItemPhilosophersStone(new Item.Properties()));
    public static final RegistryObject<Item> PSIONIC_ECHO = ITEMS.register("psionic_echo", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> PROGRAM_BLANK = ITEMS.register("program_blank", () -> new ItemPsitweaksProgram(new Item.Properties(), true));
    public static final RegistryObject<Item> PROGRAM_COCYTUS = ITEMS.register("program_cocytus", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_TIME_ACCELERATE = ITEMS.register("program_time_accelerate", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_FLIGHT = ITEMS.register("program_flight", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_PHONON_MASER = ITEMS.register("program_phonon_maser", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_METEOR_LINE = ITEMS.register("program_meteor_line", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_DRY_METEOR = ITEMS.register("program_dry_meteor", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_SUPREME_INFUSION = ITEMS.register("program_supreme_infusion", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_MOLECULAR_DIVIDER = ITEMS.register("program_molecular_divider", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_RADIATION_FILTER = registerMekanismProgram("program_radiation_filter");
    public static final RegistryObject<Item> PROGRAM_CURE_RADIATION = registerMekanismProgram("program_cure_radiation");
    public static final RegistryObject<Item> PROGRAM_GUILLOTINE = ITEMS.register("program_guillotine", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_ACTIVE_AIR_MINE = ITEMS.register("program_active_air_mine", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_DIE_FLEX = ITEMS.register("program_die_flex", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_JUMP_FLEX = ITEMS.register("program_jump_flex", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_SWITCH_FLEX = ITEMS.register("program_switch_flex", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_MATERIAL_MUTATION = ITEMS.register("program_material_mutation", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_IDEA_STORAGE = ITEMS.register("program_idea_storage", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_MASS_BLOCK_BREAK = ITEMS.register("program_mass_block_break", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_MASS_HARVEST = ITEMS.register("program_mass_harvest", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_ENDER_CHEST = ITEMS.register("program_ender_chest", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_ZONE_MAGIC = ITEMS.register("program_zone_magic", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_ACCELERATION_ZONE = ITEMS.register("program_acceleration_zone", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_DECELERATION_ZONE = ITEMS.register("program_deceleration_zone", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_DECONTAMINATION = registerMekanismProgram("program_decontamination");
    public static final RegistryObject<Item> PROGRAM_CONTAMINATION_ZONE = registerMekanismProgram("program_contamination_zone");
    public static final RegistryObject<Item> PROGRAM_CHAIN_LIGHTNING = ITEMS.register("program_chain_lightning", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_MINE_GENESIS = ITEMS.register("program_mine_genesis", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_DANCING_BLADES = ITEMS.register("program_dancing_blades", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_PSEUDO_METEOR = ITEMS.register("program_pseudo_meteor", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_BURST = ITEMS.register("program_burst", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_MICRO_BLACK_HOLE = ITEMS.register("program_micro_black_hole", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_PARADE = ITEMS.register("program_parade", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> PROGRAM_GRAM_DEMOLITION = ITEMS.register("program_gram_demolition", () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false));
    public static final RegistryObject<Item> HEAVY_PSIMETAL_SCRAP = ITEMS.register("heavy_psimetal_scrap", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PSIONIC_CONTROL_CIRCUIT = ITEMS.register("psionic_control_circuit", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ECHO_CONTROL_CIRCUIT = ITEMS.register("echo_control_circuit", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> HYPOSTASIS_CONTROL_CIRCUIT = ITEMS.register("hypostasis_control_circuit", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> ENRICHED_PSIGEM = ITEMS.register("enriched_psigem", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENRICHED_EBONY = ITEMS.register("enriched_ebony", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENRICHED_IVORY = ITEMS.register("enriched_ivory", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENRICHED_ECHO = ITEMS.register("enriched_echo", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PSIONIC_FACTOR = ITEMS.register("psionic_factor", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PSIONIC_FACTOR_IVORY = ITEMS.register("psionic_factor_ivory", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PSIONIC_FACTOR_EBONY = ITEMS.register("psionic_factor_ebony", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CHAOTIC_FACTOR = ITEMS.register("chaotic_factor", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> QUANTUM_FACTOR = ITEMS.register("quantum_factor", () -> new ItemQuantumFactor(new Item.Properties()));
    public static final RegistryObject<Item> GRAVITON_FACTOR = ITEMS.register("graviton_factor", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> HARDENED_CAPSULE = ITEMS.register("hardened_capsule", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLASH_COIL = ITEMS.register("flash_coil", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLASH_CHIP = ITEMS.register("flash_chip", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NANO_REACTOR = ITEMS.register("nano_reactor", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STRING_A = ITEMS.register("string_a", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> QUANTIZED_PLATE = ITEMS.register("quantized_plate", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GRAVITIZED_PLATE = ITEMS.register("gravitized_plate", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> UNFATHOMABLE_COMPONENT = ITEMS.register("unfathomable_component", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PHOTON_GLITTER = ITEMS.register("photon_glitter", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WAVE_FRAGMENT = ITEMS.register("wave_fragment", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SUPERSTRING = ITEMS.register("superstring", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> QUANTIZE_ARROWHEAD = ITEMS.register("quantize_arrowhead", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TUNNELER = ITEMS.register("tunneler", () -> new ItemTunneler(new Item.Properties()));
    public static final RegistryObject<Item> PSIMETAL_NUGGET = ITEMS.register("psimetal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> IVORY_PSIMETAL_NUGGET = ITEMS.register("ivory_psimetal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> EBONY_PSIMETAL_NUGGET = ITEMS.register("ebony_psimetal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CHAOTIC_PSIMETAL = ITEMS.register("chaotic_psimetal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CHAOTIC_PSIMETAL_NUGGET = ITEMS.register("chaotic_psimetal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> UNREFINED_FLASHMETAL = ITEMS.register("unrefined_flashmetal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLASHMETAL = ITEMS.register("flashmetal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLASHMETAL_NUGGET = ITEMS.register("flashmetal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> HEAVY_PSIMETAL = ITEMS.register("heavy_psimetal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> HEAVY_PSIMETAL_NUGGET = ITEMS.register("heavy_psimetal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAW_ANTINITE = ITEMS.register("raw_antinite", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHARD_ANTINITE = ITEMS.register("shard_antinite", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_ANTINITE = ITEMS.register("crystal_antinite", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CLUMP_ANTINITE = ITEMS.register("clump_antinite", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DIRTY_DUST_ANTINITE = ITEMS.register("dirty_dust_antinite", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANTINITE_DUST = ITEMS.register("antinite_dust", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANTINITE_INGOT = ITEMS.register("antinite_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANTINITE_NUGGET = ITEMS.register("antinite_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PSYCHEONIC_METAL_INGOT = ITEMS.register("psycheonic_metal_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PSYCHEONIC_METAL_NUGGET = ITEMS.register("psycheonic_metal_nugget", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENRICHED_HYPOSTASIS = ITEMS.register("enriched_hypostasis", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> JADE = ITEMS.register("jade", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MAGATAMA = ITEMS.register("magatama", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ECHO_PELLET = ITEMS.register("echo_pellet", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> PELLET_NEPTUNIUM = ITEMS.register("pellet_neptunium", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> PELLET_AMERICIUM = ITEMS.register("pellet_americium", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> DIMENSIONAL_CRYSTAL = ITEMS.register("dimensional_crystal", () -> new Item(new Item.Properties()) {
        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }
    });
    public static final RegistryObject<Item> HYPOSTASIS_GEM = ITEMS.register("hypostasis_gem", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ECHO_SHEET = ITEMS.register("echo_sheet", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    // ほかのモブの頭と同じく床にも壁にも置け、かぶれる。音符ブロックの上では村人の声で鳴る（MagiciansHeadBlock）。
    public static final RegistryObject<StandingAndWallBlockItem> MAGICIANS_HEAD = ITEMS.register("magicians_head",
            () -> new StandingAndWallBlockItem(
                    PsitweaksBlocks.MAGICIANS_HEAD.get(),
                    PsitweaksBlocks.MAGICIANS_WALL_HEAD.get(),
                    new Item.Properties().rarity(Rarity.UNCOMMON),
                    Direction.DOWN));
    public static final RegistryObject<Item> AQUA_CUTTER_PROJECTILE = ITEMS.register("aqua_cutter_projectile",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DRY_ICE_PROJECTILE = ITEMS.register("dry_ice_projectile",
            () -> new Item(new Item.Properties()));




    public static final RegistryObject<Item> CAD_ASSEMBLY_ALLOY_PSION = ITEMS.register("cad_assembly_alloy_psion", () -> new ItemCADAssembly(new Item.Properties().rarity(Rarity.RARE),"cad_alloy_psion"));
    public static final RegistryObject<Item> CAD_ASSEMBLY_CHAOTIC_PSIMETAL = ITEMS.register("cad_assembly_chaotic_psimetal", () -> new ItemCADAssembly(new Item.Properties().rarity(Rarity.RARE),"cad_chaotic_psimetal"));
    public static final RegistryObject<Item> CAD_ASSEMBLY_FLASHMETAL = ITEMS.register("cad_assembly_flashmetal", () -> new ItemCADAssembly(new Item.Properties().rarity(Rarity.RARE),"cad_flashmetal"));
    public static final RegistryObject<Item> CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA = ITEMS.register("cad_assembly_heavy_psimetal_alpha", () -> new ItemCADAssembly(new Item.Properties().rarity(Rarity.RARE),"cad_heavy_psimetal_alpha"));
    public static final RegistryObject<Item> CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA = ITEMS.register("cad_assembly_heavy_psimetal_beta", () -> new ItemCADAssembly(new Item.Properties().rarity(Rarity.RARE),"cad_heavy_psimetal_beta"));
    public static final RegistryObject<Item> CAD_ASSEMBLY_PSYCHEONIC_METAL = ITEMS.register("cad_assembly_psycheonic_metal", () -> new ItemCADAssembly(new Item.Properties().rarity(Rarity.EPIC),"cad_psycheonicmetal"));
    public static final RegistryObject<Item> CAD_CORE_ABSORPTIVE = ITEMS.register("cad_core_absorptive",
            () -> new ItemCADCore(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CAD_CORE_ULTRACLOCKED = ITEMS.register("cad_core_ultraclocked",
            () -> new ItemCADCore(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CAD_BATTERY_REACTIVE = ITEMS.register("cad_battery_reactive",
            () -> new ItemCADBattery(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CAD_BATTERY_QUANTUM = ITEMS.register("cad_battery_quantum",
            () -> new ItemCADBattery(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> INCOMPLETE_HEAVY_PSIMETAL_ASSEMBLY = ITEMS.register("incomplete_heavy_psimetal_assembly", () -> new Item(new Item.Properties().stacksTo(1)));

    //public static final RegistryObject<Item> CAD_ASSEMBLY_ALLOY_PSION = ITEMS.register("cad_assembly_alloy_psion", () -> new ItemCADAssemblyPsitweaks(new Item.Properties().rarity(Rarity.RARE),"cad_alloy_psion"));
    //public static final RegistryObject<Item> CAD_ASSEMBLY_CHAOTIC_PSIMETAL = ITEMS.register("cad_assembly_chaotic_psimetal", () -> new ItemCADAssemblyPsitweaks(new Item.Properties().rarity(Rarity.RARE),"cad_chaotic_psimetal"));


    public static final RegistryObject<Item> CURIOS_CONTROLLER = ITEMS.register("curios_controller", () -> new ItemCuriosController(new Item.Properties()));
    public static final RegistryObject<Item> AUTO_CASTER_SECOND = ITEMS.register("auto_caster_second", () -> new ItemAutoCasterSecond(new Item.Properties()));
    public static final RegistryObject<Item> AUTO_CASTER_TICK = ITEMS.register("auto_caster_tick", () -> new ItemAutoCasterTick(new Item.Properties()));
    public static final RegistryObject<Item> AUTO_CASTER_CUSTOM_TICK = ITEMS.register("auto_caster_custom_tick", () -> new ItemAutoCasterCustomTick(new Item.Properties()));
    public static final RegistryObject<Item> INTERFERENCE_RANGE_EXTENDER = ITEMS.register("interference_range_extender",
            () -> new ItemInterferenceRangeExtender(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
    public static final RegistryObject<Item> THIRD_EYE_DEVICE= ITEMS.register("third_eye_device", () -> new ItemThirdEyeDevice(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
    public static final RegistryObject<Item> SORCERY_BOOSTER = ITEMS.register("sorcery_booster", () -> new ItemSorceryBooster(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
    public static final RegistryObject<Item> FILTER_CARD = ITEMS.register("filter_card", () -> new ItemFilterCard(new Item.Properties()));
    public static final RegistryObject<Item> BLADE_POUCH = ITEMS.register("blade_pouch", () -> new ItemBladePouch(new Item.Properties()));
    public static final RegistryObject<Item> ZONE_RECEIVER = ITEMS.register("zone_receiver", () -> new ItemZoneReceiver(new Item.Properties().stacksTo(1)));
    /** デバッグ用: 見ている魔法式オブジェクトの耐久値を減らす。レシピはなく、クリエイティブのタブにも出さない（/give で取る）。 */
    public static final RegistryObject<Item> SPELLGRAM_INTEGRITY_DEBUGGER = ITEMS.register("spellgram_integrity_debugger",
            () -> new ItemSpellGramIntegrityDebugger(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> FLASH_CHARM = ITEMS.register("flash_charm", () -> new ItemFlashCharm(new Item.Properties()));
    public static final RegistryObject<Item> SPELL_MAGAZINE = ITEMS.register("spell_magazine", () -> new ItemSpellMagazine(new Item.Properties()));
    public static final RegistryObject<Item> INLINE_CASTER = ITEMS.register("inline_caster", () -> new ItemInlineCaster(new Item.Properties()));
    public static final RegistryObject<Item> SECONDARY_CASTER = ITEMS.register("secondary_caster", () -> new ItemSecondaryCaster(new Item.Properties()));
    public static final RegistryObject<Item> PARALLEL_CASTER = ITEMS.register("parallel_caster", () -> new ItemParallelCaster(new Item.Properties()));

    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET = ITEMS.register("advanced_spell_bullet", () -> new ItemAdvancedSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET_LOOP = ITEMS.register("advanced_spell_bullet_loop", () -> new ItemAdvancedLoopcastSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET_MINE = ITEMS.register("advanced_spell_bullet_mine", () -> new ItemAdvancedMineSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET_CHARGE = ITEMS.register("advanced_spell_bullet_charge", () -> new ItemAdvancedChargeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET_GRENADE = ITEMS.register("advanced_spell_bullet_grenade", () -> new ItemAdvancedGrenadeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET_PROJECTILE = ITEMS.register("advanced_spell_bullet_projectile", () -> new ItemAdvancedProjectileSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> ADVANCED_SPELL_BULLET_CIRCLE = ITEMS.register("advanced_spell_bullet_circle", () -> new ItemAdvancedCircleSpellBullet(new Item.Properties()));

    public static final RegistryObject<Item> RESONANT_SPELL_BULLET = ITEMS.register("resonant_spell_bullet", () -> new ItemResonantSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> RESONANT_SPELL_BULLET_LOOP = ITEMS.register("resonant_spell_bullet_loop", () -> new ItemResonantLoopcastSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> RESONANT_SPELL_BULLET_MINE = ITEMS.register("resonant_spell_bullet_mine", () -> new ItemResonantMineSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> RESONANT_SPELL_BULLET_CHARGE = ITEMS.register("resonant_spell_bullet_charge", () -> new ItemResonantChargeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> RESONANT_SPELL_BULLET_GRENADE = ITEMS.register("resonant_spell_bullet_grenade", () -> new ItemResonantGrenadeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> RESONANT_SPELL_BULLET_PROJECTILE = ITEMS.register("resonant_spell_bullet_projectile", () -> new ItemResonantProjectileSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> RESONANT_SPELL_BULLET_CIRCLE = ITEMS.register("resonant_spell_bullet_circle", () -> new ItemResonantCircleSpellBullet(new Item.Properties()));

    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET = ITEMS.register("sublimated_spell_bullet", () -> new ItemSublimatedSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET_LOOP = ITEMS.register("sublimated_spell_bullet_loop", () -> new ItemSublimatedLoopcastSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET_MINE = ITEMS.register("sublimated_spell_bullet_mine", () -> new ItemSublimatedMineSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET_CHARGE = ITEMS.register("sublimated_spell_bullet_charge", () -> new ItemSublimatedChargeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET_GRENADE = ITEMS.register("sublimated_spell_bullet_grenade", () -> new ItemSublimatedGrenadeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET_PROJECTILE = ITEMS.register("sublimated_spell_bullet_projectile", () -> new ItemSublimatedProjectileSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> SUBLIMATED_SPELL_BULLET_CIRCLE = ITEMS.register("sublimated_spell_bullet_circle", () -> new ItemSublimatedCircleSpellBullet(new Item.Properties()));

    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET = ITEMS.register("awakened_spell_bullet", () -> new ItemAwakenedSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET_LOOP = ITEMS.register("awakened_spell_bullet_loop", () -> new ItemAwakenedLoopcastSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET_MINE = ITEMS.register("awakened_spell_bullet_mine", () -> new ItemAwakenedMineSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET_CHARGE = ITEMS.register("awakened_spell_bullet_charge", () -> new ItemAwakenedChargeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET_GRENADE = ITEMS.register("awakened_spell_bullet_grenade", () -> new ItemAwakenedGrenadeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET_PROJECTILE = ITEMS.register("awakened_spell_bullet_projectile", () -> new ItemAwakenedProjectileSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> AWAKENED_SPELL_BULLET_CIRCLE = ITEMS.register("awakened_spell_bullet_circle", () -> new ItemAwakenedCircleSpellBullet(new Item.Properties()));

    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET = ITEMS.register("transcendent_spell_bullet", () -> new ItemTranscendentSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET_LOOP = ITEMS.register("transcendent_spell_bullet_loop", () -> new ItemTranscendentLoopcastSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET_MINE = ITEMS.register("transcendent_spell_bullet_mine", () -> new ItemTranscendentMineSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET_CHARGE = ITEMS.register("transcendent_spell_bullet_charge", () -> new ItemTranscendentChargeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET_GRENADE = ITEMS.register("transcendent_spell_bullet_grenade", () -> new ItemTranscendentGrenadeSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET_PROJECTILE = ITEMS.register("transcendent_spell_bullet_projectile", () -> new ItemTranscendentProjectileSpellBullet(new Item.Properties()));
    public static final RegistryObject<Item> TRANSCENDENT_SPELL_BULLET_CIRCLE = ITEMS.register("transcendent_spell_bullet_circle", () -> new ItemTranscendentCircleSpellBullet(new Item.Properties()));


    public static final RegistryObject<Item> PORTABLE_SPELL_PROGRAMMER = ITEMS.register("portable_spell_programmer",
            () -> new ItemPortableSpellProgrammer(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> PORTABLE_CAD_ASSEMBLER = ITEMS.register("portable_cad_assembler",
            () -> new ItemPortableCADAssembler(new Item.Properties()));




    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        // 古い「魔法師の脳」は「魔法師の頭」として読む（ワールドの読み込みは MissingMappingsEventHandler も付け替える）。
        eventBus.addListener(EventPriority.LOWEST, (RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) {
                ((ForgeRegistry<Item>) event.<Item>getForgeRegistry()).addAlias(Psitweaks.location("magicians_brain"),
                        Psitweaks.location("magicians_head"));
            }
        });
    }

    private static RegistryObject<Item> registerMekanismProgram(String id) {
        return MekanismCompat.isMekanismLoaded()
                ? ITEMS.register(id, () -> new ItemPsitweaksProgram(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), false))
                : null;
    }


}



