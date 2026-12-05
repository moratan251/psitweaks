package com.moratan251.psitweaks.common.tile.machine;

import com.moratan251.psitweaks.client.jei.PsitweaksMekanismJeiRecipeTypes;
import com.moratan251.psitweaks.common.handler.MekanismMaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import java.util.List;
import java.util.function.Predicate;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.api.recipes.basic.BasicInjectingRecipe;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.InputRecipeCache;
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class MaterialMutatorBlockEntity extends TileEntityAdvancedElectricMachine {
    private static final int BASE_TICKS_REQUIRED = 200;
    /** 変成 1 回分（2000 mB）に少し余裕を足した量。 */
    public static final long CHEMICAL_TANK_CAPACITY = 2_010L;
    /**
     * 変成中に毎 tick 使う気化サイオニックエコー（mB）。200 tick で 2000 mB。
     * 速度アップグレードで時間が縮むと 1 tick あたりの量が増え、1 回分の合計は変わらない。
     */
    private static final long ECHO_PER_TICK = 10L;

    public MaterialMutatorBlockEntity(BlockPos pos, BlockState state) {
        super(PsitweaksMekanismBlocks.MATERIAL_MUTATOR, pos, state, BASE_TICKS_REQUIRED);
    }

    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener recipeCacheListener, IContentsListener recipeCacheUnpauseListener, IContentsListener chemicalTankListener) {
        ChemicalTankHelper builder = ChemicalTankHelper.forSideWithConfig(this);
        Predicate<ChemicalStack> validInput = chemicalStack -> chemicalStack.is(MekanismMaterialMutationRecipeHandler.getPsionicEchoChemical());
        chemicalTank = BasicChemicalTank.createModern(
                CHEMICAL_TANK_CAPACITY,
                (chemicalStack, automationType) -> allowExtractingChemical() || automationType != AutomationType.EXTERNAL,
                (chemicalStack, automationType) -> validInput.test(chemicalStack),
                validInput,
                chemicalTankListener
        );
        builder.addTank(chemicalTank);
        return builder.build();
    }

    @Override
    public IMekanismRecipeTypeProvider<mekanism.api.recipes.vanilla_input.SingleItemChemicalRecipeInput, ItemStackChemicalToItemStackRecipe, InputRecipeCache.ItemChemical<ItemStackChemicalToItemStackRecipe>> getRecipeType() {
        return MekanismRecipeType.INJECTING;
    }

    @Override
    public IRecipeViewerRecipeType<ItemStackChemicalToItemStackRecipe> recipeViewerType() {
        return PsitweaksMekanismJeiRecipeTypes.MATERIAL_MUTATOR;
    }

    @Override
    public ItemStackChemicalToItemStackRecipe getRecipe(int cacheIndex) {
        return findFirstRecipe(itemInputHandler.getInput(), chemicalInputHandler.getInput());
    }

    @Override
    public ItemStackChemicalToItemStackRecipe findFirstRecipe(ItemStack inputA, ChemicalStack inputB) {
        MekanismMaterialMutationRecipeHandler.MachineRecipe recipe = MekanismMaterialMutationRecipeHandler.findFirstMachineRecipe(inputA, inputB, isClientSide());
        return recipe == null ? null : asMekanismRecipe(recipe);
    }

    @Override
    public boolean containsRecipeAB(ItemStack inputA, ChemicalStack inputB) {
        if (inputA.isEmpty()) {
            return MekanismMaterialMutationRecipeHandler.containsMachineRecipeChemical(inputB, isClientSide());
        } else if (inputB.isEmpty()) {
            return true;
        }
        return MekanismMaterialMutationRecipeHandler.findFirstMachineRecipe(inputA, inputB, isClientSide()) != null;
    }

    @Override
    public boolean containsRecipeBA(ItemStack inputA, ChemicalStack inputB) {
        if (inputB.isEmpty()) {
            return MekanismMaterialMutationRecipeHandler.containsMachineRecipeInput(inputA, isClientSide());
        } else if (inputA.isEmpty()) {
            return true;
        }
        return MekanismMaterialMutationRecipeHandler.findFirstMachineRecipe(inputA, inputB, isClientSide()) != null;
    }

    @Override
    public boolean containsRecipeA(ItemStack input) {
        return MekanismMaterialMutationRecipeHandler.containsMachineRecipeInput(input, isClientSide());
    }

    @Override
    public boolean containsRecipeB(ChemicalStack input) {
        return MekanismMaterialMutationRecipeHandler.containsMachineRecipeChemical(input, isClientSide());
    }

    @Override
    public CachedRecipe<ItemStackChemicalToItemStackRecipe> createNewCachedRecipe(ItemStackChemicalToItemStackRecipe recipe, int cacheIndex) {
        CachedRecipe<ItemStackChemicalToItemStackRecipe> cachedRecipe = super.createNewCachedRecipe(recipe, cacheIndex);
        if (recipe instanceof TimedInjectingRecipe timedRecipe) {
            cachedRecipe.setRequiredTicks(() -> getScaledRecipeTime(timedRecipe.processingTime()));
        }
        return cachedRecipe;
    }

    public static List<ItemStackChemicalToItemStackRecipe> getAllMutationMachineRecipes(Level level) {
        return MekanismMaterialMutationRecipeHandler.getAllMachineRecipes().stream()
                .map(MaterialMutatorBlockEntity::asMekanismRecipe)
                .map(recipe -> (ItemStackChemicalToItemStackRecipe) recipe)
                .toList();
    }

    public static List<RecipeHolder<ItemStackChemicalToItemStackRecipe>> getAllMutationMachineRecipeHolders(Level level) {
        return getAllMutationMachineRecipeHolders();
    }

    /**
     * JEI・EMI（クライアント）に出すレシピ。表はサーバーのデータパックから読むので、サーバーから送られたもの
     * （{@link MekanismMaterialMutationRecipeHandler#getClientMachineRecipes}）を使う。専用サーバーにつないだクライアントでも入る。
     */
    public static List<RecipeHolder<ItemStackChemicalToItemStackRecipe>> getAllMutationMachineRecipeHolders() {
        return MekanismMaterialMutationRecipeHandler.getClientMachineRecipes().stream()
                .map(recipe -> new RecipeHolder<ItemStackChemicalToItemStackRecipe>(recipe.id(), asMekanismRecipe(recipe)))
                .toList();
    }

    /** 変成機のレシピにかかる時間（tick、アップグレードなし）。 */
    public static int recipeTicks(ItemStackChemicalToItemStackRecipe recipe) {
        return recipe instanceof TimedInjectingRecipe timed ? timed.processingTime() : BASE_TICKS_REQUIRED;
    }

    private static TimedInjectingRecipe asMekanismRecipe(MekanismMaterialMutationRecipeHandler.MachineRecipe recipe) {
        return new TimedInjectingRecipe(
                IngredientCreatorAccess.item().from(recipe.input(), recipe.inputCount()),
                IngredientCreatorAccess.chemicalStack().fromHolder(MekanismMaterialMutationRecipeHandler.getPsionicEchoChemicalHolder(), ECHO_PER_TICK),
                recipe.output(),
                true,
                recipe.time()
        );
    }

    /** クライアント側の機械か（スロットの判定はサーバーから送られた表で行う）。 */
    private boolean isClientSide() {
        return level != null && level.isClientSide;
    }

    private int getScaledRecipeTime(int recipeTime) {
        long base = Math.max(1L, baseTicksRequired);
        long current = Math.max(1L, ticksRequired);
        long scaled = recipeTime * current;
        long roundedUp = (scaled + base - 1L) / base;
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, roundedUp));
    }

    private static class TimedInjectingRecipe extends BasicInjectingRecipe {
        private final int processingTime;

        private TimedInjectingRecipe(mekanism.api.recipes.ingredients.ItemStackIngredient itemInput,
                                     mekanism.api.recipes.ingredients.ChemicalStackIngredient chemicalInput,
                                     ItemStack output,
                                     boolean perTickUsage,
                                     int processingTime) {
            super(itemInput, chemicalInput, output, perTickUsage);
            this.processingTime = processingTime;
        }

        private int processingTime() {
            return processingTime;
        }
    }
}
