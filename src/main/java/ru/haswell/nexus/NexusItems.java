package ru.haswell.nexus;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import ru.haswell.nexus.item.NexusIngotItem;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Registry for Nexus-owned material items. */
public final class NexusItems {
    public static final class IngotDefinition {
        private final String materialId;
        private final String oreDictionaryName;
        private final int metadata;
        private final int ic2ReferenceMetadata;

        private IngotDefinition(String materialId, String oreDictionaryName, int metadata, int ic2ReferenceMetadata) {
            this.materialId = materialId;
            this.oreDictionaryName = oreDictionaryName;
            this.metadata = metadata;
            this.ic2ReferenceMetadata = ic2ReferenceMetadata;
        }

        public String getMaterialId() {
            return materialId;
        }

        public String getOreDictionaryName() {
            return oreDictionaryName;
        }

        public int getMetadata() {
            return metadata;
        }

        /** IC2 itemIngot metadata kept as a compatibility/reference value only; never resolved at runtime. */
        public int getIc2Metadata() {
            return ic2ReferenceMetadata;
        }
    }

    private static final List<IngotDefinition> INGOTS = Collections.unmodifiableList(Arrays.asList(
            new IngotDefinition("copper", "ingotCopper", 0, 0),
            new IngotDefinition("tin", "ingotTin", 1, 1),
            new IngotDefinition("lead", "ingotLead", 2, 5)
    ));

    private static NexusIngotItem ingotItem;

    private NexusItems() {
    }

    public static void registerItems() {
        ingotItem = new NexusIngotItem();
        GameRegistry.registerItem(ingotItem, "ingot");
    }

    public static void registerOreDictionaryEntries() {
        if (ingotItem == null) {
            return;
        }
        for (IngotDefinition ingot : INGOTS) {
            OreDictionary.registerOre(ingot.getOreDictionaryName(),
                    new ItemStack(ingotItem, 1, ingot.getMetadata()));
        }
    }

    public static List<IngotDefinition> getIngots() {
        return INGOTS;
    }

    public static IngotDefinition getIngotDefinition(String materialId) {
        if (materialId == null) {
            return null;
        }
        for (IngotDefinition ingot : INGOTS) {
            if (ingot.getMaterialId().equalsIgnoreCase(materialId)) {
                return ingot;
            }
        }
        return null;
    }

    public static IngotDefinition getIngotDefinition(int metadata) {
        for (IngotDefinition ingot : INGOTS) {
            if (ingot.getMetadata() == metadata) {
                return ingot;
            }
        }
        return null;
    }

    public static ItemStack getIngotStack(String materialId) {
        IngotDefinition ingot = getIngotDefinition(materialId);
        return ingotItem == null || ingot == null
                ? null
                : new ItemStack(ingotItem, 1, ingot.getMetadata());
    }

    public static NexusIngotItem getIngotItem() {
        return ingotItem;
    }
}
