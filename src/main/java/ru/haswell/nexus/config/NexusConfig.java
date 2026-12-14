package ru.haswell.nexus.config;

import net.minecraftforge.common.config.Configuration;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;

import java.io.File;

/** Loads ore-generation settings from config/HaswellNexus.cfg. */
public final class NexusConfig {
    private static float oreDensityFactor = 1.0F;

    private NexusConfig() {
    }

    public static void load(File file) {
        Configuration configuration = new Configuration(file);
        configuration.load();

        oreDensityFactor = configuration.getFloat(
                "oreDensityFactor",
                "worldgen",
                1.0F,
                0.0F,
                100.0F,
                "Коэффициент плотности руд IC2. В исходном IC2 значение по умолчанию — 1.0."
        );

        for (OreDefinition ore : NexusBlocks.getOres()) {
            String material = ore.getMaterialId();
            String enabledKey = material + "Ore";
            String name = ore.getRussianName();

            boolean enabled = configuration.getBoolean(
                    enabledKey,
                    "worldgen",
                    true,
                    "Соответствует переключателю IC2 worldgen/" + enabledKey + "; генерация «" + name + "»."
            );
            int chance = configuration.getInt(
                    material + "ChancePerChunkPercent",
                    "worldgen",
                    100,
                    0,
                    100,
                    "Дополнительный шанс генерации «" + name + "» в чанке. 100 сохраняет исходную модель IC2."
            );
            int baseVeinsPer64 = configuration.getInt(
                    material + "BaseVeinsPer64",
                    "worldgen",
                    ore.getDefaultBaseVeinsPer64(),
                    0,
                    1000,
                    "Параметр IC2 для среднего числа попыток на высоту 64 блока: "
                            + ore.getDefaultBaseVeinsPer64() + " по умолчанию."
            );
            int veinSize = configuration.getInt(
                    material + "VeinSize",
                    "worldgen",
                    ore.getDefaultVeinSize(),
                    1,
                    64,
                    "Максимальное число блоков в жиле IC2-руды; исходное значение: "
                            + ore.getDefaultVeinSize() + "."
            );

            ore.setWorldGenSettings(enabled, chance, baseVeinsPer64, veinSize);
        }

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    public static float getOreDensityFactor() {
        return oreDensityFactor;
    }
}
