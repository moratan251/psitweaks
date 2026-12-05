package com.moratan251.psitweaks.common.gametest;

import mekanism.common.inventory.slot.chemical.GasInventorySlot;
import vazkii.psi.common.item.base.ModItems;
import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.caster.AutonomousCasterPlayer;
import com.moratan251.psitweaks.common.caster.AutonomousCasterSettings;
import com.moratan251.psitweaks.common.caster.AutonomousCasterUpgrade;
import com.moratan251.psitweaks.common.caster.CasterLog;
import com.moratan251.psitweaks.common.caster.VirtualCad;
import com.moratan251.psitweaks.common.chemicals.PsitweaksGases;
import com.moratan251.psitweaks.common.compat.ConnectorMekanism;
import com.moratan251.psitweaks.common.entities.EntityTimeAccelerator;
import com.moratan251.psitweaks.common.items.PsitweaksMekanismItems;
import com.moratan251.psitweaks.common.network.MessageAutonomousCasterAction.Action;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismContainerTypes;
import com.moratan251.psitweaks.common.spells.SpellRange;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorAutonomousCasterPosition;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.MassBlockBreakScheduler;
import com.moratan251.psitweaks.common.storage.idea.IdeaStorageOwnerResolver;
import com.moratan251.psitweaks.common.tile.machine.AutonomousCasterBlockEntity;
import com.moratan251.psitweaks.common.tile.machine.AutonomousCasterUpgradeSlot;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import mekanism.api.AutomationType;
import mekanism.api.RelativeSide;
import mekanism.api.NBTConstants;
import mekanism.api.chemical.gas.GasStack;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.util.ItemDataUtils;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.api.inventory.IInventorySlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ISocketable;
import com.moratan251.psitweaks.common.compat.PsiCapabilities;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.common.core.handler.PlayerDataHandler;

/** 自律詠唱機ブロックの確認。Mekanism がある時だけ呼ばれ、GameTest holder としては走査されない。 */
final class AutonomousCasterChecks {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final String ERROR_PREFIX = "psitweaks.autonomous_caster.error.";

    private AutonomousCasterChecks() {
    }

    private static AutonomousCasterBlockEntity place(GameTestHelper helper) {
        helper.setBlock(POS, PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock().defaultBlockState());
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(POS));
        if (!(blockEntity instanceof AutonomousCasterBlockEntity caster)) {
            throw new GameTestAssertException("The autonomous caster has no block entity");
        }
        return caster;
    }

    private static FakePlayer player(GameTestHelper helper) {
        return new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "[psitweaks_caster_test]"));
    }

    private static void assertLatest(GameTestHelper helper, AutonomousCasterBlockEntity caster, CasterLog.Source source, String text) {
        Optional<CasterLog.Entry> latest = caster.getLog().latest();
        helper.assertTrue(latest.isPresent() && latest.get().source() == source && latest.get().message().getString().contains(text),
                "Expected a " + source + " log entry containing '" + text + "' but found " + latest.map(e -> e.message().getString()));
    }

    private static void assertLatestError(GameTestHelper helper, AutonomousCasterBlockEntity caster, String key) {
        Optional<CasterLog.Entry> latest = caster.getLog().latest();
        boolean matches = latest.isPresent() && latest.get().source() == CasterLog.Source.MACHINE_ERROR
                && latest.get().message().getContents() instanceof TranslatableContents contents
                && (ERROR_PREFIX + key).equals(contents.getKey());
        helper.assertTrue(matches, "Expected machine error " + key + " but found " + latest.map(e -> e.message().getContents()));
        helper.assertTrue(caster.getLastOutcome() == AutonomousCasterBlockEntity.Outcome.FAILURE
                        && caster.getLastFailureSequence() == latest.get().sequence(),
                "The status line does not point at the latest failure");
    }

    static void castsOnRedstonePulse(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        caster.setPsi(1000);
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.debugBullet(42));
        BlockPos power = POS.east();
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null && fake.isAttached(), "The machine did not prepare its caster");
            helper.assertTrue(caster.getLog().isEmpty() && caster.getLoopCounter() == 0, "The machine cast without a signal");
            helper.setBlock(power, Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(2, () -> {
                assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "42");
                helper.assertTrue(caster.getLastOutcome() == AutonomousCasterBlockEntity.Outcome.SUCCESS && caster.getLoopCounter() == 1,
                        "A redstone pulse did not cast the selected bullet once");
                helper.assertTrue(caster.getPsi() == 1000, "A free spell spent Psi");
                helper.runAfterDelay(caster.getCastInterval() + 4, () -> {
                    helper.assertTrue(caster.getLoopCounter() == 1, "Pulse mode cast again while the signal stayed on");
                    helper.setBlock(power, Blocks.AIR);
                    helper.runAfterDelay(2, () -> {
                        helper.setBlock(power, Blocks.REDSTONE_BLOCK);
                        helper.runAfterDelay(2, () -> {
                            List<CasterLog.Entry> entries = caster.getLog().entries();
                            helper.assertTrue(caster.getLoopCounter() == 2, "A second pulse did not cast again");
                            helper.assertTrue(entries.size() == 1 && entries.get(0).repeatCount() == 2,
                                    "Repeated debug output was not merged into one entry");
                            helper.succeed();
                        });
                    });
                });
            });
        });
    }

    static void levelModeRepeatsAtTheInterval(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.setPsi(1000);
        caster.getBulletSlots().get(2).setStack(AutonomousCasterTestSpells.debugBullet(7));
        caster.applySetting(Action.SELECT_BULLET, 2, player);
        caster.applySetting(Action.SET_TRIGGER_MODE, AutonomousCasterBlockEntity.TriggerMode.LEVEL.ordinal(), player);
        caster.applySetting(Action.SET_INTERVAL, 1, player);
        helper.assertTrue(caster.getCastInterval() == AutonomousCasterSettings.minCastInterval(),
                "The cast interval was not clamped to the minimum");
        helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(21, () -> {
            int casts = caster.getLoopCounter();
            helper.assertTrue(casts >= 4 && casts <= 6, "Level mode cast " + casts + " times in 20 ticks at a 4 tick interval");
            helper.setBlock(POS.east(), Blocks.AIR);
            helper.runAfterDelay(2, () -> {
                int stopped = caster.getLoopCounter();
                helper.runAfterDelay(10, () -> {
                    helper.assertTrue(caster.getLoopCounter() == stopped, "Level mode kept casting without a signal");
                    caster.getBulletSlots().get(2).setStack(AutonomousCasterTestSpells.debugBullet(8));
                    helper.runAfterDelay(2, () -> {
                        helper.assertTrue(caster.getLoopCounter() == 0, "Changing the bullet did not reset its loop counter");
                        helper.succeed();
                    });
                });
            });
        });
    }

    static void logsWhyACastFailed(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.applySetting(Action.SET_INTERVAL, 4, player);
        caster.applySetting(Action.CAST_NOW, 0, player);
        helper.runAfterDelay(2, () -> {
            assertLatestError(helper, caster, "no_spell");
            caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.blinkBullet(1));
            caster.setPsi(0);
            caster.applySetting(Action.CAST_NOW, 0, player);
            helper.runAfterDelay(6, () -> {
                assertLatestError(helper, caster, "no_psi");
                caster.setPsi(10);
                caster.applySetting(Action.CAST_NOW, 0, player);
                helper.runAfterDelay(6, () -> {
                    assertLatestError(helper, caster, "not_enough_psi");
                    helper.assertTrue(caster.getPsi() == 10, "A refused cast spent Psi");
                    caster.setPsi(1000);
                    caster.applySetting(Action.CAST_NOW, 0, player);
                    helper.runAfterDelay(6, () -> {
                        helper.assertTrue(caster.getLastOutcome() == AutonomousCasterBlockEntity.Outcome.SUCCESS,
                                "An affordable spell did not succeed: " + caster.getLog().latest().map(e -> e.message().getString()));
                        helper.assertTrue(caster.getPsi() < 1000 && caster.getPsi() > 0, "The spell cost was not taken from internal Psi");
                        helper.succeed();
                    });
                });
            });
        });
    }

    static void ignoresSignalPresentWhenPlaced(GameTestHelper helper) {
        helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
        AutonomousCasterBlockEntity caster = place(helper);
        caster.setPsi(1000);
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.debugBullet(3));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(caster.hasSignal() && caster.getLoopCounter() == 0 && caster.getLog().isEmpty(),
                    "A signal that was already on when the machine was placed caused a cast");
            helper.setBlock(POS.east(), Blocks.AIR);
            helper.runAfterDelay(2, () -> {
                helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(caster.getLoopCounter() == 1, "A new pulse after placement did not cast");
                    helper.succeed();
                });
            });
        });
    }

    static void mirrorsItsInventory(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        helper.assertTrue(caster.getItemSlots().size() == Inventory.INVENTORY_SIZE, "The machine does not have 36 item slots");
        caster.getItemSlots().get(2).setStack(new ItemStack(Items.STONE, 5));
        caster.getItemSlots().get(30).setStack(new ItemStack(Items.BRICK, 4));
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine did not prepare its caster");
            var inventory = fake.getInventory();
            helper.assertTrue(inventory.getItem(2).is(Items.STONE) && inventory.getItem(2).getCount() == 5,
                    "Machine items were not mirrored to the caster's hotbar");
            helper.assertTrue(inventory.getItem(30).is(Items.BRICK) && inventory.getItem(30).getCount() == 4,
                    "Machine items were not mirrored to the caster's inventory outside the hotbar");
            helper.assertTrue(inventory.getItem(AutonomousCasterPlayer.CAD_SLOT).getItem() instanceof ICAD
                            && PsiAPI.getPlayerCADSlot(fake) == AutonomousCasterPlayer.CAD_SLOT,
                    "Psi does not find the virtual CAD in the caster's inventory");
            // 術式がアイテムを使い、ホットバー外とオフハンドに別のアイテムを受け取り、CAD 枠を空けた場合
            inventory.getItem(2).shrink(2);
            inventory.setItem(20, new ItemStack(Items.APPLE, 3));
            inventory.offhand.set(0, new ItemStack(Items.BREAD, 2));
            inventory.setItem(AutonomousCasterPlayer.CAD_SLOT, ItemStack.EMPTY);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(caster.getItemSlots().get(2).getStack().getCount() == 3,
                        "Items used by the caster were not taken from the machine");
                helper.assertTrue(inventory.getItem(20).is(Items.APPLE) && caster.getItemSlots().get(20).getStack().is(Items.APPLE)
                                && count(caster.getItemSlots(), Items.APPLE) == 3,
                        "Items given to the caster outside the hotbar did not stay in the same machine slot");
                helper.assertTrue(inventory.offhand.get(0).isEmpty() && count(caster.getItemSlots(), Items.BREAD) == 2,
                        "Items given to the caster's off hand were not stored in the machine");
                helper.assertTrue(inventory.getItem(AutonomousCasterPlayer.CAD_SLOT) == caster.getVirtualCad(),
                        "The virtual CAD was not put back");
                helper.assertTrue(!caster.getItemSlots().get(0).isItemValid(caster.getVirtualCad().copy()),
                        "A CAD was accepted as a held item");
                caster.getItemSlots().get(4).setStack(new ItemStack(Items.DIRT, 7));
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(inventory.getItem(4).is(Items.DIRT) && inventory.getItem(4).getCount() == 7,
                            "Machine slot changes did not reach the caster");
                    helper.succeed();
                });
            });
        });
    }

    /**
     * F-010: 機械のスロットと Caster の持ち物の片方だけが変わった直後に、もう片方から取り出しても増えない
     * （遅れて動く術式が使った直後の GUI・エジェクター、GUI で取り出した直後の遅れて動く術式）。
     */
    static void doesNotDoubleItemsWhileTheCopiesDisagree(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        caster.getItemSlots().get(3).setStack(new ItemStack(Items.DIAMOND, 64));
        caster.getItemSlots().get(5).setStack(new ItemStack(Items.DIRT, 10));
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine has no caster");
            var inventory = fake.getInventory();
            helper.assertTrue(inventory.getItem(3).getCount() == 64, "The diamonds were not mirrored to the caster");
            // 遅れて動く術式が Caster 側から預け入れた直後、同じ tick のうちに機械から取り出す。
            inventory.getItem(3).shrink(64);
            ItemStack taken = caster.getItemSlots().get(3).extractItem(64, mekanism.api.Action.EXECUTE, AutomationType.EXTERNAL);
            helper.assertTrue(taken.isEmpty(), "Items a spell had already used were taken again from the machine: " + taken);
            // 機械から取り出した直後に、遅れて動く術式が Caster 側を読む。
            ItemStack dirt = caster.getItemSlots().get(5).extractItem(10, mekanism.api.Action.EXECUTE, AutomationType.EXTERNAL);
            helper.assertTrue(dirt.getCount() == 10, "The dirt could not be taken out of the machine");
            helper.assertTrue(inventory.getItem(5).isEmpty(),
                    "The caster still held what was taken out of the machine: " + inventory.getItem(5));
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(caster.getItemSlots().get(3).getStack().isEmpty() && inventory.getItem(3).isEmpty(),
                        "The used diamonds came back");
                helper.assertTrue(caster.getItemSlots().get(5).getStack().isEmpty() && inventory.getItem(5).isEmpty(),
                        "The dirt taken out came back");
                helper.succeed();
            });
        });
    }

    /** F-011: Caster 側を変えた直後に保存しても、destroyBlock で壊しても、最後の変化が保存と回収アイテムに入る。 */
    static void keepsTheCastersLastChangeWhenSavedOrBroken(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        caster.getItemSlots().get(6).setStack(new ItemStack(Items.APPLE, 8));
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine has no caster");
            var inventory = fake.getInventory();
            // 術式が Caster 側の物を入れ替えた直後（次の tick の突き合わせより前）に保存する。チャンクのアンロードと同じ順番。
            inventory.setItem(6, new ItemStack(Items.GOLD_INGOT, 5));
            String saved = caster.saveWithoutMetadata().toString();
            helper.assertTrue(saved.contains("minecraft:gold_ingot") && !saved.contains("minecraft:apple"),
                    "The save missed the caster's last change: " + saved);

            // destroyBlock・爆発・設定ツールは、ブロックを消す前に回収アイテムを作る。
            inventory.setItem(6, new ItemStack(Items.EMERALD, 3));
            BlockPos absolute = helper.absolutePos(POS);
            helper.getLevel().destroyBlock(absolute, true);
            List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(2));
            ItemStack machine = drops.stream().map(ItemEntity::getItem)
                    .filter(stack -> stack.is(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.asItem()))
                    .findFirst().orElse(ItemStack.EMPTY);
            List<ItemStack> held = heldItems(machine);
            drops.forEach(Entity::discard);
            helper.assertTrue(!machine.isEmpty(), "Breaking the machine did not drop it");
            helper.assertTrue(held.stream().anyMatch(stack -> stack.is(Items.EMERALD) && stack.getCount() == 3)
                            && held.stream().noneMatch(stack -> stack.is(Items.GOLD_INGOT)),
                    "The recovered machine missed the caster's last change: " + held);
            helper.succeed();
        });
    }

    private static int count(List<IInventorySlot> slots, Item item) {
        int total = 0;
        for (IInventorySlot slot : slots) {
            if (slot.getStack().is(item)) {
                total += slot.getStack().getCount();
            }
        }
        return total;
    }

    static void restoresPsiFromEcho(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        helper.assertTrue(!caster.supportsUpgrades(), "The machine accepts Mekanism's upgrades");
        var hydrogen = new GasStack(mekanism.common.registries.MekanismGases.HYDROGEN.get(), 100);
        helper.assertTrue(!caster.getEchoTank().isValid(hydrogen), "The echo tank accepted another gas");
        // 既定の 1 mB で 1 Psi なら 100 Psi。1 tick に 25 Psi ずつなので 10 tick で回り切る。
        caster.getEchoTank().insert(new GasStack(PsitweaksGases.PSIONIC_ECHO.get(), 100), mekanism.api.Action.EXECUTE,
                AutomationType.INTERNAL);
        helper.runAfterDelay(10, () -> {
            int expected = (int) Math.floor(100 / AutonomousCasterSettings.echoPerPsi() + 1.0E-9D);
            helper.assertTrue(caster.getPsi() == expected, "100 mB of echo restored " + caster.getPsi() + " Psi instead of " + expected);
            helper.assertTrue(caster.getEchoTank().getStored() < AutonomousCasterSettings.echoPerPsi(),
                    "Echo was not consumed at the configured rate");
            helper.assertTrue(caster.getRedstoneLevel() > 0, "The comparator output ignored internal Psi");
            caster.setPsi(0);
            helper.assertTrue(caster.getRedstoneLevel() == 0, "The comparator output stayed on with no Psi");
            helper.succeed();
        });
    }

    /** 休眠の後の返却など、詠唱の外で Caster の Psi が増えた分も機械に残る。返却の上限（最大 Psi）は機械の容量。 */
    static void keepsPsiReturnedAfterTheCast(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        int capacity = AutonomousCasterSettings.psiCapacity();
        int start = capacity * 4 / 5;
        int returned = capacity / 10;
        caster.setPsi(start);
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine has no caster");
            PlayerDataHandler.PlayerData data = PlayerDataHandler.get(fake);
            helper.assertTrue(data.getTotalPsi() == capacity,
                    "The caster's max Psi is " + data.getTotalPsi() + " instead of the machine's " + capacity);
            helper.assertTrue(data.getAvailablePsi() == start, "The caster's Psi does not follow the machine");
            data.deductPsi(-returned, 0, false, true);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(caster.getPsi() == start + returned,
                        "Psi returned outside a cast was lost: " + caster.getPsi() + " instead of " + (start + returned));
                helper.assertTrue(data.getAvailablePsi() == caster.getPsi(), "The caster's Psi does not follow the machine");
                helper.succeed();
            });
        });
    }

    /** 視線の表示に使う目の位置と向きが詠唱主体と一致し、向きは GUI を閉じた後の表示のためにブロックの更新でも送られる。 */
    static void showsWhereTheCasterLooks(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        // Caster は最初の tick に作られ、そのときの向きを向く。
        caster.applySetting(Action.SET_YAW, 30, player);
        caster.applySetting(Action.SET_PITCH, -20, player);
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine has no caster");
            helper.assertTrue(fake.getEyePosition().distanceTo(caster.eyePosition()) < 1.0E-6,
                    "The shown eye position " + caster.eyePosition() + " is not the caster's " + fake.getEyePosition());
            helper.assertTrue(fake.getLookAngle().distanceTo(caster.lookVector()) < 1.0E-6,
                    "The shown line of sight " + caster.lookVector() + " is not the caster's " + fake.getLookAngle());
            CompoundTag update = caster.getReducedUpdateTag();
            helper.assertTrue(update.getInt("YawOffset") == 30 && update.getInt("Pitch") == -20,
                    "The block update does not carry the look angles: " + update);
            helper.assertTrue(!caster.isClientRendering(), "The line of sight is shown before the tab is used");
            caster.toggleClientRendering();
            helper.assertTrue(caster.isClientRendering(), "The tab did not turn the line of sight on");
            helper.succeed();
        });
    }

    static void keepsContentsWhenBroken(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        // 新品（既定の設定・一度も動いていない）なら設定もメモリも付けず、新品の機械と重ねられるようにする。
        helper.assertTrue(!sustained(caster).contains(AutonomousCasterBlockEntity.TAG_STORED_SETTINGS)
                        && !sustained(caster).contains(AutonomousCasterBlockEntity.TAG_STORED_MEMORY),
                "A new machine already carries settings or memory");
        ItemStack bullet = AutonomousCasterTestSpells.debugBullet(5);
        ItemStack dye = new ItemStack(ModItems.cadColorizerRed);
        caster.getBulletSlots().get(1).setStack(bullet.copy());
        caster.getDyeSlot().setStack(dye.copy());
        caster.getItemSlots().get(3).setStack(new ItemStack(Items.STONE, 9));
        caster.getItemSlots().get(35).setStack(new ItemStack(Items.BRICK, 6));
        // 容量のアップグレードを入れて満タンにし、置き直したときに Psi を容量で削らないことも確かめる。
        caster.getCasterUpgradeSlots().get(2).setStack(upgrade(AutonomousCasterUpgrade.PSI_CAPACITY));
        int capacity = AutonomousCasterSettings.psiCapacity() + AutonomousCasterSettings.upgradePsiCapacity();
        caster.setPsi(capacity);
        caster.getEchoTank().insert(new GasStack(PsitweaksGases.PSIONIC_ECHO.get(), 2000), mekanism.api.Action.EXECUTE,
                AutomationType.INTERNAL);
        caster.getLog().add(CasterLog.Source.CASTER_MESSAGE, net.minecraft.network.chat.Component.literal("before"), 0);
        // 設定は残る。信号がないので、レベルにしても詠唱しない。
        FakePlayer player = player(helper);
        caster.applySetting(Action.SELECT_BULLET, 1, player);
        caster.applySetting(Action.SELECT_ITEM_SLOT, 4, player);
        caster.applySetting(Action.SET_TRIGGER_MODE, AutonomousCasterBlockEntity.TriggerMode.LEVEL.ordinal(), player);
        caster.applySetting(Action.SET_INTERVAL, 37, player);
        caster.applySetting(Action.SET_YAW, -45, player);
        caster.applySetting(Action.SET_PITCH, 30, player);
        Vector3 saved = new Vector3(1, 2, 3);
        int[] timeBefore = new int[1];
        helper.runAfterDelay(1, () -> {
            // 内蔵 CAD は最初の tick に組み立てる。メモリ（ベクトル記憶）も残る。
            ItemStack cad = caster.getVirtualCad();
            helper.assertTrue(cad.getItem() instanceof ICAD, "The internal CAD was not built");
            try {
                ((ICAD) cad.getItem()).setStoredVector(cad, 2, saved.copy());
            } catch (SpellRuntimeException e) {
                throw new GameTestAssertException("Saving a vector to the internal CAD failed: " + e.getMessage());
            }
        });
        helper.runAfterDelay(2, () -> {
            BlockPos absolute = helper.absolutePos(POS);
            ItemStack cadBefore = caster.getVirtualCad();
            timeBefore[0] = ((ICAD) cadBefore.getItem()).getTime(cadBefore);
            helper.assertTrue(timeBefore[0] > 0, "The internal CAD's time did not advance");
            helper.getLevel().destroyBlock(absolute, true);
            List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(2));
            ItemStack machine = drops.stream().map(ItemEntity::getItem)
                    .filter(stack -> stack.is(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.asItem()))
                    .findFirst().orElse(ItemStack.EMPTY);
            helper.assertTrue(!machine.isEmpty(), "Breaking the machine did not drop it");
            helper.assertTrue(drops.size() == 1, "Breaking the machine scattered its contents: " + drops.size() + " drops");
            Integer storedPsi = storedPsi(machine);
            helper.assertTrue(storedPsi != null && storedPsi == capacity,
                    "The internal Psi was not stored on the machine item: " + storedPsi);
            List<ItemStack> items = heldItems(machine);
            helper.assertTrue(!items.isEmpty() && items.stream().anyMatch(stack -> ItemStack.isSameItemSameTags(stack, bullet)),
                    "The bullet was not stored on the machine item");
            helper.assertTrue(machineData(machine).contains(AutonomousCasterBlockEntity.TAG_STORED_SETTINGS),
                    "The settings were not stored on the machine item");
            VirtualCad.Memory memory = storedMemory(machineData(machine));
            helper.assertTrue(memory != null && memory.storedValueCount() == 1,
                    "The internal CAD's memory was not stored on the machine item: " + memory);
            drops.forEach(Entity::discard);

            helper.setBlock(POS, PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock().defaultBlockState());
            if (!(helper.getLevel().getBlockEntity(absolute) instanceof AutonomousCasterBlockEntity restored)) {
                throw new GameTestAssertException("The machine could not be placed again");
            }
            BlockState placedState = helper.getLevel().getBlockState(absolute);
            placedState.getBlock().setPlacedBy(helper.getLevel(), absolute, placedState, null, machine);
            helper.assertTrue(ItemStack.isSameItemSameTags(restored.getBulletSlots().get(1).getStack(), bullet),
                    "The bullet did not come back");
            helper.assertTrue(ItemStack.isSameItem(restored.getDyeSlot().getStack(), dye),
                    "The colorizer did not come back");
            helper.assertTrue(restored.getItemSlots().get(3).getStack().getCount() == 9
                    && restored.getItemSlots().get(35).getStack().is(Items.BRICK)
                    && restored.getItemSlots().get(35).getStack().getCount() == 6, "The held items did not come back");
            // 9スロットだった頃の機械と保存の番号を合わせるため、エコー補充スロットはホットバーの直後のまま。
            helper.assertTrue(restored.getInventorySlots(null).get(AutonomousCasterBlockEntity.BULLET_SLOTS + 1
                            + AutonomousCasterBlockEntity.HOTBAR_SLOTS) instanceof GasInventorySlot,
                    "The echo fill slot moved, so machines saved before would load their items into the wrong slots");
            helper.assertTrue(restored.hasCasterUpgrade(AutonomousCasterUpgrade.PSI_CAPACITY)
                    && restored.getCasterUpgradeSlots().get(2).getCount() == 1, "The upgrade did not come back");
            helper.assertTrue(restored.getEchoTank().getStored() == 2000, "The echo gas did not come back");
            helper.assertTrue(restored.getPsi() == capacity, "The internal Psi did not come back: " + restored.getPsi());
            helper.assertTrue(restored.getLog().isEmpty(), "The log was carried over");
            helper.assertTrue(restored.getSelectedBullet() == 1 && restored.getSelectedItemSlot() == 4
                            && restored.getTriggerMode() == AutonomousCasterBlockEntity.TriggerMode.LEVEL
                            && restored.getCastInterval() == 37 && restored.getYawOffset() == -45 && restored.getPitch() == 30,
                    "The settings did not come back: bullet " + restored.getSelectedBullet() + ", slot " + restored.getSelectedItemSlot()
                            + ", " + restored.getTriggerMode() + ", interval " + restored.getCastInterval() + ", yaw "
                            + restored.getYawOffset() + ", pitch " + restored.getPitch());
            ItemStack restoredCad = restored.getVirtualCad();
            helper.assertTrue(restoredCad.getItem() instanceof ICAD && VirtualCad.isVirtualCad(restoredCad),
                    "The internal CAD was not rebuilt from the stored memory");
            ICAD restoredIcad = (ICAD) restoredCad.getItem();
            try {
                helper.assertTrue(saved.equals(restoredIcad.getStoredVector(restoredCad, 2)),
                        "The saved vector did not come back: " + restoredIcad.getStoredVector(restoredCad, 2));
            } catch (SpellRuntimeException e) {
                throw new GameTestAssertException("Reading the restored memory failed: " + e.getMessage());
            }
            helper.assertTrue(restoredIcad.getTime(restoredCad) >= timeBefore[0], "The internal CAD's time went back to 0");
            helper.assertTrue(restored.getMemoryUsed() == 1, "The memory count is " + restored.getMemoryUsed());
            helper.runAfterDelay(1, () -> {
                // 組み立て直した後もメモリは残り、選択中の術式弾は内蔵 CAD の選択ソケットに合う。
                ItemStack rebuilt = restored.getVirtualCad();
                helper.assertTrue(VirtualCad.selectedSlot(rebuilt) == 1, "The internal CAD selects socket " + VirtualCad.selectedSlot(rebuilt));
                helper.assertTrue(restored.getMemoryUsed() == 1, "The memory was lost when the CAD was rebuilt");
                // 設定ウィンドウの消去でメモリは空になるが、時刻は残る。
                restored.applySetting(Action.CLEAR_MEMORY, 0, player);
                helper.assertTrue(restored.getMemoryUsed() == 0, "Clearing left " + restored.getMemoryUsed() + " values");
                VirtualCad.Memory cleared = storedMemory(sustained(restored));
                helper.assertTrue(cleared != null && cleared.storedValueCount() == 0 && cleared.cad().getInt("Time") > 0,
                        "After clearing, the item would carry " + cleared);
                // 既定の設定に戻すと設定は付けない。空の機械は Psi を付けずに回収し、新品の機械と重ねられるようにする。
                restored.applySetting(Action.SELECT_BULLET, 0, player);
                restored.applySetting(Action.SELECT_ITEM_SLOT, 0, player);
                restored.applySetting(Action.SET_TRIGGER_MODE, AutonomousCasterBlockEntity.TriggerMode.PULSE.ordinal(), player);
                restored.applySetting(Action.SET_INTERVAL, AutonomousCasterSettings.defaultCastInterval(), player);
                restored.applySetting(Action.SET_YAW, 0, player);
                restored.applySetting(Action.SET_PITCH, 0, player);
                helper.assertTrue(!sustained(restored).contains(AutonomousCasterBlockEntity.TAG_STORED_SETTINGS),
                        "A machine with the default settings kept the settings component");
                restored.setPsi(0);
                helper.assertTrue(!sustained(restored).contains(AutonomousCasterBlockEntity.TAG_STORED_PSI),
                        "A machine without Psi kept the Psi component");
                helper.succeed();
            });
        });
    }

    /**
     * Mekanism の設定カードは側面の設定を写すが、内部 Psi・設定・内蔵 CAD のメモリは写さない（回収したアイテムにだけ残す）。
     * 直す前に写したカードを貼っても、それらは変わらない。
     */
    static void configurationCardCopiesOnlyTheSideConfig(GameTestHelper helper) {
        BlockPos targetPos = new BlockPos(0, 1, 2);
        AutonomousCasterBlockEntity source = place(helper);
        helper.setBlock(targetPos, PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock().defaultBlockState());
        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(targetPos)) instanceof AutonomousCasterBlockEntity target)) {
            throw new GameTestAssertException("The second autonomous caster has no block entity");
        }
        FakePlayer player = player(helper);
        source.setPsi(AutonomousCasterSettings.psiCapacity());
        source.applySetting(Action.SELECT_BULLET, 1, player);
        source.applySetting(Action.SET_TRIGGER_MODE, AutonomousCasterBlockEntity.TriggerMode.LEVEL.ordinal(), player);
        source.applySetting(Action.SET_INTERVAL, 37, player);
        source.applySetting(Action.SET_YAW, -45, player);
        ConfigInfo sourceItems = source.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(sourceItems != null, "The machine has no item side config");
        sourceItems.setDataType(DataType.OUTPUT, RelativeSide.TOP);
        helper.runAfterDelay(1, () -> {
            ItemStack cad = source.getVirtualCad();
            helper.assertTrue(cad.getItem() instanceof ICAD, "The internal CAD was not built");
            try {
                ((ICAD) cad.getItem()).setStoredVector(cad, 2, new Vector3(1, 2, 3));
            } catch (SpellRuntimeException e) {
                throw new GameTestAssertException("Saving a vector to the internal CAD failed: " + e.getMessage());
            }
        });
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(source.getMemoryUsed() == 1, "The source machine has no memory to copy");
            CompoundTag card = source.getConfigurationData(player);
            helper.assertTrue(!card.contains(AutonomousCasterBlockEntity.TAG_STORED_PSI)
                            && !card.contains(AutonomousCasterBlockEntity.TAG_STORED_SETTINGS)
                            && !card.contains(AutonomousCasterBlockEntity.TAG_STORED_MEMORY),
                    "The configuration card took the internal Psi, settings or memory: " + card.getAllKeys());
            target.setConfigurationData(player, card);
            ConfigInfo targetItems = target.getConfig().getConfig(TransmissionType.ITEM);
            helper.assertTrue(targetItems != null && targetItems.getDataType(RelativeSide.TOP) == DataType.OUTPUT,
                    "The configuration card did not copy the side config");

            // 直す前のカードには、回収したアイテムと同じ内部 Psi・設定・メモリが入っている。
            CompoundTag oldCard = card.copy();
            source.writeSustainedData(oldCard);
            helper.assertTrue(oldCard.contains(AutonomousCasterBlockEntity.TAG_STORED_PSI)
                            && oldCard.contains(AutonomousCasterBlockEntity.TAG_STORED_SETTINGS)
                            && oldCard.contains(AutonomousCasterBlockEntity.TAG_STORED_MEMORY),
                    "The old-style card is missing the stored data: " + oldCard.getAllKeys());
            target.setConfigurationData(player, oldCard);
            helper.assertTrue(target.getPsi() == 0, "The configuration card filled the empty machine with " + target.getPsi() + " Psi");
            helper.assertTrue(target.getSelectedBullet() == 0
                            && target.getTriggerMode() == AutonomousCasterBlockEntity.TriggerMode.PULSE
                            && target.getCastInterval() == AutonomousCasterSettings.defaultCastInterval()
                            && target.getYawOffset() == 0,
                    "The configuration card changed the settings: bullet " + target.getSelectedBullet() + ", "
                            + target.getTriggerMode() + ", interval " + target.getCastInterval() + ", yaw " + target.getYawOffset());
            helper.assertTrue(target.getMemoryUsed() == 0, "The configuration card copied " + target.getMemoryUsed() + " memory values");
            helper.assertTrue(source.getPsi() == AutonomousCasterSettings.psiCapacity(), "Copying changed the source machine's Psi");
            helper.succeed();
        });
    }

    /**
     * 術式（Trick: Break Block）で機械自身を壊しても、機械は置き直されず、内蔵 CAD は落ちない。選択中のホットバーの物は
     * 機械のアイテムに入って落ち、詠唱で払った Psi も回収したアイテムに残らない。詠唱の後に稼働表示へ切り替わる、
     * 休止中の機械で確かめる。
     */
    static void breaksItselfWithoutComingBackOrDroppingItsCad(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        int start = 1000;
        caster.setPsi(start);
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.breakMachineBullet());
        caster.getItemSlots().get(0).setStack(new ItemStack(Items.IRON_SWORD));
        caster.getItemSlots().get(20).setStack(new ItemStack(Items.BRICK, 6));
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null && fake.getMainHandItem().is(Items.IRON_SWORD), "The caster does not hold the sword");
            helper.assertTrue(!caster.getActive(), "The machine is not idle, so the switch to active is not tested");
            caster.applySetting(Action.CAST_NOW, 0, player(helper));
            helper.runAfterDelay(4, () -> {
                ItemStack machine = takeOnlyTheMachineDrop(helper);
                helper.assertBlockPresent(Blocks.AIR, POS);
                List<ItemStack> items = heldItems(machine);
                helper.assertTrue(!items.isEmpty() && items.stream().anyMatch(stack -> stack.is(Items.IRON_SWORD))
                                && items.stream().anyMatch(stack -> stack.is(Items.BRICK) && stack.getCount() == 6),
                        "The held sword or the other items were not stored on the machine item");
                Integer storedPsi = storedPsi(machine);
                helper.assertTrue(storedPsi != null && storedPsi > 0 && storedPsi < start,
                        "The machine item kept " + storedPsi + " Psi; the spell that broke it should have cost some of " + start);
                helper.assertTrue(!fake.isAttached() && fake.getMainHandItem().isEmpty(),
                        "The detached caster got a copy of the sword back");
                helper.succeed();
            });
        });
    }

    /** 作動式: 大規模ブロック破壊で機械自身を壊しても、内蔵 CAD の写しは落ちず、選択中のホットバーの物は機械のアイテムに残る。 */
    static void massBreakOfItselfKeepsTheHeldItem(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        caster.getItemSlots().get(0).setStack(new ItemStack(Items.IRON_SWORD));
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null && fake.getMainHandItem().is(Items.IRON_SWORD), "The caster does not hold the sword");
            BlockPos absolute = helper.absolutePos(POS);
            Vector3 focal = new Vector3(absolute.getX() + 0.5, absolute.getY() + 0.5, absolute.getZ() + 0.5);
            try {
                MassBlockBreakScheduler.schedule(fake, helper.getLevel(), focal, 1.0, List.of(absolute),
                        caster.getVirtualCad().copy(), state -> true);
            } catch (SpellRuntimeException e) {
                throw new GameTestAssertException("The mass break could not be scheduled: " + e.getMessage());
            }
            helper.runAfterDelay(10, () -> {
                ItemStack machine = takeOnlyTheMachineDrop(helper);
                helper.assertBlockPresent(Blocks.AIR, POS);
                List<ItemStack> items = heldItems(machine);
                helper.assertTrue(!items.isEmpty() && items.stream().anyMatch(stack -> stack.is(Items.IRON_SWORD)),
                        "The held sword was not stored on the machine item");
                helper.assertTrue(fake.getMainHandItem().isEmpty(), "The detached caster got a copy of the sword back");
                helper.succeed();
            });
        });
    }

    /**
     * 作動式: 時間加速で動かしている機械が術式（Trick: Break Block）で自分自身を壊しても、壊れた機械はその tick の残りの回数を
     * 動かない: 置き直されず、詠唱主体を作り直さず、もう一度詠唱しない。{@code levelMode} が真なら信号が続くレベルで、偽なら
     * 手動の詠唱で確かめる。
     */
    static void anAcceleratedMachineThatBreaksItselfStaysBroken(GameTestHelper helper, boolean levelMode) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.setPsi(1000);
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.breakMachineBullet());
        caster.getItemSlots().get(0).setStack(new ItemStack(Items.IRON_SWORD));
        caster.getItemSlots().get(20).setStack(new ItemStack(Items.BRICK, 6));
        if (levelMode) {
            caster.applySetting(Action.SET_TRIGGER_MODE, AutonomousCasterBlockEntity.TriggerMode.LEVEL.ordinal(), player);
        }
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(caster.getCaster() != null && caster.getLoopCounter() == 0, "The machine is not ready to cast");
            EntityTimeAccelerator accelerator = new EntityTimeAccelerator(helper.getLevel(), helper.absolutePos(POS));
            accelerator.setTimeRate(64);
            accelerator.setRemainingTime(200);
            helper.getLevel().addFreshEntity(accelerator);
            if (levelMode) {
                helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
            } else {
                caster.applySetting(Action.CAST_NOW, 0, player);
            }
            helper.runAfterDelay(4, () -> {
                helper.assertBlockPresent(Blocks.AIR, POS);
                ItemStack machine = takeOnlyTheMachineDrop(helper);
                List<ItemStack> items = heldItems(machine);
                helper.assertTrue(!items.isEmpty() && items.stream().anyMatch(stack -> stack.is(Items.IRON_SWORD))
                                && items.stream().anyMatch(stack -> stack.is(Items.BRICK) && stack.getCount() == 6),
                        "The items were not stored on the machine item");
                helper.assertTrue(caster.isRemoved() && caster.getCaster() == null, "The broken machine prepared a caster again");
                helper.assertTrue(caster.getLoopCounter() <= 1,
                        "The broken machine cast " + caster.getLoopCounter() + " times; it should stop at the cast that broke it");
                helper.assertTrue(!accelerator.isAlive(), "The time accelerator stayed on the broken machine");
                // ほかの mod の加速のように、覚えていた機械と元のブロックで動かされても同じ。
                tickAsRemembered(helper, caster, 40);
                helper.assertBlockPresent(Blocks.AIR, POS);
                helper.assertTrue(caster.getCaster() == null && caster.getLoopCounter() <= 1,
                        "The broken machine ran again when something ticked it");
                helper.succeed();
            });
        });
    }

    /** 機械のブロックエンティティを、その機械が覚えているブロックの ticker で {@code times} 回動かす（取り除かれた後でも）。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void tickAsRemembered(GameTestHelper helper, AutonomousCasterBlockEntity caster, int times) {
        BlockState remembered = caster.getBlockState();
        BlockEntityTicker ticker = remembered.getTicker(helper.getLevel(), (BlockEntityType) caster.getType());
        if (ticker == null) {
            throw new GameTestAssertException("The autonomous caster has no server ticker");
        }
        for (int i = 0; i < times; i++) {
            ticker.tick(helper.getLevel(), caster.getBlockPos(), remembered, caster);
        }
    }

    /** 機械の周りに落ちた物が機械のアイテム1つだけで、内蔵 CAD が落ちていないことを確かめ、機械のアイテムを返す。 */
    private static ItemStack takeOnlyTheMachineDrop(GameTestHelper helper) {
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3));
        List<ItemStack> stacks = drops.stream().map(drop -> drop.getItem().copy()).toList();
        // 同時に動く他のテストの「何も落ちていない」確認に掛からないよう、確かめる前に片付ける。
        drops.forEach(Entity::discard);
        helper.assertTrue(stacks.stream().noneMatch(stack -> stack.getItem() instanceof ICAD), "A CAD was dropped: " + stacks);
        helper.assertTrue(stacks.size() == 1 && stacks.get(0).is(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.asItem()),
                "Breaking the machine dropped something else than the machine: " + stacks);
        return stacks.get(0);
    }

    /** 術式弾スロットが8個だった頃に保存・回収した機械を読んでも、中身が元のスロットに戻る。 */
    static void readsMachinesSavedWithEightBullets(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        ItemStack bullet = AutonomousCasterTestSpells.debugBullet(5);
        ItemStack dye = new ItemStack(ModItems.cadColorizerRed);
        caster.getBulletSlots().get(7).setStack(bullet.copy());
        caster.getDyeSlot().setStack(dye.copy());
        caster.getItemSlots().get(0).setStack(new ItemStack(Items.STONE, 3));
        caster.getItemSlots().get(35).setStack(new ItemStack(Items.BRICK, 6));
        helper.runAfterDelay(2, () -> {
            ISocketable sockets = PsiCapabilities.socketable(caster.getVirtualCad());
            helper.assertTrue(AutonomousCasterBlockEntity.BULLET_SLOTS == ISocketable.MAX_ASSEMBLER_SLOTS
                            && sockets != null && sockets.getLastSlot() == AutonomousCasterBlockEntity.BULLET_SLOTS - 1,
                    "The internal CAD does not have one socket per bullet slot");
            readsOldSaves(helper, caster, bullet, dye);
            helper.succeed();
        });
    }

    private static void readsOldSaves(GameTestHelper helper, AutonomousCasterBlockEntity caster, ItemStack bullet, ItemStack dye) {
        List<IInventorySlot> slots = caster.getInventorySlots(null);
        // 今の保存データはそのまま読む。
        CompoundTag current = caster.saveWithoutMetadata();
        slots.forEach(IInventorySlot::setEmpty);
        caster.load(current);
        assertRestored(helper, caster, bullet, dye, "a machine saved now");
    }

    private static void assertRestored(GameTestHelper helper, AutonomousCasterBlockEntity caster, ItemStack bullet, ItemStack dye,
            String source) {
        List<IInventorySlot> bullets = caster.getBulletSlots();
        helper.assertTrue(ItemStack.isSameItemSameTags(bullets.get(7).getStack(), bullet)
                        && bullets.subList(8, bullets.size()).stream().allMatch(IInventorySlot::isEmpty),
                "The bullets of " + source + " came back in the wrong slots");
        helper.assertTrue(ItemStack.isSameItem(caster.getDyeSlot().getStack(), dye),
                "The colorizer of " + source + " did not come back");
        helper.assertTrue(caster.getItemSlots().get(0).getStack().is(Items.STONE)
                        && caster.getItemSlots().get(35).getStack().is(Items.BRICK)
                        && caster.getItemSlots().get(35).getStack().getCount() == 6,
                "The items of " + source + " came back in the wrong slots");
        helper.assertTrue(caster.getCasterUpgradeSlots().stream().allMatch(IInventorySlot::isEmpty),
                "Something came back in the upgrade slots of " + source);
    }

    // ---- アップグレード ----

    private static ItemStack upgrade(AutonomousCasterUpgrade upgrade) {
        return new ItemStack(PsitweaksMekanismItems.autonomousCasterUpgrade(upgrade).get());
    }

    private static int stat(ItemStack cad, EnumCADStat stat) {
        return ((ICAD) cad.getItem()).getStatValue(cad, stat);
    }

    /**
     * アップグレードスロットには手でだけ入れられ、同じ種類は1台に1つまで。アイテムスロットには入らない。
     * 入れた種類の性能だけが上がり、外すと戻る（容量を超えた Psi は捨てる）。
     */
    static void upgradesRaiseOneValueEach(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        List<AutonomousCasterUpgradeSlot> slots = caster.getCasterUpgradeSlots();
        helper.assertTrue(slots.size() == AutonomousCasterBlockEntity.UPGRADE_SLOTS, "The machine has " + slots.size() + " upgrade slots");
        ItemStack potency = upgrade(AutonomousCasterUpgrade.POTENCY);
        helper.assertTrue(slots.get(0).insertItem(potency.copyWithCount(2), mekanism.api.Action.EXECUTE, AutomationType.MANUAL).getCount() == 1
                        && slots.get(0).getCount() == 1, "An upgrade slot took more than one upgrade");
        helper.assertTrue(slots.get(1).insertItem(potency.copy(), mekanism.api.Action.EXECUTE, AutomationType.MANUAL).getCount() == 1,
                "A second upgrade of the same kind was installed");
        ItemStack capacityUpgrade = upgrade(AutonomousCasterUpgrade.PSI_CAPACITY);
        helper.assertTrue(slots.get(1).insertItem(capacityUpgrade, mekanism.api.Action.EXECUTE, AutomationType.EXTERNAL).getCount() == 1,
                "An upgrade was piped into the machine");
        helper.assertTrue(slots.get(1).insertItem(capacityUpgrade, mekanism.api.Action.EXECUTE, AutomationType.MANUAL).isEmpty(),
                "The capacity upgrade was refused");
        helper.assertTrue(slots.get(2).insertItem(new ItemStack(Items.STONE), mekanism.api.Action.EXECUTE, AutomationType.MANUAL).getCount() == 1,
                "An upgrade slot took something that is not an upgrade");
        helper.assertTrue(slots.get(2).insertItem(upgrade(AutonomousCasterUpgrade.INTERFERENCE), mekanism.api.Action.EXECUTE,
                AutomationType.MANUAL).isEmpty(), "The interference upgrade was refused");
        helper.assertTrue(slots.get(0).extractItem(1, mekanism.api.Action.SIMULATE, AutomationType.EXTERNAL).isEmpty(),
                "An upgrade can be piped out of the machine");
        helper.assertTrue(!caster.getItemSlots().get(0).isItemValid(potency), "An item slot takes upgrades");

        int baseCapacity = AutonomousCasterSettings.psiCapacity();
        int capacity = baseCapacity + AutonomousCasterSettings.upgradePsiCapacity();
        helper.runAfterDelay(2, () -> {
            ItemStack cad = caster.getVirtualCad();
            int potencyBonus = AutonomousCasterSettings.cadStatBonus(AutonomousCasterUpgrade.POTENCY);
            helper.assertTrue(stat(cad, EnumCADStat.POTENCY) == VirtualCad.BASE_STATS.get(EnumCADStat.POTENCY) + potencyBonus,
                    "The internal CAD's Potency is " + stat(cad, EnumCADStat.POTENCY));
            helper.assertTrue(stat(cad, EnumCADStat.EFFICIENCY) == VirtualCad.BASE_STATS.get(EnumCADStat.EFFICIENCY),
                    "An upgrade raised a stat it does not raise");
            helper.assertTrue(caster.getStatBonus(AutonomousCasterUpgrade.POTENCY) == potencyBonus
                            && caster.getStatValue(AutonomousCasterUpgrade.POTENCY) == stat(cad, EnumCADStat.POTENCY)
                            && caster.getStatBonus(AutonomousCasterUpgrade.EFFICIENCY) == 0,
                    "The upgrade window would show other values than the internal CAD has");

            caster.setPsi(Integer.MAX_VALUE);
            helper.assertTrue(caster.getPsiCapacity() == capacity && caster.getPsi() == capacity,
                    "The capacity upgrade did not raise the capacity: " + caster.getPsi() + " / " + caster.getPsiCapacity());
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine has no caster");
            double interference = 1.0D + AutonomousCasterSettings.upgradeInterference();
            helper.assertTrue(Math.abs(fake.getAttributeValue(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get()) - interference) < 1.0E-9,
                    "The caster's Phenomenon Interference is " + fake.getAttributeValue(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get()));

            slots.get(1).setEmpty();
            slots.get(2).setEmpty();
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(caster.getPsi() == baseCapacity && caster.getPsiCapacity() == baseCapacity,
                        "The Psi above the capacity stayed after the upgrade was removed: " + caster.getPsi());
                helper.assertTrue(PlayerDataHandler.get(fake).getTotalPsi() == baseCapacity, "The caster's max Psi did not go back");
                helper.assertTrue(fake.getAttributeValue(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get()) == 1.0D,
                        "The caster kept the interference after the upgrade was removed");
                helper.assertTrue(stat(caster.getVirtualCad(), EnumCADStat.POTENCY)
                                == VirtualCad.BASE_STATS.get(EnumCADStat.POTENCY) + potencyBonus,
                        "Removing other upgrades took the Potency back");
                helper.succeed();
            });
        });
    }

    /** 変換速度と変換効率のアップグレードで、1 tick の回復が増え、Psi 1 あたりのエコー消費が減る。 */
    static void upgradesSpeedUpAndCheapenPsiRecovery(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        caster.getCasterUpgradeSlots().get(0).setStack(upgrade(AutonomousCasterUpgrade.CONVERSION_SPEED));
        caster.getCasterUpgradeSlots().get(1).setStack(upgrade(AutonomousCasterUpgrade.CONVERSION_EFFICIENCY));
        // 既定の -30% なら Psi 1 あたり 0.7 mB で、200 mB から 285 Psi。1 mB に満たない端数も次の回復に回るので、
        // tick ごとに切り上げて取り出したときより Psi が少なくならない。
        caster.getEchoTank().insert(new GasStack(PsitweaksGases.PSIONIC_ECHO.get(), 200), mekanism.api.Action.EXECUTE,
                AutomationType.INTERNAL);
        int perTick = AutonomousCasterSettings.psiPerOperation() + AutonomousCasterSettings.upgradeConversionSpeed();
        double echoPerPsi = AutonomousCasterSettings.echoPerPsi() * (1.0D - AutonomousCasterSettings.upgradeConversionEfficiency());
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(caster.getRecoveryPerTick() == perTick,
                    "The machine restored " + caster.getRecoveryPerTick() + " Psi per tick instead of " + perTick);
            helper.runAfterDelay(20, () -> {
                int expected = (int) Math.floor(200 / echoPerPsi + 1.0E-9D);
                helper.assertTrue(caster.getPsi() == expected,
                        "200 mB of echo restored " + caster.getPsi() + " Psi instead of " + expected);
                helper.assertTrue(caster.getStatValue(AutonomousCasterUpgrade.CONVERSION_EFFICIENCY) == Math.round(echoPerPsi * 100.0D)
                                && caster.getStatValue(AutonomousCasterUpgrade.CONVERSION_SPEED) == perTick,
                        "The upgrade window would show other recovery values");
                helper.succeed();
            });
        });
    }

    /**
     * 干渉距離アップグレードで、機械の詠唱主体の術式の射程（射程の判定とレイキャストの長さ）が延び、外すと戻る。
     * ほかの術者の射程は変わらない。
     */
    static void rangeUpgradeExtendsSpellRange(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine did not prepare its caster");
            double base = SpellContext.MAX_DISTANCE;
            int bonus = AutonomousCasterSettings.upgradeRange();
            helper.assertTrue(bonus >= 8, "The test expects the default range bonus, not " + bonus);
            SpellContext context = new SpellContext().setPlayer(fake);
            Vec3 origin = fake.position();
            Vector3 justOutside = Vector3.fromVec3d(origin.add(base + 4.0D, 0.0D, 0.0D));
            Vector3 nearTheEdge = Vector3.fromVec3d(origin.add(0.0D, 0.0D, -(base + bonus - 1.0D)));
            Vector3 beyond = Vector3.fromVec3d(origin.add(base + bonus + 1.0D, 0.0D, 0.0D));
            helper.assertTrue(!context.isInRadius(justOutside) && SpellRange.reach(fake, base) == base
                            && caster.getStatValue(AutonomousCasterUpgrade.RANGE) == (int) base
                            && caster.getStatBonus(AutonomousCasterUpgrade.RANGE) == 0,
                    "The machine's spells reach past Psi's range without the upgrade");

            caster.getCasterUpgradeSlots().get(0).setStack(upgrade(AutonomousCasterUpgrade.RANGE));
            helper.assertTrue(context.isInRadius(justOutside)
                            && context.isInRadius(nearTheEdge.x, nearTheEdge.y, nearTheEdge.z)
                            && !context.isInRadius(beyond),
                    "The range upgrade did not extend the range check to " + (base + bonus) + " blocks");
            helper.assertTrue(SpellRange.reach(fake, base) == base + bonus && SpellRange.maxDistance(fake) == base + bonus,
                    "The range upgrade did not lengthen raycasts: " + SpellRange.reach(fake, base));
            helper.assertTrue(caster.getStatValue(AutonomousCasterUpgrade.RANGE) == (int) base + bonus
                            && caster.getStatBonus(AutonomousCasterUpgrade.RANGE) == bonus
                            && caster.getSpellRange() == base + bonus,
                    "The upgrade window and the line of sight would show another range");

            FakePlayer other = player(helper);
            other.setPos(origin);
            helper.assertTrue(!new SpellContext().setPlayer(other).isInRadius(justOutside),
                    "Another caster got the machine's range");

            caster.getCasterUpgradeSlots().get(0).setEmpty();
            helper.assertTrue(!context.isInRadius(justOutside) && SpellRange.reach(fake, base) == base,
                    "The range stayed after the upgrade was removed");
            helper.succeed();
        });
    }

    /** 「取得子: 詠唱機位置」は機械のブロックの中心を返し、機械以外からの詠唱ではエラーになる。 */
    static void selectorGivesTheMachinePosition(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        helper.runAfterDelay(2, () -> {
            AutonomousCasterPlayer fake = caster.getCaster();
            helper.assertTrue(fake != null, "The machine did not prepare its caster");
            PieceSelectorAutonomousCasterPosition selector = new PieceSelectorAutonomousCasterPosition(new Spell());
            Vec3 center = Vec3.atCenterOf(helper.absolutePos(POS));
            try {
                Object value = selector.execute(new SpellContext().setPlayer(fake));
                helper.assertTrue(value instanceof Vector3 vector && vector.x == center.x && vector.y == center.y && vector.z == center.z,
                        "The selector did not give the center of the machine: " + value);
            } catch (SpellRuntimeException e) {
                throw new GameTestAssertException("The selector failed in the machine: " + e.getMessage());
            }
            try {
                selector.execute(new SpellContext().setPlayer(player(helper)));
                throw new GameTestAssertException("The selector worked for a player's CAD");
            } catch (SpellRuntimeException e) {
                helper.assertTrue("psitweaks.spellerror.not_autonomous_caster".equals(e.getMessage()),
                        "A player's CAD got another error: " + e.getMessage());
            }
            helper.succeed();
        });
    }

    static void ignoresActionsFromOtherMenus(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.getLog().add(CasterLog.Source.CASTER_MESSAGE, net.minecraft.network.chat.Component.literal("keep"), 0);
        int interval = caster.getCastInterval();
        AutonomousCasterBlockEntity.handleAction(player, player.containerMenu.containerId, Action.SET_INTERVAL, interval + 20);
        AutonomousCasterBlockEntity.handleAction(player, player.containerMenu.containerId, Action.CLEAR_LOG, 0);
        helper.assertTrue(caster.getCastInterval() == interval && !caster.getLog().isEmpty(),
                "A player without the machine's menu changed its settings");

        int containerId = 77;
        var menu = new MekanismTileContainer<>(PsitweaksMekanismContainerTypes.AUTONOMOUS_CASTER, containerId,
                player.getInventory(), caster);
        player.containerMenu = menu;
        try {
            AutonomousCasterBlockEntity.handleAction(player, containerId + 1, Action.SET_INTERVAL, interval + 20);
            helper.assertTrue(caster.getCastInterval() == interval, "An action for another window was applied");
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.SET_INTERVAL, interval + 20);
            helper.assertTrue(caster.getCastInterval() == interval + 20, "An action from the machine's own menu was ignored");
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.SET_YAW, 999);
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.SET_PITCH, -999);
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.SELECT_BULLET, 99);
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.SELECT_ITEM_SLOT, -5);
            helper.assertTrue(caster.getYawOffset() == AutonomousCasterBlockEntity.MAX_YAW
                            && caster.getPitch() == AutonomousCasterBlockEntity.MIN_PITCH
                            && caster.getSelectedBullet() == AutonomousCasterBlockEntity.BULLET_SLOTS - 1
                            && caster.getSelectedItemSlot() == 0,
                    "Out-of-range settings were not clamped");
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.SELECT_ITEM_SLOT, 20);
            helper.assertTrue(caster.getSelectedItemSlot() == AutonomousCasterBlockEntity.HOTBAR_SLOTS - 1,
                    "A slot outside the hotbar was selected as the held item");
            AutonomousCasterBlockEntity.handleAction(player, containerId, Action.CLEAR_LOG, 0);
            helper.assertTrue(caster.getLog().isEmpty(), "Clearing the log from the menu did not work");
        } finally {
            player.containerMenu = player.inventoryMenu;
            menu.removed(player);
        }
        helper.succeed();
    }

    /** F-012: 持ち主（とそのチーム）以外は、Mekanism の公開設定でも詠唱と設定の変更ができない。ログを見るのはよい。 */
    static void onlyItsOwnerChangesItsSettings(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        UUID owner = UUID.randomUUID();
        // GameTestServer にはプロフィールキャッシュが無く、setOwnerUUID は所有者名の解決で落ちるため、保存データとして読み込ませる
        CompoundTag security = new CompoundTag();
        security.putUUID("owner", owner);
        caster.getSecurity().read(securityTag(security));
        int interval = caster.getCastInterval();
        FakePlayer stranger = player(helper);
        helper.assertTrue(!caster.mayOperate(stranger), "A stranger may operate someone else's machine");
        caster.applySetting(Action.SET_INTERVAL, interval + 7, stranger);
        caster.applySetting(Action.SELECT_ITEM_SLOT, 5, stranger);
        helper.assertTrue(caster.getCastInterval() == interval && caster.getSelectedItemSlot() == 0,
                "A stranger changed the settings of someone else's machine");
        FakePlayer ownerPlayer = new FakePlayer(helper.getLevel(), new GameProfile(owner, "[psitweaks_caster_owner]"));
        helper.assertTrue(caster.mayOperate(ownerPlayer), "The owner may not operate their own machine");
        caster.applySetting(Action.SET_INTERVAL, interval + 7, ownerPlayer);
        helper.assertTrue(caster.getCastInterval() == interval + 7, "The owner could not change the settings");

        // Mekanism の公開設定でも、ほかの人は GUI を開けない（術式弾スロットを入れ替えられないように）。
        caster.getSecurity().setMode(mekanism.api.security.SecurityMode.PUBLIC);
        helper.assertTrue(caster.openGui(stranger) == net.minecraft.world.InteractionResult.FAIL,
                "A stranger opened a public machine's screen");
        helper.assertTrue(caster.openGui(ownerPlayer) != net.minecraft.world.InteractionResult.FAIL,
                "The owner could not open their own machine's screen");
        helper.succeed();
    }

    /** 所有者のいない機械の Caster は内部キーを名乗り、所有者が決まると同じキーのまま所有者の UUID を名乗り直す。 */
    static void lendsItsOwnersIdeaStorage(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        UUID owner = UUID.randomUUID();
        AtomicReference<AutonomousCasterPlayer> ownerless = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    AutonomousCasterPlayer fake = caster.getCaster();
                    helper.assertTrue(fake != null && fake.getUUID().equals(fake.casterKey()),
                            "The caster of an ownerless machine did not carry the machine key");
                    ownerless.set(fake);
                    // GameTestServer にはプロフィールキャッシュが無く、setOwnerUUID は所有者名の解決で落ちるため、保存データとして読み込ませる
                    CompoundTag security = new CompoundTag();
                    security.putUUID("owner", owner);
                    caster.getSecurity().read(securityTag(security));
                    helper.assertTrue(owner.equals(caster.getOwnerUUID()), "The test could not set the machine owner");
                })
                .thenExecuteAfter(2, () -> {
                    AutonomousCasterPlayer fake = caster.getCaster();
                    helper.assertTrue(fake != null && fake.getUUID().equals(owner), "The caster did not carry its owner's UUID");
                    helper.assertTrue(fake.casterKey().equals(ownerless.get().casterKey()) && !ownerless.get().isAttached(),
                            "The caster was not remade under the same machine key");
                    helper.assertTrue(IdeaStorageOwnerResolver.resolve(fake).equals(Optional.of(owner)),
                            "The caster did not use the owner's Ideaspace Storage");
                })
                .thenSucceed();
    }

    /**
     * Trick: Spin Chamber は機械の選択中の術式弾スロットを1つ動かす（最後の次は最初、最初の前は最後）。
     * 術式による切り替えなので、ループ回数は引き継ぐ。
     */
    static void spinChamberMovesTheSelectedBulletSlot(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        int last = AutonomousCasterBlockEntity.BULLET_SLOTS - 1;
        caster.setPsi(10_000);
        caster.getBulletSlots().get(last).setStack(AutonomousCasterTestSpells.spinChamberBullet(1));
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.spinChamberBullet(-1));
        caster.applySetting(Action.SELECT_BULLET, last, player);
        helper.startSequence()
                .thenExecuteAfter(2, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(caster.getLastOutcome() == AutonomousCasterBlockEntity.Outcome.SUCCESS
                            && caster.getLoopCounter() == 1, "The machine did not cast the Spin Chamber bullet");
                    helper.assertTrue(caster.getSelectedBullet() == 0,
                            "Trick: Spin Chamber did not move the last slot on to the first, got " + caster.getSelectedBullet());
                })
                .thenExecuteAfter(caster.getCastInterval() + 1, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(caster.getLoopCounter() == 2, "The loop count was not carried over to the new slot");
                    helper.assertTrue(caster.getSelectedBullet() == last,
                            "Trick: Spin Chamber did not move the first slot back to the last, got " + caster.getSelectedBullet());
                })
                .thenSucceed();
    }

    /** Trick: Russian Roulette は機械の選択中の術式弾スロットを8つの中からランダムに選び直す。 */
    static void russianRouletteReselectsTheBulletSlot(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.setPsi(10_000);
        for (int i = 0; i < AutonomousCasterBlockEntity.BULLET_SLOTS; i++) {
            caster.getBulletSlots().get(i).setStack(AutonomousCasterTestSpells.russianRouletteBullet());
        }
        caster.applySetting(Action.SET_TRIGGER_MODE, AutonomousCasterBlockEntity.TriggerMode.LEVEL.ordinal(), player);
        caster.applySetting(Action.SET_INTERVAL, 1, player);
        Set<Integer> seen = new HashSet<>();
        helper.onEachTick(() -> seen.add(caster.getSelectedBullet()));
        helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
        // 最短間隔で 20 回ほど詠唱する。同じスロットのままである確率は (1/8)^19 未満。
        helper.runAfterDelay(80, () -> {
            int casts = caster.getLoopCounter();
            helper.assertTrue(casts >= 10, "The machine cast the Russian Roulette bullets only " + casts + " times");
            helper.assertTrue(seen.size() > 1 && seen.stream().allMatch(slot -> slot >= 0 && slot < AutonomousCasterBlockEntity.BULLET_SLOTS),
                    "Trick: Russian Roulette did not reselect the machine's bullet slot: " + seen);
            helper.succeed();
        });
    }

    /**
     * ループ回数は機械に1つで、成立した詠唱ごとに増える。手で別のスロットを選ぶ・選択中の弾を替える・0 ボタンで 0 に戻り、
     * 同じスロットの選び直しやほかのスロットの差し替えでは戻らない。
     */
    static void sharesOneLoopCountAndResetsItByHand(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.setPsi(10_000);
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.loopIndexBullet());
        caster.getBulletSlots().get(1).setStack(AutonomousCasterTestSpells.loopIndexBullet());
        int wait = caster.getCastInterval() + 1;
        helper.startSequence()
                .thenExecuteAfter(2, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "0.0");
                    helper.assertTrue(caster.getLoopCounter() == 1, "A successful cast did not add 1 to the loop count");
                })
                .thenExecuteAfter(wait, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "1.0");
                    helper.assertTrue(caster.getLoopCounter() == 2, "The second cast did not read and add to the loop count");
                    caster.getBulletSlots().get(3).setStack(AutonomousCasterTestSpells.debugBullet(5));
                    caster.applySetting(Action.SELECT_BULLET, 0, player);
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(caster.getLoopCounter() == 2,
                            "Reselecting the same slot or changing another slot reset the loop count");
                    caster.applySetting(Action.SELECT_BULLET, 1, player);
                    helper.assertTrue(caster.getLoopCounter() == 0, "Selecting another slot by hand did not reset the loop count");
                })
                .thenExecuteAfter(wait, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "0.0");
                    helper.assertTrue(caster.getLoopCounter() == 1, "The cast after selecting a slot did not start from 0");
                    caster.getBulletSlots().get(1).setStack(AutonomousCasterTestSpells.loopIndexBullet());
                })
                .thenExecuteAfter(2, () -> helper.assertTrue(caster.getLoopCounter() == 0,
                        "Changing the selected bullet did not reset the loop count"))
                .thenExecuteAfter(wait, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(caster.getLoopCounter() == 1, "The cast after changing the bullet did not count");
                    caster.applySetting(Action.RESET_LOOP_COUNTER, 0, player);
                    helper.assertTrue(caster.getLoopCounter() == 0, "The 0 button did not reset the loop count");
                })
                .thenSucceed();
    }

    /**
     * 機械が実行した Trick: Break Loop はループ回数を 0 に戻し、その詠唱の分も数えない。
     * その前の Trick: Spin Chamber の切り替えでは、移った先のスロットがループ回数を引き継ぐ。
     */
    static void breakLoopResetsTheLoopCount(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.setPsi(10_000);
        caster.getBulletSlots().get(0).setStack(AutonomousCasterTestSpells.loopIndexSpinChamberBullet(1));
        caster.getBulletSlots().get(1).setStack(AutonomousCasterTestSpells.loopIndexBreakLoopBullet());
        int wait = caster.getCastInterval() + 1;
        helper.startSequence()
                .thenExecuteAfter(2, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "0.0");
                    helper.assertTrue(caster.getSelectedBullet() == 1 && caster.getLoopCounter() == 1,
                            "Trick: Spin Chamber did not move on with the loop count, got slot " + caster.getSelectedBullet()
                                    + " and count " + caster.getLoopCounter());
                })
                .thenExecuteAfter(wait, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "1.0");
                    helper.assertTrue(caster.getLastOutcome() == AutonomousCasterBlockEntity.Outcome.SUCCESS
                            && caster.getLoopCounter() == 0, "Trick: Break Loop did not reset the loop count, got " + caster.getLoopCounter());
                })
                .thenExecuteAfter(wait, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatest(helper, caster, CasterLog.Source.CASTER_MESSAGE, "0.0");
                    helper.assertTrue(caster.getLoopCounter() == 0, "The cast after Trick: Break Loop did not start from 0");
                })
                .thenSucceed();
    }

    /** ループ型術式弾は弾スロットに入らない。以前から入っていた弾は撃たずに、エラーを残す。 */
    static void refusesLoopcastBullets(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        FakePlayer player = player(helper);
        caster.setPsi(1000);
        ItemStack loopcast = AutonomousCasterTestSpells.loopcastBullet();
        IInventorySlot slot = caster.getBulletSlots().get(0);
        helper.assertTrue(!AutonomousCasterBlockEntity.isBulletCandidate(loopcast) && !slot.isItemValid(loopcast),
                "A Loopcast Spell Bullet fits in a bullet slot");
        setStackUnchecked((BasicInventorySlot) slot, loopcast);
        helper.startSequence()
                .thenExecuteAfter(2, () -> caster.applySetting(Action.CAST_NOW, 0, player))
                .thenExecuteAfter(2, () -> {
                    assertLatestError(helper, caster, "loopcast_bullet");
                    helper.assertTrue(caster.getLoopCounter() == 0, "The refused Loopcast Spell Bullet counted as a cast");
                })
                .thenSucceed();
    }

    /**
     * 術式弾スロットにはどの面からも搬入できない。面の設定に搬入(2)はなく、使えるどの種類にした面からも術式弾は
     * 術式弾スロットに入らない。
     */
    static void hasNoBulletInputSide(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        ConfigInfo items = caster.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(items != null && !items.getSupportedDataTypes().contains(DataType.INPUT_2),
                "The item side config still offers Input (2)");
        List<Direction> directions = new ArrayList<>(List.of(Direction.values()));
        directions.add(null);
        for (DataType type : items.getSupportedDataTypes()) {
            for (RelativeSide side : RelativeSide.values()) {
                items.setDataType(type, side);
                caster.getConfig().sideChanged(TransmissionType.ITEM, side);
            }
            for (Direction direction : directions) {
                IItemHandler handler = TestCapabilities.items(helper.getLevel(), helper.absolutePos(POS), direction);
                if (handler != null) {
                    ItemHandlerHelper.insertItem(handler, AutonomousCasterTestSpells.debugBullet(1), false);
                }
            }
        }
        helper.assertTrue(caster.getBulletSlots().stream().allMatch(IInventorySlot::isEmpty),
                "A Spell Bullet went into a bullet slot through a side");
        helper.succeed();
    }

    /**
     * 面を搬入(2)にしたままの保存データ・回収したブロックアイテム・設定カードを読むと、その面は「無し」に戻り、アイテムの
     * 搬入出をしない。ほかの面の設定はそのまま読む。
     */
    static void clearsInput2SidesFromOldData(GameTestHelper helper) {
        AutonomousCasterBlockEntity caster = place(helper);
        BlockPos absolute = helper.absolutePos(POS);
        FakePlayer player = player(helper);
        ConfigInfo items = caster.getConfig().getConfig(TransmissionType.ITEM);
        items.setDataType(DataType.INPUT_2, RelativeSide.TOP);
        items.setDataType(DataType.OUTPUT, RelativeSide.LEFT);
        CompoundTag saved = caster.saveWithoutMetadata();
        // 壊したときに Mekanism がブロックアイテムへ面の設定を書くのと同じ書き方。
        ItemStack machine = new ItemStack(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.asItem());
        caster.getConfig().write(ItemDataUtils.getDataMap(machine));
        CompoundTag card = caster.getConfigurationData(player);

        assertInput2SideCleared(helper, caster, () -> caster.load(saved), "a saved machine");
        assertInput2SideCleared(helper, caster, () -> {
            BlockState state = helper.getLevel().getBlockState(absolute);
            state.getBlock().setPlacedBy(helper.getLevel(), absolute, state, null, machine);
        }, "a picked-up machine item");
        assertInput2SideCleared(helper, caster, () -> {
            caster.setConfigurationData(player, card);
            caster.configurationDataSet();
        }, "a Configuration Card");
        helper.succeed();
    }

    /** 上と左の面を別の種類にしてから {@code restore} で戻し、上が「無し」、左が搬出になったことを確かめる。 */
    private static void assertInput2SideCleared(GameTestHelper helper, AutonomousCasterBlockEntity caster, Runnable restore,
            String source) {
        ConfigInfo items = caster.getConfig().getConfig(TransmissionType.ITEM);
        items.setDataType(DataType.INPUT, RelativeSide.TOP);
        items.setDataType(DataType.NONE, RelativeSide.LEFT);
        caster.getConfig().sideChanged(TransmissionType.ITEM, RelativeSide.TOP);
        restore.run();
        helper.assertTrue(items.getDataType(RelativeSide.TOP) == DataType.NONE,
                "The Input (2) side of " + source + " came back as " + items.getDataType(RelativeSide.TOP));
        helper.assertTrue(items.getDataType(RelativeSide.LEFT) == DataType.OUTPUT,
                "The Output side of " + source + " came back as " + items.getDataType(RelativeSide.LEFT));
        helper.assertTrue(TestCapabilities.items(helper.getLevel(), helper.absolutePos(POS), Direction.UP) == null,
                "The cleared side of " + source + " still has an item handler");
    }

    /** The machine's own data as its item keeps it (Mekanism's {@code mekData}). */
    private static CompoundTag machineData(ItemStack machine) {
        CompoundTag data = ItemDataUtils.getDataMapIfPresent(machine);
        return data == null ? new CompoundTag() : data;
    }

    /** The items stored on a machine item, in slot order (empty slots left out). */
    private static List<ItemStack> heldItems(ItemStack machine) {
        List<ItemStack> held = new ArrayList<>();
        for (Tag entry : machineData(machine).getList(NBTConstants.ITEMS, Tag.TAG_COMPOUND)) {
            CompoundTag slot = (CompoundTag) entry;
            ItemStack stack = ItemStack.of(slot.getCompound(NBTConstants.ITEM));
            if (slot.contains(NBTConstants.SIZE_OVERRIDE, Tag.TAG_INT)) {
                stack.setCount(slot.getInt(NBTConstants.SIZE_OVERRIDE));
            }
            if (!stack.isEmpty()) {
                held.add(stack);
            }
        }
        return held;
    }

    /** The internal Psi stored on a machine item, or null when there is none. */
    private static Integer storedPsi(ItemStack machine) {
        CompoundTag data = machineData(machine);
        return data.contains(AutonomousCasterBlockEntity.TAG_STORED_PSI, Tag.TAG_INT)
                ? data.getInt(AutonomousCasterBlockEntity.TAG_STORED_PSI) : null;
    }

    private static VirtualCad.Memory storedMemory(CompoundTag data) {
        return data.contains(AutonomousCasterBlockEntity.TAG_STORED_MEMORY, Tag.TAG_COMPOUND)
                ? VirtualCad.Memory.fromTag(data.getCompound(AutonomousCasterBlockEntity.TAG_STORED_MEMORY)) : null;
    }

    /** What the machine would write into its item when broken now. */
    private static CompoundTag sustained(AutonomousCasterBlockEntity caster) {
        CompoundTag data = new CompoundTag();
        caster.writeSustainedData(data);
        return data;
    }

    /** {@code security} in the place Mekanism's security component reads it from. */
    private static CompoundTag securityTag(CompoundTag security) {
        CompoundTag tag = new CompoundTag();
        tag.put("componentSecurity", security);
        return tag;
    }

    /** Puts an item into a slot without its validity check (protected in Mekanism 10.4). */
    private static void setStackUnchecked(BasicInventorySlot slot, ItemStack stack) {
        try {
            var method = BasicInventorySlot.class.getDeclaredMethod("setStackUnchecked", ItemStack.class);
            method.setAccessible(true);
            method.invoke(slot, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
