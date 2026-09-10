package net.acnotaname.armored.index;

import com.simibubi.create.content.fluids.VirtualFluid;
import com.tterrag.registrate.util.entry.FluidEntry;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.CreateArmored;

public class ArmoredFluids
{
    private static final SimulatedRegistrate REGISTRATE = CreateArmored.getRegistrate();

    public static final FluidEntry<VirtualFluid> OXYGEN_PLASMA = REGISTRATE.virtualFluid("oxygen_plasma").lang("Oxygen Plasma").tag(ArmoredTags.Fluids.DENY_TRANSPORT, ArmoredTags.Fluids.PLASMA).register();
    public static final FluidEntry<VirtualFluid> CORAL_PLASMA = REGISTRATE.virtualFluid("coral_plasma").lang("Coral Fires").tag(ArmoredTags.Fluids.DENY_TRANSPORT, ArmoredTags.Fluids.PLASMA).register();
    public static final FluidEntry<VirtualFluid> ECM_PLASMA = REGISTRATE.virtualFluid("ecm_plasma").lang("ECM Fog").tag(ArmoredTags.Fluids.DENY_TRANSPORT, ArmoredTags.Fluids.PLASMA).register();

    public static void register()
    {
        //
    }
}
