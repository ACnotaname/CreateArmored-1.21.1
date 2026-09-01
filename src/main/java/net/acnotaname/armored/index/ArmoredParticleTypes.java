package net.acnotaname.armored.index;

import com.simibubi.create.foundation.particle.ICustomParticleData;
import com.simibubi.create.foundation.utility.CreateLang;
import net.acnotaname.armored.CreateArmored;
import net.acnotaname.armored.effects.particles.LaserParticleData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

//TODO
public enum ArmoredParticleTypes
{
    LASER(LaserParticleData::new);

    private final ParticleEntry<?> entry;

    <D extends ParticleOptions> ArmoredParticleTypes(Supplier<ICustomParticleData<D>> typeFactory)
    {
        String name = CreateLang.asId(this.name());
        this.entry = new ParticleEntry<>(name, typeFactory);
    }

    public static void register(IEventBus modEventBus)
    {
        ParticleEntry.REGISTER.register(modEventBus);
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerFactories(RegisterParticleProvidersEvent event)
    {
        for(ArmoredParticleTypes particle : values())
        {
            particle.entry.registerFactory(event);
        }

    }

    public ParticleType<?> get()
    {
        return this.entry.object.get();
    }

    public String parameter()
    {
        return this.entry.name;
    }

    private static class ParticleEntry<P extends ParticleOptions>
    {
        private static final DeferredRegister<ParticleType<?>> REGISTER = DeferredRegister.create(Registries.PARTICLE_TYPE, CreateArmored.MODID);
        private final String name;
        private final Supplier<? extends ICustomParticleData<P>> typeFactory;
        private final DeferredHolder<ParticleType<?>, ParticleType<P>> object;

        public ParticleEntry(String name, Supplier<? extends ICustomParticleData<P>> typeFactory)
        {
            this.name = name;
            this.typeFactory = typeFactory;
            this.object = REGISTER.register(name, () -> this.typeFactory.get().createType());
        }

        public void registerFactory(RegisterParticleProvidersEvent event)
        {
            (this.typeFactory.get()).register(this.object.get(), event);
        }
    }
}
