package ru.haswell.nexus.world;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.config.NexusConfig;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

/** Replaces configured source-mod ore blocks with the corresponding Nexus blocks. */
public final class NexusOreReplacer {
    private NexusOreReplacer() {
    }

    public static boolean usesSourceWorldgen(OreDefinition ore) {
        return NexusConfig.useSourceWorldgenForMappedOres()
                && findSourceBlock(ore) != null;
    }

    /**
     * Replaces only exact registered source blocks in one already loaded chunk.
     * Returns the number of blocks changed; it never forces an unloaded chunk to load.
     */
    public static int replaceInChunk(World world, Chunk chunk) {
        if (world == null || chunk == null || world.isRemote
                || !(world.getChunkProvider() instanceof ChunkProviderServer)) {
            return 0;
        }

        ChunkProviderServer provider = (ChunkProviderServer) world.getChunkProvider();
        if (!provider.loadedChunkList.contains(chunk)) {
            return 0;
        }

        Map<Block, Block> replacements = getReplacementMap();
        if (replacements.isEmpty()) {
            return 0;
        }

        int replaced = 0;
        int worldX = chunk.xPosition << 4;
        int worldZ = chunk.zPosition << 4;
        for (int y = 0; y < 256; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    Block source = chunk.getBlock(x, y, z);
                    Block target = replacements.get(source);
                    if (target != null && world.setBlock(worldX + x, y, worldZ + z, target, 0, 2)) {
                        replaced++;
                    }
                }
            }
        }
        return replaced;
    }

    private static Map<Block, Block> getReplacementMap() {
        Map<Block, Block> replacements = new IdentityHashMap<Block, Block>();
        for (OreDefinition ore : NexusBlocks.getOres()) {
            if (!ore.isReplacementEnabled() || ore.getBlock() == null) {
                continue;
            }
            Block source = findSourceBlock(ore);
            if (source != null && source != ore.getBlock()) {
                replacements.put(source, ore.getBlock());
            }
        }
        return replacements;
    }

    private static Block findSourceBlock(OreDefinition ore) {
        Block source = GameRegistry.findBlock(ore.getSourceModId(), ore.getSourceBlockName());
        if (source == null) {
            source = GameRegistry.findBlock(
                    ore.getSourceModId().toLowerCase(Locale.ROOT),
                    ore.getSourceBlockName()
            );
        }
        return source;
    }
}
