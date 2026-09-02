package net.acnotaname.armored.util;

import net.acnotaname.armored.content.energies.laser.munitions.LaserBlock;
import net.acnotaname.armored.content.energies.plasma.ionizer.IonizerBlockEntity;
import net.acnotaname.armored.data.BlockGlassingTransformationHandler;
import net.acnotaname.armored.index.ArmoredBlocks;
import net.acnotaname.armored.index.ArmoredParticleTypes;
import net.acnotaname.armored.network.ArmoredNetwork;
import net.acnotaname.armored.network.ArmoredPacket;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.MainThreadPayloadHandler;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;


public class ArmoredEvents
{
    public static void register(IEventBus modEventBus, IEventBus forgeEventBus)
    {
        forgeEventBus.addListener(ArmoredEvents::onAddReloadListeners);
        modEventBus.addListener(ArmoredEvents::onRegisterPayloadHandlers);
        modEventBus.addListener(ArmoredEvents::onRegisterBlockColorHandlers);
        modEventBus.addListener(ArmoredEvents::onRegisterCapabilities);
        modEventBus.addListener(ArmoredParticleTypes::registerFactories);
    }

    public static void onAddReloadListeners(AddReloadListenerEvent event)
    {
        event.addListener(BlockGlassingTransformationHandler.ReloadListener.INSTANCE);
    }

    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event)
    {
        final PayloadRegistrar registrar = event.registrar(ArmoredNetwork.VERSION).executesOn(HandlerThread.MAIN);
        registrar.playBidirectional(ArmoredPacket.TYPE, ArmoredPacket.STREAM_CODEC, new MainThreadPayloadHandler<>(ArmoredPacket::handlePacket));
    }

    public static void onRegisterBlockColorHandlers(RegisterColorHandlersEvent.Block event)
    {
        event.register((state, blockAndTintGetter, blockPos, index) -> state.getValue(LaserBlock.COLOR).getColor(), ArmoredBlocks.LASER_PROJECTILE.get(), ArmoredBlocks.LIGHT_WAVE_PROJECTILE.get());
    }

    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event)
    {
        IonizerBlockEntity.registerCapabilities(event);
    }
}
