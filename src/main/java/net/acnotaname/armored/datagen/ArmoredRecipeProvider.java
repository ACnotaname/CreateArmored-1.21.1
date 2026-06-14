package net.acnotaname.armored.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ArmoredRecipeProvider extends RecipeProvider implements IConditionBuilder
{
    public ArmoredRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput)
    {
        /*ShapedRecipeBuilder.shaped()
                .pattern()
                .pattern()
                .pattern()
                .define()
                .unlockedBy().save(recipeOutput);*/

        //ShapelessRecipeBuilder.shapeless().requires().unlockedBy().save();
    }
}
