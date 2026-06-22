package net.acnotaname.armored.content.energies.laser.cannon;

import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

import javax.annotation.Nullable;

public class LaserSlidingBreechBlock extends DirectionalAxisKineticBlock implements IBE<SlidingBreechBlockEntity>, LaserCannonBlock
{

    private final BigCannonMaterial material;

    public LaserSlidingBreechBlock(Properties properties, BigCannonMaterial cannonMaterial)
    {
        super(properties.pushReaction(PushReaction.BLOCK));
        this.material = cannonMaterial;
    }

    @Override
    public BigCannonMaterial getCannonMaterial()
    {
        return this.material;
    }

    @Override
    public Direction getFacing(BlockState blockState)
    {
        return blockState.getValue(FACING);
    }

    @Override
    public CannonCastShape getCannonShape()
    {
        return CannonCastShape.SLIDING_BREECH;
    }

    @Override
    public boolean isComplete(BlockState blockState)
    {
        return true;
    }

    @Override
    public BigCannonEnd getOpeningType(@Nullable Level level, BlockState state, BlockPos pos)
    {
        if(level != null)
        {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if(blockEntity instanceof SlidingBreechBlockEntity breech)
            {
                return breech.getOpeningType();
            }
        }
        return BigCannonEnd.OPEN;
    }

    @Override
    public BigCannonEnd getOpeningType(MountedBigCannonContraption contraption, BlockState state, BlockPos pos)
    {
        BlockEntity blockEntity = contraption.presentBlockEntities.get(pos);
        if(blockEntity instanceof SlidingBreechBlockEntity breech)
        {
            return breech.getOpeningType();
        }
        else
        {
            return BigCannonEnd.OPEN;
        }
    }

    @Override
    public BigCannonEnd getDefaultOpeningType()
    {
        return BigCannonEnd.CLOSED;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Direction facing = context.getNearestLookingDirection().getOpposite();
        Direction horizontal = context.getHorizontalDirection();
        return this.defaultBlockState().setValue(FACING, facing).setValue(AXIS_ALONG_FIRST_COORDINATE, horizontal.getAxis() == Direction.Axis.Z);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context)
    {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context)
    {
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!level.isClientSide)
        {
            this.onRemoveCannon(state, level, pos, newState, isMoving);
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public Class<SlidingBreechBlockEntity> getBlockEntityClass()
    {
        return SlidingBreechBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SlidingBreechBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER_SLIDING_BREECH.get();
    }
}
