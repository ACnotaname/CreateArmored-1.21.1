package net.acnotaname.armored.index;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntityRenderer;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockVisual;

public class ArmoredBlockEntities
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final BlockEntityEntry<FuzedBlockEntity> LASER_BLOCK = REGISTRATE.blockEntity("fuzed_block", FuzedBlockEntity::new).visual(() -> FuzedBlockVisual::new).renderer(() -> FuzedBlockEntityRenderer::new)
            .validBlocks(new NonNullSupplier[]{ArmoredBlocks.LASER}).register();

    public static void register()
    {
        //
    }
}
