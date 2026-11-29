package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.players.GameProfileCache;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * 1.20.1 only. The game test server has no profile cache, and Mekanism 10.4 looks the owner's name up in it whenever a
 * machine with an owner sends its block update, which crashes the server. The game test server gets an empty cache.
 */
@Mod.EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class GameTestProfileCache {
    private GameTestProfileCache() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        if (!(server instanceof GameTestServer) || server.getProfileCache() != null) {
            return;
        }
        try {
            Field field = ObfuscationReflectionHelper.findField(MinecraftServer.class, "f_236721_");
            Services services = (Services) field.get(server);
            File file = Files.createTempFile("psitweaks-gametest-usercache", ".json").toFile();
            Files.delete(file.toPath());
            file.deleteOnExit();
            field.set(server, new Services(services.sessionService(), services.servicesKeySet(), services.profileRepository(),
                    new GameProfileCache(services.profileRepository(), file)));
        } catch (IllegalAccessException | IOException e) {
            throw new IllegalStateException("Cannot give the game test server a profile cache", e);
        }
    }
}
