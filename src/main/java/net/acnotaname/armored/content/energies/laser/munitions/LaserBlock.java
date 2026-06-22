package net.acnotaname.armored.content.energies.laser.munitions;

import com.mojang.serialization.MapCodec;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.acnotaname.armored.index.ArmoredEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.InertProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.IntegratedPropellantProjectile;

public class LaserBlock extends InertProjectileBlock implements IntegratedPropellantProjectile
{
    private static final MapCodec<ProjectileBlock> CODEC = simpleCodec(LaserBlock::new);

    private int chargePower = 2;
    private int stressOnCannon = 1;
    private int spread = 2;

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

    @Override
    public float getChargePower()
    {
        return chargePower;
    }

    @Override
    public float getStressOnCannon()
    {
        return stressOnCannon;
    }

    @Override
    public float getSpread()
    {
        return spread;
    }

    public void setChargePower(int chargePower)
    {
        this.chargePower = chargePower;
    }

    public void setStressOnCannon(int stressOnCannon)
    {
        this.stressOnCannon = stressOnCannon;
    }

    public void setSpread(int spread)
    {
        this.spread = spread;
    }
}
