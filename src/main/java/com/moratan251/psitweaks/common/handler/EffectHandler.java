package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import com.moratan251.psitweaks.common.registries.PsitweaksDamageTypes;
import com.moratan251.psitweaks.common.registries.PsitweaksTags;
import java.util.Objects;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = Psitweaks.MOD_ID)
public final class EffectHandler {
    private EffectHandler() {
    }

    /** Carbon poisoning also slows, nauseates and blinds for as long as it lasts. */
    @SubscribeEvent
    public static void onMobEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity().level().isClientSide
                || event.getEffectInstance().getEffect() != PsitweaksEffects.CARBON_POISONING.get()) {
            return;
        }

        int duration = event.getEffectInstance().getDuration();
        LivingEntity entity = event.getEntity();
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 3), event.getEffectSource());
        entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, duration, 1), event.getEffectSource());
        entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, duration, 0), event.getEffectSource());
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.getSource().is(PsitweaksDamageTypes.CARBON_POISONING)) {
            // Carbon poisoning hurts without starting the hurt cooldown, so other damage still lands in full.
            event.getEntity().invulnerableTime = 0;
        }
    }

    /**
     * The damage left after Trick: Hardening's cap. {@code LivingEntityHardeningMixin} calls this after armor,
     * enchantments and Resistance and before absorption hearts, where 1.21.1 caps it in {@code LivingDamageEvent.Pre}.
     */
    public static float capHardenedDamage(LivingEntity entity, DamageSource source, float damage) {
        if (entity.level().isClientSide || source.is(PsitweaksDamageTypes.CARBON_POISONING)) {
            return damage;
        }
        // Trick: Barrier no longer uses its effect; its shield is handled by BarrierShieldHandler.
        if (entity.hasEffect(PsitweaksEffects.HARDENING.get()) && isCappedByHardening(source)) {
            MobEffectInstance effect = entity.getEffect(PsitweaksEffects.HARDENING.get());
            damage = Math.min(damage, hardeningCap(Objects.requireNonNull(effect).getAmplifier()));
        }
        return Math.max(0.0F, damage);
    }

    /**
     * Whether Trick: Hardening caps this damage: damage that armor reduces, plus {@link PsitweaksTags.DamageTypes#HARDENING_REDUCES}.
     * Poison, magic, /kill, the void and other damage that bypasses armor pass through.
     */
    public static boolean isCappedByHardening(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(PsitweaksTags.DamageTypes.HARDENING_REDUCES);
    }

    /** The most damage one hit deals under Hardening of this amplifier: 12 − 2 × level for levels 1 to 5, then 1. */
    public static float hardeningCap(int amplifier) {
        return amplifier <= 4 ? 12.0F - (amplifier + 1) * 2.0F : 1.0F;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void keepCarbonPoisoningDamageNonLethal(LivingDamageEvent event) {
        if (!event.getSource().is(PsitweaksDamageTypes.CARBON_POISONING)) {
            return;
        }

        float maximumDamage = Math.max(0.0F, event.getEntity().getHealth() - 1.0F);
        event.setAmount(Math.min(event.getAmount(), maximumDamage));
        event.getEntity().invulnerableTime = 0;
    }
}
