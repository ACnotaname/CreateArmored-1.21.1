package net.acnotaname.armored.content.energies.laser.cannon;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.AssemblyException;
import net.acnotaname.armored.content.energies.laser.munitions.LaserBlock;
import net.acnotaname.armored.content.energies.laser.munitions.LaserProjectile;
import net.acnotaname.armored.effects.particles.LaserParticleData;
import net.acnotaname.armored.index.ArmoredCannonContraptions;
import net.acnotaname.armored.index.ArmoredContraptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CBCCompatTransformers;
import rbasamoyai.createbigcannons.CBCTags;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.cannon_control.cannon_types.ICannonContraptionType;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.BigCannonBreechStrengthHandler;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterialProperties;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.effects.particles.explosions.CannonBlastWaveEffectParticleData;
import rbasamoyai.createbigcannons.effects.particles.plumes.BigCannonPlumeParticleData;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.index.CBCSoundEvents;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.IntegratedPropellantProjectile;
import rbasamoyai.createbigcannons.utils.CBCRegistryUtils;
import rbasamoyai.createbigcannons.utils.CBCUtils;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;

public class MountedLaserContraption extends AbstractMountedCannonContraption
{
    private BigCannonMaterial cannonMaterial;
    public boolean hasFired = false;
    public boolean hasWeldedPenalty = false;

    public MountedLaserContraption()
    {
        //
    }

    @Override
    public boolean assemble(Level level, BlockPos pos) throws AssemblyException
    {
        if(!this.collectCannonBlocks(level, pos))
        {
            return false;
        }
        else
        {
            this.bounds = this.createBoundsFromExtensionLengths();
            this.startMoving(level);
            return !this.blocks.isEmpty();
        }
    }

    private boolean collectCannonBlocks(Level level, BlockPos pos) throws AssemblyException
    {
        BlockState startState = level.getBlockState(pos);
        Block block = startState.getBlock();
        if (!(block instanceof LaserCannonBlock startCannon))
        {
            return false;
        }
        else if(!startCannon.isComplete(startState))
        {
            throw hasIncompleteCannonBlocks(pos);
        }
        else
        {
            BigCannonMaterial material = startCannon.getCannonMaterial();
            BigCannonEnd startEnd = startCannon.getOpeningType(level, startState, pos);
            List<StructureTemplate.StructureBlockInfo> cannonBlocks = new ArrayList<>();
            cannonBlocks.add(new StructureTemplate.StructureBlockInfo(pos, startState, this.getBlockEntityNBT(level, pos)));
            int cannonLength = 1;
            Direction cannonFacing = startCannon.getFacing(startState);
            Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, cannonFacing.getAxis());
            Direction negative = positive.getOpposite();
            BlockPos start = pos;
            BlockState nextState = level.getBlockState(pos.relative(positive));
            BigCannonEnd positiveEnd = startEnd;

            while(true)
            {
                if(this.isValidCannonBlock(level, nextState, start.relative(positive)) && this.isConnectedToCannon(level, nextState, start.relative(positive), positive, material))
                {
                    start = start.relative(positive);
                    if(!((LaserCannonBlock) nextState.getBlock()).isComplete(nextState))
                    {
                        throw hasIncompleteCannonBlocks(start);
                    }

                    cannonBlocks.add(new StructureTemplate.StructureBlockInfo(start, nextState, this.getBlockEntityNBT(level, start)));
                    this.frontExtensionLength++;
                    cannonLength++;
                    positiveEnd = ((LaserCannonBlock) nextState.getBlock()).getOpeningType(level, nextState, start);

                    nextState = level.getBlockState(start.relative(positive));
                    if(cannonLength > getMaxCannonLength())
                    {
                        throw cannonTooLarge();
                    }

                    if(positiveEnd == BigCannonEnd.OPEN)
                    {
                        continue;
                    }
                }

                BlockPos positiveEndPos = positiveEnd == BigCannonEnd.OPEN ? start : start.relative(negative);
                start = pos;
                nextState = level.getBlockState(pos.relative(negative));
                BigCannonEnd negativeEnd = startEnd;

                while(true)
                {
                    if(this.isValidCannonBlock(level, nextState, start.relative(negative)) && this.isConnectedToCannon(level, nextState, start.relative(negative), negative, material))
                    {
                        start = start.relative(negative);
                        if(!((LaserCannonBlock) nextState.getBlock()).isComplete(nextState))
                        {
                            throw hasIncompleteCannonBlocks(start);
                        }

                        cannonBlocks.add(new StructureTemplate.StructureBlockInfo(start, nextState, this.getBlockEntityNBT(level, start)));
                        this.backExtensionLength++;
                        cannonLength++;
                        negativeEnd = ((LaserCannonBlock) nextState.getBlock()).getOpeningType(level, nextState, start);

                        nextState = level.getBlockState(start.relative(negative));
                        if(cannonLength > getMaxCannonLength())
                        {
                            throw cannonTooLarge();
                        }

                        if(negativeEnd == BigCannonEnd.OPEN)
                        {
                            continue;
                        }
                    }

                    BlockPos negativeEndPos = negativeEnd == BigCannonEnd.OPEN ? start : start.relative(positive);
                    if(positiveEnd == negativeEnd)
                    {
                        throw invalidCannon();
                    }

                    boolean openEndFlag = positiveEnd == BigCannonEnd.OPEN;
                    this.initialOrientation = openEndFlag ? positive : negative;
                    this.startPos = openEndFlag ? negativeEndPos : positiveEndPos;
                    this.anchor = pos;
                    this.startPos = this.startPos.subtract(pos);
                    HolderLookup.Provider registries = level.registryAccess();

                    for(StructureTemplate.StructureBlockInfo blockInfo : cannonBlocks)
                    {
                        BlockPos localPos = blockInfo.pos().subtract(pos);
                        StructureTemplate.StructureBlockInfo localBlockInfo = new StructureTemplate.StructureBlockInfo(localPos, blockInfo.state(), blockInfo.nbt());
                        this.getBlocks().put(localPos, localBlockInfo);
                        if(blockInfo.nbt() != null)
                        {
                            BlockEntity blockEntity = BlockEntity.loadStatic(localPos, blockInfo.state(), blockInfo.nbt(), registries);
                            this.presentBlockEntities.put(localPos, blockEntity);
                            if (blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
                            {
                                if ((cannonBlockEntity.cannonBehavior()).isWelded())
                                {
                                    this.hasWeldedPenalty = true;
                                }
                            }
                        }
                    }

                    this.cannonMaterial = material;
                    return true;
                }
            }
        }
    }

    private boolean isValidCannonBlock(LevelAccessor level, BlockState state, BlockPos pos)
    {
        return state.getBlock() instanceof LaserCannonBlock;
    }

    private boolean isConnectedToCannon(LevelAccessor level, BlockState state, BlockPos pos, Direction connection, BigCannonMaterial material)
    {
        LaserCannonBlock cannonBlock = (LaserCannonBlock)state.getBlock();
        if(cannonBlock.getCannonMaterialInLevel(level, state, pos) != material)
        {
            return false;
        }
        else
        {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if(blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
            {
                blockEntity = level.getBlockEntity(pos.relative(connection.getOpposite()));
                if(blockEntity instanceof IBigCannonBlockEntity otherCannonBlockEntity)
                {
                    return (cannonBlockEntity.cannonBehavior()).isConnectedTo(connection.getOpposite()) && (otherCannonBlockEntity.cannonBehavior()).isConnectedTo(connection);
                }
            }
            return false;
        }
    }

    @Override
    public void onRedstoneUpdate(ServerLevel level, PitchOrientedContraptionEntity pitchOrientedContraptionEntity, boolean togglePower, int firePower, ControlPitchContraption controlPitchContraption)
    {
        if(togglePower && firePower > 0)
        {
            this.fireShot(level, pitchOrientedContraptionEntity);
        }
    }

    public int getMaxSafeCharges()
    {
        BigCannonMaterialProperties properties = this.cannonMaterial.properties();
        StructureTemplate.StructureBlockInfo breech = this.blocks.get(this.startPos.relative(this.initialOrientation.getOpposite()));
        if(breech == null)
        {
            return 0;
        }
        else
        {
            int materialStrength = properties.maxSafePropellantStress();
            int maxSafeCharges = Math.min(materialStrength, BigCannonBreechStrengthHandler.getStrength(breech.state().getBlock(), materialStrength));
            if(this.hasWeldedPenalty)
            {
                maxSafeCharges -= properties.weldStressPenalty();
            }
            return Math.max(maxSafeCharges, 0);
        }
    }

    public int getMaxEffectiveSize(float chargesUsed)
    {
        BigCannonMaterialProperties properties = this.cannonMaterial.properties();
        float minimumChargesPerBlock = (float) properties.minimumVelocityPerBarrel();
        int maxEffectiveSize = Math.round(chargesUsed / minimumChargesPerBlock);
        return Math.max(maxEffectiveSize, 0);
    }

    @Override
    public void fireShot(ServerLevel level, PitchOrientedContraptionEntity pitchOrientedContraptionEntity)
    {
        ControlPitchContraption controller = pitchOrientedContraptionEntity.getController();
        RandomSource rand = level.getRandom();
        BlockPos currentPos = fetchLoadPos(this.startPos.immutable());
        int maxSafeCharges = this.getMaxSafeCharges();
        boolean canFail = !(Boolean) CBCConfigs.server().failure.disableAllFailure.get();
        float spreadSub = this.cannonMaterial.properties().spreadReductionPerBarrel();
        PropellantContext propelCtx = new PropellantContext();
        StructureTemplate.StructureBlockInfo containedBlockInfo = null;
        AbstractBigCannonProjectile projectile = null;
        float minimumSpread = this.cannonMaterial.properties().minimumSpread();
        HolderLookup.Provider registries = level.registryAccess();

        BlockEntity blockEntity = this.presentBlockEntities.get(currentPos);
        if(blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
        {
            BigCannonBehavior behavior = cannonBlockEntity.cannonBehavior();
            StructureTemplate.StructureBlockInfo cannonInfo = this.blocks.get(currentPos);
            containedBlockInfo = behavior.block();
            if(cannonInfo != null)
            {
                if(containedBlockInfo.state().isAir())
                {
                    return;
                }
                else
                {
                    loadProjectile:
                    {
                        Block block = containedBlockInfo.state().getBlock();
                        if(block instanceof ProjectileBlock<?> projectileBlock)
                        {
                            if(canFail && !cannonBlockEntity.blockCanHandle(cannonInfo))
                            {
                                this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int) propelCtx.chargesUsed);
                                return;
                            }

                            projectile = projectileBlock.getAssociatedEntityType().create(level);
                            projectile.setTracer(new ItemStack(CBCItems.TRACER_TIP.getDelegate(), 1));
                            if(projectile instanceof LaserProjectile laserProjectile)
                            {
                                laserProjectile.setRenderedBlockState(containedBlockInfo.state());
                            }
                            propelCtx.chargesUsed += projectile.addedChargePower();

                            this.consumeBlock(behavior, currentPos, BigCannonBehavior::removeBlock, registries);
                            break loadProjectile;
                        }

                        if(canFail)
                        {
                            this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int)propelCtx.chargesUsed);
                            return;
                        }

                        this.consumeBlock(behavior, currentPos, BigCannonBehavior::removeBlock, registries);
                        return;
                    }
                }
            }
        }

        if(projectile == null)
        {
            if(canFail)
            {
                this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
            }

            return;
        }

        Vec3 spawnPos = pitchOrientedContraptionEntity.toGlobalVector(Vec3.atCenterOf(fetchShootPos(currentPos)), 0.0F);
        Vec3 centerPos = pitchOrientedContraptionEntity.toGlobalVector(Vec3.atCenterOf(BlockPos.ZERO), 0.0F);
        Vec3 vec = spawnPos.subtract(centerPos).normalize();
        spawnPos = spawnPos.subtract(vec.scale(2.0F));

        float recoilMagnitude = 0.0F;
        if(projectile instanceof IntegratedPropellantProjectile integratedPropellantProjectile)
        {
            integratedPropellantBump(integratedPropellantProjectile, containedBlockInfo.nbt());
            if(!propelCtx.addIntegratedPropellant(integratedPropellantProjectile) && canFail)
            {
                this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
                return;
            }

            blocks.forEach((p, i) ->
            {
                if(i.state().is(CBCTags.CBCBlockTags.REDUCES_SPREAD))
                {
                    propelCtx.spread = Math.max(propelCtx.spread - spreadSub, minimumSpread);
                }
            });
        }

        if(canFail && (propelCtx.stress > maxSafeCharges && rollOverloadBurst(rand)))
        {
            this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int) propelCtx.chargesUsed);
            return;
        }

        for(int i = this.getMaxEffectiveSize(propelCtx.chargesUsed) - (this.backExtensionLength + this.frontExtensionLength); i < 0; i++)
        {
            propelCtx.chargesUsed = Math.max(propelCtx.chargesUsed - 1, 0);
        }

        projectile.setPos(spawnPos);
        projectile.setProjectileMass(Math.max(propelCtx.chargesUsed, 1));
        projectile.shoot(vec.x, vec.y, vec.z, 20, propelCtx.spread);
        projectile.addUntouchableEntity(pitchOrientedContraptionEntity, 2);
        Entity vehicle = pitchOrientedContraptionEntity.getVehicle();
        if(vehicle != null && CBCEntityTypes.CANNON_CARRIAGE.is(vehicle))
        {
            projectile.addUntouchableEntity(vehicle, 1);
        }
        level.addFreshEntity(projectile);

        projectile.xRotO = projectile.getXRot();
        projectile.yRotO = projectile.getYRot();
        recoilMagnitude += projectile.addedRecoil();
        recoilMagnitude += propelCtx.recoil;
        recoilMagnitude *= CBCConfigs.server().cannons.bigCannonRecoilScale.getF();
        if(controller != null)
        {
            controller.onRecoil(vec.scale((-recoilMagnitude)), centerPos, pitchOrientedContraptionEntity);
        }

        //TODO And rework this (Effects, do later)
        this.hasFired = true;
        float soundPower = Mth.clamp(propelCtx.chargesUsed / 16.0F, 0.0F, 1.0F);
        float tone = 2.0F + soundPower * -8.0F + level.random.nextFloat() * 4.0F - 2.0F;
        float pitch = (float)Mth.clamp(Math.pow(2.0F, (tone / 12.0F)), 0.0F, 2.0F);
        double shakeDistance = (propelCtx.chargesUsed * CBCConfigs.server().cannons.bigCannonBlastDistanceMultiplier.getF());
        float volume = 10.0F + soundPower * 30.0F;
        Vec3 plumePos = CBCCompatTransformers.transformVec3(level, spawnPos.subtract(vec), this.entity.position());
        propelCtx.smokeScale = Math.max(1.0F, propelCtx.smokeScale);
        LaserParticleData plumeParticle = new LaserParticleData(10, propelCtx.smokeScale, LaserBlock.LaserColor.byColor(projectile.getEntityData().get(LaserProjectile.COLOR)));
        LaserParticleData blastEffect = new LaserParticleData(20, propelCtx.smokeScale / 2 , LaserBlock.LaserColor.byColor(projectile.getEntityData().get(LaserProjectile.COLOR)));
        Packet<?> blastWavePacket = new ClientboundLevelParticlesPacket(blastEffect, true, plumePos.x, plumePos.y, plumePos.z, 0.0F, 0.0F, 0.0F, 1.0F, 0);
        double blastDistSqr = (double)(volume * volume * 256.0F) * 1.21;
        Vec3 plumeDir = CBCCompatTransformers.transformLocationNormal(level, this.entity.blockPosition(), vec);

        for(ServerPlayer player : level.players())
        {
            level.sendParticles(player, plumeParticle, true, plumePos.x, plumePos.y, plumePos.z, 0, plumeDir.x, plumeDir.y, plumeDir.z, 1.0F);
            if(player.distanceToSqr(plumePos.x, plumePos.y, plumePos.z) < blastDistSqr)
            {
                player.connection.send(blastWavePacket);
            }
        }

        if(CBCConfigs.server().munitions.projectilesCanChunkload.get())
        {
            ChunkPos chunkPos = new ChunkPos(CBCCompatTransformers.transformBlockPos(level, BlockPos.containing(projectile.position())));
            RitchiesProjectileLib.queueForceLoad(level, chunkPos.x, chunkPos.z);
        }
    }

    private BlockPos fetchLoadPos(BlockPos currentPos)
    {
        while(true)
        {
            BlockState state = this.blocks.get(currentPos).state();
            if(state.getBlock() instanceof LaserCannonBlock laserCannonBlock)
            {
                if(laserCannonBlock.getOpeningType(this, state, currentPos) == BigCannonEnd.OPEN)
                {
                    currentPos = currentPos.relative(this.initialOrientation.getOpposite());
                }
                else
                {
                    return currentPos.relative(this.initialOrientation);
                }
            }
        }
    }

    private BlockPos fetchShootPos(BlockPos currentPos)
    {
        while(true)
        {
            StructureTemplate.StructureBlockInfo info = this.blocks.get(currentPos);
            if(info != null)
            {
                currentPos = currentPos.relative(this.initialOrientation);
            }
            else
            {
                return currentPos;
            }
        }
    }

    private void consumeBlock(BigCannonBehavior behavior, BlockPos pos, Consumer<BigCannonBehavior> action, HolderLookup.Provider registries)
    {
        action.accept(behavior);
        CompoundTag tag = behavior.blockEntity.saveWithFullMetadata(registries);
        tag.remove("x");
        tag.remove("y");
        tag.remove("z");
        StructureTemplate.StructureBlockInfo oldInfo = this.blocks.get(pos);
        if(oldInfo != null)
        {
            StructureTemplate.StructureBlockInfo consumedInfo = new StructureTemplate.StructureBlockInfo(oldInfo.pos(), oldInfo.state(), tag);
            this.blocks.put(oldInfo.pos(), consumedInfo);
        }
    }

    public static void integratedPropellantBump(IntegratedPropellantProjectile integratedPropellantProjectile, CompoundTag tag)
    {
        if(integratedPropellantProjectile instanceof LaserProjectile laserProjectile)
        {
            for(int i = 0; i < tag.getInt("Bump"); i++)
            {
                laserProjectile.bump();
            }
        }
    }

    private static boolean rollOverloadBurst(RandomSource random)
    {
        float f = CBCConfigs.server().failure.overloadBurstChance.getF();
        return f != 0.0F && random.nextFloat() <= f;
    }

    public void fail(BlockPos localPos, Level level, PitchOrientedContraptionEntity entity, @Nullable BlockEntity failed, int charges)
    {
        Vec3 failurePoint = entity.toGlobalVector(Vec3.atCenterOf(localPos), 1.0F);
        float failScale = CBCConfigs.server().failure.failureExplosionPower.getF();
        if(this.cannonMaterial.properties().failureMode() == BigCannonMaterialProperties.FailureMode.RUPTURE)
        {
            int failInt = Mth.ceil(failScale);
            BlockPos startPos = localPos.relative(this.initialOrientation.getOpposite(), failInt);

            for(int i = 0; i < failInt * 2 + 1; ++i)
            {
                BlockPos pos = startPos.relative(this.initialOrientation, i);
                this.blocks.remove(pos);
                this.presentBlockEntities.remove(pos);
            }

            ControlPitchContraption controller = entity.getController();
            if(controller != null)
            {
                controller.disassemble();
            }

            level.explode(null, failurePoint.x, failurePoint.y, failurePoint.z, 2.0F * failScale + 1.0F, Level.ExplosionInteraction.NONE);
        }
        else
        {
            Iterator<Map.Entry<BlockPos, StructureTemplate.StructureBlockInfo>> iterator = this.blocks.entrySet().iterator();

            while(iterator.hasNext())
            {
                Map.Entry<BlockPos, StructureTemplate.StructureBlockInfo> entry = iterator.next();
                this.presentBlockEntities.remove(entry.getKey());
                iterator.remove();
            }

            float power = (float)charges * failScale;
            level.explode(null, failurePoint.x, failurePoint.y, failurePoint.z, power, Level.ExplosionInteraction.BLOCK);
            entity.discard();
        }

    }

    @Override
    public float getWeightForStress()
    {
        return this.cannonMaterial == null ? (float)this.blocks.size() : (float)this.blocks.size() * this.cannonMaterial.properties().weight();
    }

    @Override
    public Vec3 getInteractionVec(PitchOrientedContraptionEntity pitchOrientedContraptionEntity)
    {
        return pitchOrientedContraptionEntity.toGlobalVector(Vec3.atCenterOf(this.startPos.relative(this.initialOrientation.getOpposite())), 1.0F);
    }

    public CompoundTag writeNBT(HolderLookup.Provider registries, boolean spawnPacket)
    {
        CompoundTag tag = super.writeNBT(registries, spawnPacket);
        tag.putString("CannonMaterial", this.cannonMaterial == null ? CBCBigCannonMaterials.CAST_IRON.name().toString() : this.cannonMaterial.name().toString());
        if(this.hasWeldedPenalty)
        {
            tag.putBoolean("WeldedCannon", true);
        }
        if(this.hasFired)
        {
            tag.putBoolean("HasFired", true);
        }
        return tag;
    }

    public void readNBT(Level level, CompoundTag tag, boolean clientData)
    {
        super.readNBT(level, tag, clientData);
        this.cannonMaterial = BigCannonMaterial.fromNameOrNull(CBCUtils.location(tag.getString("CannonMaterial")));
        this.hasWeldedPenalty = tag.contains("WeldedCannon");
        if(this.cannonMaterial == null)
        {
            this.cannonMaterial = CBCBigCannonMaterials.CAST_IRON;
        }
        this.hasFired = tag.contains("HasFired");
    }

    @Override
    public ICannonContraptionType getCannonType()
    {
        return ArmoredCannonContraptions.LASER_CANNON;
    }

    @Override
    public ContraptionType getType()
    {
        return ArmoredContraptions.LASER_CANNON.value();
    }

    protected static class PropellantContext
    {
        public float chargesUsed = 0.0F;
        public float recoil = 0.0F;
        public float stress = 0.0F;
        public float smokeScale = 0.0F;
        public float spread = 0.0F;

        protected PropellantContext()
        {
            //
        }

        public boolean addIntegratedPropellant(IntegratedPropellantProjectile propellant)
        {
            float power = Math.max(0.0F, propellant.getChargePower());
            this.chargesUsed += power;
            this.smokeScale += power;
            this.recoil += power / 20.0F;
            this.stress += propellant.getStressOnCannon();
            this.spread += propellant.getSpread();
            return true;
        }
    }
}
