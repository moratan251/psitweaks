package com.moratan251.psitweaks.common.effects;

import com.moratan251.psitweaks.Psitweaks;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PsitweaksEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Psitweaks.MOD_ID);

    public static final RegistryObject<MobEffect> PARADE =
            EFFECTS.register("parade", EffectParade::new);

    public static final RegistryObject<MobEffect> FLIGHT =
            EFFECTS.register("flight", EffectFlight::new);

    public static final RegistryObject<MobEffect> BARRIER =
            EFFECTS.register("barrier", EffectBarrier::new);

    public static final RegistryObject<MobEffect> HARDENING =
            EFFECTS.register("hardening", EffectHardening::new);

    public static final RegistryObject<MobEffect> RADIATION_FILTER =
            EFFECTS.register("radiation_filter", EffectRadiationFilter::new);

    public static final RegistryObject<MobEffect> CARBON_POISONING =
            EFFECTS.register("carbon_poisoning", EffectCarbonPoisoning::new);
    public static final RegistryObject<MobEffect> TORPOR =
            EFFECTS.register("torpor", EffectTorpor::new);



    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
    }

    /**
     * Drops the milk bucket from an effect's curative items, so drinking a milk bucket leaves the effect on. A totem of
     * undying still clears every effect.
     */
    static List<ItemStack> withoutMilk(List<ItemStack> cures) {
        cures.removeIf(stack -> stack.is(Items.MILK_BUCKET));
        return cures;
    }
}
