package net.acnotaname.armored.content.energies.laser.cannon;

import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechCTBehavior;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

public class LaserSlidingBreechCTBehavior extends SlidingBreechCTBehavior
{
    public LaserSlidingBreechCTBehavior(CTSpriteShiftEntry side, CTSpriteShiftEntry sideHole)
    {
        super(side, sideHole);
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face)
    {
        Block block = state.getBlock();
        if(block instanceof LaserCannonBlock cannonBlock)
        {
            block = other.getBlock();
            if (block instanceof LaserCannonBlock otherCannonBlock)
            {
                Direction dir = cannonBlock.getFacing(state);
                Direction.Axis axis = dir.getAxis();
                if(axis != otherCannonBlock.getFacing(other).getAxis())
                {
                    return false;
                }
                if(pos.distManhattan(otherPos) != 1)
                {
                    return false;
                }

                BlockPos diff = otherPos.subtract(pos);
                Direction otherDir = Direction.getNearest((float)diff.getX(), (float)diff.getY(), (float)diff.getZ());
                if (otherDir.getAxis() != axis)
                {
                    return false;
                }

                CannonCastShape shape = cannonBlock.getCannonShape();
                CannonCastShape otherShape = otherCannonBlock.getCannonShape();
                if(shape.diameter() <= otherShape.diameter() && shape.texturesCanConnect() && otherShape.texturesCanConnect())
                {
                    BlockEntity blockEntity = reader.getBlockEntity(pos);
                    BlockEntity otherBlockEntity = reader.getBlockEntity(otherPos);
                    if (blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
                    {
                        if (otherBlockEntity instanceof IBigCannonBlockEntity otherCannonBlockEntity)
                        {
                            return cannonBlockEntity.cannonBehavior().isConnectedTo(otherDir) || otherCannonBlockEntity.cannonBehavior().isConnectedTo(otherDir.getOpposite());
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public CTContext buildContext(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face, ContextRequirement requirement)
    {
        ConnectedTextureBehaviour.CTContext context = super.buildContext(reader, pos, state, face, requirement);
        Block block = state.getBlock();
        if(block instanceof LaserCannonBlock cannonBlock)
        {
            if(cannonBlock.getFacing(state).getAxisDirection() == Direction.AxisDirection.NEGATIVE)
            {
                boolean bool = context.up;
                context.up = context.down;
                context.down = bool;
            }
        }
        return context;
    }
}
