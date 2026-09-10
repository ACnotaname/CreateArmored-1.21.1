package net.acnotaname.armored.data;

import dev.propulsionteam.propulsionsimulated.registries.PropulsionFluids;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.index.ArmoredFluids;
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

    GeneratedRecipe OXYGEN_PLASMA = create("oxygen_plasma", b -> b.require(PropulsionFluids.OXIDIZER.get(), 1).output(ArmoredFluids.OXYGEN_PLASMA.get(), 1));
    GeneratedRecipe CORAL_PLASMA = create("coral_plasma", b -> b.require(PropulsionFluids.CORAL.get(), 1).output(ArmoredFluids.CORAL_PLASMA.get(), 1));
    GeneratedRecipe ECM_PLASMA = create("ecm_plasma", b -> b.require(Fluids.WATER, 1).output(ArmoredFluids.ECM_PLASMA.get(), 1));
}
