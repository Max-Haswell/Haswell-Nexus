package Haswell.Nexus;

import net.minecraft.block.Block;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;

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
}
