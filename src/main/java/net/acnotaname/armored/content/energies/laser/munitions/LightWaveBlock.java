package net.acnotaname.armored.content.energies.laser.munitions;

import com.simibubi.create.AllShapes;
import net.acnotaname.armored.index.ArmoredEntities;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.world.entity.EntityType;

public class LightWaveBlock extends LaserBlock
{
    public LightWaveBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    public EntityType<? extends LaserProjectile> getAssociatedEntityType()
    {
        return ArmoredEntities.LIGHT_WAVE_PROJECTILE.get();
    }

    @Override
    protected VoxelShaper makeShapes()
    {
        return new AllShapes.Builder(box(6, 8, -16, 10, 16, 32)).forDirectional();
    }
}
