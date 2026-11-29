package com.moratan251.psitweaks.common.config;

import com.moratan251.psitweaks.common.storage.idea.IdeaStorageDefaults;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class PsitweaksConfig {

    // ===========================================
    // COMMON CONFIG（サーバー・クライアント両方で使用）
    // ===========================================
    public static class Common {
        private static final double MIN_DAMAGE_MULTIPLIER = 0.1;
        private static final double MAX_DAMAGE_MULTIPLIER = 100.0;
        private static final double MAX_PROJECTILE_DAMAGE = Integer.MAX_VALUE;

        public final ForgeConfigSpec.DoubleValue globalSpellPowerMultiplier;
        public final ForgeConfigSpec.BooleanValue requireSpellUnlocks;
        public final ForgeConfigSpec.BooleanValue disableDamagePsiDeduction;
        public final ForgeConfigSpec.BooleanValue disableRegenCooldown;
        // `safeToPlayers` は server.properties の pvp 設定連動へ移行したため無効化。
        // public final ForgeConfigSpec.BooleanValue safeToPlayers;
        // 分子ディバイダー関連
        public final ForgeConfigSpec.DoubleValue molecularDividerDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue phononMaserDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue aquaCutterDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue dryMeteorDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue blazeBallDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue activeAirMineDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue flareCircleDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue iceCircleDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue heatStormDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue blizzardDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue rainstormDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue thundercloudDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue contaminatedStreamDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue gravityZoneContraptionMultiplier;
        public final ForgeConfigSpec.DoubleValue spellGramIntegrityMultiplier;
        public final ForgeConfigSpec.IntValue spellGramMaxObjectsPerPlayer;
        public final ForgeConfigSpec.IntValue spellGramMaxObjectsPerAutonomousCaster;
        public final ForgeConfigSpec.IntValue nbtMaxTargetsPerCast;
        public final ForgeConfigSpec.LongValue wildcardMaxComparisonsPerCast;
        /** 作動式: 放射線注入の被ばく量の倍率。作動式: 放射線注入を使えなくしているあいだは null。 */
        public final ForgeConfigSpec.DoubleValue radiationInjectionMultiplier;
        public final ForgeConfigSpec.DoubleValue guillotineDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue chainLightningDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue mineGenesisDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue burstDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue airBulletDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue psiBulletDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue gramDemolitionDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue dancingBladesDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue pseudoMeteorDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue microBlackHoleDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue barrierShieldMultiplier;
        public final ForgeConfigSpec.DoubleValue gravstringerBaseDamage;
        public final ForgeConfigSpec.DoubleValue tunnelerMinimumDamage;
        public final ForgeConfigSpec.LongValue gasBurningGeneratorEnergyCapacity;
        public final ForgeConfigSpec.LongValue psionicGeneratorEnergyCapacity;
        public final ForgeConfigSpec.IntValue autonomousCasterPsiCapacity;
        public final ForgeConfigSpec.IntValue autonomousCasterEchoPerOperation;
        public final ForgeConfigSpec.IntValue autonomousCasterPsiPerOperation;
        public final ForgeConfigSpec.LongValue autonomousCasterEchoTankCapacity;
        public final ForgeConfigSpec.IntValue autonomousCasterMinCastInterval;
        public final ForgeConfigSpec.IntValue autonomousCasterDefaultCastInterval;
        public final ForgeConfigSpec.DoubleValue autonomousCasterCastVolume;
        public final ForgeConfigSpec.IntValue autonomousCasterLogCapacity;
        public final ForgeConfigSpec.IntValue autonomousCasterMaxLogMessageLength;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradePotency;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradeEfficiency;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradeComplexity;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradeProjection;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradeMemory;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradePsiCapacity;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradeConversionSpeed;
        public final ForgeConfigSpec.DoubleValue autonomousCasterUpgradeConversionEfficiency;
        public final ForgeConfigSpec.DoubleValue autonomousCasterUpgradeInterference;
        public final ForgeConfigSpec.IntValue autonomousCasterUpgradeRange;
        // イデアストレージ関連
        public final ForgeConfigSpec.IntValue ideaStorageMaxItemTypes;
        public final ForgeConfigSpec.IntValue ideaStorageItemStacksPerType;
        public final ForgeConfigSpec.IntValue ideaStorageMaxFluidTypes;
        public final ForgeConfigSpec.LongValue ideaStorageMaxFluidPerType;
        public final ForgeConfigSpec.IntValue ideaStorageMaxChemicalTypes;
        public final ForgeConfigSpec.LongValue ideaStorageMaxChemicalPerType;
        public final ForgeConfigSpec.LongValue ideaStorageMaxEnergy;

        public Common(ForgeConfigSpec.Builder builder) {
            builder.comment("Psitweaks Common Configuration")
                    .translation("psitweaks.configuration.spells")
                    .push("spells"); // カテゴリ開始

            globalSpellPowerMultiplier = builder
                    .comment("Psitweaks攻撃スペル全体に適用する一律倍率",
                            "Global multiplier for all Psitweaks offensive spell damage")
                    .translation("psitweaks.configuration.spells.global_spell_power_multiplier")
                    .defineInRange("globalSpellPowerMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            // safeToPlayers = builder
            //         .comment("Trueにすると、Psitweaksの全攻撃スペルがプレイヤーをダメージ対象から除外します（フレンドリーファイア防止）",
            //                 "If true, all Psitweaks offensive spells will not damage players (friendly fire prevention)")
            //         .define("safeToPlayers", false);

            builder.comment("Spell unlock requirements")
                    .translation("psitweaks.configuration.spells.unlocks")
                    .push("unlocks");

            requireSpellUnlocks = builder
                    .comment("特定スペルの利用に解禁を要求するかどうか",
                            "Whether configured spells require unlock progression in Spell Programmer")
                    .translation("psitweaks.configuration.spells.unlocks.require_spell_unlocks")
                    .define("requireSpellUnlocks", true);

            builder.pop(); // unlocks カテゴリ終了

            // --- 分子ディバイダー ---
            builder.comment("Molecular Divider Settings")
                    .translation("psitweaks.configuration.spells.molecular_divider")
                    .push("molecular_divider");

            molecularDividerDamageMultiplier = builder
                    .comment("分子ディバイダーのダメージ倍率",
                            "Damage multiplier for Molecular Divider")
                    .translation("psitweaks.configuration.spells.molecular_divider.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // molecular_divider カテゴリ終了

            // --- フォノンメーザー ---
            builder.comment("Phonon Maser Settings")
                    .translation("psitweaks.configuration.spells.phonon_maser")
                    .push("phonon_maser");

            phononMaserDamageMultiplier = builder
                    .comment("フォノンメーザーのダメージ倍率", "Damage multiplier for Phonon Maser" )
                    .translation("psitweaks.configuration.spells.phonon_maser.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // phonon_maser カテゴリ終了

            // --- アクアカッター ---
            builder.comment("Aqua Cutter Settings")
                    .translation("psitweaks.configuration.spells.aqua_cutter")
                    .push("aqua_cutter");

            aquaCutterDamageMultiplier = builder
                    .comment("アクアカッターのダメージ倍率", "Damage multiplier for Aqua Cutter")
                    .translation("psitweaks.configuration.spells.aqua_cutter.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // aqua_cutter カテゴリ終了

            // --- ドライミーティア ---
            builder.comment("Dry Meteor Settings")
                    .translation("psitweaks.configuration.spells.dry_meteor")
                    .push("dry_meteor");

            dryMeteorDamageMultiplier = builder
                    .comment("ドライミーティアのダメージ倍率", "Damage multiplier for Dry Meteor")
                    .translation("psitweaks.configuration.spells.dry_meteor.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // dry_meteor カテゴリ終了

            // --- ブレイズボール ---
            builder.comment("Blaze Ball Settings")
                    .translation("psitweaks.configuration.spells.blaze_ball")
                    .push("blaze_ball");

            blazeBallDamageMultiplier = builder
                    .comment("ブレイズボールのダメージ倍率", "Damage multiplier for Blaze Ball")
                    .translation("psitweaks.configuration.spells.blaze_ball.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // blaze_ball カテゴリ終了

            // --- 能動空中機雷 ---
            builder.comment("Active Air Mine Settings")
                    .translation("psitweaks.configuration.spells.active_air_mine")
                    .push("active_air_mine");

            activeAirMineDamageMultiplier = builder
                    .comment("作動式: 能動空中機雷 のダメージ倍率",
                            "Damage multiplier for Trick: Active Air Mine")
                    .translation("psitweaks.configuration.spells.active_air_mine.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // active_air_mine カテゴリ終了

            // --- ファイアサークル ---
            builder.comment("Fire Circle Settings")
                    .translation("psitweaks.configuration.spells.flare_circle")
                    .push("flare_circle");

            flareCircleDamageMultiplier = builder
                    .comment("作動式: ファイアサークル の威力倍率（与ダメージ倍率）",
                            "Power (damage) multiplier for Trick: Fire Circle")
                    .translation("psitweaks.configuration.spells.flare_circle.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // flare_circle カテゴリ終了

            // --- アイスサークル ---
            builder.comment("Ice Circle Settings")
                    .translation("psitweaks.configuration.spells.ice_circle")
                    .push("ice_circle");

            iceCircleDamageMultiplier = builder
                    .comment("作動式: アイスサークル の威力倍率（与ダメージ倍率）",
                            "Power (damage) multiplier for Trick: Ice Circle")
                    .translation("psitweaks.configuration.spells.ice_circle.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // ice_circle カテゴリ終了

            // --- 熱乱流（乱流領域と加熱領域の組み合わせ） ---
            builder.comment("Heat Storm Settings")
                    .translation("psitweaks.configuration.spells.heat_storm")
                    .push("heat_storm");

            heatStormDamageMultiplier = builder
                    .comment("熱乱流（乱流領域と加熱領域の組み合わせ）の威力倍率（与ダメージ倍率）",
                            "Power (damage) multiplier for the Heat Storm (a Turbulence Zone and a Heat Zone together)")
                    .translation("psitweaks.configuration.spells.heat_storm.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // heat_storm カテゴリ終了

            // --- 吹雪（乱流領域と凍結領域の組み合わせ） ---
            builder.comment("Blizzard Settings")
                    .translation("psitweaks.configuration.spells.blizzard")
                    .push("blizzard");

            blizzardDamageMultiplier = builder
                    .comment("吹雪（乱流領域と凍結領域の組み合わせ）の威力倍率（与ダメージ倍率）",
                            "Power (damage) multiplier for the Blizzard (a Turbulence Zone and a Freeze Zone together)")
                    .translation("psitweaks.configuration.spells.blizzard.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // blizzard カテゴリ終了

            // --- 暴風雨（乱流領域と湿潤領域の組み合わせ） ---
            builder.comment("Rainstorm Settings")
                    .translation("psitweaks.configuration.spells.rainstorm")
                    .push("rainstorm");

            rainstormDamageMultiplier = builder
                    .comment("暴風雨（乱流領域と湿潤領域の組み合わせ）が水に弱い生物に与えるダメージの倍率",
                            "Damage multiplier for the Rainstorm (a Turbulence Zone and a Soak Zone together) against beings hurt by water")
                    .translation("psitweaks.configuration.spells.rainstorm.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // rainstorm カテゴリ終了

            // --- 雷雲（乱流領域と荷電領域の組み合わせ） ---
            builder.comment("Thundercloud Settings")
                    .translation("psitweaks.configuration.spells.thundercloud")
                    .push("thundercloud");

            thundercloudDamageMultiplier = builder
                    .comment("雷雲（乱流領域と荷電領域の組み合わせ）の雷撃の威力倍率（与ダメージ倍率）",
                            "Power (damage) multiplier for the strikes of the Thundercloud (a Turbulence Zone and a Charged Zone together)")
                    .translation("psitweaks.configuration.spells.thundercloud.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // thundercloud カテゴリ終了

            // --- 汚染流（乱流領域と汚染領域の組み合わせ） ---
            builder.comment("Contaminated Stream Settings")
                    .translation("psitweaks.configuration.spells.contaminated_stream")
                    .push("contaminated_stream");

            contaminatedStreamDamageMultiplier = builder
                    .comment("汚染流（乱流領域と汚染領域の組み合わせ）のダメージの倍率",
                            "Damage multiplier for the Contaminated Stream (a Turbulence Zone and a Contamination Zone together)")
                    .translation("psitweaks.configuration.spells.contaminated_stream.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // contaminated_stream カテゴリ終了

            // --- 加重領域 ---
            builder.comment("Gravity Zone Settings")
                    .translation("psitweaks.configuration.spells.gravity_zone")
                    .push("gravity_zone");

            gravityZoneContraptionMultiplier = builder
                    .comment("加重領域が物理で動く構造物（Create Aeronautics の機体など）を押す強さの倍率。0 で無効",
                            "Multiplier for how hard a Gravity Zone pushes physics contraptions (such as Create Aeronautics airships). 0 disables it")
                    .translation("psitweaks.configuration.spells.gravity_zone.contraption_multiplier")
                    .defineInRange("contraptionMultiplier", 1.0, 0.0, 10.0);

            builder.pop(); // gravity_zone カテゴリ終了

            // --- 魔法式オブジェクト ---
            builder.comment("SpellGram Object Settings")
                    .translation("psitweaks.configuration.spells.spellgram")
                    .push("spellgram");

            spellGramIntegrityMultiplier = builder
                    .comment("魔法式オブジェクト（ファイアサークル・アイスサークル・流星群など）の耐久値に適用する倍率",
                            "Multiplier for the integrity of SpellGram objects (Fire Circle, Ice Circle, Meteor Line, ...)")
                    .translation("psitweaks.configuration.spells.spellgram.integrity_multiplier")
                    .defineInRange("integrityMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            spellGramMaxObjectsPerPlayer = builder
                    .comment("プレイヤー1人が同時に置ける常駐魔法式（サークルと領域を合わせた数）。超えて置くと古いものから消える",
                            "How many Resident SpellGrams (circles and zones together) one player can keep at once. Placing more ends the oldest")
                    .translation("psitweaks.configuration.spells.spellgram.max_objects_per_player")
                    .defineInRange("maxObjectsPerPlayer", 32, 1, 256);

            spellGramMaxObjectsPerAutonomousCaster = builder
                    .comment("自律詠唱機1台が同時に置ける常駐魔法式（サークルと領域を合わせた数）。機械ごとに数え、持ち主のプレイヤーの数とは別",
                            "How many Resident SpellGrams (circles and zones together) one Autonomous Caster can keep at once. Each machine counts on its own, apart from its owner")
                    .translation("psitweaks.configuration.spells.spellgram.max_objects_per_autonomous_caster")
                    .defineInRange("maxObjectsPerAutonomousCaster", 32, 1, 256);

            builder.pop(); // spellgram カテゴリ終了

            // --- NBT 系のピース ---
            builder.comment("NBT Piece Settings")
                    .translation("psitweaks.configuration.spells.nbt_pieces")
                    .push("nbt_pieces");

            nbtMaxTargetsPerCast = builder
                    .comment("1回の詠唱でNBTを読める対象の数。NBTを持たない対象と、同じ詠唱で読み直した対象は数えない。超えると術式はエラーで止まる",
                            "How many targets one cast can read the NBT of. Targets without NBT and targets read again in the same cast do not count. Reading more stops the spell with an error")
                    .translation("psitweaks.configuration.spells.nbt_pieces.max_targets_per_cast")
                    .defineInRange("maxTargetsPerCast", 1024, 1, Integer.MAX_VALUE);

            builder.pop(); // nbt_pieces カテゴリ終了

            // --- パターンの照合 ---
            builder.comment("Pattern Matching Settings")
                    .translation("psitweaks.configuration.spells.pattern_matching")
                    .push("pattern_matching");

            wildcardMaxComparisonsPerCast = builder
                    .comment("パターン（* ? [abc]）との照合で、1回の詠唱が文字を比べられる回数。演算子: 部分一致、リスト一致抽出・除外、表示名一致抽出・除外、NBT一致抽出・除外が数える。NBT一致抽出・除外は、複合タグ・リスト・配列の値を文字列にする手間も1文字1回として数える。超えると術式はエラーで止まる",
                            "How many character comparisons one cast can make when matching text against patterns (* ? [abc]). Operator: Partial Match and the List Keep/Remove Matches, Name Matches and NBT Matches pieces count them. NBT Matches also counts turning compound, list and array values into text, one per character. Going past it stops the spell with an error")
                    .translation("psitweaks.configuration.spells.pattern_matching.max_comparisons_per_cast")
                    .defineInRange("maxComparisonsPerCast", 10_000_000L, 1L, Long.MAX_VALUE);

            builder.pop(); // pattern_matching カテゴリ終了

            // --- 放射線注入 ---
            if (com.moratan251.psitweaks.common.compat.MekanismCompat.RADIATION_INJECTION_ENABLED) {
                builder.comment("Radiation Injection Settings")
                        .translation("psitweaks.configuration.spells.radiation_injection")
                        .push("radiation_injection");

                radiationInjectionMultiplier = builder
                        .comment("作動式: 放射線注入 の被ばく量倍率",
                                "Radiation amount multiplier for Trick: Radiation Injection")
                        .translation("psitweaks.configuration.spells.radiation_injection.radiation_multiplier")
                        .defineInRange("radiationMultiplier", 1.0, 0.0, 1000000.0);

                builder.pop(); // radiation_injection カテゴリ終了
            } else {
                radiationInjectionMultiplier = null;
            }

            // --- ギロチン ---
            builder.comment("Guillotine Settings")
                    .translation("psitweaks.configuration.spells.guillotine")
                    .push("guillotine");

            guillotineDamageMultiplier = builder
                    .comment("作動式: ギロチン のダメージ倍率",
                            "Damage multiplier for Trick: Guillotine")
                    .translation("psitweaks.configuration.spells.guillotine.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // guillotine カテゴリ終了

            // --- 連鎖電光 ---
            builder.comment("Chain Lightning Settings")
                    .translation("psitweaks.configuration.spells.chain_lightning")
                    .push("chain_lightning");

            chainLightningDamageMultiplier = builder
                    .comment("作動式: 連鎖電光 のダメージ倍率",
                            "Damage multiplier for Trick: Chain Lightning")
                    .translation("psitweaks.configuration.spells.chain_lightning.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // chain_lightning カテゴリ終了

            // --- 地雷原 ---
            builder.comment("Mine Genesis Settings")
                    .translation("psitweaks.configuration.spells.mine_genesis")
                    .push("mine_genesis");

            mineGenesisDamageMultiplier = builder
                    .comment("作動式: 地雷原 のダメージ倍率",
                            "Damage multiplier for Trick: Mine Genesis")
                    .translation("psitweaks.configuration.spells.mine_genesis.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // mine_genesis カテゴリ終了

            // --- 爆裂 ---
            builder.comment("Burst Settings")
                    .translation("psitweaks.configuration.spells.burst")
                    .push("burst");

            burstDamageMultiplier = builder
                    .comment("作動式: 爆裂 のダメージ倍率",
                            "Damage multiplier for Trick: Burst")
                    .translation("psitweaks.configuration.spells.burst.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // burst カテゴリ終了

            // --- エア・ブリット ---
            builder.comment("Air Bullet Settings")
                    .translation("psitweaks.configuration.spells.air_bullet")
                    .push("air_bullet");

            airBulletDamageMultiplier = builder
                    .comment("作動式: エア・ブリット のダメージ倍率",
                            "Damage multiplier for Trick: Air Bullet")
                    .translation("psitweaks.configuration.spells.air_bullet.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // air_bullet カテゴリ終了

            // --- サイ・ブリット ---
            builder.comment("Psi Bullet Settings")
                    .translation("psitweaks.configuration.spells.psi_bullet")
                    .push("psi_bullet");

            psiBulletDamageMultiplier = builder
                    .comment("作動式: サイ・ブリット のダメージ倍率（魔法式オブジェクトの耐久値を減らす量には掛からない）",
                            "Damage multiplier for Trick: Psi Bullet (not applied to the integrity it removes from SpellGram objects)")
                    .translation("psitweaks.configuration.spells.psi_bullet.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // psi_bullet カテゴリ終了

            // --- 術式解体 ---
            builder.comment("Gram Demolition Settings")
                    .translation("psitweaks.configuration.spells.gram_demolition")
                    .push("gram_demolition");

            gramDemolitionDamageMultiplier = builder
                    .comment("作動式: 術式解体 のダメージ倍率（魔法式オブジェクトの耐久値を減らす量には掛からない）",
                            "Damage multiplier for Trick: Gram Demolition (not applied to the integrity it removes from SpellGram objects)")
                    .translation("psitweaks.configuration.spells.gram_demolition.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // gram_demolition カテゴリ終了

            // --- ダンシングブレイズ ---
            builder.comment("Dancing Blades Settings")
                    .translation("psitweaks.configuration.spells.dancing_blades")
                    .push("dancing_blades");

            dancingBladesDamageMultiplier = builder
                    .comment("作動式: ダンシングブレイズ のダメージ倍率",
                            "Damage multiplier for Trick: Dancing Blades")
                    .translation("psitweaks.configuration.spells.dancing_blades.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // dancing_blades カテゴリ終了

            // --- 疑似隕石 ---
            builder.comment("Pseudo Meteor Settings")
                    .translation("psitweaks.configuration.spells.pseudo_meteor")
                    .push("pseudo_meteor");

            pseudoMeteorDamageMultiplier = builder
                    .comment("作動式: 疑似隕石 のダメージ倍率",
                            "Damage multiplier for Trick: Pseudo Meteor")
                    .translation("psitweaks.configuration.spells.pseudo_meteor.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // pseudo_meteor カテゴリ終了

            // --- マイクロブラックホール ---
            builder.comment("Micro Black Hole Settings")
                    .translation("psitweaks.configuration.spells.micro_black_hole")
                    .push("micro_black_hole");

            microBlackHoleDamageMultiplier = builder
                    .comment("作動式: マイクロブラックホール のダメージ倍率",
                            "Damage multiplier for Trick: Micro Black Hole")
                    .translation("psitweaks.configuration.spells.micro_black_hole.damage_multiplier")
                    .defineInRange("damageMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // micro_black_hole カテゴリ終了

            // --- 障壁 ---
            builder.comment("Barrier Settings")
                    .translation("psitweaks.configuration.spells.barrier")
                    .push("barrier");

            barrierShieldMultiplier = builder
                    .comment("作動式: 障壁 のシールド量倍率（威力1あたり10 × この倍率）",
                            "Shield amount multiplier for Trick: Barrier (10 per Power, times this value)")
                    .translation("psitweaks.configuration.spells.barrier.shield_multiplier")
                    .defineInRange("shieldMultiplier", 1.0, MIN_DAMAGE_MULTIPLIER, MAX_DAMAGE_MULTIPLIER);

            builder.pop(); // barrier カテゴリ終了

            builder.pop(); // spells カテゴリ終了

            builder.comment("Item Settings")
                    .translation("psitweaks.configuration.items")
                    .push("items");

            builder.comment("Gravstringer Settings")
                    .translation("psitweaks.configuration.items.gravstringer")
                    .push("gravstringer");

            gravstringerBaseDamage = builder
                    .comment("グラヴストリンガーが矢に設定する基礎ダメージ",
                            "Base damage assigned to arrows fired by the Gravstringer")
                    .translation("psitweaks.configuration.items.gravstringer.base_damage")
                    .defineInRange("baseDamage", 12.0, 0.0, MAX_PROJECTILE_DAMAGE);

            builder.pop(); // gravstringer

            builder.comment("Tunneler Settings")
                    .translation("psitweaks.configuration.items.tunneler")
                    .push("tunneler");

            tunnelerMinimumDamage = builder
                    .comment("トンネラーの最低ダメージ",
                            "Minimum damage dealt by the Tunneler")
                    .translation("psitweaks.configuration.items.tunneler.minimum_damage")
                    .defineInRange("minimumDamage", 36.0, 0.0, MAX_PROJECTILE_DAMAGE);

            builder.pop(); // tunneler
            builder.pop(); // items

            builder.comment("Psi Behavior Settings")
                    .translation("psitweaks.configuration.psi")
                    .push("psi");

            disableDamagePsiDeduction = builder
                    .comment("Whether taking damage should not deduct Psi")
                    .translation("psitweaks.configuration.psi.disable_damage_psi_deduction")
                    .define("disableDamagePsiDeduction", true);

            disableRegenCooldown = builder
                    .comment("Whether Psi consumption should not apply a regeneration cooldown")
                    .translation("psitweaks.configuration.psi.disable_regen_cooldown")
                    .define("disableRegenCooldown", true);

            builder.pop(); // psi

            builder.comment("Mekanism Integration Settings")
                    .translation("psitweaks.configuration.mekanism")
                    .push("mekanism");

            gasBurningGeneratorEnergyCapacity = builder
                    .comment("ガス燃焼発電機の内部エネルギー容量オーバーライド（J）",
                            "-1に設定するとMekanismのデフォルト動作（HydrogenEnergyDensityを基準）を使用します。",
                            "Gas-Burning Generator internal energy capacity override in Joules.",
                            "Set to -1 to use Mekanism default behavior (HydrogenEnergyDensity based).")
                    .translation("psitweaks.configuration.mekanism.gas_burning_generator_energy_capacity")
                    .defineInRange("gasBurningGeneratorEnergyCapacity", 2000000, -1L, Long.MAX_VALUE);

            psionicGeneratorEnergyCapacity = builder
                    .comment("サイリンク発電機の内部エネルギー容量（J）",
                            "Internal energy capacity for the Psi-Link Generator in Joules.")
                    .translation("psitweaks.configuration.mekanism.psionic_generator_energy_capacity")
                    .defineInRange("psionicGeneratorEnergyCapacity", 6_400_000L, 1L, Long.MAX_VALUE);

            builder.pop(); // mekanism カテゴリ終了

            builder.comment("Autonomous Caster Settings (requires Mekanism)")
                    .translation("psitweaks.configuration.autonomous_caster")
                    .push("autonomousCaster");

            autonomousCasterPsiCapacity = builder
                    .comment("自律詠唱機の内部Psi容量",
                            "Internal Psi capacity of the Autonomous Caster")
                    .translation("psitweaks.configuration.autonomous_caster.psi_capacity")
                    .defineInRange("psiCapacity", 10_000, 1, 10_000_000);

            autonomousCasterEchoPerOperation = builder
                    .comment("1回のPsi回復で消費する気化サイオニックエコー量（mB）",
                            "Psionic Echo Gas consumed by one Psi recovery operation (mB)")
                    .translation("psitweaks.configuration.autonomous_caster.echo_per_operation")
                    .defineInRange("echoPerOperation", 250, 1, 1_000_000);

            autonomousCasterPsiPerOperation = builder
                    .comment("1回のPsi回復で得られるPsi量（1tickに1回）",
                            "Psi restored by one recovery operation (one operation per tick)")
                    .translation("psitweaks.configuration.autonomous_caster.psi_per_operation")
                    .defineInRange("psiPerOperation", 25, 1, 1_000_000);

            autonomousCasterEchoTankCapacity = builder
                    .comment("気化サイオニックエコータンクの容量（mB）。変更は機械の再読み込み後に反映されます",
                            "Psionic Echo Gas tank capacity (mB). Applies after the machine is reloaded")
                    .translation("psitweaks.configuration.autonomous_caster.echo_tank_capacity")
                    .defineInRange("echoTankCapacity", 8_000L, 1L, 1_000_000_000L);

            autonomousCasterMinCastInterval = builder
                    .comment("詠唱間隔の下限（tick）。4未満にはできません",
                            "Minimum cast interval in ticks. Cannot be lower than 4")
                    .translation("psitweaks.configuration.autonomous_caster.min_cast_interval")
                    .defineInRange("minCastInterval", 4, 4, 72_000);

            autonomousCasterDefaultCastInterval = builder
                    .comment("新しく設置した自律詠唱機の詠唱間隔（tick）",
                            "Cast interval for newly placed Autonomous Casters (ticks)")
                    .translation("psitweaks.configuration.autonomous_caster.default_cast_interval")
                    .defineInRange("defaultCastInterval", 10, 4, 72_000);

            autonomousCasterCastVolume = builder
                    .comment("詠唱音の音量。0で無音",
                            "Cast sound volume. 0 is silent")
                    .translation("psitweaks.configuration.autonomous_caster.cast_volume")
                    .defineInRange("castVolume", 0.0D, 0.0D, 1.0D);

            autonomousCasterLogCapacity = builder
                    .comment("作動ログに保持するエントリ数",
                            "Number of entries kept in the operation log")
                    .translation("psitweaks.configuration.autonomous_caster.log_capacity")
                    .defineInRange("logCapacity", 100, 10, 1_000);

            autonomousCasterMaxLogMessageLength = builder
                    .comment("作動ログ1件あたりの最大文字数。超えた分は省略されます",
                            "Maximum characters per operation log entry. Longer messages are truncated")
                    .translation("psitweaks.configuration.autonomous_caster.max_log_message_length")
                    .defineInRange("maxLogMessageLength", 2_048, 64, 32_767);

            autonomousCasterUpgradePotency = builder
                    .comment("演算規模アップグレードで上がる内蔵CADの規模",
                            "Potency added by the Calculation Potency Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_potency")
                    .defineInRange("upgradePotency", 500, 0, 100_000);

            autonomousCasterUpgradeEfficiency = builder
                    .comment("演算効率アップグレードで上がる内蔵CADの効率",
                            "Efficiency added by the Calculation Efficiency Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_efficiency")
                    .defineInRange("upgradeEfficiency", 50, 0, 10_000);

            autonomousCasterUpgradeComplexity = builder
                    .comment("オーバークロックアップグレードで上がる内蔵CADの複雑性",
                            "Complexity added by the Overclock Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_complexity")
                    .defineInRange("upgradeComplexity", 15, 0, 10_000);

            autonomousCasterUpgradeProjection = builder
                    .comment("マルチステップアップグレードで上がる内蔵CADの作動量",
                            "Projection added by the Multi-Step Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_projection")
                    .defineInRange("upgradeProjection", 3, 0, 1_000);

            autonomousCasterUpgradeMemory = builder
                    .comment("メモリアップグレードで上がる内蔵CADのメモリ",
                            "Memory added by the Memory Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_memory")
                    .defineInRange("upgradeMemory", 7, 0, 200);

            autonomousCasterUpgradePsiCapacity = builder
                    .comment("サイオン容量アップグレードで増える内部Psi容量",
                            "Internal Psi capacity added by the Psyon Capacity Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_psi_capacity")
                    .defineInRange("upgradePsiCapacity", 5_000, 0, 10_000_000);

            autonomousCasterUpgradeConversionSpeed = builder
                    .comment("サイオン変換速度アップグレードで増える、1tickに回復するPsi",
                            "Psi per tick added to the recovery by the Psyon Conversion Speed Upgrade")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_conversion_speed")
                    .defineInRange("upgradeConversionSpeed", 10, 0, 1_000_000);

            autonomousCasterUpgradeConversionEfficiency = builder
                    .comment("サイオン変換効率アップグレードで減る、Psi 1あたりの気化サイオニックエコー消費量（mB）。基本値の1割より少なくはなりません",
                            "Psionic Echo Gas (mB) per Psi saved by the Psyon Conversion Efficiency Upgrade. The cost never drops below a tenth of the base")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_conversion_efficiency")
                    .defineInRange("upgradeConversionEfficiency", 3.0D, 0.0D, 1_000_000.0D);

            autonomousCasterUpgradeInterference = builder
                    .comment("事象干渉力アップグレードで詠唱主体の事象干渉力に足す値（0.3で+30%）",
                            "Phenomenon Interference added to the machine's caster by the Phenomenon Interference Upgrade (0.3 is +30%)")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_interference")
                    .defineInRange("upgradeInterference", 0.3D, 0.0D, 100.0D);

            // 上限は、射程（基本 32）とレイキャストの長さがサードアイデバイスのレイキャスト（256）を超えない値にする。
            autonomousCasterUpgradeRange = builder
                    .comment("干渉距離アップグレードで延びる、機械が詠唱する術式の射程（ブロック）。基本の射程は32です",
                            "Spell range (blocks) added by the Interference Range Upgrade. The base range is 32")
                    .translation("psitweaks.configuration.autonomous_caster.upgrade_range")
                    .defineInRange("upgradeRange", 32, 0, 224);

            builder.pop(); // autonomousCaster カテゴリ終了

            builder.comment("Ideaspace Storage Settings")
                    .translation("psitweaks.configuration.idea_storage")
                    .push("ideaStorage");

            ideaStorageMaxItemTypes = builder
                    .comment("イデアストレージに格納できるアイテムの最大種類数",
                            "Maximum number of distinct item types per player in the Ideaspace Storage")
                    .translation("psitweaks.configuration.idea_storage.max_item_types")
                    .defineInRange("maxItemTypes", 256, 1, 100_000);

            ideaStorageItemStacksPerType = builder
                    .comment("アイテム1種類あたりの上限(最大スタック数に掛ける係数)",
                            "Per-type item limit as a multiplier of the item's max stack size")
                    .translation("psitweaks.configuration.idea_storage.item_stacks_per_type")
                    .defineInRange("itemStacksPerType", 16_384, 1, Integer.MAX_VALUE);

            ideaStorageMaxFluidTypes = builder
                    .comment("イデアストレージに格納できる液体の最大種類数",
                            "Maximum number of distinct fluid types per player in the Ideaspace Storage")
                    .translation("psitweaks.configuration.idea_storage.max_fluid_types")
                    .defineInRange("maxFluidTypes", 64, 1, 100_000);

            ideaStorageMaxFluidPerType = builder
                    .comment("液体1種類あたりの上限(内部単位: mB、既定値は1,048,576 B)",
                            "Maximum amount per fluid type in internal mB units (default: 1,048,576 B)")
                    .translation("psitweaks.configuration.idea_storage.max_fluid_per_type")
                    .defineInRange("maxFluidPerType", IdeaStorageDefaults.FLUID_PER_TYPE_RAW,
                            1L, Long.MAX_VALUE);

            ideaStorageMaxChemicalTypes = builder
                    .comment("イデアストレージに格納できるChemicalの最大種類数",
                            "Maximum number of distinct chemical types per player in the Ideaspace Storage")
                    .translation("psitweaks.configuration.idea_storage.max_chemical_types")
                    .defineInRange("maxChemicalTypes", 64, 1, 100_000);

            ideaStorageMaxChemicalPerType = builder
                    .comment("Chemical 1種類あたりの上限(内部単位、既定値は33,554,432 B)",
                            "Maximum amount per chemical type in internal units (default: 33,554,432 B)")
                    .translation("psitweaks.configuration.idea_storage.max_chemical_per_type")
                    .defineInRange("maxChemicalPerType", IdeaStorageDefaults.CHEMICAL_PER_TYPE_RAW,
                            1L, Long.MAX_VALUE);

            ideaStorageMaxEnergy = builder
                    .comment("Maximum FE stored per player")
                    .translation("psitweaks.configuration.idea_storage.max_energy")
                    .defineInRange("maxEnergy", Long.MAX_VALUE, 1L, Long.MAX_VALUE);

            builder.pop(); // ideaStorage カテゴリ終了
        }
    }

    // ===========================================
    // SERVER CONFIG（サーバーのみ、ワールドごとに保存）
    // ===========================================
    /*
    public static class Server {

        public Server(ForgeConfigSpec.Builder builder) {
            builder.comment("Psitweaks Server Configuration")
                    .push("server");
            builder.pop();
        }
    }

    // ===========================================
    // CLIENT CONFIG（クライアントのみ、描画関連など）
    // ===========================================
    public static class Client {
        public Client(ForgeConfigSpec.Builder builder) {
            builder.comment("Psitweaks Client Configuration")
                    .push("client");

            builder.pop();
        }
    }

     */

    // ===========================================
    // 静的フィールドとビルダー
    // ===========================================

    // Common Config
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        final Pair<Common, ForgeConfigSpec> commonPair = new ForgeConfigSpec.Builder()
                .configure(Common::new);
        COMMON_SPEC = commonPair.getRight();
        COMMON = commonPair.getLeft();
    }

  /*  // Server Config
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    static {
        final Pair<Server, ForgeConfigSpec> serverPair = new ForgeConfigSpec.Builder()
                .configure(Server::new);
        SERVER_SPEC = serverPair.getRight();
        SERVER = serverPair.getLeft();
    }

    // Client Config
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        final Pair<Client, ForgeConfigSpec> clientPair = new ForgeConfigSpec.Builder()
                .configure(Client::new);
        CLIENT_SPEC = clientPair.getRight();
        CLIENT = clientPair.getLeft();
    }

   */
}
