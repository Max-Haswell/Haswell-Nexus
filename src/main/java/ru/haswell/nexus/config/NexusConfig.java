package ru.haswell.nexus.config;

import net.minecraftforge.common.config.Configuration;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/** Loads ore world-generation and replacement settings from config/HaswellNexus.cfg. */
public final class NexusConfig {
    private static float oreDensityFactor = 1.0F;
    private static boolean autoReplaceOnChunkLoad;
    private static boolean useSourceWorldgenForMappedOres = true;
    private static List<String> oreModPriority = Collections.unmodifiableList(
            Arrays.asList("haswellnexus", "ic2", "minecraft")
    );
    private static boolean applyOrePriorityToCraftingRecipes = true;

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
                "Коэффициент плотности руд IC2; применяется к генерации Haswell Nexus."
        );

        autoReplaceOnChunkLoad = configuration.getBoolean(
                "autoReplaceOnChunkLoad",
                "replacement",
                false,
                "Постепенно заменять руды из таблицы ниже при загрузке старых чанков. По умолчанию выключено."
        );
        useSourceWorldgenForMappedOres = configuration.getBoolean(
                "useSourceWorldgenForMappedOres",
                "replacement",
                true,
                "Если источник загружен, использовать его генератор и после генерации заменять его руды на блоки Haswell Nexus. "
                        + "Это предотвращает двойную генерацию. Выключите, если хотите использовать параметры [worldgen] "
                        + "и отключили генерацию этих руд в исходном моде."
        );

        String[] configuredPriority = configuration.getStringList(
                "modPriority",
                "priority",
                new String[] {"haswellnexus", "IC2", "minecraft"},
                "Порядок приоритета для oreCopper, oreTin, oreUranium и oreLead в OreDictionary и поддерживаемых рецептах. "
                        + "Первый mod ID с зарегистрированным кандидатом предпочтительнее; добавьте сторонние ID в нужном порядке. "
                        + "Если кандидата нет, рецепт не меняется; по умолчанию Haswell Nexus > IC2 > minecraft."
        );
        LinkedHashSet<String> normalizedPriority = new LinkedHashSet<String>();
        for (String modId : configuredPriority) {
            if (modId != null && !modId.trim().isEmpty()) {
                normalizedPriority.add(modId.trim().toLowerCase(java.util.Locale.ROOT));
            }
        }
        oreModPriority = Collections.unmodifiableList(new ArrayList<String>(normalizedPriority));
        applyOrePriorityToCraftingRecipes = configuration.getBoolean(
                "applyToCraftingRecipes",
                "priority",
                true,
                "Применять modPriority к входам и выходам стандартных ванильных и Forge OreDictionary-рецептов верстака для четырёх руд Nexus. "
                        + "Машинные и пользовательские recipe handlers не изменяются."
        );

        for (OreDefinition ore : NexusBlocks.getOres()) {
            String material = ore.getMaterialId();
            String russianName = ore.getRussianName();
            String mappingName = ore.getSourceModId() + "." + ore.getSourceBlockName();
            String mappingDescription = ore.getSourceModId() + ":" + ore.getSourceBlockName()
                    + " -> haswellnexus:" + ore.getRegistryName() + " (" + russianName + ").";

            ore.setReplacementEnabled(configuration.getBoolean(
                    mappingName,
                    "replacement",
                    true,
                    "Заменять " + mappingDescription
            ));

            String enabledKey = material + "Ore";
            boolean enabled = configuration.getBoolean(
                    enabledKey,
                    "worldgen",
                    true,
                    "Генерация Haswell Nexus: " + mappingDescription
                            + " Используется, когда исходный блок не найден или useSourceWorldgenForMappedOres=false."
            );
            int chance = configuration.getInt(
                    material + "ChancePerChunkPercent",
                    "worldgen",
                    100,
                    0,
                    100,
                    "Дополнительный шанс запуска генератора Haswell Nexus для " + russianName + "."
            );
            int baseVeinsPer64 = configuration.getInt(
                    material + "BaseVeinsPer64",
                    "worldgen",
                    ore.getDefaultBaseVeinsPer64(),
                    0,
                    1000,
                    "Базовое число попыток на 64 блока для " + russianName + "; исходное значение IC2: "
                            + ore.getDefaultBaseVeinsPer64() + "."
            );
            int veinSize = configuration.getInt(
                    material + "VeinSize",
                    "worldgen",
                    ore.getDefaultVeinSize(),
                    1,
                    64,
                    "Размер жилы Haswell Nexus для " + russianName + "; исходное значение IC2: "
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

    public static boolean isAutoReplaceOnChunkLoad() {
        return autoReplaceOnChunkLoad;
    }

    public static boolean useSourceWorldgenForMappedOres() {
        return useSourceWorldgenForMappedOres;
    }

    public static List<String> getOreModPriority() {
        return oreModPriority;
    }

    public static boolean shouldApplyOrePriorityToCraftingRecipes() {
        return applyOrePriorityToCraftingRecipes;
    }
}
