package com.moratan251.psitweaks.datagen.providers;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.blocks.PsitweaksBlocks;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

public class PsitweaksBlockStateProvider extends BlockStateProvider {
    public PsitweaksBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Psitweaks.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(PsitweaksBlocks.IDEASPACE_CONNECTOR.get(), models().getBuilder("ideaspace_connector").texture("particle", modLoc("block/conjuredpulsar")));
        conjuredPulsar(PsitweaksBlocks.CONJURED_PULSAR.get(), "conjuredpulsar");
        conjuredPulsar(PsitweaksBlocks.CONJURED_PULSAR_LIGHT.get(), "conjuredpulsarlight");
        cubeAll(PsitweaksBlocks.CAD_DISASSEMBLER.get(), "cad_disassembler");
        cubeAll(PsitweaksBlocks.ORE_ANTINITE.get(), "ore_antinite");
        cubeAll(PsitweaksBlocks.ANTINITE_BLOCK.get(), "antinite_block");
        cubeAll(PsitweaksBlocks.CHAOTIC_PSIMETAL_BLOCK.get(), "chaotic_psimetal_block");
        cubeAll(PsitweaksBlocks.FLASHMETAL_BLOCK.get(), "flashmetal_block");
        cubeAll(PsitweaksBlocks.HEAVY_PSIMETAL_BLOCK.get(), "heavy_psimetal_block");
        cubeAll(PsitweaksBlocks.PLUTONIUM_BLOCK.get(), "plutonium_block");
        cubeAll(PsitweaksBlocks.POLONIUM_BLOCK.get(), "polonium_block");
        cubeAll(PsitweaksBlocks.RAW_ANTINITE_BLOCK.get(), "raw_antinite_block");
        cubeAll(PsitweaksBlocks.SPELLMACHINERY_CASING.get(), "spellmachinery_casing");
        cubeAll(PsitweaksBlocks.PSYCHEONIC_METAL_BLOCK.get(), "psycheonic_metal_block");
        cubeAll(PsitweaksBlocks.PSYCHEONIC_METAL_CRUX.get(), "psycheonic_metal_crux");
        cubeAll(PsitweaksBlocks.HYPOSTASIS_GEM_BLOCK.get(), "hypostasis_gem_block");

        zoneFeeder();
        // Mob-head style: the block entity renderer draws it, so use the vanilla skull models like the vanilla heads.
        ModelFile skull = unchecked(mcLoc("block/skull"));
        simpleBlock(PsitweaksBlocks.MAGICIANS_HEAD.get(), skull);
        simpleBlock(PsitweaksBlocks.MAGICIANS_WALL_HEAD.get(), skull);
        itemModels().getBuilder("magicians_head").parent(unchecked(mcLoc("item/template_skull")));

        customModelMachine(PsitweaksMekanismBlocks.SCULK_ERODER.getBlock(), "sculk_eroder");
        customModelMachine(PsitweaksMekanismBlocks.PROGRAM_RESEARCHER.getBlock(), "program_researcher");
        machine(PsitweaksMekanismBlocks.MATERIAL_MUTATOR.getBlock(), "material_mutator", "material_mutator");
        customModelMachine(PsitweaksMekanismBlocks.PSIONIC_GENERATOR.getBlock(), "psionic_generator");
        machine(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock(), "autonomous_caster", "autonomous_casting_machine");
        transcendentCable();
        energyCube(PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE.getBlock(), "transcendent_energy_cube", "transcendent");
    }

    private void cubeAll(Block block, String name) {
        ModelFile model = models().cubeAll(name, blockTexture(name));
        simpleBlockWithItem(block, model);
    }

    private void conjuredPulsar(Block block, String name) {
        ModelFile model = models().getBuilder(name)
                .parent(unchecked(mcLoc("block/block")))
                .texture("particle", modLoc("block/" + name));
        simpleBlock(block, model);
    }

    private void machine(Block block, String name, String textureBase) {
        ModelFile model = models().getBuilder(name)
                .parent(unchecked(resource("mekanism", "block/machine")))
                .texture("sides", modLoc("block/" + textureBase + "/right"))
                .texture("front", modLoc("block/" + textureBase + "/front"))
                .texture("west", modLoc("block/" + textureBase + "/right"))
                .texture("east", modLoc("block/" + textureBase + "/left"))
                .texture("south", modLoc("block/" + textureBase + "/back"))
                .texture("up", modLoc("block/" + textureBase + "/top"))
                .texture("down", modLoc("block/" + textureBase + "/bottom"));
        ModelFile activeModel = models().getBuilder(name + "_active")
                .parent(unchecked(modLoc("block/" + name)))
                .texture("front", modLoc("block/" + textureBase + "/front_active"));

        facingVariants(block, model, activeModel);
        simpleBlockItem(block, model);
    }

    /**
     * Machine whose idle/active models are hand-written under {@code models/block/machine/}; only the blockstate and
     * item model are generated.
     */
    private void customModelMachine(Block block, String name) {
        ModelFile model = unchecked(modLoc("block/machine/" + name));
        ModelFile activeModel = unchecked(modLoc("block/machine/" + name + "_active"));
        facingVariants(block, model, activeModel);
        itemModels().getBuilder(name).parent(model);
    }

    private void facingVariants(Block block, ModelFile model, ModelFile activeModel) {
        DirectionProperty facing = (DirectionProperty) block.getStateDefinition().getProperty("facing");
        BooleanProperty active = (BooleanProperty) block.getStateDefinition().getProperty("active");
        getVariantBuilder(block)
                .partialState().with(facing, Direction.NORTH).with(active, false)
                .modelForState().modelFile(model).addModel()
                .partialState().with(facing, Direction.SOUTH).with(active, false)
                .modelForState().modelFile(model).rotationY(180).addModel()
                .partialState().with(facing, Direction.EAST).with(active, false)
                .modelForState().modelFile(model).rotationY(90).addModel()
                .partialState().with(facing, Direction.WEST).with(active, false)
                .modelForState().modelFile(model).rotationY(270).addModel()
                .partialState().with(facing, Direction.NORTH).with(active, true)
                .modelForState().modelFile(activeModel).addModel()
                .partialState().with(facing, Direction.SOUTH).with(active, true)
                .modelForState().modelFile(activeModel).rotationY(180).addModel()
                .partialState().with(facing, Direction.EAST).with(active, true)
                .modelForState().modelFile(activeModel).rotationY(90).addModel()
                .partialState().with(facing, Direction.WEST).with(active, true)
                .modelForState().modelFile(activeModel).rotationY(270).addModel();
    }

    /** While it feeds a zone (active) the lightning-rod top and the sides glow; the bottom is the intake face. */
    private void zoneFeeder() {
        Block block = PsitweaksBlocks.ZONE_FEEDER.get();
        ModelFile model = models().cubeBottomTop("zone_feeder", modLoc("block/zone_feeder/side"),
                modLoc("block/zone_feeder/bottom"), modLoc("block/zone_feeder/top"));
        ModelFile activeModel = models().cubeBottomTop("zone_feeder_active", modLoc("block/zone_feeder/side_active"),
                modLoc("block/zone_feeder/bottom"), modLoc("block/zone_feeder/top_active"));
        BooleanProperty active = (BooleanProperty) block.getStateDefinition().getProperty("active");
        getVariantBuilder(block)
                .partialState().with(active, false).modelForState().modelFile(model).addModel()
                .partialState().with(active, true).modelForState().modelFile(activeModel).addModel();
        simpleBlockItem(block, model);
    }

    private void transcendentCable() {
        models().getBuilder("block/universal_cable/transcendent")
                .parent(unchecked(resource("mekanism", "block/transmitter/small/small")))
                .texture("side", modLoc("block/models/multipart/transcendent_universal_cable_vertical"))
                .texture("center_down", modLoc("block/models/multipart/transcendent_universal_cable"))
                .texture("side_opaque", modLoc("block/models/multipart/opaque/transcendent_universal_cable_vertical"))
                .texture("center_opaque", modLoc("block/models/multipart/transcendent_universal_cable"));
        ModelFile model = models().getBuilder("transcendent_universal_cable")
                .parent(unchecked(modLoc("block/universal_cable/transcendent")));
        simpleBlockWithItem(PsitweaksMekanismBlocks.TRANSCENDENT_CABLE.getBlock(), model);
    }

    private void energyCube(Block block, String name, String tier) {
        ModelFile model = models().getBuilder("block/energy_cube/" + tier)
                .parent(unchecked(resource("mekanism", "block/energy_cube/base")))
                .texture("corner", resource("mekanism", "block/models/energy_cube_" + tier + "_corner"));
        DirectionProperty facing = (DirectionProperty) block.getStateDefinition().getProperty("facing");
        getVariantBuilder(block)
                .partialState().with(facing, Direction.NORTH)
                .modelForState().modelFile(model).addModel()
                .partialState().with(facing, Direction.SOUTH)
                .modelForState().modelFile(model).rotationY(180).addModel()
                .partialState().with(facing, Direction.EAST)
                .modelForState().modelFile(model).rotationY(90).addModel()
                .partialState().with(facing, Direction.WEST)
                .modelForState().modelFile(model).rotationY(270).addModel()
                .partialState().with(facing, Direction.UP)
                .modelForState().modelFile(model).rotationX(270).addModel()
                .partialState().with(facing, Direction.DOWN)
                .modelForState().modelFile(model).rotationX(90).addModel();
        itemModels().getBuilder(name)
                .parent(unchecked("builtin/entity"))
                .transforms()
                .transform(ItemDisplayContext.GUI)
                .rotation(30, 315, 0)
                .scale(0.625F)
                .end()
                .transform(ItemDisplayContext.GROUND)
                .rotation(0, 90, 0)
                .translation(0, 2, 0)
                .scale(0.25F)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(75, 135, 0)
                .translation(0, 2.5F, 0)
                .scale(0.375F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, 135, 0)
                .scale(0.4F)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(75, 135, 0)
                .translation(0, 2.5F, 0)
                .scale(0.375F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, 135, 0)
                .scale(0.4F)
                .end()
                .end();
    }

    private static net.minecraft.resources.ResourceLocation resource(String namespace, String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static ModelFile unchecked(net.minecraft.resources.ResourceLocation location) {
        return new ModelFile.UncheckedModelFile(location);
    }

    private static ModelFile unchecked(String location) {
        return new ModelFile.UncheckedModelFile(location);
    }

    private net.minecraft.resources.ResourceLocation blockTexture(String name) {
        return switch (name) {
            case "ore_antinite" -> modLoc("block/antinite_ore");
            case "psycheonic_metal_block" -> modLoc("block/psycheonicmetal_block");
            case "psycheonic_metal_crux" -> modLoc("block/pycheonicmetal_crux");
            default -> modLoc("block/" + name);
        };
    }
}
