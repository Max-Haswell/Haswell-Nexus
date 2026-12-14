package ru.haswell.nexus;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraftforge.oredict.OreDictionary;
import ru.haswell.nexus.block.NexusOreBlock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Central registry of the ores curated by this mod. */
public final class NexusBlocks {
    // Values mirror BlocksItems.initBlocks() and IC2.generate() in the configured IC2 fork.
    public static final OreDefinition COPPER = new OreDefinition(
            "copper", "ore_copper", "IC2", "blockOreCopper", "oreCopper",
            "Медная руда", 15, 10, 3.0F, 5.0F, 1, 1, OreDefinition.HeightProfile.COPPER);
    public static final OreDefinition TIN = new OreDefinition(
            "tin", "ore_tin", "IC2", "blockOreTin", "oreTin",
            "Оловянная руда", 25, 6, 3.0F, 5.0F, 1, 1, OreDefinition.HeightProfile.TIN);
    public static final OreDefinition URANIUM = new OreDefinition(
            "uranium", "ore_uranium", "IC2", "blockOreUran", "oreUranium",
            "Урановая руда", 20, 3, 4.0F, 6.0F, 2, 2, OreDefinition.HeightProfile.FULL_64);
    public static final OreDefinition LEAD = new OreDefinition(
            "lead", "ore_lead", "IC2", "blockOreLead", "oreLead",
            "Свинцовая руда", 8, 4, 2.0F, 4.0F, 1, 1, OreDefinition.HeightProfile.FULL_64);

    // Preserve IC2's worldgen order because all four generators consume the same Random.
    private static final List<OreDefinition> ORES = Collections.unmodifiableList(Arrays.asList(
            COPPER, TIN, URANIUM, LEAD
    ));
    private static final List<OreSourceMapping> SOURCE_MAPPINGS = createSourceMappings();

    private NexusBlocks() {
    }

    private static List<OreSourceMapping> createSourceMappings() {
        List<OreSourceMapping> mappings = new ArrayList<OreSourceMapping>();

        // IC2's four separate ore blocks.
        addSourceMapping(mappings, COPPER, "IC2", "blockOreCopper", 0, "IC2.blockOreCopper");
        addSourceMapping(mappings, TIN, "IC2", "blockOreTin", 0, "IC2.blockOreTin");
        addSourceMapping(mappings, URANIUM, "IC2", "blockOreUran", 0, "IC2.blockOreUran");
        addSourceMapping(mappings, LEAD, "IC2", "blockOreLead", 0, "IC2.blockOreLead");

        // NuclearCraft stores several materials in one metadata block.
        addSourceMapping(mappings, COPPER, "NuclearCraft", "blockOre", 0, "NuclearCraft.blockOre.meta0");
        addSourceMapping(mappings, TIN, "NuclearCraft", "blockOre", 1, "NuclearCraft.blockOre.meta1");
        addSourceMapping(mappings, LEAD, "NuclearCraft", "blockOre", 2, "NuclearCraft.blockOre.meta2");
        addSourceMapping(mappings, URANIUM, "NuclearCraft", "blockOre", 4, "NuclearCraft.blockOre.meta4");

        // Immersive Engineering's overworld ore block: copper=0, lead=2.
        addSourceMapping(mappings, COPPER, "ImmersiveEngineering", "ore", 0,
                "ImmersiveEngineering.ore.meta0");
        addSourceMapping(mappings, LEAD, "ImmersiveEngineering", "ore", 2,
                "ImmersiveEngineering.ore.meta2");

        // GalaxySpace's generic overworld ore block: uranium=3. Restrict this shared block to the Overworld;
        // the mod's dedicated planet blocks are deliberately not mapped.
        mappings.add(new OreSourceMapping(
                URANIUM, "GalaxySpace", "ores", 3, "GalaxySpace.ores.meta3", 0
        ));
        URANIUM.addSourceMapping(mappings.get(mappings.size() - 1));

        return Collections.unmodifiableList(mappings);
    }

    private static void addSourceMapping(List<OreSourceMapping> mappings,
                                         OreDefinition ore,
                                         String modId,
                                         String registryName,
                                         int metadata,
                                         String configKey) {
        OreSourceMapping mapping = new OreSourceMapping(ore, modId, registryName, metadata, configKey);
        mappings.add(mapping);
        ore.addSourceMapping(mapping);
    }

    public static void registerBlocks() {
        for (OreDefinition definition : ORES) {
            NexusOreBlock block = new NexusOreBlock(definition);
            definition.setBlock(block);
            GameRegistry.registerBlock(block, definition.getRegistryName());
        }
    }

    public static void registerOreDictionaryEntries() {
        for (OreDefinition definition : ORES) {
            OreDictionary.registerOre(definition.getOreDictionaryName(), definition.getBlock());
        }
    }

    public static List<OreDefinition> getOres() {
        return ORES;
    }

    public static List<OreSourceMapping> getSourceMappings() {
        return SOURCE_MAPPINGS;
    }

    public static Block getOreBlock(String materialId) {
        if (materialId == null) {
            return null;
        }
        for (OreDefinition definition : ORES) {
            if (definition.getMaterialId().equalsIgnoreCase(materialId)) {
                return definition.getBlock();
            }
        }
        return null;
    }

    public static OreDefinition getOreDefinition(String materialId) {
        if (materialId == null) {
            return null;
        }
        for (OreDefinition definition : ORES) {
            if (definition.getMaterialId().equalsIgnoreCase(materialId)) {
                return definition;
            }
        }
        return null;
    }
}
