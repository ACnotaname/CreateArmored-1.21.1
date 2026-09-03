package net.acnotaname.armored.data;

import net.acnotaname.armored.CreateArmored;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.material.Fluids;

import java.util.concurrent.CompletableFuture;

public class ArmoredIonizingRecipes extends IonizingRecipeGen
{
    public ArmoredIonizingRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, CreateArmored.MODID);
    }

    //GeneratedRecipe TEST = create("test", b -> b.require(Fluids.WATER, 1).output(Fluids.LAVA, 1));
}
