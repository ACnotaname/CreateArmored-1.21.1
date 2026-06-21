package net.acnotaname.armored.content.energies.laser;

import com.mojang.serialization.MapCodec;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.acnotaname.armored.index.ArmoredEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.InertProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;

public class LaserBlock extends InertProjectileBlock
{
    private  static final MapCodec<ProjectileBlock> CODEC = simpleCodec(LaserBlock::new);

    public LaserBlock(Properties properties)
    {
        super(properties);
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
    public BlockEntityType<? extends FuzedBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER_BLOCK.get();
    }
}
