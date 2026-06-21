package net.acnotaname.armored.index;

import com.simibubi.create.AllContraptionTypes;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.Contraption;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.content.energies.laser.MountedLaserContraption;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import rbasamoyai.createbigcannons.CreateBigCannons;

import java.util.function.Supplier;

public class ArmoredContraptions
{
    public static final Holder.Reference<ContraptionType> LASER_CANNON = register("mounted_laser_cannon", MountedLaserContraption::new);

    private static Holder.Reference<ContraptionType> register(String name, Supplier<? extends Contraption> factory)
    {
        ContraptionType type = new ContraptionType(factory);
        AllContraptionTypes.BY_LEGACY_NAME.put(name, type);
        return Registry.registerForHolder(CreateBuiltInRegistries.CONTRAPTION_TYPE, ResourceLocation.fromNamespaceAndPath(CreateArmored.MODID, name), type);
    }

    public static void register()
    {
        //
    }
}
