package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 1.20.1 only. The game test server of Minecraft 1.21 turns random ticks and fire spread off, and the 1.20.1 one leaves them
 * on: Frosted Ice that a test just made could melt a step on a random tick, and crops could grow. The game test server
 * gets the 1.21 rules.
 */
@Mod.EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class GameTestGameRules {
    private GameTestGameRules() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        if (!(server instanceof GameTestServer)) {
            return;
        }
        GameRules rules = server.getGameRules();
        rules.getRule(GameRules.RULE_RANDOMTICKING).set(0, server);
        rules.getRule(GameRules.RULE_DOFIRETICK).set(false, server);
    }
}
