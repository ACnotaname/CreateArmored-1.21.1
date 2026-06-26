package net.acnotaname.armored;

import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.index.*;
import net.acnotaname.armored.data.ArmoredDatagen;
import net.acnotaname.armored.network.ArmoredNetwork;
import net.acnotaname.armored.util.ArmoredEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateArmored.MODID)
public class CreateArmored
{
    public static final String MODID = "armored";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation SECTION = ResourceLocation.fromNamespaceAndPath(CreateArmored.MODID, CreateArmored.MODID);
    private static final NonNullSupplier<SimulatedRegistrate> REGISTRATE = NonNullSupplier.lazy(() -> (SimulatedRegistrate) new SimulatedRegistrate(SECTION, MODID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null));

    public CreateArmored(IEventBus modEventBus, ModContainer modContainer)
    {
        modEventBus.addListener(this::commonSetup);

        IEventBus forgeEventBus = NeoForge.EVENT_BUS;
        forgeEventBus.register(this);

        getRegistrate().registerEventListeners(modEventBus);
        getRegistrate().addRawLang("simulated.simulated_section.armored", "Armored");

        ArmoredMunitionProperties.register();
        ArmoredItems.register();
        ArmoredBlocks.register();
        ArmoredBlockEntities.register();
        ArmoredEntities.register();
        ArmoredCannonContraptions.register();

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modEventBus.addListener(ArmoredDatagen::gatherData);
        modEventBus.addListener(this::onRegister);

        ArmoredEvents.register(modEventBus, forgeEventBus);
        ArmoredNetwork.register();
    }

    private void commonSetup(FMLCommonSetupEvent event)
    {
        //
    }

    private void onRegister(RegisterEvent event)
    {
        ArmoredContraptions.register();
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        //
    }

    public static SimulatedRegistrate getRegistrate()
    {
        return REGISTRATE.get();
    }

    public static ResourceLocation resource(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
