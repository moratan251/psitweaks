package com.moratan251.psitweaks.common.entities.combat;

import com.moratan251.psitweaks.common.config.PsitweaksConfig;
import com.moratan251.psitweaks.common.entities.PsitweaksEntities;
import com.moratan251.psitweaks.common.registries.PsitweaksDamageTypes;
import com.moratan251.psitweaks.common.spells.combat.CombatEffects;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import com.moratan251.psitweaks.common.spells.combat.SwordStrikes;
import com.moratan251.psitweaks.mixin.ProjectileInvoker;
import com.moratan251.psitweaks.mixin.ThrownTridentAccessor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import vazkii.psi.api.cad.ICAD;

/**
 * One blade of Trick: Dancing Blades. The blades circle their caster, dart at hostile creatures nearby (spreading
 * over several targets), cut, and come back, a few times each, until they fade.
 * <p>
 * A player caster steers them by gesture (never a fake player such as the Autonomous Caster's, whose blades stay
 * automatic): blades go for the creature the caster looks at; while the caster sneaks they gather close, cut only what
 * comes near and knock down projectiles flying at the caster; letting go of a sneak held for a second fires them along
 * the caster's line of sight, cutting every creature on the way; a left click on empty space with a CAD in hand throws
 * one of them the same way ({@link #throwOne}).
 */
public class EntityDancingBlade extends CombatSpellEntity {
    public static final int LIFETIME = 300;
    public static final int STRIKES = 5;
    private static final double ORBIT_RADIUS = 1.6;
    private static final double SEEK_RANGE = 16.0;
    private static final double STRIKE_SPEED = 1.3;
    private static final double RETURN_SPEED = 1.1;
    private static final int STRIKE_TIMEOUT = 30;
    private static final int REST_TICKS = 6;
    private static final int SPAWN_TICKS = 6;
    /** Orbit radius while the caster sneaks (guarding), and how near a creature must come to be cut then. */
    private static final double GUARD_ORBIT_RADIUS = 1.1;
    private static final double GUARD_REACH = 3.0;
    /** How long a sneak must be held for letting go of it to fire a volley. */
    public static final int VOLLEY_CHARGE = 20;
    private static final double VOLLEY_SPEED = 1.6;
    private static final double VOLLEY_RANGE = 24.0;
    private static final int VOLLEY_STAGGER = 2;
    /** How close to a creature a volleying blade must pass to cut it. */
    private static final double VOLLEY_MARGIN = 0.5;
    /**
     * Guarding blades knock down projectiles flying at the caster (passing within {@link #INTERCEPT_MARGIN} of the
     * caster's body) once they come within {@link #GUARD_REACH} of the caster's center. A projectile moves its whole
     * speed in one tick, so a fast one (a full-power arrow flies 3 blocks a tick) could leap from just outside that reach
     * into the caster between two looks: one due to arrive within {@link #INTERCEPT_DUE_TICKS} ticks is met at the edge of
     * the reach already. {@link #INTERCEPT_SCAN} is how far out the blades look, enough for projectiles up to about
     * 10 blocks a tick.
     */
    private static final double INTERCEPT_SCAN = 12.0;
    private static final double INTERCEPT_DUE_TICKS = 1.5;
    private static final double INTERCEPT_MARGIN = 1.0;
    /** How far off the line of sight a creature may stand and still count as looked at. */
    private static final double LOOK_MARGIN = 0.5;
    /** Blades never stray this far from their caster: they vanish when the caster is gone. */
    private static final double OWNER_SEARCH_RANGE = 64.0;

    public static final byte ORBIT = 0;
    public static final byte STRIKE = 1;
    public static final byte RETURN = 2;
    public static final byte VOLLEY = 3;

    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(EntityDancingBlade.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(EntityDancingBlade.class, EntityDataSerializers.INT);
    /** The sword from the Blade Pouch this blade is: what it looks like and how hard it cuts. */
    private static final EntityDataAccessor<ItemStack> SWORD = SynchedEntityData.defineId(EntityDancingBlade.class, EntityDataSerializers.ITEM_STACK);

    private int index;
    private int count = 1;
    private int launchDelay;
    private int strikesLeft = STRIKES;
    /** Whether the blade goes after any creature, not only hostile ones (server side; blades are never saved). */
    private boolean indiscriminate;
    private int stateTicks;
    private int restTicks;
    @Nullable
    private UUID targetUuid;
    /** Gesture state, followed by every blade on its own from the same caster input (server side). */
    private boolean guarding;
    private int sneakTicks;
    private float gather;
    /** Ticks until a volley set off by letting go of the sneak starts, or -1. */
    private int volleyDelay = -1;
    @Nullable
    private Vec3 volleyAim;
    private Vec3 volleyDirection = Vec3.ZERO;
    private double volleyTravelled;
    private final Set<UUID> volleyHits = new HashSet<>();
    /** Client only: the direction the blade pointed last frame, kept while it barely moves. */
    public Vec3 renderFacing = new Vec3(0.0, 0.0, 1.0);

    public EntityDancingBlade(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityDancingBlade(Level level, LivingEntity caster, int index, int count) {
        this(PsitweaksEntities.DANCING_BLADE.get(), level);
        this.index = index;
        this.count = Math.max(1, count);
        this.launchDelay = 10 + index * 3;
        entityData.set(OWNER_ID, caster.getId());
        Vec3 start = CombatSpellHelper.center(caster);
        setPos(start.x, start.y, start.z);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, ORBIT);
        this.entityData.define(OWNER_ID, -1);
        this.entityData.define(SWORD, ItemStack.EMPTY);
    }

    public ItemStack getSword() {
        return entityData.get(SWORD);
    }

    public void setSword(ItemStack sword) {
        entityData.set(SWORD, sword.copyWithCount(1));
    }

    public void setIndiscriminate(boolean indiscriminate) {
        this.indiscriminate = indiscriminate;
    }

    public byte getState() {
        return entityData.get(STATE);
    }

    public int getOwnerId() {
        return entityData.get(OWNER_ID);
    }

    /** The blades {@code owner} has out (server side). */
    public static List<EntityDancingBlade> bladesOf(ServerLevel level, LivingEntity owner) {
        int ownerId = owner.getId();
        return level.getEntitiesOfClass(EntityDancingBlade.class, owner.getBoundingBox().inflate(OWNER_SEARCH_RANGE),
                blade -> blade.isAlive() && blade.getOwnerId() == ownerId);
    }

    /** Whether {@code owner} has blades out, which keeps their Blade Pouch locked (server side). */
    public static boolean hasBladesOut(ServerLevel level, LivingEntity owner) {
        return !bladesOf(level, owner).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (getState() == STRIKE || getState() == VOLLEY) {
                level().addParticle(ParticleTypes.ENCHANTED_HIT, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
            }
            return;
        }
        LivingEntity caster = getCaster();
        if (caster == null || !caster.isAlive() || caster.level() != level || tickCount > LIFETIME
                || (strikesLeft <= 0 && getState() == ORBIT && restTicks <= 0)) {
            vanish(level);
            return;
        }
        stateTicks++;
        if (restTicks > 0) {
            restTicks--;
        }
        followGestures(level, caster);
        switch (getState()) {
            case STRIKE -> tickStrike(level, caster);
            case RETURN -> tickReturn(level, caster);
            case VOLLEY -> tickVolley(level, caster);
            default -> tickOrbit(level, caster);
        }
    }

    /** Whether the caster steers the blades by gesture: a real player, not a fake one. */
    private static boolean takesGestures(LivingEntity caster) {
        return caster instanceof Player && !(caster instanceof FakePlayer);
    }

    /**
     * Reads the caster's sneak: held, the blades guard; let go after {@link #VOLLEY_CHARGE} ticks, they fire a volley
     * along the caster's line of sight.
     */
    private void followGestures(ServerLevel level, LivingEntity caster) {
        boolean sneaking = takesGestures(caster) && caster.isShiftKeyDown();
        if (sneaking) {
            sneakTicks++;
            if (sneakTicks == VOLLEY_CHARGE && canVolley()) {
                level.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 3, 0.08, 0.08, 0.08, 0.01);
                CombatEffects.sound(level, position(), SoundEvents.TRIDENT_RETURN, 0.3F, 1.9F);
            }
        } else {
            if (sneakTicks >= VOLLEY_CHARGE && canVolley()) {
                volleyAim = sightEnd(level, caster, VOLLEY_RANGE);
                volleyDelay = index * VOLLEY_STAGGER;
            }
            sneakTicks = 0;
        }
        guarding = sneaking;
        gather = (float) Mth.clamp(gather + (guarding ? 0.15 : -0.15), 0.0, 1.0);
        if (volleyDelay >= 0 && volleyDelay-- == 0) {
            startVolley(level, caster);
        }
    }

    private boolean canVolley() {
        return strikesLeft > 0 && getState() != VOLLEY && volleyDelay < 0;
    }

    /** Whether a left click on empty space with this item in the main hand throws a blade: a CAD. */
    public static boolean canThrowWith(ItemStack mainHand) {
        return !mainHand.isEmpty() && mainHand.getItem() instanceof ICAD;
    }

    /**
     * Throws one of the caster's blades along their line of sight, as a volley of one: a circling blade if there is
     * one, else one on its way back.
     *
     * @return whether a blade flew
     */
    public static boolean throwOne(ServerLevel level, LivingEntity caster) {
        if (!takesGestures(caster)) {
            return false;
        }
        EntityDancingBlade pick = null;
        for (EntityDancingBlade blade : bladesOf(level, caster)) {
            if (blade.strikesLeft <= 0 || blade.volleyDelay >= 0 || blade.tickCount < SPAWN_TICKS
                    || (blade.getState() != ORBIT && blade.getState() != RETURN)) {
                continue;
            }
            if (pick == null || (blade.getState() == ORBIT && pick.getState() != ORBIT)
                    || (blade.getState() == pick.getState() && blade.index < pick.index)) {
                pick = blade;
            }
        }
        if (pick == null) {
            return false;
        }
        pick.volleyAim = sightEnd(level, caster, VOLLEY_RANGE);
        pick.startVolley(level, caster);
        return true;
    }

    private Vec3 orbitSlot(LivingEntity caster) {
        double angle = Mth.TWO_PI * index / count + tickCount * 0.2;
        double grow = Math.min(1.0, (double) tickCount / SPAWN_TICKS);
        double radius = Mth.lerp(gather, ORBIT_RADIUS, GUARD_ORBIT_RADIUS) * grow;
        Vec3 center = CombatSpellHelper.center(caster).add(0.0, 0.2, 0.0);
        return center.add(Math.cos(angle) * radius, Math.sin(angle * 3.0) * 0.25, Math.sin(angle) * radius);
    }

    private void tickOrbit(ServerLevel level, LivingEntity caster) {
        Vec3 slot = orbitSlot(caster);
        setPos(slot.x, slot.y, slot.z);
        if (guarding && tickCount >= SPAWN_TICKS && intercept(level, caster)) {
            return;
        }
        if (tickCount < launchDelay || restTicks > 0 || strikesLeft <= 0 || volleyDelay >= 0) {
            return;
        }
        Entity target = findTarget(level, caster);
        if (target != null) {
            targetUuid = target.getUUID();
            setState(STRIKE);
            CombatEffects.sound(level, position(), SoundEvents.TRIDENT_THROW, 0.5F, 1.6F);
        }
    }

    private void tickStrike(ServerLevel level, LivingEntity caster) {
        Entity target = targetUuid != null ? level.getEntity(targetUuid) : null;
        if (!AttackRules.isTargetable(target) || !target.isAlive() || stateTicks > STRIKE_TIMEOUT
                || target.distanceToSqr(caster) > (SEEK_RANGE + 8.0) * (SEEK_RANGE + 8.0)) {
            // A blade already flying at a creature finishes its cut even when the caster starts sneaking; only then does
            // it come back to guard.
            setState(RETURN);
            return;
        }
        Vec3 aim = CombatSpellHelper.center(target);
        Vec3 offset = aim.subtract(position());
        double distance = offset.length();
        double reach = STRIKE_SPEED + target.getBbWidth() * 0.5;
        if (distance <= reach) {
            setPos(aim.x, aim.y, aim.z);
            strike(level, caster, target, offset.lengthSqr() > 1.0E-6 ? offset.normalize() : Vec3.ZERO);
            return;
        }
        Vec3 next = position().add(offset.scale(STRIKE_SPEED / distance));
        setPos(next.x, next.y, next.z);
    }

    private void strike(ServerLevel level, LivingEntity caster, Entity target, Vec3 direction) {
        cut(level, caster, target, direction);
        strikesLeft--;
        setState(RETURN);
    }

    /** One cut of the blade's sword, as {@link #strike} and a volley land them. */
    private void cut(ServerLevel level, LivingEntity caster, Entity target, Vec3 direction) {
        // A swing as the caster with the sword in hand: the caster is the direct attacker (Fire Aspect and the like only
        // act on direct hits) and the sword is the weapon; a copy takes whatever wear the hit causes.
        ItemStack sword = SwordStrikes.swingCopy(getSword());
        DamageSource source = SwordStrikes.weaponSource(level, PsitweaksDamageTypes.DANCING_BLADES, caster, sword);
        // A swing of the sword, scaled like every attack spell (global and per-spell multipliers, Phenomenon Interference).
        float damage = AttackRules.scale(SwordStrikes.meleeDamage(level, sword, target, source),
                PsitweaksConfig.COMMON.dancingBladesDamageMultiplier.get(), caster);
        // Every cut lands even when several blades cut the same creature in a row, and leaves no hurt cooldown behind.
        if (AttackRules.harmWithoutCooldown(caster, target, options(), source, damage) && target instanceof LivingEntity living) {
            CombatSpellHelper.push(living, new Vec3(direction.x, 0.0, direction.z).scale(0.3).add(0.0, 0.08, 0.0));
            SwordStrikes.afterHit(level, caster, sword, living, source, direction);
        }
        Vec3 center = CombatSpellHelper.center(target);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z, 8, 0.3, 0.3, 0.3, 0.2);
        CombatEffects.sound(level, center, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.5F);
    }

    private void tickReturn(ServerLevel level, LivingEntity caster) {
        if (guarding && intercept(level, caster)) {
            return;
        }
        Vec3 slot = orbitSlot(caster);
        Vec3 offset = slot.subtract(position());
        double distance = offset.length();
        if (distance <= RETURN_SPEED || stateTicks > STRIKE_TIMEOUT) {
            setPos(slot.x, slot.y, slot.z);
            restTicks = strikesLeft > 0 ? REST_TICKS : 10;
            setState(ORBIT);
            return;
        }
        Vec3 next = position().add(offset.scale(RETURN_SPEED / distance));
        setPos(next.x, next.y, next.z);
    }

    /**
     * The creature the caster looks at, if the blade may go for it; else the nearest visible hostile creature (any
     * creature when indiscriminate), preferring ones fewer sibling blades are already after. While guarding only
     * creatures right by the caster count, and the line of sight does not.
     */
    @Nullable
    private Entity findTarget(ServerLevel level, LivingEntity caster) {
        if (takesGestures(caster) && !guarding) {
            Entity looked = lookedAt(level, caster, SEEK_RANGE);
            if (looked != null && CombatSpellHelper.canSee(level, position(), CombatSpellHelper.center(looked), this)) {
                return looked;
            }
        }
        AABB area = caster.getBoundingBox().inflate(SEEK_RANGE);
        Map<UUID, Integer> claims = new HashMap<>();
        for (EntityDancingBlade sibling : level.getEntitiesOfClass(EntityDancingBlade.class, area.inflate(8.0),
                blade -> blade != this && blade.getOwnerId() == getOwnerId() && blade.targetUuid != null && blade.getState() == STRIKE)) {
            claims.merge(sibling.targetUuid, 1, Integer::sum);
        }
        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        Vec3 from = position();
        for (Entity candidate : AttackRules.targetsIn(level, area)) {
            if (!AttackRules.isAutoTarget(caster, candidate, options(), indiscriminate)) {
                continue;
            }
            Vec3 center = CombatSpellHelper.center(candidate);
            double distance = center.distanceTo(CombatSpellHelper.center(caster));
            if (distance > SEEK_RANGE || (guarding && !withinGuard(caster, candidate, 0.0))
                    || !CombatSpellHelper.canSee(level, from, center, this)) {
                continue;
            }
            double score = claims.getOrDefault(candidate.getUUID(), 0) * 64.0 + distance;
            if (score < bestScore) {
                best = candidate;
                bestScore = score;
            }
        }
        return best;
    }

    /** Whether a creature is close enough to the caster for guarding blades to cut it (with {@code slack} to spare). */
    private static boolean withinGuard(LivingEntity caster, Entity target, double slack) {
        double reach = GUARD_REACH + target.getBbWidth() * 0.5 + slack;
        return CombatSpellHelper.center(target).distanceToSqr(CombatSpellHelper.center(caster)) <= reach * reach;
    }

    /**
     * The creature on the caster's line of sight (within {@link #LOOK_MARGIN} of it, short of any block) that the
     * blades may go for, nearest first.
     */
    @Nullable
    private Entity lookedAt(ServerLevel level, LivingEntity caster, double range) {
        Vec3 eye = caster.getEyePosition();
        Vec3 end = sightEnd(level, caster, range);
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity candidate : AttackRules.targetsIn(level, new AABB(eye, end).inflate(LOOK_MARGIN + 1.0),
                entity -> AttackRules.isAutoTarget(caster, entity, options(), indiscriminate))) {
            AABB box = candidate.getBoundingBox().inflate(LOOK_MARGIN);
            Vec3 hit = box.contains(eye) ? eye : box.clip(eye, end).orElse(null);
            if (hit == null) {
                continue;
            }
            double distance = hit.distanceToSqr(eye);
            if (distance < bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    /** Where the caster's line of sight ends: the first block it meets, or {@code range} blocks out. */
    private static Vec3 sightEnd(ServerLevel level, LivingEntity caster, double range) {
        Vec3 eye = caster.getEyePosition();
        Vec3 end = eye.add(caster.getViewVector(1.0F).scale(range));
        BlockHitResult block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        return block.getType() == HitResult.Type.MISS ? end : block.getLocation();
    }

    /**
     * Starts the volley from the caster's hand towards where their line of sight ended when they let go of the sneak,
     * so every blade flies down the same line the caster aimed along.
     */
    private void startVolley(ServerLevel level, LivingEntity caster) {
        Vec3 aim = volleyAim != null ? volleyAim : sightEnd(level, caster, VOLLEY_RANGE);
        Vec3 start = CombatSpellHelper.castPoint(caster);
        Vec3 offset = aim.subtract(start);
        if (offset.lengthSqr() < 1.0E-4) {
            offset = caster.getViewVector(1.0F);
        }
        setPos(start.x, start.y, start.z);
        volleyDirection = offset.normalize();
        volleyTravelled = 0.0;
        volleyHits.clear();
        volleyAim = null;
        setState(VOLLEY);
        CombatEffects.sound(level, position(), SoundEvents.TRIDENT_THROW, 0.7F, 1.3F);
    }

    /** Flies straight on, cutting each creature it passes once, until it meets a block or has gone its range. */
    private void tickVolley(ServerLevel level, LivingEntity caster) {
        Vec3 from = position();
        Vec3 to = from.add(volleyDirection.scale(VOLLEY_SPEED));
        BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        boolean blocked = block.getType() != HitResult.Type.MISS;
        if (blocked) {
            to = block.getLocation();
        }
        Vec3 end = to;
        for (Entity candidate : AttackRules.targetsIn(level, new AABB(from, end).inflate(VOLLEY_MARGIN + 1.0),
                entity -> !volleyHits.contains(entity.getUUID()) && AttackRules.isAutoTarget(caster, entity, options(), indiscriminate))) {
            AABB box = candidate.getBoundingBox().inflate(VOLLEY_MARGIN);
            if (box.contains(from) || box.clip(from, end).isPresent()) {
                volleyHits.add(candidate.getUUID());
                cut(level, caster, candidate, volleyDirection);
            }
        }
        setPos(end.x, end.y, end.z);
        volleyTravelled += VOLLEY_SPEED;
        if (blocked || volleyTravelled >= VOLLEY_RANGE) {
            // A volley costs the blade one strike only when it cut something.
            if (!volleyHits.isEmpty()) {
                strikesLeft--;
            }
            setState(RETURN);
        }
    }

    /**
     * Knocks down a projectile about to reach the caster (not one of the caster's own, their pets' or allies'), using up
     * one strike. The blade meets it within {@link #GUARD_REACH} of the caster. One that would end on hitting something
     * ends there; one that would stay ({@link #outlastsAHit}) hits the blade instead and does what it does after a hit:
     * a trident drops (or flies home by Loyalty), a boomerang turns back.
     *
     * @return whether one was knocked down
     */
    private boolean intercept(ServerLevel level, LivingEntity caster) {
        if (strikesLeft <= 0) {
            return false;
        }
        AABB guard = caster.getBoundingBox().inflate(INTERCEPT_MARGIN);
        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, caster.getBoundingBox().inflate(INTERCEPT_SCAN),
                Projectile::isAlive)) {
            Vec3 at = meetingPoint(caster, projectile, guard);
            if (at == null) {
                continue;
            }
            setPos(at.x, at.y, at.z);
            if (outlastsAHit(projectile)) {
                // The blade takes no damage from it (an Entity's hurt does nothing), as a shield's block or an
                // invulnerable creature: the projectile gets the reaction it gets from those.
                projectile.setPos(at.x, at.y, at.z);
                ((ProjectileInvoker) projectile).psitweaks$onHit(new EntityHitResult(this, at));
            } else {
                projectile.discard();
            }
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 10, 0.2, 0.2, 0.2, 0.3);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            CombatEffects.sound(level, at, SoundEvents.SHIELD_BLOCK, 0.7F, 1.4F);
            strikesLeft--;
            setState(RETURN);
            return true;
        }
        return false;
    }

    /**
     * Where a guarding blade meets a projectile flying at the caster: where it is, once within {@link #GUARD_REACH} of
     * the caster's center, or where its path comes within that reach, when it is still outside but due to reach the
     * caster before the blades look again. {@code null} when it is no threat yet.
     */
    @Nullable
    private static Vec3 meetingPoint(LivingEntity caster, Projectile projectile, AABB guard) {
        Vec3 motion = projectile.getDeltaMovement();
        double speed = motion.length();
        if (speed < 0.1 || isSpent(projectile)) {
            return null;
        }
        Entity owner = projectile.getOwner();
        if (owner != null && (AttackRules.isCasterOrTheirPet(caster, owner) || AttackRules.isAlly(caster, owner))) {
            return null;
        }
        Vec3 from = projectile.position();
        Vec3 center = CombatSpellHelper.center(caster);
        double distance = from.distanceTo(center);
        boolean near = distance <= GUARD_REACH;
        Vec3 direction = motion.scale(1.0 / speed);
        double due = speed * INTERCEPT_DUE_TICKS;
        double impact = 0.0;
        if (!guard.contains(from)) {
            // A projectile within reach is judged on the whole way through it, however slow.
            double look = near ? Math.max(due, distance + GUARD_REACH) : due;
            var hit = guard.clip(from, from.add(direction.scale(look)));
            if (hit.isEmpty()) {
                return null;
            }
            impact = hit.get().distanceTo(from);
            // A wall in between stops it anyway; this also passes over an arrow stuck in a block, which keeps the motion it hit with.
            HitResult wall = projectile.level().clip(new ClipContext(from, hit.get(), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, projectile));
            if (wall.getType() != HitResult.Type.MISS) {
                return null;
            }
        }
        if (near) {
            return from;
        }
        // The guard box lies inside the reach, so a path into it crosses the reach's edge before it gets there.
        double along = direction.dot(center.subtract(from));
        double entry = along - Math.sqrt(Math.max(0.0, along * along - (distance * distance - GUARD_REACH * GUARD_REACH)));
        return from.add(direction.scale(Mth.clamp(entry, 0.0, impact)));
    }

    /**
     * Whether a projectile stays in the world after it hits something: a trident, or anything else that carries a thrown
     * weapon with durability (a javelin, a boomerang). Arrows, snowballs, potions, fireballs and the like end on a hit.
     * The carried item is read where vanilla keeps it: an arrow's pickup item, or an {@link ItemSupplier}'s item.
     */
    public static boolean outlastsAHit(Projectile projectile) {
        if (projectile instanceof ThrownTrident) {
            return true;
        }
        ItemStack carried = projectile instanceof AbstractArrow arrow ? ((com.moratan251.psitweaks.mixin.AbstractArrowAccessor) arrow).psitweaks$getPickupItem()
                : projectile instanceof ItemSupplier supplier ? supplier.getItem() : ItemStack.EMPTY;
        return !carried.isEmpty() && carried.getMaxDamage() > 0;
    }

    /**
     * Whether a projectile can no longer hit anyone: a trident that has struck (or been knocked down), or an arrow without
     * physics (a trident flying home by Loyalty).
     */
    private static boolean isSpent(Projectile projectile) {
        return projectile instanceof AbstractArrow arrow && arrow.isNoPhysics()
                || projectile instanceof ThrownTrident trident && ((ThrownTridentAccessor) trident).psitweaks$hasDealtDamage();
    }

    private void setState(byte state) {
        entityData.set(STATE, state);
        stateTicks = 0;
    }

    private void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 4, 0.1, 0.1, 0.1, 0.02);
        discard();
    }
}
