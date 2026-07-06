package net.acnotaname.armored.content.energies.laser.munitions;

import net.acnotaname.armored.data.BlockGlassingTransformationHandler;
import net.acnotaname.armored.network.ArmoredPacket;
import net.acnotaname.armored.network.ClientboundLaserExplodePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.remix.CustomExplosion;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;

import java.util.HashSet;
import java.util.Set;

public class LaserExplosion extends CustomExplosion.Impl
{
    private final Set<BlockPos> changedBlocks = new HashSet<>();
    private final ClientboundLaserExplodePacket.LaserType laserType;
    private int soundCooldown = 0;

    public LaserExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double toBlowX, double toBlowY, double toBlowZ, float blockRadius, float entityRadius, BlockInteraction interaction, ClientboundLaserExplodePacket.LaserType type)
    {
        super(level, source, damageSource, new CustomDamageCalculator(), toBlowX, toBlowY, toBlowZ, blockRadius, entityRadius, false, interaction);
        laserType = type;
    }

    public LaserExplosion(Level level, ClientboundLaserExplodePacket packet)
    {
        super(level, packet.asCBCExplodePacket());
        laserType = packet.explosionType();
    }

    //TODO Write a good version of this to reduce lag
    @Override
    public void explode()
    {
        super.explode();
        this.getToBlow().removeAll(this.getToBlow());
    }

    @Override
    protected void spawnParticles()
    {
        super.spawnParticles();
    }

    @Override
    public void editBlock(Level level, BlockPos pos, BlockState blockState, FluidState fluidState, float power)
    {
        if(CBCConfigs.server().munitions.projectilesChangeSurroundings.get() && !changedBlocks.contains(pos))
        {
            BlockState transformed = BlockGlassingTransformationHandler.transformBlock(blockState);
            if(transformed.isAir())
            {
                soundCooldown--;
                if(soundCooldown <= 0)
                {
                    soundCooldown = 10;
                    level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
                }
            }
            level.setBlock(pos, transformed, Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
            changedBlocks.add(pos);
        }
    }

    @Override
    public void sendExplosionToClient(ServerPlayer serverPlayer)
    {
        double distSqr = serverPlayer.distanceToSqr(this.x, this.y, this.z);
        if (distSqr < 10000)
        {
            float shake = Math.min(45, this.blockSize * Math.max(1 - (float)distSqr / 100, 0) * 4);
            CreateBigCannons.shakePlayerScreen(serverPlayer, new ScreenShakeEffect(0, shake, shake * 0.5F, shake * 0.5F, 1, 1, 1, this.x, this.y, this.z));
            Vec3 knockback = this.getHitPlayers().getOrDefault(serverPlayer, Vec3.ZERO);
            PacketDistributor.sendToPlayer(serverPlayer, new ArmoredPacket(new ClientboundLaserExplodePacket(this.x, this.y, this.z, this.blockSize, this.entitySize, this.getToBlow(), (float)knockback.x, (float)knockback.y, (float)knockback.z,laserType)));
        }
    }
}
