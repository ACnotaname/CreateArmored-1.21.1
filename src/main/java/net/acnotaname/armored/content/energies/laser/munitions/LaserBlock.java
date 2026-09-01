package net.acnotaname.armored.content.energies.laser.munitions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.simulated_team.simulated.util.SimColors;
import net.acnotaname.armored.index.ArmoredBlockEntities;
import net.acnotaname.armored.index.ArmoredEntities;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonProjectileBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.InertProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;

import java.util.function.IntFunction;

public class LaserBlock extends InertProjectileBlock
{
    private static final MapCodec<ProjectileBlock<?>> CODEC = simpleCodec(LaserBlock::new);

    public static final EnumProperty<LaserColor> COLOR = EnumProperty.create("color", LaserColor.class);

    public LaserBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(this.defaultBlockState().setValue(COLOR, LaserColor.MEDIA_OURPLE));
    }

    @Override
    public EntityType<? extends LaserProjectile> getAssociatedEntityType()
    {
        return ArmoredEntities.LASER_PROJECTILE.get();
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec()
    {
        return CODEC;
    }

    @Override
    public BlockEntityType<? extends BigCannonProjectileBlockEntity> getBlockEntityType()
    {
        return ArmoredBlockEntities.LASER_PROJECTILE.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR);
    }

    public enum LaserColor implements StringRepresentable
    {
        MEDIA_OURPLE(SimColors.MEDIA_OURPLE, "media_ourple"),
        WHITE(DyeColor.WHITE.getTextColor(), DyeColor.WHITE.getSerializedName()),
        ORANGE(DyeColor.ORANGE.getTextColor(), DyeColor.ORANGE.getSerializedName()),
        MAGENTA(DyeColor.MAGENTA.getTextColor(), DyeColor.MAGENTA.getSerializedName()),
        LIGHT_BLUE(DyeColor.LIGHT_BLUE.getTextColor(), DyeColor.LIGHT_BLUE.getSerializedName()),
        YELLOW(DyeColor.YELLOW.getTextColor(), DyeColor.YELLOW.getSerializedName()),
        LIME(DyeColor.LIME.getTextColor(), DyeColor.LIME.getSerializedName()),
        PINK(DyeColor.PINK.getTextColor(), DyeColor.PINK.getSerializedName()),
        GRAY(DyeColor.GRAY.getTextColor(), DyeColor.GRAY.getSerializedName()),
        LIGHT_GRAY(DyeColor.LIGHT_GRAY.getTextColor(), DyeColor.LIGHT_GRAY.getSerializedName()),
        CYAN(DyeColor.CYAN.getTextColor(), DyeColor.CYAN.getSerializedName()),
        PURPLE(DyeColor.PURPLE.getTextColor(), DyeColor.PURPLE.getSerializedName()),
        BLUE(DyeColor.BLUE.getTextColor(), DyeColor.BLUE.getSerializedName()),
        BROWN(DyeColor.BROWN.getTextColor(), DyeColor.BROWN.getSerializedName()),
        GREEN(DyeColor.GREEN.getTextColor(), DyeColor.GREEN.getSerializedName()),
        RED(DyeColor.RED.getTextColor(), DyeColor.RED.getSerializedName()),
        BLACK(DyeColor.BLACK.getTextColor(), DyeColor.BLACK.getSerializedName());

        public static final Codec<LaserColor> CODEC = StringRepresentable.fromValues(LaserColor::values);
        private static final IntFunction<LaserColor> BY_COLOR = ByIdMap.sparse(LaserColor::getColor, values(), LaserColor.MEDIA_OURPLE);
        private final int color;
        private final String serializedName;

        LaserColor(int color, String serializedName)
        {
            this.color = color;
            this.serializedName = serializedName;
        }

        public static LaserColor byColor(int color)
        {
            return BY_COLOR.apply(color);
        }

        public int getColor()
        {
            return color;
        }

        @Override
        public String getSerializedName()
        {
            return serializedName;
        }
    }
}
