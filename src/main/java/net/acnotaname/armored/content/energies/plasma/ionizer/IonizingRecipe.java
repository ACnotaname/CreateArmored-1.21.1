package net.acnotaname.armored.content.energies.plasma.ionizer;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.acnotaname.armored.index.ArmoredRecipeTypes;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class IonizingRecipe extends StandardProcessingRecipe<RecipeInput>
{
    public IonizingRecipe(ProcessingRecipeParams params)
    {
        super(ArmoredRecipeTypes.IONIZING, params);
    }

    public static FluidStack apply(Recipe<RecipeInput> recipe, FluidStack input)
    {
        FluidStack output = FluidStack.EMPTY;
        if(recipe instanceof IonizingRecipe ionizingRecipe)
        {
            SizedFluidIngredient fluidIngredient = ionizingRecipe.fluidIngredients.getFirst();
            FluidStack fluidResult = ionizingRecipe.fluidResults.getFirst();
            output = new FluidStack(fluidResult.getFluid(), 0);
            while(!input.isEmpty())
            {
                if(fluidIngredient.test(input))
                {
                    input.shrink(fluidIngredient.amount());
                    output.grow(fluidResult.getAmount());
                }
            }
        }
        return output;
    }

    @Override
    protected int getMaxInputCount()
    {
        return 0;
    }

    @Override
    protected int getMaxOutputCount()
    {
        return 0;
    }

    @Override
    protected int getMaxFluidInputCount()
    {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount()
    {
        return 1;
    }

    @Override
    public boolean matches(RecipeInput recipeInput, Level level)
    {
        return false;
    }
}
