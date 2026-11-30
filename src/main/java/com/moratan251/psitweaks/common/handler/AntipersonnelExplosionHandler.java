package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickExplodeNoDestroy;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** Keeps dropped items and experience orbs in Trick: Antipersonnel Explode (see {@link PieceTrickExplodeNoDestroy}). */
@EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class AntipersonnelExplosionHandler {
    private AntipersonnelExplosionHandler() {
    }

    @SubscribeEvent
    public static void onDetonate(ExplosionEvent.Detonate event) {
        PieceTrickExplodeNoDestroy.keepItems(event);
    }
}
