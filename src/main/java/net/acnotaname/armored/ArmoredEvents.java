package net.acnotaname.armored;

import net.acnotaname.armored.content.energies.BlockGlassingTransformationHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

public class ArmoredEvents
{
    public static void register(IEventBus modEventBus, IEventBus forgeEventBus)
    {
        forgeEventBus.addListener(ArmoredEvents::onAddReloadListeners);
    }

    public static void onAddReloadListeners(AddReloadListenerEvent event)
    {
        event.addListener(BlockGlassingTransformationHandler.ReloadListener.INSTANCE);
    }
}
