package net.acnotaname.armored.item;

import net.acnotaname.armored.CreateArmored;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ArmoredItems
{
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateArmored.MODID);

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }
}
