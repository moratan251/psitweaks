package com.moratan251.psitweaks.common.items;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.caster.AutonomousCasterUpgrade;
import com.moratan251.psitweaks.common.registries.PsitweaksModules;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import mekanism.common.item.ItemModule;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;

public final class PsitweaksMekanismItems {
    private static final ItemDeferredRegister ITEMS = new ItemDeferredRegister(Psitweaks.MOD_ID);

    public static final ItemRegistryObject<ItemModule> MODULE_PSYON_SUPPLYING =
            ITEMS.registerModule(PsitweaksModules.PSYON_SUPPLYING_UNIT);
    public static final ItemRegistryObject<ItemModule> MODULE_PSYON_CAPACITY =
            ITEMS.registerModule(PsitweaksModules.PSYON_CAPACITY_UNIT);
    public static final ItemRegistryObject<ItemModule> MODULE_PHENOMENON_INTERFERENCE_ENHANCEMENT =
            ITEMS.registerModule(PsitweaksModules.PHENOMENON_INTERFERENCE_ENHANCEMENT_UNIT);
    /** 自律詠唱機のアップグレード。種類ごとに1アイテム。 */
    public static final Map<AutonomousCasterUpgrade, ItemRegistryObject<ItemAutonomousCasterUpgrade>> AUTONOMOUS_CASTER_UPGRADES =
            registerAutonomousCasterUpgrades();

    private PsitweaksMekanismItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static ItemRegistryObject<ItemAutonomousCasterUpgrade> autonomousCasterUpgrade(AutonomousCasterUpgrade upgrade) {
        return AUTONOMOUS_CASTER_UPGRADES.get(upgrade);
    }

    private static Map<AutonomousCasterUpgrade, ItemRegistryObject<ItemAutonomousCasterUpgrade>> registerAutonomousCasterUpgrades() {
        Map<AutonomousCasterUpgrade, ItemRegistryObject<ItemAutonomousCasterUpgrade>> items = new EnumMap<>(AutonomousCasterUpgrade.class);
        for (AutonomousCasterUpgrade upgrade : AutonomousCasterUpgrade.values()) {
            items.put(upgrade, ITEMS.register(upgrade.itemId(),
                    () -> new ItemAutonomousCasterUpgrade(upgrade, new Item.Properties().rarity(Rarity.UNCOMMON))));
        }
        return Collections.unmodifiableMap(items);
    }
}
