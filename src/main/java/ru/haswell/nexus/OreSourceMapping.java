package ru.haswell.nexus;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

import java.util.Locale;

/** A source mod's block and metadata that can be converted to one Nexus ore. */
public final class OreSourceMapping {
    /** Sentinel used when a source mapping is valid in every dimension. */
    public static final int ANY_DIMENSION = Integer.MIN_VALUE;

    private final OreDefinition targetOre;
    private final String modId;
    private final String registryName;
    private final int metadata;
    private final String configKey;
    private final int dimensionId;

    private volatile boolean replacementEnabled = true;
    private volatile Block sourceBlock;
    private volatile boolean sourceBlockResolved;

    public OreSourceMapping(OreDefinition targetOre,
                            String modId,
                            String registryName,
                            int metadata,
                            String configKey) {
        this(targetOre, modId, registryName, metadata, configKey, ANY_DIMENSION);
    }

    public OreSourceMapping(OreDefinition targetOre,
                            String modId,
                            String registryName,
                            int metadata,
                            String configKey,
                            int dimensionId) {
        if (targetOre == null || modId == null || registryName == null || configKey == null) {
            throw new IllegalArgumentException("Ore source mapping fields must not be null");
        }
        if (metadata < 0 || metadata > 15) {
            throw new IllegalArgumentException("Source ore metadata must be between 0 and 15");
        }
        this.targetOre = targetOre;
        this.modId = modId;
        this.registryName = registryName;
        this.metadata = metadata;
        this.configKey = configKey;
        this.dimensionId = dimensionId;
    }

    public OreDefinition getTargetOre() {
        return targetOre;
    }

    public String getModId() {
        return modId;
    }

    public String getRegistryName() {
        return registryName;
    }

    public int getMetadata() {
        return metadata;
    }

    public String getConfigKey() {
        return configKey;
    }

    public int getDimensionId() {
        return dimensionId;
    }

    public boolean appliesToDimension(int candidateDimensionId) {
        return dimensionId == ANY_DIMENSION || dimensionId == candidateDimensionId;
    }

    public boolean isReplacementEnabled() {
        return replacementEnabled;
    }

    public void setReplacementEnabled(boolean replacementEnabled) {
        this.replacementEnabled = replacementEnabled;
    }

    /** Resolves the source block lazily, after every mod has registered its blocks. */
    public Block getSourceBlock() {
        if (!sourceBlockResolved) {
            synchronized (this) {
                if (!sourceBlockResolved) {
                    Block resolved = GameRegistry.findBlock(modId, registryName);
                    if (resolved == null) {
                        resolved = GameRegistry.findBlock(modId.toLowerCase(Locale.ROOT), registryName);
                    }
                    sourceBlock = resolved;
                    sourceBlockResolved = true;
                }
            }
        }
        return sourceBlock;
    }

    public String getDescription() {
        String description = modId + ":" + registryName + "[" + metadata + "] -> haswellnexus:"
                + targetOre.getRegistryName();
        if (dimensionId == 0) {
            return description + " (только обычный мир, dimension 0)";
        }
        if (dimensionId != ANY_DIMENSION) {
            return description + " (только dimension " + dimensionId + ")";
        }
        return description;
    }
}
