package net.acnotaname.armored.content.energies.laser;

import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonTubeBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

import java.util.function.Supplier;

public class LaserTubeBlock extends BigCannonTubeBlock implements LaserCannonBlock
{
    public LaserTubeBlock(Properties properties, BigCannonMaterial material, Supplier<CannonCastShape> cannonShape, VoxelShape base)
    {
        this(properties, material, cannonShape, base, base);
    }

    public LaserTubeBlock(Properties properties, BigCannonMaterial material, Supplier<CannonCastShape> cannonShape, VoxelShape visualShape, VoxelShape collisionShape)
    {
        super(properties, material, cannonShape, visualShape, collisionShape);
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

    @Override
    public BlockEntityType<? extends BigCannonBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER.get();
    }
}
