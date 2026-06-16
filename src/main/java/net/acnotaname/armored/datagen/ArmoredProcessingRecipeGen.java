package net.acnotaname.armored.datagen;

import com.simibubi.create.api.data.recipe.BaseRecipeProvider;
import dev.eriksonn.aeronautics.neoforge.data.recipe.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ArmoredProcessingRecipeGen
{
    protected static List<BaseRecipeProvider> GENERATORS = new ArrayList<>();

    public static DataProvider registerAll(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        GENERATORS.add(new ArmoredPolishingRecipes(output, lookupProvider));
        GENERATORS.add(new ArmoredMixingRecipes(output, lookupProvider));
        GENERATORS.add(new ArmoredSequencedAssemblyRecipes(output, lookupProvider));

        return new DataProvider()
        {
            @Override
            public CompletableFuture<?> run(CachedOutput cachedOutput)
            {
                return CompletableFuture.allOf(GENERATORS.stream().map(gen -> gen.run(cachedOutput)).toArray(CompletableFuture[]::new));
            }

            @Override
            public String getName()
            {
                return "Armored's Processing Recipes";
            }
        };
    }
}
