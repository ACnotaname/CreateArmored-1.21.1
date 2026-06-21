package net.acnotaname.armored.index;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntityRenderer;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockVisual;

public class ArmoredBlockEntities
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final BlockEntityEntry<FuzedBlockEntity> LASER_BLOCK = REGISTRATE.blockEntity("fuzed_block", FuzedBlockEntity::new).visual(() -> FuzedBlockVisual::new).renderer(() -> FuzedBlockEntityRenderer::new)
            .validBlocks(ArmoredBlocks.LASER).register();

    public static final BlockEntityEntry<BigCannonBlockEntity> LASER = REGISTRATE.blockEntity("laser", BigCannonBlockEntity::new).validBlocks(new NonNullSupplier[]{ArmoredBlocks.LOG_LASER_CHAMBER, ArmoredBlocks.WROUGHT_IRON_LASER_CHAMBEBR,
            ArmoredBlocks.CAST_IRON_LASER_BARREL, ArmoredBlocks.CAST_IRON_LASER_CHAMBEBR, ArmoredBlocks.BRONZE_LASER_BARREL, ArmoredBlocks.BRONZE_LASER_CHAMBEBR, ArmoredBlocks.STEEL_LASER_BARREL, ArmoredBlocks.BUILT_UP_STEEL_LASER_BARREL,
            ArmoredBlocks.STEEL_LASER_CHAMBEBR, ArmoredBlocks.BUILT_UP_STEEL_LASER_CHAMBEBR, ArmoredBlocks.THICK_STEEL_LASER_CHAMBEBR, ArmoredBlocks.NETHERSTEEL_LASER_BARREL, ArmoredBlocks.BUILT_UP_NETHERSTEEL_LASER_BARREL,
            ArmoredBlocks.NETHERSTEEL_LASER_CHAMBEBR, ArmoredBlocks.BUILT_UP_NETHERSTEEL_LASER_CHAMBEBR, ArmoredBlocks.THICK_NETHERSTEEL_LASER_CHAMBEBR}).register();

    public static void register()
    {
        //
    }
}
