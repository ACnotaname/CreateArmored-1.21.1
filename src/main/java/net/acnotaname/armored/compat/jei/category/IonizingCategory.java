package net.acnotaname.armored.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import net.acnotaname.armored.compat.jei.animations.AnimatedIonizer;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizingRecipe;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class IonizingCategory extends CreateRecipeCategory<IonizingRecipe>
{
    AnimatedIonizer ionizer = new AnimatedIonizer();

    public IonizingCategory(Info info)
    {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, IonizingRecipe recipe, IFocusGroup focuses)
    {
        addFluidSlot(builder, 36, 51, recipe.getFluidIngredients().getFirst());
        addFluidSlot(builder, 151, 51, recipe.getFluidResults().getFirst());
    }

    @Override
    protected void draw(IonizingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics gui, double mouseX, double mouseY)
    {
        ionizer.draw(gui, getBackground().getWidth() / 2 + 3, 34);
    }
}
