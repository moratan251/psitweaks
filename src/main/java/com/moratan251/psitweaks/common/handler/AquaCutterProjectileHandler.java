package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.entities.EntityAquaCutterProjectile;
import com.moratan251.psitweaks.common.network.MessageSphereFlash;
import com.moratan251.psitweaks.common.spells.SpellSafetyUtils;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.combat.CombatEffects;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import com.moratan251.psitweaks.common.spells.combat.CombatStatuses;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Psitweaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AquaCutterProjectileHandler {

    public static final String TAG_AQUA_CUTTER = "PsitweaksAquaCutter";
    public static final String TAG_AQUA_CUTTER_DAMAGE = "PsitweaksAquaCutterDamage";

    /** How far the drops of the burst fly. */
    private static final float SPLASH_SIZE = 1.1F;
    /** Extra damage to a burning creature: the water flashes into steam on it. */
    public static final float BURNING_FACTOR = 1.25F;

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (projectile.level().isClientSide) {
            return;
        }

        CompoundTag data = projectile.getPersistentData();
        if (!data.getBoolean(TAG_AQUA_CUTTER)) {
            return;
        }

        HitResult hitResult = event.getRayTraceResult();
        if (hitResult instanceof EntityHitResult entityHitResult && AttackRules.isTargetable(entityHitResult.getEntity())) {
            Entity hit = entityHitResult.getEntity();
            if (hit instanceof Player && data.getBoolean(SpellSafetyUtils.NBT_SAFE_TO_PLAYERS)) {
                projectile.discard();
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.STOP_AT_CURRENT_NO_DAMAGE);
                return;
            }
            strike(projectile, hit, Math.max(0.0F, data.getFloat(TAG_AQUA_CUTTER_DAMAGE)),
                    AttackRules.Options.of(data.getBoolean(SpellSafetyUtils.NBT_SAFE_TO_PLAYERS)));

            // The water breaks on the side of the creature (or the part of it) it struck and splashes back off it.
            Vec3 flight = flightDirection(projectile);
            Vec3 surface = new Vec3(hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ())
                    .subtract(flight.scale(hit.getBbWidth() * 0.5));
            playSplashEffect(projectile, surface, flight.scale(-1.0));
        } else if (hitResult instanceof BlockHitResult blockHitResult) {
            Vec3 face = Vec3.atLowerCornerOf(blockHitResult.getDirection().getNormal());
            playSplashEffect(projectile, blockHitResult.getLocation(), face);
        }

        // Any result but DEFAULT keeps the throwable from running its vanilla hit (a target block's signal, a bell, the
        // vibration a sculk sensor hears), as cancelling the hit does on 1.21.1.
        projectile.discard();
        event.setImpactResult(ProjectileImpactEvent.ImpactResult.STOP_AT_CURRENT_NO_DAMAGE);
    }

    /**
     * The water blade's hit on a creature: double damage to creatures hurt by water, and {@link #BURNING_FACTOR} to a
     * burning one. The blade leaves the creature wet (see {@link CombatStatuses}), even when the hurt cooldown took the
     * damage; on a burning creature the water flashes into steam instead, which puts the fire out but leaves it dry.
     * The fire goes out only after the hit, so a creature the blade kills still counts as burning for its drops.
     * <p>
     * {@code hit} is the entity the blade struck: a creature, or a part of a multipart creature (the Ender Dragon's
     * head, body and wings). A part takes the damage itself, so the creature applies its rule for that part, while
     * the bonuses and the wet state follow the creature.
     */
    public static void strike(Projectile projectile, Entity hit, float damage, AttackRules.Options options) {
        if (hit instanceof EndCrystal) {
            // An End Crystal breaks as an attack of the one who threw the blade.
            AttackRules.harmByProjectile(projectile, hit, options, projectile.damageSources().thrown(projectile,
                    projectile.getOwner()), damage);
            return;
        }
        if (!(AttackRules.wholeEntity(hit) instanceof LivingEntity target)
                || !AttackRules.canProjectileHarm(projectile, hit, options)) {
            return;
        }
        boolean burning = target.isOnFire();
        if (target.isSensitiveToWater()) {
            damage *= 2.0F;
        }
        if (burning) {
            damage *= BURNING_FACTOR;
        }
        Entity owner = projectile.getOwner();
        DamageSource source = projectile.damageSources().thrown(projectile, owner);
        AttackRules.harmByProjectile(projectile, hit, options, source, damage);
        if (burning) {
            putOutFire(target);
        } else if (target.isAlive()) {
            CombatStatuses.soak(target, CombatStatuses.AQUA_CUTTER_WET_TICKS);
        }
    }

    /** The steam puts out the creature's fire: it hisses like a creature stepping into water and a puff of steam rises. */
    private static void putOutFire(LivingEntity target) {
        target.clearFire();
        double centerY = target.getY() + target.getBbHeight() * 0.5;
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    target.getX(), centerY, target.getZ(),
                    8, target.getBbWidth() * 0.3, target.getBbHeight() * 0.3, target.getBbWidth() * 0.3, 0.02);
        }
        target.level().playSound(null, target.getX(), centerY, target.getZ(),
                SoundEvents.GENERIC_EXTINGUISH_FIRE, target.getSoundSource(), 0.7F,
                1.6F + (target.getRandom().nextFloat() - target.getRandom().nextFloat()) * 0.4F);
    }

    /** Where the blade was heading when it hit. */
    private static Vec3 flightDirection(Projectile projectile) {
        Vec3 motion = projectile.getDeltaMovement();
        return motion.lengthSqr() > 1.0E-6 ? motion.normalize() : new Vec3(0.0, 0.0, 1.0);
    }

    /**
     * The blade bursts: drops of water fly off the struck surface, mostly along {@code spray} (the side the blade came
     * from), and vanilla splashes and drips follow.
     */
    private static void playSplashEffect(Projectile projectile, Vec3 at, Vec3 spray) {
        double x = at.x;
        double y = at.y;
        double z = at.z;
        if (projectile.level() instanceof ServerLevel serverLevel) {
            int casterColor = projectile instanceof EntityAquaCutterProjectile cutter
                    ? cutter.getColor() : CombatSpellHelper.DEFAULT_SPELL_COLOR;
            CombatEffects.sphereFlash(serverLevel, at, SPLASH_SIZE, EntityAquaCutterProjectile.tint(casterColor),
                    MessageSphereFlash.Style.WATER_SPLASH, spray, 1.0F);
            serverLevel.sendParticles(ParticleTypes.SPLASH,
                    x, y, z,
                    16, 0.3, 0.25, 0.3, 0.1);
            serverLevel.sendParticles(ParticleTypes.FALLING_WATER,
                    x, y, z,
                    6, 0.35, 0.2, 0.35, 0.0);
        }

        projectile.level().playSound(null, x, y, z,
                SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.8F, 1.1F);
    }
}
