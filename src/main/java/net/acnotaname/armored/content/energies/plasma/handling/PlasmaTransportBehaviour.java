package net.acnotaname.armored.content.energies.plasma.handling;

import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.acnotaname.armored.index.ArmoredTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public abstract class PlasmaTransportBehaviour extends FluidTransportBehaviour
{
    public PlasmaTransportBehaviour(SmartBlockEntity be)
    {
        super(be);
    }

    @Override
    public boolean canPullFluidFrom(FluidStack fluid, BlockState state, Direction direction)
    {
        return fluid.is(ArmoredTags.Fluids.PLASMA);
    }
}
