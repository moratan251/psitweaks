package com.moratan251.psitweaks.client;

import com.moratan251.psitweaks.common.entities.combat.EntityDancingBlade;
import com.moratan251.psitweaks.common.network.MessageDancingBladeThrow;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import com.moratan251.psitweaks.common.network.compat.PacketDistributor;

/**
 * Client side of the Dancing Blades gestures: a left click on empty space with a CAD in hand, which only the client
 * sees, asks the server to throw one of the player's blades. Clicks on blocks (mining) and creatures never count.
 */
public final class DancingBladeClient {
    /** How far around the player to look for their blades before telling the server about a click. */
    private static final double BLADE_SEARCH_RANGE = 16.0;

    private DancingBladeClient() {
    }

    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(DancingBladeClient::onLeftClickEmpty);
    }

    private static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        Player player = event.getEntity();
        if (!EntityDancingBlade.canThrowWith(player.getMainHandItem()) || !hasBladesOut(player)) {
            return;
        }
        PacketDistributor.sendToServer(MessageDancingBladeThrow.INSTANCE);
    }

    private static boolean hasBladesOut(Player player) {
        int id = player.getId();
        return !player.level().getEntitiesOfClass(EntityDancingBlade.class, player.getBoundingBox().inflate(BLADE_SEARCH_RANGE),
                blade -> blade.getOwnerId() == id).isEmpty();
    }
}
