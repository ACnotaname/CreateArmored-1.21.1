package net.acnotaname.armored.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonProjectilePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.EntityPropertiesTypeHandler;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;

public class LaserProjectilePropertiesHandler extends EntityPropertiesTypeHandler<LaserProjectileProperties>
{
    private static final LaserProjectileProperties DEFAULT = new LaserProjectileProperties(BallisticPropertiesComponent.DEFAULT, EntityDamagePropertiesComponent.DEFAULT, BigCannonProjectilePropertiesComponent.DEFAULT, IntegratedPropellantProjectilePropertiesComponent.DEFAULT);

    public LaserProjectilePropertiesHandler()
    {
        //
    }

    @Override
    protected LaserProjectileProperties parseJson(ResourceLocation resourceLocation, JsonObject jsonObject) throws JsonParseException
    {
        String id = resourceLocation.toString();
        BallisticPropertiesComponent ballistics = BallisticPropertiesComponent.fromJson(id, jsonObject);
        EntityDamagePropertiesComponent damage = EntityDamagePropertiesComponent.fromJson(id, jsonObject);
        BigCannonProjectilePropertiesComponent bigCannonProperties = BigCannonProjectilePropertiesComponent.fromJson(id, jsonObject);
        IntegratedPropellantProjectilePropertiesComponent integratedPropellant = IntegratedPropellantProjectilePropertiesComponent.fromJson(id, jsonObject);
        return new LaserProjectileProperties(ballistics, damage, bigCannonProperties, integratedPropellant);
    }

    @Override
    protected LaserProjectileProperties readPropertiesFromNetwork(EntityType<?> entityType, FriendlyByteBuf friendlyByteBuf)
    {
        BallisticPropertiesComponent ballistics = BallisticPropertiesComponent.fromNetwork(friendlyByteBuf);
        EntityDamagePropertiesComponent damage = EntityDamagePropertiesComponent.fromNetwork(friendlyByteBuf);
        BigCannonProjectilePropertiesComponent bigCannonProperties = BigCannonProjectilePropertiesComponent.fromNetwork(friendlyByteBuf);
        IntegratedPropellantProjectilePropertiesComponent integratedPropellant = IntegratedPropellantProjectilePropertiesComponent.fromNetwork(friendlyByteBuf);
        return new LaserProjectileProperties(ballistics, damage, bigCannonProperties, integratedPropellant);
    }

    @Override
    protected void writePropertiesToNetwork(LaserProjectileProperties laserProjectileProperties, FriendlyByteBuf friendlyByteBuf)
    {
        laserProjectileProperties.ballistics().toNetwork(friendlyByteBuf);
        laserProjectileProperties.damage().toNetwork(friendlyByteBuf);
        laserProjectileProperties.bigCannonProperties().toNetwork(friendlyByteBuf);
        laserProjectileProperties.integratedPropellant().toNetwork(friendlyByteBuf);
    }

    @Override
    protected LaserProjectileProperties getNoPropertiesValue()
    {
        return DEFAULT;
    }
}
