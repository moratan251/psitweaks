package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramLimits;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.EntitySoakZone;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.ZoneArea;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.spell.SpellRuntimeException;

/**
 * 読み込まれていても tick しないチャンク（シミュレーション距離のすぐ外の、ブロックエンティティだけが tick する輪）にある魔法式
 * オブジェクトは、止まったまま効かない: 範囲の判定に使う台帳から外れる。置ける数の上限には数える。チャンクがまた tick するように
 * なったら台帳に戻る。
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SpellGramDormantGameTests {
    /** テストの場所から離す距離（チャンク）。ほかのテストの強制読み込みが届かない所。 */
    private static final int FAR_CHUNKS = 40;

    private SpellGramDormantGameTests() {
    }

    private static EntitySoakZone zone(ServerLevel level, BlockPos center) throws SpellRuntimeException {
        EntitySoakZone zone = new EntitySoakZone(level);
        zone.configureZone(ZoneArea.cube(center, 3), 0xFFFFFF);
        zone.setLifetimeTicks(6000);
        return zone;
    }

    private static boolean indexed(ServerLevel level, EntitySoakZone zone) {
        return SpellGramIndex.near(level, zone.position(), 0.5).contains(zone)
                && SpellGramIndex.all(level, EntitySoakZone.class).contains(zone);
    }

    @GameTest(template = "psi110_empty", batch = "psitweaks_spellgram_dormant", timeoutTicks = 600)
    public static void spellGramsInChunksThatDoNotTickEntitiesLeaveTheIndex(GameTestHelper helper) throws SpellRuntimeException {
        ServerLevel level = helper.getLevel();
        BlockPos far = helper.absolutePos(new BlockPos(0, 2, 0)).offset(16 * FAR_CHUNKS, 0, 0);
        ChunkPos chunk = new ChunkPos(far);
        // 強さ 1 の範囲の券は、そのチャンクをブロックだけが tick する段階（32）にする。2 ならエンティティも tick する（31）。
        level.getChunkSource().addRegionTicket(TicketType.FORCED, chunk, 1, chunk);
        FakePlayer owner = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "dormant-zone-owner"));
        EntitySoakZone stopped = zone(level, far);
        EntitySoakZone owned = zone(level, far.above(4));
        owned.setCaster(owner);
        EntitySoakZone ticking = zone(level, helper.absolutePos(new BlockPos(0, 2, 0)));
        Runnable cleanup = () -> {
            stopped.discard();
            owned.discard();
            ticking.discard();
            level.getChunkSource().removeRegionTicket(TicketType.FORCED, chunk, 1, chunk);
            level.getChunkSource().removeRegionTicket(TicketType.FORCED, chunk, 2, chunk);
        };
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(level.hasChunk(chunk.x, chunk.z), "The far chunk is not loaded yet"))
                .thenIdle(2)
                .thenExecute(() -> {
                    helper.assertTrue(!level.isPositionEntityTicking(far), "The far chunk must not tick entities");
                    helper.assertTrue(level.shouldTickBlocksAt(far), "The far chunk must tick block entities");
                    level.addFreshEntity(stopped);
                    level.addFreshEntity(owned);
                    level.addFreshEntity(ticking);
                    helper.assertTrue(indexed(level, stopped) && indexed(level, ticking), "New zones must be in the index");
                })
                .thenIdle(3)
                .thenExecute(() -> {
                    try {
                        helper.assertTrue(!stopped.isRemoved() && !owned.isRemoved(), "The far zones must stay loaded");
                        helper.assertTrue(indexed(level, ticking), "A zone in a ticking chunk must stay in the index");
                        helper.assertTrue(!indexed(level, stopped) && !indexed(level, owned),
                                "A zone that does not tick must leave the index");
                        helper.assertTrue(SpellGramLimits.placedBy(level, owner.getUUID()).contains(owned),
                                "A zone that does not tick must still count toward its caster's limit");
                    } catch (RuntimeException e) {
                        cleanup.run();
                        throw e;
                    }
                    owned.discard();
                    level.getChunkSource().addRegionTicket(TicketType.FORCED, chunk, 2, chunk);
                    level.getChunkSource().removeRegionTicket(TicketType.FORCED, chunk, 1, chunk);
                })
                .thenWaitUntil(() -> helper.assertTrue(level.isPositionEntityTicking(far), "The far chunk does not tick entities yet"))
                .thenIdle(2)
                .thenExecute(() -> {
                    boolean back = indexed(level, stopped);
                    cleanup.run();
                    helper.assertTrue(back, "A zone must come back to the index once its chunk ticks entities again");
                })
                .thenSucceed();
    }
}
