package ru.haswell.nexus.config;

import net.minecraftforge.common.config.Configuration;
import ru.haswell.nexus.NexusBlocks;
import ru.haswell.nexus.OreDefinition;
import ru.haswell.nexus.OreSourceMapping;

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
    private static List<String> oreModPriority = Collections.unmodifiableList(Arrays.asList(
            "minecraft", "haswellnexus", "ic2", "immersiveengineering", "nuclearcraft", "galaxyspace"
    ));
    private static boolean applyOrePriorityToCraftingRecipes = true;
    private static List<String> sourceModsHiddenInNEI = Collections.emptyList();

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
                "Коэффициент плотности руд; применяется к резервной генерации Haswell Nexus."
        );

        autoReplaceOnChunkLoad = configuration.getBoolean(
                "autoReplaceOnChunkLoad",
                "replacement",
                false,
                "Постепенно заменять руды из всех включённых сопоставлений ниже при загрузке чанков. По умолчанию выключено; команда replace-loaded обрабатывает уже загруженные чанки текущего измерения."
        );
        useSourceWorldgenForMappedOres = configuration.getBoolean(
                "useSourceWorldgenForMappedOres",
                "replacement",
                true,
                "Если source block зарегистрирован, использовать генератор исходного мода; отдельный переключатель mapping определяет, заменять ли его блоки после генерации. "
                        + "При нескольких установленных источниках каждый может внести свой вклад. Выключите, если хотите использовать параметры [worldgen] "
                        + "вместо генерации исходных модов и отключили их собственную генерацию."
        );

        String[] configuredPriority = configuration.getStringList(
                "modPriority",
                "priority",
                new String[] {"minecraft", "haswellnexus", "IC2", "ImmersiveEngineering", "NuclearCraft", "GalaxySpace"},
                "Порядок приоритета для oreCopper/oreTin/oreUranium/oreLead и ingotCopper/ingotTin/ingotLead в OreDictionary и поддерживаемых crafting-рецептах. "
                        + "Первый mod ID с зарегистрированным кандидатом предпочтительнее; добавьте сторонние ID в нужном порядке. "
                        + "Порядок по умолчанию: minecraft, haswellnexus, IC2, ImmersiveEngineering, NuclearCraft, GalaxySpace."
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
                "Применять modPriority к входам и выходам стандартных ванильных и Forge OreDictionary crafting-рецептов для четырёх руд и трёх слитков Nexus. "
                        + "Машинные и пользовательские recipe handlers не изменяются."
        );

        List<String> hiddenSourceMods = new ArrayList<String>();
        for (String sourceModId : Arrays.asList("IC2", "NuclearCraft", "ImmersiveEngineering", "GalaxySpace")) {
            String hideKey = "hide" + sourceModId + "ItemsInNEI";
            boolean hideItems = configuration.getBoolean(
                    hideKey,
                    "nei",
                    true,
                    "Разрешить скрытие точных вариантов руд/слитков " + sourceModId
                            + " из списка предметов GTNH NEI, если Nexus выбран предпочтительным."
            );
            String syncKey = sourceModId + "RecipesSynchronizedWithNexus";
            boolean recipesSynchronized = configuration.getBoolean(
                    syncKey,
                    "nei",
                    false,
                    "Включайте только после проверки, что форк " + sourceModId
                            + " синхронизирует с Nexus все обычные и машинные рецепты. По умолчанию false: Nexus не проверяет и не переписывает закрытые machine recipes."
            );
            if (hideItems && recipesSynchronized) {
                hiddenSourceMods.add(sourceModId.toLowerCase(java.util.Locale.ROOT));
            }
        }
        sourceModsHiddenInNEI = Collections.unmodifiableList(hiddenSourceMods);

        for (OreSourceMapping sourceMapping : NexusBlocks.getSourceMappings()) {
            sourceMapping.setReplacementEnabled(configuration.getBoolean(
                    sourceMapping.getConfigKey(),
                    "replacement",
                    true,
                    "Заменять " + sourceMapping.getDescription() + "."
            ));
        }

        for (OreDefinition ore : NexusBlocks.getOres()) {
            String material = ore.getMaterialId();
            String russianName = ore.getRussianName();
            String mappingDescription = "haswellnexus:" + ore.getRegistryName()
                    + " (" + russianName + ").";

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

    /**
     * Returns whether exact source stacks may be hidden from the NEI item panel.
     * Both the hide toggle and the per-mod full-recipe-sync verification flag must be enabled.
     */
    public static boolean shouldHideSourceItemsInNEI(String sourceModId) {
        return sourceModId != null
                && sourceModsHiddenInNEI.contains(sourceModId.trim().toLowerCase(java.util.Locale.ROOT));
    }
}
