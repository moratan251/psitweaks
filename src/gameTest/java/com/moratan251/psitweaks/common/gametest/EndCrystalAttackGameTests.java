package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.entities.EntityPhononMaserBeam;
import com.moratan251.psitweaks.common.entities.SpellGram.EntityFlareCircle;
import com.moratan251.psitweaks.common.entities.combat.EntityChainLightning;
import com.moratan251.psitweaks.common.registries.PsitweaksDamageTypes;
import com.moratan251.psitweaks.common.spells.PsitweaksSpellParams;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickActiveAirMine;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickAirBullet;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickBlazeBall;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickBurst;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickChainLightning;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickGramDemolition;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickGuillotine;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickMineGenesis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellPiece;

/**
 * 攻撃術式でエンドクリスタルを壊す（{@code EndCrystals}）。どの攻撃術式も共通の命中判定（{@link AttackRules}）で
 * クリスタルに当たり、壊れたクリスタルの爆発は術者の攻撃として扱われ、術者側には当たらない。
 * <p>
 * 爆発を確かめるテスト以外は、クリスタルの爆発を止めて（{@link #QUIET}）、隣のテストの区画を巻き込まないようにする。
 * 爆発を確かめるテストは、ブロックを壊さない爆発（{@link #BLAST}）にして、自分だけのバッチで動かす。
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndCrystalAttackGameTests {
    private static final String TEMPLATE = "connector_empty";
    private static final String BATCH = "psitweaks_end_crystal";
    private static final String TARGET = SpellParam.GENERIC_NAME_TARGET;
    private static final String POWER = SpellParam.GENERIC_NAME_POWER;
    private static final String POSITION = SpellParam.GENERIC_NAME_POSITION;
    private static final String DIRECTION = SpellParam.GENERIC_NAME_DIRECTION;
    private static final String RADIUS = SpellParam.GENERIC_NAME_RADIUS;
    /** 爆発しないクリスタル（ExplosionEvent.Start を取り消す）。 */
    private static final String QUIET = "psitweaks_test_quiet_crystal";
    /** 生き物にだけ効き、ブロックを壊さない爆発のクリスタル。 */
    private static final String BLAST = "psitweaks_test_blast_crystal";
    private static final float TOUGH = 200.0F;
    /** 入った直後のプレイヤーの無敵（60 tick）が切れるまで。 */
    private static final int AFTER_SPAWN_INVULNERABILITY = 61;

    static {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ExplosionEvent.Start.class,
                EndCrystalAttackGameTests::muteQuietCrystals);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ExplosionEvent.Detonate.class,
                EndCrystalAttackGameTests::keepTheBlocks);
    }

    private EndCrystalAttackGameTests() {
    }

    private static void muteQuietCrystals(ExplosionEvent.Start event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof EndCrystal crystal && crystal.getTags().contains(QUIET)) {
            event.setCanceled(true);
        }
    }

    private static void keepTheBlocks(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof EndCrystal crystal && crystal.getTags().contains(BLAST)) {
            event.getAffectedBlocks().clear();
        }
    }

    // ---- 判定 ----

    /**
     * クリスタルは攻撃の相手になる。術者がいないときと、無敵のとき（ドラゴンを呼び出している間の柱のもの）は壊さない。
     * 自動照準が狙うのは世界が作ったもの（台座あり）で、置いたもの（台座なし）は無差別のときだけ。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void crystalsFollowTheAttackRules(GameTestHelper helper) {
        FakePlayer caster = caster(helper, new BlockPos(0, 0, 0), "crystal-rules");
        EndCrystal pillar = crystal(helper, new Vec3(2.5, 1.0, 1.5), true, QUIET);
        EndCrystal placed = crystal(helper, new Vec3(2.5, 1.0, 3.5), false, QUIET);
        EndCrystal guarded = crystal(helper, new Vec3(4.5, 1.0, 1.5), true, QUIET);
        guarded.setInvulnerable(true);
        AttackRules.Options safe = AttackRules.Options.of(true);

        helper.assertTrue(AttackRules.isTargetable(pillar) && AttackRules.isTargetable(placed), "A crystal was not a target");
        helper.assertTrue(AttackRules.canHarm(caster, pillar, AttackRules.Options.DEFAULT) && AttackRules.canHarm(caster, placed, safe),
                "An attack could not break a crystal");
        helper.assertTrue(!AttackRules.canHarm(null, pillar, AttackRules.Options.DEFAULT),
                "An attack with no caster could break a crystal");
        helper.assertTrue(!AttackRules.canHarm(caster, guarded, AttackRules.Options.DEFAULT), "An invulnerable crystal could be broken");
        helper.assertTrue(AttackRules.isHostileTarget(caster, pillar, AttackRules.Options.DEFAULT),
                "Auto-aim skipped a crystal the world made");
        helper.assertTrue(!AttackRules.isHostileTarget(caster, placed, AttackRules.Options.DEFAULT),
                "Auto-aim went for a placed crystal");
        helper.assertTrue(AttackRules.isIndiscriminateTarget(caster, placed, AttackRules.Options.DEFAULT),
                "Indiscriminate auto-aim skipped a placed crystal");
        List<Entity> found = AttackRules.targetsIn(helper.getLevel(), GameTestBounds.of(helper));
        helper.assertTrue(found.contains(pillar) && found.contains(placed), "Area attacks did not find the crystals");

        // 炎の攻撃でも壊れる（クリスタルは炎に強いが、攻撃術式の炎は魔法として当てる）。
        helper.assertTrue(AttackRules.harm(caster, pillar, AttackRules.Options.DEFAULT, caster.damageSources().onFire(), 1.0F)
                && pillar.isRemoved(), "A fire attack did not break the crystal");
        helper.assertTrue(!AttackRules.harm(caster, guarded, AttackRules.Options.DEFAULT,
                caster.damageSources().indirectMagic(caster, caster), 100.0F) && guarded.isAlive(),
                "An invulnerable crystal was broken");
        guarded.discard();
        placed.discard();
        helper.succeed();
    }

    // ---- 対象を取る作動式 ----

    /** 作動式: 爆裂と作動式: ギロチンは、対象のクリスタルを壊す。 */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void burstAndGuillotineBreakTheTargetCrystal(GameTestHelper helper) throws Exception {
        FakePlayer caster = caster(helper, new BlockPos(0, 0, 0), "crystal-burst");
        SpellContext context = new SpellContext().setPlayer(caster);
        EndCrystal forBurst = crystal(helper, new Vec3(2.5, 1.0, 1.5), false, QUIET);
        EndCrystal forGuillotine = crystal(helper, new Vec3(2.5, 1.0, 3.5), false, QUIET);
        burst(Map.of(TARGET, forBurst, POWER, 1.0)).execute(context);
        helper.assertTrue(forBurst.isRemoved(), "Burst did not break the crystal");
        guillotine(Map.of(TARGET, forGuillotine)).execute(context);
        helper.assertTrue(forGuillotine.isRemoved(), "Guillotine did not break the crystal");
        helper.succeed();
    }

    /** 作動式: 連鎖電光は、世界が作ったクリスタルを狙い、置いたクリスタルは無差別のときだけ狙う。 */
    @GameTest(template = TEMPLATE, batch = BATCH + "_chain", timeoutTicks = 100)
    public static void chainLightningAimsAtPillarCrystals(GameTestHelper helper) throws Exception {
        FakePlayer caster = caster(helper, new BlockPos(0, 0, 0), "crystal-chain");
        SpellContext context = new SpellContext().setPlayer(caster);
        EndCrystal placed = crystal(helper, new Vec3(4.5, 1.0, 0.5), false, QUIET);
        EndCrystal pillar = crystal(helper, new Vec3(0.5, 1.0, 4.5), true, QUIET);

        chainLightning(aim(caster, placed, false)).execute(context);
        helper.assertTrue(placed.isAlive(), "Chain Lightning went for a placed crystal");
        chainLightning(aim(caster, pillar, false)).execute(context);
        helper.assertTrue(pillar.isRemoved(), "Chain Lightning did not break a crystal the world made");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class,
                        GameTestBounds.of(helper).inflate(4)).isEmpty(), "The chain must finish"))
                .thenExecute(() -> {
                    helper.assertTrue(placed.isAlive(), "A branch went for a placed crystal");
                    try {
                        chainLightning(aim(caster, placed, true)).execute(context);
                    } catch (Exception e) {
                        throw new AssertionError(e);
                    }
                    helper.assertTrue(placed.isRemoved(), "Indiscriminate Chain Lightning did not break a placed crystal");
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class,
                        GameTestBounds.of(helper).inflate(4)).isEmpty(), "The chain must finish"))
                .thenSucceed();
    }

    /** 作動式: 能動空中機雷は位置のクリスタルを、作動式: 術式解体は円錐の中のクリスタルを壊す。 */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void airMineAndGramDemolitionBreakCrystalsInTheirArea(GameTestHelper helper) throws Exception {
        FakePlayer caster = caster(helper, new BlockPos(0, 0, 4), "crystal-area");
        EndCrystal mined = crystal(helper, new Vec3(2.5, 1.0, 1.5), false, QUIET);
        activeAirMine(Map.of(POSITION, vector(CombatSpellHelper.center(mined)), POWER, 1.0))
                .execute(new SpellContext().setPlayer(caster));
        helper.assertTrue(mined.isRemoved(), "Active Air Mine did not break the crystal");

        // 術式解体は上を向いて撃つ（円錐が隣のテストの区画に届かないように）。
        FakePlayer looker = caster(helper, new BlockPos(2, 0, 3), "crystal-cone");
        looker.setXRot(-90.0F);
        EndCrystal above = crystal(helper, new Vec3(2.5, 5.0, 3.5), false, QUIET);
        new PieceTrickGramDemolition(new Spell()).execute(new SpellContext().setPlayer(looker));
        helper.assertTrue(above.isRemoved(), "Gram Demolition did not break the crystal in its cone");
        helper.succeed();
    }

    // ---- 飛ぶもの・広がるもの ----

    /** 作動式: エア・ブリットと作動式: ブレイズボール（炎の攻撃）は、飛んだ先のクリスタルを壊す。 */
    @GameTest(template = TEMPLATE, batch = BATCH, timeoutTicks = 100)
    public static void airBulletAndBlazeBallBreakTheCrystalTheyHit(GameTestHelper helper) throws Exception {
        FakePlayer caster = caster(helper, new BlockPos(0, 0, 0), "crystal-shots");
        SpellContext context = new SpellContext().setPlayer(caster);
        EndCrystal forBullet = crystal(helper, new Vec3(3.5, 0.0, 1.0), false, QUIET);
        EndCrystal forBall = crystal(helper, new Vec3(3.5, 0.0, 3.5), false, QUIET);
        airBullet(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(0.5, 1.0, 1.0))),
                DIRECTION, new Vector3(1, 0, 0), POWER, 1.0)).execute(context);
        blazeBall(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(0.5, 1.0, 3.5))),
                DIRECTION, new Vector3(1, 0, 0), POWER, 1.0)).execute(context);
        helper.succeedWhen(() -> {
            helper.assertTrue(forBullet.isRemoved(), "Air Bullet did not break the crystal");
            helper.assertTrue(forBall.isRemoved(), "Blaze Ball did not break the crystal");
        });
    }

    /** 作動式: 地雷原の衝撃波は、地面に立つクリスタルを壊す。 */
    @GameTest(template = TEMPLATE, batch = BATCH, timeoutTicks = 100)
    public static void mineGenesisBreaksGroundedCrystals(GameTestHelper helper) throws Exception {
        FakePlayer caster = caster(helper, new BlockPos(0, 0, 4), "crystal-mine");
        EndCrystal grounded = crystal(helper, new Vec3(3.5, 0.0, 2.5), false, QUIET);
        mineGenesis(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(2.5, 0.0, 2.5))),
                POWER, 1.0, RADIUS, 3.0)).execute(new SpellContext().setPlayer(caster));
        helper.succeedWhen(() -> helper.assertTrue(grounded.isRemoved(), "Mine Genesis did not break the crystal"));
    }

    /** 作動式: フォノンメーザーの光線と、作動式: ファイアサークル（炎の攻撃）は、クリスタルを壊す。 */
    @GameTest(template = TEMPLATE, batch = BATCH + "_caster", timeoutTicks = 100)
    public static void beamsAndCirclesBreakCrystals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // 光線は z=1 の線を、クリスタルの胴の高さ（y=2）で +x へ通す。
        ServerPlayer shooter = GameTestPlayers.inLevel(helper, "crystal_beam", new Vec3(0.5, 2.0 - 1.62, 1.0));
        shooter.moveTo(shooter.getX(), shooter.getY(), shooter.getZ(), -90.0F, 0.0F);
        shooter.setYHeadRot(-90.0F);
        ServerPlayer circleCaster = GameTestPlayers.inLevel(helper, "crystal_circle", new Vec3(0.5, 1.0, 4.5));
        EndCrystal lined = crystal(helper, new Vec3(3.5, 1.0, 1.0), false, QUIET);
        EndCrystal circled = crystal(helper, new Vec3(3.0, 1.0, 3.5), false, QUIET);
        List<Entity> spells = new ArrayList<>();
        Runnable cleanup = () -> {
            spells.forEach(Entity::discard);
            List.of(shooter, circleCaster).forEach(player -> GameTestPlayers.remove(helper, player));
        };
        try {
            EntityPhononMaserBeam beam = new EntityPhononMaserBeam(level, shooter, 1, 40);
            level.addFreshEntity(beam);
            spells.add(beam);
            EntityFlareCircle circle = new EntityFlareCircle(level);
            Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.0, 3.5));
            circle.setPos(center.x, center.y + 0.01, center.z);
            circle.setCaster(circleCaster);
            circle.setSafeToPlayers(false);
            circle.setLifetimeTicks(40);
            circle.configureAreaDamage(2.0F, 2.0F, 2);
            level.addFreshEntity(circle);
            spells.add(circle);
        } catch (RuntimeException | Error e) {
            cleanup.run();
            throw e;
        }
        helper.runAfterDelay(10, guarded(cleanup, () -> {
            helper.assertTrue(lined.isRemoved(), "The Phonon Maser beam did not break the crystal");
            helper.assertTrue(circled.isRemoved(), "The Fire Circle did not break the crystal");
            cleanup.run();
            helper.succeed();
        }));
    }

    // ---- 爆発 ----

    /**
     * 攻撃で壊したクリスタルの爆発は術者の攻撃になり（攻撃の発生源が誰でもない場合も）、術者・同じチームの者
     * （フレンドリーファイアが有効でも）・術者のペットには当たらない。他のプレイヤー（PvP が有効なとき）と敵には当たる。
     * 「プレイヤーに安全」なら、他のプレイヤーにも当たらない。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_blast", timeoutTicks = 200)
    public static void theBlastSparesTheCastersSide(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        boolean pvp = level.getServer().isPvpAllowed();
        ServerPlayer caster = GameTestPlayers.tough(GameTestPlayers.inLevel(helper, "crystal_blast", new Vec3(0.5, 1.0, 0.5)), TOUGH);
        ServerPlayer mate = GameTestPlayers.tough(GameTestPlayers.inLevel(helper, "crystal_blast_mate", new Vec3(4.5, 1.0, 0.5)), TOUGH);
        ServerPlayer stranger = GameTestPlayers.tough(GameTestPlayers.inLevel(helper, "crystal_blast_other", new Vec3(0.5, 1.0, 4.5)),
                TOUGH);
        PlayerTeam team = GameTestPlayers.team(helper, "crystal_blast_team", true, caster.getScoreboardName(), mate.getScoreboardName());
        Wolf pet = GameTestPlayers.tough(GameTestPlayers.pet(helper, caster.getUUID(), new Vec3(4.5, 1.0, 4.5)), TOUGH);
        Husk husk = GameTestPlayers.tough(helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(2.5, 1.0, 4.5)), TOUGH);
        husk.setNoAi(true);
        EndCrystal first = crystal(helper, new Vec3(2.5, 1.0, 2.5), false, BLAST);
        Runnable cleanup = () -> {
            level.getServer().setPvpAllowed(pvp);
            GameTestPlayers.removeTeam(helper, team);
            List.of(caster, mate, stranger).forEach(player -> GameTestPlayers.remove(helper, player));
            helper.killAllEntitiesOfClass(Wolf.class);
            helper.killAllEntitiesOfClass(EndCrystal.class);
        };
        helper.runAfterDelay(AFTER_SPAWN_INVULNERABILITY, guarded(cleanup, () -> {
            level.getServer().setPvpAllowed(true);
            Map<Entity, Float> before = health(caster, mate, stranger, pet, husk);
            // 発生源のない攻撃（領域魔法など）でも、爆発は術者のものになる。
            helper.assertTrue(AttackRules.harm(caster, first, AttackRules.Options.DEFAULT,
                    AttackRules.source(level, PsitweaksDamageTypes.BURST, null, null), 1.0F), "The attack did not reach the crystal");
            helper.assertTrue(first.isRemoved(), "The attack did not break the crystal");
            helper.assertTrue(unhurt(before, caster) && unhurt(before, mate) && unhurt(before, pet),
                    "The blast hurt the caster's side: caster " + caster.getHealth() + ", mate " + mate.getHealth()
                            + ", pet " + pet.getHealth());
            helper.assertTrue(!unhurt(before, stranger), "The blast spared another player with PvP on");
            helper.assertTrue(!unhurt(before, husk), "The blast spared a monster");
            helper.assertTrue(husk.getLastHurtByMob() == caster, "The blast was not the caster's attack: " + husk.getLastHurtByMob());
            helper.assertTrue(stranger.getLastDamageSource() != null && stranger.getLastDamageSource().getEntity() == caster,
                    "The blast on the other player was not the caster's: " + stranger.getLastDamageSource());
        }));
        helper.runAfterDelay(AFTER_SPAWN_INVULNERABILITY + 25, guarded(cleanup, () -> {
            List.of(caster, mate, stranger, pet, husk).forEach(entity -> entity.invulnerableTime = 0);
            Map<Entity, Float> before = health(caster, mate, stranger, pet, husk);
            EndCrystal second = crystal(helper, new Vec3(2.5, 1.0, 2.5), false, BLAST);
            helper.assertTrue(AttackRules.harm(caster, second, AttackRules.Options.of(true),
                    caster.damageSources().indirectMagic(caster, caster), 1.0F) && second.isRemoved(),
                    "The attack under Safe to Players did not break the crystal");
            helper.assertTrue(unhurt(before, stranger), "The blast under Safe to Players hurt another player");
            helper.assertTrue(!unhurt(before, husk), "The blast under Safe to Players spared a monster");
            helper.assertTrue(unhurt(before, caster) && unhurt(before, mate) && unhurt(before, pet),
                    "The blast under Safe to Players hurt the caster's side");
            cleanup.run();
            helper.succeed();
        }));
    }

    // ---- 道具 ----

    private static FakePlayer caster(GameTestHelper helper, BlockPos relative, String name) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(relative)));
        return player;
    }

    /** 動かないクリスタル。{@code pillar} なら世界が作ったもの（台座あり）、でなければアイテムで置いたもの。 */
    private static EndCrystal crystal(GameTestHelper helper, Vec3 relative, boolean pillar, String tag) {
        EndCrystal crystal = helper.spawn(EntityType.END_CRYSTAL, relative);
        crystal.setShowBottom(pillar);
        crystal.addTag(tag);
        return crystal;
    }

    /** 連鎖電光の入力: 術者の目から {@code target} の中心へ。 */
    private static Map<String, Object> aim(Player caster, Entity target, boolean indiscriminate) {
        Map<String, Object> values = new HashMap<>();
        values.put(POSITION, vector(caster.getEyePosition()));
        values.put(DIRECTION, vector(CombatSpellHelper.center(target).subtract(caster.getEyePosition())));
        values.put(POWER, 1.0);
        if (indiscriminate) {
            values.put(PsitweaksSpellParams.INDISCRIMINATE, 1.0);
        }
        return values;
    }

    private static Vector3 vector(Vec3 vec) {
        return new Vector3(vec.x, vec.y, vec.z);
    }

    private static Map<Entity, Float> health(LivingEntity... creatures) {
        Map<Entity, Float> health = new HashMap<>();
        for (var creature : creatures) {
            health.put(creature, creature.getHealth());
        }
        return health;
    }

    private static boolean unhurt(Map<Entity, Float> before, LivingEntity creature) {
        return creature.getHealth() >= before.get(creature);
    }

    @SuppressWarnings("unchecked")
    private static <T> T evaluation(Map<String, ?> values, SpellParam<?> param) {
        Object value = values.get(param.name);
        return (T) (value instanceof Number number ? Double.valueOf(number.doubleValue()) : value);
    }

    // 入力が決まった値を読む作動式（詠唱でもコンパイルでも）。

    private static SpellPiece burst(Map<String, ?> values) {
        return new PieceTrickBurst(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static SpellPiece guillotine(Map<String, ?> values) {
        return new PieceTrickGuillotine(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static SpellPiece chainLightning(Map<String, ?> values) {
        return new PieceTrickChainLightning(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static SpellPiece activeAirMine(Map<String, ?> values) {
        return new PieceTrickActiveAirMine(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static SpellPiece airBullet(Map<String, ?> values) {
        return new PieceTrickAirBullet(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static SpellPiece blazeBall(Map<String, ?> values) {
        return new PieceTrickBlazeBall(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static SpellPiece mineGenesis(Map<String, ?> values) {
        return new PieceTrickMineGenesis(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    /** 失敗したら後始末をしてから、その失敗を GameTest へ伝える。 */
    private static Runnable guarded(Runnable cleanup, Runnable step) {
        return () -> {
            try {
                step.run();
            } catch (RuntimeException | Error e) {
                cleanup.run();
                throw e;
            }
        };
    }
}
