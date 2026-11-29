package com.moratan251.psitweaks.common.registries;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.blocks.PsitweaksBlocks;
import com.moratan251.psitweaks.common.tile.ConjuredPulsarBlockEntity;
import com.moratan251.psitweaks.common.tile.IdeaspaceConnectorBlockEntity;
import com.moratan251.psitweaks.common.tile.ZoneFeederBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class PsitweaksBlockEntityTypes {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Psitweaks.MOD_ID);

    public static final RegistryObject<BlockEntityType<com.moratan251.psitweaks.common.tile.IdeaspaceConnectorBlockEntity>> IDEASPACE_CONNECTOR = BLOCK_ENTITY_TYPES.register("ideaspace_connector", () -> BlockEntityType.Builder.of(com.moratan251.psitweaks.common.tile.IdeaspaceConnectorBlockEntity::new, PsitweaksBlocks.IDEASPACE_CONNECTOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<ConjuredPulsarBlockEntity>> CONJURED_PULSAR =
            BLOCK_ENTITY_TYPES.register("conjured_pulsar", () -> BlockEntityType.Builder.of(
                    ConjuredPulsarBlockEntity::new,
                    PsitweaksBlocks.CONJURED_PULSAR.get(),
                    PsitweaksBlocks.CONJURED_PULSAR_LIGHT.get()
            ).build(null));

    private PsitweaksBlockEntityTypes() {
    }

    public static final RegistryObject<BlockEntityType<ZoneFeederBlockEntity>> ZONE_FEEDER =
            BLOCK_ENTITY_TYPES.register("zone_feeder", () -> BlockEntityType.Builder.of(
                    ZoneFeederBlockEntity::new, PsitweaksBlocks.ZONE_FEEDER.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
