package net.acnotaname.armored.content.energies.plasma.ionizer;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.recipe.RecipeFinder;
import com.simibubi.create.foundation.recipe.trie.AbstractVariant;
import com.simibubi.create.foundation.recipe.trie.RecipeTrie;
import com.simibubi.create.foundation.recipe.trie.RecipeTrieFinder;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.acnotaname.armored.util.behaviour.FlowFilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public class IonizerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation
{
    private static final Object ionizingRecipesKey = new Object();
    private int capabilityMultiplier;

    FlowFilteringBehaviour filtering;
    SmartFluidTankBehaviour input;
    SmartFluidTankBehaviour output;
    EnergyStorage battery;


    public IonizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
        battery = new EnergyStorage(1000, 10 * capabilityMultiplier);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ArmoredBlockEntities.IONIZER.get(), (b, d) ->
        {
            if(d == null)
            {
                return new CombinedTankWrapper(b.input.getCapability(), b.output.getCapability());
            }
            if(d == Direction.DOWN)
            {
                return b.input.getCapability();
            }
            if(d == Direction.UP)
            {
                return b.output.getCapability();
            }
            return null;
        });
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ArmoredBlockEntities.IONIZER.get(), (b, d) ->
        {
            if(d == b.getBlockState().getValue(IonizerBlock.FACING).getOpposite() || d == null)
            {
                return b.battery;
            }
            return null;
        });
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours)
    {
        capabilityMultiplier = getBlockState().getBlock() instanceof IonizerBlock ionizerBlock ? ionizerBlock.getCapabilityMultiplier() : 1;

        filtering = new FlowFilteringBehaviour(this, new CenteredSideValueBoxTransform((b, d) -> Direction.Plane.HORIZONTAL.test(d) ? b.getValue(IonizerBlock.FACING) == d : false), 10 * capabilityMultiplier);
        behaviours.add(filtering);

        input = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, this, 1, 1000, false);
        output = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.OUTPUT, this, 1, 4000 * capabilityMultiplier - 1000, false);
        behaviours.add(input);
        behaviours.add(output);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket)
    {
        super.write(tag, registries, clientPacket);
        tag.put("Battery", battery.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket)
    {
        super.read(tag, registries, clientPacket);
        battery.deserializeNBT(registries, tag.get("Battery"));
    }

    @Override
    public void tick()
    {
        super.tick();

        FluidStack inputFluid = input.getPrimaryHandler().getFluid();
        if(isVirtual() || !level.isClientSide() && !inputFluid.isEmpty())
        {
            Recipe<?> recipe;
            try
            {
                RecipeTrie<?> trie = RecipeTrieFinder.get(ionizingRecipesKey, level, r -> r.value() instanceof IonizingRecipe);
                Set<AbstractVariant> availableVariants = RecipeTrie.getVariants(null, input.getCapability());
                List<Recipe<?>> recipes = (List<Recipe<?>>) trie.lookup(availableVariants);
                recipe = recipes.isEmpty() ? null : recipes.getFirst();
            }
            catch(ExecutionException e)
            {
                List<RecipeHolder<?>> recipes = RecipeFinder.get(ionizingRecipesKey, level, r -> r.value() instanceof IonizingRecipe);
                recipe = recipes.isEmpty() ? null : recipes.getFirst().value();
            }

            int inputAmount = filtering.getAmount();
            if((filtering.upTo || inputAmount <= inputFluid.getAmount()) && inputAmount <= battery.getEnergyStored() && recipe != null)
            {
                FluidStack recipeOutput = IonizingRecipe.apply((Recipe<RecipeInput>) recipe, input.getPrimaryHandler().drain(inputAmount, IFluidHandler.FluidAction.EXECUTE));
                battery.extractEnergy(recipeOutput.getAmount(), false);
                if(output.getPrimaryHandler().fill(recipeOutput, IFluidHandler.FluidAction.EXECUTE) < recipeOutput.getAmount())
                {
                    CreateBigCannons.handleCustomExplosion(level, new ShellExplosion(level, null, null, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), 5, 5, false, Explosion.BlockInteraction.DESTROY));
                }
            }
            notifyUpdate();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking)
    {
        return containedFluidTooltip(tooltip, isPlayerSneaking, level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition, Direction.UP)) && containedFluidTooltip(tooltip, isPlayerSneaking, level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition, Direction.DOWN));
    }
}
