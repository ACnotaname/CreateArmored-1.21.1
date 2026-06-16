package net.acnotaname.armored.datagen;

import com.simibubi.create.api.data.recipe.PolishingRecipeGen;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.item.ArmoredItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ArmoredPolishingRecipes extends PolishingRecipeGen
{
    public ArmoredPolishingRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, CreateArmored.MODID);
    }

    GeneratedRecipe CORALINE_AMETHYST = create(ArmoredItems.CORALINE_AMETHYST::get, b -> b.output(ArmoredItems.POLISHED_CORALINE_AMETHYST));
}
