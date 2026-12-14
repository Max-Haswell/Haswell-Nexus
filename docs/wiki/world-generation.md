# Генерация и конфигурация руд

Параметры воспроизводят алгоритм генерации руд из форка IC2 `v2.2.933`. В отличие от простого генератора «одна жила с вероятностью N%», IC2 рассчитывает несколько попыток на чанк с нормальным распределением.

## Алгоритм

Для чанка рассчитывается:

```text
baseHeight = world.provider.getAverageGroundLevel() + 1
baseScale  = round(baseHeight * oreDensityFactor)
baseCount  = BaseVeinsPer64 * baseScale / 64
count      = round(random.nextGaussian() * sqrt(baseCount) + baseCount)
```

Затем создаётся `count` жил. Каждая жила использует случайные X/Z в пределах чанка, заданный профиль Y, соответствующий `VeinSize` и заменяет `Blocks.stone`. Порядок обработки соответствует IC2: медь, олово, уран, свинец.

### Профили высоты

Обозначение `random.nextInt(N)` означает случайное целое от `0` до `N - 1`; вычисления границ выполняются как целочисленная арифметика Java.

- **Медь:** `random(40 * baseHeight / 64) + random(20 * baseHeight / 64) + 10 * baseHeight / 64`.
- **Олово:** `random(40 * baseHeight / 64)`.
- **Уран и свинец:** `random(64 * baseHeight / 64)`.

Как и в исходном IC2, отдельного фильтра по измерению нет. Целевой блок генерации — обычный камень; новые жилы не добавляются в уже сгенерированные чанки.

## Конфигурация

Файл: `config/HaswellNexus.cfg`, категории `[worldgen]`, `[replacement]` и `[priority]`. При обновлении со сборки, использовавшей `haswellnexus.cfg`, старый файл автоматически переименуется, если имя `HaswellNexus.cfg` ещё не занято.

В `[worldgen]` находятся параметры генератора Haswell Nexus:

- `oreDensityFactor` — общий множитель плотности; значение IC2 по умолчанию `1.0`.
- `copperOre`, `tinOre`, `uraniumOre`, `leadOre` — включение fallback-генерации Nexus, если исходный блок не найден или выключено `useSourceWorldgenForMappedOres`.
- `<material>ChancePerChunkPercent` — дополнительный шанс запуска генератора Nexus в чанке. По умолчанию `100`; `0` отключает его.
- `<material>BaseVeinsPer64` — базовые попытки на 64 блока: медь `15`, олово `25`, уран `20`, свинец `8`.
- `<material>VeinSize` — размер жилы: медь `10`, олово `6`, уран `3`, свинец `4`.

В `[replacement]` отображается компактная таблица соответствий `источник -> блок Nexus`:

```properties
[replacement]
B:autoReplaceOnChunkLoad=false
B:useSourceWorldgenForMappedOres=true
# IC2:blockOreCopper -> haswellnexus:ore_copper (медь)
B:IC2.blockOreCopper=true
# IC2:blockOreTin -> haswellnexus:ore_tin (олово)
B:IC2.blockOreTin=true
# IC2:blockOreUran -> haswellnexus:ore_uranium (уран)
B:IC2.blockOreUran=true
# IC2:blockOreLead -> haswellnexus:ore_lead (свинец)
B:IC2.blockOreLead=true
```

Если `useSourceWorldgenForMappedOres=true` (по умолчанию), источник IC2 создаёт жилы, а Haswell Nexus заменяет их блоки в только что сгенерированном чанке, когда соответствующее сопоставление включено. Так не появляются две независимые генерации одних и тех же руд. При выключенном переключателе сопоставления руда IC2 остаётся исходным блоком; Nexus не создаёт для неё дополнительную жилу. Чтобы использовать именно параметры Nexus из `[worldgen]`, выключи этот режим и отключи соответствующие IC2-руды в конфиге IC2.

### Приоритет предметов и рецептов

В `[priority]` задаётся глобальный порядок mod ID. По умолчанию Haswell Nexus предпочтительнее IC2, а ваниль (`minecraft`) стоит следующей:

```properties
[priority]
S:modPriority <
    haswellnexus
    IC2
    minecraft
>
B:applyToCraftingRecipes=true
```

Первый мод из списка, имеющий запись в OreDictionary для одного из четырёх ключей Nexus (`oreCopper`, `oreTin`, `oreUranium`, `oreLead`), даёт предпочтительный `ItemStack`. Этот выбор доступен другим модам через `Haswell.Nexus.API.getPreferredOreStack("oreCopper")`. Сам список `OreDictionary.getOres` Forge неизменяемый, поэтому Nexus не меняет его глобальный порядок. При `applyToCraftingRecipes=true` после загрузки всех модов приоритет применяется к входам и выходам стандартных ванильных и Forge shaped/shapeless рецептов верстака, использующих эти ключи. Произвольные `IRecipe`, машинные рецепты и отдельные recipe handlers модов не переписываются; для полной унификации можно использовать UniDict.

Для миграции старых чанков есть два режима:

1. Команда для игроков с уровнем прав 2 (`/haswellnexus replace-loaded`) ставит в очередь все уже загруженные чанки текущего измерения; обработка идёт порциями по два чанка за тик. Чанк, выгрузившийся до своей очереди, будет пропущен и учтён в итоговом отчёте.
2. `autoReplaceOnChunkLoad=true` включает постепенную замену при будущих загрузках старых чанков. По умолчанию выключено, чтобы не менять мир без явного согласия.

Команда не загружает все сохранённые region-файлы и не создаёт новые чанки. Для полного охвата выполни её в нужных измерениях и включи автоматический режим, чтобы остальные старые чанки конвертировались при посещении. Перед миграцией обязательно сделай резервную копию: замена блоков необратима без неё. IC2 должен быть установлен при конвертации, чтобы его исходные registry blocks были доступны.
