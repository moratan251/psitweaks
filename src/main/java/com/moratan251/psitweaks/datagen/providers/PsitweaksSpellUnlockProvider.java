package com.moratan251.psitweaks.datagen.providers;

import com.google.gson.JsonObject;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public class PsitweaksSpellUnlockProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public PsitweaksSpellUnlockProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "spell_unlocks");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Map<ResourceLocation, JsonObject> entries = new LinkedHashMap<>();

        spellUnlock(entries, "cocytus", "trick_cocytus", PsitweaksItems.PROGRAM_COCYTUS);
        spellUnlock(entries, "time_accelerate", "trick_time_accelerate", PsitweaksItems.PROGRAM_TIME_ACCELERATE);
        spellUnlock(entries, "flight", "trick_flight", PsitweaksItems.PROGRAM_FLIGHT);
        spellUnlock(entries, "phonon_maser", "trick_phonon_maser", PsitweaksItems.PROGRAM_PHONON_MASER);
        spellUnlock(entries, "meteor_line", "trick_meteor_line", PsitweaksItems.PROGRAM_METEOR_LINE);
        spellUnlock(entries, "dry_meteor", "trick_dry_meteor", PsitweaksItems.PROGRAM_DRY_METEOR);
        spellUnlock(entries, "supreme_infusion", "trick_supreme_infusion", PsitweaksItems.PROGRAM_SUPREME_INFUSION);
        spellUnlock(entries, "molecular_divider", "trick_molecular_divider", PsitweaksItems.PROGRAM_MOLECULAR_DIVIDER);
        if (com.moratan251.psitweaks.common.compat.MekanismCompat.RADIATION_INJECTION_ENABLED) {
            spellUnlock(entries, "radiation_injection", "trick_radiation_injection", PsitweaksItems.PROGRAM_RADIATION_INJECTION);
        }
        spellUnlock(entries, "radiation_filter", "trick_radiation_filter", PsitweaksItems.PROGRAM_RADIATION_FILTER);
        spellUnlock(entries, "cure_radiation", "trick_cure_radiation", PsitweaksItems.PROGRAM_CURE_RADIATION);
        spellUnlock(entries, "guillotine", "trick_guillotine", PsitweaksItems.PROGRAM_GUILLOTINE);
        spellUnlock(entries, "active_air_mine", "trick_active_air_mine", PsitweaksItems.PROGRAM_ACTIVE_AIR_MINE);
        spellUnlock(entries, "die_flex", "trick_die_flex", PsitweaksItems.PROGRAM_DIE_FLEX);
        spellUnlock(entries, "jump_flex", "trick_jump_flex", PsitweaksItems.PROGRAM_JUMP_FLEX);
        spellUnlock(entries, "switch_flex", "trick_switch_flex", PsitweaksItems.PROGRAM_SWITCH_FLEX);
        spellUnlock(entries, "material_mutation", "trick_material_mutation", PsitweaksItems.PROGRAM_MATERIAL_MUTATION);
        spellUnlock(entries, "mass_block_break", "trick_mass_block_break", PsitweaksItems.PROGRAM_MASS_BLOCK_BREAK);
        spellUnlock(entries, "mass_harvest", "trick_mass_harvest", PsitweaksItems.PROGRAM_MASS_HARVEST);
        spellUnlock(entries, "ender_chest", "trick_ender_chest", PsitweaksItems.PROGRAM_ENDER_CHEST);
        spellUnlock(entries, "chain_lightning", "trick_chain_lightning", PsitweaksItems.PROGRAM_CHAIN_LIGHTNING);
        spellUnlock(entries, "mine_genesis", "trick_mine_genesis", PsitweaksItems.PROGRAM_MINE_GENESIS);
        spellUnlock(entries, "dancing_blades", "trick_dancing_blades", PsitweaksItems.PROGRAM_DANCING_BLADES);
        spellUnlock(entries, "pseudo_meteor", "trick_pseudo_meteor", PsitweaksItems.PROGRAM_PSEUDO_METEOR);
        spellUnlock(entries, "burst", "trick_burst", PsitweaksItems.PROGRAM_BURST);
        spellUnlock(entries, "micro_black_hole", "trick_micro_black_hole", PsitweaksItems.PROGRAM_MICRO_BLACK_HOLE);
        spellUnlock(entries, "parade", "trick_parade", PsitweaksItems.PROGRAM_PARADE);
        spellUnlock(entries, "gram_demolition", "trick_gram_demolition", PsitweaksItems.PROGRAM_GRAM_DEMOLITION);
        // 領域魔法（今の 8 つ）: group 指定で spellgram_zone グループ全体も解禁対象にする（同じピースを指せる定義は 1 つだけ）
        spellUnlock(entries, "zone_magic", "trick_soak_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic", "spellgram_zone");
        spellUnlock(entries, "gravity_zone", "trick_gravity_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        spellUnlock(entries, "heat_zone", "trick_heat_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        spellUnlock(entries, "freeze_zone", "trick_freeze_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        spellUnlock(entries, "turbulence_zone", "trick_turbulence_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        spellUnlock(entries, "interference_zone", "trick_interference_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        spellUnlock(entries, "silence_zone", "trick_silence_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        spellUnlock(entries, "charged_zone", "trick_charged_zone", PsitweaksItems.PROGRAM_ZONE_MAGIC,
                Psitweaks.MOD_ID + ".unlock.zone_magic");
        // 新しい領域はそれぞれのプログラムで開く（ピースの定義がグループ spellgram_zone の定義より優先する）
        spellUnlock(entries, "acceleration_zone", "trick_acceleration_zone", PsitweaksItems.PROGRAM_ACCELERATION_ZONE);
        spellUnlock(entries, "deceleration_zone", "trick_deceleration_zone", PsitweaksItems.PROGRAM_DECELERATION_ZONE);
        spellUnlock(entries, "contamination_zone", "trick_contamination_zone", PsitweaksItems.PROGRAM_CONTAMINATION_ZONE);
        spellUnlock(entries, "decontamination", "trick_decontamination", PsitweaksItems.PROGRAM_DECONTAMINATION);
        // group 指定で idea_storage グループ全体を解禁対象にする(以下のピース単位定義はコマンド互換用)
        spellUnlock(entries, "idea_storage", "trick_idea_storage_view", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage", "idea_storage");

        // 統合前のコマンド ID は統合後のピースを指す(同じピースを指せる定義は1つだけ)
        spellUnlock(entries, "idea_storage_absorb_fe", "trick_idea_storage_deposit", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage");

        spellUnlock(entries, "idea_storage_supply_fe", "trick_idea_storage_withdraw", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage");

        spellUnlock(entries, "idea_storage_energy", "selector_idea_storage_amount", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage");
        spellUnlock(entries, "idea_storage_free_capacity", "selector_idea_storage_free_capacity", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage");
        spellUnlock(entries, "idea_storage_type_count", "selector_idea_storage_type_count", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage");
        spellUnlock(entries, "ideaspace_connector", "trick_ideaspace_connector", PsitweaksItems.PROGRAM_IDEA_STORAGE,
                Psitweaks.MOD_ID + ".unlock.idea_storage");

        CompletableFuture<?>[] futures = entries.entrySet().stream()
                .map(entry -> DataProvider.saveStable(output, entry.getValue(), pathProvider.json(entry.getKey())))
                .toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(futures);
    }

    @Override
    public String getName() {
        return "PsiTweaks spell unlocks";
    }

    private static void spellUnlock(Map<ResourceLocation, JsonObject> entries, String commandId, String piecePath,
                                    ItemLike unlockItem) {
        spellUnlock(entries, commandId, piecePath, unlockItem, Psitweaks.MOD_ID + ".unlock." + piecePath);
    }

    private static void spellUnlock(Map<ResourceLocation, JsonObject> entries, String commandId, String piecePath,
                                    ItemLike unlockItem, String unlockTag) {
        spellUnlock(entries, commandId, piecePath, unlockItem, unlockTag, null);
    }

    private static void spellUnlock(Map<ResourceLocation, JsonObject> entries, String commandId, String piecePath,
                                    ItemLike unlockItem, String unlockTag, @Nullable String groupPath) {
        JsonObject root = new JsonObject();

        root.addProperty("command_id", commandId);
        root.addProperty("piece", Psitweaks.location(piecePath).toString());
        root.addProperty("unlock_item", BuiltInRegistries.ITEM.getKey(unlockItem.asItem()).toString());
        root.addProperty("unlock_tag", unlockTag);
        if (groupPath != null) {
            root.addProperty("group", Psitweaks.location(groupPath).toString());
        }
        entries.put(Psitweaks.location(commandId), root);
    }
}
