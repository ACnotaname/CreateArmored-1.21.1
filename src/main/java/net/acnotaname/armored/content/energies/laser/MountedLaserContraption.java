package net.acnotaname.armored.content.energies.laser;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.AssemblyException;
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
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.BigCannonBreechStrengthHandler;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterialProperties;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.effects.particles.explosions.CannonBlastWaveEffectParticleData;
import rbasamoyai.createbigcannons.effects.particles.plumes.BigCannonPlumeParticleData;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.index.CBCSoundEvents;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCannonPropellantBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.IntegratedPropellantProjectile;
import rbasamoyai.createbigcannons.munitions.config.BigCannonPropellantCompatibilities;
import rbasamoyai.createbigcannons.munitions.config.BigCannonPropellantCompatibilityHandler;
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

    //TODO Everything
    private boolean collectCannonBlocks(Level level, BlockPos pos) throws AssemblyException
    {
        BlockState startState = level.getBlockState(pos);
        Block block = startState.getBlock();
        if (!(block instanceof BigCannonBlock startCannon)) {
            return false;
        } else if (!startCannon.isComplete(startState)) {
            throw hasIncompleteCannonBlocks(pos);
        } else if (this.hasCannonLoaderInside(level, startState, pos)) {
            throw cannonLoaderInsideDuringAssembly(pos);
        } else {
            BigCannonMaterial material = startCannon.getCannonMaterial();
            BigCannonEnd startEnd = startCannon.getOpeningType(level, startState, pos);
            List<StructureTemplate.StructureBlockInfo> cannonBlocks = new ArrayList();
            cannonBlocks.add(new StructureTemplate.StructureBlockInfo(pos, startState, this.getBlockEntityNBT(level, pos)));
            int cannonLength = 1;
            Direction cannonFacing = startCannon.getFacing(startState);
            Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, cannonFacing.getAxis());
            Direction negative = positive.getOpposite();
            BlockPos start = pos;
            BlockState nextState = level.getBlockState(pos.relative(positive));
            BigCannonEnd positiveEnd = startEnd;

            while(true) {
                if (this.isValidCannonBlock(level, nextState, start.relative(positive)) && this.isConnectedToCannon(level, nextState, start.relative(positive), positive, material)) {
                    start = start.relative(positive);
                    if (!((BigCannonBlock)nextState.getBlock()).isComplete(nextState)) {
                        throw hasIncompleteCannonBlocks(start);
                    }

                    cannonBlocks.add(new StructureTemplate.StructureBlockInfo(start, nextState, this.getBlockEntityNBT(level, start)));
                    ++this.frontExtensionLength;
                    ++cannonLength;
                    positiveEnd = ((BigCannonBlock)nextState.getBlock()).getOpeningType(level, nextState, start);
                    if (this.hasCannonLoaderInside(level, nextState, start)) {
                        throw cannonLoaderInsideDuringAssembly(start);
                    }

                    nextState = level.getBlockState(start.relative(positive));
                    if (cannonLength > getMaxCannonLength()) {
                        throw cannonTooLarge();
                    }

                    if (positiveEnd == BigCannonEnd.OPEN) {
                        continue;
                    }
                }

                BlockPos positiveEndPos = positiveEnd == BigCannonEnd.OPEN ? start : start.relative(negative);
                start = pos;
                nextState = level.getBlockState(pos.relative(negative));
                BigCannonEnd negativeEnd = startEnd;

                while(true) {
                    if (this.isValidCannonBlock(level, nextState, start.relative(negative)) && this.isConnectedToCannon(level, nextState, start.relative(negative), negative, material)) {
                        start = start.relative(negative);
                        if (!((BigCannonBlock)nextState.getBlock()).isComplete(nextState)) {
                            throw hasIncompleteCannonBlocks(start);
                        }

                        cannonBlocks.add(new StructureTemplate.StructureBlockInfo(start, nextState, this.getBlockEntityNBT(level, start)));
                        ++this.backExtensionLength;
                        ++cannonLength;
                        negativeEnd = ((BigCannonBlock)nextState.getBlock()).getOpeningType(level, nextState, start);
                        if (this.hasCannonLoaderInside(level, nextState, start)) {
                            throw cannonLoaderInsideDuringAssembly(start);
                        }

                        nextState = level.getBlockState(start.relative(negative));
                        if (cannonLength > getMaxCannonLength()) {
                            throw cannonTooLarge();
                        }

                        if (negativeEnd == BigCannonEnd.OPEN) {
                            continue;
                        }
                    }

                    BlockPos negativeEndPos = negativeEnd == BigCannonEnd.OPEN ? start : start.relative(positive);
                    if (positiveEnd == negativeEnd) {
                        throw invalidCannon();
                    }

                    boolean openEndFlag = positiveEnd == BigCannonEnd.OPEN;
                    this.initialOrientation = openEndFlag ? positive : negative;
                    this.startPos = openEndFlag ? negativeEndPos : positiveEndPos;
                    this.anchor = pos;
                    this.startPos = this.startPos.subtract(pos);
                    HolderLookup.Provider registries = level.registryAccess();

                    for(StructureTemplate.StructureBlockInfo blockInfo : cannonBlocks) {
                        BlockPos localPos = blockInfo.pos().subtract(pos);
                        StructureTemplate.StructureBlockInfo localBlockInfo = new StructureTemplate.StructureBlockInfo(localPos, blockInfo.state(), blockInfo.nbt());
                        this.getBlocks().put(localPos, localBlockInfo);
                        if (blockInfo.nbt() != null) {
                            BlockEntity be = BlockEntity.loadStatic(localPos, blockInfo.state(), blockInfo.nbt(), registries);
                            this.presentBlockEntities.put(localPos, be);
                            if (be instanceof IBigCannonBlockEntity) {
                                IBigCannonBlockEntity cbe = (IBigCannonBlockEntity)be;
                                if ((cbe.cannonBehavior()).isWelded()) {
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
        //TODO Create custom Ends/Breeches implementing LaserCannonBlock
        return state.getBlock() instanceof LaserCannonBlock;
    }

    //TODO Remove when redundant
    private boolean hasCannonLoaderInside(LevelAccessor level, BlockState state, BlockPos pos)
    {
        BlockEntity be = level.getBlockEntity(pos);
        if(be instanceof IBigCannonBlockEntity cannon)
        {
            BlockState containedState = (cannon.cannonBehavior()).block().state();
            return IBigCannonBlockEntity.isValidLoader(null, new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, containedState, null));
        }
        else
        {
            return false;
        }
    }

    private boolean isConnectedToCannon(LevelAccessor level, BlockState state, BlockPos pos, Direction connection, BigCannonMaterial material)
    {
        BigCannonBlock cBlock = (BigCannonBlock)state.getBlock();
        if(cBlock.getCannonMaterialInLevel(level, state, pos) != material)
        {
            return false;
        }
        else
        {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if(blockEntity instanceof IBigCannonBlockEntity)
            {
                IBigCannonBlockEntity cbe = (IBigCannonBlockEntity) blockEntity;
                blockEntity = level.getBlockEntity(pos.relative(connection.getOpposite()));
                if(blockEntity instanceof IBigCannonBlockEntity)
                {
                    IBigCannonBlockEntity cbe1 = (IBigCannonBlockEntity) blockEntity;
                    if((cbe.cannonBehavior()).isConnectedTo(connection.getOpposite()) && (cbe1.cannonBehavior()).isConnectedTo(connection))
                    {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    @Override
    public void onRedstoneUpdate(ServerLevel level, PitchOrientedContraptionEntity pitchOrientedContraptionEntity, boolean togglePower, int firePower, ControlPitchContraption controlPitchContraption)
    {
        if (togglePower && firePower > 0)
        {
            this.fireShot(level, pitchOrientedContraptionEntity);
        }
    }

    public int getMaxSafeCharges()
    {
        BigCannonMaterialProperties properties = this.cannonMaterial.properties();
        StructureTemplate.StructureBlockInfo breech = this.blocks.get(this.startPos.relative(this.initialOrientation.getOpposite()));
        if (breech == null)
        {
            return 0;
        }
        else
        {
            int materialStrength = properties.maxSafePropellantStress();
            int maxSafeCharges = Math.min(materialStrength, BigCannonBreechStrengthHandler.getStrength(breech.state().getBlock(), materialStrength));
            if (this.hasWeldedPenalty)
            {
                maxSafeCharges -= properties.weldStressPenalty();
            }
            return Math.max(maxSafeCharges, 0);
        }
    }

    @Override
    public void fireShot(ServerLevel level, PitchOrientedContraptionEntity pitchOrientedContraptionEntity)
    {
        ControlPitchContraption controller = pitchOrientedContraptionEntity.getController();
        BlockPos currentPos = this.startPos.immutable();
        int count = 0;
        RandomSource rand = level.getRandom();
        int maxSafeCharges = this.getMaxSafeCharges();
        boolean canFail = !(Boolean) CBCConfigs.server().failure.disableAllFailure.get();
        float spreadSub = this.cannonMaterial.properties().spreadReductionPerBarrel();
        PropellantContext propelCtx = new PropellantContext();
        List<StructureTemplate.StructureBlockInfo> projectileBlocks = new ArrayList();
        AbstractBigCannonProjectile projectile = null;
        BlockPos assemblyPos = null;
        float minimumSpread = this.cannonMaterial.properties().minimumSpread();
        HolderLookup.Provider registries = level.registryAccess();

        while(true)
        {
            BlockEntity blockEntity = this.presentBlockEntities.get(currentPos);
            if(blockEntity instanceof IBigCannonBlockEntity)
            {
                IBigCannonBlockEntity cbe = (IBigCannonBlockEntity) blockEntity;
                BigCannonBehavior behavior = cbe.cannonBehavior();
                StructureTemplate.StructureBlockInfo containedBlockInfo = behavior.block();
                StructureTemplate.StructureBlockInfo cannonInfo = this.blocks.get(currentPos);
                if(cannonInfo != null)
                {
                    label315:
                    {
                        Block block = containedBlockInfo.state().getBlock();
                        if(containedBlockInfo.state().isAir())
                        {
                            if (count == 0)
                            {
                                return;
                            }

                            if(projectile == null)
                            {
                                if(projectileBlocks.isEmpty())
                                {
                                    propelCtx.chargesUsed = Math.max(propelCtx.chargesUsed - 1.0F, 0.0F);
                                }
                                else if(canFail)
                                {
                                    this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int)propelCtx.chargesUsed);
                                    return;
                                }
                            }
                            else
                            {
                                propelCtx.barrelTravelled++;
                                if(cannonInfo.state().is(CBCTags.CBCBlockTags.REDUCES_SPREAD))
                                {
                                    propelCtx.spread = Math.max(propelCtx.spread - spreadSub, minimumSpread);
                                }
                            }
                        }
                        else
                        {
                            label311:
                            {
                                if(block instanceof BigCannonPropellantBlock)
                                {
                                    BigCannonPropellantBlock cpropel = (BigCannonPropellantBlock) block;
                                    if(!(block instanceof ProjectileBlock))
                                    {
                                        if(count == 0 && !cpropel.canBeIgnited(containedBlockInfo, this.initialOrientation))
                                        {
                                            return;
                                        }

                                        if(!propelCtx.addPropellant(cpropel, containedBlockInfo, this.initialOrientation) && canFail)
                                        {
                                            this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int)propelCtx.chargesUsed);
                                            return;
                                        }

                                        this.consumeBlock(behavior, currentPos, cpropel::consumePropellant, registries);
                                        if(canFail && (!cbe.blockCanHandle(cannonInfo) && rollBarrelBurst(rand) || propelCtx.stress > (float)maxSafeCharges && rollOverloadBurst(rand)))
                                        {
                                            this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int)propelCtx.chargesUsed);
                                            return;
                                        }

                                        break label311;
                                    }
                                }

                                if(block instanceof ProjectileBlock)
                                {
                                    ProjectileBlock<?> projBlock = (ProjectileBlock) block;
                                    if(projectile == null)
                                    {
                                        projectileBlocks.add(containedBlockInfo);
                                        if (assemblyPos == null)
                                        {
                                            assemblyPos = currentPos.immutable();
                                        }

                                        List<StructureTemplate.StructureBlockInfo> copy = ImmutableList.copyOf(projectileBlocks);
                                        ListIterator<StructureTemplate.StructureBlockInfo> projIter = projectileBlocks.listIterator();

                                        while(projIter.hasNext())
                                        {
                                            int i = projIter.nextIndex();
                                            StructureTemplate.StructureBlockInfo projInfo = projIter.next();
                                            Block projectileBlock = projInfo.state().getBlock();
                                            if (!(projectileBlock instanceof ProjectileBlock))
                                            {
                                                break label315;
                                            }

                                            ProjectileBlock<?> cproj1 = (ProjectileBlock) projectileBlock;
                                            if (!cproj1.isValidAddition(copy, projInfo, i, this.initialOrientation))
                                            {
                                                break label315;
                                            }
                                        }

                                        this.consumeBlock(behavior, currentPos, BigCannonBehavior::removeBlock, registries);
                                        if(cannonInfo.state().is(CBCTags.CBCBlockTags.REDUCES_SPREAD))
                                        {
                                            propelCtx.spread = Math.max(propelCtx.spread - spreadSub, minimumSpread);
                                        }

                                        if(projBlock.isComplete(projectileBlocks, this.initialOrientation))
                                        {
                                            projectile = projBlock.getProjectile(level, projectileBlocks);
                                            propelCtx.chargesUsed += projectile.addedChargePower();
                                        }
                                        break label311;
                                    }
                                }

                                if(canFail)
                                {
                                    this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int)propelCtx.chargesUsed);
                                    return;
                                }

                                this.consumeBlock(behavior, currentPos, BigCannonBehavior::removeBlock, registries);
                            }
                        }

                        currentPos = currentPos.relative(this.initialOrientation);
                        BlockState cannonState = cannonInfo.state();
                        Block cannonBlock = cannonState.getBlock();
                        if(cannonBlock instanceof BigCannonBlock)
                        {
                            BigCannonBlock cannon = (BigCannonBlock) cannonBlock;
                            if(cannon.getOpeningType(level, cannonState, currentPos) == BigCannonEnd.OPEN)
                            {
                                count++;
                            }
                        }
                        continue;
                    }

                    if(canFail)
                    {
                        this.fail(currentPos, level, pitchOrientedContraptionEntity, behavior.blockEntity, (int)propelCtx.chargesUsed);
                    }

                    return;
                }
            }

            label324:
            {
                if(projectile == null && !projectileBlocks.isEmpty())
                {
                    StructureTemplate.StructureBlockInfo info = projectileBlocks.getFirst();
                    Block projectileBlock = info.state().getBlock();
                    if(!(projectileBlock instanceof ProjectileBlock))
                    {
                        if (canFail)
                        {
                            this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
                        }

                        return;
                    }

                    ProjectileBlock<?> projBlock = (ProjectileBlock) projectileBlock;
                    int remaining = projBlock.getExpectedSize() - projectileBlocks.size();
                    //TODO Check if this actually works
                    if(remaining < 1)
                    {
                        if(canFail)
                        {
                            this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
                        }

                        return;
                    }

                    for(int i = 0; i < remaining; ++i)
                    {
                        StructureTemplate.StructureBlockInfo additionalInfo = this.blocks.remove(currentPos);
                        if (additionalInfo == null)
                        {
                            if(canFail)
                            {
                                this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
                            }

                            return;
                        }

                        projectileBlocks.add(additionalInfo);
                        List<StructureTemplate.StructureBlockInfo> copy = ImmutableList.copyOf(projectileBlocks);
                        ListIterator<StructureTemplate.StructureBlockInfo> projIter = projectileBlocks.listIterator();

                        while(projIter.hasNext())
                        {
                            int j = projIter.nextIndex();
                            StructureTemplate.StructureBlockInfo projInfo = projIter.next();
                            Block block = projInfo.state().getBlock();
                            if (!(block instanceof ProjectileBlock))
                            {
                                break label324;
                            }

                            ProjectileBlock<?> cproj1 = (ProjectileBlock) block;
                            if (!cproj1.isValidAddition(copy, projInfo, j, this.initialOrientation))
                            {
                                break label324;
                            }
                        }

                        currentPos = currentPos.relative(this.initialOrientation);
                    }

                    assemblyPos = currentPos.immutable().relative(this.initialOrientation.getOpposite());
                    if(projBlock.isComplete(projectileBlocks, this.initialOrientation))
                    {
                        projectile = projBlock.getProjectile(level, projectileBlocks);
                        propelCtx.chargesUsed += projectile.addedChargePower();
                    }
                    else if(canFail)
                    {
                        this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
                        return;
                    }
                }

                Vec3 spawnPos = pitchOrientedContraptionEntity.toGlobalVector(Vec3.atCenterOf(currentPos.relative(this.initialOrientation)), 0.0F);
                Vec3 centerPos = pitchOrientedContraptionEntity.toGlobalVector(Vec3.atCenterOf(BlockPos.ZERO), 0.0F);
                Vec3 vec = spawnPos.subtract(centerPos).normalize();
                spawnPos = spawnPos.subtract(vec.scale(2.0F));
                if(propelCtx.chargesUsed < minimumSpread)
                {
                    propelCtx.chargesUsed = minimumSpread;
                }

                float recoilMagnitude = 0.0F;
                if (projectile != null)
                {
                    //TODO Maybe use IntegratedPropellantProjectile for power calculation
                    if(projectile instanceof IntegratedPropellantProjectile)
                    {
                        IntegratedPropellantProjectile integPropel = (IntegratedPropellantProjectile) projectile;
                        if(!projectileBlocks.isEmpty() && !propelCtx.addIntegratedPropellant(integPropel, projectileBlocks.getFirst(), this.initialOrientation) && canFail)
                        {
                            this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
                            return;
                        }
                    }

                    StructureTemplate.StructureBlockInfo muzzleInfo = this.blocks.get(currentPos);
                    if(canFail && muzzleInfo != null && !muzzleInfo.state().isAir())
                    {
                        this.fail(currentPos, level, pitchOrientedContraptionEntity, (BlockEntity)null, (int)propelCtx.chargesUsed);
                        return;
                    }

                    projectile.setPos(spawnPos);
                    projectile.setChargePower(propelCtx.chargesUsed);
                    //TODO Max velocity or smth
                    projectile.shoot(vec.x, vec.y, vec.z, propelCtx.chargesUsed, propelCtx.spread);
                    projectile.addUntouchableEntity(pitchOrientedContraptionEntity, 1);
                    Entity vehicle = pitchOrientedContraptionEntity.getVehicle();
                    if(vehicle != null && CBCEntityTypes.CANNON_CARRIAGE.is(vehicle))
                    {
                        projectile.addUntouchableEntity(vehicle, 1);
                    }

                    level.addFreshEntity(projectile);
                    projectile.xRotO = projectile.getXRot();
                    projectile.yRotO = projectile.getYRot();
                    recoilMagnitude += projectile.addedRecoil();
                }

                //TODO Lower this a lot
                recoilMagnitude += propelCtx.recoil;
                recoilMagnitude *= CBCConfigs.server().cannons.bigCannonRecoilScale.getF();
                if(controller != null)
                {
                    controller.onRecoil(vec.scale((-recoilMagnitude)), centerPos, pitchOrientedContraptionEntity);
                }

                //TODO And rework this
                this.hasFired = true;
                float soundPower = Mth.clamp(propelCtx.chargesUsed / 16.0F, 0.0F, 1.0F);
                float tone = 2.0F + soundPower * -8.0F + level.random.nextFloat() * 4.0F - 2.0F;
                float pitch = (float)Mth.clamp(Math.pow(2.0F, (tone / 12.0F)), 0.0F, 2.0F);
                double shakeDistance = (propelCtx.chargesUsed * CBCConfigs.server().cannons.bigCannonBlastDistanceMultiplier.getF());
                float volume = 10.0F + soundPower * 30.0F;
                Vec3 plumePos = CBCCompatTransformers.transformVec3(level, spawnPos.subtract(vec), this.entity.position());
                propelCtx.smokeScale = Math.max(1.0F, propelCtx.smokeScale);
                BigCannonPlumeParticleData plumeParticle = new BigCannonPlumeParticleData(propelCtx.smokeScale, propelCtx.chargesUsed, 10);
                CannonBlastWaveEffectParticleData blastEffect = new CannonBlastWaveEffectParticleData(shakeDistance, CBCRegistryUtils.getSoundEventRegistry().wrapAsHolder(CBCSoundEvents.FIRE_BIG_CANNON.getMainEvent()), SoundSource.BLOCKS, volume, pitch, 2.0F, propelCtx.chargesUsed);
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

                if(projectile != null && CBCConfigs.server().munitions.projectilesCanChunkload.get())
                {
                    ChunkPos cpos1 = new ChunkPos(CBCCompatTransformers.transformBlockPos(level, BlockPos.containing(projectile.position())));
                    RitchiesProjectileLib.queueForceLoad(level, cpos1.x, cpos1.z);
                }

                return;
            }

            if(canFail)
            {
                this.fail(currentPos, level, pitchOrientedContraptionEntity, null, (int)propelCtx.chargesUsed);
            }

            return;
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

    private static boolean rollBarrelBurst(RandomSource random)
    {
        float f = CBCConfigs.server().failure.barrelChargeBurstChance.getF();
        return f != 0.0F && random.nextFloat() <= f;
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
        if (this.cannonMaterial.properties().failureMode() == BigCannonMaterialProperties.FailureMode.RUPTURE) {
            int failInt = Mth.ceil(failScale);
            BlockPos startPos = localPos.relative(this.initialOrientation.getOpposite(), failInt);

            for(int i = 0; i < failInt * 2 + 1; ++i) {
                BlockPos pos = startPos.relative(this.initialOrientation, i);
                this.blocks.remove(pos);
                this.presentBlockEntities.remove(pos);
            }

            ControlPitchContraption controller = entity.getController();
            if (controller != null) {
                controller.disassemble();
            }

            level.explode(null, failurePoint.x, failurePoint.y, failurePoint.z, 2.0F * failScale + 1.0F, Level.ExplosionInteraction.NONE);
        } else {
            Iterator<Map.Entry<BlockPos, StructureTemplate.StructureBlockInfo>> iter = this.blocks.entrySet().iterator();

            while(iter.hasNext()) {
                Map.Entry<BlockPos, StructureTemplate.StructureBlockInfo> entry = (Map.Entry)iter.next();
                this.presentBlockEntities.remove(entry.getKey());
                iter.remove();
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

    public void readNBT(Level level, CompoundTag tag, boolean clientData) {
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

    protected static class PropellantContext {
        public float chargesUsed = 0.0F;
        public float recoil = 0.0F;
        public float stress = 0.0F;
        public float smokeScale = 0.0F;
        public int barrelTravelled = 0;
        public float spread = 0.0F;
        public List<StructureTemplate.StructureBlockInfo> propellantBlocks = new ArrayList<>();

        protected PropellantContext()
        {
            //
        }

        public boolean addPropellant(BigCannonPropellantBlock propellant, StructureTemplate.StructureBlockInfo info, Direction initialOrientation)
        {
            this.propellantBlocks.add(info);
            if(!safeLoad(ImmutableList.copyOf(this.propellantBlocks), initialOrientation))
            {
                return false;
            }
            else
            {
                float power = Math.max(0.0F, propellant.getChargePower(info));
                this.chargesUsed += power;
                this.smokeScale += power;
                this.recoil = Math.max(0.0F, propellant.getRecoil(info));
                this.stress += propellant.getStressOnCannon(info);
                this.spread += propellant.getSpread(info);
                return true;
            }
        }

        public boolean addIntegratedPropellant(IntegratedPropellantProjectile propellant, StructureTemplate.StructureBlockInfo firstInfo, Direction initialOrientation)
        {
            ImmutableList.Builder<StructureTemplate.StructureBlockInfo> builder = ImmutableList.builder();
            propellantBlocks.forEach(builder::add);
            List<StructureTemplate.StructureBlockInfo> copy = builder.add(firstInfo).build();
            if (!safeLoad(copy, initialOrientation))
            {
                return false;
            }
            else
            {
                float power = Math.max(0.0F, propellant.getChargePower());
                this.chargesUsed += power;
                this.smokeScale += power;
                this.stress += propellant.getStressOnCannon();
                this.spread += propellant.getSpread();
                return true;
            }
        }

        public static boolean safeLoad(List<StructureTemplate.StructureBlockInfo> propellant, Direction orientation)
        {
            Map<Block, Integer> allowedCounts = new HashMap();
            Set<Block> foundBlocks = new HashSet();
            ListIterator<StructureTemplate.StructureBlockInfo> iter = propellant.listIterator();

            while(true)
            {
                if(!iter.hasNext())
                {
                    return true;
                }

                int index = iter.nextIndex();
                StructureTemplate.StructureBlockInfo info = iter.next();
                Block block = info.state().getBlock();
                if(!(block instanceof BigCannonPropellantBlock))
                {
                    break;
                }

                BigCannonPropellantBlock cpropel = (BigCannonPropellantBlock) block;
                if(!cpropel.isValidAddition(info, index, orientation))
                {
                    break;
                }

                BigCannonPropellantCompatibilities compatibilities = BigCannonPropellantCompatibilityHandler.getCompatibilities(block);
                boolean firstAndPreviouslyUnrestricted = false;
                if(!foundBlocks.contains(block))
                {
                    foundBlocks.add(block);

                    for(Map.Entry<Block, Integer> entry : compatibilities.validPropellantCounts().entrySet())
                    {
                        Block block1 = entry.getKey();
                        int oldCount = allowedCounts.getOrDefault(block1, -1);
                        int newCount = entry.getValue();
                        if(newCount >= 0 && (oldCount < 0 || newCount < oldCount))
                        {
                            firstAndPreviouslyUnrestricted = block == block1 && !allowedCounts.containsKey(block);
                            allowedCounts.put(block1, newCount);
                        }
                    }
                }

                if(allowedCounts.containsKey(block) && !firstAndPreviouslyUnrestricted)
                {
                    int allowed = allowedCounts.get(block);
                    if(allowed <= 0)
                    {
                        return false;
                    }

                    allowedCounts.put(block, allowed - 1);
                }
            }

            return false;
        }
    }
}
