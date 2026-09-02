package net.acnotaname.armored.data;

import com.simibubi.create.api.data.recipe.StandardProcessingRecipeGen;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizingRecipe;
import net.acnotaname.armored.index.ArmoredRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public abstract class IonizingRecipeGen extends StandardProcessingRecipeGen<IonizingRecipe>
{
    public IonizingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String defaultNamespace)
    {
        super(output, registries, defaultNamespace);
    }

    @Override
    protected IRecipeTypeInfo getRecipeType()
    {
        return ArmoredRecipeTypes.IONIZING;
    }
}
