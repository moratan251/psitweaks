package com.moratan251.psitweaks.datagen.providers;

import com.google.gson.JsonObject;
import java.util.List;

/**
 * Translations that differ on 1.20.1: features only 1.20.1 has (Tinkers' Construct materials and fluids, the Flash
 * Ring, Auto Caster: second, the Psi attribute bonuses, the Psi-Link Generator's screen), Mekanism 10.4's chemical
 * names, and pieces that behave differently here. Applied after the shared translations.
 */
final class Backport120Translations {
    /** Shared keys that 1.20.1 does not use: Mekanism 11's chemical names and the pieces 1.20.1 does not register. */
    private static final String[] REMOVED_PREFIXES = {"chemical.psitweaks."};
    private static final String[] REMOVED_PARTS = {"physical_propulsion"};

    /** {key, en_us, ja_jp}. */
    private static final String[][] TRANSLATIONS = {
            {"block.psitweaks.molten_antinite_fluid", "Molten Antinite", "溶融アンティナイト"},
            {"block.psitweaks.molten_chaotic_psimetal_fluid", "Molten Chaotic Psimetal", "溶融カオティックサイメタル"},
            {"block.psitweaks.molten_ebony_psimetal_fluid", "Molten Ebony Psimetal", "溶融エボニーサイメタル"},
            {"block.psitweaks.molten_flashmetal_fluid", "Molten Flashmetal", "溶融フラッシュメタル"},
            {"block.psitweaks.molten_heavy_psimetal_fluid", "Molten Heavy Psimetal", "溶融ヘビーサイメタル"},
            {"block.psitweaks.molten_ivory_psimetal_fluid", "Molten Ivory Psimetal", "溶融アイボリーサイメタル"},
            {"block.psitweaks.molten_psigem_fluid", "Molten Psigem", "溶融サイジェム"},
            {"block.psitweaks.molten_psimetal_fluid", "Molten Psimetal", "溶融サイメタル"},
            {"block.psitweaks.molten_psionic_echo_fluid", "Molten Psionic Echo", "溶融サイオニックエコー"},
            {"block.psitweaks.molten_psycheonic_metal_fluid", "Molten Psycheonic Metal", "溶融プシオニックメタル"},
            {"fluid.psitweaks.molten_antinite", "Molten Antinite", "溶融アンティナイト"},
            {"fluid.psitweaks.molten_chaotic_psimetal", "Molten Chaotic Psimetal", "溶融カオティックサイメタル"},
            {"fluid.psitweaks.molten_ebony_psimetal", "Molten Ebony Psimetal", "溶融エボニーサイメタル"},
            {"fluid.psitweaks.molten_flashmetal", "Molten Flashmetal", "溶融フラッシュメタル"},
            {"fluid.psitweaks.molten_heavy_psimetal", "Molten Heavy Psimetal", "溶融ヘビーサイメタル"},
            {"fluid.psitweaks.molten_ivory_psimetal", "Molten Ivory Psimetal", "溶融アイボリーサイメタル"},
            {"fluid.psitweaks.molten_psigem", "Molten Psigem", "溶融サイジェム"},
            {"fluid.psitweaks.molten_psimetal", "Molten Psimetal", "溶融サイメタル"},
            {"fluid.psitweaks.molten_psionic_echo", "Molten Psionic Echo", "溶融サイオニックエコー"},
            {"fluid.psitweaks.molten_psycheonic_metal", "Molten Psycheonic Metal", "溶融プシオニックメタル"},
            {"fluid_type.psitweaks.molten_antinite", "Molten Antinite", "溶融アンティナイト"},
            {"fluid_type.psitweaks.molten_chaotic_psimetal", "Molten Chaotic Psimetal", "溶融カオティックサイメタル"},
            {"fluid_type.psitweaks.molten_ebony_psimetal", "Molten Ebony Psimetal", "溶融エボニーサイメタル"},
            {"fluid_type.psitweaks.molten_flashmetal", "Molten Flashmetal", "溶融フラッシュメタル"},
            {"fluid_type.psitweaks.molten_heavy_psimetal", "Molten Heavy Psimetal", "溶融ヘビーサイメタル"},
            {"fluid_type.psitweaks.molten_ivory_psimetal", "Molten Ivory Psimetal", "溶融アイボリーサイメタル"},
            {"fluid_type.psitweaks.molten_psigem", "Molten Psigem", "溶融サイジェム"},
            {"fluid_type.psitweaks.molten_psimetal", "Molten Psimetal", "溶融サイメタル"},
            {"fluid_type.psitweaks.molten_psionic_echo", "Molten Psionic Echo", "溶融サイオニックエコー"},
            {"fluid_type.psitweaks.molten_psycheonic_metal", "Molten Psycheonic Metal", "溶融プシオニックメタル"},
            {"gas.psitweaks.gas_americium", "Americium", "アメリシウム"},
            {"gas.psitweaks.gas_neptunium", "Neptunium", "ネプツニウム"},
            {"gas.psitweaks.gas_peo_fuel", "ΨE-O Fuel", "ΨE-O燃料"},
            {"gas.psitweaks.gas_psionic_echo", "Psionic Echo Gas", "気化サイオニックエコー"},
            {"infuse_type.psitweaks.infuse_chaotic_factor", "Chaos", "混沌"},
            {"infuse_type.psitweaks.infuse_ebony", "Ebony", "エボニー"},
            {"infuse_type.psitweaks.infuse_graviton", "Graviton", "重力子"},
            {"infuse_type.psitweaks.infuse_hypostasis", "Hypostasis Gem", "ヒュポスタシスジェム"},
            {"infuse_type.psitweaks.infuse_ivory", "Ivory", "アイボリー"},
            {"infuse_type.psitweaks.infuse_psigem", "Psigem", "サイジェム"},
            {"infuse_type.psitweaks.infuse_psionic_echo", "Psinonic Echo", "サイオニックエコー"},
            {"infuse_type.psitweaks.infuse_quantum", "Quantum", "量子"},
            {"item.psitweaks.molten_antinite_bucket", "Molten Antinite Bucket", "溶融アンティナイトバケツ"},
            {"item.psitweaks.molten_chaotic_psimetal_bucket", "Molten Chaotic Psimetal Bucket", "溶融カオティックサイメタルバケツ"},
            {"item.psitweaks.molten_ebony_psimetal_bucket", "Molten Ebony Psimetal Bucket", "溶融エボニーサイメタルバケツ"},
            {"item.psitweaks.molten_flashmetal_bucket", "Molten Flashmetal Bucket", "溶融フラッシュメタルバケツ"},
            {"item.psitweaks.molten_heavy_psimetal_bucket", "Molten Heavy Psimetal Bucket", "溶融ヘビーサイメタルバケツ"},
            {"item.psitweaks.molten_ivory_psimetal_bucket", "Molten Ivory Psimetal Bucket", "溶融アイボリーサイメタルバケツ"},
            {"item.psitweaks.molten_psigem_bucket", "Molten Psigem Bucket", "溶融サイジェムバケツ"},
            {"item.psitweaks.molten_psimetal_bucket", "Molten Psimetal Bucket", "溶融サイメタルバケツ"},
            {"item.psitweaks.molten_psionic_echo_bucket", "Molten Psionic Echo Bucket", "溶融サイオニックエコーバケツ"},
            {"item.psitweaks.molten_psycheonic_metal_bucket", "Molten Psycheonic Metal Bucket", "溶融プシオニックメタルバケツ"},
            {"material.psitweaks.antinite", "Antinite", "アンティナイト"},
            {"material.psitweaks.chaotic_psimetal", "Chaotic Psimetal", "カオティックサイメタル"},
            {"material.psitweaks.ebony_psimetal", "Ebony Psimetal", "エボニーサイメタル"},
            {"material.psitweaks.flashmetal", "Flashmetal", "フラッシュメタル"},
            {"material.psitweaks.heavy_psimetal", "Heavy Psimetal", "ヘビーサイメタル"},
            {"material.psitweaks.ivory_psimetal", "Ivory Psimetal", "アイボリーサイメタル"},
            {"material.psitweaks.psimetal", "Psimetal", "サイメタル"},
            {"material.psitweaks.psycheonic_metal", "Psycheonic Metal", "プシオニックメタル"},
            {"message.psitweaks.global_traveler.linked", "Linked Global Traveler to inventory at (%s, %s, %s)", "Global Travelerを座標 (%s, %s, %s) のインベントリにリンクしました"},
            {"message.psitweaks.global_traveler.unlinked", "Unlinked Global Traveler destination", "Global Travelerのリンクを解除しました"},
            {"modifier.psitweaks.casting_assist", "High-efficiency Computation", "効率化演算"},
            {"modifier.psitweaks.casting_assist.description", "Reduces spell Psi cost while this tool is held or worn as armor (does not stack)", "このツールを手持ちまたは防具として装備中は術式のPsi消費を軽減する（重複しない）"},
            {"modifier.psitweaks.casting_assist.flavor", "Parallel processing", "並列処理"},
            {"modifier.psitweaks.erosion_computation", "Erosion Computation", "侵食演算"},
            {"modifier.psitweaks.erosion_computation.description", "On attack, applies debuffs and siphons a small amount of Psi from the target", "攻撃時にデバフを付与し、対象から少量のPsiを吸収する"},
            {"modifier.psitweaks.erosion_computation.flavor", "Subtractive logic", "減算の理"},
            {"modifier.psitweaks.global_traveler", "Global Traveler", "グローバルトラベラー"},
            {"modifier.psitweaks.global_traveler.description", "Sneak-right-click an inventory block to link it; block and mob drops from this tool are routed there when possible", "インベントリを持つブロックをスニーク右クリックでリンクし、このツール由来のドロップアイテムを可能な限り転送する"},
            {"modifier.psitweaks.global_traveler.flavor", "Items beyond borders", "世界を巡り舞い戻る"},
            {"modifier.psitweaks.load_computation", "Load Computation", "負荷演算"},
            {"modifier.psitweaks.load_computation.description", "When Psi is sufficient, consumes a fixed amount to add bonus magic damage on attack", "Psi量に余裕があるとき、一定量消費して攻撃時に魔法ダメージを加算する"},
            {"modifier.psitweaks.load_computation.flavor", "Additive logic", "加算の理"},
            {"modifier.psitweaks.mind_crush", "Mind Crush", "マインドクラッシュ"},
            {"modifier.psitweaks.mind_crush.description", "On attack, has a level×5% chance to freeze the target mob with NoAI. When worn as armor, triggers on the attacker instead", "攻撃時にレベル×5%の確率で対象のモブをNoAI状態にして行動不能にする。防具装備中は被弾時に攻撃者へ同様の効果を発動する"},
            {"modifier.psitweaks.mind_crush.flavor", "Blue Metal of Death", "略称: マイクラ"},
            {"modifier.psitweaks.psi_buffer", "Psi Buffer", "サイバッファ"},
            {"modifier.psitweaks.psi_buffer.description", "When worn as armor, consumes Psi to absorb incoming damage", "Psiを消費して受けるダメージを肩代わりする"},
            {"modifier.psitweaks.psi_buffer.flavor", "Psyon Fortress", "想子要塞"},
            {"modifier.psitweaks.psicological", "Psicological", "サイコロジカル"},
            {"modifier.psitweaks.psicological.description", "While held or equipped, periodically consumes Psi to repair durability and can spend Psi instead of durability loss", "手持ちまたは装備中、定期的にPsiを消費して耐久度を回復し、耐久消費をPsiで肩代わりする"},
            {"modifier.psitweaks.psicological.flavor", "Psicological recovery", "心理的回復過程"},
            {"slurry.psitweaks.clean_antinite", "Clean Antinite Slurry", "純粋なアンティナイトの懸濁液"},
            {"slurry.psitweaks.dirty_antinite", "Dirty Antinite Slurry", "汚れたアンティナイトの懸濁液"},
            {"attribute.psitweaks.max_psi_bonus", "Max Psi Bonus", "Psi保有量"},
            {"attribute.psitweaks.psi_regen_bonus", "Psi Regeneration Bonus", "Psi回復速度"},
            {"gui.psitweaks.psionic_generator.link_state", "Link: %s", "リンク: %s"},
            {"gui.psitweaks.psionic_generator.owner_state", "Owner State: %s", "所有者状態: %s"},
            {"gui.psitweaks.psionic_generator.summary_consume", "Use: %s/t", "消費: %s/t"},
            {"gui.psitweaks.psionic_generator.summary_consume_full", "Consume: %s Psi/t", "消費: %s Psi/t"},
            {"gui.psitweaks.psionic_generator.summary_generate", "Gen: %s /t", "発電: %s /t"},
            {"gui.psitweaks.psionic_generator.summary_generate_full", "Producing: %1$s / %2$s /t", "発電: %1$s / %2$s /t"},
            {"item.psitweaks.flash_ring", "Flash Ring", "フラッシュリング"},
            {"psi.book.page.psitweaks_item.flash_ring", "A tool that can build and cast spells on the spot.$(p)Sneak-use it to open the programming screen.", "その場で術式を組み立てて詠唱が可能なツールです.$(p)スニーク使用でプログラム画面を開くことができます."},
            {"item.psitweaks.auto_caster_second", "Auto Caster: second", "術式自動詠唱デバイス: セカンド"},
            {"psitweaks.event.second", "§bEvent§7: Second", "§bイベント§7: セカンド"},
            {"item.psitweaks.moval_suit_leggings_ivory", "M.O.V.A.L. Suit Leggings", "M.O.V.A.L. スーツレギンス"},
            {"screen.psitweaks.configuration.title", "Psitweaks Configuration", "Psitweaks コンフィグ"},
            {"screen.psitweaks.configuration.disable_damage_psi_deduction", "Disable Damage Psi Deduction", "被ダメージ時のPsi消費を無効化"},
            {"screen.psitweaks.configuration.disable_regen_cooldown", "Disable Psi Regeneration Cooldown", "Psi回復クールダウンを無効化"},
            {"psitweaks.spellpiece.trick_flight.desc", "Enabling creative flight", "クリエイティブ飛行を可能にする"},
            {"psi.book.page.psitweaks_spellpiece.trick_flight", "Gives the target an effect that enables creative flight.", "対象にクリエイティブ飛行を可能にする効果を与えます. "},
            {"psi.book.page.psitweaks_spellpiece.trick_explode_no_destroy", "Creates an explosion that deals damage without destroying blocks. Be careful: dropped items and similar entities can still be erased.", "ブロックを破壊しない爆発を起こしてダメージを与えます. ドロップアイテムなどは消滅するので注意してください."},
            {"psi.book.page.psitweaks_spellpiece.trick_store_entity", "Stores the target entity's UUID as a String value in CAD memory.", "対象エンティティのUUIDをString値としてCADメモリに保存します."},
            {"psitweaks.configuration.mekanism.psionic_generator_energy_capacity", "Psi-Link Generator Energy Capacity", "サイリンク発電機のエネルギー容量"},
            {"psitweaks.configuration.mekanism.psionic_generator_energy_capacity.tooltip", "The internal energy capacity of the Psi-Link Generator in Joules.", "サイリンク発電機がためられるエネルギー（J）。"},
            // The pin button of the Autonomous Caster's settings window: Mekanism 10.4 has none, so these are the texts of
            // gui.mekanism.pin / unpin in Mekanism for 1.21.1.
            {"gui.psitweaks.autonomous_caster.pin", "Pin this window so that it automatically opens with the GUI", "このウィンドウを自動的にGUIで開くようピン留めする"},
            {"gui.psitweaks.autonomous_caster.unpin", "Unpin this window", "このウィンドウの固定を解除"},
    };

    private Backport120Translations() {
    }

    static void apply(JsonObject root, String locale) {
        root.keySet().removeIf(key -> {
            for (String prefix : REMOVED_PREFIXES) {
                if (key.startsWith(prefix)) {
                    return true;
                }
            }
            for (String part : REMOVED_PARTS) {
                if (key.contains(part)) {
                    return true;
                }
            }
            return false;
        });
        // Common tags are forge: tags on 1.20.1.
        for (String key : List.copyOf(root.keySet())) {
            String value = root.get(key).getAsString();
            if (value.contains("#c:")) {
                root.addProperty(key, value.replace("#c:", "#forge:"));
            }
        }
        for (String[] entry : TRANSLATIONS) {
            root.addProperty(entry[0], "ja_jp".equals(locale) ? entry[2] : entry[1]);
        }
    }
}
