package net.acnotaname.armored.datagen;

import com.simibubi.create.api.data.recipe.MixingRecipeGen;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionFluids;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.index.ArmoredItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ArmoredMixingRecipes extends MixingRecipeGen
{
    public ArmoredMixingRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, CreateArmored.MODID);
    }

    GeneratedRecipe CORALINE_AMETHYST = create("amethyst", b -> b.require(Items.AMETHYST_SHARD).require(PropulsionFluids.CORAL.get(), 1000).output(ArmoredItems.CORALINE_AMETHYST));
}
