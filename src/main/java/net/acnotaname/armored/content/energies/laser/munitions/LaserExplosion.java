package net.acnotaname.armored.content.energies.laser.munitions;

import net.acnotaname.armored.data.BlockGlassingTransformationHandler;
import net.acnotaname.armored.network.ArmoredPacket;
import net.acnotaname.armored.network.ClientboundLaserExplodePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.multiloader.NetworkPlatform;
import rbasamoyai.createbigcannons.network.ClientboundCBCExplodePacket;
import rbasamoyai.createbigcannons.remix.CustomExplosion;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;

import java.util.HashSet;
import java.util.Set;

public class LaserExplosion extends CustomExplosion.Impl
{
    private final Set<BlockPos> changedBlocks = new HashSet<>();

    public LaserExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double toBlowX, double toBlowY, double toBlowZ, float blockRadius, float entityRadius, BlockInteraction interaction)
    {
        super(level, source, damageSource, new CustomDamageCalculator(), toBlowX, toBlowY, toBlowZ, blockRadius, entityRadius, false, interaction);
    }

    public LaserExplosion(Level level, ClientboundLaserExplodePacket packet)
    {
        super(level, packet.asCBCExplodePacket());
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
            level.setBlock(pos, transformed, 11);
            changedBlocks.add(pos);
        }
    }

    @Override
    public void sendExplosionToClient(ServerPlayer serverPlayer)
    {
        double distSqr = serverPlayer.distanceToSqr(this.x, this.y, this.z);
        if (distSqr < (double)10000.0F)
        {
            float f = Math.max(1.0F - (float)distSqr / 100.0F, 0.0F);
            float f1 = this.blockSize * f;
            float shake = Math.min(45.0F, f1 * 4.0F);
            CreateBigCannons.shakePlayerScreen(serverPlayer, new ScreenShakeEffect(0, shake, shake * 0.5F, shake * 0.5F, 1.0F, 1.0F, 1.0F, this.x, this.y, this.z));
            Vec3 knockback = this.getHitPlayers().getOrDefault(serverPlayer, Vec3.ZERO);
            ClientboundLaserExplodePacket packet = new ClientboundLaserExplodePacket(this.x, this.y, this.z, this.blockSize, this.entitySize, this.getToBlow(), (float)knockback.x, (float)knockback.y, (float)knockback.z, ClientboundLaserExplodePacket.LaserType.LASER);
            PacketDistributor.sendToPlayer(serverPlayer, new ArmoredPacket(packet));
            //NetworkPlatform.sendToClientPlayer(new ClientboundLaserExplodePacket(this.x, this.y, this.z, this.blockSize, this.entitySize, this.getToBlow(), (float)knockback.x, (float)knockback.y, (float)knockback.z, ClientboundLaserExplodePacket.LaserType.LASER), serverPlayer);
        }
    }
}
