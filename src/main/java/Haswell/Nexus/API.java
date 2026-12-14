package Haswell.Nexus;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.NexusItems;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.config.NexusConfig;
import ru.haswell.nexus.recipe.NexusOrePriority;

/**
 * Public integration API with the exact fully qualified name Haswell.Nexus.API.
 * Keep this surface small and stable for optional integrations with other mods.
 */
public final class API {
    public static final String MOD_ID = "haswellnexus";

    private API() {
    }

    /**
     * Returns a Nexus-owned ore block by its stable material id (tin, copper, lead, uranium),
     * or null when the id is unknown or registration has not completed.
     */
    public static Block getOreBlock(String materialId) {
        return NexusBlocks.getOreBlock(materialId);
    }

    /** Returns the OreDictionary key used for this material, or null for an unknown id. */
    public static String getOreDictionaryName(String materialId) {
        OreDefinition definition = NexusBlocks.getOreDefinition(materialId);
        return definition == null ? null : definition.getOreDictionaryName();
    }

    /** Returns the shared Nexus ingot item, which uses metadata to identify copper, tin, or lead. */
    public static Item getIngotItem() {
        return NexusItems.getIngotItem();
    }

    /** Returns a Nexus ingot stack for copper, tin, or lead, or null for an unknown material. */
    public static ItemStack getIngotStack(String materialId) {
        return NexusItems.getIngotStack(materialId);
    }

    /** Returns the standard ingot OreDictionary key (ingotCopper, ingotTin, ingotLead). */
    public static String getIngotOreDictionaryName(String materialId) {
        NexusItems.IngotDefinition definition = NexusItems.getIngotDefinition(materialId);
        return definition == null ? null : definition.getOreDictionaryName();
    }

    /**
     * Returns a copy of the highest-priority stack for a Nexus ore or ingot key, or null when none
     * of the configured priority mods has registered a candidate. This does not change Forge's
     * shared, unmodifiable OreDictionary list.
     */
    public static ItemStack getPreferredOreStack(String oreDictionaryName) {
        return NexusOrePriority.getPreferredOreStack(oreDictionaryName);
    }

    /**
     * Returns whether Nexus expects the mapped source mod to generate ores before Nexus replaces
     * those blocks. When false, Nexus runs its own fallback world generator instead.
     */
    public static boolean usesSourceWorldgenForMappedOres() {
        return NexusConfig.useSourceWorldgenForMappedOres();
    }

    /** Returns whether this ore's source block is enabled for conversion to the Nexus block. */
    public static boolean isOreReplacementEnabled(String materialId) {
        OreDefinition definition = NexusBlocks.getOreDefinition(materialId);
        return definition != null && definition.isReplacementEnabled();
    }
}
