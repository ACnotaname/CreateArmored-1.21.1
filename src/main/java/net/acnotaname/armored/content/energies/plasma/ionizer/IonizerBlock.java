package net.acnotaname.armored.content.energies.plasma.ionizer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.ComparatorUtil;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class IonizerBlock extends HorizontalDirectionalBlock implements IWrenchable, IBE<IonizerBlockEntity>
{
    private static final VoxelShaper SHAPE = VoxelShaper.forHorizontal(new AllShapes.Builder(Block.box(1, 1, 1, 15, 15, 15)).add(2, 0, 2, 14, 16, 14).add(3.5, 3.5, 0, 12.5, 12.5, 16).build(), Direction.NORTH);
    public static final MapCodec<IonizerBlock> CODEC = RecordCodecBuilder.mapCodec((i) -> i.group(propertiesCodec(), Codec.INT.fieldOf("capabilityMultiplier").forGetter((b) -> b.capabilityMultiplier)).apply(i, IonizerBlock::new));
    private final int capabilityMultiplier;

    public IonizerBlock(Properties properties, int capabilityMultiplier)
    {
        super(properties);
        this.capabilityMultiplier = capabilityMultiplier;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec()
    {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getClockWise());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);
        AdvancementBehaviour.setPlacedBy(level, pos, placer);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos)
    {
        SmartFluidTankBehaviour fluidBehaviour = BlockEntityBehaviour.get(level, pos, SmartFluidTankBehaviour.OUTPUT);
        if(fluidBehaviour == null)
        {
            return 0;
        }
        SmartFluidTank primaryHandler = fluidBehaviour.getPrimaryHandler();
        return ComparatorUtil.fractionToRedstoneLevel((double) primaryHandler.getFluid().getAmount() / primaryHandler.getCapacity());
    }

    public int getCapabilityMultiplier()
    {
        return capabilityMultiplier;
    }

    @Override
    public Class<IonizerBlockEntity> getBlockEntityClass()
    {
        return IonizerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends  IonizerBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.IONIZER.get();
    }
}
