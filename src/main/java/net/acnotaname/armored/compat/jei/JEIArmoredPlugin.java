package net.acnotaname.armored.compat.jei;

import com.simibubi.create.compat.jei.*;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemScreen;
import com.simibubi.create.content.logistics.filter.AbstractFilterScreen;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerScreen;
import com.simibubi.create.content.trains.schedule.ScheduleScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IIngredientManager;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.compat.jei.category.IonizingCategory;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizingRecipe;
import net.acnotaname.armored.index.ArmoredBlocks;
import net.acnotaname.armored.index.ArmoredRecipeTypes;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class JEIArmoredPlugin implements IModPlugin
{
    private final List<CreateRecipeCategory<?>> armoredCategories = new ArrayList<>();
    private IIngredientManager ingredientManager;

    private void loadCategories()
    {
        armoredCategories.clear();

        armoredCategories.add(new CreateRecipeCategory.Builder<>(IonizingRecipe.class).addTypedRecipes(ArmoredRecipeTypes.IONIZING).catalyst(ArmoredBlocks.COPPER_IONIZER::get)
                .doubleItemIcon(ArmoredBlocks.COPPER_IONIZER.get(), ArmoredBlocks.PLATINUM_IONIZER.get()).emptyBackground(170, 103).build("ionizing", IonizingCategory::new));
    }

    @Override
    public ResourceLocation getPluginUid()
    {
        return CreateArmored.resource("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        loadCategories();
        registration.addRecipeCategories(armoredCategories.toArray(IRecipeCategory[]::new));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        ingredientManager = registration.getIngredientManager();
        armoredCategories.forEach(c -> c.registerRecipes(registration));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
    {
        armoredCategories.forEach(c -> c.registerCatalysts(registration));
    }

    /*@Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new BlueprintTransferHandler(), RecipeTypes.CRAFTING);
        registration.addUniversalRecipeTransferHandler(new StockKeeperTransferHandler(registration.getJeiHelpers()));
    }*/

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration)
    {
        registration.addGenericGuiContainerHandler(AbstractSimiContainerScreen.class, new SlotMover());

        /*registration.addGhostIngredientHandler(AbstractFilterScreen.class, new GhostIngredientHandler());
        registration.addGhostIngredientHandler(BlueprintScreen.class, new GhostIngredientHandler());
        registration.addGhostIngredientHandler(LinkedControllerScreen.class, new GhostIngredientHandler());
        registration.addGhostIngredientHandler(ScheduleScreen.class, new GhostIngredientHandler());
        registration.addGhostIngredientHandler(RedstoneRequesterScreen.class, new GhostIngredientHandler());
        registration.addGhostIngredientHandler(FactoryPanelSetItemScreen.class, new GhostIngredientHandler());

        registration.addGuiContainerHandler(StockKeeperRequestScreen.class, new StockKeeperGuiContainerHandler(ingredientManager));*/
    }
}
