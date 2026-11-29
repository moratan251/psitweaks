package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.spells.combat.CocytusFreezes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * Looks after mobs frozen by Trick: Cocytus: lays out a frozen Ender Dragon's parts on both sides, and on the server
 * keeps frozen bosses beatable and melts the ice once something turns a frozen mob's AI back on.
 */
@EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class CocytusFreezeHandler {
    private CocytusFreezeHandler() {
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (mob instanceof EnderDragon dragon && CocytusFreezes.isFrozen(dragon)) {
            CocytusFreezes.layOutFrozenDragon(dragon);
        }
        if (mob.level() instanceof ServerLevel level) {
            CocytusFreezes.tick(level, mob);
        }
    }
}
