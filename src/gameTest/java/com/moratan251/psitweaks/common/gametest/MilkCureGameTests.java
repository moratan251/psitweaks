package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import java.util.List;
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
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Drinking a milk bucket leaves Radiation Filter, Flight and Hardening on, while it still clears vanilla effects.
 * A totem of undying still clears the three effects (in 1.20.1 it clears every effect).
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MilkCureGameTests {
    private static final int DURATION = 20 * 60;

    private MilkCureGameTests() {
    }

    private static List<MobEffect> milkProofEffects() {
        return List.of(PsitweaksEffects.RADIATION_FILTER.get(), PsitweaksEffects.FLIGHT.get(), PsitweaksEffects.HARDENING.get());
    }

    @GameTest(template = "psi110_empty")
    public static void milkLeavesPsitweaksEffectsOn(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "milk_drinker", new Vec3(1.5, 1.0, 1.5));
        try {
            ItemStack milk = new ItemStack(Items.MILK_BUCKET);
            for (MobEffect effect : milkProofEffects()) {
                MobEffectInstance instance = new MobEffectInstance(effect, DURATION, 0);
                String name = String.valueOf(ForgeRegistries.MOB_EFFECTS.getKey(effect));
                helper.assertFalse(instance.isCurativeItem(milk), name + " must not be cured by milk");

                MobEffectInstance reloaded = MobEffectInstance.load(instance.save(new CompoundTag()));
                helper.assertTrue(reloaded != null && !reloaded.isCurativeItem(milk),
                        name + " must stay milk-proof after a save and reload");

                player.addEffect(instance);
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURATION, 0));

            ItemStack result = new ItemStack(Items.MILK_BUCKET).finishUsingItem(helper.getLevel(), player);

            helper.assertTrue(result.is(Items.BUCKET), "Drinking the milk bucket must leave an empty bucket");
            helper.assertFalse(player.hasEffect(MobEffects.MOVEMENT_SPEED), "Milk must still clear vanilla effects");
            for (MobEffect effect : milkProofEffects()) {
                helper.assertTrue(player.hasEffect(effect), ForgeRegistries.MOB_EFFECTS.getKey(effect) + " must stay on after drinking milk");
            }

            // What a totem of undying does to effects.
            player.removeAllEffects();
            for (MobEffect effect : milkProofEffects()) {
                helper.assertFalse(player.hasEffect(effect), ForgeRegistries.MOB_EFFECTS.getKey(effect) + " must be cleared by a totem of undying");
            }
            helper.succeed();
        } finally {
            GameTestPlayers.remove(helper, player);
        }
    }
}
