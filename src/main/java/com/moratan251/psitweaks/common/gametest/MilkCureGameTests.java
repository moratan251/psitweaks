package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Drinking a milk bucket leaves Radiation Filter, Flight and Hardening on, while it still clears vanilla effects.
 * A totem of undying still clears the three effects.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MilkCureGameTests {
    private static final int DURATION = 20 * 60;

    private MilkCureGameTests() {
    }

    private static List<Holder<MobEffect>> milkProofEffects() {
        return List.of(PsitweaksEffects.RADIATION_FILTER, PsitweaksEffects.FLIGHT, PsitweaksEffects.HARDENING);
    }

    @GameTest(template = "psi110_empty")
    public static void milkLeavesPsitweaksEffectsOn(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "milk_drinker", new Vec3(1.5, 1.0, 1.5));
        try {
            for (Holder<MobEffect> effect : milkProofEffects()) {
                MobEffectInstance instance = new MobEffectInstance(effect, DURATION, 0);
                String name = effect.getRegisteredName();
                helper.assertFalse(instance.getCures().contains(EffectCures.MILK), name + " must not be cured by milk");
                helper.assertTrue(instance.getCures().contains(EffectCures.PROTECTED_BY_TOTEM),
                        name + " must still be cured by a totem of undying");

                MobEffectInstance reloaded = MobEffectInstance.load((CompoundTag) instance.save());
                helper.assertTrue(reloaded != null && !reloaded.getCures().contains(EffectCures.MILK),
                        name + " must stay milk-proof after a save and reload");

                player.addEffect(instance);
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURATION, 0));

            ItemStack result = new ItemStack(Items.MILK_BUCKET).finishUsingItem(helper.getLevel(), player);

            helper.assertTrue(result.is(Items.BUCKET), "Drinking the milk bucket must leave an empty bucket");
            helper.assertFalse(player.hasEffect(MobEffects.MOVEMENT_SPEED), "Milk must still clear vanilla effects");
            for (Holder<MobEffect> effect : milkProofEffects()) {
                helper.assertTrue(player.hasEffect(effect), effect.getRegisteredName() + " must stay on after drinking milk");
            }

            player.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
            for (Holder<MobEffect> effect : milkProofEffects()) {
                helper.assertFalse(player.hasEffect(effect), effect.getRegisteredName() + " must be cleared by a totem of undying");
            }
            helper.succeed();
        } finally {
            GameTestPlayers.remove(helper, player);
        }
    }
}
