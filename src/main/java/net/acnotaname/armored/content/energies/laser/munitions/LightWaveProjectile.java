package net.acnotaname.armored.content.energies.laser.munitions;

import net.acnotaname.armored.index.ArmoredBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;

public class LightWaveProjectile extends LaserProjectile
{
    public LightWaveProjectile(EntityType<? extends AbstractBigCannonProjectile> type, Level level)
    {
        super(type, level);
    }

    @Override
    public BlockState getRenderedBlockState()
    {
        return ArmoredBlocks.LIGHT_WAVE_PROJECTILE.getDefaultState().setValue(LaserBlock.COLOR, LaserBlock.LaserColor.byColor(entityData.get(COLOR))).setValue(BlockStateProperties.FACING, Direction.NORTH);
    }
}
