package ru.haswell.nexus;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import ru.haswell.nexus.config.NexusConfig;
import ru.haswell.nexus.world.NexusWorldGenerator;

@Mod(
        modid = HaswellNexus.MOD_ID,
        name = HaswellNexus.MOD_NAME,
        version = HaswellNexus.VERSION,
        dependencies = "before:IC2"
)
public final class HaswellNexus {
    public static final String MOD_ID = "haswellnexus";
    public static final String MOD_NAME = "Haswell.Nexus";
    public static final String VERSION = BuildVersion.VERSION;

    @Mod.Instance(MOD_ID)
    public static HaswellNexus INSTANCE;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NexusConfig.load(event.getSuggestedConfigurationFile());
        NexusBlocks.registerBlocks();
        NexusBlocks.registerOreDictionaryEntries();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.registerWorldGenerator(new NexusWorldGenerator(), 0);
    }
}
