package ru.haswell.nexus;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraftforge.common.MinecraftForge;
import ru.haswell.nexus.command.ReplaceLoadedOresCommand;
import ru.haswell.nexus.config.NexusConfig;
import ru.haswell.nexus.recipe.NexusIngotRecipes;
import ru.haswell.nexus.recipe.NexusOrePriority;
import ru.haswell.nexus.world.NexusOreReplacementHandler;
import ru.haswell.nexus.world.NexusOreReplacer;
import ru.haswell.nexus.world.NexusWorldGenerator;

import java.io.File;

@Mod(
        modid = HaswellNexus.MOD_ID,
        name = HaswellNexus.MOD_NAME,
        version = HaswellNexus.VERSION,
        dependencies = "before:IC2"
)
public final class HaswellNexus {
    public static final String MOD_ID = "haswellnexus";
    public static final String MOD_NAME = "Haswell Nexus";
    public static final String VERSION = BuildVersion.VERSION;

    @Mod.Instance(MOD_ID)
    public static HaswellNexus INSTANCE;

    private NexusOreReplacementHandler oreReplacementHandler;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NexusConfig.load(getConfigurationFile(event.getSuggestedConfigurationFile().getParentFile()));
        NexusBlocks.registerBlocks();
        NexusBlocks.registerOreDictionaryEntries();
        NexusItems.registerItems();
        NexusItems.registerOreDictionaryEntries();
    }

    private static File getConfigurationFile(File configurationDirectory) {
        File configurationFile = new File(configurationDirectory, "HaswellNexus.cfg");
        File legacyConfigurationFile = new File(configurationDirectory, "haswellnexus.cfg");

        // Preserve settings from the first v1.0.0 build when it used the old lowercase filename.
        if (!configurationFile.exists() && legacyConfigurationFile.isFile()
                && !legacyConfigurationFile.renameTo(configurationFile)) {
            return legacyConfigurationFile;
        }
        return configurationFile;
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        oreReplacementHandler = new NexusOreReplacementHandler();
        MinecraftForge.EVENT_BUS.register(oreReplacementHandler);
        // Forge world/population events use MinecraftForge.EVENT_BUS; FML tick events use this bus.
        FMLCommonHandler.instance().bus().register(oreReplacementHandler);
        NexusIngotRecipes.registerFurnaceRecipes();
        GameRegistry.registerWorldGenerator(new NexusWorldGenerator(), 0);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        NexusOrePriority.applyConfiguredPriorities();
        NexusOreReplacer.logSourceMappings();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new ReplaceLoadedOresCommand(oreReplacementHandler));
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        if (oreReplacementHandler != null) {
            oreReplacementHandler.clearPendingWork();
        }
    }
}
