package net.acnotaname.armored.content.energies.laser.cannon;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.CannonContraptionProviderBlock;
import rbasamoyai.createbigcannons.cannons.InteractableCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.builtup.LayeredBigCannonBlockEntity;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.crafting.welding.WeldableBlock;
import rbasamoyai.createbigcannons.multiloader.NetworkPlatform;
import rbasamoyai.createbigcannons.network.ClientboundUpdateContraptionPacket;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public interface LaserCannonBlock extends WeldableBlock, CannonContraptionProviderBlock, InteractableCannonBlock
{
    BigCannonMaterial getCannonMaterial();

    @Override
    Direction getFacing(BlockState var1);

    default BigCannonEnd getOpeningType(@Nullable Level level, BlockState state, BlockPos pos)
    {
        return this.getDefaultOpeningType();
    }

    default BigCannonEnd getOpeningType(MountedBigCannonContraption contraption, BlockState state, BlockPos pos)
    {
        return this.getDefaultOpeningType();
    }

    BigCannonEnd getDefaultOpeningType();

    default BigCannonMaterial getCannonMaterialInLevel(LevelAccessor level, BlockState state, BlockPos pos)
    {
        return this.getCannonMaterial();
    }

    default boolean isImmovable(BlockState state)
    {
        return false;
    }

    default void onRemoveCannon(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if(!state.is(newState.getBlock()))
        {
            Direction facing = this.getFacing(state);
            Direction opposite = facing.getOpposite();
            BigCannonMaterial material = this.getCannonMaterial();
            BlockPos nextPos = pos.relative(facing);
            BlockState nextState = level.getBlockState(nextPos);
            BlockEntity nextBlockEntity = level.getBlockEntity(nextPos);
            if(this.canConnectToSide(state, facing))
            {
                Block block = nextState.getBlock();
                if(block instanceof LaserCannonBlock cannonBlock)
                {
                    if(cannonBlock.getCannonMaterialInLevel(level, nextState, nextPos) == material && cannonBlock.canConnectToSide(nextState, opposite) && nextBlockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
                    {
                        if(!cannonBlockEntity.cannonBehavior().isProtectedFromSurroundingRemovals())
                        {
                            cannonBlockEntity.cannonBehavior().setConnectedFace(opposite, false);
                            cannonBlockEntity.cannonBehavior().setWelded(opposite, false);
                            if(cannonBlockEntity instanceof LayeredBigCannonBlockEntity layered)
                            {
                                for(CannonCastShape layer : layered.getLayers().keySet())
                                {
                                    layered.setLayerConnectedTo(opposite, layer, false);
                                }
                            }

                            cannonBlockEntity.cannonBehavior().blockEntity.notifyUpdate();
                        }
                    }
                }
            }

            BlockPos prevPos = pos.relative(opposite);
            BlockState prevState = level.getBlockState(prevPos);
            BlockEntity prevBlockEntity = level.getBlockEntity(prevPos);
            if(this.canConnectToSide(state, opposite))
            {
                Block block = prevState.getBlock();
                if(block instanceof LaserCannonBlock cannonBlock)
                {
                    if(cannonBlock.getCannonMaterialInLevel(level, prevState, prevPos) == material && cannonBlock.canConnectToSide(prevState, facing) && prevBlockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
                    {
                        if(!cannonBlockEntity.cannonBehavior().isProtectedFromSurroundingRemovals())
                        {
                            cannonBlockEntity.cannonBehavior().setConnectedFace(facing, false);
                            cannonBlockEntity.cannonBehavior().setWelded(facing, false);
                            if(cannonBlockEntity instanceof LayeredBigCannonBlockEntity layered)
                            {
                                for(CannonCastShape layer : layered.getLayers().keySet())
                                {
                                    layered.setLayerConnectedTo(facing, layer, false);
                                }
                            }

                            cannonBlockEntity.cannonBehavior().blockEntity.notifyUpdate();
                        }
                    }
                }
            }
        }
    }

    default void playerWillDestroyBigCannon(Level level, BlockPos pos, BlockState state, Player player)
    {
        //
    }

    static void onPlace(Level level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if(block instanceof LaserCannonBlock cannonBlock)
        {
            Direction facing = cannonBlock.getFacing(state);
            Direction opposite = facing.getOpposite();
            Vec3 center = Vec3.atCenterOf(pos);
            Vec3 offset = Vec3.atBottomCenterOf(facing.getNormal()).scale(0.5F);
            BigCannonMaterial material = cannonBlock.getCannonMaterial();
            CannonCastShape shape = cannonBlock.getCannonShape();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if(blockEntity instanceof LayeredBigCannonBlockEntity layered)
            {
                layered.setBaseMaterial(material);
                layered.setLayer(shape, state.getBlock());
            }
            if(blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
            {
                BlockPos nextPos = pos.relative(facing);
                BlockState nextState = level.getBlockState(nextPos);
                if(cannonBlock.canConnectToSide(state, facing))
                {
                    Block nextBlock = nextState.getBlock();
                    if(nextBlock instanceof LaserCannonBlock nextCannonBlock)
                    {
                        if(nextCannonBlock.getCannonMaterialInLevel(level, nextState, nextPos) == material)
                        {
                            BlockEntity nextBlockEntity = level.getBlockEntity(nextPos);
                            if(nextBlockEntity instanceof IBigCannonBlockEntity nextCannonBlockEntity)
                            {
                                if(nextCannonBlock.canConnectToSide(nextState, opposite))
                                {
                                    connect:
                                    {
                                        cannonBlockEntity.cannonBehavior().setConnectedFace(facing, true);
                                        nextCannonBlockEntity.cannonBehavior().setConnectedFace(opposite, true);
                                        if(cannonBlockEntity instanceof LayeredBigCannonBlockEntity layered)
                                        {
                                            if(nextCannonBlockEntity instanceof LayeredBigCannonBlockEntity nextLayered)
                                            {
                                                Iterator<CannonCastShape> iterator = layered.getLayers().keySet().iterator();

                                                while(true)
                                                {
                                                    if(!iterator.hasNext())
                                                    {
                                                        break connect;
                                                    }

                                                    CannonCastShape layer = iterator.next();
                                                    layered.setLayerConnectedTo(facing, layer, true);
                                                    nextLayered.setLayerConnectedTo(opposite, layer, true);
                                                }
                                            }
                                        }

                                        if(cannonBlockEntity instanceof LayeredBigCannonBlockEntity layered)
                                        {
                                            CannonCastShape nextShape = nextCannonBlock.getCannonShape();

                                            for(CannonCastShape layer : layered.getLayers().keySet())
                                            {
                                                if (layer.diameter() <= nextShape.diameter())
                                                {
                                                    layered.setLayerConnectedTo(facing, layer, true);
                                                }
                                            }
                                        }
                                        else if(nextCannonBlockEntity instanceof LayeredBigCannonBlockEntity nextLayered)
                                        {
                                            for(CannonCastShape layer : nextLayered.getLayers().keySet())
                                            {
                                                if(layer.diameter() <= shape.diameter())
                                                {
                                                    nextLayered.setLayerConnectedTo(opposite, layer, true);
                                                }
                                            }
                                        }
                                    }

                                    nextCannonBlockEntity.cannonBehavior().blockEntity.notifyUpdate();
                                    if(level instanceof ServerLevel serverLevel)
                                    {
                                        Vec3 particlePos = center.add(offset);
                                        serverLevel.sendParticles(ParticleTypes.CRIT, particlePos.x, particlePos.y, particlePos.z, 10, 0.5F, 0.5F, 0.5F, 0.1);
                                    }
                                }
                            }
                        }
                    }
                }

                BlockPos prevPos = pos.relative(opposite);
                BlockState prevState = level.getBlockState(prevPos);
                if(cannonBlock.canConnectToSide(state, opposite))
                {
                    Block prevBlock = prevState.getBlock();
                    if(prevBlock instanceof LaserCannonBlock prevCannonBlock)
                    {
                        if(prevCannonBlock.getCannonMaterialInLevel(level, prevState, prevPos) == material)
                        {
                            BlockEntity prevBlockEntity = level.getBlockEntity(prevPos);
                            if(prevBlockEntity instanceof IBigCannonBlockEntity prevCannonBlockEntity)
                            {
                                if(prevCannonBlock.canConnectToSide(prevState, facing))
                                {
                                    connect:
                                    {
                                        cannonBlockEntity.cannonBehavior().setConnectedFace(opposite, true);
                                        prevCannonBlockEntity.cannonBehavior().setConnectedFace(facing, true);
                                        if (cannonBlockEntity instanceof LayeredBigCannonBlockEntity layered)
                                        {
                                            if(prevCannonBlockEntity instanceof LayeredBigCannonBlockEntity prevLayered)
                                            {
                                                Iterator<CannonCastShape> iterator = layered.getLayers().keySet().iterator();

                                                while(true)
                                                {
                                                    if(!iterator.hasNext())
                                                    {
                                                        break connect;
                                                    }

                                                    CannonCastShape layer = iterator.next();
                                                    layered.setLayerConnectedTo(opposite, layer, true);
                                                    prevLayered.setLayerConnectedTo(facing, layer, true);
                                                }
                                            }
                                        }

                                        if(cannonBlockEntity instanceof LayeredBigCannonBlockEntity layered)
                                        {
                                            CannonCastShape prevShape = prevCannonBlock.getCannonShape();

                                            for(CannonCastShape layer : layered.getLayers().keySet())
                                            {
                                                if (layer.diameter() <= prevShape.diameter())
                                                {
                                                    layered.setLayerConnectedTo(opposite, layer, true);
                                                }
                                            }
                                        }
                                        else if(prevCannonBlockEntity instanceof LayeredBigCannonBlockEntity prevLayered)
                                        {

                                            for(CannonCastShape layer : prevLayered.getLayers().keySet())
                                            {
                                                if(layer.diameter() <= shape.diameter())
                                                {
                                                    prevLayered.setLayerConnectedTo(facing, layer, true);
                                                }
                                            }
                                        }
                                    }

                                    prevCannonBlockEntity.cannonBehavior().blockEntity.notifyUpdate();
                                    if(level instanceof ServerLevel serverLevel)
                                    {
                                        Vec3 particlePos = center.add(offset.reverse());
                                        serverLevel.sendParticles(ParticleTypes.CRIT, particlePos.x, particlePos.y, particlePos.z, 10, 0.5F, 0.5F, 0.5F, 0.1);
                                    }
                                }
                            }
                        }
                    }
                }

                cannonBlockEntity.cannonBehavior().blockEntity.notifyUpdate();
            }
        }
    }

    static void writeAndSyncSingleBlockData(BlockEntity be, StructureTemplate.StructureBlockInfo oldInfo, AbstractContraptionEntity entity, Contraption contraption)
    {
        CompoundTag tag = be.saveWithFullMetadata(entity.level().registryAccess());
        tag.remove("x");
        tag.remove("y");
        tag.remove("z");
        StructureTemplate.StructureBlockInfo newInfo = new StructureTemplate.StructureBlockInfo(oldInfo.pos(), oldInfo.state(), tag);
        contraption.getBlocks().put(oldInfo.pos(), newInfo);
        NetworkPlatform.sendToClientTracking(ClientboundUpdateContraptionPacket.entity(entity, oldInfo.pos(), newInfo), entity);
    }

    static void writeAndSyncMultipleBlockData(Set<BlockPos> changed, AbstractContraptionEntity entity, AbstractMountedCannonContraption contraption)
    {
        Map<BlockPos, StructureTemplate.StructureBlockInfo> changes = new HashMap<>(changed.size());
        Map<BlockPos, StructureTemplate.StructureBlockInfo> blocks = contraption.getBlocks();

        for(BlockPos pos : changed)
        {
            StructureTemplate.StructureBlockInfo oldInfo = blocks.get(pos);
            CompoundTag tag = null;
            BlockEntity blockEntity = contraption.presentBlockEntities.get(pos);
            if(blockEntity != null)
            {
                tag = blockEntity.saveWithFullMetadata(entity.level().registryAccess());
                tag.remove("x");
                tag.remove("y");
                tag.remove("z");
            }
            StructureTemplate.StructureBlockInfo newInfo = new StructureTemplate.StructureBlockInfo(oldInfo.pos(), oldInfo.state(), tag);
            changes.put(pos, newInfo);
        }

        blocks.putAll(changes);
        NetworkPlatform.sendToClientTracking(ClientboundUpdateContraptionPacket.entity(entity, changes), entity);
    }

    @Override
    default boolean onInteractWhileAssembled(Player player, BlockPos localPos, Direction side, InteractionHand interactionHand, Level level, Contraption contraption, BlockEntity blockEntity, StructureTemplate.StructureBlockInfo info, PitchOrientedContraptionEntity entity)
    {
        return false;
    }

    @Override
    default boolean isWeldable(BlockState state)
    {
        return this.getCannonMaterial().properties().isWeldable();
    }

    @Override
    default int weldDamage()
    {
        return this.getCannonMaterial().properties().weldDamage();
    }

    @Override
    default boolean canWeldSide(Level level, Direction dir, BlockState state, BlockState otherState, BlockPos pos)
    {
        Block block = otherState.getBlock();
        if(block instanceof LaserCannonBlock cannonBlock)
        {
            if(cannonBlock.getCannonMaterial() == this.getCannonMaterial() && this.isWeldable(state) && cannonBlock.isWeldable(otherState) && this.canConnectToSide(state, dir) && cannonBlock.canConnectToSide(otherState, dir.getOpposite()))
            {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
                {
                    blockEntity = level.getBlockEntity(pos.relative(dir));
                    if(blockEntity instanceof IBigCannonBlockEntity nextCannonBlockEntity)
                    {
                        return (!cannonBlockEntity.cannonBehavior().isConnectedTo(dir) || !nextCannonBlockEntity.cannonBehavior().isConnectedTo(dir.getOpposite()));
                    }
                }
            }
        }
        return false;
    }

    @Override
    default void weldBlock(Level level, BlockState state, BlockPos pos, Direction dir)
    {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof IBigCannonBlockEntity cannonBlockEntity)
        {
            BigCannonBehavior behavior = cannonBlockEntity.cannonBehavior();
            behavior.setConnectedFace(dir, true);
            behavior.setWelded(dir, true);
            behavior.blockEntity.notifyUpdate();
        }
    }

    @Override
    @NotNull
    default AbstractMountedCannonContraption getCannonContraption()
    {
        return new MountedLaserContraption();
    }
}
