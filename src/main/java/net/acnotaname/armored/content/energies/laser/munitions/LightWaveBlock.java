package net.acnotaname.armored.content.energies.laser.munitions;

import com.mojang.serialization.MapCodec;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.acnotaname.armored.index.ArmoredEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonProjectileBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.InertProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.IntegratedPropellantProjectile;

public class LightWaveBlock extends InertProjectileBlock implements IntegratedPropellantProjectile
{
    private static final MapCodec<ProjectileBlock> CODEC = simpleCodec(LaserBlock::new);

    private static final int INITIAL_POWER = 2;
    private static final int INITIAL_STRESS = 1;
    private static final int INITIAL_SPREAD = 2;

    private int chargePower;
    private int stressOnCannon;
    private int spread;

    public LightWaveBlock(BlockBehaviour.Properties properties)
    {
        super(properties);
        chargePower = INITIAL_POWER;
        stressOnCannon = INITIAL_STRESS;
        spread = INITIAL_SPREAD;
    }

    @Override
    public EntityType<? extends LaserProjectile> getAssociatedEntityType()
    {
        return ArmoredEntities.INERT_PROJECTILE.get();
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

    public void bumpChargePower()
    {
        setChargePower(chargePower + INITIAL_POWER);;
    }

    public void bumpStressOnCannon()
    {
        setStressOnCannon(stressOnCannon + INITIAL_STRESS);
    }

    public void bumpSpread()
    {
        setSpread(spread + INITIAL_SPREAD);
    }

    public void bumpAll()
    {
        bumpChargePower();
        bumpStressOnCannon();
        bumpSpread();
    }
}
