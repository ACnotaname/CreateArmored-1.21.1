package net.acnotaname.armored.content.energies.laser.munitions;

import com.mojang.serialization.MapCodec;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.acnotaname.armored.index.ArmoredEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonProjectileBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.InertProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;

public class LaserBlock extends InertProjectileBlock
{
    private static final MapCodec<ProjectileBlock<?>> CODEC = simpleCodec(LaserBlock::new);

    public static final IntegerProperty TO_BUMP = IntegerProperty.create("to_bump", 0, 10);

    public LaserBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(this.defaultBlockState().setValue(TO_BUMP, 0));
    }

    @Override
    public EntityType<? extends LaserProjectile> getAssociatedEntityType()
    {
        return ArmoredEntities.LASER_PROJECTILE.get();
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec()
    {
        return CODEC;
    }

    @Override
    public BlockEntityType<? extends BigCannonProjectileBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER_PROJECTILE.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(TO_BUMP);
    }

    public static BlockState bump(BlockState state)
    {
        int value = state.getValue(TO_BUMP) + 1 < 11 ? state.getValue(TO_BUMP) + 1 : state.getValue(TO_BUMP);
        return state.setValue(TO_BUMP, value);
    }
}
