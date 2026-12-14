package ru.haswell.nexus.world;

import cpw.mods.fml.common.FMLLog;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.OreSourceMapping;
import ru.haswell.nexus.config.NexusConfig;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** Replaces configured source-mod ore blocks with the corresponding Nexus blocks. */
public final class NexusOreReplacer {
    private NexusOreReplacer() {
    }

    public static boolean usesSourceWorldgen(OreDefinition ore, World world) {
        if (ore == null || world == null || !NexusConfig.useSourceWorldgenForMappedOres()) {
            return false;
        }
        for (OreSourceMapping mapping : ore.getSourceMappings()) {
            if (mapping.appliesToDimension(world.provider.dimensionId)
                    && mapping.getSourceBlock() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Replaces only exact registered source blocks and metadata in one already loaded chunk.
     * Returns the number of blocks changed; it never forces an unloaded chunk to load.
     */
    public static int replaceInChunk(World world, Chunk chunk) {
        return replaceInChunk(world, chunk, "manual");
    }

    public static int replaceInChunk(World world, Chunk chunk, String trigger) {
        if (world == null || chunk == null || world.isRemote
                || !(world.getChunkProvider() instanceof ChunkProviderServer)) {
            return 0;
        }

        ChunkProviderServer provider = (ChunkProviderServer) world.getChunkProvider();
        if (!provider.loadedChunks.contains(chunk)) {
            return 0;
        }

        int dimensionId = world.provider.dimensionId;
        Map<Block, Map<Integer, OreSourceMapping>> replacements = getReplacementMap(dimensionId);
        if (replacements.isEmpty()) {
            return 0;
        }

        Map<OreSourceMapping, Integer> replacedByMapping = new IdentityHashMap<OreSourceMapping, Integer>();
        int replaced = 0;
        int worldX = chunk.xPosition << 4;
        int worldZ = chunk.zPosition << 4;
        for (int y = 0; y < 256; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    Block sourceBlock = chunk.getBlock(x, y, z);
                    Map<Integer, OreSourceMapping> sourceMetas = replacements.get(sourceBlock);
                    if (sourceMetas == null) {
                        continue;
                    }

                    int sourceMetadata = chunk.getBlockMetadata(x, y, z);
                    OreSourceMapping mapping = sourceMetas.get(sourceMetadata);
                    if (mapping == null) {
                        continue;
                    }

                    Block targetBlock = mapping.getTargetOre().getBlock();
                    int xCoordinate = worldX + x;
                    int zCoordinate = worldZ + z;
                    if (targetBlock != null && targetBlock != sourceBlock
                            && world.setBlock(xCoordinate, y, zCoordinate, targetBlock, 0, 2)) {
                        replaced++;
                        Integer oldCount = replacedByMapping.get(mapping);
                        replacedByMapping.put(mapping, oldCount == null ? 1 : oldCount + 1);
                        FMLLog.info("[Haswell Nexus] Ore replaced (%s): %s -> haswellnexus:%s at "
                                        + "dimension=%d, x=%d, y=%d, z=%d (chunk=%d,%d).",
                                trigger,
                                describeSource(mapping),
                                mapping.getTargetOre().getRegistryName(),
                                dimensionId,
                                xCoordinate,
                                y,
                                zCoordinate,
                                chunk.xPosition,
                                chunk.zPosition);
                    }
                }
            }
        }

        logChunkSummary(world, chunk, trigger, worldX, worldZ, replacedByMapping);
        return replaced;
    }

    /** Logs the resolved mappings once all optional mods have registered their blocks. */
    public static void logSourceMappings() {
        for (OreSourceMapping mapping : NexusBlocks.getSourceMappings()) {
            Block sourceBlock = mapping.getSourceBlock();
            FMLLog.info("[Haswell Nexus] Ore source mapping: %s; replacement=%s, sourceBlock=%s.",
                    mapping.getDescription(),
                    mapping.isReplacementEnabled() ? "enabled" : "disabled",
                    sourceBlock == null ? "not registered" : "registered");
        }
    }

    private static Map<Block, Map<Integer, OreSourceMapping>> getReplacementMap(int dimensionId) {
        Map<Block, Map<Integer, OreSourceMapping>> replacements =
                new IdentityHashMap<Block, Map<Integer, OreSourceMapping>>();
        for (OreSourceMapping mapping : NexusBlocks.getSourceMappings()) {
            if (!mapping.isReplacementEnabled() || !mapping.appliesToDimension(dimensionId)) {
                continue;
            }

            Block sourceBlock = mapping.getSourceBlock();
            if (sourceBlock == null || sourceBlock == mapping.getTargetOre().getBlock()) {
                continue;
            }

            Map<Integer, OreSourceMapping> byMetadata = replacements.get(sourceBlock);
            if (byMetadata == null) {
                byMetadata = new HashMap<Integer, OreSourceMapping>();
                replacements.put(sourceBlock, byMetadata);
            }
            byMetadata.put(mapping.getMetadata(), mapping);
        }
        return replacements;
    }

    private static String describeSource(OreSourceMapping mapping) {
        return mapping.getModId() + ":" + mapping.getRegistryName() + "[" + mapping.getMetadata() + "]";
    }

    private static void logChunkSummary(World world,
                                        Chunk chunk,
                                        String trigger,
                                        int worldX,
                                        int worldZ,
                                        Map<OreSourceMapping, Integer> replacedByMapping) {
        int dimensionId = world.provider.dimensionId;
        for (OreSourceMapping mapping : NexusBlocks.getSourceMappings()) {
            Integer count = replacedByMapping.get(mapping);
            if (count == null || count <= 0) {
                continue;
            }
            FMLLog.info("[Haswell Nexus] Ore conversion summary (%s): %d block(s) %s -> haswellnexus:%s; "
                            + "dimension=%d, chunk=(%d,%d), x=%d..%d, z=%d..%d.",
                    trigger,
                    count,
                    describeSource(mapping),
                    mapping.getTargetOre().getRegistryName(),
                    dimensionId,
                    chunk.xPosition,
                    chunk.zPosition,
                    worldX,
                    worldX + 15,
                    worldZ,
                    worldZ + 15);
        }
    }
}
