package net.acnotaname.armored.index;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.energies.laser.munitions.LaserLensBlockEntity;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizerBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech.ScrewBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech.ScrewBreechBlockEntityRenderer;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech.ScrewBreechVisual;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockEntityRenderer;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechVisual;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.*;

public class ArmoredBlockEntities
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final BlockEntityEntry<LaserLensBlockEntity> LASER_LENS = REGISTRATE.blockEntity("laser_lens", LaserLensBlockEntity::new).validBlocks(ArmoredBlocks.CONCENTRATOR, ArmoredBlocks.DIFFUSER).register();

    public static final BlockEntityEntry<BigCannonProjectileBlockEntity> LASER_PROJECTILE = REGISTRATE.blockEntity("laser_projectile", BigCannonProjectileBlockEntity::new).validBlocks(ArmoredBlocks.LASER_PROJECTILE,
            ArmoredBlocks.LIGHT_WAVE_PROJECTILE).register();

    public static final BlockEntityEntry<BigCannonBlockEntity> LASER = REGISTRATE.blockEntity("laser", BigCannonBlockEntity::new).validBlocks(ArmoredBlocks.LOG_LASER_CHAMBER, ArmoredBlocks.WROUGHT_IRON_LASER_CHAMBEBR,
            ArmoredBlocks.CAST_IRON_LASER_BARREL, ArmoredBlocks.CAST_IRON_LASER_CHAMBEBR, ArmoredBlocks.BRONZE_LASER_BARREL, ArmoredBlocks.BRONZE_LASER_CHAMBEBR, ArmoredBlocks.STEEL_LASER_BARREL, ArmoredBlocks.BUILT_UP_STEEL_LASER_BARREL,
            ArmoredBlocks.STEEL_LASER_CHAMBEBR, ArmoredBlocks.BUILT_UP_STEEL_LASER_CHAMBEBR, ArmoredBlocks.THICK_STEEL_LASER_CHAMBEBR, ArmoredBlocks.NETHERSTEEL_LASER_BARREL, ArmoredBlocks.BUILT_UP_NETHERSTEEL_LASER_BARREL,
            ArmoredBlocks.NETHERSTEEL_LASER_CHAMBER, ArmoredBlocks.BUILT_UP_NETHERSTEEL_LASER_CHAMBER, ArmoredBlocks.THICK_NETHERSTEEL_LASER_CHAMBER).register();

    public static final BlockEntityEntry<BigCannonEndBlockEntity> LASER_END = REGISTRATE.blockEntity("laser_end", BigCannonEndBlockEntity::new)
            .validBlocks(ArmoredBlocks.LOG_LASER_END, ArmoredBlocks.WROUGHT_IRON_LASER_END, ArmoredBlocks.CAST_IRON_LASER_END, ArmoredBlocks.BRONZE_LASER_END).register();

    public static final BlockEntityEntry<SlidingBreechBlockEntity> LASER_SLIDING_BREECH = REGISTRATE.blockEntity("laser_sliding_breech", SlidingBreechBlockEntity::new).visual(() -> SlidingBreechVisual::new, false)
            .renderer(() -> SlidingBreechBlockEntityRenderer::new).validBlocks(ArmoredBlocks.CAST_IRON_LASER_SLIDING_BREECH, ArmoredBlocks.BRONZE_LASER_SLIDING_BREECH, ArmoredBlocks.STEEL_LASER_SLIDING_BREECH).register();

    public static final BlockEntityEntry<ScrewBreechBlockEntity> LASER_SCREW_BREECH = REGISTRATE.blockEntity("laser_screw_breech", ScrewBreechBlockEntity::new).visual(ScrewBreechVisual::factory, false)
            .renderer(() -> ScrewBreechBlockEntityRenderer::new).validBlocks(ArmoredBlocks.STEEL_LASER_SCREW_BREECH, ArmoredBlocks.NETHERSTEEL_LASER_SCREW_BREECH).register();

    public static final BlockEntityEntry<IonizerBlockEntity> IONIZER = REGISTRATE.blockEntity("ionizer", IonizerBlockEntity::new).validBlocks(ArmoredBlocks.COPPER_IONIZER, ArmoredBlocks.PLATINUM_IONIZER).register();

    public static void register()
    {
        //
    }
}
