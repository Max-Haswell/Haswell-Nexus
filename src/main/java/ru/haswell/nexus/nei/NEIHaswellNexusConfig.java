package ru.haswell.nexus.nei;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import ru.haswell.nexus.HaswellNexus;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.NexusItems;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.OreSourceMapping;
import ru.haswell.nexus.config.NexusConfig;
import ru.haswell.nexus.recipe.NexusOrePriority;

import java.util.List;

/** Optional client-side integration with the GTNH NEI item-hiding API. */
@SideOnly(Side.CLIENT)
public final class NEIHaswellNexusConfig implements IConfigureNEI {
    @Override
    public void loadConfig() {
        int hidden = 0;

        for (OreDefinition ore : NexusBlocks.getOres()) {
            if (!isNexusPreferred(ore.getOreDictionaryName())) {
                continue;
            }

            for (OreSourceMapping mapping : ore.getSourceMappings()) {
                if (!mapping.isReplacementEnabled()
                        || !NexusConfig.shouldHideSourceItemsInNEI(mapping.getModId())
                        || !isLowerPriorityThanNexus(mapping.getModId())) {
                    continue;
                }

                Block sourceBlock = mapping.getSourceBlock();
                if (sourceBlock == null) {
                    continue;
                }
                Item sourceItem = Item.getItemFromBlock(sourceBlock);
                if (sourceItem != null) {
                    API.hideItem(new ItemStack(sourceItem, 1, mapping.getMetadata()));
                    hidden++;
                }
            }
        }

        for (NexusItems.IngotDefinition ingot : NexusItems.getIngots()) {
            if (!isNexusPreferred(ingot.getOreDictionaryName())) {
                continue;
            }

            for (ItemStack candidate : OreDictionary.getOres(ingot.getOreDictionaryName(), false)) {
                if (candidate == null || candidate.getItem() == null || candidate.hasTagCompound()
                        || candidate.getItemDamage() == OreDictionary.WILDCARD_VALUE) {
                    continue;
                }
                GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(candidate.getItem());
                if (identifier == null || identifier.modId == null
                        || !NexusConfig.shouldHideSourceItemsInNEI(identifier.modId)
                        || !isLowerPriorityThanNexus(identifier.modId)) {
                    continue;
                }

                API.hideItem(candidate.copy());
                hidden++;
            }
        }

        if (hidden > 0) {
            FMLLog.info("Haswell Nexus registered %d lower-priority source stacks for hiding in GTNH NEI.", hidden);
        }
    }

    private static boolean isNexusPreferred(String oreDictionaryName) {
        ItemStack preferred = NexusOrePriority.getPreferredOreStack(oreDictionaryName);
        if (preferred == null || preferred.getItem() == null) {
            return false;
        }
        GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(preferred.getItem());
        return identifier != null && HaswellNexus.MOD_ID.equalsIgnoreCase(identifier.modId);
    }

    private static boolean isLowerPriorityThanNexus(String modId) {
        List<String> priority = NexusConfig.getOreModPriority();
        int nexusRank = findPriority(priority, HaswellNexus.MOD_ID);
        int sourceRank = findPriority(priority, modId);
        return nexusRank >= 0 && sourceRank > nexusRank;
    }

    private static int findPriority(List<String> priority, String modId) {
        if (modId == null) {
            return -1;
        }
        for (int i = 0; i < priority.size(); i++) {
            if (modId.equalsIgnoreCase(priority.get(i))) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String getName() {
        return HaswellNexus.MOD_NAME;
    }

    @Override
    public String getVersion() {
        return HaswellNexus.VERSION;
    }
}
