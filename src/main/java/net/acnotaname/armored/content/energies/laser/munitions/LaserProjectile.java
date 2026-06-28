package net.acnotaname.armored.content.energies.laser.munitions;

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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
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

import java.util.Map;

public class LaserProjectile extends AbstractBigCannonProjectile  implements IntegratedPropellantProjectile
{
    protected static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(LaserProjectile.class, EntityDataSerializers.INT);
    private float chargePower;
    private float stressOnCannon;
    private float spread;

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

    //TODO (For next three) make it so the impact area of lasers is expanded based on current mass, but maybe not quite like hitboxes (or maybe reduce hitboxes a lil)
    @Override
    protected ImpactResult calculateBlockPenetration(ProjectileContext projectileContext, BlockState state, BlockHitResult blockHitResult)
    {
        //The code for calculateBlockPenetration() but cleaned up and adjusted for multiple explosions
        BlockPos pos = blockHitResult.getBlockPos();
        Vec3 hitLoc = blockHitResult.getLocation();
        BallisticPropertiesComponent ballistics = this.getBallisticProperties();
        BlockArmorPropertiesProvider blockArmor = BlockArmorPropertiesHandler.getProperties(state);
        boolean unbreakable = projectileContext.griefState() == CBCCfgMunitions.GriefState.NO_DAMAGE || state.getDestroySpeed(this.level(), pos) == -1.0F || !ProjectileDamageHooks.canDamageTerrain(this.level(), pos);
        Vec3 curVel = this.getDeltaMovement().add(this.getForces(this.position(), this.getDeltaMovement()));
        Vec3 normal = CBCUtils.getSurfaceNormalVector(this.level(), blockHitResult);
        double incidence = Math.max(0.0F, curVel.normalize().dot(normal.reverse()));
        double velMag = curVel.length();
        double mass = this.getProjectileMass();
        double incidentVel = velMag * incidence;
        double momentum = mass * incidentVel * ((double)1.0F + Math.max(0.0F, (velMag - (double)CBCConfigs.server().munitions.minVelocityForPenetrationBonus.getF()) * (double)CBCConfigs.server().munitions.penetrationBonusScale.getF()));
        double toughness = blockArmor.toughness(this.level(), state, pos, true);
        double hardnessPenalty = blockArmor.hardness(this.level(), state, pos, true) - (double)ballistics.penetration();
        double bounceBonus = Math.max((double)1.0F - hardnessPenalty, 0.0F);
        double projectileDeflection = ballistics.deflection();
        double baseChance = CBCConfigs.server().munitions.baseProjectileBounceChance.getF();
        double bounceChance = !(projectileDeflection < 0.01) && !(incidence > projectileDeflection) ? Math.max(baseChance, (double)1.0F - incidence / projectileDeflection) * bounceBonus : (double)0.0F;
        boolean surfaceImpact = this.canHitSurface();
        boolean canBounce = CBCConfigs.server().munitions.projectilesCanBounce.get();
        boolean blockBroken = (toughness - momentum) < 0.01 && !unbreakable;
        AbstractCannonProjectile.ImpactResult.KinematicOutcome outcome;
        if(surfaceImpact && canBounce && this.level().getRandom().nextDouble() < bounceChance)
        {
            outcome = ImpactResult.KinematicOutcome.BOUNCE;
        }
        else if(blockBroken && !this.level().isClientSide)
        {
            outcome = ImpactResult.KinematicOutcome.PENETRATE;
        }
        else
        {
            outcome = ImpactResult.KinematicOutcome.STOP;
        }

        float durabilityPenalty = ((float)Math.max(0.0F, hardnessPenalty) + 1.0F) * (float)toughness / (float)incidentVel;
        state.onProjectileHit(this.level(), state, blockHitResult, this);
        if(!this.level().isClientSide)
        {
            boolean bounced = outcome == ImpactResult.KinematicOutcome.BOUNCE;
            Vec3 effectNormal;
            if(bounced)
            {
                effectNormal = curVel.subtract(normal.scale(normal.dot(curVel) * 1.7F));
            }
            else
            {
                effectNormal = curVel.reverse();
            }

            for(BlockState state1 : blockArmor.containedBlockStates(this.level(), state, pos.immutable(), true))
            {
                projectileContext.addPlayedEffect(new ClientboundPlayBlockHitEffectPacket(state1, this.getType(), bounced, true, hitLoc.x, hitLoc.y, hitLoc.z, (float)effectNormal.x, (float)effectNormal.y, (float)effectNormal.z));
            }
        }

        if(blockBroken)
        {
            this.setProjectileMass(incidentVel < 1.0E-4 ? 0.0F : Math.max(this.getProjectileMass() - durabilityPenalty, 0.0F));
            this.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            float f = (float) toughness / (float) momentum;
            float overPenetrationPower = f < 0.15F ? 2.0F - 2.0F * f : 0.0F;
            if (overPenetrationPower > 0.0F && outcome == ImpactResult.KinematicOutcome.PENETRATE)
            {
                projectileContext.queueExplosion(pos, overPenetrationPower);
            }
        }
        else
        {
            if(outcome == ImpactResult.KinematicOutcome.STOP)
            {
                this.setProjectileMass(0.0F);
                if(!this.level().isClientSide)
                {
                    this.impactPos = blockHitResult.getBlockPos();
                }
            }
            else
            {
                this.setProjectileMass(incidentVel < 1.0E-4 ? 0.0F : Math.max(this.getProjectileMass() - durabilityPenalty / 2.0F, 0.0F));
            }

            if(!this.level().isClientSide)
            {
                Vec3 spallLoc = hitLoc.add(curVel.normalize().scale(2.0F));
                CustomExplosion.Impl explosion = getExplosion(this.level(), this, this.indirectArtilleryFire(false), spallLoc.x, spallLoc.y, spallLoc.z, 2.0F, 2.0F, Explosion.BlockInteraction.KEEP);
                CreateBigCannons.handleCustomExplosion(this.level(), explosion);
                SoundType sound = state.getSoundType();
                this.level().playSound(null, spallLoc.x, spallLoc.y, spallLoc.z, sound.getBreakSound(), SoundSource.BLOCKS, sound.getVolume(), sound.getPitch());
            }
        }

        this.massLost = (float)(mass - (double)this.getProjectileMass()) / ballistics.durabilityMass();
        return new AbstractCannonProjectile.ImpactResult(outcome, false);
    }

    protected boolean onImpactFluid(ProjectileContext projectileContext, BlockState blockState, BlockPos fluidPos, Vec3 impactPos, BlockHitResult fluidHitResult)
    {
        boolean bounce = super.onImpactFluid(projectileContext, blockState, this.level().getFluidState(fluidPos), impactPos, fluidHitResult);
        if(!bounce)
        {
            projectileContext.queueExplosion(blockPosition(), 2);
        }
        return bounce;
    }

    @Override
    protected void clipAndDamage()
    {
        //Literally just the normal code for clipAndDamage() but cleaned up and with LaserExplosion
        ProjectileContext projCtx = new ProjectileContext(this, CBCConfigs.server().munitions.damageRestriction.get());
        Vec3 pos = this.position();
        Vec3 currentStart = pos;
        double t = 1.0F;
        int MAX_ITER = 100;
        Vec3 originalVel = this.getDeltaMovement();
        Vec3 trajectory = originalVel.add(this.getForces(pos, originalVel));
        pos.add(trajectory);
        double velMag = trajectory.length();
        boolean shouldRemove = false;
        boolean stop = false;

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
                BlockState state = this.level().getBlockState(fluidPos);
                if(state.getBlock() instanceof LiquidBlock)
                {
                    stop = this.onImpactFluid(projCtx, state, fluidPos, fluidResult.getLocation(), fluidResult);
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
            AABB currentMovementRegion = this.getBoundingBox().expandTowards(disp).inflate(1.0F).move(currentStart.subtract(pos));

            for(Entity target : this.level().getEntities(this, currentMovementRegion))
            {
                if(!projCtx.hasHitEntity(target) && this.canHitEntity(target))
                {
                    AABB targetBB = target.getBoundingBox();
                    if(targetBB.intersects(this.getBoundingBox()) || targetBB.inflate((double)Math.max(this.getBbWidth(), this.getBbHeight()) * (double)0.5F).clip(currentStart, currentEnd).isPresent())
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

            currentStart = currentEnd;
            t -= disp.length() / velMag;
            if(blockResult.getType() != HitResult.Type.MISS)
            {
                BlockPos bpos = blockResult.getBlockPos().immutable();
                BlockState state = this.level().getChunkAt(bpos).getBlockState(bpos);
                ImpactResult result = this.calculateBlockPenetration(projCtx, state, blockResult);
                switch (result.kinematics().ordinal())
                {
                    case 0:
                        this.lastPenetratedBlock = state;
                        this.penetrationTime = 2;
                        break;
                    case 1:
                        this.setDeltaMovement(trajectory.scale((double)1.0F - t));
                        this.nextVelocity = Vec3.ZERO;
                        this.lastPenetratedBlock = state;
                        this.penetrationTime = 2;
                        this.setLocalSoundCooldown(3);
                        stop = true;
                        shouldRemove = true;
                        break;
                    case 2:
                        this.setDeltaMovement(trajectory.scale((double)1.0F - t));
                        Vec3 normal = CBCUtils.getSurfaceNormalVector(this.level(), blockResult);
                        double elasticity = 1.7F;
                        this.nextVelocity = trajectory.subtract(normal.scale(normal.dot(trajectory) * elasticity));
                        this.setLocalSoundCooldown(3);
                        stop = true;
                }
                shouldRemove |= result.shouldRemove();
            }
            else
            {
                float massModifier = 0.05F;
                setProjectileMass(getProjectileMass() - massModifier);
                massLost += (massModifier / getBallisticProperties().durabilityMass());
            }

            if(getProjectileMass() <= 0)
            {
                shouldRemove = true;
            }

            if(shouldRemove || stop || t <= (double)0.0F)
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

                for(Map.Entry<BlockPos, Float> queued : projCtx.getQueuedExplosions().entrySet())
                {
                    Vec3 impactPos = Vec3.atCenterOf(queued.getKey());
                    CustomExplosion.Impl explosion = getExplosion(this.level(), this, this.indirectArtilleryFire(false), impactPos.x, impactPos.y, impactPos.z, queued.getValue(), queued.getValue(), interaction);
                    CreateBigCannons.handleCustomExplosion(this.level(), explosion);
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

    public CustomExplosion.Impl getExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double toBlowX, double toBlowY, double toBlowZ, float blockRadius, float entityRadius, Explosion.BlockInteraction interaction)
    {
        return new LaserExplosion(level, source, damageSource, toBlowX, toBlowY, toBlowZ, blockRadius, entityRadius, interaction, ClientboundLaserExplodePacket.LaserType.LASER);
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
