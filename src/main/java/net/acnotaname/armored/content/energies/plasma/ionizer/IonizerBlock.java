package net.acnotaname.armored.content.energies.plasma.ionizer;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.ComparatorUtil;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IonizerBlock extends Block implements IWrenchable, IBE<IonizerBlockEntity>
{
    //TODO Add rotation

    private static final VoxelShape SHAPE = new AllShapes.Builder(Block.box(1, 1, 1, 15, 15, 15)).add(2, 0, 2, 14, 16, 14).add(2, 2, 0, 14, 14, 16).build();

    public IonizerBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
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
        return ComparatorUtil.levelOfSmartFluidTank(level, pos);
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
