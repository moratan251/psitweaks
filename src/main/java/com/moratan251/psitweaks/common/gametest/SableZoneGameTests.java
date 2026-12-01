package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.api.value.MatrixValue;
import com.moratan251.psitweaks.common.compat.CreateCompat;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import com.moratan251.psitweaks.common.compat.MekanismGameplayCompat;
import com.moratan251.psitweaks.common.compat.SablePhysicsCompat;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.EntityTurbulenceZone;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramObject;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.SpellGramZone;
import com.moratan251.psitweaks.common.entities.combat.EntityMicroBlackHole;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.PsitweaksSpellParams;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickHeatZone;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickSoakZone;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickZoneBase;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.common.spell.operator.vector.PieceOperatorVectorRaycast;

/**
 * Sable の機体（サブレベル）に向けて置いた領域が、置いた時点の機体の見た目の場所で効くこと。
 * Sable がなければ飛ばす。Sable の型（companion）はコンパイル時に見えないので、機体を組む呼び出しはリフレクションにする。
 * 開発クライアントを開いたまま Sable 入りの GameTest サーバーを起動すると、Sable の DLL が使われていて起動直後に落ちる。
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SableZoneGameTests {
    private static final String TEMPLATE = "connector_empty";
    /** 領域のサイズ。機体の床の上に立つ生き物の中心（床のブロックの中心から 1.5 ほど上）が入る大きさ。 */
    private static final double SIZE = 5.0;
    /** 機体に載せるもの（テストの場所の位置）: 床の上に焚き火、ブレイズバーナー、抵抗型発熱器。 */
    private static final BlockPos CAMPFIRE_ON_SHIP = new BlockPos(2, 2, 1);
    private static final BlockPos BURNER_ON_SHIP = new BlockPos(3, 2, 3);
    private static final BlockPos HEATER_ON_SHIP = new BlockPos(1, 2, 3);
    /** 機体に載せる風力発電機（Mekanism Generators、テストの場所の位置）。 */
    private static final BlockPos WIND_GENERATOR_ON_SHIP = new BlockPos(2, 2, 2);

    /**
     * Sable が機体の位置を半ブロックまで持てる座標の大きさ（2^23 = 8,388,608）。32 ビットの浮動小数はこれを超えると 1 刻みの値しか
     * 持てず、機体の位置が 1 ブロック単位に丸まる（毎朝レビュー F-057、Sable 側の精度の限界）。
     */
    private static final double SABLE_PRECISE_LIMIT = 8_388_608.0;
    /** テストの場所から機体や領域がはみ出す分の余裕（ブロック）。 */
    private static final double SABLE_PRECISION_MARGIN = 16.0;
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    private SableZoneGameTests() {
    }

    /**
     * テストの場所の x か z が、Sable が半ブロックを表せない遠さか（その座標では Sable を使うテストの判定を
     * 緩める）。GameTest はテストを並べる場所を起動のたびに ±1500 万ブロックのどこかに選ぶので、よく当たる。その座標では機体の
     * 細かい位置や物理を確かめようがないので、機体の位置に頼る判定は飛ばし、組めた・置けた・押したことだけを確かめる。
     * {@code runGameTestServer} では {@code GameTestServerOriginMixin} が場所を原点に固定するので、ここで飛ばすのは開発クライアントの
     * {@code /test} を遠い場所で流したときなどだけ。固定が効いていないと毎回の実行で弱くなるので、飛ばすときは警告を出す。
     */
    static boolean beyondSablePrecision(GameTestHelper helper, String test) {
        AABB bounds = helper.getBounds();
        double far = Math.max(Math.max(Math.abs(bounds.minX), Math.abs(bounds.maxX)),
                Math.max(Math.abs(bounds.minZ), Math.abs(bounds.maxZ)));
        boolean beyond = far + SABLE_PRECISION_MARGIN >= SABLE_PRECISE_LIMIT;
        if (beyond) {
            LOGGER.warn("[GameTest] {}: the test area {} is beyond Sable's precision, so the checks that rely on the ship's"
                    + " exact position are skipped", test, bounds);
        }
        return beyond;
    }

    /**
     * 3×3 の石の機体を 30 度回し、真上から演算子: ベクトルレイキャストで狙った点（機体の座標）に加熱領域を置く。領域は世界の座標へ
     * 写され、機体の見た目の床を覆い、床の上の生き物を燃やし、狙った機体を（加重領域と同じ呼び出しで）押せる。
     */
    @GameTest(template = TEMPLATE, batch = "psitweaks_zone_sable_projection", timeoutTicks = 100)
    public static void zoneAimedAtShipIsPlacedWhereTheShipIsSeen(GameTestHelper helper) {
        if (!ModList.get().isLoaded("sable")) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        boolean coarse = beyondSablePrecision(helper, "zoneAimedAtShipIsPlacedWhereTheShipIsSeen");
        Object ship;
        Object sable;
        try {
            sable = Class.forName("dev.ryanhcode.sable.Sable").getField("HELPER").get(null);
            ship = assembleTurnedPlatform(helper, level, 30.0);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not assemble a Sable sub-level for the test", e);
        }
        ServerPlayer caster = GameTestPlayers.inLevel(helper, "zone_sable_caster", new Vec3(0.5, 1.0, 0.5));
        Husk[] husk = new Husk[1];
        SpellGramZone[] zone = new SpellGramZone[1];

        helper.runAtTickTime(10, () -> {
            try {
                Vector3d shipCenter = (Vector3d) call(call(ship, "logicalPose"), "position");
                Vec3 from = new Vec3(shipCenter.x, shipCenter.y + 3.0, shipCenter.z);
                BlockHitResult hit = PieceOperatorVectorRaycast.raycast(caster, new Vector3(from.x, from.y, from.z),
                        new Vector3(0, -1, 0), 32.0);
                helper.assertTrue(hit.getType() == HitResult.Type.BLOCK, "The raycast must hit the ship");
                BlockPos plotHit = hit.getBlockPos().immutable();
                Vec3 seenHit = project(sable, level, Vec3.atCenterOf(plotHit));
                helper.assertTrue(seenHit.distanceTo(Vec3.atCenterOf(plotHit)) > 1000.0,
                        "Precondition: the raycast returns the ship's own (plot) coordinates, got " + plotHit);

                husk[0] = helper.spawnWithNoFreeWill(EntityType.HUSK, helper.relativeVec(seenHit.add(0.0, 0.6, 0.0)));
                castHeat(caster, plotHit);
                for (SpellGramObject object : SpellGramIndex.ofCaster(level, caster.getUUID())) {
                    if (object instanceof SpellGramZone found) {
                        zone[0] = found;
                    }
                }
                helper.assertTrue(zone[0] != null, "The Heat Zone must be placed");
                if (coarse) {
                    return;
                }
                Vec3 zoneCenter = Vec3.atCenterOf(zone[0].getArea().center());
                helper.assertTrue(zoneCenter.distanceTo(seenHit) < 1.0,
                        "The zone must be centered where the ship is seen " + seenHit + ", got " + zoneCenter);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        Vec3 floor = project(sable, level, Vec3.atCenterOf(plotHit.offset(dx, 0, dz)));
                        helper.assertTrue(zone[0].getArea().contains(BlockPos.containing(floor)),
                                "The zone must cover the ship's floor where it is seen (" + dx + ", " + dz + ")");
                    }
                }
            } catch (ReflectiveOperationException | SpellRuntimeException e) {
                throw new RuntimeException(e);
            }
        });

        helper.runAtTickTime(12, () -> {
            if (coarse) {
                return;
            }
            helper.assertTrue(zone[0].entitiesInside().contains(husk[0]),
                    "The husk standing on the ship must be inside the zone");
            int pushed = SablePhysicsCompat.accelerateSubLevels(level, zone[0].getOutline(), new Vec3(0.0, 1.0, 0.0),
                    0.001, zone[0]::isInsideAndActive);
            helper.assertTrue(pushed == 1, "The Gravity Zone's push must find the aimed ship, pushed " + pushed);
        });

        helper.runAtTickTime(25, () -> {
            boolean burning = husk[0].getRemainingFireTicks() > 0;
            SpellGramIndex.ofCaster(level, caster.getUUID()).forEach(SpellGramObject::discard);
            GameTestPlayers.remove(helper, caster);
            helper.assertTrue(coarse || burning, "The Heat Zone aimed at the ship must burn the husk standing on it");
            helper.succeed();
        });
    }

    /**
     * 加重領域が機体の一部にだけかかると、入っている部分の割合だけ押し、入っている側を押して傾ける（機体の外箱を
     * 粗い格子で調べる）。3×3 の床の東半分だけを上へ押すと、床が回り始める。
     */
    @GameTest(template = TEMPLATE, batch = "psitweaks_zone_sable_tilt", timeoutTicks = 80)
    public static void partialGravityTiltsTheShip(GameTestHelper helper) {
        if (!ModList.get().isLoaded("sable")) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        boolean coarse = beyondSablePrecision(helper, "partialGravityTiltsTheShip");
        Object ship;
        try {
            ship = assembleTurnedPlatform(helper, level, 0.0);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not assemble a Sable sub-level for the test", e);
        }
        // 加重領域と同じく毎 tick 押し続け、押している間に向きが一番大きく変わった角度で確かめる（1 回の力積だと、床に接した
        // 機体の回り方がゆらぐ）。床に置いた機体は反対側が支点になるので、床から浮く強さで押す。
        org.joml.Quaterniond[] start = new org.joml.Quaterniond[1];
        int[] pushed = new int[1];
        double[] turned = new double[1];
        for (int tick = 10; tick < 22; tick++) {
            int now = tick;
            helper.runAtTickTime(tick, () -> {
                try {
                    Object pose = call(ship, "logicalPose");
                    org.joml.Quaterniond orientation = new org.joml.Quaterniond((org.joml.Quaterniondc) call(pose, "orientation"));
                    if (now == 10) {
                        start[0] = orientation;
                    } else {
                        double angle = start[0].difference(orientation, new org.joml.Quaterniond()).angle();
                        turned[0] = Math.max(turned[0], Math.min(angle, 2.0 * Math.PI - angle));
                    }
                    Vector3d center = (Vector3d) call(pose, "position");
                    AABB box = new AABB(center.x - 4.0, center.y - 3.0, center.z - 4.0, center.x + 4.0, center.y + 3.0,
                            center.z + 4.0);
                    // 東側（中心より x が大きいところ）だけを上へ押す。
                    pushed[0] += SablePhysicsCompat.accelerateSubLevels(level, box,
                            pos -> pos.getX() + 0.5 > center.x ? new Vec3(0.0, 3.0, 0.0) : null);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        helper.runAtTickTime(23, () -> {
            helper.assertTrue(pushed[0] > 0, "The half-covered ship must be pushed");
            // 遠い座標では機体の中心が 0.5 ずれて「東半分」の分け方が変わり、物理も粗くなるので、押したことだけを確かめる。
            helper.assertTrue(coarse || turned[0] > 0.02, "Pushing only one side must tilt the ship, turned at most " + turned[0] + " rad");
            helper.succeed();
        });
    }

    /**
     * 世界に置いた加熱領域が、範囲に重なった機体（30 度回した 3×3 の石の床）の機械にも効く（範囲を機体の座標へ
     * 写して見る）: 床の上のブレイズバーナー（Create があれば）が「加熱」になり、抵抗型発熱器（Mekanism があれば）が温まる。
     * どちらもなければ飛ばす。
     */
    @GameTest(template = TEMPLATE, batch = "psitweaks_zone_sable_ship_machines", timeoutTicks = 120)
    public static void worldHeatZoneReachesMachinesOnShips(GameTestHelper helper) {
        Optional<Block> burner = block("create:blaze_burner");
        Optional<Block> heater = block("mekanism:resistive_heater");
        boolean withBurner = CreateCompat.isCreateLoaded() && burner.isPresent();
        boolean withHeater = MekanismCompat.isMekanismLoaded() && heater.isPresent();
        if (!ModList.get().isLoaded("sable") || (!withBurner && !withHeater)) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        boolean coarse = beyondSablePrecision(helper, "worldHeatZoneReachesMachinesOnShips");
        Map<BlockPos, BlockState> extra = new HashMap<>();
        if (withBurner) {
            extra.put(BURNER_ON_SHIP, withProperty(burner.get().defaultBlockState(), "blaze", "smouldering"));
        }
        if (withHeater) {
            extra.put(HEATER_ON_SHIP, heater.get().defaultBlockState());
        }
        Object ship;
        BlockPos plotAnchor;
        try {
            ship = assembleTurnedPlatform(helper, level, 30.0, extra);
            plotAnchor = plotAnchorOf(ship);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not assemble a Sable sub-level for the test", e);
        }
        BlockPos burnerPlot = onPlot(plotAnchor, BURNER_ON_SHIP);
        BlockPos heaterPlot = onPlot(plotAnchor, HEATER_ON_SHIP);
        ServerPlayer caster = GameTestPlayers.inLevel(helper, "zone_sable_machines_caster", new Vec3(0.5, 1.0, 0.5));
        double[] heaterBefore = new double[1];

        helper.runAtTickTime(10, () -> {
            try {
                if (withBurner) {
                    helper.assertTrue(burner.get() == level.getBlockState(burnerPlot).getBlock(),
                            "Precondition: the Blaze Burner must be on the ship at " + burnerPlot);
                }
                if (withHeater) {
                    heaterBefore[0] = MekanismGameplayCompat.temperatureAt(level, heaterPlot);
                    helper.assertTrue(!Double.isNaN(heaterBefore[0]), "Precondition: the heater must be on the ship");
                }
                // 熱の総量でブレイズバーナー 1 台（200 J/t）を払えるよう、干渉力 4（速さ 2）・一辺 9・威力 10（コスト 374 → 約 898 J/t）。
                caster.getAttribute(com.moratan251.psitweaks.common.attributes.PsitweaksAttributes.SPELL_DAMAGE_FACTOR).setBaseValue(4.0D);
                castOverShip(caster, ship, heatPiece(), 10.0, 9.0);
            } catch (ReflectiveOperationException | SpellRuntimeException e) {
                throw new RuntimeException(e);
            }
        });

        helper.runAtTickTime(60, () -> {
            String burnerLevel = withBurner ? propertyValue(level.getBlockState(burnerPlot), "blaze") : "kindled";
            double heaterAfter = withHeater ? MekanismGameplayCompat.temperatureAt(level, heaterPlot) : Double.NaN;
            boolean placed = !SpellGramIndex.ofCaster(level, caster.getUUID()).isEmpty();
            SpellGramIndex.ofCaster(level, caster.getUUID()).forEach(SpellGramObject::discard);
            GameTestPlayers.remove(helper, caster);
            helper.assertTrue(placed, "The Heat Zone must be placed over the ship");
            if (coarse) {
                helper.succeed();
                return;
            }
            helper.assertTrue("kindled".equals(burnerLevel),
                    "The Heat Zone must kindle the Blaze Burner on the ship, was " + burnerLevel);
            if (withHeater) {
                helper.assertTrue(heaterAfter > heaterBefore[0] + 5.0, "The Heat Zone must heat the Resistive Heater on"
                        + " the ship, " + heaterBefore[0] + " K -> " + heaterAfter + " K");
            }
            helper.succeed();
        });
    }

    /**
     * 世界に置いた乱流領域が、範囲に重なった機体（30 度回した 3×3 の石の床）の上の風力発電機にも風を渡す。
     * 発電機が受け取る風量（WU）が 0 より大きく、発電の倍率に 1 WU ごとの上乗せが入る。Sable か Mekanism Generators がなければ飛ばす。
     */
    @GameTest(template = TEMPLATE, batch = "psitweaks_zone_sable_ship_wind", timeoutTicks = 140)
    public static void worldTurbulenceZoneRunsWindGeneratorsOnShips(GameTestHelper helper) {
        Optional<Block> windGenerator = block("mekanismgenerators:wind_generator");
        if (!ModList.get().isLoaded("sable") || !MekanismCompat.isGeneratorsLoaded() || windGenerator.isEmpty()) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        boolean coarse = beyondSablePrecision(helper, "worldTurbulenceZoneRunsWindGeneratorsOnShips");
        Object ship;
        BlockPos plotAnchor;
        try {
            ship = assembleTurnedPlatform(helper, level, 30.0, Map.of(WIND_GENERATOR_ON_SHIP, windGenerator.get().defaultBlockState()));
            plotAnchor = plotAnchorOf(ship);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not assemble a Sable sub-level for the test", e);
        }
        BlockPos generatorPlot = onPlot(plotAnchor, WIND_GENERATOR_ON_SHIP);
        ServerPlayer caster = GameTestPlayers.inLevel(helper, "zone_sable_wind_caster", new Vec3(0.5, 1.0, 0.5));

        helper.runAtTickTime(10, () -> {
            try {
                helper.assertTrue(MekanismGameplayCompat.isWindGenerator(level.getBlockEntity(generatorPlot)),
                        "Precondition: the Wind Generator must be on the ship at " + generatorPlot);
                // 一辺 7・威力 10・事象干渉力 1: 風量 49 × 10 ÷ 240 ≈ 2.0 WU を、範囲の中の発電機 1 台が
                // 全部受け取る。
                castOverShip(caster, ship, turbulencePiece(), 10.0);
            } catch (ReflectiveOperationException | SpellRuntimeException e) {
                throw new RuntimeException(e);
            }
        });

        // 乱流領域は数 tick ごとに発電機の風量を決め直し、風力発電機は 20 tick ごとに発電の倍率を決め直す。
        helper.runAtTickTime(90, () -> {
            double units = EntityTurbulenceZone.windUnitsAt(level, generatorPlot);
            double multiplier = MekanismGameplayCompat.windMultiplierOf(level.getBlockEntity(generatorPlot));
            boolean placed = !SpellGramIndex.ofCaster(level, caster.getUUID()).isEmpty();
            SpellGramIndex.ofCaster(level, caster.getUUID()).forEach(SpellGramObject::discard);
            GameTestPlayers.remove(helper, caster);
            helper.assertTrue(placed, "The Turbulence Zone must be placed over the ship");
            if (coarse) {
                helper.succeed();
                return;
            }
            double added = units * EntityTurbulenceZone.WIND_JOULES_PER_WU / MekanismGameplayCompat.windGenerationMinimum();
            String state = "WU " + units + ", multiplier " + multiplier + ", added at least " + added;
            helper.assertTrue(units > 0.0, "The Wind Generator on the ship must get wind from the Turbulence Zone: " + state);
            helper.assertTrue(multiplier >= added - 1.0E-6,
                    "The Wind Generator's output must include the zone's wind: " + state);
            helper.succeed();
        });
    }

    /**
     * 世界に置いた湿潤領域が、範囲に重なった機体（30 度回した 3×3 の石の床）のブロックにも効く（ブロックを 1 段ずつ見る走査も
     * 機体の座標へ写した範囲で回る）: 床の上の火のついた焚き火が消える。氷は機体が床に当たると割れることがあるので使わない。
     */
    @GameTest(template = TEMPLATE, batch = "psitweaks_zone_sable_ship_blocks", timeoutTicks = 120)
    public static void worldSoakZoneReachesBlocksOnShips(GameTestHelper helper) {
        if (!ModList.get().isLoaded("sable")) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        boolean coarse = beyondSablePrecision(helper, "worldSoakZoneReachesBlocksOnShips");
        Object ship;
        BlockPos plotAnchor;
        try {
            ship = assembleTurnedPlatform(helper, level, 30.0,
                    Map.of(CAMPFIRE_ON_SHIP, Blocks.CAMPFIRE.defaultBlockState()));
            plotAnchor = plotAnchorOf(ship);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not assemble a Sable sub-level for the test", e);
        }
        BlockPos campfirePlot = onPlot(plotAnchor, CAMPFIRE_ON_SHIP);
        ServerPlayer caster = GameTestPlayers.inLevel(helper, "zone_sable_blocks_caster", new Vec3(0.5, 1.0, 0.5));

        helper.runAtTickTime(10, () -> {
            try {
                helper.assertTrue(CampfireBlock.isLitCampfire(level.getBlockState(campfirePlot)),
                        "Precondition: the lit campfire must be on the ship at " + campfirePlot);
                castOverShip(caster, ship, soakPiece(), 1.0);
            } catch (ReflectiveOperationException | SpellRuntimeException e) {
                throw new RuntimeException(e);
            }
        });

        helper.runAtTickTime(40, () -> {
            BlockState campfire = level.getBlockState(campfirePlot);
            boolean placed = !SpellGramIndex.ofCaster(level, caster.getUUID()).isEmpty();
            SpellGramIndex.ofCaster(level, caster.getUUID()).forEach(SpellGramObject::discard);
            GameTestPlayers.remove(helper, caster);
            helper.assertTrue(placed, "The Soak Zone must be placed over the ship");
            helper.assertTrue(coarse || campfire.is(Blocks.CAMPFIRE) && !CampfireBlock.isLitCampfire(campfire),
                    "The Soak Zone must put out the campfire on the ship, got " + campfire);
            helper.succeed();
        });
    }

    /**
     * 機体の床の少し上に置いたマイクロブラックホールも、横にいるハスクを中心へ引き寄せる。穴の真下の地面を探す線が機体に当たると、
     * 当たった位置は機体の座標（世界とは高さもずれる）で返る。世界の座標に直さないと穴のずっと上を狙い、生物はゆっくり浮くだけになる。
     * 1 ブロックの機体を区画の角に組み、その 1.5 ブロック上に半径 16 の穴を置く。ほかのテストの生物を引き寄せないように 1 つだけの
     * バッチで流す。
     */
    @GameTest(template = TEMPLATE, batch = "psitweaks_black_hole_sable", skyAccess = true, timeoutTicks = 100)
    public static void microBlackHoleAboveShipPullsCreaturesToItsCentre(GameTestHelper helper) {
        if (!ModList.get().isLoaded("sable")) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        boolean coarse = beyondSablePrecision(helper, "microBlackHoleAboveShipPullsCreaturesToItsCentre");
        try {
            assembleTurnedFloor(helper, level, new BlockPos(1, 1, 1), new BlockPos(1, 1, 1), 0.0, Map.of());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not assemble a Sable sub-level for the test", e);
        }
        ServerPlayer caster = GameTestPlayers.inLevel(helper, "black_hole_sable_caster", new Vec3(0.5, 1.0, 4.5));
        Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(4.5, 1.0, 4.5));
        Vec3 center = helper.absoluteVec(new Vec3(1.5, 3.5, 1.5));
        EntityMicroBlackHole well = new EntityMicroBlackHole(level, center, 16.0F);
        well.configure(caster, AttackRules.Options.DEFAULT, 1.0F, 0xFFFFFF);
        double[] closest = {Double.MAX_VALUE};
        helper.runAtTickTime(5, () -> level.addFreshEntity(well));
        helper.onEachTick(() -> {
            Vec3 body = husk.getBoundingBox().getCenter();
            closest[0] = Math.min(closest[0], Math.hypot(body.x - center.x, body.z - center.z));
        });
        helper.runAtTickTime(50, () -> {
            well.discard();
            husk.discard();
            GameTestPlayers.remove(helper, caster);
            helper.assertTrue(coarse || closest[0] <= 2.5, "A black hole just above a ship must pull the husk beside it to its"
                    + " centre, it came " + closest[0] + " blocks (horizontally) from the centre at best");
            helper.succeed();
        });
    }

    /** 機体用の空間の中心のブロック（組むとき、床の角（テストの場所の (1, 1, 1)）が向きを変えずにここへ移る）。 */
    private static BlockPos plotAnchorOf(Object ship) throws ReflectiveOperationException {
        return ((BlockPos) call(call(ship, "getPlot"), "getCenterBlock")).immutable();
    }

    /** テストの場所の位置 {@code relative} に置いて組んだブロックの、機体用の空間での位置。 */
    private static BlockPos onPlot(BlockPos plotAnchor, BlockPos relative) {
        return plotAnchor.offset(relative.subtract(new BlockPos(1, 1, 1)));
    }

    /** 世界の座標で、機体の今見えている場所を覆う一辺 7 の領域を {@code piece} で置く（威力の入力があれば {@code power}）。 */
    private static void castOverShip(ServerPlayer caster, Object ship, PieceTrickZoneBase<?> template, double power)
            throws ReflectiveOperationException, SpellRuntimeException {
        castOverShip(caster, ship, template, power, 7.0);
    }

    private static void castOverShip(ServerPlayer caster, Object ship, PieceTrickZoneBase<?> template, double power, double size)
            throws ReflectiveOperationException, SpellRuntimeException {
        Vector3d shipCenter = (Vector3d) call(call(ship, "logicalPose"), "position");
        castZone(caster, template, BlockPos.containing(shipCenter.x, shipCenter.y, shipCenter.z), size, power);
    }

    /** テストの場所の (1..3, 1, 1..3) に石を並べて機体に組み、床の中心を回転の中心にして {@code yawDegrees} 度回す。 */
    private static Object assembleTurnedPlatform(GameTestHelper helper, ServerLevel level, double yawDegrees)
            throws ReflectiveOperationException {
        return assembleTurnedPlatform(helper, level, yawDegrees, Map.of());
    }

    /**
     * 石の床（テストの場所の (1..3, 1, 1..3)）に、{@code extra}（テストの場所の位置 → ブロック。床の上 y = 2 か、床の置き換え）を
     * 足して機体に組み、床の中心を回転の中心にして {@code yawDegrees} 度回す。
     */
    private static Object assembleTurnedPlatform(GameTestHelper helper, ServerLevel level, double yawDegrees,
                                                 Map<BlockPos, BlockState> extra) throws ReflectiveOperationException {
        return assembleTurnedFloor(helper, level, new BlockPos(1, 1, 1), new BlockPos(3, 1, 3), yawDegrees, extra);
    }

    /**
     * テストの場所の {@code from}..{@code to}（同じ高さ）に石の床を並べ、{@code extra} を足して機体に組み、床の中心を回転の中心にして
     * {@code yawDegrees} 度回す。
     */
    private static Object assembleTurnedFloor(GameTestHelper helper, ServerLevel level, BlockPos from, BlockPos to,
                                              double yawDegrees, Map<BlockPos, BlockState> extra)
            throws ReflectiveOperationException {
        BlockPos min = helper.absolutePos(from);
        BlockPos floorMax = helper.absolutePos(to);
        List<BlockPos> blocks = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(min, floorMax)) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
            blocks.add(pos.immutable());
        }
        int maxY = floorMax.getY();
        for (Map.Entry<BlockPos, BlockState> entry : extra.entrySet()) {
            BlockPos pos = helper.absolutePos(entry.getKey());
            level.setBlock(pos, entry.getValue(), 3);
            if (!blocks.contains(pos)) {
                blocks.add(pos);
            }
            maxY = Math.max(maxY, pos.getY());
        }
        Class<?> boxClass = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3i");
        Object bounds = boxClass.getConstructor(int.class, int.class, int.class, int.class, int.class, int.class)
                .newInstance(min.getX(), min.getY(), min.getZ(), floorMax.getX(), maxY, floorMax.getZ());
        Object ship = Class.forName("dev.ryanhcode.sable.api.SubLevelAssemblyHelper")
                .getMethod("assembleBlocks", ServerLevel.class, BlockPos.class, Iterable.class,
                        Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3ic"))
                .invoke(null, level, min, blocks, bounds);
        // SubLevelContainer の getMethod は専用サーバーにないクライアントの型を読み込むので、物理は SubLevelPhysicsSystem から取る。
        Object physics = Class.forName("dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem")
                .getMethod("get", Level.class).invoke(null, level);
        Object pipeline = call(physics, "getPipeline");
        for (Method method : pipeline.getClass().getMethods()) {
            if (method.getName().equals("teleport") && method.getParameterCount() == 3) {
                method.invoke(pipeline, ship, new Vector3d((min.getX() + floorMax.getX() + 1) * 0.5, min.getY() + 0.5,
                                (min.getZ() + floorMax.getZ() + 1) * 0.5),
                        new Quaterniond().rotateY(Math.toRadians(yawDegrees)));
                return ship;
            }
        }
        throw new NoSuchMethodException("PhysicsPipeline.teleport");
    }

    private static void castHeat(ServerPlayer caster, BlockPos center) throws SpellRuntimeException {
        castZone(caster, heatPiece(), center, SIZE, 5.0);
    }

    /** 入力を castZone の値に差し替えた作動式: 加熱領域。 */
    private static PieceTrickZoneBase<?> heatPiece() {
        return new PieceTrickHeatZone(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return zoneInput(param);
            }
        };
    }

    /** 入力を castZone の値に差し替えた作動式: 湿潤領域。 */
    private static PieceTrickZoneBase<?> turbulencePiece() {
        return new com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickTurbulenceZone(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return zoneInput(param);
            }
        };
    }

    private static PieceTrickZoneBase<?> soakPiece() {
        return new PieceTrickSoakZone(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return zoneInput(param);
            }
        };
    }

    /**
     * {@code template} と同じ種類の領域を、{@code center} を中心にした一辺 {@code size}（演算子: 直方体領域の Number モードと
     * 同じ行列）で置く。威力の入力があれば {@code power}。
     */
    private static void castZone(ServerPlayer caster, PieceTrickZoneBase<?> template, BlockPos center, double size,
                                 double power) throws SpellRuntimeException {
        ZONE_INPUT.set(new Object[]{center, size, power});
        try {
            template.execute(new SpellContext().setPlayer(caster));
        } finally {
            ZONE_INPUT.remove();
        }
    }

    /** castZone の入力（中心、サイズ、威力）。作動式の入力を差し替えるため、置いている間だけ持つ。 */
    private static final ThreadLocal<Object[]> ZONE_INPUT = new ThreadLocal<>();

    /** 作動式の入力の値（castZone から使う）。 */
    static Object zoneInput(SpellParam<?> param) {
        Object[] input = ZONE_INPUT.get();
        BlockPos center = (BlockPos) input[0];
        double size = (Double) input[1];
        if (param.name.equals(PsitweaksSpellParams.MATRIX)) {
            double low = -Math.floor((size - 1) / 2.0) - 0.5;
            return new MatrixValue(4, 4, new double[]{
                    size, 0, 0, center.getX() + low,
                    0, size, 0, center.getY() + low,
                    0, 0, size, center.getZ() + low,
                    0, 0, 0, 1});
        }
        if (param.name.equals(PsitweaksSpellParams.SIZE)) {
            return size;
        }
        return param.name.equals(SpellParam.GENERIC_NAME_POWER) ? input[2] : null;
    }

    private static Vec3 project(Object sable, Level level, Vec3 position) throws ReflectiveOperationException {
        return (Vec3) sable.getClass().getMethod("projectOutOfSubLevel", Level.class, Position.class)
                .invoke(sable, level, position);
    }

    private static Optional<Block> block(String id) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id));
    }

    private static BlockState withProperty(BlockState state, String name, String value) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        return property == null ? state : withValue(state, property, value);
    }

    private static <T extends Comparable<T>> BlockState withValue(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

    private static String propertyValue(BlockState state, String name) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        return property == null ? "(none)" : valueName(state, property);
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }
}
