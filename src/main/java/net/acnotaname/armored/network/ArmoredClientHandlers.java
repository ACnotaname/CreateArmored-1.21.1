package net.acnotaname.armored.network;

import net.acnotaname.armored.content.energies.laser.munitions.LaserExplosion;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Explosion;

public class ArmoredClientHandlers
{
    public static void addLaserExplosionFromServer(ClientboundLaserExplodePacket packet)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if(minecraft.level == null || minecraft.player == null)
        {
            return;
        }
        Explosion explosion = switch(packet.explosionType())
        {
            case LASER -> new LaserExplosion(minecraft.level, packet);
            case LIGHT_WAVE -> new LaserExplosion(minecraft.level, packet);
        };
        explosion.finalizeExplosion(true);
        minecraft.player.setDeltaMovement(minecraft.player.getDeltaMovement().add(packet.knockbackX(), packet.knockbackY(), packet.knockbackZ()));
    }
}
