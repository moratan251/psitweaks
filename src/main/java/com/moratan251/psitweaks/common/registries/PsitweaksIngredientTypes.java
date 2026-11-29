package com.moratan251.psitweaks.common.registries;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.recipe.EnchantedBookIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/** Psitweaks' custom recipe ingredients. Forge registers ingredient serializers with the recipe serializers. */
public final class PsitweaksIngredientTypes {
    public static final ResourceLocation ENCHANTED_BOOK_ID = Psitweaks.location("enchanted_book");

    private PsitweaksIngredientTypes() {
    }

    public static void register(IEventBus eventBus) {
        eventBus.addListener(PsitweaksIngredientTypes::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.RECIPE_SERIALIZERS)) {
            CraftingHelper.register(ENCHANTED_BOOK_ID, EnchantedBookIngredient.SERIALIZER);
        }
    }
}
