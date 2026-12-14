package ru.haswell.nexus;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraftforge.oredict.OreDictionary;
import ru.haswell.nexus.block.NexusOreBlock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Central registry of the ores curated by this mod. */
public final class NexusBlocks {
    // Values mirror BlocksItems.initBlocks() and IC2.generate() in the configured IC2 fork.
    public static final OreDefinition COPPER = new OreDefinition(
            "copper", "ore_copper", "IC2", "blockOreCopper", "ic2:blockOreCopper", "oreCopper",
            "Медная руда", 15, 10, 3.0F, 5.0F, 1, 1, OreDefinition.HeightProfile.COPPER);
    public static final OreDefinition TIN = new OreDefinition(
            "tin", "ore_tin", "IC2", "blockOreTin", "ic2:blockOreTin", "oreTin",
            "Оловянная руда", 25, 6, 3.0F, 5.0F, 1, 1, OreDefinition.HeightProfile.TIN);
    public static final OreDefinition URANIUM = new OreDefinition(
            "uranium", "ore_uranium", "IC2", "blockOreUran", "ic2:blockOreUran", "oreUranium",
            "Урановая руда", 20, 3, 4.0F, 6.0F, 2, 2, OreDefinition.HeightProfile.FULL_64);
    public static final OreDefinition LEAD = new OreDefinition(
            "lead", "ore_lead", "IC2", "blockOreLead", "ic2:blockOreLead", "oreLead",
            "Свинцовая руда", 8, 4, 2.0F, 4.0F, 1, 1, OreDefinition.HeightProfile.FULL_64);

    // Preserve IC2's worldgen order because all four generators consume the same Random.
    private static final List<OreDefinition> ORES = Collections.unmodifiableList(Arrays.asList(
            COPPER, TIN, URANIUM, LEAD
    ));

    private NexusBlocks() {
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
