package com.moratan251.psitweaks.common.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.moratan251.psitweaks.common.registries.PsitweaksIngredientTypes;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * An enchanted book that stores {@code enchantment} at any level, whatever else it stores. Vanilla and Forge
 * ingredients can only match a book's enchantments exactly. In JSON:
 * {@code {"type": "psitweaks:enchanted_book", "enchantment": "minecraft:loyalty"}}.
 */
public class EnchantedBookIngredient extends AbstractIngredient {
    public static final IIngredientSerializer<EnchantedBookIngredient> SERIALIZER = new Serializer();

    private final Enchantment enchantment;

    public EnchantedBookIngredient(Enchantment enchantment) {
        super(books(enchantment));
        this.enchantment = enchantment;
    }

    /** A book for each level, for recipe viewers to cycle through. */
    private static Stream<Ingredient.Value> books(Enchantment enchantment) {
        return IntStream.rangeClosed(enchantment.getMinLevel(), enchantment.getMaxLevel())
                .mapToObj(level -> new Ingredient.ItemValue(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level))));
    }

    public Enchantment enchantment() {
        return enchantment;
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        return stack != null && stack.is(Items.ENCHANTED_BOOK)
                && EnchantmentHelper.getEnchantments(stack).getOrDefault(enchantment, 0) > 0;
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public JsonElement toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", PsitweaksIngredientTypes.ENCHANTED_BOOK_ID.toString());
        json.addProperty("enchantment", id(enchantment).toString());
        return json;
    }

    private static ResourceLocation id(Enchantment enchantment) {
        ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
        if (id == null) {
            throw new IllegalStateException("Unregistered enchantment: " + enchantment);
        }
        return id;
    }

    private static EnchantedBookIngredient of(ResourceLocation id) {
        Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(id);
        if (enchantment == null) {
            throw new JsonSyntaxException("Unknown enchantment '" + id + "'");
        }
        return new EnchantedBookIngredient(enchantment);
    }

    private static final class Serializer implements IIngredientSerializer<EnchantedBookIngredient> {
        @Override
        public EnchantedBookIngredient parse(FriendlyByteBuf buffer) {
            return of(buffer.readResourceLocation());
        }

        @Override
        public EnchantedBookIngredient parse(JsonObject json) {
            return of(new ResourceLocation(GsonHelper.getAsString(json, "enchantment")));
        }

        @Override
        public void write(FriendlyByteBuf buffer, EnchantedBookIngredient ingredient) {
            buffer.writeResourceLocation(id(ingredient.enchantment));
        }
    }
}
