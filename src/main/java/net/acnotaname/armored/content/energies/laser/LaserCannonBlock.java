package net.acnotaname.armored.content.energies.laser;

import org.jetbrains.annotations.NotNull;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;

public interface LaserCannonBlock extends BigCannonBlock
{
    @Override
    @NotNull
    default AbstractMountedCannonContraption getCannonContraption()
    {
        return new MountedLaserContraption();
    }
}
