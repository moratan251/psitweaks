package com.moratan251.psitweaks.common.entities;

import com.moratan251.psitweaks.common.config.PsitweaksConfig;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.registries.PsitweaksDamageTypes;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityTunnelerArrow extends AbstractArrow {
    private static final int NO_GRAVITY_TICKS = 100;
    private static final int REHIT_COOLDOWN_TICKS = 20;
    private static final int DESPAWN_TICKS = 200;
    private static final double DESPAWN_DISTANCE_SQR = 64.0D * 64.0D;
    private static final float SLOW_SPEED_FACTOR = 0.01F;
    private static final int SLOW_DESPAWN_TICKS = 1200;
    /** 低速モード以外の矢が、射手との距離に関係なくデスポーンする経過tick数(60秒) */
    public static final int MAX_LIFETIME_TICKS = 1200;
    /** 発射からの経過tick数の保存キー。tickCount は保存されず、チャンクを読み直すたびに 0 に戻るため自前で数える */
    private static final String NBT_AGE = "TunnelerAge";
    private static final float INERTIALESS_SPEED_FACTOR = 0.15F;

    public static final int MODE_NORMAL = 0;
    public static final int MODE_SLOW = 1;
    public static final int MODE_INERTIALESS = 2;
    public static final int MODE_HYBRID = 3;

    private static final EntityDataAccessor<Byte> DATA_MODE =
            SynchedEntityData.defineId(EntityTunnelerArrow.class, EntityDataSerializers.BYTE);

    private final Map<Integer, Integer> lastHitTicks = new HashMap<>();

    public EntityTunnelerArrow(EntityType<? extends EntityTunnelerArrow> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
    }

    public EntityTunnelerArrow(Level level, LivingEntity owner) {
        super(PsitweaksEntities.TUNNELER_ARROW.get(), owner, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_MODE, (byte) MODE_NORMAL);
    }

    public int getMode() {
        return entityData.get(DATA_MODE);
    }

    public void setMode(int mode) {
        entityData.set(DATA_MODE, (byte) Mth.clamp(mode, MODE_NORMAL, MODE_HYBRID));
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (getMode() == MODE_SLOW) {
            velocity *= SLOW_SPEED_FACTOR;
        } else if (getMode() == MODE_INERTIALESS) {
            velocity *= INERTIALESS_SPEED_FACTOR;
        }
        super.shoot(x, y, z, velocity, inaccuracy);
    }

    @Override
    public void shootFromRotation(Entity shooter, float xRotation, float yRotation, float rotationOffset,
                                  float velocity, float inaccuracy) {
        if (getMode() != MODE_NORMAL && getMode() != MODE_SLOW) {
            super.shootFromRotation(shooter, xRotation, yRotation, rotationOffset, velocity, inaccuracy);
            return;
        }

        float yaw = yRotation * Mth.DEG_TO_RAD;
        float pitch = xRotation * Mth.DEG_TO_RAD;
        float x = -Mth.sin(yaw) * Mth.cos(pitch);
        float y = -Mth.sin((xRotation + rotationOffset) * Mth.DEG_TO_RAD);
        float z = Mth.cos(yaw) * Mth.cos(pitch);
        shoot(x, y, z, velocity, inaccuracy);
    }

    @Override
    public void push(double x, double y, double z) {
        if (getMode() == MODE_INERTIALESS) {
            double newLength = Math.sqrt(x * x + y * y + z * z);
            double speed = getDeltaMovement().length();
            if (newLength > 1.0E-6D && speed > 1.0E-6D) {
                double scale = speed / newLength;
                setDeltaMovement(x * scale, y * scale, z * scale);
            }
            return;
        }
        super.push(x, y, z);
    }

    /**
     * 発射からの経過tick数（保存される）。デスポーンと無重力の終わりはこれで数える。ブロックを貫通する矢は、シミュレーション距離の
     * 外で止まって保存され、読み直すたびに tickCount が 0 に戻るので、tickCount で数えると消えずにたまる。
     */
    private int age;

    /** 経過tick数を持たない古い保存データから読み込まれた矢。最初の tick で消す（たまった矢の片付け）。 */
    private boolean legacySave;

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = Math.max(0, age);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte("ArrowMode", (byte) getMode());
        compound.putInt(NBT_AGE, age);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("ArrowMode")) {
            setMode(compound.getByte("ArrowMode"));
        }
        if (compound.contains(NBT_AGE)) {
            setAge(compound.getInt(NBT_AGE));
        } else {
            // AbstractArrow は保存のたびに "life" を書くので、それがあって経過tick数がないものは、経過tick数を保存する前に
            // 保存された矢。/summon（"life" を書かない）で出した矢は消さない。
            legacySave = compound.contains("life");
        }
    }

    @Override
    public void tick() {
        if (legacySave && !level().isClientSide) {
            discard();
            return;
        }

        double inertialessSpeed = getMode() == MODE_INERTIALESS ? getDeltaMovement().length() : -1.0D;
        Vec3 start = position();
        super.tick();

        // AbstractArrow.tick sets inGround directly (independent of onHitBlock) when the arrow's centre is
        // inside a block collision box and skips that tick's movement, so an arrow that only ignores
        // onHitBlock still stops inside the block. Clear the flag and apply the skipped movement.
        if (inGround) {
            inGround = false;
            Vec3 movement = getDeltaMovement();
            setPos(getX() + movement.x, getY() + movement.y, getZ() + movement.z);
        }

        if (inertialessSpeed > 1.0E-6D) {
            Vec3 movement = getDeltaMovement();
            double length = movement.length();
            if (length > 1.0E-6D && Math.abs(length - inertialessSpeed) > 1.0E-6D) {
                setDeltaMovement(movement.scale(inertialessSpeed / length));
            }
        }

        if (age < Integer.MAX_VALUE) {
            age++;
        }

        // 低速モードは無期限で無重力のまま（5秒経っても落下しない）
        if (isNoGravity() && getMode() != MODE_SLOW && age >= NO_GRAVITY_TICKS) {
            setNoGravity(false);
        }

        // ブロックを貫通するため消えない代わりに、発射から一定時間経過し射手から十分離れた矢はデスポーンさせる。
        // 射手の近くに残る矢も60秒で消える。低速モードは60秒経過で距離に関係なくデスポーンする
        if (!level().isClientSide) {
            boolean despawn;
            if (getMode() == MODE_SLOW) {
                despawn = age >= SLOW_DESPAWN_TICKS;
            } else if (age >= MAX_LIFETIME_TICKS) {
                despawn = true;
            } else if (age >= DESPAWN_TICKS) {
                Entity owner = getOwner();
                despawn = owner == null || distanceToSqr(owner) >= DESPAWN_DISTANCE_SQR;
            } else {
                despawn = false;
            }
            if (despawn) {
                discard();
                return;
            }
        }

        if (!level().isClientSide && !isRemoved() && !inGround) {
            Vec3 end = position();
            while (!isRemoved()) {
                EntityHitResult hit = findHitEntity(start, end);
                if (hit == null) {
                    break;
                }
                onHitEntity(hit);
            }

            if (!isRemoved()) {
                EntityHitResult overlap = findOverlappingEntity(end);
                if (overlap != null) {
                    onHitEntity(overlap);
                }
            }
        }

        // エンティティが tick しないチャンク（シミュレーション距離の外）に入った矢は、そこで止まって保存され、次に近づいたときに
        // また動き出してすぐ次の境目で止まるので、入った時点で消す。
        if (!isRemoved() && level() instanceof ServerLevel server && !server.isPositionEntityTicking(blockPosition())) {
            discard();
        }
    }

    @Nullable
    private EntityHitResult findOverlappingEntity(Vec3 position) {
        AABB search = getBoundingBox().inflate(1.0D);
        for (Entity entity : level().getEntities(this, search, this::canHitEntity)) {
            if (entity.getBoundingBox().inflate(0.3D).contains(position)) {
                return new EntityHitResult(entity);
            }
        }
        return null;
    }

    /**
     * 最後にヒットしてから {@link #REHIT_COOLDOWN_TICKS} 経っていなければ true。エンダードラゴンなどの部位は本体として数えるので
     * （{@link AttackRules#wholeEntity}）、1 回の通過で頭・首・胴に別々に当たらない。
     */
    private boolean isOnRehitCooldown(Entity target) {
        Integer lastHit = lastHitTicks.get(rehitKey(target));
        return lastHit != null && tickCount - lastHit < REHIT_COOLDOWN_TICKS;
    }

    /** 再ヒットのクールタイムを数える相手の番号。部位は本体の番号。 */
    private static int rehitKey(Entity target) {
        Entity whole = AttackRules.wholeEntity(target);
        return (whole != null ? whole : target).getId();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && target != getOwner() && !isOnRehitCooldown(target);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // Tunnelers deliberately pass through blocks.
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(PsitweaksItems.TUNNELER.get());
    }

    /** トンネラーの矢のダメージソース。直接の攻撃者はこの矢、原因は射手（いなければこの矢）。 */
    public DamageSource arrowDamageSource() {
        Entity owner = getOwner();
        Holder<DamageType> damageType = level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(PsitweaksDamageTypes.TUNNELER);
        return new DamageSource(damageType, this, owner != null ? owner : this);
    }

    /**
     * {@code target} の {@code hurt} に渡すダメージソース。装甲を張ったウィザー（体力が半分以下）は、直接の攻撃者が矢の
     * ダメージを {@link WitherBoss#hurt} で弾くので、そのときだけ直接の攻撃者を持たず矢の位置を持つソースにして装甲を貫く
     * （種類と原因は {@code arrowSource} と同じ。ノックバックは矢の位置から離れる向き）。それ以外は {@code arrowSource} のまま。
     */
    public DamageSource hurtSourceFor(Entity target, DamageSource arrowSource) {
        if (target instanceof WitherBoss wither && wither.isPowered()) {
            return new DamageSource(arrowSource.typeHolder(), null, arrowSource.getEntity(), position());
        }
        return arrowSource;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        if (target == getOwner() || isOnRehitCooldown(target)) {
            return;
        }
        lastHitTicks.put(rehitKey(target), tickCount);

        double minimumDamage = PsitweaksConfig.COMMON.tunnelerMinimumDamage.get();
        int damage = Mth.ceil(Mth.clamp(getDeltaMovement().length() * getBaseDamage(), minimumDamage,
                Integer.MAX_VALUE));
        if (isCritArrow()) {
            long bonus = random.nextInt(damage / 2 + 2);
            damage = (int) Math.min(bonus + damage, Integer.MAX_VALUE);
        }

        Entity owner = getOwner();
        DamageSource source = arrowDamageSource();
        if (owner instanceof LivingEntity livingOwner) {
            livingOwner.setLastHurtMob(target);
        }

        boolean enderman = target.getType() == EntityType.ENDERMAN;
        int remainingFireTicks = target.getRemainingFireTicks();
        if (isOnFire() && !enderman) {
            target.setSecondsOnFire(5);
        }

        if (target.hurt(hurtSourceFor(target, source), damage)) {
            if (enderman) {
                return;
            }
            if (target instanceof LivingEntity livingTarget) {
                if (getKnockback() > 0) {
                    double resistance = Math.max(0.0D,
                            1.0D - livingTarget.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                    Vec3 knockback = getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize()
                            .scale(getKnockback() * 0.6D * resistance);
                    if (knockback.lengthSqr() > 0.0D) {
                        livingTarget.push(knockback.x, 0.1D, knockback.z);
                    }
                }
                if (!level().isClientSide && owner instanceof LivingEntity livingOwner) {
                    EnchantmentHelper.doPostHurtEffects(livingTarget, livingOwner);
                    EnchantmentHelper.doPostDamageEffects(livingOwner, livingTarget);
                }
                doPostHurtEffects(livingTarget);
                if (livingTarget != owner && livingTarget instanceof Player
                        && owner instanceof ServerPlayer serverOwner && !isSilent()) {
                    serverOwner.connection.send(new ClientboundGameEventPacket(
                            ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
                }
            }
            playSound(getHitGroundSoundEvent(), 1.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
        } else {
            target.setRemainingFireTicks(remainingFireTicks);
            setDeltaMovement(getDeltaMovement().scale(-0.1D));
            setYRot(getYRot() + 180.0F);
            yRotO += 180.0F;
            if (!level().isClientSide && getDeltaMovement().lengthSqr() < 1.0E-7D) {
                if (pickup == Pickup.ALLOWED) {
                    spawnAtLocation(getPickupItem(), 0.1F);
                }
                discard();
            }
        }
    }
}
