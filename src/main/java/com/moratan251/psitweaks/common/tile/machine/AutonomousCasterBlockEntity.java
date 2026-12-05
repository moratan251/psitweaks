package com.moratan251.psitweaks.common.tile.machine;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.caster.AutonomousCasterHost;
import com.moratan251.psitweaks.common.caster.AutonomousCasterPlayer;
import com.moratan251.psitweaks.common.caster.AutonomousCasterRegistry;
import com.moratan251.psitweaks.common.caster.AutonomousCasterSettings;
import com.moratan251.psitweaks.common.caster.AutonomousCasterStoredSettings;
import com.moratan251.psitweaks.common.caster.AutonomousCasterUpgrade;
import com.moratan251.psitweaks.common.caster.CasterLog;
import com.moratan251.psitweaks.common.caster.VirtualCad;
import com.moratan251.psitweaks.common.chemicals.PsitweaksGases;
import com.moratan251.psitweaks.common.items.ItemAutonomousCasterUpgrade;
import com.moratan251.psitweaks.common.network.MessageAutonomousCasterAction;
import com.moratan251.psitweaks.common.network.MessageAutonomousCasterLog;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.chemical.ChemicalTankBuilder;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasTank;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableBoolean;
import mekanism.common.inventory.container.sync.SyncableEnum;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.inventory.slot.chemical.GasInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.api.security.ISecurityUtils;
import mekanism.common.tile.base.SubstanceType;
import mekanism.common.tile.component.TileComponentConfig;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import mekanism.common.tile.interfaces.IHasVisualization;
import mekanism.common.tile.interfaces.ISustainedData;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import mekanism.common.util.MekanismUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.moratan251.psitweaks.common.network.compat.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.spell.ISpellAcceptor;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.common.core.handler.PlayerDataHandler;
import vazkii.psi.common.core.handler.PlayerDataHandler.PlayerData;
import vazkii.psi.common.item.ItemCAD;
import vazkii.psi.common.item.ItemLoopcastSpellBullet;

/**
 * 自律詠唱機。レッドストーン入力をトリガーに、選択した術式弾を専用 Caster と内蔵仮想 CAD で詠唱する。
 * <p>
 * 詠唱コストは気化サイオニックエコーから回復する内部 Psi だけで払う。機械の36スロットは Caster の通常インベントリ
 * （ホットバーと残りの27枠）へ写像し、術式による消費・変化を毎 tick 書き戻す。Caster 宛てのメッセージは作動ログへ集める。
 * <p>
 * アップグレードスロット（{@link #UPGRADE_SLOTS} 個）に入れた {@link AutonomousCasterUpgrade} が、内蔵 CAD の性能値・内部 Psi の
 * 容量と回復・詠唱主体の事象干渉力・術式の射程を上げる。射程は {@code SpellContextRangeMixin} が詠唱主体から
 * {@link AutonomousCasterHost#spellRangeBonus} を引いて延ばす。
 */
public class AutonomousCasterBlockEntity extends TileEntityConfigurableMachine implements AutonomousCasterHost, IHasVisualization,
        ISustainedData {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** 術式弾スロットの数。内蔵 CAD の装弾数と同じで、選択中のスロットは内蔵 CAD の選択ソケットと同期する。 */
    public static final int BULLET_SLOTS = VirtualCad.SOCKETS;
    /** アイテムスロットの数。Caster の通常インベントリと同じで、番号も同じ（0〜8 がホットバー）。 */
    public static final int ITEM_SLOTS = Inventory.INVENTORY_SIZE;
    /** 手に持つスロットとして選べるホットバーの数。 */
    public static final int HOTBAR_SLOTS = Inventory.getSelectionSize();
    /** アップグレードスロットの数。同じ種類のアップグレードは1つまで。 */
    public static final int UPGRADE_SLOTS = 3;
    public static final int MIN_YAW = -180;
    public static final int MAX_YAW = 180;
    public static final int MIN_PITCH = -90;
    public static final int MAX_PITCH = 90;

    // GUI 上のスロット位置（アイテム描画位置）
    /** 術式弾スロットは左上に横6個×2段で並べる。 */
    public static final int BULLET_COLUMNS = 6;
    public static final int BULLET_X = 8;
    public static final int BULLET_Y = 18;
    public static final int ITEM_X = 8;
    /** ホットバー以外の27スロット（3段）の上端。 */
    public static final int ITEM_Y = 58;
    /** ホットバーの段。プレイヤーのインベントリと同じく、上の3段から 4 px 離す。 */
    public static final int HOTBAR_Y = 116;
    /** エコー補充スロットと着色器スロットは、右上のゲージの右に縦に並べる。 */
    public static final int ECHO_SLOT_X = 152;
    public static final int ECHO_SLOT_Y = 18;
    public static final int DYE_SLOT_X = 152;
    public static final int DYE_SLOT_Y = 36;

    /** 詠唱に成功した後、稼働表示を続ける tick 数。 */
    private static final int ACTIVE_TICKS_AFTER_CAST = 10;
    /** Caster の目の位置。ブロック中心から前面方向へずらす距離（前面から 0.25 ブロック外）。 */
    private static final double EYE_FORWARD_OFFSET = 0.75D;
    /** 事象干渉力アップグレードで詠唱主体に付ける属性修飾の ID。 */
    private static final UUID INTERFERENCE_MODIFIER_ID = UUID.fromString("0c2d6f0e-4f3b-5d7a-9a41-6a2f9c8e5b17");
    private static final String INTERFERENCE_MODIFIER_NAME = Psitweaks.MOD_ID + ".autonomous_caster_interference_upgrade";

    private static final String TAG_PSI = "Psi";
    private static final String TAG_SELECTED_BULLET = "SelectedBullet";
    private static final String TAG_SELECTED_ITEM = "SelectedItem";
    private static final String TAG_TRIGGER_MODE = "TriggerMode";
    private static final String TAG_CAST_INTERVAL = "CastInterval";
    private static final String TAG_YAW = "YawOffset";
    private static final String TAG_PITCH = "Pitch";
    private static final String TAG_LOOP_COUNTER = "LoopCounter";
    private static final String TAG_LOOP_SPELLS = "LoopSpells";
    private static final String TAG_SIGNAL = "Signal";
    private static final String TAG_COOLDOWN = "Cooldown";
    private static final String TAG_CASTER_ID = "CasterId";
    private static final String TAG_VIRTUAL_CAD = "VirtualCad";
    private static final String TAG_LOG = "Log";
    private static final String TAG_LAST_OUTCOME = "LastOutcome";
    private static final String TAG_LAST_FAILURE = "LastFailure";
    private static final String TAG_OWNER_LANGUAGE = "OwnerLanguage";
    private static final String TAG_OWNER_NAME = "OwnerName";
    private static final String TAG_OWNER_NAME_OF = "OwnerNameOf";
    private static final String TAG_BULLET_SLOTS = "BulletSlots";
    /** 回収したブロックアイテム（Mekanism の mekData）に残す内部 Psi・設定・内蔵 CAD のメモリ。 */
    public static final String TAG_STORED_PSI = "AutonomousCasterPsi";
    public static final String TAG_STORED_SETTINGS = "AutonomousCasterSettings";
    public static final String TAG_STORED_MEMORY = "AutonomousCasterMemory";

    private static final String ERROR_PREFIX = "psitweaks.autonomous_caster.error.";

    public enum TriggerMode {
        /** 立ち上がりエッジで1回詠唱する。 */
        PULSE,
        /** 信号が続く間、詠唱間隔ごとに詠唱する。 */
        LEVEL;

        public static TriggerMode byIndex(int index) {
            TriggerMode[] values = values();
            return index >= 0 && index < values.length ? values[index] : PULSE;
        }
    }

    public enum Outcome {
        NONE,
        SUCCESS,
        FAILURE;

        public static Outcome byIndex(int index) {
            Outcome[] values = values();
            return index >= 0 && index < values.length ? values[index] : NONE;
        }
    }

    // getInitial* はスーパークラスのコンストラクタから呼ばれるため、そこで代入するフィールドに初期化子を付けない。
    private List<IInventorySlot> bulletSlots;
    private IInventorySlot dyeSlot;
    private List<IInventorySlot> itemSlots;
    private GasInventorySlot echoSlot;
    private List<AutonomousCasterUpgradeSlot> upgradeSlots;
    private IGasTank echoTank;

    private int psi;
    private int selectedBullet;
    private int selectedItemSlot;
    private TriggerMode triggerMode = TriggerMode.PULSE;
    private int castInterval = AutonomousCasterSettings.defaultCastInterval();
    private int yawOffset;
    private int pitch;
    /** 機械に1つのループ回数。詠唱が成立するたびに増え、「取得子: ループ回数」に渡す。 */
    private int loopCounter;
    private final UUID[] loopSpellIds = new UUID[BULLET_SLOTS];
    private boolean signal;
    private int cooldown;
    @Nullable
    private UUID casterId;
    private ItemStack virtualCad = ItemStack.EMPTY;
    private final CasterLog log = new CasterLog(AutonomousCasterSettings::logCapacity, AutonomousCasterSettings::maxLogMessageLength);
    private Outcome lastOutcome = Outcome.NONE;
    private long lastFailureSequence;
    @Nullable
    private String ownerLanguage;
    /** 最後に見えた所有者の名前と、その時の所有者。所有者のチームを引くのに使う。 */
    @Nullable
    private String ownerName;
    @Nullable
    private UUID ownerNameOf;

    // 保存しない状態
    private boolean pendingPulse;
    private boolean signalChecked;
    private boolean virtualCadDirty = true;
    private boolean bulletsDirty = true;
    private boolean manualCastRequested;
    /** 回収したブロックアイテムから向きを戻したので、視線の表示用にブロックの更新を送る。 */
    private boolean aimSyncPending;
    /** 今回の詠唱で Trick: Break Loop がループ回数を 0 に戻した。 */
    private boolean loopBroken;
    @Nullable
    private AutonomousCasterPlayer caster;
    private final ItemStack[] mirrorSnapshot = emptyStacks(ITEM_SLOTS);
    /** 突き合わせの途中。スロットの読み書きから突き合わせを呼び直さない。 */
    private boolean mirrorBusy;
    private int activeTicks;
    private int recoveryPerTick;
    /**
     * 回復で取り出したエコーのうち、まだ Psi にしていない端数（mB、0 以上 1 未満）。エコーは 1 mB 単位で取り出すので、
     * Psi 1 あたりのエコーが整数でないとき（サイオン変換効率アップグレードなど）は端数を次の回復に回す。
     */
    private double echoCredit;
    /** 最後に Caster の Psi へ書いた値。休眠の後の返却など、詠唱の外で増減した分を機械に足すのに使う。 */
    private int casterPsiWritten = -1;
    private final Map<UUID, Long> viewerRevisions = new HashMap<>();

    // クライアントへ同期する値（サーバーのコンフィグを正とする）
    private int clientPsiCapacity = AutonomousCasterSettings.psiCapacity();
    private int clientMinCastInterval = AutonomousCasterSettings.minCastInterval();
    private int clientMemoryUsed;
    /** アップグレード窓に出す値（{@link #statValue}・{@link #statBonus}）。種類の順に並べる。 */
    private final int[] clientStatValues = new int[AutonomousCasterUpgrade.values().length];
    private final int[] clientStatBonuses = new int[AutonomousCasterUpgrade.values().length];
    @Nullable
    private CasterLog clientLog;
    /** GUI の左のタブで切り替える、視線の表示。クライアントだけの状態で保存しない。 */
    private boolean clientRendering;

    public AutonomousCasterBlockEntity(BlockPos pos, BlockState state) {
        super(PsitweaksMekanismBlocks.AUTONOMOUS_CASTER, pos, state);

        configComponent = new TileComponentConfig(this, TransmissionType.ITEM, TransmissionType.GAS);
        // 術式弾スロットはどの面にも割り当てない。術式弾は GUI からだけ入る。
        ConfigInfo itemConfig = configComponent.getConfig(TransmissionType.ITEM);
        if (itemConfig != null) {
            itemConfig.addSlotInfo(DataType.INPUT, new InventorySlotInfo(true, false, itemSlots));
            itemConfig.addSlotInfo(DataType.OUTPUT, new InventorySlotInfo(false, true, itemSlots));
            itemConfig.addSlotInfo(DataType.INPUT_OUTPUT, new InventorySlotInfo(true, true, itemSlots));
            itemConfig.addSlotInfo(DataType.EXTRA, new InventorySlotInfo(true, true, List.of(echoSlot)));
            defaultItemSides().forEach((side, type) -> itemConfig.setDataType(type, side));
        }
        configComponent.setupInputConfig(TransmissionType.GAS, echoTank);
        ejectorComponent = new TileComponentEjector(this).setOutputData(configComponent, TransmissionType.ITEM);
    }

    @NotNull
    @Override
    public IChemicalTankHolder<Gas, GasStack, IGasTank> getInitialGasTanks(IContentsListener listener) {
        ChemicalTankHelper<Gas, GasStack, IGasTank> builder = ChemicalTankHelper.forSideGasWithConfig(this::getDirection, this::getConfig);
        echoTank = builder.addTank(ChemicalTankBuilder.GAS.input(AutonomousCasterSettings.echoTankCapacity(),
                AutonomousCasterBlockEntity::isPsionicEcho, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this::getDirection, this::getConfig);

        IContentsListener bulletListener = () -> {
            listener.onContentsChanged();
            bulletsDirty = true;
        };
        List<IInventorySlot> bullets = new ArrayList<>(BULLET_SLOTS);
        for (int i = 0; i < BULLET_SLOTS; i++) {
            bullets.add(builder.addSlot(new SingleItemSlot(AutonomousCasterBlockEntity::isBulletCandidate, bulletListener,
                    bulletSlotX(i), bulletSlotY(i))));
        }
        bulletSlots = List.copyOf(bullets);

        IContentsListener dyeListener = () -> {
            listener.onContentsChanged();
            virtualCadDirty = true;
        };
        dyeSlot = builder.addSlot(new SingleItemSlot(stack -> VirtualCad.acceptsDye(registriesOrNull(), stack),
                dyeListener, DYE_SLOT_X, DYE_SLOT_Y));

        // 9スロットだった頃の機械の保存データと番号が合うよう、ホットバー・エコー補充スロット・残りの27スロットの順に足す。
        List<IInventorySlot> items = new ArrayList<>(ITEM_SLOTS);
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            items.add(builder.addSlot(new MirroredItemSlot(this, i, listener, ITEM_X + i * 18, HOTBAR_Y)));
        }
        echoSlot = builder.addSlot(GasInventorySlot.fill(echoTank, listener, ECHO_SLOT_X, ECHO_SLOT_Y));
        for (int i = HOTBAR_SLOTS; i < ITEM_SLOTS; i++) {
            int row = i / HOTBAR_SLOTS - 1;
            int column = i % HOTBAR_SLOTS;
            items.add(builder.addSlot(new MirroredItemSlot(this, i, listener, ITEM_X + column * 18, ITEM_Y + row * 18)));
        }
        itemSlots = List.copyOf(items);

        // アップグレードスロットは後から足したので最後に置き、ほかのスロットの番号を変えない。
        IContentsListener upgradeListener = () -> {
            listener.onContentsChanged();
            virtualCadDirty = true;
            markDirtyComparator();
        };
        List<AutonomousCasterUpgradeSlot> upgrades = new ArrayList<>(UPGRADE_SLOTS);
        for (int i = 0; i < UPGRADE_SLOTS; i++) {
            upgrades.add(builder.addSlot(new AutonomousCasterUpgradeSlot(upgradeListener, this::installedElsewhere)));
        }
        upgradeSlots = List.copyOf(upgrades);
        return builder.build();
    }

    private boolean installedElsewhere(AutonomousCasterUpgradeSlot slot, AutonomousCasterUpgrade upgrade) {
        for (AutonomousCasterUpgradeSlot other : upgradeSlots) {
            if (other != slot && other.upgrade() == upgrade) {
                return true;
            }
        }
        return false;
    }

    // ---- tick ----

    @Override
    protected void onUpdateServer() {
        if (isRemoved()) {
            // 取り除かれた後は動かない（tick を加速する物が、覚えていた機械を取り除かれた後も動かすことがある）。中身は回収した
            // アイテムへ移っているので、動くとその写しを持った詠唱主体を作り直して詠唱してしまう。
            return;
        }
        super.onUpdateServer();
        boolean sendUpdatePacket = false;
        if (aimSyncPending) {
            aimSyncPending = false;
            sendUpdatePacket = true;
        }
        if (!signalChecked) {
            // 読み込み直後の信号は記録だけして、チャンク読み込みで詠唱しない。
            refreshSignal(false);
            signalChecked = true;
        }
        echoSlot.fillTank();
        if (bulletsDirty) {
            refreshBulletState();
        }
        if (virtualCadDirty) {
            refreshVirtualCad();
        }
        ensureCaster();
        adoptSelectedSlot();
        if (virtualCad.getItem() instanceof ICAD cad) {
            // 時刻だけでは保存の印を付けない（毎 tick 付けると、何もしていない機械のチャンクが保存され続ける）。
            // 時刻は、詠唱や Psi の回復などで機械が保存されるときに一緒に保存される。
            cad.incrementTime(virtualCad);
        }
        reconcileMirror();
        syncCasterPsi();
        syncCasterInterference();
        if (gameTime() % 20 == 0) {
            refreshOwnerLanguage();
        }

        recoveryPerTick = recoverPsi();
        if (cooldown > 0) {
            cooldown--;
        }
        if (activeTicks > 0) {
            activeTicks--;
        }

        boolean pulse = pendingPulse;
        pendingPulse = false;
        if (cooldown <= 0) {
            boolean trigger = manualCastRequested
                    || (triggerMode == TriggerMode.PULSE && pulse)
                    || (triggerMode == TriggerMode.LEVEL && signal);
            if (trigger) {
                // クールダウン中のパルスは捨てる（レート制限）。手動詠唱だけはクールダウン明けまで待つ。
                manualCastRequested = false;
                performCast();
                if (isRemoved()) {
                    // 術式が機械自身を壊した。Mekanism の稼働表示の切り替え（setActive）は覚えている元のブロックで
                    // 置き直すので、残りは何もしない。
                    return;
                }
                cooldown = AutonomousCasterSettings.clampCastInterval(castInterval);
                markForSave();
            }
        }

        syncLogToViewers();
        setActive(recoveryPerTick > 0 || activeTicks > 0);
        if (sendUpdatePacket) {
            sendUpdatePacket();
        }
    }

    private void refreshSignal(boolean allowPulse) {
        if (level == null) {
            return;
        }
        boolean powered = level.hasNeighborSignal(worldPosition);
        if (powered == signal) {
            return;
        }
        signal = powered;
        if (powered && allowPulse) {
            pendingPulse = true;
        }
        markForSave();
    }

    @Override
    public void onNeighborChange(Block block, BlockPos neighborPos) {
        super.onNeighborChange(block, neighborPos);
        if (!isRemote()) {
            refreshSignal(signalChecked);
        }
    }

    @Override
    public void onAdded() {
        super.onAdded();
        if (!isRemote()) {
            // 設置時に既に入っている信号では詠唱しない。
            refreshSignal(false);
            signalChecked = true;
        }
    }

    /** 選択中のスロットの弾や術式を差し替えたら、ループ回数を 0 に戻す。ほかのスロットの差し替えでは戻さない。 */
    private void refreshBulletState() {
        bulletsDirty = false;
        for (int i = 0; i < BULLET_SLOTS; i++) {
            UUID spellId = spellIdOf(bulletSlots.get(i).getStack());
            if (!Objects.equals(spellId, loopSpellIds[i])) {
                loopSpellIds[i] = spellId;
                if (i == selectedBullet) {
                    loopCounter = 0;
                }
                markForSave();
            }
        }
    }

    @Nullable
    private static UUID spellIdOf(ItemStack stack) {
        if (stack.isEmpty() || !ISpellAcceptor.hasSpell(stack)) {
            return null;
        }
        try {
            Spell spell = ISpellAcceptor.acceptor(stack).getSpell();
            return spell == null ? null : spell.uuid;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void refreshVirtualCad() {
        virtualCadDirty = false;
        virtualCad = VirtualCad.rebuild(registriesOrNull(), dyeSlot.getStack(), virtualCad, cadStatBonuses());
        VirtualCad.select(virtualCad, selectedBullet);
        AutonomousCasterPlayer current = caster;
        if (current != null) {
            current.getInventory().setItem(AutonomousCasterPlayer.CAD_SLOT, virtualCad);
        }
        markForSave();
    }

    /**
     * 専用 Caster を用意する。Caster は所有者の UUID を名乗り（保護 Mod やキルの帰属のため）、
     * {@link #casterId} は術者を引き直すための機械ごとの内部キーにする。
     */
    private void ensureCaster() {
        AutonomousCasterPlayer current = caster;
        UUID owner = getOwnerUUID();
        if (current != null && current.isAttached() && current.level() == level) {
            if (current.getUUID().equals(owner != null ? owner : current.casterKey())) {
                return;
            }
            // 所有者が後から決まった・変わった時は名乗る UUID を合わせて作り直す。手持ちは先に機械へ戻す。
            reconcileMirror();
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (current != null) {
            // 古い Caster の手持ちは機械へ戻してから空にする。残すと、古い Caster を覚えている術式がその写しを使えてしまう。
            reconcileMirror();
            current.getInventory().clearContent();
            current.detach();
        }
        if (casterId == null || AutonomousCasterRegistry.isInUse(casterId)) {
            // 構造物コピーなどで同じキーの機械が並んだ場合も、Caster ごとの状態を分けるため作り直す。
            casterId = UUID.randomUUID();
            markForSave();
        }
        AutonomousCasterPlayer created = new AutonomousCasterPlayer(serverLevel, casterId, owner, this);
        Inventory inventory = created.getInventory();
        for (int i = 0; i < ITEM_SLOTS; i++) {
            ItemStack stack = itemSlots.get(i).getStack();
            inventory.items.set(i, stack.copy());
            mirrorSnapshot[i] = stack.copy();
        }
        inventory.setItem(AutonomousCasterPlayer.CAD_SLOT, virtualCad);
        inventory.selected = selectedItemSlot;
        positionCaster(created);
        caster = created;
        casterPsiWritten = -1;
    }

    /**
     * 術式（Trick: Spin Chamber・Trick: Russian Roulette）が内蔵 CAD の選択ソケットを変えていたら、選択中の術式弾スロットに
     * 取り込む。術式円など後から動く術式の分も拾えるよう、詠唱の後と毎 tick に見る。
     */
    private void adoptSelectedSlot() {
        int selected = VirtualCad.selectedSlot(virtualCad);
        if (selected < 0 || selected == selectedBullet) {
            return;
        }
        if (selected < BULLET_SLOTS) {
            selectedBullet = selected;
            markForSave();
        } else {
            VirtualCad.select(virtualCad, selectedBullet);
        }
    }

    /** 視点を機械の前面に置き、設定された向きを向かせる。 */
    private void positionCaster(AutonomousCasterPlayer target) {
        Vec3 eye = eyePosition();
        float yaw = lookYaw();
        float xRot = lookPitch();
        target.moveTo(eye.x, eye.y - target.getEyeHeight(), eye.z, yaw, xRot);
        target.setYHeadRot(yaw);
        target.yHeadRotO = yaw;
        target.yBodyRot = yaw;
        target.yBodyRotO = yaw;
        target.setDeltaMovement(Vec3.ZERO);
    }

    /** 詠唱主体の目の位置。機械の前面から少し前に出たところ。視線の表示もここから引く。 */
    public Vec3 eyePosition() {
        Direction facing = getDirection();
        return Vec3.atCenterOf(worldPosition).add(
                facing.getStepX() * EYE_FORWARD_OFFSET,
                facing.getStepY() * EYE_FORWARD_OFFSET,
                facing.getStepZ() * EYE_FORWARD_OFFSET);
    }

    /** 詠唱主体の水平の向き（正面からの Yaw を足した角度）。 */
    public float lookYaw() {
        return Mth.wrapDegrees(getDirection().toYRot() + yawOffset);
    }

    public float lookPitch() {
        return Mth.clamp(pitch, MIN_PITCH, MAX_PITCH);
    }

    /**
     * 詠唱主体の視線の向き（長さ1）。Entity#calculateViewVector と同じ式で求め、詠唱主体の getLookAngle と一致させる。
     * Vec3.directionFromRotation は Mth の sin/cos の表引きがずれ、1.0E-4 ほど違う向きになる。
     */
    public Vec3 lookVector() {
        float xRot = lookPitch() * Mth.DEG_TO_RAD;
        float yRot = -lookYaw() * Mth.DEG_TO_RAD;
        float horizontal = Mth.cos(xRot);
        return new Vec3(Mth.sin(yRot) * horizontal, -Mth.sin(xRot), Mth.cos(yRot) * horizontal);
    }

    /**
     * Psi 回復。1 tick に {@link #psiPerTick} まで、{@link #echoPerPsi} の比率で気化サイオニックエコーを使って回復する。
     * サイオン容量アップグレードを外して容量を超えた分は捨てる。
     */
    private int recoverPsi() {
        int capacity = psiCapacity();
        if (psi > capacity) {
            psi = capacity;
            markDirtyComparator();
            markForSave();
        }
        long echo = echoTank.getStored();
        int missing = capacity - psi;
        if (missing <= 0 || (echo <= 0 && echoCredit <= 0.0D)) {
            return 0;
        }
        int perOperation = psiPerTick();
        double echoPerPsi = echoPerPsi();
        long byEcho = (long) Math.floor((echo + echoCredit) / echoPerPsi + 1.0E-9D);
        int gain = (int) Math.max(0L, Math.min(Math.min(perOperation, missing), byEcho));
        if (gain <= 0) {
            return 0;
        }
        double needed = gain * echoPerPsi - echoCredit;
        long used = Math.min(echo, Math.max(0L, (long) Math.ceil(needed - 1.0E-9D)));
        if (used > 0L) {
            echoTank.extract(used, Action.EXECUTE, AutomationType.INTERNAL);
        }
        echoCredit = Math.max(0.0D, used - needed);
        psi += gain;
        markDirtyComparator();
        markForSave();
        return gain;
    }

    /**
     * Caster の Psi を機械に合わせる。前回書いた後に Caster 側で増減した分（休眠の後の返却など）は機械に足す。
     * Psi の返却は Caster の最大 Psi までなので、最大 Psi も機械の容量に合わせる。
     */
    private void syncCasterPsi() {
        AutonomousCasterPlayer current = caster;
        if (current == null) {
            return;
        }
        int capacity = psiCapacity();
        PlayerData data = PlayerDataHandler.get(current);
        data.totalPsi = capacity;
        if (casterPsiWritten >= 0 && data.availablePsi != casterPsiWritten) {
            psi = (int) Mth.clamp((long) psi + data.availablePsi - casterPsiWritten, 0L, capacity);
            markDirtyComparator();
            markForSave();
        }
        data.availablePsi = psi;
        casterPsiWritten = psi;
    }

    /** 事象干渉力アップグレードの分を詠唱主体の事象干渉力に足す。外したら戻す。 */
    private void syncCasterInterference() {
        AutonomousCasterPlayer current = caster;
        AttributeInstance factor = current == null ? null : current.getAttribute(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get());
        if (factor == null) {
            return;
        }
        double bonus = interferenceBonus();
        AttributeModifier applied = factor.getModifier(INTERFERENCE_MODIFIER_ID);
        if (bonus <= 0.0D) {
            if (applied != null) {
                factor.removeModifier(INTERFERENCE_MODIFIER_ID);
            }
        } else if (applied == null || applied.getAmount() != bonus) {
            if (applied != null) {
                factor.removeModifier(INTERFERENCE_MODIFIER_ID);
            }
            factor.addTransientModifier(new AttributeModifier(INTERFERENCE_MODIFIER_ID, INTERFERENCE_MODIFIER_NAME, bonus,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    // ---- アップグレード ----

    public boolean hasCasterUpgrade(AutonomousCasterUpgrade upgrade) {
        for (AutonomousCasterUpgradeSlot slot : upgradeSlots) {
            if (slot.upgrade() == upgrade) {
                return true;
            }
        }
        return false;
    }

    /** 入っているアップグレードで内蔵 CAD の性能値に足す分。 */
    private Map<EnumCADStat, Integer> cadStatBonuses() {
        Map<EnumCADStat, Integer> bonuses = new EnumMap<>(EnumCADStat.class);
        for (AutonomousCasterUpgradeSlot slot : upgradeSlots) {
            AutonomousCasterUpgrade upgrade = slot.upgrade();
            if (upgrade != null && upgrade.cadStat() != null) {
                bonuses.merge(upgrade.cadStat(), AutonomousCasterSettings.cadStatBonus(upgrade), Integer::sum);
            }
        }
        return bonuses;
    }

    /** 内部 Psi の容量。サイオン容量アップグレードの分を足す。 */
    private int psiCapacity() {
        long capacity = AutonomousCasterSettings.psiCapacity();
        if (hasCasterUpgrade(AutonomousCasterUpgrade.PSI_CAPACITY)) {
            capacity += AutonomousCasterSettings.upgradePsiCapacity();
        }
        return (int) Math.min(Integer.MAX_VALUE, capacity);
    }

    /** 1 tick に回復する Psi の上限。サイオン変換速度アップグレードの分を足す。 */
    private int psiPerTick() {
        long perTick = AutonomousCasterSettings.psiPerOperation();
        if (hasCasterUpgrade(AutonomousCasterUpgrade.CONVERSION_SPEED)) {
            perTick += AutonomousCasterSettings.upgradeConversionSpeed();
        }
        return (int) Math.min(Integer.MAX_VALUE, perTick);
    }

    /** Psi 1 を回復するのに使う気化サイオニックエコー（mB）。サイオン変換効率アップグレードの割合だけ減らす。 */
    private double echoPerPsi() {
        double base = AutonomousCasterSettings.echoPerPsi();
        if (!hasCasterUpgrade(AutonomousCasterUpgrade.CONVERSION_EFFICIENCY)) {
            return base;
        }
        return base * (1.0D - AutonomousCasterSettings.upgradeConversionEfficiency());
    }

    /** 事象干渉力アップグレードで詠唱主体の事象干渉力に足す値。入っていなければ 0。 */
    private double interferenceBonus() {
        return hasCasterUpgrade(AutonomousCasterUpgrade.INTERFERENCE) ? AutonomousCasterSettings.upgradeInterference() : 0.0D;
    }

    /**
     * アップグレード窓に出す、種類が上げる性能の今の値。CAD の性能値・内部 Psi の容量・1 tick の回復量・射程（ブロック）は
     * そのまま、Psi 1 あたりのエコー消費は mB の100倍、事象干渉力は百分率にする。
     */
    private int statValue(AutonomousCasterUpgrade upgrade) {
        return switch (upgrade) {
            case PSI_CAPACITY -> psiCapacity();
            case CONVERSION_SPEED -> psiPerTick();
            case CONVERSION_EFFICIENCY -> (int) Math.round(echoPerPsi() * 100.0D);
            case INTERFERENCE -> (int) Math.round((1.0D + interferenceBonus()) * 100.0D);
            case RANGE -> (int) SpellContext.MAX_DISTANCE + spellRangeBonus();
            default -> VirtualCad.BASE_STATS.getOrDefault(upgrade.cadStat(), 0) + statBonus(upgrade);
        };
    }

    /** {@link #statValue} のうち、アップグレードで変わった分（変換効率は減った分）。入っていなければ 0。 */
    private int statBonus(AutonomousCasterUpgrade upgrade) {
        if (!hasCasterUpgrade(upgrade)) {
            return 0;
        }
        return switch (upgrade) {
            case PSI_CAPACITY -> psiCapacity() - AutonomousCasterSettings.psiCapacity();
            case CONVERSION_SPEED -> psiPerTick() - AutonomousCasterSettings.psiPerOperation();
            case CONVERSION_EFFICIENCY -> (int) Math.round((AutonomousCasterSettings.echoPerPsi() - echoPerPsi()) * 100.0D);
            case INTERFERENCE -> (int) Math.round(interferenceBonus() * 100.0D);
            case RANGE -> spellRangeBonus();
            default -> AutonomousCasterSettings.cadStatBonus(upgrade);
        };
    }

    // ---- 詠唱 ----

    private void performCast() {
        if (level == null) {
            return;
        }
        int slot = selectedBullet;
        ItemStack bullet = bulletSlots.get(slot).getStack();
        if (bullet.isEmpty() || !ISpellAcceptor.hasSpell(bullet)) {
            fail(error("no_spell", slot + 1));
            return;
        }
        if (isLoopcastBullet(bullet)) {
            // 入れられないが、以前のワールドで入っていた弾は撃たない。
            fail(error("loopcast_bullet", slot + 1));
            return;
        }
        if (psi <= 0) {
            fail(error("no_psi"));
            return;
        }
        if (!VirtualCad.isUsable(virtualCad)) {
            fail(error("no_cad"));
            return;
        }
        AutonomousCasterPlayer current = caster;
        if (current == null || !current.isAttached()) {
            fail(error("no_caster"));
            return;
        }

        reconcileMirror();
        positionCaster(current);
        current.getInventory().selected = selectedItemSlot;
        syncCasterPsi();
        PlayerData data = PlayerDataHandler.get(current);
        data.overflowed = false;
        data.regenCooldown = 0;
        data.deductions.clear();
        resetLoopcast(data);

        long revisionBefore = log.revision();
        int loopIndex = loopCounter;
        loopBroken = false;
        VirtualCad.select(virtualCad, slot);
        Optional<ArrayList<Entity>> result;
        boolean crashed = false;
        try {
            result = ItemCAD.cast(level, current, data, bullet, virtualCad, 0, 0, AutonomousCasterSettings.castVolume(), context -> {
                context.castFrom = InteractionHand.MAIN_HAND;
                context.loopcastIndex = loopIndex;
                // CAD が hotbar 外にあるため、0 で選択スロットそのものを対象にする。
                context.targetSlot = 0;
            });
        } catch (RuntimeException e) {
            LOGGER.warn("Autonomous caster at {} failed while casting", worldPosition, e);
            result = Optional.empty();
            crashed = true;
        }

        psi = Mth.clamp(data.availablePsi, 0, psiCapacity());
        data.availablePsi = psi;
        casterPsiWritten = psi;
        data.overflowed = false;
        data.deductions.clear();
        // Psi の持続 loopcast 状態は残さない。
        resetLoopcast(data);
        markDirtyComparator();
        reconcileMirror();
        adoptSelectedSlot();

        if (result.isPresent()) {
            // Trick: Spin Chamber などで選択スロットが変わっても、ループ回数は引き継ぐ。
            if (!loopBroken && loopCounter < Integer.MAX_VALUE) {
                loopCounter++;
            }
            lastOutcome = Outcome.SUCCESS;
            activeTicks = ACTIVE_TICKS_AFTER_CAST;
        } else if (crashed) {
            fail(error("exception"));
        } else if (log.revision() == revisionBefore || log.isEmpty()) {
            fail(error("cast_failed"));
        } else {
            // Psi が Caster へ送った理由（CAD 性能不足、Psi 不足など）が既にログにある。
            lastOutcome = Outcome.FAILURE;
            lastFailureSequence = log.latest().map(CasterLog.Entry::sequence).orElse(0L);
        }
        markForSave();
    }

    private void fail(Component reason) {
        log.add(CasterLog.Source.MACHINE_ERROR, reason, gameTime());
        lastOutcome = Outcome.FAILURE;
        lastFailureSequence = log.latest().map(CasterLog.Entry::sequence).orElse(0L);
        markForSave();
    }

    private static Component error(String key, Object... args) {
        return Component.translatable(ERROR_PREFIX + key, args).withStyle(ChatFormatting.RED);
    }

    private static void resetLoopcast(PlayerData data) {
        data.loopcasting = false;
        data.loopcastHand = null;
        data.lastTickLoopcastStack = null;
        data.loopcastTime = 1;
        data.loopcastAmount = 0;
        data.loopcastFadeTime = 0;
    }

    // ---- Caster inventory の写像 ----

    /**
     * 機械の36スロットと Caster の通常インベントリを突き合わせる。片方だけ変わった側を正とし、両方が同じ種類で変わった場合は
     * 増減を合算する。防具枠（CAD の枠を除く）・オフハンドに入ったものと収まらないアイテムは空きスロットへ移し、
     * それでも残れば前面に落とす。
     * <p>
     * Trick: Break Block と作動式: 大規模ブロック破壊は、壊す間だけ手を内蔵 CAD（とその写し）に持ち替え、終わってから
     * 元の物を戻す。壊したのが機械自身だと持ち替えの途中でここへ来るので、内蔵 CAD を持っている枠は機械側を正として触らない。
     * <p>
     * 毎 tick のこの突き合わせだけだと、片方だけ変わった間にもう片方を読むと古い中身が見えて増える（遅れて動く術式が Caster 側を
     * 減らした直後に GUI やエジェクターが機械側から取り出すなど）。そのため機械のスロットは {@link MirroredItemSlot} にして、
     * 読み書きのたびにその1枠を {@link #syncMirroredSlot} で突き合わせる。ここは保険として残す。
     */
    private void reconcileMirror() {
        AutonomousCasterPlayer current = caster;
        if (current == null || mirrorBusy) {
            return;
        }
        Inventory inventory = current.getInventory();
        List<ItemStack> overflow = new ArrayList<>();
        mirrorBusy = true;
        try {
            for (int i = 0; i < ITEM_SLOTS; i++) {
                reconcileSlot(i, inventory, overflow);
            }
        } finally {
            mirrorBusy = false;
        }

        ItemStack cadSlot = inventory.getItem(AutonomousCasterPlayer.CAD_SLOT);
        if (cadSlot != virtualCad) {
            if (!cadSlot.isEmpty() && !ItemStack.isSameItemSameTags(cadSlot, virtualCad)) {
                overflow.add(cadSlot);
            }
            inventory.setItem(AutonomousCasterPlayer.CAD_SLOT, virtualCad);
        }
        for (int i = 0; i < inventory.armor.size(); i++) {
            if (Inventory.INVENTORY_SIZE + i != AutonomousCasterPlayer.CAD_SLOT) {
                collectForeign(inventory.armor, i, overflow);
            }
        }
        for (int i = 0; i < inventory.offhand.size(); i++) {
            collectForeign(inventory.offhand, i, overflow);
        }
        inventory.selected = selectedItemSlot;

        for (ItemStack stack : overflow) {
            storeOverflow(stack);
        }
    }

    /**
     * 機械のスロット {@code index} を読む前・変えた後に、その1枠だけ Caster 側と突き合わせる。
     * 機械側を読む前に Caster 側の変化を取り込み、機械側の変化はすぐ Caster 側へ写すので、2つの写しがずれたまま読まれない。
     */
    private void syncMirroredSlot(int index) {
        AutonomousCasterPlayer current = caster;
        if (mirrorBusy || current == null || !current.isAttached() || level == null || level.isClientSide) {
            return;
        }
        List<ItemStack> overflow = new ArrayList<>();
        mirrorBusy = true;
        try {
            reconcileSlot(index, current.getInventory(), overflow);
        } finally {
            mirrorBusy = false;
        }
        for (ItemStack stack : overflow) {
            storeOverflow(stack);
        }
    }

    private void reconcileSlot(int index, Inventory inventory, List<ItemStack> overflow) {
        IInventorySlot slot = itemSlots.get(index);
        ItemStack machine = slot.getStack();
        ItemStack mirrored = inventory.items.get(index);
        if (VirtualCad.isVirtualCad(mirrored)) {
            // 術式が持ち替えている間。持ち替えが戻った後で突き合わせる。
            return;
        }
        ItemStack snapshot = mirrorSnapshot[index];
        boolean machineChanged = !ItemStack.matches(machine, snapshot);
        boolean casterChanged = !ItemStack.matches(mirrored, snapshot);
        if (!machineChanged && !casterChanged) {
            return;
        }

        ItemStack result;
        if (!casterChanged) {
            result = machine.copy();
        } else if (!machineChanged) {
            result = fitToSlot(slot, mirrored, overflow);
        } else if (sameKind(machine, mirrored) && sameKind(machine, snapshot) && sameKind(mirrored, snapshot)) {
            // 搬入出と術式が同じ tick に同じアイテムを動かした場合は、両方の増減を残す。
            long count = (long) machine.getCount() + mirrored.getCount() - snapshot.getCount();
            ItemStack template = !machine.isEmpty() ? machine : !mirrored.isEmpty() ? mirrored : snapshot;
            result = count <= 0 ? ItemStack.EMPTY
                    : fitToSlot(slot, template.copyWithCount((int) Math.min(Integer.MAX_VALUE, count)), overflow);
        } else {
            result = machine.copy();
            if (!mirrored.isEmpty()) {
                overflow.add(mirrored.copy());
            }
        }

        if (!ItemStack.matches(result, machine)) {
            slot.setStack(result);
        }
        inventory.items.set(index, result.copy());
        mirrorSnapshot[index] = result.copy();
    }

    private static boolean sameKind(ItemStack first, ItemStack second) {
        return first.isEmpty() || second.isEmpty() || ItemStack.isSameItemSameTags(first, second);
    }

    private static ItemStack fitToSlot(IInventorySlot slot, ItemStack stack, List<ItemStack> overflow) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!slot.isItemValid(stack)) {
            overflow.add(stack.copy());
            return ItemStack.EMPTY;
        }
        int limit = slot.getLimit(stack);
        if (stack.getCount() <= limit) {
            return stack.copy();
        }
        overflow.add(stack.copyWithCount(stack.getCount() - limit));
        return stack.copyWithCount(limit);
    }

    private static void collectForeign(NonNullList<ItemStack> stacks, int index, List<ItemStack> overflow) {
        ItemStack stack = stacks.get(index);
        if (!stack.isEmpty()) {
            stacks.set(index, ItemStack.EMPTY);
            overflow.add(stack);
        }
    }

    private void storeOverflow(ItemStack stack) {
        if (VirtualCad.isVirtualCad(stack)) {
            // 内蔵 CAD とその写しは機械の外へ出さない。拾うと固定の性能のまま使えてしまう。
            return;
        }
        ItemStack remaining = stack;
        for (IInventorySlot slot : itemSlots) {
            if (remaining.isEmpty()) {
                break;
            }
            remaining = slot.insertItem(remaining, Action.EXECUTE, AutomationType.INTERNAL);
        }
        if (remaining.isEmpty()) {
            return;
        }
        if (level != null && !level.isClientSide) {
            Direction facing = getDirection();
            Vec3 drop = Vec3.atCenterOf(worldPosition).add(facing.getStepX() * 0.75D, facing.getStepY() * 0.75D - 0.25D,
                    facing.getStepZ() * 0.75D);
            ItemEntity entity = new ItemEntity(level, drop.x, drop.y, drop.z, remaining.copy(), 0.0D, 0.0D, 0.0D);
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
        } else {
            LOGGER.warn("Autonomous caster at {} discarded {} that did not fit", worldPosition, remaining);
        }
    }

    // ---- 片付け ----

    @Override
    public void blockRemoved() {
        super.blockRemoved();
        // プレイヤーが壊す時はドロップ計算の前にここへ来る。術式が機械自身を壊した時は、詠唱で払った Psi もここで機械に
        // 反映する（詠唱の後で書き戻すより先に、回収したアイテムが作られる）。ほかの壊し方は collectImplicitComponents で戻す。
        settleCaster();
    }

    /** Caster 側の変化（持ち物と Psi）を機械へ戻す。サーバーで Caster がいる時だけ。 */
    private void settleCaster() {
        if (level != null && !isRemote() && caster != null) {
            syncCasterPsi();
            reconcileMirror();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        releaseCaster();
    }

    private void releaseCaster() {
        AutonomousCasterPlayer current = caster;
        caster = null;
        if (current != null) {
            current.getInventory().clearContent();
            current.detach();
        }
        viewerRevisions.clear();
    }

    // ---- AutonomousCasterHost ----

    @Override
    public BlockPos machinePos() {
        return worldPosition;
    }

    @Override
    public void onBreakLoop() {
        if (level != null && !level.isClientSide) {
            loopCounter = 0;
            loopBroken = true;
            markForSave();
        }
    }

    @Override
    public void onCasterMessage(Component message) {
        if (level != null && !level.isClientSide) {
            log.add(CasterLog.Source.CASTER_MESSAGE, message, gameTime());
            markForSave();
        }
    }

    @Override
    public void onSpamlessMessage(Component message, int replacementKey) {
        if (level != null && !level.isClientSide) {
            log.addSpamless(message, replacementKey, gameTime());
            markForSave();
        }
    }

    @Override
    public int availablePsi() {
        return psi;
    }

    @Override
    public int spellRangeBonus() {
        return hasCasterUpgrade(AutonomousCasterUpgrade.RANGE) ? AutonomousCasterSettings.upgradeRange() : 0;
    }

    @Override
    public void onInsufficientPsi(int cost, int available) {
        if (level != null && !level.isClientSide) {
            log.add(CasterLog.Source.MACHINE_ERROR, error("not_enough_psi", cost, available), gameTime());
            markForSave();
        }
    }

    @Override
    public Optional<UUID> ideaStorageOwner() {
        return Optional.ofNullable(getOwnerUUID());
    }

    @Override
    public Optional<String> ownerLanguage() {
        refreshOwnerLanguage();
        return Optional.ofNullable(ownerLanguage);
    }

    /** 所有者がオンラインなら、その言語を覚える。オフラインの間は最後に覚えた言語を使う。 */
    private void refreshOwnerLanguage() {
        UUID owner = getOwnerUUID();
        if (owner == null || level == null || level.getServer() == null) {
            return;
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        String language = player == null ? null : player.getLanguage();
        if (language != null && !language.isBlank() && !language.equals(ownerLanguage)) {
            ownerLanguage = language;
            markForSave();
        }
    }

    /**
     * 所有者の名前。Caster が所有者のチームに入るのに使う。オンラインなら今の名前を覚え、オフラインの間は覚えた名前、
     * 覚えていなければサーバーのプロフィールキャッシュから引く。覚えた名前は所有者が変わったら使わない。
     */
    @Override
    public Optional<String> ownerName() {
        UUID owner = getOwnerUUID();
        if (owner == null || level == null || level.getServer() == null) {
            return Optional.empty();
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        String name = player != null ? player.getScoreboardName() : null;
        if (name == null && owner.equals(ownerNameOf) && ownerName != null) {
            return Optional.of(ownerName);
        }
        if (name == null && level.getServer().getProfileCache() != null) {
            name = level.getServer().getProfileCache().get(owner).map(GameProfile::getName).orElse(null);
        }
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        if (!name.equals(ownerName) || !owner.equals(ownerNameOf)) {
            ownerName = name;
            ownerNameOf = owner;
            markForSave();
        }
        return Optional.of(name);
    }

    private long gameTime() {
        return level == null ? 0L : level.getGameTime();
    }

    // ---- 作動ログの同期 ----

    private void syncLogToViewers() {
        if (playersUsing.isEmpty()) {
            viewerRevisions.clear();
            return;
        }
        Set<UUID> viewing = new HashSet<>();
        for (Player player : new ArrayList<>(playersUsing)) {
            if (!(player instanceof ServerPlayer serverPlayer)
                    || !(serverPlayer.containerMenu instanceof MekanismTileContainer<?> menu)
                    || menu.getTileEntity() != this) {
                continue;
            }
            UUID id = serverPlayer.getUUID();
            viewing.add(id);
            long known = viewerRevisions.getOrDefault(id, 0L);
            if (known == log.revision()) {
                continue;
            }
            CasterLog.Delta delta = log.deltaSince(known);
            viewerRevisions.put(id, log.revision());
            if (!delta.isEmpty()) {
                PacketDistributor.sendToPlayer(serverPlayer, new MessageAutonomousCasterLog(menu.containerId, delta));
            }
        }
        viewerRevisions.keySet().retainAll(viewing);
    }

    /** クライアント側で受け取った差分を反映する。起点が合わなければ false（全体の再送を頼む）。 */
    public static boolean applyClientLog(Player player, int containerId, CasterLog.Delta delta) {
        if (player.containerMenu instanceof MekanismTileContainer<?> menu && menu.containerId == containerId
                && menu.getTileEntity() instanceof AutonomousCasterBlockEntity tile) {
            return tile.getClientLog().apply(delta);
        }
        return true;
    }

    public CasterLog getClientLog() {
        CasterLog current = clientLog;
        if (current == null) {
            current = CasterLog.clientCopy();
            clientLog = current;
        }
        return current;
    }

    /** GUI を閉じた時に呼ぶ。クライアント側コピーは画面ごとに作り直す。 */
    public void releaseClientLog() {
        clientLog = null;
    }

    // ---- GUI からの操作 ----

    /** サーバー側。開いている menu・対象・セキュリティを確認してから設定を変える。 */
    public static void handleAction(Player player, int containerId, MessageAutonomousCasterAction.Action action, int value) {
        if (!(player instanceof ServerPlayer)
                || !(player.containerMenu instanceof MekanismTileContainer<?> menu)
                || menu.containerId != containerId
                || !(menu.getTileEntity() instanceof AutonomousCasterBlockEntity tile)
                || !menu.stillValid(player)
                || !ISecurityUtils.INSTANCE.canAccess(player, tile)) {
            return;
        }
        tile.applyAction(player, action, value);
    }

    private void applyAction(Player player, MessageAutonomousCasterAction.Action action, int value) {
        // Mekanism の公開設定でも、詠唱と設定は持ち主とそのチームだけ。ほかの人の術式も持ち主として動くため。
        if (action != MessageAutonomousCasterAction.Action.REQUEST_LOG && !mayOperate(player)) {
            player.displayClientMessage(Component.translatable("psitweaks.autonomous_caster.owner_only")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        switch (action) {
            case SELECT_BULLET -> {
                int selected = Mth.clamp(value, 0, BULLET_SLOTS - 1);
                if (selected != selectedBullet) {
                    // 手で切り替えたときだけ 0 に戻す。術式による切り替え（adoptSelectedSlot）では引き継ぐ。
                    loopCounter = 0;
                }
                selectedBullet = selected;
                VirtualCad.select(virtualCad, selectedBullet);
            }
            case SELECT_ITEM_SLOT -> {
                selectedItemSlot = Mth.clamp(value, 0, HOTBAR_SLOTS - 1);
                if (caster != null) {
                    caster.getInventory().selected = selectedItemSlot;
                }
            }
            case SET_TRIGGER_MODE -> triggerMode = TriggerMode.byIndex(value);
            case SET_INTERVAL -> castInterval = AutonomousCasterSettings.clampCastInterval(value);
            case SET_YAW -> {
                yawOffset = Mth.clamp(value, MIN_YAW, MAX_YAW);
                sendUpdatePacket();
            }
            case SET_PITCH -> {
                pitch = Mth.clamp(value, MIN_PITCH, MAX_PITCH);
                sendUpdatePacket();
            }
            case RESET_LOOP_COUNTER -> loopCounter = 0;
            case CLEAR_LOG -> {
                log.clear();
                lastFailureSequence = 0L;
            }
            case REQUEST_LOG -> viewerRevisions.put(player.getUUID(), 0L);
            case CAST_NOW -> manualCastRequested = true;
            case CLEAR_MEMORY -> VirtualCad.clearMemory(virtualCad);
        }
        markForSave();
    }

    /**
     * GUI は持ち主とそのチームだけが開ける（Mekanism の公開設定でも）。術式弾は次の信号で持ち主として動くため、
     * ほかの人に術式弾スロットを触らせない。術式弾スロットには面からの搬入口がなく、術式弾は GUI からだけ入る。
     */
    @Override
    public InteractionResult openGui(Player player) {
        if (!isRemote() && !player.isShiftKeyDown() && !mayOperate(player)) {
            player.displayClientMessage(Component.translatable("psitweaks.autonomous_caster.owner_only_gui")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        return super.openGui(player);
    }

    /**
     * 詠唱と設定を変えてよい人: 持ち主と、持ち主のスコアボードのチームの人。持ち主のいない機械は誰でもよい
     * （名乗る相手がいないため）。
     */
    public boolean mayOperate(Player player) {
        UUID owner = getOwnerUUID();
        if (owner == null || owner.equals(player.getUUID())) {
            return true;
        }
        if (level == null || player.getTeam() == null) {
            return false;
        }
        return ownerName().map(name -> level.getScoreboard().getPlayersTeam(name))
                .filter(team -> team == player.getTeam())
                .isPresent();
    }

    // ---- 保存・同期 ----

    @NotNull
    @Override
    public CompoundTag getReducedUpdateTag() {
        CompoundTag updateTag = super.getReducedUpdateTag();
        // 視線の表示は GUI を閉じた後も描くので、向きは画面の同期とは別にブロックの更新でも送る。
        updateTag.putInt(TAG_YAW, yawOffset);
        updateTag.putInt(TAG_PITCH, pitch);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag) {
        super.handleUpdateTag(tag);
        yawOffset = Mth.clamp(tag.getInt(TAG_YAW), MIN_YAW, MAX_YAW);
        pitch = Mth.clamp(tag.getInt(TAG_PITCH), MIN_PITCH, MAX_PITCH);
    }

    /**
     * 回収したブロックアイテム（Mekanism の mekData）に内部 Psi・設定・内蔵 CAD のメモリを残す。作動ログとループ回数などの
     * 実行中の状態は残さない。どれも新品と同じ（Psi 0、既定の設定、一度も動いていない）なら書かず、新品の機械と重ねられる
     * ようにする。Mekanism はこれを機械の保存のときにも呼ぶ（読み込みでは {@link #load} の値が後から上書きする）。
     */
    @Override
    public void writeSustainedData(CompoundTag dataMap) {
        // 回収アイテムはどの壊し方（プレイヤー、設定ツール、destroyBlock、爆発）でも機械の保存から作られる。ここで Caster 側の
        // 最後の変化（持ち物と、詠唱で払った Psi）を機械へ戻す。
        settleCaster();
        if (psi > 0) {
            dataMap.putInt(TAG_STORED_PSI, psi);
        }
        AutonomousCasterStoredSettings settings = storedSettings();
        if (settings != null) {
            dataMap.put(TAG_STORED_SETTINGS, settings.toTag());
        }
        VirtualCad.Memory memory = VirtualCad.memoryOf(virtualCad);
        if (!memory.isEmpty()) {
            dataMap.put(TAG_STORED_MEMORY, memory.toTag());
        }
    }

    /**
     * 置き直したときに、ブロックアイテムに残した内部 Psi・設定・メモリを戻す。Mekanism はアップグレードより先にこれを呼ぶので、
     * Psi は容量で切らずに戻し（容量を越えた分は次の tick の回復で切る）、内蔵 CAD は次の tick にアップグレードの分を含めて
     * 組み立て直す。
     */
    @Override
    public void readSustainedData(CompoundTag dataMap) {
        // Mekanism は機械の読み込みと置き直しで、面の設定を読んだ後にこれを呼ぶ。
        clearUnsupportedSides();
        if (dataMap.contains(TAG_STORED_PSI, Tag.TAG_INT)) {
            psi = Math.max(0, dataMap.getInt(TAG_STORED_PSI));
            markDirtyComparator();
            markForSave();
        }
        if (dataMap.contains(TAG_STORED_SETTINGS, Tag.TAG_COMPOUND)) {
            applyStoredSettings(AutonomousCasterStoredSettings.fromTag(dataMap.getCompound(TAG_STORED_SETTINGS)));
            markForSave();
        }
        if (dataMap.contains(TAG_STORED_MEMORY, Tag.TAG_COMPOUND)) {
            VirtualCad.Memory memory = VirtualCad.Memory.fromTag(dataMap.getCompound(TAG_STORED_MEMORY));
            virtualCad = VirtualCad.rebuild(registriesOrNull(), dyeSlot.getStack(), memory, Map.of());
            virtualCadDirty = true;
            markForSave();
        }
    }

    @Override
    public Map<String, String> getTileDataRemap() {
        return Map.of(TAG_STORED_PSI, TAG_STORED_PSI, TAG_STORED_SETTINGS, TAG_STORED_SETTINGS,
                TAG_STORED_MEMORY, TAG_STORED_MEMORY);
    }

    /**
     * Mekanism の設定カードは、写すときにも {@link #writeSustainedData} と {@link #readSustainedData} を呼ぶ。内部 Psi・設定・
     * 内蔵 CAD のメモリは回収したアイテムにだけ残すもので、カードでは写さない（1.21.1 と同じ）。写すと空の機械が満タンになり、
     * 所有者でない人が設定を書き換えられる。
     */
    @Override
    public CompoundTag getConfigurationData(Player player) {
        CompoundTag data = super.getConfigurationData(player);
        removeStoredData(data);
        return data;
    }

    /** 直す前に写したカードにも内部 Psi・設定・メモリが入っているので、貼るときにも外す。 */
    @Override
    public void setConfigurationData(Player player, CompoundTag data) {
        CompoundTag copy = data.copy();
        removeStoredData(copy);
        super.setConfigurationData(player, copy);
        // カードの面の設定は readSustainedData の後に読まれるので、ここでも外す。
        clearUnsupportedSides();
    }

    private static void removeStoredData(CompoundTag data) {
        data.remove(TAG_STORED_PSI);
        data.remove(TAG_STORED_SETTINGS);
        data.remove(TAG_STORED_MEMORY);
    }

    /**
     * Mekanism は保存データ・回収したブロックアイテム・設定カードから読んだ面の種類が、この機械で使えるかを確かめない。
     * 使えない種類（術式弾スロットの搬入(2) など）が残った面を「無し」に戻す。「無し」の面は搬入出をしない。
     */
    private void clearUnsupportedSides() {
        for (TransmissionType type : configComponent.getTransmissions()) {
            ConfigInfo info = configComponent.getConfig(type);
            if (info == null) {
                continue;
            }
            Set<DataType> supported = info.getSupportedDataTypes();
            for (RelativeSide side : RelativeSide.values()) {
                if (!supported.contains(info.getDataType(side))) {
                    info.setDataType(DataType.NONE, side);
                }
            }
        }
    }

    /** ブロックアイテムに残す設定。新しく置いた機械と同じなら null。 */
    @Nullable
    private AutonomousCasterStoredSettings storedSettings() {
        if (selectedBullet == 0 && selectedItemSlot == 0 && triggerMode == TriggerMode.PULSE
                && castInterval == AutonomousCasterSettings.defaultCastInterval() && yawOffset == 0 && pitch == 0) {
            return null;
        }
        return new AutonomousCasterStoredSettings(selectedBullet, selectedItemSlot, triggerMode.ordinal(), castInterval,
                yawOffset, pitch);
    }

    private void applyStoredSettings(AutonomousCasterStoredSettings settings) {
        selectedBullet = Mth.clamp(settings.bullet(), 0, BULLET_SLOTS - 1);
        selectedItemSlot = Mth.clamp(settings.itemSlot(), 0, HOTBAR_SLOTS - 1);
        triggerMode = TriggerMode.byIndex(settings.trigger());
        castInterval = AutonomousCasterSettings.clampCastInterval(settings.interval());
        yawOffset = Mth.clamp(settings.yaw(), MIN_YAW, MAX_YAW);
        pitch = Mth.clamp(settings.pitch(), MIN_PITCH, MAX_PITCH);
        // 内蔵 CAD の選択ソケットと Caster の手は、次の tick の組み立て直しと Caster の用意で合わせる
        virtualCadDirty = true;
        if (caster != null) {
            caster.getInventory().selected = selectedItemSlot;
        }
        aimSyncPending = true;
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        // チャンクのアンロードは保存の後で Caster を捨てるので、保存する前に Caster 側の最後の変化を戻しておく。
        settleCaster();
        super.saveAdditional(tag);
        tag.putInt(TAG_PSI, psi);
        tag.putInt(TAG_BULLET_SLOTS, BULLET_SLOTS);
        tag.putInt(TAG_SELECTED_BULLET, selectedBullet);
        tag.putInt(TAG_SELECTED_ITEM, selectedItemSlot);
        tag.putInt(TAG_TRIGGER_MODE, triggerMode.ordinal());
        tag.putInt(TAG_CAST_INTERVAL, castInterval);
        tag.putInt(TAG_YAW, yawOffset);
        tag.putInt(TAG_PITCH, pitch);
        tag.putInt(TAG_LOOP_COUNTER, loopCounter);
        CompoundTag spells = new CompoundTag();
        for (int i = 0; i < BULLET_SLOTS; i++) {
            if (loopSpellIds[i] != null) {
                spells.putUUID(Integer.toString(i), loopSpellIds[i]);
            }
        }
        tag.put(TAG_LOOP_SPELLS, spells);
        tag.putBoolean(TAG_SIGNAL, signal);
        tag.putInt(TAG_COOLDOWN, cooldown);
        if (casterId != null) {
            tag.putUUID(TAG_CASTER_ID, casterId);
        }
        if (!virtualCad.isEmpty()) {
            tag.put(TAG_VIRTUAL_CAD, virtualCad.save(new CompoundTag()));
        }
        CompoundTag logTag = new CompoundTag();
        log.save(logTag, registriesOrNull());
        tag.put(TAG_LOG, logTag);
        tag.putInt(TAG_LAST_OUTCOME, lastOutcome.ordinal());
        tag.putLong(TAG_LAST_FAILURE, lastFailureSequence);
        if (ownerLanguage != null) {
            tag.putString(TAG_OWNER_LANGUAGE, ownerLanguage);
        }
        if (ownerName != null && ownerNameOf != null) {
            tag.putString(TAG_OWNER_NAME, ownerName);
            tag.putUUID(TAG_OWNER_NAME_OF, ownerNameOf);
        }
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        psi = Math.max(0, tag.getInt(TAG_PSI));
        selectedBullet = Mth.clamp(tag.getInt(TAG_SELECTED_BULLET), 0, BULLET_SLOTS - 1);
        selectedItemSlot = Mth.clamp(tag.getInt(TAG_SELECTED_ITEM), 0, HOTBAR_SLOTS - 1);
        triggerMode = TriggerMode.byIndex(tag.getInt(TAG_TRIGGER_MODE));
        castInterval = tag.contains(TAG_CAST_INTERVAL)
                ? AutonomousCasterSettings.clampCastInterval(tag.getInt(TAG_CAST_INTERVAL))
                : AutonomousCasterSettings.defaultCastInterval();
        yawOffset = Mth.clamp(tag.getInt(TAG_YAW), MIN_YAW, MAX_YAW);
        pitch = Mth.clamp(tag.getInt(TAG_PITCH), MIN_PITCH, MAX_PITCH);
        loopCounter = Math.max(0, tag.getInt(TAG_LOOP_COUNTER));
        CompoundTag spells = tag.getCompound(TAG_LOOP_SPELLS);
        for (int i = 0; i < BULLET_SLOTS; i++) {
            String key = Integer.toString(i);
            loopSpellIds[i] = spells.hasUUID(key) ? spells.getUUID(key) : null;
        }
        signal = tag.getBoolean(TAG_SIGNAL);
        cooldown = Math.max(0, tag.getInt(TAG_COOLDOWN));
        casterId = tag.hasUUID(TAG_CASTER_ID) ? tag.getUUID(TAG_CASTER_ID) : null;
        virtualCad = tag.contains(TAG_VIRTUAL_CAD)
                ? ItemStack.of(tag.getCompound(TAG_VIRTUAL_CAD))
                : ItemStack.EMPTY;
        log.load(tag.getCompound(TAG_LOG), registriesOrNull());
        lastOutcome = Outcome.byIndex(tag.getInt(TAG_LAST_OUTCOME));
        lastFailureSequence = tag.getLong(TAG_LAST_FAILURE);
        ownerLanguage = tag.contains(TAG_OWNER_LANGUAGE) ? tag.getString(TAG_OWNER_LANGUAGE) : null;
        boolean hasOwnerName = tag.contains(TAG_OWNER_NAME) && tag.hasUUID(TAG_OWNER_NAME_OF);
        ownerName = hasOwnerName ? tag.getString(TAG_OWNER_NAME) : null;
        ownerNameOf = hasOwnerName ? tag.getUUID(TAG_OWNER_NAME_OF) : null;
        virtualCadDirty = true;
        bulletsDirty = true;
        signalChecked = false;
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(() -> psi, value -> psi = value));
        container.track(SyncableInt.create(this::psiCapacity, value -> clientPsiCapacity = Math.max(1, value)));
        container.track(SyncableInt.create(AutonomousCasterSettings::minCastInterval, value -> clientMinCastInterval = value));
        container.track(SyncableInt.create(() -> selectedBullet, value -> selectedBullet = Mth.clamp(value, 0, BULLET_SLOTS - 1)));
        container.track(SyncableInt.create(() -> selectedItemSlot, value -> selectedItemSlot = Mth.clamp(value, 0, HOTBAR_SLOTS - 1)));
        container.track(SyncableEnum.create(TriggerMode::byIndex, TriggerMode.PULSE, () -> triggerMode, value -> triggerMode = value));
        container.track(SyncableInt.create(() -> castInterval, value -> castInterval = value));
        container.track(SyncableInt.create(() -> yawOffset, value -> yawOffset = value));
        container.track(SyncableInt.create(() -> pitch, value -> pitch = value));
        container.track(SyncableInt.create(() -> loopCounter, value -> loopCounter = value));
        container.track(SyncableInt.create(() -> cooldown, value -> cooldown = value));
        container.track(SyncableBoolean.create(() -> signal, value -> signal = value));
        container.track(SyncableEnum.create(Outcome::byIndex, Outcome.NONE, () -> lastOutcome, value -> lastOutcome = value));
        container.track(SyncableLong.create(() -> lastFailureSequence, value -> lastFailureSequence = value));
        container.track(SyncableInt.create(() -> recoveryPerTick, value -> recoveryPerTick = value));
        container.track(SyncableInt.create(() -> VirtualCad.storedValueCount(virtualCad), value -> clientMemoryUsed = value));
        for (AutonomousCasterUpgrade upgrade : AutonomousCasterUpgrade.values()) {
            int index = upgrade.ordinal();
            container.track(SyncableInt.create(() -> statValue(upgrade), value -> clientStatValues[index] = value));
            container.track(SyncableInt.create(() -> statBonus(upgrade), value -> clientStatBonuses[index] = value));
        }
    }

    @Override
    protected boolean makesComparatorDirty(@Nullable SubstanceType type) {
        return false;
    }

    @Override
    public int getRedstoneLevel() {
        return MekanismUtils.redstoneLevelFromContents(psi, psiCapacity());
    }

    // ---- 判定 ----

    private static boolean isPsionicEcho(Gas gas) {
        return gas == PsitweaksGases.PSIONIC_ECHO.get();
    }

    /** 弾スロット: ソケットから詠唱できる術式容器（弾）だけ。CAD 自体とループ型術式弾は入れない。 */
    public static boolean isBulletCandidate(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof ICAD) && !isLoopcastBullet(stack)
                && ISpellAcceptor.isContainer(stack);
    }

    private static boolean isLoopcastBullet(ItemStack stack) {
        return stack.getItem() instanceof ItemLoopcastSpellBullet;
    }

    /**
     * Caster へ写すスロット: CAD を入れると Caster が CAD を一意に特定できなくなるため拒否する。
     * アップグレードも拒否し、Shift クリックでアップグレード窓のスロットへ入るようにする。
     */
    public static boolean isMirrorableItem(ItemStack stack) {
        return !(stack.getItem() instanceof ICAD) && !(stack.getItem() instanceof ItemAutonomousCasterUpgrade);
    }

    @Nullable
    private HolderLookup.Provider registriesOrNull() {
        return level == null ? null : level.registryAccess();
    }

    private static ItemStack[] emptyStacks(int size) {
        ItemStack[] stacks = new ItemStack[size];
        Arrays.fill(stacks, ItemStack.EMPTY);
        return stacks;
    }

    // ---- GUI 用 ----

    public static int bulletSlotX(int slot) {
        return BULLET_X + slot % BULLET_COLUMNS * 18;
    }

    public static int bulletSlotY(int slot) {
        return BULLET_Y + slot / BULLET_COLUMNS * 18;
    }

    public IGasTank getEchoTank() {
        return echoTank;
    }

    public List<IInventorySlot> getBulletSlots() {
        return bulletSlots;
    }

    public IInventorySlot getDyeSlot() {
        return dyeSlot;
    }

    public List<IInventorySlot> getItemSlots() {
        return itemSlots;
    }

    public List<AutonomousCasterUpgradeSlot> getCasterUpgradeSlots() {
        return upgradeSlots;
    }

    /** アップグレード窓の表示用。単位は {@link #statValue} と同じ。 */
    public int getStatValue(AutonomousCasterUpgrade upgrade) {
        return isRemote() ? clientStatValues[upgrade.ordinal()] : statValue(upgrade);
    }

    /** アップグレード窓の表示用。単位は {@link #statBonus} と同じ。 */
    public int getStatBonus(AutonomousCasterUpgrade upgrade) {
        return isRemote() ? clientStatBonuses[upgrade.ordinal()] : statBonus(upgrade);
    }

    public int getPsi() {
        return psi;
    }

    public int getPsiCapacity() {
        return isRemote() ? clientPsiCapacity : psiCapacity();
    }

    public int getMinCastInterval() {
        return isRemote() ? clientMinCastInterval : AutonomousCasterSettings.minCastInterval();
    }

    public int getSelectedBullet() {
        return selectedBullet;
    }

    public int getSelectedItemSlot() {
        return selectedItemSlot;
    }

    public TriggerMode getTriggerMode() {
        return triggerMode;
    }

    public int getCastInterval() {
        return castInterval;
    }

    public int getYawOffset() {
        return yawOffset;
    }

    public int getPitch() {
        return pitch;
    }

    public int getLoopCounter() {
        return loopCounter;
    }

    /** 内蔵 CAD のメモリで値が入っている数。 */
    public int getMemoryUsed() {
        return isRemote() ? clientMemoryUsed : VirtualCad.storedValueCount(virtualCad);
    }

    public int getCooldown() {
        return cooldown;
    }

    public boolean hasSignal() {
        return signal;
    }

    public Outcome getLastOutcome() {
        return lastOutcome;
    }

    public long getLastFailureSequence() {
        return lastFailureSequence;
    }

    public int getRecoveryPerTick() {
        return recoveryPerTick;
    }

    // ---- 視線の表示（クライアント） ----

    /**
     * 機械が詠唱する術式の射程（ブロック）。視線の線の長さに使う。クライアントでは GUI を開いたときに同期した値で、
     * まだ届いていなければ基本の射程。
     */
    public double getSpellRange() {
        int range = getStatValue(AutonomousCasterUpgrade.RANGE);
        return range > 0 ? range : SpellContext.MAX_DISTANCE;
    }

    @Override
    public boolean isClientRendering() {
        return clientRendering;
    }

    @Override
    public void toggleClientRendering() {
        clientRendering = !clientRendering;
    }

    /** 視線を描いている間は、機械から最大で射程の先まで伸びる線が描かれる範囲。 */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        if (clientRendering) {
            return new net.minecraft.world.phys.AABB(worldPosition).inflate(getSpellRange() + 1.0D);
        }
        return super.getRenderBoundingBox();
    }

    // ---- GameTest 用 ----

    public CasterLog getLog() {
        return log;
    }

    public ItemStack getVirtualCad() {
        return virtualCad;
    }

    @Nullable
    public AutonomousCasterPlayer getCaster() {
        return caster;
    }

    public void setPsi(int psi) {
        this.psi = Mth.clamp(psi, 0, psiCapacity());
        markDirtyComparator();
        markForSave();
    }

    /** GameTest 用。GUI と同じ経路で設定を変える。 */
    public void applySetting(MessageAutonomousCasterAction.Action action, int value, Player player) {
        applyAction(player, action, value);
    }

    /** 既定の側面設定（ブロックアイテムに付ける）。 */
    public static Map<RelativeSide, DataType> defaultItemSides() {
        return Map.of(
                RelativeSide.LEFT, DataType.INPUT,
                RelativeSide.RIGHT, DataType.INPUT,
                RelativeSide.TOP, DataType.INPUT,
                RelativeSide.BACK, DataType.INPUT,
                RelativeSide.BOTTOM, DataType.EXTRA);
    }

    /**
     * Caster の通常インベントリの同じ番号の枠と写し合う機械のスロット。GUI、パイプ、エジェクター、保存、回収のどれから
     * 読み書きしても、先にその1枠を Caster 側と突き合わせ、変えた後はすぐ Caster 側へ写す（{@link #syncMirroredSlot}）。
     */
    /** 1 個だけ入るスロット（術式弾・着色器）。 */
    private static final class SingleItemSlot extends BasicInventorySlot {
        SingleItemSlot(java.util.function.Predicate<ItemStack> validator, IContentsListener listener, int x, int y) {
            super(1, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), validator, listener, x, y);
        }
    }

    private static final class MirroredItemSlot extends BasicInventorySlot {
        private static final int LIMIT = 99;

        private final AutonomousCasterBlockEntity machine;
        private final int index;

        MirroredItemSlot(AutonomousCasterBlockEntity machine, int index, IContentsListener listener, int x, int y) {
            super(LIMIT, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(),
                    AutonomousCasterBlockEntity::isMirrorableItem, listener, x, y);
            this.machine = machine;
            this.index = index;
        }

        private void sync() {
            machine.syncMirroredSlot(index);
        }

        @Override
        public ItemStack getStack() {
            sync();
            return super.getStack();
        }

        @Override
        public void setStack(ItemStack stack) {
            sync();
            super.setStack(stack);
        }

        @Override
        public void setStackUnchecked(ItemStack stack) {
            sync();
            super.setStackUnchecked(stack);
        }

        @Override
        public ItemStack insertItem(ItemStack stack, Action action, AutomationType automationType) {
            sync();
            return super.insertItem(stack, action, automationType);
        }

        @Override
        public ItemStack extractItem(int amount, Action action, AutomationType automationType) {
            sync();
            return super.extractItem(amount, action, automationType);
        }

        @Override
        public int setStackSize(int amount, Action action) {
            sync();
            return super.setStackSize(amount, action);
        }

        @Override
        public int growStack(int amount, Action action) {
            sync();
            return super.growStack(amount, action);
        }

        @Override
        public boolean isEmpty() {
            sync();
            return super.isEmpty();
        }

        @Override
        public int getCount() {
            sync();
            return super.getCount();
        }

        @Override
        public CompoundTag serializeNBT() {
            sync();
            return super.serializeNBT();
        }

        @Override
        public void onContentsChanged() {
            super.onContentsChanged();
            sync();
        }
    }
}
