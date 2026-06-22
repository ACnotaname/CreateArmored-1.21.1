package net.acnotaname.armored.content.energies.laser.cannon;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllShapes;
import com.simibubi.create.foundation.block.IBE;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

import java.util.function.Supplier;

public class LaserTubeBlock extends LaserCannonBaseBlock implements IBE<BigCannonBlockEntity>
{
    private final VoxelShaper visualShapes;
    private final VoxelShaper collisionShapes;
    private final Supplier<CannonCastShape> cannonShape;
    private final MapCodec<? extends DirectionalBlock> codec;

    public LaserTubeBlock(Properties properties, BigCannonMaterial material, Supplier<CannonCastShape> cannonShape, VoxelShape base)
    {
        this(properties, material, cannonShape, base, base);
    }

    public LaserTubeBlock(Properties properties, BigCannonMaterial material, Supplier<CannonCastShape> cannonShape, VoxelShape visualShape, VoxelShape collisionShape)
    {
        super(properties, material);
        this.visualShapes = (new AllShapes.Builder(visualShape)).forDirectional();
        this.collisionShapes = (new AllShapes.Builder(collisionShape)).forDirectional();
        this.cannonShape = cannonShape;
        this.codec = simpleCodec(this::fromSelf);
    }

    public static LaserTubeBlock verySmall(BlockBehaviour.Properties properties, BigCannonMaterial material)
    {
        return new LaserTubeBlock(properties, material, () -> CannonCastShape.VERY_SMALL, Block.box(2.0F, 0.0F, 2.0F, 14.0F, 16.0F, 14.0F));
    }

    public static LaserTubeBlock small(BlockBehaviour.Properties properties, BigCannonMaterial material)
    {
        return new LaserTubeBlock(properties, material, () -> CannonCastShape.SMALL, Block.box(1.0F, 0.0F, 1.0F, 15.0F, 16.0F, 15.0F));
    }

    public static LaserTubeBlock medium(BlockBehaviour.Properties properties, BigCannonMaterial material)
    {
        return new LaserTubeBlock(properties, material, () -> CannonCastShape.MEDIUM, Shapes.block());
    }

    public static LaserTubeBlock large(BlockBehaviour.Properties properties, BigCannonMaterial material)
    {
        return new LaserTubeBlock(properties, material, () -> CannonCastShape.LARGE, Block.box(-1.0F, 0.0F, -1.0F, 17.0F, 16.0F, 17.0F), Shapes.block());
    }

    public static LaserTubeBlock veryLarge(BlockBehaviour.Properties properties, BigCannonMaterial material)
    {
        return new LaserTubeBlock(properties, material, () -> CannonCastShape.VERY_LARGE, Block.box(-2.0F, 0.0F, -2.0F, 18.0F, 16.0F, 18.0F), Shapes.block());
    }

    private DirectionalBlock fromSelf(Properties properties)
    {
        return new LaserTubeBlock(properties, this.getCannonMaterial(), this.cannonShape, this.visualShapes.get(Direction.UP), this.collisionShapes.get(Direction.UP));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec()
    {
        return codec;
    }

    @Override
    public BigCannonEnd getDefaultOpeningType()
    {
        return BigCannonEnd.OPEN;
    }

    @Override
    public CannonCastShape getCannonShape()
    {
        return cannonShape.get();
    }

    @Override
    public boolean isComplete(BlockState blockState)
    {
        return true;
    }

    @Override
    public Class<BigCannonBlockEntity> getBlockEntityClass()
    {
        return BigCannonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BigCannonBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER.get();
    }
}
