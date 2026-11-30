package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickBreakBlockFortune;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;

/**
 * Trick: Break Block (Fortune) takes whole fortune levels from 1 to 100, as in 1.21.1. Fractions, levels over 100 and
 * values so large that the cost overflows stop the spell when it compiles and when it runs.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BreakBlockFortuneGameTests {
    private BreakBlockFortuneGameTests() {
    }

    private static PieceTrickBreakBlockFortune piece(Object position, double fortune) {
        return new PieceTrickBreakBlockFortune(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return param.name.equals(SpellParam.GENERIC_NAME_POSITION) ? position : (Object) fortune;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T> T getParamEvaluation(SpellParam<?> param) {
                return (T) (Object) fortune;
            }
        };
    }

    /** The potency the piece adds when it compiles, or null when compiling fails. */
    private static Integer compiledPotency(double fortune) {
        SpellMetadata metadata = new SpellMetadata();
        try {
            piece(null, fortune).addToMetadata(metadata);
        } catch (SpellCompilationException | RuntimeException failure) {
            return null;
        }
        return metadata.getStat(EnumSpellStat.POTENCY);
    }

    @GameTest(template = "psi110_empty")
    public static void fortuneTakesWholeLevelsFromOneToHundred(GameTestHelper helper) {
        for (double fortune : new double[]{1, 3, 100}) {
            Integer potency = compiledPotency(fortune);
            helper.assertTrue(potency != null && potency == 150 + (int) fortune * 100,
                    "Fortune " + fortune + " must compile with potency " + (150 + (int) fortune * 100) + ", got " + potency);
        }
        for (double fortune : new double[]{0, -1, 1.5, 101, 128, 1.0E9, Double.NaN, Double.POSITIVE_INFINITY}) {
            helper.assertTrue(compiledPotency(fortune) == null, "Fortune " + fortune + " must not compile");
        }

        FakePlayer caster = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "fortune-caster"));
        caster.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1))));
        BlockPos stonePos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
        Vector3 position = new Vector3(stonePos.getX() + 0.5, stonePos.getY() + 0.5, stonePos.getZ() + 0.5);
        SpellContext context = new SpellContext().setPlayer(caster);
        for (double fortune : new double[]{1.5, 101, 128}) {
            String error;
            try {
                piece(position, fortune).execute(context);
                error = null;
            } catch (SpellRuntimeException failure) {
                error = failure.getMessage();
            }
            helper.assertTrue(SpellRuntimeException.NON_POSITIVE_VALUE.equals(error),
                    "Fortune " + fortune + " must stop the spell with " + SpellRuntimeException.NON_POSITIVE_VALUE + ", got " + error);
        }
        helper.assertTrue(helper.getLevel().getBlockState(stonePos).is(Blocks.STONE), "A rejected fortune must not break the block");
        helper.succeed();
    }
}
