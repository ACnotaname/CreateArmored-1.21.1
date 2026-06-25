package net.acnotaname.armored.data;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

public record IntegratedPropellantProjectilePropertiesComponent(float chargePower, float stressOnCannon, float spread)
{
    public static final IntegratedPropellantProjectilePropertiesComponent DEFAULT = new IntegratedPropellantProjectilePropertiesComponent(0, 0, 0);

    public static IntegratedPropellantProjectilePropertiesComponent fromJson(String id, JsonObject jsonObject)
    {
        float chargePower = Math.max(0, GsonHelper.getAsFloat(jsonObject, "charge_power", 0));
        float stressOnCannon = Math.max(0, GsonHelper.getAsFloat(jsonObject, "stress_on_cannon", 0));
        float spread = Math.max(0, GsonHelper.getAsFloat(jsonObject, "spread", 0));
        return new IntegratedPropellantProjectilePropertiesComponent(chargePower, stressOnCannon, spread);
    }

    public static IntegratedPropellantProjectilePropertiesComponent fromNetwork(FriendlyByteBuf buf)
    {
        return new IntegratedPropellantProjectilePropertiesComponent(buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    public void toNetwork(FriendlyByteBuf buf)
    {
        buf.writeFloat(this.chargePower).writeFloat(this.stressOnCannon).writeFloat(this.spread);
    }
}
