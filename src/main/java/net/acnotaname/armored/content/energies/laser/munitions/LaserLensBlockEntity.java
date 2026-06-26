package net.acnotaname.armored.content.energies.laser.munitions;

import dev.simulated_team.simulated.content.blocks.lasers.laser_pointer.LaserPointerBlock;
import dev.simulated_team.simulated.content.blocks.lasers.laser_pointer.LaserPointerBlockEntity;
import net.acnotaname.armored.content.energies.laser.cannon.LaserSlidingBreechBlock;
import net.acnotaname.armored.content.energies.laser.cannon.LaserTubeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;

public class LaserLensBlockEntity extends BlockEntity
{
    private static final int TICKS_TO = 100;
    private int ticksSince = 0;

    public LaserLensBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState)
    {
        super(type, pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LaserLensBlockEntity laserLensBlockEntity)
    {
        LaserLensBlock laserLensBlock = (LaserLensBlock) level.getBlockState(pos).getBlock();
        Direction dir = state.getValue(LaserLensBlock.FACING).getOpposite();
        pos = pos.relative(dir, 1);
        state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof LaserPointerBlockEntity laserPointerBlockEntity && state.getBlock() instanceof LaserPointerBlock)
        {
            HitResult hitResult = laserPointerBlockEntity.sensorInteraction.getClosestHitResult();
            if(state.getValue(LaserPointerBlock.POWERED) && hitResult instanceof BlockHitResult blockHitResult)
            {
                BlockPos hitPos = blockHitResult.getBlockPos();
                BlockState hitState = level.getBlockState(hitPos);
                BlockEntity hitBlockEntity = level.getBlockEntity(hitPos);
                boolean flag = false;
                BigCannonBehavior bigCannonBehavior = null;
                if(hitBlockEntity instanceof BigCannonBlockEntity bigCannonBlockEntity && hitState.getBlock() instanceof LaserTubeBlock)
                {
                    bigCannonBehavior = bigCannonBlockEntity.cannonBehavior();
                    flag = true;
                }
                else if(hitBlockEntity instanceof SlidingBreechBlockEntity && hitState.getBlock() instanceof LaserSlidingBreechBlock laserSlidingBreechBlock && laserSlidingBreechBlock.getOpeningType(level, hitState, hitPos) == BigCannonEnd.OPEN)
                {
                    hitPos = hitPos.relative(dir.getOpposite(), 1);
                    hitState = level.getBlockState(hitPos);
                    hitBlockEntity = level.getBlockEntity(hitPos);
                    if(hitBlockEntity instanceof BigCannonBlockEntity bigCannonBlockEntity && hitState.getBlock() instanceof LaserTubeBlock)
                    {
                        bigCannonBehavior = bigCannonBlockEntity.cannonBehavior();
                        flag = true;
                    }
                }

                if(flag)
                {
                    laserLensBlockEntity.ticksSince++;
                    if(laserLensBlockEntity.ticksSince >= TICKS_TO)
                    {
                        laserLensBlockEntity.ticksSince = 0;
                        StructureTemplate.StructureBlockInfo block = bigCannonBehavior.block();
                        if(block != BigCannonBehavior.EMPTY && block.state().getBlock() instanceof LaserBlock)
                        {
                            CompoundTag tag = block.nbt();
                            tag.putInt("Bump", tag.getInt("Bump") + 1);
                            bigCannonBehavior.loadBlock(new StructureTemplate.StructureBlockInfo(block.pos(), block.state(), tag));
                        }
                        else
                        {
                            LaserBlock.LaserColor color = LaserBlock.LaserColor.byColor(laserPointerBlockEntity.laserColor);
                            state = laserLensBlock.getStateForLoading().setValue(LaserBlock.COLOR, color);
                            CompoundTag tag = new CompoundTag(1);
                            tag.putInt("Bump", 0);
                            bigCannonBehavior.loadBlock(new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, state, tag));
                        }
                        if(bigCannonBehavior.block() != BigCannonBehavior.EMPTY)
                        {
                            level.playSound(null, hitPos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS);
                        }
                    }
                }
            }
        }
        else
        {
            laserLensBlockEntity.ticksSince = laserLensBlockEntity.ticksSince > 0 ? laserLensBlockEntity.ticksSince - 1 : 0;
        }
    }
}
