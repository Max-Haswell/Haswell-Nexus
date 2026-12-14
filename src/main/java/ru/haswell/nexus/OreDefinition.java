package ru.haswell.nexus;

import net.minecraft.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Data copied from the IC2 fork for one ore, plus Nexus-owned config overrides.
 * Registry names and material ids are stable API identifiers once worlds are released.
 */
public final class OreDefinition {
    public enum HeightProfile {
        COPPER,
        TIN,
        FULL_64
    }

    private final String materialId;
    private final String registryName;
    private final String sourceModId;
    private final String sourceBlockName;
    private final String oreDictionaryName;
    private final String russianName;

    // IC2 values: base ore attempts per 64 blocks of base height and vein length.
    private final int defaultBaseVeinsPer64;
    private final int defaultVeinSize;
    private final float hardness;
    private final float resistance;
    private final int harvestLevel;
    private final int experience;
    private final HeightProfile heightProfile;

    private boolean enabled = true;
    private final List<OreSourceMapping> sourceMappings = new ArrayList<OreSourceMapping>();
    private int chancePerChunkPercent = 100;
    private int baseVeinsPer64;
    private int veinSize;
    private Block block;

    public OreDefinition(String materialId,
                         String registryName,
                         String sourceModId,
                         String sourceBlockName,
                         String oreDictionaryName,
                         String russianName,
                         int defaultBaseVeinsPer64,
                         int defaultVeinSize,
                         float hardness,
                         float resistance,
                         int harvestLevel,
                         int experience,
                         HeightProfile heightProfile) {
        this.materialId = materialId;
        this.registryName = registryName;
        this.sourceModId = sourceModId;
        this.sourceBlockName = sourceBlockName;
        this.oreDictionaryName = oreDictionaryName;
        this.russianName = russianName;
        this.defaultBaseVeinsPer64 = defaultBaseVeinsPer64;
        this.defaultVeinSize = defaultVeinSize;
        this.hardness = hardness;
        this.resistance = resistance;
        this.harvestLevel = harvestLevel;
        this.experience = experience;
        this.heightProfile = heightProfile;
        this.baseVeinsPer64 = defaultBaseVeinsPer64;
        this.veinSize = defaultVeinSize;
    }

    public String getMaterialId() {
        return materialId;
    }

    public String getRegistryName() {
        return registryName;
    }

    public String getSourceModId() {
        return sourceModId;
    }

    public String getSourceBlockName() {
        return sourceBlockName;
    }

    /** Local icon in Nexus's block atlas; independent of source-mod resources. */
    public String getIconName() {
        return "haswellnexus:" + registryName;
    }

    public String getOreDictionaryName() {
        return oreDictionaryName;
    }

    public String getRussianName() {
        return russianName;
    }

    public int getDefaultBaseVeinsPer64() {
        return defaultBaseVeinsPer64;
    }

    public int getDefaultVeinSize() {
        return defaultVeinSize;
    }

    public float getHardness() {
        return hardness;
    }

    public float getResistance() {
        return resistance;
    }

    public int getHarvestLevel() {
        return harvestLevel;
    }

    public int getExperience() {
        return experience;
    }

    public HeightProfile getHeightProfile() {
        return heightProfile;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** Returns whether at least one configured source mapping for this material is enabled. */
    public boolean isReplacementEnabled() {
        for (OreSourceMapping mapping : sourceMappings) {
            if (mapping.isReplacementEnabled()) {
                return true;
            }
        }
        return false;
    }

    /** Applies one toggle to all source blocks for compatibility with older integrations. */
    public void setReplacementEnabled(boolean replacementEnabled) {
        for (OreSourceMapping mapping : sourceMappings) {
            mapping.setReplacementEnabled(replacementEnabled);
        }
    }

    public void addSourceMapping(OreSourceMapping mapping) {
        if (mapping != null && mapping.getTargetOre() == this && !sourceMappings.contains(mapping)) {
            sourceMappings.add(mapping);
        }
    }

    public List<OreSourceMapping> getSourceMappings() {
        return Collections.unmodifiableList(sourceMappings);
    }

    public int getChancePerChunkPercent() {
        return chancePerChunkPercent;
    }

    public int getBaseVeinsPer64() {
        return baseVeinsPer64;
    }

    public int getVeinSize() {
        return veinSize;
    }

    public Block getBlock() {
        return block;
    }

    public void setBlock(Block block) {
        this.block = block;
    }

    /** Mirrors IC2's per-ore Y-coordinate formula. */
    public int getGenerationY(Random random, int baseHeight) {
        switch (heightProfile) {
            case COPPER:
                return random.nextInt(40 * baseHeight / 64)
                        + random.nextInt(20 * baseHeight / 64)
                        + 10 * baseHeight / 64;
            case TIN:
                return random.nextInt(40 * baseHeight / 64);
            case FULL_64:
                return random.nextInt(64 * baseHeight / 64);
            default:
                throw new IllegalStateException("Unknown ore height profile: " + heightProfile);
        }
    }

    public void setWorldGenSettings(boolean enabled,
                                    int chancePerChunkPercent,
                                    int baseVeinsPer64,
                                    int veinSize) {
        this.enabled = enabled;
        this.chancePerChunkPercent = chancePerChunkPercent;
        this.baseVeinsPer64 = baseVeinsPer64;
        this.veinSize = veinSize;
    }
}
