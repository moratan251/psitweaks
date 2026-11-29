package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.common.util.FakePlayer;

/** ワールドに入れる普通のプレイヤーと、チーム・ペットを用意する GameTest 用の道具。 */
final class GameTestPlayers {
    private GameTestPlayers() {
    }

    /**
     * 接続付きの普通の ServerPlayer（サバイバル）をワールドに入れる。FakePlayer と違ってダメージを受け、UUID での検索で見つかる。
     * 入った直後の 60 tick は無敵で、物理は動かない（{@code doTick} を呼ぶ接続処理がないため）。
     */
    static ServerPlayer inLevel(GameTestHelper helper, String name, Vec3 relative) {
        ServerLevel level = helper.getLevel();
        GameProfile profile = new GameProfile(UUID.randomUUID(), name);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        player.connection = new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        Vec3 at = helper.absoluteVec(relative);
        player.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        level.addNewPlayer(player);
        return player;
    }

    /**
     * A player in survival that never joins the world, like 1.21.1's {@code makeMockPlayer(GameType.SURVIVAL)}. 1.20.1's
     * {@code makeMockPlayer} is always in creative, which unlocks every piece.
     */
    static FakePlayer survivalMock(GameTestHelper helper) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player"));
        Vec3 at = helper.absoluteVec(Vec3.ZERO);
        player.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        return player;
    }

    static void remove(GameTestHelper helper, ServerPlayer player) {
        if (!player.isRemoved()) {
            helper.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
        }
        if (!(player instanceof FakePlayer)) {
            player.getAdvancements().stopListening();
        }
    }

    /** 最大体力を増やし、一撃で倒れないようにする。 */
    static <T extends LivingEntity> T tough(T entity, float health) {
        entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        entity.setHealth(health);
        return entity;
    }

    /** {@code owner} に飼われたオオカミ。動かず落ちない。 */
    static Wolf pet(GameTestHelper helper, UUID owner, Vec3 relative) {
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, relative);
        wolf.setNoAi(true);
        wolf.setTame(true);
        wolf.setOwnerUUID(owner);
        return wolf;
    }

    /** スコアボードのチームを作り、名前の持ち主を入れる。後で {@link #removeTeam} で消す。 */
    static PlayerTeam team(GameTestHelper helper, String name, boolean friendlyFire, String... members) {
        var scoreboard = helper.getLevel().getScoreboard();
        PlayerTeam existing = scoreboard.getPlayerTeam(name);
        if (existing != null) {
            scoreboard.removePlayerTeam(existing);
        }
        PlayerTeam team = scoreboard.addPlayerTeam(name);
        team.setAllowFriendlyFire(friendlyFire);
        for (String member : members) {
            scoreboard.addPlayerToTeam(member, team);
        }
        return team;
    }

    static void removeTeam(GameTestHelper helper, PlayerTeam team) {
        var scoreboard = helper.getLevel().getScoreboard();
        if (scoreboard.getPlayerTeam(team.getName()) == team) {
            scoreboard.removePlayerTeam(team);
        }
    }
}
