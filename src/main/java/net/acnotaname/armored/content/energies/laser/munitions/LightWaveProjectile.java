package net.acnotaname.armored.content.energies.laser.munitions;

import com.mojang.datafixers.util.Pair;
import net.acnotaname.armored.index.ArmoredBlocks;
import net.acnotaname.armored.network.ClientboundLaserExplodePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.munitions.ProjectileContext;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.remix.CustomExplosion;

import java.util.Collection;
import java.util.Set;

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

    @Override
    protected Pair<Set<BlockPos>, ImpactResult.KinematicOutcome> getBrokenBlocksAndPenetration(ProjectileContext projectileContext, Vec3 hitLoc, double momentum)
    {
        Pair<Set<BlockPos>, ImpactResult.KinematicOutcome> pair = super.getBrokenBlocksAndPenetration(projectileContext, hitLoc, momentum);
        return new Pair<>(pair.getFirst(), pair.getSecond() == ImpactResult.KinematicOutcome.PENETRATE ? ImpactResult.KinematicOutcome.BOUNCE : pair.getSecond());
    }

    @Override
    public LaserExplosion getExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double toBlowX, double toBlowY, double toBlowZ, float blockRadius, float entityRadius, Explosion.BlockInteraction interaction, Set<BlockPos> alreadyChanged)
    {
        return new LaserExplosion(level, source, damageSource, toBlowX, toBlowY, toBlowZ, blockRadius, entityRadius, interaction, ClientboundLaserExplodePacket.LaserType.LIGHT_WAVE, alreadyChanged);
    }

    @Override
    public @NotNull EntityDimensions getDimensions(Pose pose)
    {
        return super.getDimensions(pose)/*.scale((float) (1 - (1.0 / 54.0) * (this.getProjectileMass() - 2)))*/.scale(3, 0.5F);
    }
}
