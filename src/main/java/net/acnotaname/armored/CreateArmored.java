package net.acnotaname.armored;

import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.acnotaname.armored.block.ArmoredBlocks;
import net.acnotaname.armored.datagen.ArmoredDatagen;
import net.acnotaname.armored.item.ArmoredItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateArmored.MODID)
public class CreateArmored
{
    public static final String MODID = "armored";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final NonNullSupplier<SimulatedRegistrate> REGISTRATE = NonNullSupplier.lazy(() ->
            (SimulatedRegistrate) new SimulatedRegistrate(ResourceLocation.tryBuild(CreateArmored.MODID, CreateArmored.MODID), MODID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null));

    public CreateArmored(IEventBus modEventBus, ModContainer modContainer)
    {
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        ArmoredItems.register();
        ArmoredBlocks.register();

        modEventBus.addListener(this::addCreative);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        getRegistrate().registerEventListeners(modEventBus);
        modEventBus.addListener(ArmoredDatagen::gatherData);
    }

    private void commonSetup(FMLCommonSetupEvent event)
    {
        //
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        //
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
}
