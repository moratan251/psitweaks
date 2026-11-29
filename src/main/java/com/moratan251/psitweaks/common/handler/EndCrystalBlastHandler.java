package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.spells.combat.EndCrystals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.level.ExplosionEvent;

/** Keeps the explosion of an End Crystal an attack spell breaks off the caster's side (see {@link EndCrystals}). */
@EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class EndCrystalBlastHandler {
    private EndCrystalBlastHandler() {
    }

    @SubscribeEvent
    public static void onDetonate(ExplosionEvent.Detonate event) {
        EndCrystals.spareTheCastersSide(event);
    }
}
