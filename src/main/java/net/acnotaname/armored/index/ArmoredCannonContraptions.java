package net.acnotaname.armored.index;

import net.minecraft.resources.ResourceLocation;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.cannon_types.CBCCannonContraptionTypes;
import rbasamoyai.createbigcannons.cannon_control.cannon_types.CannonContraptionTypeRegistry;
import rbasamoyai.createbigcannons.cannon_control.cannon_types.ICannonContraptionType;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ArmoredCannonContraptions implements ICannonContraptionType
{
    LASER_CANNON;

    private static final Map<ResourceLocation, ArmoredCannonContraptions> BY_ID = Arrays.stream(values()).collect(Collectors.toMap(ArmoredCannonContraptions::getId, Function.identity()));
    private final ResourceLocation id;

    private ArmoredCannonContraptions()
    {
        this.id = CreateBigCannons.resource(this.name().toLowerCase(Locale.ROOT));
        CannonContraptionTypeRegistry.register(this.id, this);
    }

    @Nullable
    public static ArmoredCannonContraptions byId(ResourceLocation loc)
    {
        return BY_ID.get(loc);
    }

    @Override
    public ResourceLocation getId()
    {
        return this.id;
    }

    public static void register()
    {
        //
    }
}
