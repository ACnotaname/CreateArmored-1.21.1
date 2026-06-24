package net.acnotaname.armored.content.energies.laser.munitions;

import net.acnotaname.armored.index.ArmoredEntities;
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
}
