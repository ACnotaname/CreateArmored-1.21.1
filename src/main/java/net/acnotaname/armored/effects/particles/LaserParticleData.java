package net.acnotaname.armored.effects.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.foundation.particle.ICustomParticleData;
import net.acnotaname.armored.content.energies.laser.munitions.LaserBlock;
import net.acnotaname.armored.index.ArmoredParticleTypes;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;


public class LaserParticleData implements ParticleOptions, ICustomParticleData<LaserParticleData>
{
    private static final MapCodec<LaserParticleData> CODEC = RecordCodecBuilder.mapCodec((i) -> i.group(
            Codec.INT.fieldOf("lifetime").forGetter(d -> d.lifetime),
            Codec.FLOAT.fieldOf("size").forGetter(d -> d.size),
            LaserBlock.LaserColor.CODEC.fieldOf("color").forGetter(d -> d.color))
            .apply(i, LaserParticleData::new));
    private static final StreamCodec<? super RegistryFriendlyByteBuf, LaserParticleData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, p -> p.lifetime,
            ByteBufCodecs.FLOAT,p -> p.size,
            CatnipStreamCodecBuilders.ofEnum(LaserBlock.LaserColor.class), p -> p.color,
            LaserParticleData::new);
    private final int lifetime;
    private final float size;
    private final LaserBlock.LaserColor color;

    public LaserParticleData(int lifetime, float size, LaserBlock.LaserColor color)
    {
        this.lifetime = lifetime;
        this.size = size;
        this.color = color;
    }

    public LaserParticleData()
    {
        this(10, 10, LaserBlock.LaserColor.MEDIA_OURPLE);
    }

    public int lifetime()
    {
        return lifetime;
    }

    public float size()
    {
        return size;
    }

    public LaserBlock.LaserColor color()
    {
        return color;
    }

    @Override
    public MapCodec<LaserParticleData> getCodec(ParticleType<LaserParticleData> type)
    {
        return CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, LaserParticleData> getStreamCodec()
    {
        return STREAM_CODEC;
    }

    @Override
    public ParticleProvider<LaserParticleData> getFactory()
    {
        return new LaserParticle.Provider();
    }

    @Override
    public ParticleType<?> getType()
    {
        return ArmoredParticleTypes.LASER.get();
    }
}
