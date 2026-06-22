package net.acnotaname.armored.content.energies.laser.cannon;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.index.CBCShapes;

public class LaserEndBlock extends LaserCannonBaseBlock implements IBE<BigCannonEndBlockEntity>
{
    private final MapCodec<? extends DirectionalBlock> codec = simpleCodec(this::fromSelf);

    public LaserEndBlock(Properties properties, BigCannonMaterial cannonMaterial)
    {
        super(properties, cannonMaterial);
    }

    private LaserEndBlock fromSelf(BlockBehaviour.Properties properties)
    {
        return new LaserEndBlock(properties, this.getCannonMaterial());
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec()
    {
        return codec;
    }

    public boolean canConnectToSide(BlockState state, Direction dir)
    {
        return this.getFacing(state) == dir;
    }

    public Direction getFacing(BlockState state)
    {
        return super.getFacing(state).getOpposite();
    }

    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context)
    {
        return CBCShapes.CANNON_END.get(state.getValue(FACING));
    }

    @Override
    public CannonCastShape getCannonShape()
    {
        return CannonCastShape.CANNON_END;
    }

    @Override
    public BigCannonEnd getDefaultOpeningType()
    {
        return BigCannonEnd.CLOSED;
    }

    @Override
    public boolean isComplete(BlockState blockState)
    {
        return true;
    }

    @Override
    public Class<BigCannonEndBlockEntity> getBlockEntityClass()
    {
        return BigCannonEndBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BigCannonEndBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER_END.get();
    }
}
