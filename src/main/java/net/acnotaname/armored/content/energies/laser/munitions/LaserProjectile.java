package net.acnotaname.armored.content.energies.laser.munitions;

import com.mojang.datafixers.util.Pair;
import net.acnotaname.armored.data.IntegratedPropellantProjectilePropertiesComponent;
import net.acnotaname.armored.data.LaserProjectileProperties;
import net.acnotaname.armored.index.ArmoredBlocks;
import net.acnotaname.armored.index.ArmoredMunitionProperties;
import net.acnotaname.armored.network.ClientboundLaserExplodePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.createbigcannons.CBCCompatTransformers;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.block_armor_properties.BlockArmorPropertiesHandler;
import rbasamoyai.createbigcannons.block_armor_properties.BlockArmorPropertiesProvider;
import rbasamoyai.createbigcannons.config.CBCCfgMunitions;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.multiloader.NetworkPlatform;
import rbasamoyai.createbigcannons.munitions.ProjectileContext;
import rbasamoyai.createbigcannons.munitions.ProjectileDamageHooks;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonProjectilePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.IntegratedPropellantProjectile;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;
import rbasamoyai.createbigcannons.network.ClientboundPlayBlockHitEffectPacket;
import rbasamoyai.createbigcannons.remix.CustomExplosion;
import rbasamoyai.createbigcannons.utils.CBCUtils;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

//In this class and it's inheritors BOUNCE is used for phasing. TODO Simplify, tune phasing explosion queueing
public class LaserProjectile extends AbstractBigCannonProjectile  implements IntegratedPropellantProjectile
{
    protected static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(LaserProjectile.class, EntityDataSerializers.INT);
    private float chargePower;
    private float stressOnCannon;
    private float spread;
    private float cooldown = 0;

    public LaserProjectile(EntityType<? extends AbstractBigCannonProjectile> type, Level level)
    {
        super(type, level);
        IntegratedPropellantProjectilePropertiesComponent integratedPropellantProperties = getIntegratedPropellantProperties();
        chargePower = integratedPropellantProperties.chargePower();
        stressOnCannon = integratedPropellantProperties.stressOnCannon();
        spread = integratedPropellantProperties.spread();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(COLOR, LaserBlock.LaserColor.MEDIA_OURPLE.getColor());
    }

    public void setRenderedBlockState(BlockState renderedBlockState)
    {
        this.entityData.set(COLOR, renderedBlockState.getValue(LaserBlock.COLOR).getColor());
    }

    @Override
    public BlockState getRenderedBlockState()
    {
        return ArmoredBlocks.LASER_PROJECTILE.getDefaultState().setValue(LaserBlock.COLOR, LaserBlock.LaserColor.byColor(entityData.get(COLOR))).setValue(BlockStateProperties.FACING, Direction.NORTH);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag)
    {
        super.addAdditionalSaveData(tag);
        tag.putInt("Color", entityData.get(COLOR));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag)
    {
        super.readAdditionalSaveData(tag);
        entityData.set(COLOR, tag.getInt("Color"));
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

    public void bump()
    {
        IntegratedPropellantProjectilePropertiesComponent integratedPropellantProperties = getIntegratedPropellantProperties();
        this.chargePower = this.chargePower + integratedPropellantProperties.chargePower();
        this.stressOnCannon = this.stressOnCannon + integratedPropellantProperties.stressOnCannon();
        this.spread = this.spread + integratedPropellantProperties.spread();
    }

    protected @NotNull IntegratedPropellantProjectilePropertiesComponent getIntegratedPropellantProperties()
    {
        return getAllProperties().integratedPropellant();
    }

    @Override
    protected @NotNull BigCannonProjectilePropertiesComponent getBigCannonProjectileProperties()
    {
        return getAllProperties().bigCannonProperties();
    }

    @Override
    public @NotNull EntityDamagePropertiesComponent getDamageProperties()
    {
        return getAllProperties().damage();
    }

    @Override
    protected @NotNull BallisticPropertiesComponent getBallisticProperties()
    {
        return getAllProperties().ballistics();
    }

    protected LaserProjectileProperties getAllProperties()
    {
        return ArmoredMunitionProperties.LASER_PROJECTILE.getPropertiesOf(this);
    }

    @Override
    protected ImpactResult calculateBlockPenetration(ProjectileContext projectileContext, BlockState state, BlockHitResult blockHitResult)
    {
        //Based on code for super.calculateBlockPenetration()
        BlockPos pos = blockHitResult.getBlockPos();
        Vec3 hitLoc = blockHitResult.getLocation();
        BallisticPropertiesComponent ballistics = this.getBallisticProperties();
        Vec3 curVel = this.getDeltaMovement().add(this.getForces(this.position(), this.getDeltaMovement()));
        double velMag = curVel.length();
        double mass = this.getProjectileMass();
        double incidentVel = velMag * Math.max(0, curVel.normalize().dot(CBCUtils.getSurfaceNormalVector(this.level(), blockHitResult).reverse()));
        double momentum = mass * incidentVel * ((double)1 + Math.max(0, (velMag - (double)CBCConfigs.server().munitions.minVelocityForPenetrationBonus.getF()) * (double)CBCConfigs.server().munitions.penetrationBonusScale.getF()));
        Pair<Set<BlockPos>, ImpactResult.KinematicOutcome> pair = getBrokenBlocksAndPenetration(projectileContext, hitLoc, momentum);
        Set<BlockPos> brokenBlocks = pair.getFirst();
        ImpactResult.KinematicOutcome outcome = pair.getSecond();

        state.onProjectileHit(this.level(), state, blockHitResult, this);
        if(!this.level().isClientSide)
        {
            Vec3 effectNormal = curVel.reverse();
            for(BlockPos brokenBlock : brokenBlocks)
            {
                BlockState blockState = this.level().getBlockState(brokenBlock);
                BlockArmorPropertiesProvider blockArmor = BlockArmorPropertiesHandler.getProperties(blockState);
                for(BlockState subState : blockArmor.containedBlockStates(this.level(), blockState, pos.immutable(), true))
                {
                    projectileContext.addPlayedEffect(new ClientboundPlayBlockHitEffectPacket(subState, this.getType(), false, true, hitLoc.x, hitLoc.y, hitLoc.z, (float)effectNormal.x, (float)effectNormal.y, (float)effectNormal.z));
                }
            }
        }

        if(outcome != ImpactResult.KinematicOutcome.STOP)
        {
            boolean penetrated = outcome == ImpactResult.KinematicOutcome.PENETRATE;
            for(BlockPos brokenBlock : brokenBlocks)
            {
                BlockArmorPropertiesProvider blockArmor = BlockArmorPropertiesHandler.getProperties(this.level().getBlockState(brokenBlock));
                double toughness = blockArmor.toughness(this.level(), this.level().getBlockState(brokenBlock), brokenBlock, true);
                double hardnessPenalty = blockArmor.hardness(this.level(), this.level().getBlockState(brokenBlock), brokenBlock, true) - (double)ballistics.penetration();
                float durabilityPenalty = ((float)Math.max(0, hardnessPenalty) + 1) * (float)toughness / (float)incidentVel;

                this.setProjectileMass(incidentVel < 1.0E-4 ? 0 : Math.max(this.getProjectileMass() - durabilityPenalty / (penetrated ? 1 : 5), 0));
                if(penetrated)
                {
                    this.level().setBlock(brokenBlock, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
            cooldown--;
            if(cooldown <= 0)
            {

                float range = 1 + this.getProjectileMass() / 5;
                cooldown = range - 1;
                projectileContext.queueExplosion(pos, range);
                if(!penetrated)
                {
                    range = 1 + (this.getProjectileMass() - 2) / 9;
                    cooldown = range * 2 - 1;
                    Direction direction = blockHitResult.getDirection();
                    Direction.Axis axis = direction.getAxis() == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
                    projectileContext.queueExplosion(pos, range);
                    projectileContext.queueExplosion(pos.relative(direction.getClockWise(axis), Math.round(range)), range / 2);
                    projectileContext.queueExplosion(pos.relative(direction.getCounterClockWise(axis), Math.round(range)), range / 2);
                }
            }
        }
        else
        {
            this.setProjectileMass(0);
            if(!this.level().isClientSide)
            {
                this.impactPos = blockHitResult.getBlockPos();
                Vec3 spallLoc = hitLoc.add(curVel.normalize().scale(2));
                CustomExplosion.Impl explosion = getExplosion(this.level(), this, this.indirectArtilleryFire(true), spallLoc.x, spallLoc.y, spallLoc.z, 1, 1, Explosion.BlockInteraction.KEEP, new HashSet<>());
                CreateBigCannons.handleCustomExplosion(this.level(), explosion);
                SoundType sound = state.getSoundType();
                this.level().playSound(null, spallLoc.x, spallLoc.y, spallLoc.z, sound.getBreakSound(), SoundSource.BLOCKS, sound.getVolume(), sound.getPitch());
            }
        }

        this.massLost = (float)(mass - (double)this.getProjectileMass()) / ballistics.durabilityMass();
        boolean shatter = this.onImpact(blockHitResult, new ImpactResult(outcome, false), projectileContext);
        return new ImpactResult(outcome, shatter);
    }

    protected Pair<Set<BlockPos>, ImpactResult.KinematicOutcome> getBrokenBlocksAndPenetration(ProjectileContext projectileContext, Vec3 hitLoc, double momentum)
    {
        AABB aabb = this.getBoundingBox();
        aabb = switch(Direction.getNearest(this.getOrientation()))
        {
            case DOWN -> aabb.setMinY(aabb.maxY - 1);
            case UP -> aabb.setMaxY(aabb.minY + 1);
            case NORTH -> aabb.setMinZ(aabb.maxZ - 1);
            case SOUTH -> aabb.setMaxZ(aabb.minZ + 1);
            case WEST -> aabb.setMinX(aabb.maxX - 1);
            case EAST -> aabb.setMaxX(aabb.minX + 1);
        };
        Set<BlockPos> brokenBlocks = new HashSet<>();
        BlockPos.betweenClosedStream(aabb.move(hitLoc.subtract(aabb.getCenter()))).forEach((p) ->
        {
            BlockPos pos = p.immutable();
            BlockState state = this.level().getBlockState(pos);
            BlockArmorPropertiesProvider blockArmor = BlockArmorPropertiesHandler.getProperties(state);
            boolean unbreakable = projectileContext.griefState() == CBCCfgMunitions.GriefState.NO_DAMAGE || state.getDestroySpeed(this.level(), pos) == -1 || !ProjectileDamageHooks.canDamageTerrain(this.level(), pos);
            double toughness = blockArmor.toughness(this.level(), state, pos, true);
            if(!state.isAir() && ((toughness - momentum) < 0.01 && !unbreakable))
            {
                brokenBlocks.add(pos);
            }
        });
        ImpactResult.KinematicOutcome outcome = (!brokenBlocks.isEmpty() && !this.level().isClientSide) ? ImpactResult.KinematicOutcome.PENETRATE : ImpactResult.KinematicOutcome.STOP;
        return new Pair<>(brokenBlocks, outcome);
    }

    @Override
    protected boolean onImpactFluid(ProjectileContext projectileContext, BlockState blockState, FluidState fluidState, Vec3 impactPos, BlockHitResult fluidHitResult)
    {
        Vec3 accel = this.getForces(this.position(), this.getDeltaMovement());
        Vec3 curVel = this.getDeltaMovement().add(accel);
        if(!this.level().isClientSide)
        {
            Vec3 effectNormal = curVel.reverse();
            Vec3 fluidExplosionPos = fluidHitResult.getLocation();
            projectileContext.addPlayedEffect(new ClientboundPlayBlockHitEffectPacket(blockState, this.getType(), false, true, fluidExplosionPos.x, fluidExplosionPos.y, fluidExplosionPos.z, (float)effectNormal.x, (float)effectNormal.y, (float)effectNormal.z));
        }
        projectileContext.queueExplosion(fluidHitResult.getBlockPos(), 1 + (this.getProjectileMass() / 5.0F));
        return false;
    }

    @Override
    protected void clipAndDamage()
    {
        //The code for clipAndDamage() but cleaned up, checking surrounding blocks and with custom Explosion
        ProjectileContext projCtx = new ProjectileContext(this, CBCConfigs.server().munitions.damageRestriction.get());
        Vec3 pos = this.position();
        Vec3 currentStart = pos;
        double t = 1.0;
        int MAX_ITER = 100;
        Vec3 originalVel = this.getDeltaMovement();
        Vec3 trajectory = originalVel.add(this.getForces(pos, originalVel));
        pos.add(trajectory);
        double velMag = trajectory.length();
        boolean shouldRemove = false;
        boolean stop = false;
        boolean hasHit = false;

        for(int p = 0; p < MAX_ITER; ++p)
        {
            if(velMag * t < 0.01)
            {
                this.lastPenetratedBlock = Blocks.AIR.defaultBlockState();
                break;
            }

            Vec3 currentEnd = currentStart.add(trajectory.scale(t));
            BlockHitResult blockResult = this.level().clip(new ClipContext(currentStart, currentEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if(blockResult.getType() != HitResult.Type.MISS)
            {
                currentEnd = CBCCompatTransformers.transformVec3(this.level(), blockResult.getLocation());
            }

            BlockHitResult fluidResult = this.level().clip(new ClipContext(currentStart, currentEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, this));
            if(fluidResult.getType() != HitResult.Type.MISS)
            {
                BlockPos fluidPos = fluidResult.getBlockPos();
                BlockState blockState = this.level().getBlockState(fluidPos);
                FluidState fluidState = this.level().getFluidState(fluidPos);
                if(blockState.getBlock() instanceof LiquidBlock)
                {
                    stop = this.onImpactFluid(projCtx, blockState, fluidState, fluidResult.getLocation(), fluidResult);
                    if(stop)
                    {
                        currentEnd = blockResult.getLocation();
                    }
                }
            }

            projCtx.setDetonationPositionForClip(currentStart);
            if(this.onClip(projCtx, currentStart, currentEnd))
            {
                shouldRemove = true;
                break;
            }

            Vec3 disp = currentEnd.subtract(currentStart);
            AABB aabb = this.getBoundingBox();
            AABB currentMovementRegion = aabb.expandTowards(disp).inflate(1.0F).move(currentStart.subtract(pos));

            for(Entity target : this.level().getEntities(this, currentMovementRegion))
            {
                if(!projCtx.hasHitEntity(target) && this.canHitEntity(target))
                {
                    AABB targetBB = target.getBoundingBox();
                    if(targetBB.intersects(aabb) || targetBB.inflate((double)Math.max(this.getBbWidth(), this.getBbHeight()) * (double)0.5F).clip(currentStart, currentEnd).isPresent())
                    {
                        projCtx.addEntity(target);
                    }
                }
            }

            for(Entity e : projCtx.hitEntities())
            {
                shouldRemove |= this.onHitEntity(e, projCtx);
            }

            if(stop || shouldRemove)
            {
                break;
            }

            Vec3 loopStart = currentStart;
            currentStart = currentEnd;
            t -= disp.length() / velMag;
            boolean hit = blockResult.getType() != HitResult.Type.MISS;
            if(hit && hasHit)
            {
                Vec3 vec3 = blockResult.getLocation().subtract(loopStart);
                currentStart = loopStart.add(vec3.scale(1 / vec3.length() + 1));
                blockResult = new BlockHitResult(currentStart, blockResult.getDirection(), BlockPos.containing(currentStart), blockResult.isInside());
            }
            else
            {
                hasHit = false;
            }
            aabb = switch(Direction.getNearest(this.getOrientation()))
            {
                case DOWN -> aabb.setMinY(aabb.maxY - 1);
                case UP -> aabb.setMaxY(aabb.minY + 1);
                case NORTH -> aabb.setMinZ(aabb.maxZ - 1);
                case SOUTH -> aabb.setMaxZ(aabb.minZ + 1);
                case WEST -> aabb.setMinX(aabb.maxX - 1);
                case EAST -> aabb.setMaxX(aabb.minX + 1);
            };
            boolean hitSurround = BlockPos.betweenClosedStream(aabb.move(blockResult.getLocation().subtract(currentStart))).anyMatch(b -> !this.level().getBlockState(b).isAir());
            if(hit || hitSurround)
            {
                hasHit = true;
                BlockPos bpos = blockResult.getBlockPos().immutable();
                BlockState state = this.level().getChunkAt(bpos).getBlockState(bpos);
                ImpactResult result = this.calculateBlockPenetration(projCtx, state, blockResult);
                switch(result.kinematics())
                {
                    case PENETRATE, BOUNCE:
                        this.lastPenetratedBlock = state;
                        this.penetrationTime = 2;
                        break;
                    case STOP:
                        this.setDeltaMovement(trajectory.scale(1 - t));
                        this.nextVelocity = Vec3.ZERO;
                        this.lastPenetratedBlock = state;
                        this.penetrationTime = 2;
                        this.setLocalSoundCooldown(3);
                        stop = true;
                        break;
                }
                shouldRemove = result.shouldRemove();
            }
            else
            {
                float massModifier = 0.05F;
                setProjectileMass(getProjectileMass() - massModifier);
                massLost += (massModifier / getBallisticProperties().durabilityMass());
            }

            shouldRemove |= getProjectileMass() <= 0;

            if(shouldRemove || stop || t <= 0)
            {
                break;
            }
        }

        if(!this.level().isClientSide)
        {
            if(projCtx.griefState() != CBCCfgMunitions.GriefState.NO_DAMAGE)
            {
                Vec3 oldVel = this.getDeltaMovement();
                Explosion.BlockInteraction interaction = this.level().getGameRules().getBoolean(GameRules.RULE_BLOCK_EXPLOSION_DROP_DECAY) ? Explosion.BlockInteraction.DESTROY_WITH_DECAY : Explosion.BlockInteraction.DESTROY;

                Set<BlockPos> alreadyChanged = new HashSet<>();
                for(Map.Entry<BlockPos, Float> queued : projCtx.getQueuedExplosions().entrySet())
                {
                    Vec3 impactPos = Vec3.atCenterOf(queued.getKey());
                    LaserExplosion explosion = getExplosion(this.level(), this, this.indirectArtilleryFire(true), impactPos.x, impactPos.y, impactPos.z, queued.getValue(), queued.getValue(), interaction, alreadyChanged);
                    CreateBigCannons.handleCustomExplosion(this.level(), explosion);
                    alreadyChanged = explosion.getChangedBlocks();
                }

                this.setDeltaMovement(oldVel);
            }

            for(ClientboundPlayBlockHitEffectPacket pkt : projCtx.getPlayedEffects())
            {
                NetworkPlatform.sendToClientTracking(pkt, this);
            }
        }

        if(!this.level().isClientSide || !stop)
        {
            this.setOrientation(trajectory);
        }

        if(shouldRemove)
        {
            this.removeNextTick = true;
        }
    }

    public LaserExplosion getExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double toBlowX, double toBlowY, double toBlowZ, float blockRadius, float entityRadius, Explosion.BlockInteraction interaction, Set<BlockPos> alreadyChanged)
    {
        return new LaserExplosion(level, source, damageSource, toBlowX, toBlowY, toBlowZ, blockRadius, entityRadius, interaction, ClientboundLaserExplodePacket.LaserType.LASER, alreadyChanged);
    }

    @Override
    public @NotNull EntityDimensions getDimensions(Pose pose)
    {
        return super.getDimensions(pose).scale((float) (1 + (1.0/6.0) * (this.getProjectileMass() - 2)));
    }

    @Override
    public void tick()
    {
        this.refreshDimensions();
        super.tick();
    }
}
