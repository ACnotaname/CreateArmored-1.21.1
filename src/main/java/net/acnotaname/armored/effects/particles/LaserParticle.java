package net.acnotaname.armored.effects.particles;

import com.simibubi.create.content.trains.CubeParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import org.jetbrains.annotations.Nullable;

public class LaserParticle extends CubeParticle
{

    public LaserParticle(LaserParticleData laserParticleData, ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ)
    {
        super(world, x, y, z, motionX, motionY, motionZ);
        lifetime = laserParticleData.lifetime();
        setScale(laserParticleData.size());
        int color = laserParticleData.color().getColor();
        setColor((float) ((color >> 16) & 255) / 255, (float) ((color >> 8) & 255) / 255, (float) (color & 255) / 255);
    }

    public static class Provider implements ParticleProvider<LaserParticleData>
    {
        Provider()
        {

        }

        @Override
        public @Nullable Particle createParticle(LaserParticleData laserParticleData, ClientLevel clientLevel, double x, double y, double z, double motionX, double motionY, double motionZ)
        {
            return new LaserParticle(laserParticleData, clientLevel, x, y, z, motionX, motionY, motionZ);
        }
    }
}
