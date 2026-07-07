package net.acnotaname.armored.content.energies.laser.munitions;

import net.acnotaname.armored.data.BlockGlassingTransformationHandler;
import net.acnotaname.armored.network.ArmoredPacket;
import net.acnotaname.armored.network.ClientboundLaserExplodePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.remix.CustomExplosion;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;

import java.util.*;

public class LaserExplosion extends CustomExplosion.Impl
{
    private final ClientboundLaserExplodePacket.LaserType laserType;
    private final Set<BlockPos> changedBlocks = new HashSet<>();
    private int soundCooldown = 0;

    public LaserExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double toBlowX, double toBlowY, double toBlowZ, float blockRadius, float entityRadius, BlockInteraction interaction, ClientboundLaserExplodePacket.LaserType type, Set<BlockPos> alreadyChanged)
    {
        super(level, source, damageSource, new CustomDamageCalculator(), toBlowX, toBlowY, toBlowZ, blockRadius, entityRadius, false, interaction);
        laserType = type;
        changedBlocks.addAll(alreadyChanged);
    }

    public LaserExplosion(Level level, ClientboundLaserExplodePacket packet)
    {
        super(level, packet.asCBCExplodePacket());
        laserType = packet.explosionType();
    }

    public Set<BlockPos> getChangedBlocks()
    {
        return new HashSet<>(changedBlocks);
    }

    @Override
    public void explode()
    {
        super.explode();
        this.getToBlow().removeAll(this.getToBlow());
        /*ExplosionDamageCalculator damageCalculator = new CustomDamageCalculator();
        this.level.gameEvent(this.getDirectSourceEntity(), GameEvent.EXPLODE, new Vec3(this.x, this.y, this.z));

        for(int i = 0; i < 16; i++)
        {
            for(int j = 0; j < 16; j++)
            {
                for(int k = 0; k < 16; k++)
                {
                    if(i == 0 || i == 15 || j == 0 || j == 15 || k == 0 || k == 15)
                    {
                        double xMod = (i / 15.0 * 2.0F - 1.0F);
                        double yMod = (j / 15.0 * 2.0F - 1.0F);
                        double zMod = (k / 15.0 * 2.0F - 1.0F);
                        double diagonal = Math.sqrt(xMod * xMod + yMod * yMod + zMod * zMod);
                        xMod /= diagonal;
                        yMod /= diagonal;
                        zMod /= diagonal;

                        float area = this.blockSize * (0.7F + this.level.random.nextFloat() * 0.6F);
                        double x = this.x;
                        double y = this.y;
                        double z = this.z;

                        for(float f = 0.3F; area > 0; area -= 0.225F)
                        {
                            BlockPos blockPos = BlockPos.containing(x, y, z);
                            BlockState blockState = this.level.getBlockState(blockPos);
                            FluidState fluidState = this.level.getFluidState(blockPos);
                            if(!this.level.isInWorldBounds(blockPos))
                            {
                                break;
                            }

                            Optional<Float> optional = damageCalculator.getBlockExplosionResistance(this, this.level, blockPos, blockState, fluidState);
                            if(optional.isPresent())
                            {
                                float power = optional.get();
                                if(this.canDamageTerrain)
                                {
                                    editBlock(level, blockPos, blockState, fluidState, power);
                                }
                                area -= (power + f) * f;
                            }

                            x += xMod * f;
                            y += yMod * f;
                            z += zMod * f;
                        }
                    }
                }
            }
        }

        double diameter = this.getEntityRadius() * 2;
        int minX = Mth.floor(this.x - diameter - 1);
        int maxX = Mth.floor(this.x + diameter + 1);
        int minY = Mth.floor(this.y - diameter - 1);
        int maxY = Mth.floor(this.y + diameter + 1);
        int minZ = Mth.floor(this.z - diameter - 1);
        int maxZ = Mth.floor(this.z + diameter + 1);
        List<Entity> entities = this.level.getEntities(this.getDirectSourceEntity(), new AABB(minX, minY, minZ, maxX, maxY, maxZ));
        EventHooks.onExplosionDetonate(this.level, this, entities, diameter);
        Vec3 position = this.center();

        for(Entity entity : entities)
        {
            if(!entity.ignoreExplosion(this))
            {
                double distanceMod = Math.sqrt(entity.distanceToSqr(position)) / diameter;
                if(distanceMod <= 1)
                {
                    double distanceX = entity.getX() - this.x;
                    double distanceY = entity.getY() - this.y;
                    double distanceZ = entity.getZ() - this.z;
                    double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
                    if(distance != 0)
                    {
                        distanceX /= distance;
                        distanceY /= distance;
                        distanceZ /= distance;
                        if(damageCalculator.shouldDamageEntity(this, entity) && getDirectSourceEntity() instanceof LaserProjectile laserSource)
                        {
                            entity.hurt(laserSource.indirectArtilleryFire(true), damageCalculator.getEntityDamageAmount(this, entity));
                        }

                        double knockback = (1 - distanceMod) * getSeenPercent(position, entity) * damageCalculator.getKnockbackMultiplier(entity);
                        if(entity instanceof LivingEntity livingentity)
                        {
                            knockback *= ((double)1.0F - livingentity.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
                        }

                        distanceX *= knockback;
                        distanceY *= knockback;
                        distanceZ *= knockback;
                        Vec3 knockbackVector = EventHooks.getExplosionKnockback(this.level, this, entity, new Vec3(distanceX, distanceY, distanceZ));
                        entity.setDeltaMovement(entity.getDeltaMovement().add(knockbackVector));
                        if(entity instanceof Player player)
                        {
                            if(!player.isSpectator() && (!player.isCreative() || !player.getAbilities().flying))
                            {
                                this.getHitPlayers().put(player, knockbackVector);
                            }
                        }

                        entity.onExplosionHit(this.getDirectSourceEntity());
                    }
                }
            }
        }*/
    }

    //TODO Everything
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
