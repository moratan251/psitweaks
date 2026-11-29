package com.moratan251.psitweaks.common.blocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class PsitweaksBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "psitweaks");
    public static final DeferredRegister<Item> BLOCK_ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "psitweaks");

    public static final RegistryObject<IdeaspaceConnectorBlock> IDEASPACE_CONNECTOR = BLOCKS.register("ideaspace_connector", () -> new IdeaspaceConnectorBlock(conjuredPulsarProperties()));

    public static final RegistryObject<ConjuredPulsarBlock> CONJURED_PULSAR = BLOCKS.register(
            "conjuredpulsar",
            () -> new ConjuredPulsarBlock(conjuredPulsarProperties(), true, false)
    );
    public static final RegistryObject<ConjuredPulsarBlock> CONJURED_PULSAR_LIGHT = BLOCKS.register(
            "conjuredpulsarlight",
            () -> new ConjuredPulsarBlock(conjuredPulsarProperties(), false, true)
    );

    // CAD分解台
    public static final RegistryObject<Block> CAD_DISASSEMBLER = registerBlock("cad_disassembler",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f, 15.0f)
                    .sound(SoundType.METAL)
            ));

    public static final RegistryObject<Block> ORE_ANTINITE = registerBlock("ore_antinite",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(10.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> ANTINITE_BLOCK = registerBlock("antinite_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(10.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> CHAOTIC_PSIMETAL_BLOCK = registerBlock("chaotic_psimetal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> FLASHMETAL_BLOCK = registerBlock("flashmetal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> HEAVY_PSIMETAL_BLOCK = registerBlock("heavy_psimetal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(10.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> PLUTONIUM_BLOCK = registerBlock("plutonium_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> POLONIUM_BLOCK = registerBlock("polonium_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> RAW_ANTINITE_BLOCK = registerBlock("raw_antinite_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(10.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> SPELLMACHINERY_CASING = registerBlock("spellmachinery_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(8.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> PSYCHEONIC_METAL_BLOCK = registerBlock("psycheonic_metal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(10.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<Block> PSYCHEONIC_METAL_CRUX = registerBlock("psycheonic_metal_crux",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f, 10.0f)
                    .sound(SoundType.STONE)
            ));

    public static final RegistryObject<Block> HYPOSTASIS_GEM_BLOCK = registerBlock("hypostasis_gem_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<ZoneFeederBlock> ZONE_FEEDER = registerBlock(
            "zone_feeder",
            () -> new ZoneFeederBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.COPPER)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(ZoneFeederBlock.ACTIVE) ? 7 : 0))
    );

    // ほかのモブの頭と同じ作り。アイテムは PsitweaksItems.MAGICIANS_HEAD (床と壁の両方に置ける)。
    // 頭はバニラの SkullBlockEntity を使う。その種類に魔法師の頭を足すのは SkullBlockEntityTypeMixin。
    public static final RegistryObject<MagiciansHeadBlock> MAGICIANS_HEAD = BLOCKS.register(
            "magicians_head",
            () -> new MagiciansHeadBlock(BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.CUSTOM_HEAD)
                    .strength(1.0F)
                    .pushReaction(PushReaction.DESTROY))
    );
    public static final RegistryObject<MagiciansWallHeadBlock> MAGICIANS_WALL_HEAD = BLOCKS.register(
            "magicians_wall_head",
            () -> new MagiciansWallHeadBlock(BlockBehaviour.Properties.of()
                    .strength(1.0F)
                    .lootFrom(MAGICIANS_HEAD)
                    .pushReaction(PushReaction.DESTROY))
    );

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
        BLOCK_ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static BlockBehaviour.Properties conjuredPulsarProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .instrument(NoteBlockInstrument.HAT)
                .strength(0.3F)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .lightLevel(state -> state.getValue(ConjuredPulsarBlock.LIGHT) ? 15 : 0)
                .isValidSpawn((state, level, pos, entityType) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ITEMS.register(eventBus);
    }
}
