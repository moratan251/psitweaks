package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.api.value.BlockValue;
import com.moratan251.psitweaks.common.spells.PsitweaksSpellParams;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorGetId;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorGetIdList;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorBlock;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorNbtExists;
import com.moratan251.psitweaks.common.spells.wrapper.StringListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.VectorListWrapper;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.param.ParamVector;

/**
 * Block and Vector values convert between inputs as in 1.21.1: a Vector input takes a Block and reads its position, a
 * Block or contextual input (Registry ID, NBT getters) reads the block at a Vector, and a contextual list input reads
 * the blocks at a Vector List.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BlockVectorConversionGameTests {
    private BlockVectorConversionGameTests() {
    }

    private static Vector3 center(BlockPos pos) {
        return new Vector3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    @GameTest(template = "psi110_empty")
    public static void vectorInputsTakeBlocks(GameTestHelper helper) throws Exception {
        PieceSelectorBlock blockPiece = new PieceSelectorBlock(new Spell());
        helper.assertTrue(new ParamVector(SpellParam.GENERIC_NAME_POSITION, SpellParam.BLUE, false, false).canAccept(blockPiece),
                "A Vector input must take a Block");
        helper.assertTrue(!new ParamVector(SpellParam.GENERIC_NAME_POSITION, SpellParam.BLUE, false, true).canAccept(blockPiece),
                "A constant-only Vector input must not take a Block selector");
        helper.assertTrue(!new ParamNumber(SpellParam.GENERIC_NAME_NUMBER, SpellParam.GREEN, false, false).canAccept(blockPiece),
                "A Number input must not take a Block");

        BlockPos stonePos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
        Object[] raw = {BlockValue.snapshot(helper.getLevel(), stonePos)};
        PieceSelectorBlock reader = new PieceSelectorBlock(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return raw[0];
            }
        };
        SpellContext context = context(helper);
        Object read = reader.getParamValue(context, reader.params.get(SpellParam.GENERIC_NAME_POSITION));
        Vector3 expected = ((BlockValue) raw[0]).positionVector();
        helper.assertTrue(read instanceof Vector3 vector
                        && vector.x == expected.x && vector.y == expected.y && vector.z == expected.z,
                "A Block wired into a Vector input must read as its position: " + read);
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void blockInputsReadTheBlockAtAVector(GameTestHelper helper) throws Exception {
        BlockPos stoneRelative = new BlockPos(2, 1, 2);
        BlockPos chestRelative = new BlockPos(3, 1, 2);
        helper.setBlock(stoneRelative, Blocks.STONE);
        helper.setBlock(chestRelative, Blocks.CHEST);
        BlockPos stonePos = helper.absolutePos(stoneRelative);
        BlockPos chestPos = helper.absolutePos(chestRelative);
        ((ChestBlockEntity) helper.getLevel().getBlockEntity(chestPos)).setItem(0, new ItemStack(Items.APPLE, 3));
        SpellContext context = context(helper);

        Object[] target = {center(stonePos)};
        PieceOperatorGetId getId = new PieceOperatorGetId(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return target[0];
            }
        };
        helper.assertTrue("minecraft:stone".equals(getId.execute(context)),
                "Registry ID of a Vector must name the block there, got " + getId.execute(context));

        Object[] nbtTarget = {center(chestPos)};
        PieceSelectorNbtExists nbtExists = new PieceSelectorNbtExists(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return param.name.equals(PsitweaksSpellParams.NBT_PATH) ? "Items" : nbtTarget[0];
            }
        };
        helper.assertTrue(Double.valueOf(1.0D).equals(nbtExists.execute(context)),
                "NBT Exists at a chest's Vector must find its Items, got " + nbtExists.execute(context));

        Object[] list = {VectorListWrapper.make(List.of(center(stonePos), center(chestPos)))};
        PieceOperatorGetIdList getIds = new PieceOperatorGetIdList(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return list[0];
            }
        };
        Object ids = getIds.execute(context);
        helper.assertTrue(ids instanceof StringListWrapper strings && strings.size() == 2
                        && "minecraft:stone".equals(strings.get(0)) && "minecraft:chest".equals(strings.get(1)),
                "Registry ID List of a Vector List must name the blocks there, got " + ids);

        target[0] = new Vector3(stonePos.getX() + 100.5, stonePos.getY() + 0.5, stonePos.getZ() + 0.5);
        String error;
        try {
            getId.execute(context);
            error = null;
        } catch (SpellRuntimeException failure) {
            error = failure.getMessage();
        }
        helper.assertTrue(SpellRuntimeException.OUTSIDE_RADIUS.equals(error),
                "A Vector out of range must stop the spell with " + SpellRuntimeException.OUTSIDE_RADIUS + ", got " + error);
        helper.succeed();
    }

    private static SpellContext context(GameTestHelper helper) {
        FakePlayer caster = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "block-vector"));
        caster.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1))));
        return new SpellContext().setPlayer(caster);
    }
}
