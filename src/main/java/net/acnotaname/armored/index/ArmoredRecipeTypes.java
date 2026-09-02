package net.acnotaname.armored.index;

import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizingRecipe;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public enum ArmoredRecipeTypes implements IRecipeTypeInfo, StringRepresentable
{
    IONIZING(IonizingRecipe::new);

    public final ResourceLocation id;
    private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializerEntry;
    private final DeferredHolder<RecipeType<?>, RecipeType<?>> typeEntry;

    ArmoredRecipeTypes(StandardProcessingRecipe.Factory<?> processingFactory)
    {
        String name = Lang.asId(name());
        id = CreateArmored.resource(name);
        serializerEntry = Registers.RECIPE_SERIALIZER_REGISTER.register(name, () -> new StandardProcessingRecipe.Serializer<>(processingFactory));
        typeEntry = Registers.RECIPE_TYPE_REGISTER.register(name, () -> RecipeType.simple(id));
    }

    public static void register(IEventBus modEventBus)
    {
        Registers.RECIPE_SERIALIZER_REGISTER.register(modEventBus);
        Registers.RECIPE_TYPE_REGISTER.register(modEventBus);
    }

    @Override
    public ResourceLocation getId()
    {
        return id;
    }

    @Override
    public <T extends RecipeSerializer<?>> T getSerializer()
    {
        return (T) serializerEntry.get();
    }

    @Override
    public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType()
    {
        return (RecipeType<R>) typeEntry.get();
    }

    @Override
    public String getSerializedName()
    {
        return id.toString();
    }

    private static class Registers
    {
        private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZER_REGISTER = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, CreateArmored.MODID);
        private static final DeferredRegister<RecipeType<?>> RECIPE_TYPE_REGISTER = DeferredRegister.create(Registries.RECIPE_TYPE, CreateArmored.MODID);
    }
}
