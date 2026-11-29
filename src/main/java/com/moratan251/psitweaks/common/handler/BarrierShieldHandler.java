package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.spells.combat.BarrierShields;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** Wires the shield of Trick: Barrier into the damage pipeline and expires it on time. */
@EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class BarrierShieldHandler {
    private static final int EXPIRY_CHECK_INTERVAL = 5;

    private BarrierShieldHandler() {
    }

    // LOW: after evasion (Parade) and other listeners that may cancel the hit, so the shield only pays for what would
    // actually land. A cancelled event does not reach this listener.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingAttack(LivingAttackEvent event) {
        BarrierShields.absorb(event);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        if (!living.level().isClientSide
                && living.tickCount % EXPIRY_CHECK_INTERVAL == 0) {
            BarrierShields.tick(living);
        }
    }
}
