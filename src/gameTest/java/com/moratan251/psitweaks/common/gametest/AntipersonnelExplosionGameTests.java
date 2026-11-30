package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickExplodeNoDestroy;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;

/**
 * Trick: Antipersonnel Explode leaves dropped items and experience orbs whole and only pushes them, as on 1.21.1, while
 * creatures still take damage and other explosions still destroy items.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AntipersonnelExplosionGameTests {
    private static final String TEMPLATE = "connector_empty";
    private static final Vec3 CENTER = new Vec3(2.5, 2.0, 2.5);

    private AntipersonnelExplosionGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void antipersonnelExplodeKeepsItemsAndOrbs(GameTestHelper helper) throws Exception {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "explode-keeps-items"));
        player.moveTo(helper.absoluteVec(new Vec3(2.5, 1.0, 0.5)));
        ItemEntity item = item(helper, new Vec3(3.5, 2.0, 2.5));
        ExperienceOrb orb = orb(helper, new Vec3(1.5, 2.0, 2.5));
        Husk husk = GameTestPlayers.tough(helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(2.5, 1.0, 4.0)), 100.0F);
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.GLASS);

        Vec3 center = helper.absoluteVec(CENTER);
        explode(new Vector3(center.x, center.y, center.z), 2.0).execute(new SpellContext().setPlayer(player));

        helper.assertTrue(!item.isRemoved(), "the dropped item was destroyed by the explosion");
        helper.assertTrue(!orb.isRemoved(), "the experience orb was destroyed by the explosion");
        helper.assertTrue(item.getItem().getCount() == 1, "the dropped item lost items: " + item.getItem());
        helper.assertTrue(item.getDeltaMovement().x > 0.0, "the dropped item was not pushed away: " + item.getDeltaMovement());
        helper.assertTrue(orb.getDeltaMovement().x < 0.0, "the experience orb was not pushed away: " + orb.getDeltaMovement());
        helper.assertTrue(husk.getHealth() < 100.0F, "the husk took no damage: " + husk.getHealth());
        helper.assertBlockPresent(Blocks.GLASS, new BlockPos(2, 1, 1));
        item.discard();
        orb.discard();
        husk.discard();
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void otherExplosionsStillDestroyItems(GameTestHelper helper) {
        ItemEntity item = item(helper, new Vec3(3.5, 2.0, 2.5));
        ExperienceOrb orb = orb(helper, new Vec3(1.5, 2.0, 2.5));

        Vec3 center = helper.absoluteVec(CENTER);
        helper.getLevel().explode(null, center.x, center.y, center.z, 2.0F, Level.ExplosionInteraction.NONE);

        helper.assertTrue(item.isRemoved(), "a plain explosion no longer destroys dropped items");
        helper.assertTrue(orb.isRemoved(), "a plain explosion no longer destroys experience orbs");
        helper.succeed();
    }

    private static ItemEntity item(GameTestHelper helper, Vec3 relative) {
        Vec3 at = helper.absoluteVec(relative);
        ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, new ItemStack(Items.DIAMOND));
        item.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().addFreshEntity(item);
        return item;
    }

    private static ExperienceOrb orb(GameTestHelper helper, Vec3 relative) {
        Vec3 at = helper.absoluteVec(relative);
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), at.x, at.y, at.z, 5);
        orb.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().addFreshEntity(orb);
        return orb;
    }

    private static PieceTrickExplodeNoDestroy explode(Vector3 position, double power) {
        Map<String, Object> values = Map.of("psi.spellparam.position", position, "psi.spellparam.power", power);
        return new PieceTrickExplodeNoDestroy(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) {
                return values.get(param.name);
            }
        };
    }
}
