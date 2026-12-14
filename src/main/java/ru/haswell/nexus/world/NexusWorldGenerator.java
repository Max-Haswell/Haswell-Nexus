package ru.haswell.nexus.world;

import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.config.NexusConfig;

import java.util.Random;

/** Mirrors the IC2 fork's ore-count and height algorithms, with per-ore config controls. */
public final class NexusWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random,
                         int chunkX,
                         int chunkZ,
                         World world,
                         IChunkProvider chunkGenerator,
                         IChunkProvider chunkProvider) {
        if (world.isRemote) {
            return;
        }

        int baseHeight = world.provider.getAverageGroundLevel() + 1;
        int baseScale = Math.round((float) baseHeight * NexusConfig.getOreDensityFactor());

        // The order is intentionally the same as IC2.generate(): copper, tin, uranium, lead.
        for (OreDefinition ore : NexusBlocks.getOres()) {
            if (NexusOreReplacer.usesSourceWorldgen(ore, world)) {
                // Leave worldgen to the source mod. PopulateChunkEvent.Post replaces it only if mapping is enabled.
                continue;
            }
            if (!ore.isEnabled() || ore.getChancePerChunkPercent() <= 0) {
                continue;
            }
            // At 100% do not consume RNG; this keeps the default IC2 algorithm's random stream intact.
            if (ore.getChancePerChunkPercent() < 100
                    && random.nextInt(100) >= ore.getChancePerChunkPercent()) {
                continue;
            }

            int baseCount = ore.getBaseVeinsPer64() * baseScale / 64;
            int count = (int) Math.round(
                    random.nextGaussian() * Math.sqrt((double) baseCount) + (double) baseCount
            );

            for (int vein = 0; vein < count; ++vein) {
                int x = chunkX * 16 + random.nextInt(16);
                int y = ore.getGenerationY(random, baseHeight);
                int z = chunkZ * 16 + random.nextInt(16);
                new WorldGenMinable(ore.getBlock(), 0, ore.getVeinSize(), Blocks.stone)
                        .generate(world, random, x, y, z);
            }
        }
    }
}
