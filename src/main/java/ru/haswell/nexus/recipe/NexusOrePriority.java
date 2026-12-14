package ru.haswell.nexus.recipe;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.NexusItems;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.config.NexusConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Applies a configured mod-id preference to Haswell Nexus ore and ingot keys and common crafting recipes.
 * Forge exposes OreDictionary lists as unmodifiable; this class provides preferred-stack lookups and
 * narrows supported recipes to the highest-priority candidate instead of mutating those lists.
 */
public final class NexusOrePriority {
    private NexusOrePriority() {
    }

    /**
     * Returns a copy of the highest-priority stack for a Nexus ore or ingot key, or null when none
     * of the configured priority mods has registered a candidate.
     */
    public static ItemStack getPreferredOreStack(String oreDictionaryName) {
        if (oreDictionaryName == null || oreDictionaryName.isEmpty()
                || !isManagedOreDictionaryName(oreDictionaryName)) {
            return null;
        }
        Map<String, Integer> ranks = buildModRanks(NexusConfig.getOreModPriority());
        return findPreferredStack(OreDictionary.getOres(oreDictionaryName, false), ranks, false);
    }

    /** Runs after all mods have completed recipe registration during the load-complete phase. */
    @SuppressWarnings("unchecked")
    public static void applyConfiguredPriorities() {
        if (!NexusConfig.shouldApplyOrePriorityToCraftingRecipes()
                || NexusConfig.getOreModPriority().isEmpty()) {
            return;
        }

        Map<String, Integer> ranks = buildModRanks(NexusConfig.getOreModPriority());
        Map<String, ItemStack> preferredByOreName = buildPreferredOreMap(ranks);
        Map<Object, String> oreListsByIdentity = buildOreListIndex();
        List<IRecipe> recipes = (List<IRecipe>) CraftingManager.getInstance().getRecipeList();
        int changedInputs = 0;
        int changedOutputs = 0;

        for (int i = 0; i < recipes.size(); i++) {
            IRecipe recipe = recipes.get(i);
            if (!isSupportedRecipe(recipe)) {
                continue;
            }

            changedInputs += normalizeRecipeInputs(recipe, preferredByOreName, oreListsByIdentity, ranks);

            if (!(recipe instanceof PreferredOutputRecipe)) {
                ItemStack originalOutput = recipe.getRecipeOutput();
                ItemStack preferredOutput = findPreferredReplacement(
                        originalOutput, preferredByOreName, ranks
                );
                if (preferredOutput != null && !sameItemAndMetadata(originalOutput, preferredOutput)) {
                    recipes.set(i, new PreferredOutputRecipe(recipe, preferredOutput, originalOutput.stackSize));
                    changedOutputs++;
                }
            }
        }

        if (changedInputs > 0 || changedOutputs > 0) {
            FMLLog.info("Haswell Nexus applied ore priorities to %d crafting inputs and %d outputs.",
                    changedInputs, changedOutputs);
        }
    }

    private static Map<String, Integer> buildModRanks(List<String> priority) {
        Map<String, Integer> ranks = new HashMap<String, Integer>();
        for (int i = 0; i < priority.size(); i++) {
            String modId = priority.get(i);
            if (modId != null && !modId.trim().isEmpty()) {
                ranks.put(modId.trim().toLowerCase(Locale.ROOT), i);
            }
        }
        return ranks;
    }

    private static Map<String, ItemStack> buildPreferredOreMap(Map<String, Integer> ranks) {
        Map<String, ItemStack> preferred = new HashMap<String, ItemStack>();
        for (String oreName : getManagedOreDictionaryNames()) {
            ItemStack stack = findPreferredStack(OreDictionary.getOres(oreName, false), ranks, true);
            if (stack != null) {
                preferred.put(oreName, stack);
            }
        }
        return preferred;
    }

    private static Map<Object, String> buildOreListIndex() {
        Map<Object, String> namesByList = new IdentityHashMap<Object, String>();
        for (String oreName : getManagedOreDictionaryNames()) {
            List<ItemStack> stacks = OreDictionary.getOres(oreName, false);
            if (!stacks.isEmpty()) {
                namesByList.put(stacks, oreName);
            }
        }
        return namesByList;
    }

    private static boolean isManagedOreDictionaryName(String oreName) {
        return getManagedOreDictionaryNames().contains(oreName);
    }

    private static List<String> getManagedOreDictionaryNames() {
        List<String> names = new ArrayList<String>();
        for (OreDefinition ore : NexusBlocks.getOres()) {
            names.add(ore.getOreDictionaryName());
        }
        for (NexusItems.IngotDefinition ingot : NexusItems.getIngots()) {
            names.add(ingot.getOreDictionaryName());
        }
        return names;
    }

    private static ItemStack findPreferredStack(List<ItemStack> candidates,
                                                Map<String, Integer> ranks,
                                                boolean recipeSafeOnly) {
        ItemStack preferred = null;
        int preferredRank = Integer.MAX_VALUE;
        for (ItemStack candidate : candidates) {
            if (candidate == null || candidate.getItem() == null
                    || (recipeSafeOnly && candidate.hasTagCompound())) {
                continue;
            }
            int rank = getModRank(candidate, ranks);
            if (rank < preferredRank) {
                preferred = candidate;
                preferredRank = rank;
            }
        }
        return preferred == null ? null : preferred.copy();
    }

    private static ItemStack findPreferredReplacement(ItemStack source,
                                                       Map<String, ItemStack> preferredByOreName,
                                                       Map<String, Integer> ranks) {
        if (source == null || source.getItem() == null || source.hasTagCompound()) {
            return null;
        }

        int sourceRank = getModRank(source, ranks);
        int bestRank = sourceRank;
        ItemStack best = null;
        for (int oreId : OreDictionary.getOreIDs(source)) {
            String oreName = OreDictionary.getOreName(oreId);
            ItemStack candidate = preferredByOreName.get(oreName);
            if (candidate == null || candidate.hasTagCompound()
                    || candidate.getItemDamage() == OreDictionary.WILDCARD_VALUE) {
                continue;
            }
            int rank = getModRank(candidate, ranks);
            if (rank < bestRank) {
                best = candidate;
                bestRank = rank;
            }
        }

        if (best == null) {
            return null;
        }
        ItemStack replacement = best.copy();
        replacement.stackSize = source.stackSize;
        return replacement;
    }

    private static int getModRank(ItemStack stack, Map<String, Integer> ranks) {
        GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(stack.getItem());
        if (identifier == null || identifier.modId == null) {
            return Integer.MAX_VALUE;
        }
        Integer rank = ranks.get(identifier.modId.toLowerCase(Locale.ROOT));
        return rank == null ? Integer.MAX_VALUE : rank;
    }

    private static boolean isSupportedRecipe(IRecipe recipe) {
        return recipe instanceof ShapedRecipes
                || recipe instanceof ShapelessRecipes
                || recipe instanceof ShapedOreRecipe
                || recipe instanceof ShapelessOreRecipe;
    }

    private static int normalizeRecipeInputs(IRecipe recipe,
                                             Map<String, ItemStack> preferredByOreName,
                                             Map<Object, String> oreListsByIdentity,
                                             Map<String, Integer> ranks) {
        if (recipe instanceof ShapedOreRecipe) {
            Object[] inputs = ((ShapedOreRecipe) recipe).getInput();
            int changed = 0;
            for (int i = 0; i < inputs.length; i++) {
                Object replacement = normalizeInput(inputs[i], preferredByOreName, oreListsByIdentity, ranks);
                if (replacement != inputs[i]) {
                    inputs[i] = replacement;
                    changed++;
                }
            }
            return changed;
        }

        if (recipe instanceof ShapelessOreRecipe) {
            ArrayList<Object> inputs = ((ShapelessOreRecipe) recipe).getInput();
            int changed = 0;
            for (int i = 0; i < inputs.size(); i++) {
                Object current = inputs.get(i);
                Object replacement = normalizeInput(current, preferredByOreName, oreListsByIdentity, ranks);
                if (replacement != current) {
                    inputs.set(i, replacement);
                    changed++;
                }
            }
            return changed;
        }

        if (recipe instanceof ShapedRecipes) {
            ItemStack[] inputs = ((ShapedRecipes) recipe).recipeItems;
            int changed = 0;
            for (int i = 0; i < inputs.length; i++) {
                ItemStack replacement = normalizeDirectStack(inputs[i], preferredByOreName, ranks);
                if (replacement != null) {
                    inputs[i] = replacement;
                    changed++;
                }
            }
            return changed;
        }

        if (recipe instanceof ShapelessRecipes) {
            List inputs = ((ShapelessRecipes) recipe).recipeItems;
            int changed = 0;
            for (int i = 0; i < inputs.size(); i++) {
                Object current = inputs.get(i);
                if (!(current instanceof ItemStack)) {
                    continue;
                }
                ItemStack replacement = normalizeDirectStack((ItemStack) current, preferredByOreName, ranks);
                if (replacement != null) {
                    inputs.set(i, replacement);
                    changed++;
                }
            }
            return changed;
        }

        return 0;
    }

    private static Object normalizeInput(Object input,
                                         Map<String, ItemStack> preferredByOreName,
                                         Map<Object, String> oreListsByIdentity,
                                         Map<String, Integer> ranks) {
        if (input instanceof ArrayList) {
            String oreName = oreListsByIdentity.get(input);
            ItemStack preferred = oreName == null ? null : preferredByOreName.get(oreName);
            if (preferred != null) {
                ArrayList<ItemStack> singlePreferred = new ArrayList<ItemStack>(1);
                singlePreferred.add(preferred.copy());
                return singlePreferred;
            }
        }

        if (input instanceof ItemStack) {
            ItemStack replacement = normalizeDirectStack((ItemStack) input, preferredByOreName, ranks);
            if (replacement != null) {
                return replacement;
            }
        }
        return input;
    }

    private static ItemStack normalizeDirectStack(ItemStack input,
                                                   Map<String, ItemStack> preferredByOreName,
                                                   Map<String, Integer> ranks) {
        ItemStack replacement = findPreferredReplacement(input, preferredByOreName, ranks);
        if (replacement == null || replacement.getItemDamage() == OreDictionary.WILDCARD_VALUE
                || sameItemAndMetadata(input, replacement)) {
            return null;
        }
        return replacement;
    }

    private static boolean sameItemAndMetadata(ItemStack first, ItemStack second) {
        return first != null && second != null
                && first.getItem() == second.getItem()
                && first.getItemDamage() == second.getItemDamage();
    }

    private static final class PreferredOutputRecipe implements IRecipe {
        private final IRecipe delegate;
        private final ItemStack preferredOutput;

        private PreferredOutputRecipe(IRecipe delegate, ItemStack preferredOutput, int outputCount) {
            this.delegate = delegate;
            this.preferredOutput = preferredOutput.copy();
            this.preferredOutput.stackSize = outputCount;
        }

        @Override
        public boolean matches(InventoryCrafting inventory, World world) {
            return delegate.matches(inventory, world);
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inventory) {
            ItemStack result = delegate.getCraftingResult(inventory);
            if (result == null || result.hasTagCompound()) {
                return result;
            }
            ItemStack output = preferredOutput.copy();
            output.stackSize = result.stackSize;
            return output;
        }

        @Override
        public int getRecipeSize() {
            return delegate.getRecipeSize();
        }

        @Override
        public ItemStack getRecipeOutput() {
            return preferredOutput.copy();
        }
    }
}
