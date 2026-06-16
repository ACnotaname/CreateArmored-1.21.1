package net.acnotaname.armored.block;

import com.simibubi.create.AllShapes;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FiberOpticsBlock extends RotatedPillarBlock
{
    private final VoxelShaper shapes;

    public FiberOpticsBlock(Properties properties)
    {
        super(properties);
        this.shapes = this.makeShapes();
    }

    private VoxelShaper makeShapes()
    {
        VoxelShape base = Block.box(3.0F, 0.0F, 3.0F, 13.0F, 16.0F, 13.0F);
        return (new AllShapes.Builder(base)).forAxis();
    }

    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context)
    {
        return this.shapes.get(state.getValue(AXIS));
    }
}
