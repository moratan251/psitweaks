package com.moratan251.psitweaks.common.gametest;

import vazkii.psi.api.spell.wrapper.EntityListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.StringListWrapper;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorDisplayNameList;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorDisplayName;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import com.moratan251.psitweaks.common.entities.EntityPhononMaserBeam;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import com.moratan251.psitweaks.common.spells.SpellErrorWithArgs;
import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attachments.PsitweaksAttachments;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.entities.EntityAquaCutterProjectile;
import com.moratan251.psitweaks.common.entities.EntityDryIceProjectile;
import com.moratan251.psitweaks.common.entities.EntityMeteorLineBeam;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramAim;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex;
import com.moratan251.psitweaks.common.entities.SpellGram.marker.EntityMeteorLineNight;
import com.moratan251.psitweaks.common.entities.SpellGram.EntityParadeCore;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIntegrity;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramLimits;
import com.moratan251.psitweaks.common.entities.SpellGram.SpellGramObject;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.EntityInterferenceZone;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.SpellGramZone;
import com.moratan251.psitweaks.common.entities.SpellGram.zone.ZoneArea;
import com.moratan251.psitweaks.common.entities.combat.EntityChainLightning;
import com.moratan251.psitweaks.common.entities.combat.EntityDancingBlade;
import com.moratan251.psitweaks.common.entities.combat.EntityMicroBlackHole;
import com.moratan251.psitweaks.common.entities.combat.EntityGroundShockwave;
import com.moratan251.psitweaks.common.entities.combat.EntityAirBullet;
import com.moratan251.psitweaks.common.entities.combat.EntityParadeDecoy;
import com.moratan251.psitweaks.common.entities.combat.EntityPseudoMeteor;
import com.moratan251.psitweaks.common.handler.AquaCutterProjectileHandler;
import com.moratan251.psitweaks.common.handler.BowSpellProjectileHandler;
import com.moratan251.psitweaks.common.items.BladePouches;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.menu.BladePouchMenu;
import com.moratan251.psitweaks.common.registries.PsitweaksDamageTypes;
import com.moratan251.psitweaks.common.spells.PsitweaksSpellParams;
import com.moratan251.psitweaks.common.spells.RequiredItemPiece;
import com.moratan251.psitweaks.common.spells.SpellWarning;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.combat.BarrierShield;
import com.moratan251.psitweaks.common.spells.combat.BarrierShields;
import com.moratan251.psitweaks.common.spells.combat.CocytusFreezes;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import com.moratan251.psitweaks.common.spells.combat.CombatStatuses;
import com.moratan251.psitweaks.common.spells.combat.MeteorLineTuning;
import com.moratan251.psitweaks.common.spells.combat.Parades;
import com.moratan251.psitweaks.common.spells.combat.SwordStrikes;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorBarrierAmount;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickActiveAirMine;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickBarrier;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickBurst;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickChainLightning;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickCocytus;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickDancingBlades;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickExtendSpellGram;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickRecallSpellGram;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickGramDemolition;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickMicroBlackHole;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickAirBullet;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickMeteorLine;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickMineGenesis;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickMolecularDivider;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickParade;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickPseudoMeteor;
import com.moratan251.psitweaks.mixin.DragonStrafePlayerPhaseAccessor;
import com.moratan251.psitweaks.mixin.WitherBossAccessor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.cad.ICADComponent;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.CompiledSpell;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.ISpellImmune;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.common.item.base.ModItems;
import vazkii.psi.common.lib.LibResources;
import vazkii.psi.common.spell.operator.entity.PieceOperatorEntityLook;
import vazkii.psi.common.spell.operator.entity.PieceOperatorEntityPosition;
import vazkii.psi.common.spell.operator.entity.PieceOperatorFocusedEntity;

/**
 * Trick: Barrier's shield and the combat tricks of 1.0.0: who they hit, how much, when, and what they cost.
 * The tests that spawn hostile mobs run in their own batches so seeking spells never reach another test's mobs.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CombatSpellGameTests {
    private static final String TEMPLATE = "connector_empty";
    private static final String BATCH = "psitweaks_combat";
    /**
     * A placed Micro Black Hole pulls and crushes within 16 blocks or more, beyond the space between test structures, so each
     * test that places one runs in a batch of its own.
     */
    private static final String BLACK_HOLE_BATCH = "psitweaks_combat_black_hole";
    private static final String TARGET = SpellParam.GENERIC_NAME_TARGET;
    private static final String POWER = SpellParam.GENERIC_NAME_POWER;
    private static final String TIME = SpellParam.GENERIC_NAME_TIME;
    private static final String POSITION = SpellParam.GENERIC_NAME_POSITION;
    private static final String DIRECTION = SpellParam.GENERIC_NAME_DIRECTION;
    private static final String RADIUS = SpellParam.GENERIC_NAME_RADIUS;
    private static final String NUMBER = SpellParam.GENERIC_NAME_NUMBER;
    private static final float EPSILON = 1.0E-3F;
    /** Health of the creatures {@link #tough} prepares. */
    private static final float TOUGH_HEALTH = 200.0F;
    /** The damage of the shots {@link #shootTheDragonsHead} fires. */
    private static final float DRAGON_SHOT_DAMAGE = 14.0F;

    private interface CompileAction {
        void run() throws SpellCompilationException;
    }

    private interface CastAction {
        void run() throws SpellRuntimeException;
    }

    private static FakePlayer caster(GameTestHelper helper, BlockPos relative, String name) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(relative)));
        return player;
    }

    /** A goal-less husk without armour, so damage arrives exactly; frozen in place unless {@code physics}. */
    private static Husk husk(GameTestHelper helper, Vec3 relative, boolean physics) {
        Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, relative);
        husk.getAttribute(Attributes.ARMOR).setBaseValue(0.0);
        husk.setNoAi(!physics);
        return husk;
    }

    private static Husk husk(GameTestHelper helper, BlockPos relative, boolean physics) {
        return husk(helper, Vec3.atBottomCenterOf(relative), physics);
    }

    /**
     * Walls the 5x5x4 test space in barriers with a barrier ceiling, as Minecraft 1.21 does around every test structure.
     * Minecraft 1.20.1 leaves the space open, so a creature swung about would leave it.
     */
    private static void wallIn(GameTestHelper helper) {
        for (int y = 0; y <= 4; y++) {
            for (int x = -1; x <= 5; x++) {
                for (int z = -1; z <= 5; z++) {
                    boolean wall = x == -1 || x == 5 || z == -1 || z == 5;
                    if (wall || y == 4) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.BARRIER);
                    }
                }
            }
        }
    }

    /** Gives {@code entity} {@link #TOUGH_HEALTH} health, so the heavy-hitting tricks do not kill it outright. */
    private static <T extends LivingEntity> T tough(T entity) {
        entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(TOUGH_HEALTH);
        entity.setHealth(TOUGH_HEALTH);
        return entity;
    }

    private static Vector3 vector(Vec3 vec) {
        return new Vector3(vec.x, vec.y, vec.z);
    }

    private static boolean near(double actual, double expected) {
        return Math.abs(actual - expected) < EPSILON;
    }

    /**
     * What Burst at Power 1 (36 + 30) deals to the creature: 25% more while it is wet, which the test world's rain also
     * makes it.
     */
    private static float burstDamage(LivingEntity target) {
        return target.isInWaterOrRain() ? 66.0F * 1.25F : 66.0F;
    }

    /** The caster's eyes, as Psi's Operator: Entity Position gives them: Chain Lightning's Position input. */
    private static Vector3 eyes(Player caster) {
        return vector(caster.getEyePosition());
    }

    /** The direction from the caster's eyes to the centre of {@code target}, for Chain Lightning's Direction input. */
    private static Vector3 toward(Player caster, Entity target) {
        return vector(CombatSpellHelper.center(target).subtract(caster.getEyePosition()));
    }

    /** How many of the creatures lost {@code damage} health from {@link #TOUGH_HEALTH}. */
    private static long tookDamage(List<? extends LivingEntity> creatures, float damage) {
        return creatures.stream().filter(creature -> near(TOUGH_HEALTH - creature.getHealth(), damage)).count();
    }

    /** Turns the caster to look straight up, where no creature stands. */
    private static void lookUp(Player caster) {
        caster.setXRot(-90.0F);
    }

    private static float shield(LivingEntity entity) {
        BarrierShield shield = PsitweaksAttachments.getExistingDataOrNull(entity, PsitweaksAttachments.BARRIER_SHIELD);
        return shield == null ? 0.0F : shield.amount();
    }

    private static int[] stats(SpellPiece piece) throws SpellCompilationException {
        var metadata = new SpellMetadata();
        piece.addToMetadata(metadata);
        return new int[]{metadata.getStat(EnumSpellStat.POTENCY), metadata.getStat(EnumSpellStat.COST)};
    }

    /** The error key compiling fails with, or null when it compiles. */
    private static String compileError(CompileAction action) {
        try {
            action.run();
            return null;
        } catch (SpellCompilationException failure) {
            return failure.getMessage();
        }
    }

    /** The error key casting fails with, or null when it succeeds. */
    private static String castError(CastAction action) {
        SpellRuntimeException failure = castFailure(action);
        return failure == null ? null : failure.getMessage();
    }

    /** The error casting fails with, or null when it succeeds. */
    private static SpellRuntimeException castFailure(CastAction action) {
        try {
            action.run();
            return null;
        } catch (SpellRuntimeException failure) {
            return failure;
        }
    }

    /** Whether the error is the given required-item error and names the Blade Pouch. */
    private static boolean namesBladePouch(SpellRuntimeException failure, String key) {
        return failure instanceof SpellErrorWithArgs withArgs && key.equals(failure.getMessage()) && withArgs.args().length == 1
                && PsitweaksItems.BLADE_POUCH.get().getDescription().equals(withArgs.args()[0]);
    }

    @SuppressWarnings("unchecked")
    private static <T> T evaluation(Map<String, ?> values, SpellParam<?> param) {
        Object value = values.get(param.name);
        return (T) (value instanceof Number number ? Double.valueOf(number.doubleValue()) : value);
    }

    // Pieces whose parameters read fixed values, both when cast and when compiled.

    private static PieceTrickBarrier barrier(Map<String, ?> values) {
        return new PieceTrickBarrier(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceSelectorBarrierAmount barrierAmount(Entity target) {
        return new PieceSelectorBarrierAmount(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return target; }
        };
    }

    private static PieceTrickChainLightning chainLightning(Map<String, ?> values) {
        return new PieceTrickChainLightning(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickMineGenesis mineGenesis(Map<String, ?> values) {
        return new PieceTrickMineGenesis(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickActiveAirMine activeAirMine(Map<String, ?> values) {
        return new PieceTrickActiveAirMine(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickParade parade(Map<String, ?> values) {
        return new PieceTrickParade(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceOperatorEntityPosition entityPosition(Entity target) {
        return new PieceOperatorEntityPosition(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return target; }
        };
    }

    private static PieceTrickBurst burst(Map<String, ?> values) {
        return new PieceTrickBurst(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickAirBullet airBullet(Map<String, ?> values) {
        return new PieceTrickAirBullet(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickDancingBlades dancingBlades(Map<String, ?> values) {
        return new PieceTrickDancingBlades(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickPseudoMeteor pseudoMeteor(Map<String, ?> values) {
        return new PieceTrickPseudoMeteor(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickMeteorLine meteorLine(Map<String, ?> values) {
        return new PieceTrickMeteorLine(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceTrickMicroBlackHole microBlackHole(Map<String, ?> values) {
        return new PieceTrickMicroBlackHole(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldGrowsWithPhenomenonInterference(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-interference");
        player.getAttribute(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get()).setBaseValue(1.5);
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        barrier(Map.of(TARGET, husk, POWER, 2.0)).execute(new SpellContext().setPlayer(player));
        helper.assertTrue(near(shield(husk), 30), "Power 2 at 1.5x Phenomenon Interference must raise 30, got " + shield(husk));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldTakesHitsBeforeHealth(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-caster");
        var context = new SpellContext().setPlayer(player);
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        var sources = helper.getLevel().damageSources();

        barrier(Map.of(TARGET, husk, POWER, 2.0)).execute(context);
        BarrierShield raised = PsitweaksAttachments.getExistingDataOrNull(husk, PsitweaksAttachments.BARRIER_SHIELD);
        helper.assertTrue(raised != null && near(raised.amount(), 20) && near(raised.maxAmount(), 20),
                "Power 2 must raise a shield of 20: " + raised);

        husk.hurt(sources.generic(), 8.0F);
        helper.assertTrue(near(husk.getHealth(), 20) && near(shield(husk), 12),
                "The shield must take the whole hit: health " + husk.getHealth() + ", shield " + shield(husk));

        husk.invulnerableTime = 0;
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(context);
        helper.assertTrue(near(shield(husk), 12), "A weaker barrier must leave the stronger shield: " + shield(husk));
        // The rest starts from a fresh 10-point shield.
        PsitweaksAttachments.removeData(husk, PsitweaksAttachments.BARRIER_SHIELD);
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(context);
        helper.assertTrue(near(shield(husk), 10), "Power 1 must raise a shield of 10: " + shield(husk));

        husk.hurt(sources.generic(), 15.0F);
        helper.assertTrue(near(husk.getHealth(), 20) && PsitweaksAttachments.getExistingDataOrNull(husk, PsitweaksAttachments.BARRIER_SHIELD) == null,
                "A hit beyond the shield must break it without going through: health " + husk.getHealth());

        husk.invulnerableTime = 0;
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(context);
        husk.hurt(sources.starve(), 4.0F);
        helper.assertTrue(near(husk.getHealth(), 16) && near(shield(husk), 10),
                "Starvation must bypass the shield: health " + husk.getHealth() + ", shield " + shield(husk));

        // Within the hurt cooldown only the part of a hit above the last one counts, as in vanilla.
        husk.hurt(sources.generic(), 6.0F);
        helper.assertTrue(near(husk.getHealth(), 16) && near(shield(husk), 8),
                "During the cooldown the shield must pay only 6 - 4: shield " + shield(husk));
        husk.hurt(sources.generic(), 3.0F);
        helper.assertTrue(near(husk.getHealth(), 16) && near(shield(husk), 8),
                "A weaker hit during the cooldown must cost nothing: shield " + shield(husk));
        helper.succeed();
    }

    /** Psi's overload, the price of casting beyond one's Psi, comes from within: the shield does not take it. */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldLetsPsiOverloadThrough(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-overload");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(new SpellContext().setPlayer(player));
        helper.assertTrue(near(shield(husk), 10), "Power 1 must raise a shield of 10: " + shield(husk));

        var overload = new DamageSource(helper.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(LibResources.PSI_OVERLOAD));
        husk.hurt(overload, 6.0F);
        helper.assertTrue(near(husk.getHealth(), 14) && near(shield(husk), 10),
                "Psi overload must bypass the shield: health " + husk.getHealth() + ", shield " + shield(husk));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldFadesAfterItsTime(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-timer");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(new SpellContext().setPlayer(player));
        BarrierShield raised = PsitweaksAttachments.getExistingDataOrNull(husk, PsitweaksAttachments.BARRIER_SHIELD);
        long lasts = raised == null ? 0L : raised.expiresAt() - helper.getLevel().getGameTime();
        helper.assertTrue(lasts == 1200L, "The shield must last one minute, got " + lasts + " ticks");

        // A minute is too long to wait for here, so a one-second shield as strong replaces it and stands in for the
        // timer.
        helper.assertTrue(BarrierShields.raise(husk, 10.0F, 20, 0xFFFFFF), "An equal shield must replace the one there");
        helper.runAtTickTime(10, () -> helper.assertTrue(near(shield(husk), 10), "The shield faded too early"));
        helper.succeedWhen(() -> helper.assertTrue(PsitweaksAttachments.getExistingDataOrNull(husk, PsitweaksAttachments.BARRIER_SHIELD) == null,
                "A one-second shield must be gone after its time"));
    }

    /** Casting the same barrier again on a shield that took no hits restarts its minute without adding to it. */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void sameBarrierAgainRestartsTheMinute(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-recast");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        var context = new SpellContext().setPlayer(player);
        barrier(Map.of(TARGET, husk, POWER, 2.0)).execute(context);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(castError(() -> barrier(Map.of(TARGET, husk, POWER, 2.0)).execute(context)) == null,
                    "Casting the barrier again must not fail");
            BarrierShield shield = PsitweaksAttachments.getExistingDataOrNull(husk, PsitweaksAttachments.BARRIER_SHIELD);
            long lasts = shield == null ? 0L : shield.expiresAt() - helper.getLevel().getGameTime();
            helper.assertTrue(lasts == 1200L, "The same barrier cast again must restart the minute, got " + lasts + " ticks left");
            helper.assertTrue(near(shield(husk), 20), "The shield must stay at 20, not add up: " + shield(husk));
            helper.succeed();
        });
    }

    /** F-018: casting a weaker barrier again leaves the stronger shield; a stronger one replaces it. */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void weakerBarrierLeavesTheStrongerShield(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-keep");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        var context = new SpellContext().setPlayer(player);
        barrier(Map.of(TARGET, husk, POWER, 3.0)).execute(context);
        float strong = shield(husk);
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(context);
        helper.assertTrue(near(shield(husk), strong), "A weaker barrier replaced the stronger shield: " + shield(husk));
        barrier(Map.of(TARGET, husk, POWER, 5.0)).execute(context);
        helper.assertTrue(near(shield(husk), strong * 5.0 / 3.0),
                "A stronger barrier must replace the shield, not add to it: " + shield(husk));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldKeepsTheTargetFromBurning(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-fire");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        husk.setSecondsOnFire(8);
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(new SpellContext().setPlayer(player));
        helper.assertTrue(husk.getRemainingFireTicks() <= 0, "Raising the shield must put the fire out: " + husk.getRemainingFireTicks());

        husk.setSecondsOnFire(8);
        helper.assertTrue(husk.getRemainingFireTicks() <= 0, "A shielded target must not catch fire: " + husk.getRemainingFireTicks());

        PsitweaksAttachments.removeData(husk, PsitweaksAttachments.BARRIER_SHIELD);
        husk.setSecondsOnFire(8);
        helper.assertTrue(husk.getRemainingFireTicks() == 160, "Without the shield it must catch fire: " + husk.getRemainingFireTicks());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierAmountReadsTheShieldLeft(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-amount");
        var context = new SpellContext().setPlayer(player);
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        helper.assertTrue(Double.valueOf(0.0).equals(barrierAmount(husk).execute(context)), "No shield must read 0");

        barrier(Map.of(TARGET, husk, POWER, 2.0)).execute(context);
        helper.assertTrue(Double.valueOf(20.0).equals(barrierAmount(husk).execute(context)), "Power 2 must read 20");
        husk.hurt(helper.getLevel().damageSources().generic(), 8.0F);
        helper.assertTrue(Double.valueOf(12.0).equals(barrierAmount(husk).execute(context)),
                "After a hit of 8 it must read 12, got " + barrierAmount(husk).execute(context));

        var item = helper.spawnItem(Items.STONE, 1.5F, 1.0F, 1.5F);
        helper.assertTrue(Double.valueOf(0.0).equals(barrierAmount(item).execute(context)), "A non-living entity must read 0");
        helper.assertTrue(SpellRuntimeException.NULL_TARGET.equals(castError(() -> barrierAmount(null).execute(context))),
                "A missing target must fail like Psi's entity operators");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldLetsPoisonThrough(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-poison");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(new SpellContext().setPlayer(player));

        // One tick of the Poison effect: 1.20.1 has no poison damage type, Poison deals magic damage.
        MobEffects.POISON.applyEffectTick(husk, 0);
        helper.assertTrue(near(husk.getHealth(), 19) && near(shield(husk), 10),
                "Poison must bypass the shield like withering: health " + husk.getHealth() + ", shield " + shield(husk));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void barrierShieldBreakTakesTheWholeHit(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "barrier-break");
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        var sources = helper.getLevel().damageSources();
        barrier(Map.of(TARGET, husk, POWER, 1.0)).execute(new SpellContext().setPlayer(player));

        husk.hurt(sources.generic(), 14.0F);
        helper.assertTrue(near(husk.getHealth(), 20) && PsitweaksAttachments.getExistingDataOrNull(husk, PsitweaksAttachments.BARRIER_SHIELD) == null,
                "A hit of 14 must break the shield of 10 and pass nothing: health " + husk.getHealth());

        // The rest of the cooldown is measured against the whole 14.
        husk.hurt(sources.generic(), 12.0F);
        helper.assertTrue(near(husk.getHealth(), 20),
                "A hit of 12 during the cooldown must cost nothing: health " + husk.getHealth());
        husk.hurt(sources.generic(), 17.0F);
        helper.assertTrue(near(husk.getHealth(), 17),
                "A hit of 17 during the cooldown must pass only 17 - 14: health " + husk.getHealth());

        husk.invulnerableTime = 0;
        husk.hurt(sources.generic(), 5.0F);
        helper.assertTrue(near(husk.getHealth(), 12), "After the cooldown a hit counts in full: health " + husk.getHealth());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void combatTrickStatsFollowTheirFormulas(GameTestHelper helper) throws Exception {
        int[] barrier = stats(barrier(Map.of(POWER, 2.0)));
        helper.assertTrue(barrier[0] == 250 && barrier[1] == 700, "Barrier P2: 50+100P / 300+200P, got " + barrier[0] + "/" + barrier[1]);
        barrier = stats(barrier(Map.of(POWER, 5.0)));
        helper.assertTrue(barrier[0] == 550 && barrier[1] == 1300, "Barrier P5: 50+100P / 300+200P, got " + barrier[0] + "/" + barrier[1]);
        helper.assertTrue(SpellCompilationException.NON_POSITIVE_INTEGER.equals(compileError(
                () -> stats(barrier(Map.of(POWER, 1.5))))), "Barrier Power must be a whole number");

        int[] chain = stats(chainLightning(Map.of(POWER, 2.0)));
        helper.assertTrue(chain[0] == 260 && chain[1] == 710, "Chain Lightning P2: 180+40P / 470+120P, got " + chain[0] + "/" + chain[1]);
        int chainP1 = stats(chainLightning(Map.of(POWER, 1.0)))[0];
        int ebonyPotency = ((ICADComponent) ModItems.cadAssemblyEbony).getCADStatValue(new ItemStack(ModItems.cadAssemblyEbony),
                EnumCADStat.POTENCY);
        helper.assertTrue(chainP1 <= ebonyPotency, "Chain Lightning at Power 1 must fit an ebony psimetal CAD ("
                + ebonyPotency + "), got " + chainP1);
        helper.assertTrue(SpellCompilationException.NON_POSITIVE_VALUE.equals(compileError(
                () -> stats(chainLightning(Map.of(POWER, 0.0))))), "Chain Lightning Power must be positive");

        int[] mine = stats(mineGenesis(Map.of(POWER, 1.0, RADIUS, 3.0)));
        helper.assertTrue(mine[0] == 185 && mine[1] == 990, "Mine Genesis P1 R3: 100+40P+15R / 300+150P+60R², got " + mine[0] + "/" + mine[1]);
        int[] burst = stats(burst(Map.of(POWER, 1.0)));
        helper.assertTrue(burst[0] == 950 && burst[1] == 700, "Burst P1: 850+100P / 400+300P, got " + burst[0] + "/" + burst[1]);
        int[] parade = stats(parade(Map.of(NUMBER, -2.0, TIME, 30.0)));
        helper.assertTrue(parade[0] == 500 && parade[1] == 3150,
                "Parade N-2 T30: 400+50|N| / T(75+15|N|), got " + parade[0] + "/" + parade[1]);
        int[] airBullet = stats(airBullet(Map.of(POWER, 1.0)));
        helper.assertTrue(airBullet[0] == 120 && airBullet[1] == 420, "Air Bullet P1, got " + airBullet[0] + "/" + airBullet[1]);
        int[] blades = stats(dancingBlades(Map.of()));
        helper.assertTrue(blades[0] == 900 && blades[1] == 2400, "Dancing Blades has fixed stats, got " + blades[0] + "/" + blades[1]);
        int[] pseudoMeteor = stats(pseudoMeteor(Map.of(POWER, 1.0, NUMBER, 17.0)));
        helper.assertTrue(pseudoMeteor[0] == 1280 && pseudoMeteor[1] == 3280,
                "Meteors must be capped at 16 (760+40P+30N / 400+N(100+80P)), got " + pseudoMeteor[0] + "/" + pseudoMeteor[1]);
        int[] gravity = stats(microBlackHole(Map.of(POWER, 1.0, RADIUS, 40.0)));
        helper.assertTrue(gravity[0] == 1380 && gravity[1] == 2900,
                "Micro Black Hole radius must be capped at 32 (1170+50P+5R / 500P+75R), got " + gravity[0] + "/" + gravity[1]);
        int[] narrowest = stats(microBlackHole(Map.of(POWER, 1.0, RADIUS, 3.0)));
        helper.assertTrue(narrowest[0] == 1300 && narrowest[1] == 1700,
                "Micro Black Hole radius must be at least 16, got " + narrowest[0] + "/" + narrowest[1]);
        int widest = stats(microBlackHole(Map.of(POWER, 0.5, RADIUS, 32.0)))[0];
        helper.assertTrue(widest <= 1500, "The widest Micro Black Hole must still fit a psycheonic metal CAD, got " + widest);
        helper.succeed();
    }

    /**
     * The smallest Dancing Blades, Pseudo Meteor and Burst need a heavy psimetal CAD (more than flashmetal's 800, within
     * the beta's 1000); the smallest Micro Black Hole needs a psycheonic metal CAD (more than the heavy alpha's 1200,
     * within 1500).
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void largeCombatTricksNeedHighTierCads(GameTestHelper helper) throws Exception {
        int blades = stats(dancingBlades(Map.of()))[0];
        helper.assertTrue(blades > 800 && blades <= 1000, "Smallest Dancing Blades must need heavy psimetal, got " + blades);
        int pseudoMeteor = stats(pseudoMeteor(Map.of(POWER, 0.5, NUMBER, 1.0)))[0];
        helper.assertTrue(pseudoMeteor > 800 && pseudoMeteor <= 1000, "Smallest Pseudo Meteor must need heavy psimetal, got " + pseudoMeteor);
        int burst = stats(burst(Map.of(POWER, 0.5)))[0];
        helper.assertTrue(burst > 800 && burst <= 1000, "Smallest Burst must need heavy psimetal, got " + burst);
        int burstP1 = stats(burst(Map.of(POWER, 1.0)))[0];
        int heavyBetaPotency = ((ICADComponent) PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get()).getCADStatValue(
                new ItemStack(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get()), EnumCADStat.POTENCY);
        helper.assertTrue(burstP1 <= heavyBetaPotency, "Burst at Power 1 must fit a heavy psimetal beta CAD ("
                + heavyBetaPotency + "), got " + burstP1);
        int gravity = stats(microBlackHole(Map.of(POWER, 0.5, RADIUS, 3.0)))[0];
        helper.assertTrue(gravity > 1200 && gravity <= 1500, "Smallest Micro Black Hole must need psycheonic metal, got " + gravity);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void combatTricksSpareTheCasterSideAndPickOnlyHostiles(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 0), "combat-rules");
        var husk = husk(helper, new BlockPos(1, 0, 1), false);
        var pet = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(3, 0, 1));
        pet.setTame(true);
        pet.setOwnerUUID(player.getUUID());
        Wolf angry = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(3, 0, 3));
        angry.setPersistentAngerTarget(player.getUUID());
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 0, 3));
        var stand = helper.spawn(EntityType.ARMOR_STAND, new BlockPos(2, 0, 2));
        var other = caster(helper, new BlockPos(4, 0, 4), "combat-other");

        helper.assertTrue(CombatSpellHelper.canHarm(player, husk, false) && CombatSpellHelper.canHarm(player, pig, false),
                "Mobs and animals can be hit");
        helper.assertTrue(!CombatSpellHelper.canHarm(player, player, false), "The caster is never hit");
        helper.assertTrue(!CombatSpellHelper.canHarm(player, pet, false), "The caster's pets are never hit");
        helper.assertTrue(!CombatSpellHelper.canHarm(player, stand, false), "Armor stands are never hit");
        helper.assertTrue(!CombatSpellHelper.canHarm(player, other, true), "Safe to Players must spare players");
        other.setGameMode(GameType.CREATIVE);
        helper.assertTrue(!CombatSpellHelper.canHarm(player, other, false), "Creative players are never hit");

        helper.assertTrue(CombatSpellHelper.isHostileTarget(player, husk, false), "Monsters are hostile");
        helper.assertTrue(CombatSpellHelper.isHostileTarget(player, angry, false), "A wolf angry at the caster is hostile");
        helper.assertTrue(!CombatSpellHelper.isHostileTarget(player, pig, false), "Animals are not hostile");
        helper.assertTrue(!CombatSpellHelper.isHostileTarget(player, pet, false), "Pets are not hostile");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_chain")
    public static void chainLightningBranchesToThreeThenTwoEach(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 0), "chain-caster");
        // 9 + 9 x Power would nearly kill a plain husk, so give them room to show each hit.
        var first = tough(husk(helper, new BlockPos(1, 0, 1), false));
        // Ten more husks, all within a branch of each other: three for the first branches, six for the second, one spare.
        List<Husk> others = new ArrayList<>();
        for (BlockPos spot : List.of(new BlockPos(2, 0, 1), new BlockPos(1, 0, 2), new BlockPos(2, 0, 2),
                new BlockPos(3, 0, 1), new BlockPos(1, 0, 3), new BlockPos(3, 0, 3), new BlockPos(4, 0, 2),
                new BlockPos(2, 0, 4), new BlockPos(4, 0, 4), new BlockPos(0, 0, 3))) {
            others.add(tough(husk(helper, spot, false)));
        }
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 0, 0));
        pig.setNoAi(true);

        // The caster looks away: only the Direction input aims the bolt.
        lookUp(player);
        chainLightning(Map.of(POSITION, eyes(player), DIRECTION, toward(player, first), POWER, 1.0))
                .execute(new SpellContext().setPlayer(player));
        float d1 = TOUGH_HEALTH - first.getHealth();
        helper.assertTrue(near(d1, 18) || near(d1, 22.5F), "The first hit must deal 9 + 9 x Power (x1.25 when wet): " + d1);
        helper.assertTrue(tookDamage(others, 0.0F) == others.size(), "The branches must land after the first hit, not with it");
        float firstBranch = d1 * 0.4F;
        float secondBranch = d1 * 0.2F;
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(tookDamage(others, firstBranch) == 3,
                        "The bolt must branch to three husks for 40% of the first hit"))
                .thenExecute(() -> helper.assertTrue(tookDamage(others, secondBranch) == 0,
                        "The second branches must land after the first"))
                .thenWaitUntil(() -> helper.assertTrue(tookDamage(others, secondBranch) == 6,
                        "Each of the three must branch to two more husks for 20% of the first hit"))
                .thenExecute(() -> {
                    helper.assertTrue(tookDamage(others, firstBranch) == 3 && tookDamage(others, 0.0F) == 1,
                            "No husk may be struck twice, and the eleventh must be left over");
                    helper.assertTrue(near(pig.getHealth(), pig.getMaxHealth()), "The bolt must not branch to animals");
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class,
                        GameTestBounds.of(helper).inflate(4)).isEmpty(), "The branches must be gone once every one has landed"))
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_chain_indiscriminate")
    public static void indiscriminateChainLightningBranchesToAnyCreatureButPets(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "chain-indiscriminate");
        var first = tough(husk(helper, new BlockPos(1, 0, 1), false));
        // The villager is struck first, then the husk and the pig. The pet and the armor stand in between are skipped.
        var villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(1, 0, 2));
        villager.setNoAi(true);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 0, 1));
        pig.setNoAi(true);
        var pet = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(2, 0, 2));
        pet.setTame(true);
        pet.setOwnerUUID(player.getUUID());
        var stand = helper.spawn(EntityType.ARMOR_STAND, new BlockPos(2, 0, 1));

        helper.assertTrue(CombatSpellHelper.isIndiscriminateTarget(player, pig, false)
                        && CombatSpellHelper.isIndiscriminateTarget(player, villager, false)
                        && CombatSpellHelper.isIndiscriminateTarget(player, first, false),
                "Indiscriminate picks animals, villagers and monsters");
        helper.assertTrue(!CombatSpellHelper.isIndiscriminateTarget(player, pet, false)
                        && !CombatSpellHelper.isIndiscriminateTarget(player, stand, false)
                        && !CombatSpellHelper.isIndiscriminateTarget(player, player, false),
                "Indiscriminate still spares pets, armor stands and the caster");
        helper.assertTrue(CombatSpellHelper.isIndiscriminate(1) && !CombatSpellHelper.isIndiscriminate(0)
                && !CombatSpellHelper.isIndiscriminate(null), "Only a non-zero number turns it on");

        // Aimed at the husk, the villager in between is the nearest creature that way, so it is struck first.
        chainLightning(Map.of(POSITION, eyes(player), DIRECTION, toward(player, first), POWER, 1.0,
                        PsitweaksSpellParams.INDISCRIMINATE, 1.0))
                .execute(new SpellContext().setPlayer(player));
        helper.assertTrue(!villager.isAlive() || villager.getHealth() < villager.getMaxHealth() - EPSILON,
                "An indiscriminate bolt must strike the nearest creature in the direction, the villager");
        helper.assertTrue(near(first.getHealth(), TOUGH_HEALTH), "The husk behind the villager must be reached by a branch");
        float petHealth = pet.getHealth();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(first.getHealth() < TOUGH_HEALTH - EPSILON, "The bolt must branch to the husk"))
                .thenWaitUntil(() -> helper.assertTrue(!pig.isAlive() || pig.getHealth() < pig.getMaxHealth() - EPSILON,
                        "The bolt must branch to the pig too"))
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class,
                        GameTestBounds.of(helper).inflate(4)).isEmpty(), "The chain must finish"))
                .thenExecute(() -> helper.assertTrue(near(pet.getHealth(), petHealth), "The pet must be spared"))
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_chain_front")
    public static void chainLightningStrikesTheNearestHostileInTheDirection(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 2), "chain-front");
        var context = new SpellContext().setPlayer(player);
        // The bolt is aimed along +x while the caster looks up. Nearer than anything ahead, but to the side.
        var beside = tough(husk(helper, new BlockPos(0, 0, 0), false));
        // Nearest ahead, but not hostile.
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 0, 2));
        pig.setNoAi(true);
        var ahead = tough(husk(helper, new BlockPos(4, 0, 2), false));
        // About 20 degrees off the direction and nearer than the husk straight ahead.
        var offAxis = tough(husk(helper, new BlockPos(3, 0, 3), false));
        lookUp(player);

        chainLightning(Map.of(POSITION, eyes(player), DIRECTION, new Vector3(1.0, 0.0, 0.0), POWER, 1.0)).execute(context);
        helper.assertTrue(offAxis.getHealth() < TOUGH_HEALTH - EPSILON,
                "The bolt must strike the nearest hostile within 30 degrees of the direction, not just what is straight ahead");
        helper.assertTrue(near(ahead.getHealth(), TOUGH_HEALTH) && near(beside.getHealth(), TOUGH_HEALTH),
                "The others may only be reached by later branches");
        helper.assertTrue(near(pig.getHealth(), pig.getMaxHealth()), "The pig in the way must be passed over");
        var branches = helper.getLevel().getEntitiesOfClass(EntityChainLightning.class, GameTestBounds.of(helper).inflate(4));
        helper.assertTrue(branches.size() == 1, "The bolt must branch from the first target, got " + branches.size());

        // Straight up, where no creature stands: the bolt discharges into the air and the spell goes on.
        float offAxisHealth = offAxis.getHealth();
        helper.assertTrue(castError(() -> chainLightning(Map.of(POSITION, eyes(player), DIRECTION, new Vector3(0.0, 1.0, 0.0), POWER, 1.0))
                .execute(context)) == null, "With nothing in the direction the bolt must discharge without an error");
        helper.assertTrue(near(offAxis.getHealth(), offAxisHealth) && near(ahead.getHealth(), TOUGH_HEALTH)
                && near(beside.getHealth(), TOUGH_HEALTH), "A discharge into the air must hurt nothing");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class, GameTestBounds.of(helper).inflate(4)).size() == 1,
                "A discharge into the air must not branch");
        helper.assertTrue(SpellRuntimeException.NULL_VECTOR.equals(castError(() -> chainLightning(
                        Map.of(POSITION, eyes(player), DIRECTION, new Vector3(0.0, 0.0, 0.0), POWER, 1.0)).execute(context))),
                "A zero direction must fail");
        helper.getLevel().getEntitiesOfClass(EntityChainLightning.class, GameTestBounds.of(helper).inflate(4)).forEach(Entity::discard);
        helper.succeed();
    }

    /**
     * The test space is walled in by barriers, so the long reaches are measured straight up in the open air above its
     * ceiling: the caster stands on the ceiling and aims the bolt at the sky.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_chain_range")
    public static void chainLightningReachesTwentyFourBlocksAndBranchesEight(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 5, 2), "chain-range");
        var context = new SpellContext().setPlayer(player);
        Vector3 up = new Vector3(0.0, 1.0, 0.0);
        // Its centre is about 25.4 blocks above the caster's eyes, beyond the bolt's reach of 24.
        var far = tough(husk(helper, new Vec3(2.5, 31.0, 2.5), false));
        helper.assertTrue(castError(() -> chainLightning(Map.of(POSITION, eyes(player), DIRECTION, up, POWER, 1.0)).execute(context)) == null
                && near(far.getHealth(), TOUGH_HEALTH), "A creature beyond 24 blocks must be out of reach");
        far.discard();
        // About 21.4 blocks up: within reach. The next husks are 7.5 and 8.5 blocks from it, too far up to be struck
        // first. Only the nearer one is within a branch of it; the other is within a branch of the nearer one. All stay
        // within Psi's 32 blocks of the caster.
        var first = tough(husk(helper, new Vec3(2.5, 27.0, 2.5), false));
        var inBranch = tough(husk(helper, new Vec3(2.5, 34.5, 2.5), false));
        var outOfBranch = tough(husk(helper, new Vec3(0.5, 27.0 + Math.sqrt(8.5 * 8.5 - 8.0), 0.5), false));
        chainLightning(Map.of(POSITION, eyes(player), DIRECTION, up, POWER, 1.0)).execute(context);
        float d1 = TOUGH_HEALTH - first.getHealth();
        helper.assertTrue(d1 > EPSILON, "A creature 21 blocks away must be struck");
        AABB area = first.getBoundingBox().inflate(20.0);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class, area).isEmpty(),
                        "The branches must land"))
                .thenExecute(() -> {
                    helper.assertTrue(tookDamage(List.of(inBranch), d1 * 0.4F) == 1,
                            "A creature 7.5 blocks away must be a first branch: " + (TOUGH_HEALTH - inBranch.getHealth()));
                    helper.assertTrue(tookDamage(List.of(outOfBranch), d1 * 0.2F) == 1,
                            "A creature 8.5 blocks away must be out of the first target's reach, and only reached by a second"
                                    + " branch: " + (TOUGH_HEALTH - outOfBranch.getHealth()));
                    // They float outside the test space: take them away so that no later test finds them.
                    first.discard();
                    inBranch.discard();
                    outOfBranch.discard();
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void targetedCombatTricksSkipFallenTargetsWithAWarning(GameTestHelper helper) {
        List<Component> messages = new ArrayList<>();
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "fallen-caster")) {
            @Override
            public void sendSystemMessage(Component message) {
                messages.add(message);
            }
        };
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(0, 0, 4))));
        var context = new SpellContext().setPlayer(player);
        // Health 0: the husk is playing its death animation, which Psi's verifyEntity would call immune.
        var fallen = husk(helper, new BlockPos(1, 0, 1), false);
        fallen.setHealth(0.0F);
        // Off to the side, out of Chain Lightning's direction, but within a branch of the fallen husk.
        var bystander = husk(helper, new BlockPos(4, 0, 4), false);
        // Chain Lightning picks its own targets: a fallen creature is no target, so the bolt discharges without a warning.
        helper.assertTrue(castError(() -> chainLightning(Map.of(POSITION, eyes(player), DIRECTION, toward(player, fallen), POWER, 1.0))
                .execute(context)) == null, "Chain Lightning must discharge past a fallen creature without an error");
        helper.assertTrue(castError(() -> burst(Map.of(TARGET, fallen, POWER, 1.0)).execute(context)) == null,
                "Burst must skip a fallen target without an error");
        helper.assertTrue(castError(() -> barrier(Map.of(TARGET, fallen, POWER, 1.0)).execute(context)) == null,
                "Barrier must skip a fallen target without an error");
        helper.assertTrue(near(bystander.getHealth(), 20) && shield(fallen) == 0.0F,
                "Nothing must happen when the target has fallen");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityChainLightning.class, GameTestBounds.of(helper).inflate(4)).isEmpty(),
                "No branches must start from a fallen target");
        helper.assertTrue(messages.size() == 2 && messages.stream().allMatch(message -> message.getContents()
                        instanceof TranslatableContents contents && SpellWarning.TARGET_FALLEN.equals(contents.getKey())),
                "Each skip must warn the caster, got " + messages);

        // An Error Suppressor hides warnings as it hides Psi's errors.
        var suppressed = new CompiledSpell(new Spell());
        suppressed.metadata.errorsSuppressed = true;
        var quietContext = new SpellContext().setPlayer(player).setCompiledSpell(suppressed);
        messages.clear();
        helper.assertTrue(castError(() -> burst(Map.of(TARGET, fallen, POWER, 1.0)).execute(quietContext)) == null,
                "Burst must skip a fallen target without an error when errors are suppressed");
        helper.assertTrue(messages.isEmpty(), "An Error Suppressor must hide the warning, got " + messages);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void cocytusFreezesUntilSomethingWakesTheMobUp(GameTestHelper helper) {
        var husk = husk(helper, new BlockPos(1, 0, 1), true);
        var quiet = husk(helper, new BlockPos(3, 0, 1), true);
        quiet.setSilent(true);
        CocytusFreezes.freeze(helper.getLevel(), husk);
        CocytusFreezes.freeze(helper.getLevel(), quiet);
        helper.assertTrue(husk.isNoAi() && husk.isSilent() && CocytusFreezes.isFrozen(husk), "Cocytus must freeze the husk");
        // Freezing again must not forget that the husk could make sounds before.
        CocytusFreezes.freeze(helper.getLevel(), husk);

        husk.setNoAi(false);
        quiet.setNoAi(false);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(!CocytusFreezes.isFrozen(husk) && !PsitweaksAttachments.hasData(husk, PsitweaksAttachments.COCYTUS_FREEZE),
                            "The ice must melt once the AI is back");
                    helper.assertTrue(!husk.isSilent(), "The thawed husk must get its voice back");
                    helper.assertTrue(quiet.isSilent() && !PsitweaksAttachments.hasData(quiet, PsitweaksAttachments.COCYTUS_FREEZE),
                            "A mob that was silent before must stay silent");
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void activeAirMineStillHitsWithItsNewShockwave(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "air-mine-caster");
        var husk = tough(husk(helper, new BlockPos(2, 0, 2), false));
        activeAirMine(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(2.5, 1.0, 2.5))), POWER, 1.0))
                .execute(new SpellContext().setPlayer(player));
        helper.assertTrue(husk.getHealth() < TOUGH_HEALTH - EPSILON, "The blast must still hurt: " + husk.getHealth());
        helper.assertTrue(husk.getLastDamageSource() != null && husk.getLastDamageSource().is(PsitweaksDamageTypes.ACTIVE_AIR_MINE),
                "The blast must use its own damage type (shockwave death message), got " + husk.getLastDamageSource());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void attackTricksHitBossesAndRiders(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "boss-caster");
        var context = new SpellContext().setPlayer(player);
        var wither = helper.spawnWithNoFreeWill(EntityType.WITHER, new BlockPos(2, 0, 2));
        var rider = husk(helper, new BlockPos(4, 0, 4), false);
        var mount = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 0, 4));
        rider.startRiding(mount, true);
        try {
            helper.assertTrue(ISpellImmune.isImmune(wither) && ISpellImmune.isImmune(rider),
                    "Psi itself treats bosses and riders as immune");
            float witherHealth = wither.getHealth();
            helper.assertTrue(castError(() -> burst(Map.of(TARGET, wither, POWER, 1.0)).execute(context)) == null,
                    "Burst must accept the Wither");
            helper.assertTrue(wither.getHealth() < witherHealth, "Burst must hurt the Wither");
            float afterBurst = wither.getHealth();
            // Burst's hit is bigger than Chain Lightning's, so the hurt cooldown it leaves would swallow the bolt.
            wither.invulnerableTime = 0;
            helper.assertTrue(castError(() -> chainLightning(Map.of(POSITION, eyes(player), DIRECTION, toward(player, wither), POWER, 1.0))
                    .execute(context)) == null, "Chain Lightning must accept the Wither");
            helper.assertTrue(wither.getHealth() < afterBurst, "Chain Lightning must hurt the Wither");
            helper.assertTrue(castError(() -> burst(Map.of(TARGET, rider, POWER, 1.0)).execute(context)) == null
                    && rider.getHealth() < 20, "Burst must hit a creature riding another");
        } finally {
            wither.discard();
            helper.getLevel().getEntitiesOfClass(EntityChainLightning.class, GameTestBounds.of(helper).inflate(4)).forEach(Entity::discard);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeDistanceKeepsFractionsWithinReach(GameTestHelper helper) throws Exception {
        helper.assertTrue(compileError(() -> stats(parade(Map.of(NUMBER, 0.0, TIME, 10.0)))) == null
                        && compileError(() -> stats(parade(Map.of(NUMBER, -0.5, TIME, 10.0)))) == null
                        && compileError(() -> stats(parade(Map.of(NUMBER, 16.9, TIME, 10.0)))) == null
                        && compileError(() -> stats(parade(Map.of(NUMBER, -1.0, TIME, 10.0)))) == null
                        && compileError(() -> stats(parade(Map.of(NUMBER, -40.0, TIME, 10.0)))) == null,
                "Any Number must compile, under a block included");
        int[] none = stats(parade(Map.of(NUMBER, 0.0, TIME, 10.0)));
        int[] under = stats(parade(Map.of(NUMBER, -0.5, TIME, 10.0)));
        int[] fraction = stats(parade(Map.of(NUMBER, 2.7, TIME, 10.0)));
        // Cost Time x (75 + 15 x |Number|), potency 400 + 50 x |Number|.
        helper.assertTrue(none[1] == 10 * 75 && under[1] == 825 && fraction[0] == 400 + 135 && fraction[1] == 1155,
                "Fractions of the Number must count toward the stats: " + none[1] + ", " + under[1] + ", "
                        + fraction[0] + "/" + fraction[1]);
        int[] farthest = stats(parade(Map.of(NUMBER, -16.0, TIME, 10.0)));
        int[] beyond = stats(parade(Map.of(NUMBER, -40.0, TIME, 10.0)));
        helper.assertTrue(farthest[0] == beyond[0] && farthest[1] == beyond[1] && beyond[1] == 10 * (75 + 15 * 16),
                "Beyond 16 blocks the cost must stay at 16 blocks': " + beyond[0] + "/" + beyond[1]);
        helper.assertTrue(PieceTrickParade.distance(40.0) == 16 && PieceTrickParade.distance(-17.5) == -16
                        && near(PieceTrickParade.distance(-2.7), -2.7) && PieceTrickParade.distance(Double.NaN) == 0.0,
                "Beyond 16 blocks the image must stand 16 blocks away, on the same side, and fractions must stay");
        var player = caster(helper, new BlockPos(2, 0, 2), "parade-distance");
        var context = new SpellContext().setPlayer(player);
        parade(Map.of(NUMBER, 0.0, TIME, 10.0)).execute(context);
        EntityParadeDecoy onTheSpot = Parades.activeDecoy(player);
        helper.assertTrue(onTheSpot != null && near(onTheSpot.getDistance(), 0.0)
                        && onTheSpot.position().distanceTo(player.position()) < 1.0E-4
                        && near(onTheSpot.getEvasionChance(), Parades.evasionChance(0.0)),
                "At 0 the image must stand where the caster stands");
        parade(Map.of(NUMBER, 0.3, TIME, 10.0)).execute(context);
        EntityParadeDecoy close = Parades.activeDecoy(player);
        helper.assertTrue(close != null && near(close.getDistance(), 0.3)
                        && Math.abs(close.position().distanceTo(player.position()) - 0.3) < 1.0E-4
                        && near(close.getEvasionChance(), Parades.evasionChance(0.3)),
                "0.3 must put the image 0.3 blocks ahead");
        parade(Map.of(NUMBER, -2.7, TIME, 10.0)).execute(context);
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        helper.assertTrue(decoy != null && near(decoy.getDistance(), -2.7), "Fractions must be kept");
        decoy.vanish(false);
        helper.succeed();
    }

    /**
     * 「方向」をつなぐと、虚像はその向き（上下も含む）に数値ブロックの位置に固定され、術者が振り向いても回らない。0 のベクトル
     * ならつながないときと同じく、術者の向きに追従する。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeDirectionKeepsTheImageToOneSide(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 2), "parade-direction");
        var context = new SpellContext().setPlayer(player);
        // East (+x) and upward: the image stands 3 blocks along that way, up included.
        Vec3 eastAndUp = new Vec3(2.0, 1.0, 0.0).normalize().scale(3.0);
        parade(Map.of(NUMBER, 3.0, TIME, 10.0, DIRECTION, new Vector3(2.0, 1.0, 0.0))).execute(context);
        EntityParadeDecoy fixed = Parades.activeDecoy(player);
        helper.assertTrue(fixed != null && fixed.isDirectionFixed()
                        && fixed.position().distanceTo(player.position().add(eastAndUp)) < 1.0E-3,
                "With Direction east and up, the image must stand 3 blocks that way from the caster");
        player.setYRot(90.0F);
        player.setYHeadRot(90.0F);
        player.setPos(player.getX(), player.getY(), player.getZ() + 1.0);
        fixed.tick();
        helper.assertTrue(fixed.position().distanceTo(player.position().add(eastAndUp)) < 1.0E-3,
                "Turning must not swing the fixed image, and moving must carry it along: at "
                        + fixed.position().subtract(player.position()));

        player.setYRot(0.0F);
        player.setYHeadRot(0.0F);
        parade(Map.of(NUMBER, -2.0, TIME, 10.0, DIRECTION, new Vector3(1.0, 0.0, 0.0))).execute(context);
        EntityParadeDecoy behind = Parades.activeDecoy(player);
        helper.assertTrue(behind != null && behind.position().distanceTo(player.position().add(-2.0, 0.0, 0.0)) < 1.0E-3,
                "A negative Number must put the fixed image on the other side");

        parade(Map.of(NUMBER, 3.0, TIME, 10.0, DIRECTION, new Vector3(0.0, 1.0, 0.0))).execute(context);
        EntityParadeDecoy above = Parades.activeDecoy(player);
        helper.assertTrue(above != null && above.isDirectionFixed()
                        && above.position().distanceTo(player.position().add(0.0, 3.0, 0.0)) < 1.0E-3,
                "Straight up must put the image 3 blocks above the caster");

        parade(Map.of(NUMBER, 3.0, TIME, 10.0, DIRECTION, new Vector3(0.0, 0.0, 0.0))).execute(context);
        EntityParadeDecoy followsView = Parades.activeDecoy(player);
        helper.assertTrue(followsView != null && !followsView.isDirectionFixed()
                        && followsView.position().distanceTo(player.position().add(0.0, 0.0, 3.0)) < 1.0E-3,
                "A zero vector must leave the image following the caster's view");
        player.setYRot(90.0F);
        player.setYHeadRot(90.0F);
        followsView.tick();
        helper.assertTrue(followsView.position().distanceTo(player.position().add(-3.0, 0.0, 0.0)) < 1.0E-3,
                "Without a fixed Direction the image must swing with the caster's view");
        followsView.vanish(false);
        helper.succeed();
    }

    /**
     * ツールチップの式が、実際の計算の下限と上限を表す（分子ディバイダーは威力を 0.1 以上にし、仮装行列は数値の絶対値を
     * 16 で頭打ちにして、小数は切り捨てない）。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void statLabelsShowTheClampsTheStatsUse(GameTestHelper helper) {
        String dividerCost = PieceStatLabels.get(new PieceTrickMolecularDivider(new Spell()), EnumSpellStat.COST);
        helper.assertTrue(dividerCost.contains("max("),
                "The Molecular Divider's shown Cost must raise the Power to 0.1 like the Cost does, got " + dividerCost);
        var parade = new PieceTrickParade(new Spell());
        for (EnumSpellStat stat : new EnumSpellStat[] {EnumSpellStat.POTENCY, EnumSpellStat.COST}) {
            String label = PieceStatLabels.get(parade, stat);
            helper.assertTrue(label.contains("min(|") && !label.contains("\u230A|"),
                    "Trick: Parade's shown " + stat + " must cap the Number without dropping its fraction, got " + label);
        }
        helper.succeed();
    }

    /** 仮装行列のコストは時間に比例し、規模は時間によらない（ほかの常駐魔法式と同じ）。 */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeCostFollowsTimeButItsPotencyDoesNot(GameTestHelper helper) throws Exception {
        int[] brief = stats(parade(Map.of(NUMBER, 2.0, TIME, 10.0)));
        int[] standard = stats(parade(Map.of(NUMBER, 2.0, TIME, 30.0)));
        int[] longer = stats(parade(Map.of(NUMBER, 2.0, TIME, 60.0)));
        helper.assertTrue(brief[0] == 500 && standard[0] == 500 && longer[0] == 500,
                "Time must not change the potency: " + brief[0] + ", " + standard[0] + ", " + longer[0]);
        helper.assertTrue(brief[1] == 1050 && standard[1] == 3150 && longer[1] == 6300,
                "The cost must grow in proportion to Time: " + brief[1] + ", " + standard[1] + ", " + longer[1]);
        helper.assertTrue(near(PieceTrickParade.costFor(30, 2.0), standard[1]) && near(PieceTrickParade.costFor(10, 2.0), brief[1]),
                "The core's placement cost must be the cost shown");
        helper.succeed();
    }

    /**
     * 仮装行列は最大 240 秒もつ。時間は 240 で頭打ちになり、作動式: 魔法式延長で戻せるのも 240 秒ぶんの耐久値まで。延長で
     * 増えた耐久値の最高は、そのあと耐久値が減っても耐久値のバーの最大に残る。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeLastsAtMostFourMinutesAndKeepsItsPeak(GameTestHelper helper) throws Exception {
        helper.assertTrue(PieceTrickParade.seconds(300) == Parades.MAX_SECONDS && PieceTrickParade.seconds(0) == 1,
                "Time must be taken as 1 to 240 seconds");
        int[] longest = stats(parade(Map.of(NUMBER, 2.0, TIME, 240.0)));
        int[] beyond = stats(parade(Map.of(NUMBER, 2.0, TIME, 300.0)));
        helper.assertTrue(longest[1] == beyond[1] && beyond[1] == 240 * (75 + 15 * 2),
                "Beyond 240 seconds the cost must stay at 240 seconds': " + longest[1] + " / " + beyond[1]);
        var player = caster(helper, new BlockPos(2, 0, 2), "parade-longest");
        var context = new SpellContext().setPlayer(player);
        parade(Map.of(NUMBER, 2.0, TIME, 300.0)).execute(context);
        EntityParadeDecoy longDecoy = Parades.activeDecoy(player);
        EntityParadeCore longCore = longDecoy != null ? longDecoy.getCore() : null;
        float fourMinutes = Parades.integrityFor(player, Parades.MAX_SECONDS);
        helper.assertTrue(longCore != null && longCore.getLifetimeTicks() == Parades.MAX_SECONDS * 20
                        && near(longCore.getMaxIntegrity(), fourMinutes) && near(longCore.getIntegrityCap(), fourMinutes),
                "A Time of 300 must last 240 seconds");

        parade(Map.of(NUMBER, 2.0, TIME, 10.0)).execute(context);
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        EntityParadeCore core = decoy != null ? decoy.getCore() : null;
        helper.assertTrue(core != null && near(core.getPeakIntegrity(), core.getMaxIntegrity())
                        && near(core.getIntegrityCap(), fourMinutes),
                "Before any extension the bar's top must be the integrity it was cast with");
        PieceTrickExtendSpellGram[] extend = new PieceTrickExtendSpellGram[2];
        for (int i = 0; i < 2; i++) {
            double power = i == 0 ? 5.0 : 100.0;
            extend[i] = new PieceTrickExtendSpellGram(new Spell()) {
                @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                    return param.name.equals(TARGET) ? decoy : power;
                }
            };
        }
        extend[0].execute(context);
        float peak = core.getIntegrity();
        helper.assertTrue(peak > core.getMaxIntegrity() && near(core.getPeakIntegrity(), peak),
                "An extension past the cast integrity must raise the bar's top: " + peak + " / " + core.getPeakIntegrity());
        helper.startSequence()
                .thenExecuteAfter(20, () -> helper.assertTrue(core.getIntegrity() < peak - 0.5F && near(core.getPeakIntegrity(), peak),
                        "As the integrity wears down the bar's top must stay: " + core.getIntegrity() + " / " + core.getPeakIntegrity()))
                .thenExecute(() -> {
                    try {
                        for (int i = 0; i < 5; i++) {
                            extend[1].execute(context);
                        }
                    } catch (SpellRuntimeException e) {
                        throw new GameTestAssertException("Extending failed: " + e.getMessage());
                    }
                    helper.assertTrue(Math.abs(core.getIntegrity() - fourMinutes) < 0.05F
                                    && core.getRemainingTicks() <= Parades.MAX_SECONDS * 20
                                    && Math.abs(core.getPeakIntegrity() - fourMinutes) < 0.05F,
                            "Extending must stop at 240 seconds: " + core.getIntegrity() + ", " + core.getRemainingTicks() + " ticks");
                    decoy.vanish(false);
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeProjectsAnImageThatTakesHitsForItsOwner(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 4), "parade-caster");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        // Time 4: integrity 4 at an Interference of 1, two attacks' worth.
        parade(Map.of(NUMBER, -2.0, TIME, 4.0)).execute(new SpellContext().setPlayer(player));
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        // The caster faces south (yaw 0), so behind is north.
        helper.assertTrue(decoy != null && decoy.isOwnedBy(player) && decoy.position().distanceTo(player.position().add(0.0, 0.0, -2.0)) < 1.0E-4,
                "The image must stand 2 blocks behind the caster");
        helper.assertTrue(decoy.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)
                        && player.getName().getString().equals(decoy.getName().getString()),
                "The image must wear the caster's gear and name");
        EntityParadeCore core = decoy.getCore();
        helper.assertTrue(core != null && core.isResident() && near(core.getMaxIntegrity(), Parades.integrityFor(player, 4))
                        && near(Parades.integrityFor(player, 4), 4.0) && core.getLifetimeTicks() == 80,
                "The core must last Time and hold 1 integrity per second of it");
        var sources = helper.getLevel().damageSources();
        var husk = husk(helper, new BlockPos(2, 0, 0), false);
        helper.assertTrue(!decoy.hurt(sources.inWall(), 1.0F) && !decoy.hurt(sources.lava(), 4.0F) && !decoy.hurt(sources.fall(), 4.0F)
                        && !decoy.hurt(sources.playerAttack(player), 5.0F)
                        && !decoy.hurt(AttackRules.source(helper.getLevel(), PsitweaksDamageTypes.GRAM_DEMOLITION, husk, husk), 6.0F)
                        && !decoy.hurt(AttackRules.source(helper.getLevel(), PsitweaksDamageTypes.PSI_BULLET, husk, husk), 6.0F)
                        && core.getWorn() == 0.0F,
                "The terrain, the caster's own attacks, Gram Demolition and Psi Bullet must not wear the image down");
        helper.assertTrue(near(decoy.getMaxHealth(), player.getMaxHealth()) && near(decoy.getHealth(), player.getHealth()),
                "The image's health must be the caster's: " + decoy.getHealth() + "/" + decoy.getMaxHealth()
                        + " vs " + player.getHealth() + "/" + player.getMaxHealth());
        // Health bars write a named entity's name in italics; the image goes by the caster's name like a player.
        helper.assertTrue(!decoy.hasCustomName() && decoy.getDisplayName().getString().equals(player.getDisplayName().getString()),
                "The image must show the caster's name without counting as named");
        // A hit of 1 still takes 2 integrity, and the health stays the caster's.
        float healthBefore = decoy.getHealth();
        int ticksBefore = core.getRemainingTicks();
        helper.assertTrue(decoy.hurt(sources.mobAttack(husk), 1.0F) && decoy.isAlive()
                        && near(core.getWorn(), EntityParadeCore.ATTACK_WEAR) && near(decoy.getHealth(), healthBefore),
                "An attack must take 2 integrity and leave the health as it is");
        // Time and integrity are one: 2 integrity of 4 over 80 ticks is 40 ticks.
        helper.assertTrue(Math.abs(ticksBefore - core.getRemainingTicks() - 40) <= 1,
                "An attack must take the time its integrity stood for: " + ticksBefore + " -> " + core.getRemainingTicks());
        // Nothing else a mob suffers takes hold either, even when another mod calls it directly.
        decoy.setHealth(0.0F);
        decoy.die(sources.mobAttack(husk));
        helper.assertTrue(near(decoy.getHealth(), player.getHealth()) && decoy.isAlive() && !decoy.isDeadOrDying(),
                "Setting its health or killing it directly must not take hold");
        // The image's health goes with the caster's.
        player.setHealth(12.0F);
        decoy.setDeltaMovement(1.0, 1.0, 1.0);
        decoy.push(0.5, 0.5, 0.5);
        helper.assertTrue(decoy.getDeltaMovement().equals(Vec3.ZERO) && decoy.isIgnoringBlockTriggers(),
                "Nothing may push the image, and it must not trigger blocks");
        decoy.setSecondsOnFire(5);
        helper.assertTrue(!decoy.addEffect(new MobEffectInstance(MobEffects.WITHER, 100)) && decoy.getActiveEffects().isEmpty()
                        && decoy.getRemainingFireTicks() == 0 && !decoy.canFreeze(),
                "The image must take no effects, fire or frost");
        decoy.setArrowCount(2);
        decoy.setCustomName(Component.literal("renamed"));
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(decoy.getArrowCount() == 0 && player.getName().getString().equals(decoy.getName().getString()),
                            "Arrows must not stay in the image, and it must keep its owner's name");
                    helper.assertTrue(near(decoy.getHealth(), 12.0F), "The image's health must follow the caster's: " + decoy.getHealth());
                })
                .thenExecuteAfter(9, () -> {
                    // A heavier blow takes no more than the first.
                    decoy.hurt(sources.mobAttack(husk), 100.0F);
                    helper.assertTrue(decoy.isRemoved() && core.isEnded() && Parades.activeDecoy(player) == null,
                            "The second attack must wear it out, image and core");
                })
                .thenExecute(husk::discard)
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeIsAResidentSpellGram(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 2), "parade-resident");
        var rival = caster(helper, new BlockPos(4, 0, 4), "parade-resident-rival");
        var context = new SpellContext().setPlayer(player);
        parade(Map.of(NUMBER, 2.0, TIME, 20.0)).execute(context);
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        EntityParadeCore core = decoy != null ? decoy.getCore() : null;
        helper.assertTrue(core != null && SpellGramLimits.placedBy(helper.getLevel(), player.getUUID()).contains(core),
                "The core must count as one of the caster's Resident SpellGrams");
        helper.assertTrue(core.getLifetimeTicks() == 400 && near(core.getPlacementCost(), PieceTrickParade.costFor(20, 2)),
                "The core must last Time and remember what the trick cost");
        helper.assertTrue(core.position().distanceTo(decoy.getEyePosition()) < 1.0E-4,
                "The core must sit at the image's eyes");
        helper.assertTrue(core.isShownTo(player) && !core.isShownTo(rival), "Only the caster may see the core's integrity");
        // Jade skips entities invisible to the viewer, so other players' Jade never names the core.
        helper.assertTrue(!core.isInvisibleTo(player) && core.isInvisibleTo(rival),
                "The core must count as invisible to everyone but the caster");

        // Trick: Extend SpellGram and Trick: Recall SpellGram take the image for its core.
        int before = core.getRemainingTicks();
        new PieceTrickExtendSpellGram(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return param.name.equals(TARGET) ? decoy : 5.0;
            }
        }.execute(context);
        helper.assertTrue(core.getRemainingTicks() > before, "Extending the image must lengthen its time: " + before + " -> "
                + core.getRemainingTicks());
        new PieceTrickRecallSpellGram(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return decoy;
            }
        }.execute(context);
        helper.assertTrue(core.isEnded() && decoy.isRemoved() && Parades.activeDecoy(player) == null,
                "Recalling must end the core and the image");

        // Interference raises the integrity, not the time.
        var interference = player.getAttribute(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get());
        double baseInterference = interference.getBaseValue();
        interference.setBaseValue(2.0);
        parade(Map.of(NUMBER, 2.0, TIME, 20.0)).execute(context);
        interference.setBaseValue(baseInterference);
        EntityParadeDecoy second = Parades.activeDecoy(player);
        EntityParadeCore secondCore = second != null ? second.getCore() : null;
        helper.assertTrue(secondCore != null && near(secondCore.getMaxIntegrity(), 40.0) && secondCore.getLifetimeTicks() == 400
                        && near(second.getMaxHealth(), player.getMaxHealth()),
                "Interference 2 must double the integrity but keep the time: " + (secondCore == null ? "none"
                        : secondCore.getMaxIntegrity() + " / " + secondCore.getLifetimeTicks()));
        // Another caster's Gram Demolition dispels it outright.
        helper.assertTrue(!SpellGramIntegrity.isSparedBy(secondCore, rival)
                        && SpellGramIntegrity.reduce(secondCore, PieceTrickGramDemolition.INTEGRITY_DAMAGE, rival) > 0.0F
                        && secondCore.isEnded() && second.isRemoved(),
                "Gram Demolition must break the core and the image");
        helper.succeed();
    }

    /**
     * 核は虚像の目の位置に立ち、虚像の視線の向きを向く。Psi の演算子: 実体の位置・実体の視線は虚像の目と視線を返す。
     * 演算子: 注視している実体は内側の虚像を拾わず、その先の生物を返す。しゃがむと目の高さが下がり、敵へ頭を向けると核の
     * 向きもついていく。術式解体・サイ・ブリット・照準の当たりの箱は虚像の体。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeCoreSeesThroughItsImagesEyes(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(4, 0, 2), "parade-core-eyes");
        var rival = caster(helper, new BlockPos(2, 0, 4), "parade-core-eyes-rival");
        var context = new SpellContext().setPlayer(player);
        // The caster faces west and looks down a little, so the image stands 2 blocks west of them.
        facePitchedWest(player);
        parade(Map.of(NUMBER, 2.0, TIME, 10.0)).execute(context);
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        EntityParadeCore core = decoy != null ? decoy.getCore() : null;
        helper.assertTrue(core != null && decoy.position().distanceTo(player.position().add(-2.0, 0.0, 0.0)) < 1.0E-4,
                "The image must stand 2 blocks west of the caster");
        assertCoreSeesAsImage(helper, context, core, decoy);
        helper.assertTrue(near(core.getEyeHeight(), 0.0) && core.getLookAngle().distanceTo(player.getLookAngle()) < 1.0E-4,
                "With no enemy the core must look the caster's way: " + core.getLookAngle() + " vs " + player.getLookAngle());

        // Operator: Focused Entity from the core skips the image it stands in: nothing, then the husk in its line of sight.
        var focusedFromCore = new PieceOperatorFocusedEntity(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return core; }
        };
        helper.assertTrue("psi.spellerror.nulltarget".equals(castError(() -> focusedFromCore.execute(context))),
                "With nothing ahead the core's look must find nothing, not its own image");
        Husk ahead = husk(helper, new BlockPos(0, 0, 2), false);
        Object focused = focusedFromCore.execute(context);
        helper.assertTrue(focused == ahead, "The core's look must pass through its image to the husk, got " + focused);

        // The core's box is the image's body: aiming at its knees reaches it.
        helper.assertTrue(SpellGramAim.coreBox(core).equals(decoy.getBoundingBox()), "The core's box must be the image's body");
        Vec3 knees = decoy.position().add(0.0, 0.4, 0.0);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, knees);
        helper.assertTrue(SpellGramAim.aimedAt(helper.getLevel(), player, 1.0F) == core,
                "The caster aiming at the image's knees must aim at its core");
        rival.lookAt(EntityAnchorArgument.Anchor.EYES, knees);
        helper.assertTrue(PieceTrickGramDemolition.targets(helper.getLevel(), rival, rival.getEyePosition(), rival.getLookAngle())
                        .contains(core),
                "Another caster's Gram Demolition aimed at the image's knees must reach its core");
        facePitchedWest(player);

        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        Husk[] hunter = new Husk[1];
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(decoy.isCrouching() && near(decoy.getEyeHeight(), 1.27) && near(core.getY() - decoy.getY(), 1.27),
                            "Crouching must lower the image's eyes and the core with them: " + (core.getY() - decoy.getY()));
                    assertCoreSeesAsImage(helper, context, core, decoy);
                    // A husk north of the image, off to its right, that goes for it.
                    hunter[0] = husk(helper, new BlockPos(2, 0, 0), false);
                    hunter[0].setTarget(decoy);
                })
                .thenWaitUntil(() -> helper.assertTrue(decoy.isWatching()
                                && Math.abs(Mth.wrapDegrees(decoy.getYHeadRot() - decoy.yBodyRot)) > 45.0F,
                        "The image must turn its head to the mob after it"))
                .thenExecute(() -> {
                    helper.assertTrue(near(Mth.wrapDegrees(core.getYRot() - decoy.getYHeadRot()), 0.0)
                                    && near(core.getXRot(), decoy.getXRot()),
                            "The core must turn with the image's head: core " + core.getYRot() + "/" + core.getXRot()
                                    + ", head " + decoy.getYHeadRot() + "/" + decoy.getXRot());
                    assertCoreSeesAsImage(helper, context, core, decoy);
                    hunter[0].discard();
                    ahead.discard();
                    decoy.vanish(false);
                })
                .thenSucceed();
    }

    /** Turns {@code player} west, looking 20 degrees down. */
    private static void facePitchedWest(Player player) {
        player.moveTo(player.getX(), player.getY(), player.getZ(), 90.0F, 20.0F);
        player.setYHeadRot(90.0F);
        player.setYBodyRot(90.0F);
    }

    /** Psi's Operator: Entity Position and Operator: Entity Look on the core give the image's eyes and gaze. */
    private static void assertCoreSeesAsImage(GameTestHelper helper, SpellContext context, EntityParadeCore core,
                                              EntityParadeDecoy decoy) {
        Vector3 position;
        Vector3 look;
        try {
            position = (Vector3) entityPosition(core).execute(context);
            look = (Vector3) new PieceOperatorEntityLook(new Spell()) {
                @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return core; }
            }.execute(context);
        } catch (SpellRuntimeException e) {
            throw new GameTestAssertException("Reading the core failed: " + e.getMessage());
        }
        Vec3 eye = decoy.getEyePosition();
        Vec3 gaze = decoy.getViewVector(1.0F);
        helper.assertTrue(core.position().distanceTo(eye) < 1.0E-4 && position.toVec3D().distanceTo(eye) < 1.0E-4,
                "The core must stand at the image's eyes: " + position + " vs " + eye);
        helper.assertTrue(look.toVec3D().distanceTo(gaze) < 1.0E-4,
                "The core must look along the image's gaze: " + look + " vs " + gaze);
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeImageFollowsItsOwnerAndFacesItsEnemy(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 2), "parade-mimic");
        parade(Map.of(NUMBER, 2.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        helper.assertTrue(decoy != null && decoy.position().distanceTo(player.position().add(0.0, 0.0, 2.0)) < 1.0E-4,
                "The image must stand 2 blocks in front of the caster");
        // The caster turns west, looks down a little, rises half a block, crouches and draws a sword.
        player.moveTo(player.getX(), player.getY() + 0.5, player.getZ(), 90.0F, 20.0F);
        player.setYHeadRot(90.0F);
        player.setYBodyRot(90.0F);
        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        player.swing(InteractionHand.MAIN_HAND);
        Husk[] hunter = new Husk[1];
        helper.startSequence()
                // The swing plays out over a few ticks, so wait for the arm to move.
                .thenWaitUntil(() -> helper.assertTrue(decoy.getAttackAnim(1.0F) > 0.0F,
                        "The image must swing its arm when its owner does"))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(decoy.position().distanceTo(player.position().add(-2.0, 0.0, 0.0)) < 1.0E-4,
                            "The image must turn and rise with the caster: " + decoy.position() + ", caster at " + player.position());
                    helper.assertTrue(decoy.isCrouching() && decoy.getMainHandItem().is(Items.DIAMOND_SWORD),
                            "The image must crouch and change gear with its owner");
                    helper.assertTrue(near(Mth.wrapDegrees(decoy.yBodyRot - 90.0F), 0.0) && near(Mth.wrapDegrees(decoy.getYHeadRot() - 90.0F), 0.0)
                                    && near(decoy.getXRot(), 20.0),
                            "With no enemy it must face the way its owner faces");
                    // A husk north of the image, off to its right, that goes for it.
                    hunter[0] = husk(helper, new BlockPos(0, 0, 0), false);
                    hunter[0].setTarget(decoy);
                })
                // It rescans who is after it every few ticks; wait for it rather than for an exact tick.
                .thenWaitUntil(() -> {
                    var husk = hunter[0];
                    Vec3 wanted = new Vec3(decoy.getLookControl().getWantedX(), decoy.getLookControl().getWantedY(),
                            decoy.getLookControl().getWantedZ());
                    float turn = Math.abs(Mth.wrapDegrees(decoy.getYHeadRot() - decoy.yBodyRot));
                    helper.assertTrue(wanted.distanceTo(husk.getEyePosition()) < 0.5,
                            "It must look at the mob after it, wants " + wanted + ", husk at " + husk.getEyePosition());
                    helper.assertTrue(decoy.isWatching() && near(Mth.wrapDegrees(decoy.yBodyRot - 90.0F), 0.0)
                                    && turn > 45.0F && turn <= 75.0F + EPSILON,
                            "Only its head must turn to the mob, as far as a player's would: head " + decoy.getYHeadRot()
                                    + ", body " + decoy.yBodyRot);
                })
                .thenExecute(() -> {
                    hunter[0].discard();
                    decoy.vanish(false);
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeImageLetsItsOwnersShotsThrough(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 0), "parade-archer");
        parade(Map.of(NUMBER, 2.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        helper.assertTrue(decoy != null, "No image");
        var husk = husk(helper, new BlockPos(4, 0, 4), false);
        Arrow own = new Arrow(helper.getLevel(), player);
        Arrow theirs = new Arrow(helper.getLevel(), husk);
        try {
            // Both fly straight south through the image's chest.
            Vec3 chest = decoy.position().add(0.0, 1.0, 0.0);
            for (Arrow arrow : List.of(own, theirs)) {
                arrow.setNoGravity(true);
                arrow.setPos(chest.x, chest.y, chest.z - 1.5);
                arrow.setDeltaMovement(0.0, 0.0, 1.0);
            }
            for (int i = 0; i < 3; i++) {
                own.tick();
            }
            EntityParadeCore core = decoy.getCore();
            helper.assertTrue(decoy.isAlive() && core != null && core.getWorn() == 0.0F && !own.isRemoved(),
                    "The caster's arrow must fly through the image");
            for (int i = 0; i < 3 && !theirs.isRemoved(); i++) {
                theirs.tick();
            }
            helper.assertTrue(near(core.getWorn(), EntityParadeCore.ATTACK_WEAR) && theirs.isRemoved(), "A mob's arrow must hit the image");
        } finally {
            own.discard();
            theirs.discard();
            husk.discard();
            decoy.vanish(false);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeLetsAttacksOnItsCasterMissByChance(GameTestHelper helper) throws Exception {
        helper.assertTrue(near(Parades.evasionChance(1), 0.65) && near(Parades.evasionChance(-2), 0.70)
                        && near(Parades.evasionChance(6), 0.90) && near(Parades.evasionChance(-7), 0.95)
                        && near(Parades.evasionChance(32), 0.95),
                "Attacks must miss 60% + 5% per block between the caster and the image, up to 95%");
        var player = caster(helper, new BlockPos(2, 0, 2), "parade-evader");
        var husk = husk(helper, new BlockPos(2, 0, 4), false);
        var sources = helper.getLevel().damageSources();
        Arrow arrow = new Arrow(helper.getLevel(), husk);
        try {
            helper.assertTrue(!Parades.evades(player, sources.mobAttack(husk), 0.0), "Without an image nothing may miss");
            parade(Map.of(NUMBER, -2.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
            helper.assertTrue(Parades.evades(player, sources.mobAttack(husk), 0.69) && !Parades.evades(player, sources.mobAttack(husk), 0.71),
                    "With the image 2 blocks away an attack must miss 70% of the time");
            helper.assertTrue(Parades.evades(player, sources.arrow(arrow, husk), 0.5), "Shots must miss as well");
            helper.assertTrue(!Parades.evades(player, sources.fall(), 0.0) && !Parades.evades(player, sources.lava(), 0.0)
                            && !Parades.evades(player, sources.fellOutOfWorld(), 0.0),
                    "Falls, the terrain and the void must never miss");
        } finally {
            EntityParadeDecoy decoy = Parades.activeDecoy(player);
            if (decoy != null) {
                decoy.vanish(false);
            }
            arrow.discard();
            husk.discard();
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeDrawsMobsAwayFromItsCaster(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "parade-lure");
        var husk = husk(helper, new BlockPos(1, 0, 1), false);
        husk.setTarget(player);
        parade(Map.of(NUMBER, -3.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        helper.assertTrue(decoy != null && husk.getTarget() == decoy, "A mob after the caster must turn to the image");
        husk.setTarget(player);
        helper.assertTrue(husk.getTarget() == decoy, "A mob that picks the caster again must get the image");
        decoy.vanish(false);
        husk.setTarget(player);
        helper.assertTrue(husk.getTarget() == player, "Once the image is gone the caster can be targeted");
        helper.succeed();
    }

    /**
     * 仮装行列の虚像はボスもだます。ウィザーの狙いは虚像に移り、自分で狙いを選ぶ横の頭も術者を選ぶと虚像を狙う。唱えた
     * ときに術者を狙っていた頭も虚像に移る。虚像が消えれば術者を狙える。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_parade_wither")
    public static void paradeFoolsTheWither(GameTestHelper helper) throws Exception {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "parade-wither", new Vec3(1.5, 0.0, 4.5));
        var wither = helper.spawnWithNoFreeWill(EntityType.WITHER, new Vec3(4.5, 0.0, 1.5));
        try {
            wither.setAlternativeTarget(2, player.getId());
            parade(Map.of(NUMBER, -3.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
            EntityParadeDecoy decoy = Parades.activeDecoy(player);
            helper.assertTrue(decoy != null && wither.getAlternativeTarget(2) == decoy.getId(),
                    "A head after the caster must turn to the image when it appears");
            wither.setTarget(player);
            helper.assertTrue(wither.getTarget() == decoy, "The Wither must go for the image");
            wither.setAlternativeTarget(1, player.getId());
            helper.assertTrue(wither.getAlternativeTarget(1) == decoy.getId(), "A side head that picks the caster must get the image");
            decoy.vanish(false);
            wither.setAlternativeTarget(1, player.getId());
            helper.assertTrue(wither.getAlternativeTarget(1) == player.getId(), "Once the image is gone the caster can be picked");
        } finally {
            wither.discard();
            EntityParadeDecoy left = Parades.activeDecoy(player);
            if (left != null) {
                left.vanish(false);
            }
            GameTestPlayers.remove(helper, player);
        }
        helper.succeed();
    }

    /**
     * 仮装行列の虚像はエンダードラゴンもだます。術者に急降下して火の玉を撃とうとするドラゴンは、虚像に向かう（ドラゴンは
     * 島じゅうを飛ぶので距離によらない）。止まり木から術者を見つけて飛び立つドラゴンは、虚像に突進する。上のドラゴンから
     * 術者が見えるよう、区画の天井（バリア）は付けない（skyAccess）。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_parade_dragon")
    public static void paradeFoolsTheEnderDragon(GameTestHelper helper) throws Exception {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "parade-dragon", new Vec3(2.5, 0.0, 2.5));
        // 14 blocks up, too high for the perched dragon's close look (it would turn to breathe fire): it takes off to charge.
        var dragon = helper.spawnWithNoFreeWill(EntityType.ENDER_DRAGON, new Vec3(2.5, 14.0, 2.5));
        try {
            parade(Map.of(NUMBER, 4.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
            EntityParadeDecoy decoy = Parades.activeDecoy(player);
            helper.assertTrue(decoy != null, "The image must appear");
            var far = helper.spawnWithNoFreeWill(EntityType.ENDER_DRAGON, new Vec3(2.5, 0.0, 2.5 + Parades.LURE_RANGE * 3.0));
            try {
                helper.assertTrue(Parades.lureTarget(far, player) == decoy, "The dragon must be fooled from afar");
            } finally {
                far.discard();
            }

            var phases = dragon.getPhaseManager();
            phases.setPhase(EnderDragonPhase.STRAFE_PLAYER);
            var strafe = phases.getPhase(EnderDragonPhase.STRAFE_PLAYER);
            strafe.setTarget(player);
            strafe.doServerTick();
            LivingEntity strafed = ((DragonStrafePlayerPhaseAccessor) strafe).psitweaks$getAttackTarget();
            helper.assertTrue(strafed == decoy, "A strafe on the caster must turn to the image: " + strafed);

            phases.setPhase(EnderDragonPhase.SITTING_SCANNING);
            var scanning = phases.getCurrentPhase();
            for (int tick = 0; tick < 200 && phases.getCurrentPhase() == scanning; tick++) {
                scanning.doServerTick();
            }
            helper.assertTrue(phases.getCurrentPhase().getPhase() == EnderDragonPhase.CHARGING_PLAYER,
                    "The dragon must take off to charge: " + phases.getCurrentPhase().getPhase());
            Vec3 charge = phases.getPhase(EnderDragonPhase.CHARGING_PLAYER).getFlyTargetLocation();
            helper.assertTrue(charge != null && charge.distanceTo(decoy.position()) < 1.0E-4,
                    "The dragon must charge at the image: " + charge + ", image at " + decoy.position());
        } finally {
            dragon.discard();
            EntityParadeDecoy left = Parades.activeDecoy(player);
            if (left != null) {
                left.vanish(false);
            }
            GameTestPlayers.remove(helper, player);
        }
        helper.succeed();
    }

    /**
     * 火の玉の類（エンダードラゴンの火の玉、ウィザーの頭蓋骨、ガスト・ブレイズの火の玉）は、ブロックをすり抜けるものに当たら
     * ないのがバニラの決まりだが、虚像には矢と同じく当たる。術者の撃った火の玉は今までどおり虚像をすり抜ける。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeImageTakesFireballs(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 0), "parade-fireball");
        parade(Map.of(NUMBER, 3.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        List<Entity> spawned = new ArrayList<>();
        try {
            helper.assertTrue(decoy != null && decoy.noPhysics, "The image must stand, passing through blocks");
            // The caster faces south, so the image stands at (2.5, 0, 3.5); each shot crosses it from the east in turn.
            var hostile = flyingFireball(helper, null);
            spawned.add(hostile);
            hostile.tick();
            hostile.tick();
            helper.assertTrue(hostile.isRemoved(), "A dragon fireball must burst on the image, not fly through it");
            var clouds = helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, decoy.getBoundingBox().inflate(4.0));
            spawned.addAll(clouds);
            helper.assertTrue(!clouds.isEmpty(), "The burst must leave its cloud at the image");

            var own = flyingFireball(helper, player);
            spawned.add(own);
            for (int tick = 0; tick < 3; tick++) {
                own.tick();
            }
            helper.assertTrue(!own.isRemoved() && own.getX() < decoy.getX() - 0.5,
                    "The caster's own fireball must pass through the image: at " + (own.getX() - decoy.getX()));
        } finally {
            spawned.forEach(Entity::discard);
            if (decoy != null) {
                decoy.vanish(false);
            }
        }
        helper.succeed();
    }

    /**
     * シュルカーの弾も、ブロックをすり抜けるものに当たらないのがバニラの決まりだが、虚像には矢と同じく当たって耐久値を減らす。
     * 術者の撃った弾は今までどおり虚像をすり抜ける。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeImageTakesShulkerBullets(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 0), "parade-shulker-bullet");
        parade(Map.of(NUMBER, 3.0, TIME, 10.0)).execute(new SpellContext().setPlayer(player));
        EntityParadeDecoy decoy = Parades.activeDecoy(player);
        EntityParadeCore core = decoy != null ? decoy.getCore() : null;
        var husk = husk(helper, new BlockPos(6, 0, 3), false);
        List<Entity> spawned = new ArrayList<>();
        try {
            helper.assertTrue(core != null && core.getWorn() == 0.0F, "The image and its core must stand untouched");
            var hostile = flyingShulkerBullet(helper, husk);
            spawned.add(hostile);
            hostile.tick();
            hostile.tick();
            helper.assertTrue(hostile.isRemoved() && near(core.getWorn(), EntityParadeCore.ATTACK_WEAR),
                    "A shulker bullet must hit the image and wear its core, not fly through it: worn " + core.getWorn());

            var own = flyingShulkerBullet(helper, player);
            spawned.add(own);
            for (int tick = 0; tick < 3; tick++) {
                own.tick();
            }
            helper.assertTrue(!own.isRemoved() && own.getX() < decoy.getX() - 0.5 && near(core.getWorn(), EntityParadeCore.ATTACK_WEAR),
                    "The caster's own shulker bullet must pass through the image: at " + (own.getX() - decoy.getX()));
        } finally {
            spawned.forEach(Entity::discard);
            husk.discard();
            if (decoy != null) {
                decoy.vanish(false);
            }
        }
        helper.succeed();
    }

    /** A shulker bullet without a target flying west at the height of the image's chest, from 2 blocks east of the image. */
    private static ShulkerBullet flyingShulkerBullet(GameTestHelper helper, Entity owner) {
        ShulkerBullet bullet = EntityType.SHULKER_BULLET.create(helper.getLevel());
        Vec3 from = helper.absoluteVec(new Vec3(4.5, 0.6, 3.5));
        bullet.setPos(from.x, from.y, from.z);
        bullet.setOwner(owner);
        bullet.setNoGravity(true);
        bullet.setDeltaMovement(-1.0, 0.0, 0.0);
        helper.getLevel().addFreshEntity(bullet);
        return bullet;
    }

    /** An Ender Dragon fireball flying west at the height of the image's chest, from 2 blocks east of the image. */
    private static DragonFireball flyingFireball(GameTestHelper helper, Entity owner) {
        DragonFireball fireball = EntityType.DRAGON_FIREBALL.create(helper.getLevel());
        Vec3 from = helper.absoluteVec(new Vec3(4.5, 0.6, 3.5));
        fireball.setPos(from.x, from.y, from.z);
        fireball.setOwner(owner);
        fireball.setDeltaMovement(-1.0, 0.0, 0.0);
        helper.getLevel().addFreshEntity(fireball);
        return fireball;
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void paradeHidesItsCasterFromOtherPlayersSpells(GameTestHelper helper) throws Exception {
        var server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        server.setPvpAllowed(true);
        try {
            var player = caster(helper, new BlockPos(0, 0, 4), "parade-hidden");
            // Fake players never harm players; the rival stands in for a real one while PvP is on.
            var rival = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "parade-rival")) {
                @Override
                public boolean canHarmPlayer(Player other) {
                    return true;
                }
            };
            rival.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 0, 4))));
            var own = new SpellContext().setPlayer(player);
            var theirs = new SpellContext().setPlayer(rival);
            parade(Map.of(NUMBER, -2.0, TIME, 10.0)).execute(own);
            EntityParadeDecoy decoy = Parades.activeDecoy(player);
            helper.assertTrue(decoy != null, "No image");

            helper.assertTrue(Parades.ERROR_DISGUISED.equals(castError(() -> theirs.verifyEntity(player))),
                    "Psi tricks of another player must fail on the hidden caster");
            helper.assertTrue(castError(() -> own.verifyEntity(player)) == null, "The caster's own spells must still work");
            // Burst and Chain Lightning check what they picked the same way.
            helper.assertTrue(Parades.ERROR_DISGUISED.equals(castError(() -> CombatSpellHelper.verifyTarget(theirs, player))),
                    "Attack tricks of another player must fail on the hidden caster");

            var name = new PieceSelectorDisplayName(new Spell()) {
                @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return decoy; }
            };
            var names = new PieceSelectorDisplayNameList(new Spell()) {
                @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                    return EntityListWrapper.make(List.<Entity>of(decoy));
                }
            };
            String ownerName = player.getGameProfile().getName();
            helper.assertTrue(ownerName.equals(name.execute(theirs)), "The decoy's name must match the caster's");
            helper.assertTrue(List.of(ownerName).equals(((StringListWrapper) names.execute(theirs)).asList()),
                    "The name list must show the same name for the decoy");
            helper.assertTrue(BarrierShields.raise(player, 10.0F, 200, 0xFFFFFF), "The caster must have a barrier");
            helper.assertTrue(Double.valueOf(10.0).equals(barrierAmount(decoy).execute(theirs)), "Decoy must show its owner's barrier");
            helper.assertTrue(Parades.ERROR_DISGUISED.equals(castError(() -> barrierAmount(player).execute(theirs))),
                    "A rival cannot read a disguised caster's barrier directly");
            helper.assertTrue(Double.valueOf(10.0).equals(barrierAmount(player).execute(own)), "The caster can read their own barrier");

            var look = new Vec3(decoy.getX() - rival.getX(), 0.0, decoy.getZ() - rival.getZ()).normalize();
            var front = husk(helper, new BlockPos(0, 0, 4), true);
            front.setPos(decoy.position().add(look.scale(1.5)));
            PieceTrickCocytus.freezeInCone(helper.getLevel(), theirs, rival.getEyePosition(), look);
            helper.assertTrue(!CocytusFreezes.canFreeze(rival, decoy, AttackRules.Options.DEFAULT)
                            && !CocytusFreezes.isFrozen(decoy) && !decoy.isNoAi(), "The decoy must not freeze");
            helper.assertTrue(CocytusFreezes.isFrozen(front), "Cocytus must still freeze the husk in the same cone");

            // Game mode and PvP do not matter; only team mates see through it.
            player.setGameMode(GameType.CREATIVE);
            helper.assertTrue(Parades.ERROR_DISGUISED.equals(castError(() -> theirs.verifyEntity(player))),
                    "A caster in creative mode must stay hidden");
            player.setGameMode(GameType.SURVIVAL);
            var scoreboard = helper.getLevel().getScoreboard();
            var team = scoreboard.addPlayerTeam("parade_allies_" + UUID.randomUUID().toString().substring(0, 8));
            scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
            scoreboard.addPlayerToTeam(rival.getScoreboardName(), team);
            helper.assertTrue(castError(() -> theirs.verifyEntity(player)) == null, "Team mates must see through it");
            helper.assertTrue(Double.valueOf(10.0).equals(barrierAmount(player).execute(theirs)),
                    "Team mates can read the caster's barrier");
            scoreboard.removePlayerTeam(team);

            Vector3 seen = (Vector3) entityPosition(player).execute(theirs);
            Vector3 real = (Vector3) entityPosition(player).execute(own);
            helper.assertTrue(near(seen.x, decoy.getX()) && near(seen.z, decoy.getZ()), "Others must be told the lookalike's position: " + seen);
            helper.assertTrue(near(real.x, player.getX()) && near(real.z, player.getZ()), "The caster must see their own position: " + real);
        } finally {
            server.setPvpAllowed(pvp);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void chainLightningBranchesDealFortyAndTwentyPercent(GameTestHelper helper) {
        helper.assertTrue(near(PieceTrickChainLightning.branchDamage(18.0F, 0), 18)
                && near(PieceTrickChainLightning.branchDamage(18.0F, 1), 7.2)
                && near(PieceTrickChainLightning.branchDamage(18.0F, 2), 3.6),
                "The first branches must deal 40% and the second 20% of the first hit");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void burstPiercesArmorAndSplashesOnKill(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 2), "burst-caster");
        var context = new SpellContext().setPlayer(player);
        var armored = tough(helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(1, 0, 0)));
        armored.setNoAi(true);
        armored.getAttribute(Attributes.ARMOR).setBaseValue(20.0);
        var golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(4, 0, 0));
        golem.setNoAi(true);
        var soaked = tough(husk(helper, new BlockPos(3, 0, 0), false));
        CombatStatuses.soak(soaked, CombatStatuses.AQUA_CUTTER_WET_TICKS);
        var doomed = husk(helper, new BlockPos(0, 0, 4), false);
        doomed.setHealth(5.0F);
        var neighbour = tough(husk(helper, new BlockPos(1, 0, 4), false));

        float armoredHit = burstDamage(armored);
        burst(Map.of(TARGET, armored, POWER, 1.0)).execute(context);
        helper.assertTrue(near(armored.getHealth(), TOUGH_HEALTH - armoredHit), "Burst must deal 36 + 30 x Power through armor: " + armored.getHealth());
        float golemHit = burstDamage(golem);
        burst(Map.of(TARGET, golem, POWER, 1.0)).execute(context);
        helper.assertTrue(near(golem.getMaxHealth() - golem.getHealth(), golemHit), "Golems must take the full damage: "
                + (golem.getMaxHealth() - golem.getHealth()));
        burst(Map.of(TARGET, soaked, POWER, 1.0)).execute(context);
        helper.assertTrue(near(TOUGH_HEALTH - soaked.getHealth(), 66.0F * 1.25F), "A soaked creature must take 25% more: "
                + (TOUGH_HEALTH - soaked.getHealth()));
        helper.assertTrue(near(neighbour.getHealth(), TOUGH_HEALTH), "No splash without a kill");

        // 40% of 66 (25% more if the neighbour is wet), 1 block away out of 3 with half damage at the edge.
        float splash = 66.0F * 0.4F * (neighbour.isInWaterOrRain() ? 1.25F : 1.0F) * (1.0F - 0.5F / 3.0F);
        burst(Map.of(TARGET, doomed, POWER, 1.0)).execute(context);
        helper.assertTrue(!doomed.isAlive() && near(TOUGH_HEALTH - neighbour.getHealth(), splash),
                "A kill must splash " + splash + ", got " + (TOUGH_HEALTH - neighbour.getHealth()));
        helper.assertTrue(near(armored.getHealth(), TOUGH_HEALTH - armoredHit), "The splash must stay within 3 blocks");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void burstHitsTheTargetWithinTheSpellRadius(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 2), "burst-target");
        var context = new SpellContext().setPlayer(player);
        var target = tough(husk(helper, new BlockPos(4, 0, 2), false));
        var bystander = tough(husk(helper, new BlockPos(2, 0, 3), false));

        float hit = burstDamage(target);
        burst(Map.of(TARGET, target, POWER, 1.0)).execute(context);
        helper.assertTrue(near(target.getHealth(), TOUGH_HEALTH - hit), "Burst must hit the target: " + target.getHealth());
        helper.assertTrue(near(bystander.getHealth(), TOUGH_HEALTH), "Burst must leave other creatures alone");

        helper.assertTrue(SpellRuntimeException.NULL_TARGET.equals(castError(() -> burst(Map.of(POWER, 1.0)).execute(context))),
                "Without a target the spell must fail");
        var item = helper.spawnItem(Items.STONE, new BlockPos(3, 0, 2));
        try {
            helper.assertTrue(SpellRuntimeException.NULL_TARGET.equals(castError(() -> burst(Map.of(TARGET, item, POWER, 1.0))
                    .execute(context))), "A target that is not a creature must fail as with no target");
        } finally {
            item.discard();
        }
        var far = caster(helper, new BlockPos(0, 0, 80), "burst-far");
        helper.assertTrue(SpellRuntimeException.OUTSIDE_RADIUS.equals(castError(() -> burst(Map.of(TARGET, target, POWER, 1.0))
                .execute(new SpellContext().setPlayer(far)))), "A target out of the spell radius must fail");
        helper.assertTrue(near(target.getHealth(), TOUGH_HEALTH - hit), "The failed casts must not hurt the target");
        helper.succeed();
    }

    /**
     * Given a part of the Ender Dragon, Burst bursts that part: the head takes the full damage, while the dragon as a
     * whole is hit through its body, which vanilla cuts to a quarter plus one. The dragon is wide, so it has a batch of
     * its own.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_dragon")
    public static void burstHitsTheEnderDragonThroughItsParts(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "burst-dragon");
        var context = new SpellContext().setPlayer(player);
        var dragon = helper.spawnWithNoFreeWill(EntityType.ENDER_DRAGON, new BlockPos(2, 2, 2));
        try {
            dragon.head.setPos(dragon.position().add(0.0, 1.0, 0.0));
            helper.assertTrue(AttackRules.wholeEntity(dragon.head) == dragon, "A part must belong to the dragon");
            helper.assertTrue(AttackRules.canHarm(player, dragon.head, AttackRules.Options.DEFAULT),
                    "A part must be judged as the dragon");

            float hit = burstDamage(dragon);
            float before = dragon.getHealth();
            helper.assertTrue(castError(() -> burst(Map.of(TARGET, dragon.head, POWER, 1.0)).execute(context)) == null,
                    "Burst must accept a part of the dragon");
            helper.assertTrue(near(before - dragon.getHealth(), hit), "The head must take the full damage: " + (before - dragon.getHealth()));

            dragon.invulnerableTime = 0;
            float afterHead = dragon.getHealth();
            helper.assertTrue(castError(() -> burst(Map.of(TARGET, dragon, POWER, 1.0)).execute(context)) == null,
                    "Burst must accept the dragon itself");
            helper.assertTrue(near(afterHead - dragon.getHealth(), hit / 4.0F + 1.0F),
                    "The dragon as a whole must be hit through its body: " + (afterHead - dragon.getHealth()));
        } finally {
            dragon.discard();
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void spellDamageSideEffectsRequireSuccessfulDamage(GameTestHelper helper) {
        var player = GameTestPlayers.inLevel(helper, "side-effect-caster", new Vec3(0.5, 1.0, 2.5));
        var invulnerable = husk(helper, new Vec3(2.5, 1.0, 2.5), false);
        var vulnerable = husk(helper, new Vec3(3.5, 1.0, 2.5), false);
        invulnerable.setInvulnerable(true);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, invulnerable.position().add(0.0, invulnerable.getBbHeight() / 2, 0.0));
        var beam = new EntityPhononMaserBeam(helper.getLevel(), player, 1, 20);
        try {
            beam.tick();
            helper.assertTrue(invulnerable.getRemainingFireTicks() <= 0, "A rejected beam hit must not ignite");
            helper.assertTrue(vulnerable.getRemainingFireTicks() > 0, "A successful beam hit must still ignite");
            for (var target : List.of(invulnerable, vulnerable)) {
                target.invulnerableTime = 0;
                var shot = new EntityDryIceProjectile(helper.getLevel(), player) {
                    @Override public void tick() { onHitEntity(new EntityHitResult(target)); }
                };
                shot.setDamage(4.0F);
                shot.tick();
            }
            helper.assertTrue(!invulnerable.hasEffect(PsitweaksEffects.CARBON_POISONING.get()), "A rejected dry ice hit must not poison");
            helper.assertTrue(vulnerable.hasEffect(PsitweaksEffects.CARBON_POISONING.get()), "A successful dry ice hit must still poison");
        } finally {
            beam.discard();
            GameTestPlayers.remove(helper, player);
        }
        helper.succeed();
    }

    /**
     * Dry Meteor's dry ice meets the Ender Dragon only through its parts, as the dragon itself cannot be picked: a shot
     * at the head deals its full damage to the dragon.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_dragon_dry_meteor")
    public static void dryMeteorHitsTheEnderDragonThroughItsHead(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 0), "dry-meteor-dragon");
        var shot = new EntityDryIceProjectile(helper.getLevel(), player);
        shot.setDamage(DRAGON_SHOT_DAMAGE);
        shootTheDragonsHead(helper, player, shot, "psitweaks_dry_meteor_dragon");
    }

    /** {@link #dryMeteorHitsTheEnderDragonThroughItsHead} for Aqua Cutter's water blade. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_dragon_aqua_cutter")
    public static void aquaCutterHitsTheEnderDragonThroughItsHead(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 0), "aqua-cutter-dragon");
        var shot = new EntityAquaCutterProjectile(helper.getLevel(), player);
        shot.getPersistentData().putBoolean(AquaCutterProjectileHandler.TAG_AQUA_CUTTER, true);
        shot.getPersistentData().putFloat(AquaCutterProjectileHandler.TAG_AQUA_CUTTER_DAMAGE, DRAGON_SHOT_DAMAGE);
        shootTheDragonsHead(helper, player, shot, "psitweaks_aqua_cutter_dragon");
    }

    /**
     * Aqua Cutter's water blade bursts where it hits and takes the place of the throwable's own hit, as on 1.21.1: a
     * target block it hits gives no redstone signal.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_aqua_cutter_target", timeoutTicks = 60)
    public static void aquaCutterLeavesTheVanillaHitOfABlockOut(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 0), "aqua-cutter-target");
        BlockPos target = new BlockPos(2, 1, 4);
        helper.setBlock(target, Blocks.TARGET);
        var shot = new EntityAquaCutterProjectile(helper.getLevel(), player);
        shot.getPersistentData().putBoolean(AquaCutterProjectileHandler.TAG_AQUA_CUTTER, true);
        shot.getPersistentData().putFloat(AquaCutterProjectileHandler.TAG_AQUA_CUTTER_DAMAGE, 1.0F);
        Vec3 start = helper.absoluteVec(new Vec3(2.5, 1.5, 1.5));
        shot.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
        shot.setDeltaMovement(0.0, 0.0, 0.8);
        helper.getLevel().addFreshEntity(shot);
        int[] signal = {0};
        helper.onEachTick(() -> signal[0] = Math.max(signal[0],
                helper.getBlockState(target).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER)));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shot.isRemoved(), "The blade must burst on the target block"))
                .thenIdle(5)
                .thenExecute(() -> helper.assertTrue(signal[0] == 0,
                        "The target block must give no signal for the blade, got " + signal[0]))
                .thenSucceed();
    }

    /** A spell on a bow arrow that hits a part of the Ender Dragon takes the dragon as its attack target. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_dragon_bow")
    public static void bowSpellsTakeTheEnderDragonAsTheAttackTarget(GameTestHelper helper) {
        var dragon = helper.spawnWithNoFreeWill(EntityType.ENDER_DRAGON, new BlockPos(2, 2, 2));
        dragon.setNoAi(true);
        try {
            for (var part : dragon.getSubEntities()) {
                helper.assertTrue(BowSpellProjectileHandler.attackedEntity(new EntityHitResult(part)) == dragon,
                        "A hit on the dragon's " + part.name + " must give the dragon");
            }
            var husk = husk(helper, new Vec3(1.5, 1.0, 1.5), false);
            helper.assertTrue(BowSpellProjectileHandler.attackedEntity(new EntityHitResult(husk)) == husk,
                    "A hit on a creature must give the creature");
            var arrow = helper.spawn(EntityType.ARROW, new Vec3(3.5, 1.0, 3.5));
            helper.assertTrue(BowSpellProjectileHandler.attackedEntity(new EntityHitResult(arrow)) == null,
                    "A hit on something that is not a creature must give no attack target");
        } finally {
            dragon.discard();
        }
        helper.succeed();
    }

    /**
     * Spawns an Ender Dragon without AI, so its parts stay where they are put: the head in the middle of the test area,
     * the other parts far below it. A dragon on the caster's team must let {@code shot} pass through its head; off the
     * team, {@code shot} is fired straight at the head, and the test passes once it is gone and the dragon has lost
     * {@link #DRAGON_SHOT_DAMAGE}. Each dragon test runs in a batch of its own: the dragon is wide, and with other tests
     * in its batch it was sometimes removed from the level before the shot arrived.
     */
    private static void shootTheDragonsHead(GameTestHelper helper, FakePlayer player, Projectile shot, String teamName) {
        var dragon = helper.spawnWithNoFreeWill(EntityType.ENDER_DRAGON, new BlockPos(2, 2, 0));
        dragon.setNoAi(true);
        for (var part : dragon.getSubEntities()) {
            part.setPos(dragon.getX(), dragon.getY() - 32.0, dragon.getZ());
        }
        Vec3 head = helper.absoluteVec(new Vec3(2.5, 2.0, 3.5));
        dragon.head.setPos(head.x, head.y, head.z);
        Vec3 aim = head.add(0.0, dragon.head.getBbHeight() * 0.5, 0.0);

        PlayerTeam team = GameTestPlayers.team(helper, teamName, false, player.getScoreboardName(), dragon.getScoreboardName());
        try {
            helper.assertTrue(!AttackRules.canProjectileHarm(shot, dragon.head, AttackRules.Options.DEFAULT),
                    "A part of a creature on the caster's team must let the shot pass");
        } finally {
            GameTestPlayers.removeTeam(helper, team);
        }
        helper.assertTrue(AttackRules.canProjectileHarm(shot, dragon.head, AttackRules.Options.DEFAULT),
                "A part of the dragon must be hit");

        shot.setPos(aim.x, aim.y, aim.z - 2.5);
        shot.shoot(0.0, 0.0, 1.0, 1.5F, 0.0F);
        helper.getLevel().addFreshEntity(shot);
        float before = dragon.getHealth();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shot.isRemoved(), "The shot is still flying"))
                .thenExecute(() -> {
                    boolean removed = dragon.isRemoved();
                    float taken = before - dragon.getHealth();
                    dragon.discard();
                    helper.assertTrue(!removed, "The dragon was removed before the shot arrived");
                    helper.assertTrue(near(taken, DRAGON_SHOT_DAMAGE), "The head must take the shot's full damage: " + taken);
                })
                .thenSucceed();
    }

    /**
     * 術式解体でダメージを受けた生物は、ダメージの通常のノックバック（0.4）に加えて、パンチ II の矢と同じ
     * {@link PieceTrickGramDemolition#KNOCKBACK} だけ術者から離れる向きへ押し出される。ノックバック耐性 1 の生物は動かない。
     * 円錐は 16 ブロック先まで届くので、ほかの試験の生物に当たらないよう専用のバッチで動かす。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_gram_demolition")
    public static void gramDemolitionKnocksBackLikeAPunchTwoArrow(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 2), "gram-knockback");
        var context = new SpellContext().setPlayer(player);
        Husk normal = husk(helper, new Vec3(2.5, 0.0, 2.5), false);
        Husk resistant = husk(helper, new Vec3(4.0, 0.0, 2.5), false);
        resistant.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition().add(1.0, 0.0, 0.0));
        try {
            new PieceTrickGramDemolition(new Spell()).execute(context);

            helper.assertTrue(normal.getHealth() < normal.getMaxHealth() && resistant.getHealth() < resistant.getMaxHealth(),
                    "Both husks in the cone must take damage: " + normal.getHealth() + ", " + resistant.getHealth());
            Vec3 pushed = normal.getDeltaMovement();
            helper.assertTrue(pushed.x >= PieceTrickGramDemolition.KNOCKBACK && Math.abs(pushed.z) < EPSILON,
                    "A hit husk must be pushed along the line of sight by at least " + PieceTrickGramDemolition.KNOCKBACK
                            + ": " + pushed);
            helper.assertTrue(pushed.y >= PieceTrickGramDemolition.KNOCKBACK_LIFT - EPSILON,
                    "A hit husk must be lifted a little: " + pushed);
            Vec3 held = resistant.getDeltaMovement();
            helper.assertTrue(held.length() < EPSILON, "Full knockback resistance must cancel the push: " + held);
        } finally {
            normal.discard();
            resistant.discard();
        }
        helper.succeed();
    }

    /**
     * コキュートスは入力を取らず、術式解体と同じ視線の先の円錐の中のモブだけを凍らせる。ボスも凍る。後ろ・横のモブ、術者の
     * ペット、プレイヤーは凍らない。ダメージは与えない。円錐は 16 ブロック先まで届くので、専用のバッチで動かす。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_cocytus")
    public static void cocytusFreezesTheMobsInGramDemolitionsCone(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 2), "cocytus-caster");
        var other = caster(helper, new BlockPos(2, 0, 2), "cocytus-bystander");
        var context = new SpellContext().setPlayer(player);
        Husk front = husk(helper, new Vec3(3.0, 0.0, 2.5), true);
        Husk far = husk(helper, new Vec3(9.5, 0.0, 2.5), true);
        Husk behind = husk(helper, new Vec3(-2.5, 0.0, 2.5), true);
        Husk side = husk(helper, new Vec3(2.5, 0.0, 7.5), true);
        Wolf pet = helper.spawnWithNoFreeWill(EntityType.WOLF, new Vec3(5.5, 0.0, 2.5));
        pet.setTame(true);
        pet.setOwnerUUID(player.getUUID());
        var wither = helper.spawnWithNoFreeWill(EntityType.WITHER, new Vec3(7.5, 0.0, 2.5));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition().add(1.0, 0.0, 0.0));
        try {
            var cocytus = new PieceTrickCocytus(new Spell());
            helper.assertTrue(cocytus.params.isEmpty(), "Cocytus must take no input: " + cocytus.params.keySet());
            int[] stats = stats(cocytus);
            helper.assertTrue(stats[0] == 1250 && stats[1] == 10_000,
                    "Cocytus must cost 1250 / 10000, got " + stats[0] + "/" + stats[1]);
            cocytus.execute(context);

            helper.assertTrue(CocytusFreezes.isFrozen(front) && CocytusFreezes.isFrozen(far),
                    "Mobs in the cone must be frozen: " + CocytusFreezes.isFrozen(front) + ", " + CocytusFreezes.isFrozen(far));
            helper.assertTrue(front.isSilent() && near(front.getHealth(), front.getMaxHealth()),
                    "A frozen mob must fall silent and take no damage: " + front.getHealth());
            for (Husk spared : List.of(behind, side)) {
                helper.assertTrue(!spared.isNoAi() && !PsitweaksAttachments.hasData(spared, PsitweaksAttachments.COCYTUS_FREEZE),
                        "Mobs behind or to the side must be left alone");
            }
            helper.assertTrue(!pet.isNoAi() && !CocytusFreezes.isFrozen(pet), "The caster's pet must not be frozen");
            helper.assertTrue(CocytusFreezes.isFrozen(wither), "A boss in the cone must be frozen too");
            helper.assertTrue(!CocytusFreezes.canFreeze(player, other, AttackRules.Options.DEFAULT),
                    "A player has no AI to freeze");
            var again = PieceTrickCocytus.freezeInCone(helper.getLevel(), context, player.getEyePosition(),
                    player.getLookAngle());
            helper.assertTrue(again.size() == 3 && again.containsAll(List.of(front, far, wither)),
                    "Casting again must catch the same three mobs, got " + again);
        } finally {
            List.of(front, far, behind, side, pet, wither).forEach(Entity::discard);
        }
        helper.succeed();
    }

    /**
     * コキュートスは、術者より事象干渉力の高い他者の領域干渉の中のモブ（他者のペットを含む）を凍らせない。弱い他者の
     * 領域干渉と、術者自身の領域干渉の中のモブは凍らせる。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_cocytus_interference")
    public static void cocytusCannotFreezeInsideAStrongerForeignInterferenceZone(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 2), "cocytus-intf-caster");
        var other = caster(helper, new BlockPos(0, 0, 6), "cocytus-intf-other");
        var context = new SpellContext().setPlayer(player);
        Wolf othersPet = helper.spawnWithNoFreeWill(EntityType.WOLF, new Vec3(4.5, 0.0, 2.5));
        othersPet.setTame(true);
        othersPet.setOwnerUUID(other.getUUID());
        Husk guarded = husk(helper, new Vec3(5.5, 0.0, 2.5), true);
        Husk underWeak = husk(helper, new Vec3(8.5, 0.0, 2.5), true);
        Husk underOwn = husk(helper, new Vec3(11.5, 0.0, 2.5), true);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition().add(1.0, 0.0, 0.0));
        List<Entity> spawned = new ArrayList<>(List.of(othersPet, guarded, underWeak, underOwn));
        try {
            double casterInterference = SpellGramObject.interferenceOf(player);
            spawned.add(interferenceZone(helper, new BlockPos(5, 0, 2), other, casterInterference + 0.5));
            spawned.add(interferenceZone(helper, new BlockPos(8, 0, 2), other, casterInterference - 0.5));
            spawned.add(interferenceZone(helper, new BlockPos(11, 0, 2), player, casterInterference + 4.0));
            helper.assertTrue(CocytusFreezes.canFreeze(player, othersPet, AttackRules.Options.DEFAULT),
                    "Another player's pet is a mob Cocytus may freeze outside an Interference Zone");

            var frozen = PieceTrickCocytus.freezeInCone(helper.getLevel(), context, player.getEyePosition(),
                    player.getLookAngle());

            for (var spared : List.of(othersPet, guarded)) {
                helper.assertTrue(!spared.isNoAi() && !CocytusFreezes.isFrozen(spared),
                        "A mob inside a stronger foreign Interference Zone must not be frozen: " + spared);
            }
            helper.assertTrue(CocytusFreezes.isFrozen(underWeak), "A weaker foreign Interference Zone must not stop Cocytus");
            helper.assertTrue(CocytusFreezes.isFrozen(underOwn), "The caster's own Interference Zone must not stop Cocytus");
            helper.assertTrue(frozen.size() == 2 && frozen.containsAll(List.of(underWeak, underOwn)),
                    "Cocytus must freeze only the two mobs outside the stronger foreign zone, got " + frozen);
        } finally {
            spawned.forEach(Entity::discard);
        }
        helper.succeed();
    }

    /**
     * コキュートスはウィザーも凍らせる。凍らせると頭の狙いを外し、凍っている間もボスバーは体力に合わせて減る。召喚直後に
     * 力を溜めている間のウィザーは、凍らせると無敵のまま止まってしまうので凍らせない。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_cocytus_wither")
    public static void cocytusFreezesTheWitherButNotWhileItGathersStrength(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 2), "cocytus-wither");
        var level = helper.getLevel();
        var wither = helper.spawnWithNoFreeWill(EntityType.WITHER, new Vec3(4.5, 0.0, 2.5));
        var charging = helper.spawnWithNoFreeWill(EntityType.WITHER, new Vec3(4.5, 0.0, 6.5));
        Husk husk = husk(helper, new Vec3(1.5, 0.0, 6.5), false);
        try {
            charging.makeInvulnerable();
            helper.assertTrue(!CocytusFreezes.canFreeze(player, charging, AttackRules.Options.DEFAULT),
                    "A Wither still gathering strength after being built must not be frozen");
            helper.assertTrue(CocytusFreezes.canFreeze(player, wither, AttackRules.Options.DEFAULT), "The Wither must be freezable");

            for (int head = 0; head < 3; head++) {
                wither.setAlternativeTarget(head, husk.getId());
            }
            CocytusFreezes.freeze(level, wither);
            helper.assertTrue(CocytusFreezes.isFrozen(wither) && wither.getAlternativeTarget(0) == 0
                            && wither.getAlternativeTarget(1) == 0 && wither.getAlternativeTarget(2) == 0,
                    "A frozen Wither must be frozen with its heads aiming at nothing");

            var bar = ((WitherBossAccessor) wither).psitweaks$getBossEvent();
            bar.setProgress(1.0F);
            helper.assertTrue(wither.hurt(level.damageSources().playerAttack(player), 60.0F)
                    && wither.getHealth() < wither.getMaxHealth(), "A frozen Wither must take damage");
            CocytusFreezes.tick(level, wither);
            helper.assertTrue(CocytusFreezes.isFrozen(wither) && near(bar.getProgress(), wither.getHealth() / wither.getMaxHealth()),
                    "A frozen Wither's boss bar must follow its health: " + bar.getProgress());
        } finally {
            List.of(wither, charging, husk).forEach(Entity::discard);
        }
        helper.succeed();
    }

    /**
     * コキュートスはエンダードラゴンも凍らせる。凍ったまま読み込まれて部位が置かれていないドラゴンは、部位を周りに並べ直す。
     * 凍ったドラゴンは傷を負い、倒されたら溶けて息絶える（息絶える途中は AI が要るので、凍らせもしない）。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_cocytus_dragon")
    public static void cocytusFreezesTheEnderDragonUntilItIsDefeated(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 4), "cocytus-dragon");
        var level = helper.getLevel();
        var dragon = helper.spawnWithNoFreeWill(EntityType.ENDER_DRAGON, new BlockPos(2, 2, 2));
        try {
            // Hovering counts as sitting, where a dragon brought down dies on the spot; in flight it is first dying.
            dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            helper.assertTrue(CocytusFreezes.canFreeze(player, dragon, AttackRules.Options.DEFAULT), "The Ender Dragon must be freezable");
            CocytusFreezes.freeze(level, dragon);
            helper.assertTrue(CocytusFreezes.isFrozen(dragon), "The Ender Dragon must be frozen");

            for (var part : dragon.getSubEntities()) {
                part.setPos(dragon.getX(), dragon.getY() - 64.0, dragon.getZ());
            }
            CocytusFreezes.layOutFrozenDragon(dragon);
            float yaw = dragon.getYRot() * Mth.DEG_TO_RAD;
            Vec3 headAt = dragon.position().add(Mth.sin(yaw) * 6.5, 0.0, -Mth.cos(yaw) * 6.5);
            helper.assertTrue(dragon.head.position().distanceTo(headAt) < 1.0E-4,
                    "A frozen dragon's head must be laid out in front of it: " + dragon.head.position().subtract(dragon.position()));
            for (var part : dragon.getSubEntities()) {
                helper.assertTrue(part.distanceTo(dragon) < 12.0, "Every part must be laid out around the dragon: " + part.name);
            }
            Vec3 moved = dragon.position().add(0.0, 1.0, 0.0);
            dragon.head.setPos(moved);
            CocytusFreezes.layOutFrozenDragon(dragon);
            helper.assertTrue(dragon.head.position().equals(moved), "Parts already around the dragon must stay where they are");

            float health = dragon.getHealth();
            helper.assertTrue(dragon.hurt(dragon.head, level.damageSources().playerAttack(player), 10.0F) && dragon.getHealth() < health,
                    "A frozen dragon must take damage");
            dragon.invulnerableTime = 0;
            dragon.hurt(dragon.head, level.damageSources().playerAttack(player), 1000.0F);
            helper.assertTrue(dragon.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.DYING,
                    "The dragon must be dying: " + dragon.getPhaseManager().getCurrentPhase().getPhase());
            helper.assertTrue(!CocytusFreezes.canFreeze(player, dragon, AttackRules.Options.DEFAULT), "A dying dragon must not be frozen");
            CocytusFreezes.tick(level, dragon);
            helper.assertTrue(!dragon.isNoAi() && !CocytusFreezes.isFrozen(dragon) && !PsitweaksAttachments.hasData(dragon, PsitweaksAttachments.COCYTUS_FREEZE),
                    "A defeated dragon must thaw so that it can die");
        } finally {
            dragon.discard();
        }
        helper.succeed();
    }

    /** 3 x 3 x 3 の領域干渉を、{@code owner} が事象干渉力 {@code interference} で置いたものとして出す。 */
    private static EntityInterferenceZone interferenceZone(GameTestHelper helper, BlockPos relativeCenter, ServerPlayer owner,
                                                           double interference) throws SpellRuntimeException {
        var zone = new EntityInterferenceZone(helper.getLevel());
        zone.configureZone(ZoneArea.cube(helper.absolutePos(relativeCenter), 3), 0xFFFFFF);
        zone.setMachineSpeed(SpellGramZone.machineSpeedFor(interference));
        zone.setPlacement(owner.getUUID(), interference);
        zone.setCaster(owner);
        zone.setLifetimeTicks(1000);
        zone.setMaxIntegrity(1.0E6F);
        helper.getLevel().addFreshEntity(zone);
        return zone;
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void mineGenesisLaunchesOnlyGroundedCreatures(GameTestHelper helper) throws Exception {
        // The helper's y = 0 is the layer under the test box; the ground below it has its top at y = 0.
        var player = caster(helper, new BlockPos(0, 0, 4), "mine-caster");
        var context = new SpellContext().setPlayer(player);
        // 16 + 12 x Power would kill a plain husk, so give it room to show the ring hits only once.
        var grounded = tough(husk(helper, new BlockPos(3, 0, 2), true));
        var floating = husk(helper, new Vec3(1.5, 1.5, 2.5), false);
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));

        helper.assertTrue(PieceTrickMineGenesis.ERROR_NO_GROUND.equals(castError(() -> mineGenesis(Map.of(
                POSITION, vector(center.add(0, 3.6, 0)), POWER, 1.0, RADIUS, 3.0)).execute(context))),
                "A position more than 3 blocks above the ground must fail");
        mineGenesis(Map.of(POSITION, vector(center), POWER, 1.0, RADIUS, 3.0)).execute(context);
        double groundY = grounded.getY();
        // 28 at the centre, falling to 40% at the radius: 1 block of 3 out.
        float expected = 28.0F * (1.0F - 0.6F / 3.0F);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    helper.assertTrue(near(TOUGH_HEALTH - grounded.getHealth(), expected), "Grounded husk must take " + expected
                            + ", took " + (TOUGH_HEALTH - grounded.getHealth()));
                    helper.assertTrue(grounded.getY() > groundY + 0.3, "Grounded husk must be thrown up");
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityGroundShockwave.class,
                        GameTestBounds.of(helper).inflate(4)).isEmpty(), "The shockwave must fade after spreading"))
                .thenExecute(() -> {
                    helper.assertTrue(near(floating.getHealth(), 20), "A creature in the air must be left alone: health "
                            + floating.getHealth() + " from " + floating.getLastDamageSource() + ", on ground " + floating.onGround()
                            + " at " + floating.position().subtract(helper.absoluteVec(Vec3.ZERO)));
                    helper.assertTrue(near(TOUGH_HEALTH - grounded.getHealth(), expected), "The ring hits each creature once");
                    helper.assertTrue(player.isAlive(), "Caster gone");
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void airBulletStopsAtTheFirstCreatureItHitsDirectly(GameTestHelper helper) throws Exception {
        for (int y = 0; y < 4; y++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(4, y, z), Blocks.STONE);
            }
        }
        var player = caster(helper, new BlockPos(0, 0, 0), "air-bullet-caster");
        // The pressure wave reaches 0.7 blocks sideways past a husk's half width (0.3): 1.0 from the line to its centre.
        // The ball itself reaches 0.35 past it (0.65); between the two, the husk is only grazed for a third.
        var grazed = husk(helper, new Vec3(1.5, 0.0, 2.5 + 0.9), false);
        var clear = husk(helper, new Vec3(1.5, 0.0, 2.5 - 1.1), false);
        var aside = husk(helper, new BlockPos(2, 0, 0), false);
        var hit = husk(helper, new BlockPos(2, 0, 2), false);
        // Right behind the first creature hit directly, before the wall: the bullet must never get here.
        var behind = husk(helper, new BlockPos(3, 0, 2), false);
        airBullet(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(0.5, 1.0, 2.5))), DIRECTION, new Vector3(1, 0, 0),
                POWER, 1.0)).execute(new SpellContext().setPlayer(player));
        helper.startSequence()
                .thenWaitUntil(() -> {
                    helper.assertTrue(near(hit.getHealth(), 11),
                            "The husk the bullet hits directly must take 4.5 + 4.5 x Power: " + hit.getHealth());
                    helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityAirBullet.class,
                            GameTestBounds.of(helper).inflate(4)).isEmpty(), "The bullet must stop at the husk it hits directly");
                })
                .thenIdle(5)
                .thenExecute(() -> {
                    helper.assertTrue(near(hit.getHealth(), 11), "The husk hit directly is hit only once");
                    helper.assertTrue(near(behind.getHealth(), 20), "A husk behind the first direct hit must be left alone: "
                            + behind.getHealth());
                    helper.assertTrue(near(grazed.getHealth(), 17), "A husk the bullet passes by is grazed for a third (3): "
                            + grazed.getHealth());
                    helper.assertTrue(near(clear.getHealth(), 20), "A husk whose body is 0.8 blocks to the side is missed: " + clear.getHealth());
                    helper.assertTrue(near(aside.getHealth(), 20), "A husk 2 blocks to the side is missed");
                    helper.assertTrue(player.isAlive(), "Caster gone");
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_blades", timeoutTicks = 240)
    public static void dancingBladesStrikeHostilesAndReplaceOldOnes(GameTestHelper helper) throws Exception {
        // The orbit (1.6 blocks) must stay inside the box: only the box's chunks are sure to tick.
        var player = caster(helper, new BlockPos(2, 0, 2), "blades-caster");
        var context = new SpellContext().setPlayer(player);
        var husk = husk(helper, new BlockPos(4, 0, 4), false);
        // Five cuts of 4 would fell a husk of 20.
        husk.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
        husk.setHealth(40.0F);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(0, 0, 4));
        pig.setNoAi(true);
        AABB area = GameTestBounds.of(helper).inflate(8);

        // A wooden sword swings for 1 + 3 = 4.
        ItemStack pouch = new ItemStack(PsitweaksItems.BLADE_POUCH.get());
        BladePouches.setContents(pouch, List.of(new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.WOODEN_SWORD),
                new ItemStack(Items.WOODEN_SWORD)));
        player.getInventory().setItem(9, pouch);
        dancingBlades(Map.of()).execute(context);
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityDancingBlade.class, area).size() == 3,
                "Every sword in the pouch must become a blade");
        BladePouches.setContents(pouch, List.of(ItemStack.EMPTY, new ItemStack(Items.WOODEN_SWORD)));
        dancingBlades(Map.of()).execute(context);
        var blades = helper.getLevel().getEntitiesOfClass(EntityDancingBlade.class, area);
        helper.assertTrue(blades.size() == 1 && blades.get(0).getSword().is(Items.WOODEN_SWORD),
                "Casting again must replace the blades with the pouch's swords");
        helper.assertTrue(BladePouches.swords(pouch).size() == 1, "The swords must stay in the pouch");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(husk.getHealth() <= 36 + EPSILON,
                        "A cut of a wooden sword expected, health " + husk.getHealth()))
                .thenWaitUntil(() -> {
                    var left = helper.getLevel().getEntitiesOfClass(EntityDancingBlade.class, area);
                    helper.assertTrue(left.isEmpty(), "Blades must fade after five cuts each: " + left.stream()
                            .map(blade -> blade.tickCount + "t state " + blade.getState() + " at "
                                    + blade.position().subtract(helper.absoluteVec(Vec3.ZERO)))
                            .toList() + ", husk " + husk.getHealth());
                })
                .thenExecute(() -> {
                    helper.assertTrue(near(husk.getHealth(), 20), "One blade x five cuts x 4 expected, health " + husk.getHealth());
                    helper.assertTrue(near(pig.getHealth(), pig.getMaxHealth()), "Blades must leave animals alone");
                    helper.assertTrue(player.isAlive(), "Caster gone");
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void dancingBladesNeedSwordsInABladePouch(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(2, 0, 2), "blades-no-pouch");
        var context = new SpellContext().setPlayer(player);
        helper.assertTrue(namesBladePouch(castFailure(() -> dancingBlades(Map.of()).execute(context)),
                        RequiredItemPiece.ERROR_REQUIRED_ITEM_MISSING),
                "Without a pouch the spell must fail with the missing-item error naming the Blade Pouch");
        player.getInventory().setItem(9, new ItemStack(PsitweaksItems.BLADE_POUCH.get()));
        helper.assertTrue(namesBladePouch(castFailure(() -> dancingBlades(Map.of()).execute(context)),
                        RequiredItemPiece.ERROR_REQUIRED_ITEM_EMPTY),
                "With an empty pouch the spell must fail with the empty-item error naming the Blade Pouch");
        helper.assertTrue(!BladePouches.isSword(new ItemStack(Items.IRON_AXE)) && BladePouches.isSword(new ItemStack(Items.IRON_SWORD)),
                "Only #minecraft:swords go in a pouch");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void bladePouchHoldsFiveSwordsAndGivesOlderOverflowBack(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(2, 0, 2), "pouch-overflow");
        List<ItemStack> eight = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            eight.add(new ItemStack(Items.WOODEN_SWORD));
        }
        var pouch = new ItemStack(PsitweaksItems.BLADE_POUCH.get());
        BladePouches.setContents(pouch, eight);
        helper.assertTrue(BladePouches.SLOT_COUNT == 5 && BladePouches.swords(pouch).size() == 5,
                "A pouch must keep five swords, got " + BladePouches.swords(pouch).size());

        // A pouch saved when it held eight swords: only five deploy, and the other three go back to the player.
        CompoundTag saved = new CompoundTag();
        ContainerHelper.saveAllItems(saved, net.minecraft.core.NonNullList.of(ItemStack.EMPTY, eight.toArray(ItemStack[]::new)));
        pouch.setTag(saved);
        helper.assertTrue(BladePouches.deployableSwords(pouch).size() == 5, "Only the five slots may deploy");
        player.getInventory().setItem(9, pouch);
        helper.assertTrue(BladePouches.returnOverflow(player, pouch), "The swords past the slots must be given back");
        helper.assertTrue(BladePouches.swords(pouch).size() == 5 && pouch.getTag().getList("Items", 10).stream()
                        .allMatch(item -> (((CompoundTag) item).getByte("Slot") & 255) < 5),
                "The pouch must keep its first five swords");
        int returned = player.getInventory().countItem(Items.WOODEN_SWORD);
        helper.assertTrue(returned == 3, "Three swords must come back to the inventory, got " + returned);
        helper.assertTrue(!BladePouches.returnOverflow(player, pouch), "Nothing more to give back");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void bladeCutsHitLikeTheirSword(GameTestHelper helper) {
        var level = helper.getLevel();
        var husk = husk(helper, new BlockPos(2, 0, 2), false);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 0, 4));
        var source = level.damageSources().generic();

        helper.assertTrue(near(SwordStrikes.meleeDamage(level, new ItemStack(Items.WOODEN_SWORD), husk, source), 4),
                "Wooden sword: 1 + 3");
        helper.assertTrue(near(SwordStrikes.meleeDamage(level, new ItemStack(Items.DIAMOND_SWORD), husk, source), 7),
                "Diamond sword: 1 + 6");
        var sharp = new ItemStack(Items.DIAMOND_SWORD);
        sharp.enchant(Enchantments.SHARPNESS, 1);
        helper.assertTrue(near(SwordStrikes.meleeDamage(level, sharp, husk, source), 8), "Sharpness I adds 1: " + SwordStrikes.meleeDamage(level, sharp, husk, source));
        var smite = new ItemStack(Items.DIAMOND_SWORD);
        smite.enchant(Enchantments.SMITE, 1);
        helper.assertTrue(near(SwordStrikes.meleeDamage(level, smite, husk, source), 9.5)
                        && near(SwordStrikes.meleeDamage(level, smite, pig, source), 7),
                "Smite I adds 2.5 against the undead only");

        var fiery = new ItemStack(Items.DIAMOND_SWORD);
        fiery.enchant(Enchantments.FIRE_ASPECT, 1);
        var player = caster(helper, new BlockPos(0, 0, 0), "blade-fire");
        var playerSource = SwordStrikes.weaponSource(level, PsitweaksDamageTypes.DANCING_BLADES, player, fiery);
        helper.assertTrue(playerSource.getEntity() == player && playerSource.getDirectEntity() == player,
                "The hit must count as a direct swing of the sword");
        SwordStrikes.afterHit(level, player, fiery, husk, playerSource, new Vec3(1, 0, 0));
        helper.assertTrue(husk.getRemainingFireTicks() > 0, "Fire Aspect must set the target alight");

        // The on-hit wear (a sword's postHurtEnemy) falls on a copy, never on the sword in the pouch.
        var worn = new ItemStack(Items.IRON_SWORD);
        worn.setDamageValue(100);
        var copy = SwordStrikes.swingCopy(worn);
        SwordStrikes.afterHit(level, player, copy, husk, playerSource, new Vec3(1, 0, 0));
        helper.assertTrue(worn.getDamageValue() == 100 && copy.getDamageValue() <= 1, "Only the copy may wear down");

        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void dancingBladesLeaveBrokenSwordsInThePouch(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(2, 0, 2), "blades-broken");
        var context = new SpellContext().setPlayer(player);
        AABB area = GameTestBounds.of(helper).inflate(8);
        var broken = new ItemStack(Items.IRON_SWORD);
        broken.setDamageValue(broken.getMaxDamage());
        var pouch = new ItemStack(PsitweaksItems.BLADE_POUCH.get());
        BladePouches.setContents(pouch, List.of(broken));
        player.getInventory().setItem(9, pouch);
        helper.assertTrue(BladePouches.isBroken(broken) && !BladePouches.isBroken(new ItemStack(Items.IRON_SWORD)),
                "A sword with no durability left is broken");
        helper.assertTrue(RequiredItemPiece.ERROR_REQUIRED_ITEM_EMPTY.equals(castError(() -> dancingBlades(Map.of()).execute(context))),
                "Only broken swords: the spell must fail");
        BladePouches.setContents(pouch, List.of(broken, new ItemStack(Items.WOODEN_SWORD)));
        dancingBlades(Map.of()).execute(context);
        var blades = helper.getLevel().getEntitiesOfClass(EntityDancingBlade.class, area);
        helper.assertTrue(blades.size() == 1 && blades.get(0).getSword().is(Items.WOODEN_SWORD), "Only the intact sword deploys");
        blades.forEach(Entity::discard);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void bladePouchMenuKeepsToItsPouchAndLocksWhileBladesAreOut(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = caster(helper, new BlockPos(2, 0, 2), "pouch-menu");
        var first = new ItemStack(PsitweaksItems.BLADE_POUCH.get());
        var second = new ItemStack(PsitweaksItems.BLADE_POUCH.get());
        player.getInventory().selected = 0;
        player.setItemInHand(InteractionHand.MAIN_HAND, first);
        player.getInventory().setItem(1, second);
        helper.assertTrue(BladePouches.isIdle(player, second) && !BladePouches.isIdle(player, first),
                "The pouch found second must read as idle");

        var menu = new BladePouchMenu(0, player.getInventory(), InteractionHand.MAIN_HAND);
        helper.assertTrue(menu.stillValid(player) && !menu.isDeployed(), "Fresh menu must be open and unlocked");
        menu.getSlot(0).set(new ItemStack(Items.WOODEN_SWORD));
        helper.assertTrue(BladePouches.swords(first).size() == 1 && BladePouches.swords(second).isEmpty(),
                "Edits must land on the pouch the menu was opened on");

        // Blades out: the sword slots take nothing and give nothing back.
        var blade = new EntityDancingBlade(level, player, 0, 1);
        blade.setSword(new ItemStack(Items.WOODEN_SWORD));
        level.addFreshEntity(blade);
        menu.broadcastChanges();
        helper.assertTrue(menu.isDeployed() && !menu.getSlot(0).mayPickup(player)
                        && !menu.getSlot(1).mayPlace(new ItemStack(Items.IRON_SWORD)),
                "Sword slots must lock while the blades are out");
        helper.assertTrue(menu.quickMoveStack(player, 0).isEmpty(), "Shift-click must not take a sword out while locked");
        blade.discard();
        menu.broadcastChanges();
        helper.assertTrue(!menu.isDeployed() && menu.getSlot(0).mayPickup(player), "Sword slots must unlock once the blades are gone");

        // Another stack in that hand, or another hotbar slot selected, closes the menu.
        player.setItemInHand(InteractionHand.MAIN_HAND, second);
        helper.assertTrue(!menu.stillValid(player), "Another pouch in hand must close the menu");
        player.setItemInHand(InteractionHand.MAIN_HAND, first);
        helper.assertTrue(menu.stillValid(player), "The same pouch back in hand keeps the menu");
        player.getInventory().selected = 1;
        helper.assertTrue(!menu.stillValid(player), "Selecting another hotbar slot must close the menu");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_pseudo_meteor")
    public static void pseudoMeteorCallsMeteorsAroundThePosition(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "pseudo-meteor-caster");
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        pseudoMeteor(Map.of(POSITION, vector(center), POWER, 1.0, NUMBER, 3.0)).execute(new SpellContext().setPlayer(player));
        List<EntityPseudoMeteor> meteors = helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class,
                new AABB(center, center).inflate(8));
        meteors.sort(Comparator.comparingInt(EntityPseudoMeteor::getDelay));
        try {
            helper.assertTrue(meteors.size() == 3, "Three meteors expected, got " + meteors.size());
            helper.assertTrue(meteors.get(0).getDelay() == 10 && meteors.get(1).getDelay() == 15 && meteors.get(2).getDelay() == 20,
                    "Meteors must start to fall half a second after the cast, then every 5 ticks");
            Vec3 first = meteors.get(0).getTarget();
            helper.assertTrue(near(first.x, center.x) && near(first.z, center.z) && near(first.y, center.y),
                    "The first meteor must land on the ground at the centre: " + first);
            for (EntityPseudoMeteor meteor : meteors) {
                Vec3 target = meteor.getTarget();
                helper.assertTrue(Math.hypot(target.x - center.x, target.z - center.z) <= 4.0 + EPSILON,
                        "Meteors must land within 4 blocks: " + target);
                helper.assertTrue(meteor.getStart().y > target.y + 20, "Meteors must fall from the sky");
            }
        } finally {
            meteors.forEach(EntityPseudoMeteor::discard);
        }
        helper.succeed();
    }

    /**
     * The meteors go after the hostile creatures near the position, nearest first and in turn, the first one too. A
     * meteor's landing spot follows its creature until the meteor starts to fall and then stays, and a creature in the
     * air is met at its height. Both husks are hit in the end.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_pseudo_meteor_chase", timeoutTicks = 200)
    public static void pseudoMeteorChasesHostileCreatures(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "pseudo-meteor-chase");
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        var walker = tough(husk(helper, new BlockPos(3, 0, 2), false));
        var flier = tough(husk(helper, new Vec3(1.5, 3.0, 2.5), false));
        flier.setNoGravity(true);
        pseudoMeteor(Map.of(POSITION, vector(center), POWER, 1.0, NUMBER, 4.0)).execute(new SpellContext().setPlayer(player));
        List<EntityPseudoMeteor> meteors = helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class,
                new AABB(center, center).inflate(8));
        meteors.sort(Comparator.comparingInt(EntityPseudoMeteor::getDelay));
        helper.assertTrue(meteors.size() == 4, "Four meteors expected, got " + meteors.size());
        // The walker is nearer: the first and third meteors go after it, the second and fourth after the flier.
        EntityPseudoMeteor first = meteors.get(0);
        EntityPseudoMeteor last = meteors.get(2);
        helper.assertTrue(first.getTarget().distanceTo(walker.position()) < EPSILON
                        && meteors.get(1).getTarget().distanceTo(flier.position()) < EPSILON
                        && last.getTarget().distanceTo(walker.position()) < EPSILON
                        && meteors.get(3).getTarget().distanceTo(flier.position()) < EPSILON,
                "The meteors must go after the husks, nearest first and in turn");
        Vec3 firstSpot = helper.absoluteVec(new Vec3(3.5, 0.0, 0.5));
        Vec3 lastSpot = helper.absoluteVec(new Vec3(4.5, 0.0, 4.5));
        helper.startSequence()
                .thenExecuteAfter(2, () -> walker.teleportTo(firstSpot.x, firstSpot.y, firstSpot.z))
                .thenExecuteAfter(2, () -> helper.assertTrue(first.getTarget().distanceTo(firstSpot) < EPSILON
                                && last.getTarget().distanceTo(firstSpot) < EPSILON,
                        "Waiting meteors must follow the husk: " + first.getTarget()))
                // The walker's first meteor starts to fall 10 ticks after the cast, its second one 20 ticks after it.
                .thenExecuteAfter(9, () -> walker.teleportTo(lastSpot.x, lastSpot.y, lastSpot.z))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(first.getTarget().distanceTo(firstSpot) < EPSILON,
                            "A falling meteor must keep its landing spot: " + first.getTarget());
                    helper.assertTrue(last.getTarget().distanceTo(lastSpot) < EPSILON,
                            "A waiting meteor must keep following: " + last.getTarget());
                })
                .thenWaitUntil(() -> helper.assertTrue(meteors.stream().allMatch(EntityPseudoMeteor::isRemoved), "Meteors still falling"))
                .thenExecute(() -> {
                    helper.assertTrue(flier.getHealth() < TOUGH_HEALTH, "The husk in the air must be hit at its height");
                    helper.assertTrue(walker.getHealth() < TOUGH_HEALTH, "The walking husk must be hit where it went");
                })
                .thenSucceed();
    }

    /** The meteors go after any creature only with Indiscriminate; otherwise they leave a cow alone. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_pseudo_meteor_any")
    public static void pseudoMeteorGoesAfterAnyCreatureOnlyWhenIndiscriminate(GameTestHelper helper) throws Exception {
        var player = caster(helper, new BlockPos(0, 0, 4), "pseudo-meteor-any");
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(3, 0, 2));
        AABB area = new AABB(center, center).inflate(8);
        try {
            pseudoMeteor(Map.of(POSITION, vector(center), POWER, 1.0, NUMBER, 3.0)).execute(new SpellContext().setPlayer(player));
            List<EntityPseudoMeteor> spared = helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class, area);
            helper.assertTrue(spared.size() == 3 && spared.stream().noneMatch(meteor -> meteor.getTarget().distanceTo(cow.position()) < EPSILON),
                    "Without Indiscriminate no meteor may go after the cow");
            spared.forEach(EntityPseudoMeteor::discard);

            pseudoMeteor(Map.of(POSITION, vector(center), POWER, 1.0, NUMBER, 3.0, PsitweaksSpellParams.INDISCRIMINATE, 1.0))
                    .execute(new SpellContext().setPlayer(player));
            List<EntityPseudoMeteor> chasing = helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class, area,
                    meteor -> !meteor.isRemoved());
            chasing.sort(Comparator.comparingInt(EntityPseudoMeteor::getDelay));
            helper.assertTrue(chasing.size() == 3 && chasing.stream().allMatch(meteor -> meteor.getTarget().distanceTo(cow.position()) < EPSILON),
                    "With Indiscriminate every meteor must go after the cow");
        } finally {
            helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class, area).forEach(EntityPseudoMeteor::discard);
        }
        helper.succeed();
    }

    /** The meteors look 6 blocks around the position for one or two meteors, 0.4 more for each meteor beyond two. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_pseudo_meteor_range")
    public static void pseudoMeteorLooksFartherWithMoreMeteors(GameTestHelper helper) throws Exception {
        helper.assertTrue(near(PieceTrickPseudoMeteor.aimRange(1), 6) && near(PieceTrickPseudoMeteor.aimRange(2), 6)
                        && near(PieceTrickPseudoMeteor.aimRange(7), 8) && near(PieceTrickPseudoMeteor.aimRange(12), 10)
                        && near(PieceTrickPseudoMeteor.aimRange(16), 11.6),
                "The search must reach 6 blocks for two meteors, 10 for twelve and 11.6 for sixteen");
        var player = caster(helper, new BlockPos(0, 0, 4), "pseudo-meteor-range");
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        // About 8 blocks from the position: beyond two meteors' reach, within twelve meteors'.
        var husk = husk(helper, new Vec3(2.5, 0.0, 10.5), false);
        AABB area = new AABB(center, center).inflate(12);
        try {
            pseudoMeteor(Map.of(POSITION, vector(center), POWER, 1.0, NUMBER, 2.0)).execute(new SpellContext().setPlayer(player));
            List<EntityPseudoMeteor> few = helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class, area);
            helper.assertTrue(few.size() == 2 && few.stream().noneMatch(meteor -> meteor.getTarget().distanceTo(husk.position()) < EPSILON),
                    "Two meteors must not reach a husk 8 blocks away");
            few.forEach(EntityPseudoMeteor::discard);

            pseudoMeteor(Map.of(POSITION, vector(center), POWER, 1.0, NUMBER, 12.0)).execute(new SpellContext().setPlayer(player));
            List<EntityPseudoMeteor> many = helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class, area,
                    meteor -> !meteor.isRemoved());
            helper.assertTrue(many.size() == 12 && many.stream().allMatch(meteor -> meteor.getTarget().distanceTo(husk.position()) < EPSILON),
                    "Twelve meteors must reach a husk 8 blocks away");
        } finally {
            helper.getLevel().getEntitiesOfClass(EntityPseudoMeteor.class, area).forEach(EntityPseudoMeteor::discard);
            husk.discard();
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void pseudoMeteorBurnsWhatItHits(GameTestHelper helper) {
        var player = caster(helper, new BlockPos(0, 0, 4), "meteor-caster");
        var hit = husk(helper, new BlockPos(2, 0, 2), false);
        var spared = husk(helper, new BlockPos(4, 0, 4), false);
        Vec3 target = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        var meteor = new EntityPseudoMeteor(helper.getLevel(), target.add(0, 8, 0), target, 0);
        meteor.configure(player, false, 9.0F, CombatSpellHelper.DEFAULT_SPELL_COLOR);
        helper.getLevel().addFreshEntity(meteor);
        helper.succeedWhen(() -> {
            helper.assertTrue(hit.getHealth() < 20 - 7, "The husk under the meteor must be hit, health " + hit.getHealth());
            helper.assertTrue(hit.getRemainingFireTicks() > 0, "The husk under the meteor must burn");
            helper.assertTrue(meteor.isRemoved(), "The meteor must be gone after landing");
            helper.assertTrue(near(spared.getHealth(), 20) && spared.getRemainingFireTicks() <= 0,
                    "A husk 2.7 blocks away must be outside the blast");
            helper.assertTrue(player.isAlive(), "Caster gone");
        });
    }

    /**
     * マイクロブラックホールは魔法式オブジェクト（目印型、常駐魔法式ではない）で、耐久値は 150 × 事象干渉力（時間では減らない）。
     * 崩壊する前に耐久値が尽きると、何も押し潰さずに消える。
     */
    @GameTest(template = TEMPLATE, batch = BLACK_HOLE_BATCH + "_integrity", timeoutTicks = 120)
    public static void microBlackHoleIsASpellGramObjectWithIntegrity(GameTestHelper helper) throws Exception {
        wallIn(helper);
        // 魔法式オブジェクトは術者を ID で引き直すので、ワールドにいるプレイヤーで唱える（FakePlayer だとすぐ消える）。
        ServerPlayer player = GameTestPlayers.inLevel(helper, "black_hole_integrity_caster", new Vec3(0.5, 0.0, 4.5));
        var husk = tough(husk(helper, new BlockPos(2, 0, 2), true));
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.5, 2.5));
        microBlackHole(Map.of(POSITION, vector(center), POWER, 1.0, RADIUS, 16.0)).execute(new SpellContext().setPlayer(player));
        var wells = helper.getLevel().getEntitiesOfClass(EntityMicroBlackHole.class, GameTestBounds.of(helper).inflate(4));
        helper.assertTrue(wells.size() == 1, "One black hole expected, found " + wells.size());
        EntityMicroBlackHole well = wells.get(0);
        float expected = com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIntegrity.initial(
                EntityMicroBlackHole.BASE_INTEGRITY, player, 1.0D);
        helper.assertTrue(com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIndex.all(helper.getLevel(),
                        com.moratan251.psitweaks.common.entities.SpellGram.SpellGramObject.class).contains(well) && !well.isResident(),
                "The black hole must be a SpellGram object that is not resident");
        helper.assertTrue(Math.abs(well.getIntegrity() - expected) < 1.0E-3F,
                "The integrity must be 150 x interference, expected " + expected + ", was " + well.getIntegrity());
        helper.startSequence()
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(!well.isEnded(), "The black hole must still be there before collapsing");
                    helper.assertTrue(Math.abs(well.getIntegrity() - expected) < 1.0E-3F,
                            "The integrity must not wear away over time, was " + well.getIntegrity());
                    well.reduceIntegrity(expected * 2.0F);
                    helper.assertTrue(well.isEnded(), "Running out of integrity must end the black hole");
                })
                .thenExecuteAfter(50, () -> helper.assertTrue(near(husk.getHealth(), TOUGH_HEALTH),
                        "A black hole that ended before collapsing must crush nothing, health " + husk.getHealth()))
                .thenExecute(() -> GameTestPlayers.remove(helper, player))
                .thenSucceed();
    }

    /**
     * マイクロブラックホールは生物を引き寄せて振り回し、最後に中心へ呑み込んでから押し潰す。振り回す向きと回り込みでの向きの変化は
     * ランダムで、5×5 の区画では壁にも当たるので、ある時点の位置ではなく、期間中に生物が動いた距離と、呑み込む間に中心へ最も近づいた
     * 距離で確かめる。
     */
    @GameTest(template = TEMPLATE, batch = BLACK_HOLE_BATCH + "_pull", timeoutTicks = EntityMicroBlackHole.CHARGE_TICKS + 100)
    public static void microBlackHolePullsInThenCrushes(GameTestHelper helper) throws Exception {
        // ブラックホールは魔法式オブジェクト（術者を ID で引き直す）なので、ワールドにいるプレイヤーで唱える。
        wallIn(helper);
        ServerPlayer player = GameTestPlayers.inLevel(helper, "black_hole_caster", new Vec3(0.5, 0.0, 4.5));
        // 30 + 25 x Power would nearly kill a plain husk, so give it room to show the collapse hits only once.
        var husk = tough(husk(helper, new BlockPos(4, 0, 2), true));
        husk.getAttribute(Attributes.ARMOR).setBaseValue(20.0);
        Vec3 start = husk.position();
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.5, 2.5));
        microBlackHole(Map.of(POSITION, vector(center), POWER, 1.0, RADIUS, 16.0)).execute(new SpellContext().setPlayer(player));
        // 期間中に、置いた位置から水平に最も離れた距離と、呑み込む間（崩壊の前の SWALLOW_TICKS tick）に体の中心が穴の中心へ最も近づいた距離。
        double[] farthest = {0.0};
        double[] closest = {Double.MAX_VALUE};
        helper.onEachTick(() -> {
            Vec3 at = husk.position();
            farthest[0] = Math.max(farthest[0], Math.hypot(at.x - start.x, at.z - start.z));
            var holes = helper.getLevel().getEntitiesOfClass(EntityMicroBlackHole.class, GameTestBounds.of(helper).inflate(4));
            if (!holes.isEmpty() && EntityMicroBlackHole.isSwallowing(holes.get(0).tickCount)) {
                closest[0] = Math.min(closest[0], husk.getBoundingBox().getCenter().distanceTo(center));
            }
        });
        helper.startSequence()
                .thenExecuteAfter(15, () -> helper.assertTrue(near(husk.getHealth(), TOUGH_HEALTH), "No damage before the collapse"))
                .thenWaitUntil(() -> helper.assertTrue(husk.getHealth() < TOUGH_HEALTH - 27.5F + EPSILON,
                        "The collapse must crush through armor for at least half of 30 + 25 x Power, health " + husk.getHealth()))
                .thenExecute(() -> {
                    helper.assertTrue(farthest[0] >= 2.0,
                            "The black hole must drag the husk around: it moved at most " + farthest[0] + " blocks from where it stood");
                    helper.assertTrue(closest[0] <= 1.0,
                            "The black hole must swallow the husk before collapsing: it came " + closest[0] + " blocks from the centre at best");
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityMicroBlackHole.class,
                        GameTestBounds.of(helper).inflate(4)).isEmpty(), "The black hole must close after collapsing"))
                .thenExecute(() -> helper.assertTrue(player.isAlive() && husk.getHealth() > TOUGH_HEALTH - 55 - EPSILON,
                        "The collapse hits once, health " + husk.getHealth()))
                .thenExecute(() -> GameTestPlayers.remove(helper, player))
                .thenSucceed();
    }

    /**
     * マイクロブラックホールが打ち消すのは、生物にかかっている重力だけ。重力のない生物（NoGravity）は持ち上げない（1.21.1 の
     * {@code getGravity} と同じ）。穴の中心の高さに浮かせた生物の体の中心が、中心より上へずれていかないことで確かめる。直す前は
     * 平均 0.3 ブロック、最大 0.6 ブロック上へずれた（重力のある生物は平均 0.05 ブロック）。
     */
    @GameTest(template = TEMPLATE, batch = BLACK_HOLE_BATCH + "_no_gravity", timeoutTicks = 120)
    public static void microBlackHoleDoesNotLiftCreaturesWithoutGravity(GameTestHelper helper) throws Exception {
        wallIn(helper);
        ServerPlayer player = GameTestPlayers.inLevel(helper, "black_hole_no_gravity_caster", new Vec3(0.5, 0.0, 4.5));
        // 体の中心が穴の中心（高さ 1.5）にくる、重力のない、動き回らないハスク。
        var husk = husk(helper, new Vec3(1.0, 1.5 - EntityType.HUSK.getHeight() * 0.5, 2.5), true);
        husk.setNoGravity(true);
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.5, 2.5));
        microBlackHole(Map.of(POSITION, vector(center), POWER, 1.0, RADIUS, 16.0)).execute(new SpellContext().setPlayer(player));
        // 5〜80 tick 目に、体の中心が穴の中心より上にずれた最大と合計。
        double[] rise = {Double.NEGATIVE_INFINITY, 0.0};
        int[] ticks = {0};
        helper.onEachTick(() -> {
            ticks[0]++;
            if (ticks[0] >= 5 && ticks[0] <= 80) {
                double above = CombatSpellHelper.center(husk).y - center.y;
                rise[0] = Math.max(rise[0], above);
                rise[1] += above;
            }
        });
        helper.runAfterDelay(85, () -> {
            double average = rise[1] / 76.0;
            GameTestPlayers.remove(helper, player);
            helper.assertTrue(average < 0.15 && rise[0] < 0.3,
                    "A creature without gravity must not be lifted: it rose " + average + " on average and "
                            + rise[0] + " at most above the centre");
            helper.succeed();
        });
    }

    /**
     * マイクロブラックホールの吸引は重力に似せてあり、端ほど弱い（届く距離の半分のところより弱い）。中心では 0 で、最後に呑み込むときは
     * 強まる。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void microBlackHolePullIsWeakerTowardsTheEdge(GameTestHelper helper) {
        for (double reach : new double[] {16.0, 24.0, 32.0}) {
            double edge = EntityMicroBlackHole.pullAcceleration(reach, reach, 0);
            double half = EntityMicroBlackHole.pullAcceleration(reach / 2.0, reach, 0);
            helper.assertTrue(edge > 0.0 && edge < half * 0.8,
                    "Reach " + reach + ": the edge must pull clearly weaker than halfway in, edge " + edge + ", halfway " + half);
            helper.assertTrue(EntityMicroBlackHole.pullAcceleration(0.0, reach, 0) == 0.0,
                    "Reach " + reach + ": nothing pulls at the very centre, so creatures pass through it");
            int swallowing = EntityMicroBlackHole.CHARGE_TICKS - EntityMicroBlackHole.SWALLOW_TICKS;
            helper.assertTrue(EntityMicroBlackHole.pullAcceleration(reach / 2.0, reach, swallowing)
                            > EntityMicroBlackHole.pullAcceleration(reach / 2.0, reach, swallowing - 1),
                    "Reach " + reach + ": the pull must grow stronger when the black hole swallows before the collapse");
        }
        helper.succeed();
    }

    /**
     * 中心のそばでは速さが乗る（端から落ちてくると、中心から 1.5 ブロックのところで 2 ブロック/tick 以上）。端の近くから落ちてきた生物は、
     * 回り込みで 1 割速くなるだけで範囲の外まで飛んでいく。勢いの下限で回っている生物は、同じだけ速くなっても範囲の中に残る。
     */
    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void microBlackHoleFlingsCreaturesThatFellFromTheEdge(GameTestHelper helper) {
        double close = 1.5;
        double boost = 1.1;
        helper.assertTrue(1.0 + EntityMicroBlackHole.SLINGSHOT_MAX > boost && 1.0 + EntityMicroBlackHole.SLINGSHOT_MIN < 1.0,
                "A slingshot must be able to speed a creature up by 10% and also slow it down");
        for (double reach : new double[] {16.0, 24.0, 32.0}) {
            double closeDepth = EntityMicroBlackHole.depth(close, reach);
            helper.assertTrue(Math.sqrt(2.0 * closeDepth) >= 2.0,
                    "Reach " + reach + ": a creature falling from the edge must pass the centre at 2 blocks/tick or more, got "
                            + Math.sqrt(2.0 * closeDepth));
            double fromEdge = boost * boost * (closeDepth - EntityMicroBlackHole.depth(0.9 * reach, reach)) - closeDepth;
            helper.assertTrue(fromEdge > 0.0,
                    "Reach " + reach + ": a creature that fell from near the edge must fly out after a 10% slingshot, energy " + fromEdge);
            double swinging = boost * boost
                    * (closeDepth - EntityMicroBlackHole.depth(EntityMicroBlackHole.SWING_FLOOR * reach, reach)) - closeDepth;
            helper.assertTrue(swinging < 0.0,
                    "Reach " + reach + ": a creature swinging at the lowest energy must stay inside after a 10% slingshot, energy "
                            + swinging);
        }
        helper.succeed();
    }

    /**
     * 半径は 16〜32 に収める。吸引はその半径まで届き、崩壊で押し潰すのは半径の 3 割。
     */
    @GameTest(template = TEMPLATE, batch = BLACK_HOLE_BATCH + "_radius", timeoutTicks = 40)
    public static void microBlackHoleKeepsItsRadiusWithin16To32(GameTestHelper helper) throws Exception {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "black_hole_radius_caster", new Vec3(0.5, 0.0, 4.5));
        Runnable cleanup = () -> GameTestPlayers.remove(helper, player);
        microBlackHole(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(1.5, 1.5, 1.5))), POWER, 1.0, RADIUS, 3.0))
                .execute(new SpellContext().setPlayer(player));
        microBlackHole(Map.of(POSITION, vector(helper.absoluteVec(new Vec3(3.5, 1.5, 3.5))), POWER, 1.0, RADIUS, 40.0))
                .execute(new SpellContext().setPlayer(player));
        guarded(cleanup, () -> {
            List<Float> radii = helper.getLevel().getEntitiesOfClass(EntityMicroBlackHole.class, GameTestBounds.of(helper).inflate(4)).stream()
                    .map(EntityMicroBlackHole::getRadius).sorted().toList();
            helper.assertTrue(radii.equals(List.of(16.0F, 32.0F)), "Radius 3 and 40 must become 16 and 32, got " + radii);
            for (EntityMicroBlackHole well : helper.getLevel().getEntitiesOfClass(EntityMicroBlackHole.class, GameTestBounds.of(helper).inflate(4))) {
                helper.assertTrue(Math.abs(well.getCollapseRadius() - well.getRadius() * 0.3) < 1.0E-4,
                        "The collapse must crush within 0.3 x radius, got " + well.getCollapseRadius() + " for " + well.getRadius());
            }
        }).run();
        cleanup.run();
        helper.succeed();
    }

    /**
     * 引き寄せた生物を中心に吸い付かせない。勢いのまま中心を通り過ぎては引き戻され、呑み込みが始まるまで振り回され続ける
     * （スイングバイ）。試験場は狭いので、ハスクは障壁に当たりながら回り続ける。平均の速さで確かめる。
     */
    @GameTest(template = TEMPLATE, batch = BLACK_HOLE_BATCH + "_swing", timeoutTicks = EntityMicroBlackHole.CHARGE_TICKS + 100)
    public static void microBlackHoleKeepsCreaturesMoving(GameTestHelper helper) throws Exception {
        wallIn(helper);
        ServerPlayer player = GameTestPlayers.inLevel(helper, "black_hole_swing_caster", new Vec3(0.5, 0.0, 4.5));
        var husk = tough(husk(helper, new BlockPos(4, 0, 2), true));
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.5, 2.5));
        microBlackHole(Map.of(POSITION, vector(center), POWER, 1.0, RADIUS, 16.0)).execute(new SpellContext().setPlayer(player));
        int swallow = EntityMicroBlackHole.CHARGE_TICKS - EntityMicroBlackHole.SWALLOW_TICKS;
        int lateFrom = swallow - 50;
        // [0] 経過 tick、[1] 前の tick の位置 x、[2] z、[3][4] 40 tick 目から呑み込みの手前までの水平移動の合計と tick 数、[5][6] 終わりの 50 tick の分
        double[] track = {0.0, husk.getX(), husk.getZ(), 0.0, 0.0, 0.0, 0.0};
        helper.onEachTick(() -> {
            int tick = (int) track[0]++;
            double moved = Math.hypot(husk.getX() - track[1], husk.getZ() - track[2]);
            track[1] = husk.getX();
            track[2] = husk.getZ();
            if (tick < 40 || tick >= swallow - 2) {
                return;
            }
            track[3] += moved;
            track[4]++;
            if (tick >= lateFrom) {
                track[5] += moved;
                track[6]++;
            }
        });
        Runnable cleanup = () -> GameTestPlayers.remove(helper, player);
        helper.runAfterDelay(swallow, guarded(cleanup, () -> {
            double speed = track[3] / Math.max(1.0, track[4]);
            double lateSpeed = track[5] / Math.max(1.0, track[6]);
            helper.assertTrue(speed >= 0.15, "The husk must keep being swung around instead of sticking to the centre,"
                    + " average speed " + speed + " blocks/tick");
            helper.assertTrue(lateSpeed >= 0.15, "The husk must still be swung around just before the black hole swallows,"
                    + " average speed " + lateSpeed + " blocks/tick");
            cleanup.run();
            helper.succeed();
        }));
    }

    /**
     * A Meteor Line night placed directly. The trick keeps the radius within 16 to 32, which would reach far beyond a test
     * structure, so the tests of how the night strikes place smaller nights; the trick's own range is checked by
     * {@link #meteorLineKeepsTheRadiusWithinItsRange}.
     */
    /**
     * 中心が {@code center} の流星群の夜（台帳から）。夜のエンティティ（核）は球のてっぺんにあるので、エンティティの位置ではなく
     * 球の中心で探す。
     */
    private static List<EntityMeteorLineNight> nightsAround(ServerLevel level, Vec3 center) {
        return SpellGramIndex.all(level, EntityMeteorLineNight.class).stream()
                .filter(night -> night.getCenter().distanceToSqr(center) <= 0.25).toList();
    }

    private static EntityMeteorLineNight night(GameTestHelper helper, LivingEntity caster, Vec3 center, double radius) {
        EntityMeteorLineNight night = new EntityMeteorLineNight(helper.getLevel(), center, radius);
        night.configure(caster, AttackRules.Options.DEFAULT);
        helper.getLevel().addFreshEntity(night);
        return night;
    }

    /** Runs {@code step}; if it fails, cleans up first and then fails the test. */
    private static Runnable guarded(Runnable cleanup, CastAction step) {
        return () -> {
            try {
                step.run();
            } catch (SpellRuntimeException failure) {
                cleanup.run();
                throw new GameTestAssertException("Casting failed: " + failure.getMessage());
            } catch (RuntimeException | Error failure) {
                cleanup.run();
                throw failure;
            }
        };
    }

    @GameTest(template = TEMPLATE, batch = BATCH)
    public static void meteorLineTakesAnOptionalPositiveRadius(GameTestHelper helper) throws Exception {
        Vector3 at = vector(helper.absoluteVec(new Vec3(2.5, 0.0, 2.5)));
        int[] stats = stats(meteorLine(Map.of(POSITION, at)));
        helper.assertTrue(stats[0] == 1400 && stats[1] == 12_500, "Meteor Line must cost 1400 / 12500, got " + stats[0] + "/" + stats[1]);
        helper.assertTrue(compileError(() -> stats(meteorLine(Map.of(POSITION, at, RADIUS, 4.0)))) == null,
                "A positive radius must compile");
        helper.assertTrue(SpellCompilationException.NON_POSITIVE_VALUE.equals(compileError(
                () -> stats(meteorLine(Map.of(POSITION, at, RADIUS, 0.0))))), "A radius of 0 must not compile");
        helper.succeed();
    }

    /** The trick keeps the night's radius within 16 to 32, and uses 16 when the radius is left out. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_radius")
    public static void meteorLineKeepsTheRadiusWithinItsRange(GameTestHelper helper) throws Exception {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_radius_caster", new Vec3(0.5, 0.0, 0.5));
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.0, 2.5));
        // {given radius (0 = left out), expected radius}
        double[][] cases = {{0.0, MeteorLineTuning.MIN_RADIUS}, {5.0, MeteorLineTuning.MIN_RADIUS}, {20.0, 20.0},
                {40.0, MeteorLineTuning.MAX_RADIUS}};
        try {
            for (double[] radiusCase : cases) {
                Map<String, Object> values = new HashMap<>();
                values.put(POSITION, vector(center));
                if (radiusCase[0] > 0.0) {
                    values.put(RADIUS, radiusCase[0]);
                }
                meteorLine(values).execute(new SpellContext().setPlayer(player));
                List<EntityMeteorLineNight> nights = nightsAround(level, center);
                helper.assertTrue(nights.size() == 1, "One night expected, found " + nights.size());
                // End it before it ticks, so a night this wide never rains on other tests.
                double radius = nights.get(0).getRadius();
                nights.get(0).end(SpellGramObject.EndReason.DISPELLED);
                helper.assertTrue(near(radius, radiusCase[1]), "A radius of " + radiusCase[0] + " must become "
                        + radiusCase[1] + ", got " + radius);
            }
            helper.succeed();
        } finally {
            GameTestPlayers.remove(helper, player);
        }
    }

    /**
     * The night aims a streak at every creature inside it that the caster may harm. The caster, the caster's pet, a team
     * mate and a husk outside the night are left alone. Each Meteor Line test has a batch of its own, so its streaks
     * never reach another test's creatures.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line", timeoutTicks = 200)
    public static void meteorLineStrikesOnlyTargetsInsideTheNight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        boolean pvp = level.getServer().isPvpAllowed();
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_caster", new Vec3(1.0, 0.0, 1.0));
        Husk target = husk(helper, new Vec3(2.5, 0.0, 1.0), false);
        Husk mate = husk(helper, new Vec3(2.5, 0.0, 2.5), false);
        Husk outside = husk(helper, new Vec3(4.5, 0.0, 4.5), false);
        Wolf pet = GameTestPlayers.pet(helper, player.getUUID(), new Vec3(1.0, 0.0, 2.5));
        PlayerTeam team = GameTestPlayers.team(helper, "meteor_line_team", false, player.getScoreboardName(), mate.getScoreboardName());
        float playerHealth = player.getHealth();
        float mateHealth = mate.getHealth();
        float outsideHealth = outside.getHealth();
        float petHealth = pet.getHealth();
        // A night of radius 2 holds the caster, the target, the mate and the pet; the outside husk is 4.2 blocks away.
        Vec3 center = helper.absoluteVec(new Vec3(1.5, 1.0, 1.5));
        Runnable cleanup = () -> {
            GameTestPlayers.removeTeam(helper, team);
            GameTestPlayers.remove(helper, player);
            level.getServer().setPvpAllowed(pvp);
        };
        // Cast once the player's join invulnerability is over, with PvP on, so only the trick's own rule spares the caster.
        helper.runAfterDelay(61, guarded(cleanup, () -> {
            level.getServer().setPvpAllowed(true);
            night(helper, player, center, 2.0);
        }));
        helper.runAfterDelay(61 + MeteorLineTuning.TOTAL_TICKS + 2, guarded(cleanup, () -> {
            helper.assertTrue(!target.isAlive(), "The husk inside the night must fall");
            helper.assertTrue(outside.isAlive() && near(outside.getHealth(), outsideHealth), "The husk outside the night must be spared");
            helper.assertTrue(player.isAlive() && near(player.getHealth(), playerHealth), "The caster must be spared");
            helper.assertTrue(pet.isAlive() && near(pet.getHealth(), petHealth), "The caster's pet must be spared");
            helper.assertTrue(mate.isAlive() && near(mate.getHealth(), mateHealth), "The caster's team mate must be spared");
            cleanup.run();
            helper.succeed();
        }));
    }

    /** Streaks pass through blocks without breaking them, so a roof gives no cover. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_roof", timeoutTicks = 200)
    public static void meteorLineReachesUnderARoof(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_roof_caster", new Vec3(0.5, 0.0, 0.5));
        // The roof covers every star: with the centre 1 block up, the lowest stars of a radius-3 night sit 2.3 blocks up.
        List<BlockPos> roof = new ArrayList<>();
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                BlockPos pos = new BlockPos(x, 2, z);
                helper.setBlock(pos, Blocks.STONE);
                roof.add(pos);
            }
        }
        Husk husk = husk(helper, new Vec3(2.5, 0.0, 2.5), false);
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.0, 2.5));
        Runnable cleanup = () -> GameTestPlayers.remove(helper, player);
        night(helper, player, center, 3.0);
        helper.runAfterDelay(MeteorLineTuning.TOTAL_TICKS + 2, guarded(cleanup, () -> {
            helper.assertTrue(!husk.isAlive(), "The husk under the roof must fall");
            for (BlockPos pos : roof) {
                helper.assertBlockPresent(Blocks.STONE, pos);
            }
            cleanup.run();
            helper.succeed();
        }));
    }

    /**
     * However long a streak stays, it hits a creature only once: a creature that never falls (like a target dummy) is
     * not hit again every tick, which flooded the client with hurt sounds.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_once", timeoutTicks = 100)
    public static void meteorLineStreakHitsAnUndyingCreatureOnce(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_once_caster", new Vec3(0.5, 0.0, 0.5));
        int[] hits = {0};
        Husk dummy = new Husk(EntityType.HUSK, level) {
            @Override
            public boolean hurt(DamageSource source, float amount) {
                hits[0]++;
                return true;
            }
        };
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        dummy.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        dummy.setNoAi(true);
        level.addFreshEntity(dummy);
        Vec3 body = CombatSpellHelper.center(dummy);
        EntityMeteorLineBeam beam = new EntityMeteorLineBeam(level, body.add(0.0, 3.0, 0.0), body.add(0.0, -1.0, 0.0));
        beam.configure(player, AttackRules.Options.DEFAULT, MeteorLineTuning.DAMAGE, CombatSpellHelper.DEFAULT_SPELL_COLOR);
        level.addFreshEntity(beam);
        helper.runAfterDelay(MeteorLineTuning.BEAM_TICKS + 4, () -> {
            try {
                helper.assertTrue(hits[0] == 1, "One streak must hit a creature that never falls once, hit " + hits[0] + " times");
                helper.succeed();
            } finally {
                beam.discard();
                dummy.discard();
                GameTestPlayers.remove(helper, player);
            }
        });
    }

    /** A streak brings the creature down to 1 health before it hits, so a creature with a million health falls to one streak. */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_health", timeoutTicks = 100)
    public static void meteorLineStreakFellsACreatureWithAMillionHealth(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_health_caster", new Vec3(0.5, 0.0, 0.5));
        // The maximum health attribute stops at 1024 in vanilla, so the giant reports a bigger one itself, as it would with
        // a mod that raises the cap.
        final float health = 1_000_000.0F;
        Husk giant = new Husk(EntityType.HUSK, level) {
            @Override
            public double getAttributeValue(Attribute attribute) {
                return attribute == Attributes.MAX_HEALTH ? health : super.getAttributeValue(attribute);
            }
        };
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 0.0, 2.5));
        giant.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        giant.setNoAi(true);
        giant.setHealth(health);
        if (giant.getHealth() < health) {
            GameTestPlayers.remove(helper, player);
            throw new GameTestAssertException("The giant must start with a million health, got " + giant.getHealth());
        }
        level.addFreshEntity(giant);
        Vec3 body = CombatSpellHelper.center(giant);
        EntityMeteorLineBeam beam = new EntityMeteorLineBeam(level, body.add(0.0, 3.0, 0.0), body.add(0.0, -1.0, 0.0));
        beam.configure(player, AttackRules.Options.DEFAULT, MeteorLineTuning.DAMAGE, CombatSpellHelper.DEFAULT_SPELL_COLOR);
        level.addFreshEntity(beam);
        helper.runAfterDelay(MeteorLineTuning.BEAM_TICKS + 4, () -> {
            try {
                helper.assertTrue(!giant.isAlive(), "One streak must fell a creature with a million health, health "
                        + giant.getHealth());
                helper.succeed();
            } finally {
                beam.discard();
                giant.discard();
                GameTestPlayers.remove(helper, player);
            }
        });
    }

    /**
     * When many creatures are inside, a volley aims at no more than {@link MeteorLineTuning#AIMED_PER_VOLLEY} of them, so
     * the aimed streaks rain down over the whole second; every creature still falls.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_spread", timeoutTicks = 200)
    public static void meteorLineSpreadsAimedStreaksOverTheVolleys(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_spread_caster", new Vec3(0.5, 0.0, 2.5));
        List<Husk> husks = new ArrayList<>();
        for (int x = 0; x < 5; x++) {
            husks.add(husk(helper, new Vec3(x + 0.5, 0.0, 0.5), false));
            husks.add(husk(helper, new Vec3(x + 0.5, 0.0, 4.5), false));
        }
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.0, 2.5));
        Runnable cleanup = () -> GameTestPlayers.remove(helper, player);
        night(helper, player, center, 3.0);
        List<EntityMeteorLineNight> nights = nightsAround(level, center);
        if (nights.size() != 1) {
            cleanup.run();
            throw new GameTestAssertException("The night must be in the SpellGram index, found " + nights.size());
        }
        EntityMeteorLineNight night = nights.get(0);
        int[] firstVolley = {0};
        helper.onEachTick(() -> {
            if (firstVolley[0] == 0) {
                firstVolley[0] = night.getFiredCount();
            }
        });
        helper.runAfterDelay(MeteorLineTuning.TOTAL_TICKS + 2, guarded(cleanup, () -> {
            helper.assertTrue(firstVolley[0] == MeteorLineTuning.AIMED_PER_VOLLEY, "The first volley must aim at "
                    + MeteorLineTuning.AIMED_PER_VOLLEY + " of the 10 husks, fired " + firstVolley[0]);
            helper.assertTrue(husks.stream().noneMatch(Husk::isAlive), "Every husk inside the night must fall");
            cleanup.run();
            helper.succeed();
        }));
    }

    /**
     * The night is a marker SpellGram object: an ordinary attack does not wear it, but once its integrity is worn away
     * through the SpellGram receiver it collapses, and the streaks that are still there vanish with it.
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_integrity", timeoutTicks = 200)
    public static void meteorLineNightCollapsesWhenItsIntegrityRunsOut(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = GameTestPlayers.inLevel(helper, "meteor_integrity_caster", new Vec3(0.5, 0.0, 0.5));
        Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.0, 2.5));
        Runnable cleanup = () -> GameTestPlayers.remove(helper, player);
        night(helper, player, center, 3.0);
        helper.runAfterDelay(MeteorLineTuning.FALL_START + 4, guarded(cleanup, () -> {
            List<EntityMeteorLineNight> nights = nightsAround(level, center);
            helper.assertTrue(nights.size() == 1, "The night must be in the SpellGram index, found " + nights.size());
            EntityMeteorLineNight night = nights.get(0);
            // 夜は球で、核（エンティティ）は球のてっぺん。
            helper.assertTrue(near(night.getY(), center.y + night.getRadius()) && night.contains(center.subtract(0.0, night.getRadius() * 0.8, 0.0))
                            && !night.contains(center.subtract(0.0, night.getRadius() * 1.2, 0.0)),
                    "The night must be a sphere with its core at the top: core y " + night.getY() + ", center y " + center.y);
            List<EntityMeteorLineBeam> beams = night.getBeams();
            helper.assertTrue(!beams.isEmpty(), "Streaks must be falling by now");
            // 耐久値は 400 × 事象干渉力で、時間では減らない。
            float max = night.getMaxIntegrity();
            float integrity = night.getIntegrity();
            float expected = com.moratan251.psitweaks.common.entities.SpellGram.SpellGramIntegrity.initial(
                    MeteorLineTuning.BASE_INTEGRITY, player, 1.0D);
            helper.assertTrue(MeteorLineTuning.BASE_INTEGRITY == 400.0F && night.getTimeShare() == 0.0F
                            && near(max, expected) && near(integrity, max),
                    "The night's integrity must be 400 x interference and not drain over time: " + integrity + " of " + max
                            + ", expected " + expected);
            helper.assertTrue(!night.hurt(level.damageSources().playerAttack(player), 1_000.0F)
                    && near(night.getIntegrity(), integrity), "An ordinary attack must not wear the night");
            helper.assertTrue(night.reduceIntegrity(integrity * 0.5F) && !night.isRemoved(),
                    "Half of the integrity must leave the night standing");
            night.reduceIntegrity(max);
            helper.assertTrue(night.isRemoved(), "The night must collapse when its integrity runs out");
            helper.assertTrue(beams.stream().allMatch(Entity::isRemoved), "The streaks must vanish with the night");
            helper.assertTrue(nightsAround(level, center).isEmpty(), "A collapsed night must leave the index");
        }));
        helper.runAfterDelay(MeteorLineTuning.FALL_START + 10, guarded(cleanup, () -> {
            helper.assertTrue(level.getEntitiesOfClass(EntityMeteorLineBeam.class, new AABB(center, center).inflate(4.0)).isEmpty(),
                    "No streak may fall after the night collapsed");
            cleanup.run();
            helper.succeed();
        }));
    }

    /**
     * 耐久値が尽きた夜が砕け散る演出の通信: 往復で変わらず、受け手は夜が消えたあとでも、種と半径から
     * 夜と同じ星を作れる。
     */
    @GameTest(template = TEMPLATE, batch = BATCH + "_meteor_line_shatter")
    public static void meteorLineNightShatterPayloadKeepsTheNight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EntityMeteorLineNight night = new EntityMeteorLineNight(level, helper.absoluteVec(new Vec3(2.5, 1.0, 2.5)), 20.0);
        var message = new com.moratan251.psitweaks.common.network.MessageMeteorNightShatter(night.getCenter(),
                (float) night.getRadius(), 12.5F, 0.75F, 33.5F, night.getStarSeed(), 0x2040A0);
        var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        com.moratan251.psitweaks.common.network.MessageMeteorNightShatter.STREAM_CODEC.encode(buf, message);
        helper.assertTrue(com.moratan251.psitweaks.common.network.MessageMeteorNightShatter.STREAM_CODEC.decode(buf).equals(message),
                "The shatter payload changed in transit");
        helper.assertTrue(java.util.Arrays.equals(EntityMeteorLineNight.makeStars(night.getStarSeed(), night.getRadius()),
                night.getStars()), "The seed and the radius must give the night's own stars");
        helper.succeed();
    }
}
