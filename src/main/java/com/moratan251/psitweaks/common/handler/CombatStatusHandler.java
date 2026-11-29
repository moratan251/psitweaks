package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attachments.PsitweaksAttachments;
import com.moratan251.psitweaks.common.spells.combat.CombatStatuses;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingEvent;

/** Ends the wet state of Trick: Aqua Cutter on time and draws the drops of wet creatures (see {@link CombatStatuses}). */
@EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class CombatStatusHandler {
    private CombatStatusHandler() {
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        if (PsitweaksAttachments.hasData(living, PsitweaksAttachments.SOAK)) {
            CombatStatuses.tick(living);
        }
    }
}
