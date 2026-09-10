package net.acnotaname.armored.content.energies.plasma.handling;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

public class PlasmaPumpBlockEntity extends PumpBlockEntity
{
    public PlasmaPumpBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state)
    {
        super(typeIn, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours)
    {
        behaviours.add(new PlasmaPumpFluidTransferBehaviour(this));
    }

    class PlasmaPumpFluidTransferBehaviour extends PlasmaTransportBehaviour
    {

        public PlasmaPumpFluidTransferBehaviour(SmartBlockEntity be)
        {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction)
        {
            return isSideAccessible(direction);
        }

        @Override
        public void tick()
        {
            super.tick();
            for(Map.Entry<Direction, PipeConnection> entry : interfaces.entrySet())
            {
                boolean pull = isPullingOnSide(isFront(entry.getKey()));
                Couple<Float> pressure = entry.getValue().getPressure();
                pressure.set(pull, Math.abs(getSpeed()));
                pressure.set(!pull, 0f);
            }
        }

        @Override
        public AttachmentTypes getRenderedRimAttachment(BlockAndTintGetter world, BlockPos pos, BlockState state, Direction direction)
        {
            AttachmentTypes attachment = super.getRenderedRimAttachment(world, pos, state, direction);
            if (attachment == AttachmentTypes.RIM)
            {
                return AttachmentTypes.NONE;
            }
            return attachment;
        }
    }
}
