package ru.haswell.nexus.recipe;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.NexusItems;
import ru.haswell.nexus.OreDefinition;

/** Nexus-owned furnace routes from Nexus ore blocks to Nexus ingots. */
public final class NexusIngotRecipes {
    private static final float ORE_SMELTING_EXPERIENCE = 0.5F;

    private NexusIngotRecipes() {
    }

    /** Mirrors IC2's direct furnace route while keeping both input and output Nexus-owned. */
    public static void registerFurnaceRecipes() {
        registerFurnaceRecipe(NexusBlocks.COPPER, "copper");
        registerFurnaceRecipe(NexusBlocks.TIN, "tin");
        registerFurnaceRecipe(NexusBlocks.LEAD, "lead");
    }

    private static void registerFurnaceRecipe(OreDefinition ore, String ingotMaterialId) {
        ItemStack output = NexusItems.getIngotStack(ingotMaterialId);
        if (ore != null && ore.getBlock() != null && output != null) {
            GameRegistry.addSmelting(ore.getBlock(), output, ORE_SMELTING_EXPERIENCE);
        }
    }
}
