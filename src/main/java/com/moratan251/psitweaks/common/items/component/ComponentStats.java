package com.moratan251.psitweaks.common.items.component;

import com.moratan251.psitweaks.common.items.PsitweaksItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.common.item.component.ItemCADComponent;

@EventBusSubscriber(modid = "psitweaks", bus = EventBusSubscriber.Bus.MOD)
public final class ComponentStats {
    private ComponentStats() {
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        // Runs after the DeferredRegister entries exist.
        event.enqueueWork(() -> {
            registerAssemblyStats();
            registerCoreStats();
            registerBatteryStats();
        });
    }

    public static void registerAssemblyStats() {
        addAssemblyStats(PsitweaksItems.CAD_ASSEMBLY_ALLOY_PSION.get(), 250, 60);
        addAssemblyStats(PsitweaksItems.CAD_ASSEMBLY_CHAOTIC_PSIMETAL.get(), 110, 600);
        addAssemblyStats(PsitweaksItems.CAD_ASSEMBLY_FLASHMETAL.get(), 125, 800);
        addAssemblyStats(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get(), 135, 1200);
        addAssemblyStats(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get(), 150, 1000);
        addAssemblyStats(PsitweaksItems.CAD_ASSEMBLY_PSYCHEONIC_METAL.get(), 175, 1500);
    }

    public static void registerCoreStats() {
        addCoreStats(PsitweaksItems.CAD_CORE_ABSORPTIVE.get(), 10, 46);
        addCoreStats(PsitweaksItems.CAD_CORE_ULTRACLOCKED.get(), 9, 54);
    }

    public static void registerBatteryStats() {
        ItemCADComponent.addStatToStack(PsitweaksItems.CAD_BATTERY_REACTIVE.get(), EnumCADStat.OVERFLOW, 1000);
        ItemCADComponent.addStatToStack(PsitweaksItems.CAD_BATTERY_QUANTUM.get(), EnumCADStat.OVERFLOW, 1500);
    }

    private static void addAssemblyStats(Item assembly, int efficiency, int potency) {
        ItemCADComponent.addStatToStack(assembly, EnumCADStat.EFFICIENCY, efficiency);
        ItemCADComponent.addStatToStack(assembly, EnumCADStat.POTENCY, potency);
    }

    private static void addCoreStats(Item core, int projection, int complexity) {
        ItemCADComponent.addStatToStack(core, EnumCADStat.PROJECTION, projection);
        ItemCADComponent.addStatToStack(core, EnumCADStat.COMPLEXITY, complexity);
    }
}
