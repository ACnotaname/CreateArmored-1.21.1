package net.acnotaname.armored.datagen;

import com.simibubi.create.api.data.recipe.SequencedAssemblyRecipeGen;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.index.ArmoredItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class ArmoredSequencedAssemblyRecipes extends SequencedAssemblyRecipeGen
{
    public ArmoredSequencedAssemblyRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, CreateArmored.MODID);
    }

    GeneratedRecipe FIBERGLASS = create("fiberglass", b -> b.require(Tags.Items.SANDS).transitionTo(ArmoredItems.UNPROCESSED_FIBERGLASS)
            .addStep(FillingRecipe::new, rb -> rb.require(Tags.Fluids.LAVA, 100))
            .addStep(DeployerApplicationRecipe::new, rb -> rb.require(Blocks.IRON_BARS))
            .addStep(PressingRecipe::new, rb -> rb)
            .addStep(FillingRecipe::new, rb -> rb.require(Tags.Fluids.WATER, 1000))
            .addStep(CuttingRecipe::new, rb -> rb)
            .loops(1)
            .addOutput(ArmoredItems.FIBERGLASS, 100));
}
