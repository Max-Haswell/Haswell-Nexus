# Генерация и замена руд

Резервные параметры Haswell Nexus воспроизводят алгоритм генерации из форка IC2 `v2.2.933` и хранятся в Nexus как локальные значения. По умолчанию, если source block из таблицы зарегистрирован в текущем измерении, Nexus полагается на генератор исходного мода; после заполнения чанка он заменяет совпавшие source-блоки только при включённом соответствующем mapping. Это сохраняет баланс, не создавая вторые жилы. Текстуры, hardness/resistance, harvest level, XP и drop Nexus-блоков принадлежат самому Nexus: добытая Nexus-руда всегда выпадает как соответствующий блок Nexus, без вызова методов source-модов.

## Резервный генератор Nexus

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

Как и в исходном IC2, отдельного фильтра по измерению для резервной генерации Nexus нет. Целевой блок генерации — обычный камень; новые жилы не добавляются в уже сгенерированные чанки.

## Source mappings

При `useSourceWorldgenForMappedOres=true` наличие зарегистрированного source block в текущем измерении отключает резервную генерацию Nexus для этого материала. Отдельный mapping toggle управляет только конверсией. После обычного world/population прохода Nexus заменяет только точные пары source block + metadata:

| Источник | Metadata → материал |
|---|---|
| IC2: `blockOreCopper`, `blockOreTin`, `blockOreUran`, `blockOreLead` | по одному блоку без metadata-вариантов (0) |
| NuclearCraft: `blockOre` | 0 → copper, 1 → tin, 2 → lead, 4 → uranium |
| Immersive Engineering: `ore` | 0 → copper, 2 → lead |
| Galaxy Space: `ores` | 3 → uranium, только dimension 0 |

Все остальные метаданные этих блоков остаются без изменений. Планетные руды Galaxy Space зарегистрированы отдельными блоками и не сопоставляются; общий `GalaxySpace:ores[3]` также заменяется только в обычном мире.

Если установлено несколько source-модов, каждый из них может генерировать совпадающую руду; Nexus конвертирует каждый включённый mapping. Для конкретной руды резервная генерация Nexus включается, когда ни один её source block не зарегистрирован в текущем измерении, либо когда выключен `useSourceWorldgenForMappedOres`. Если исходный block зарегистрирован, но его собственный worldgen выключен в конфиге этого мода, включи Nexus fallback и отключи исходную генерацию осознанно, чтобы не получить дубли.

Каждый mapping имеет собственный boolean в `[replacement]`, например `IC2.blockOreTin`, `NuclearCraft.blockOre.meta1` или `GalaxySpace.ores.meta3`. Отключённый mapping запрещает замену соответствующего блока, но зарегистрированный source block всё ещё используется как признак наличия внешнего worldgen, чтобы Nexus не создавал дубли. Для переключения на fallback-генерацию Nexus при установленном источнике выключи глобальный `useSourceWorldgenForMappedOres`. Список исходников и их доступность записываются в серверный лог на завершении загрузки модов.

## Конфигурация

Файл: `config/HaswellNexus.cfg`, категории `[worldgen]`, `[replacement]` и `[priority]`. При обновлении со сборки, использовавшей `haswellnexus.cfg`, старый файл автоматически переименуется, если имя `HaswellNexus.cfg` ещё не занято.

В `[worldgen]` находятся параметры резервного генератора Haswell Nexus:

- `oreDensityFactor` — общий множитель плотности; значение по умолчанию `1.0`.
- `copperOre`, `tinOre`, `uraniumOre`, `leadOre` — включение fallback-генерации Nexus.
- `<material>ChancePerChunkPercent` — дополнительный шанс запуска генератора Nexus в чанке. По умолчанию `100`; `0` отключает его.
- `<material>BaseVeinsPer64` — базовые попытки на 64 блока: медь `15`, олово `25`, уран `20`, свинец `8`.
- `<material>VeinSize` — размер жилы: медь `10`, олово `6`, уран `3`, свинец `4`.

`useSourceWorldgenForMappedOres=true` действует на зарегистрированные mappings. Если требуется fallback-генерация Nexus при установленном источнике, выключи этот параметр и настрой генератор самого источника, чтобы не создавать дубли.

### Приоритет предметов и рецептов

В `[priority]` задаётся глобальный порядок mod ID. Первый mod ID с зарегистрированным OreDictionary-кандидатом предпочтителен для управляемых ключей руд и слитков. Порядок по умолчанию: vanilla (`minecraft`), Haswell Nexus, IC2, Immersive Engineering, NuclearCraft и Galaxy Space:

```properties
[priority]
S:modPriority <
    minecraft
    haswellnexus
    IC2
    ImmersiveEngineering
    NuclearCraft
    GalaxySpace
>
B:applyToCraftingRecipes=true

[nei]
B:hideIC2ItemsInNEI=true
B:hideNuclearCraftItemsInNEI=true
B:hideImmersiveEngineeringItemsInNEI=true
B:hideGalaxySpaceItemsInNEI=true
B:IC2RecipesSynchronizedWithNexus=false
B:NuclearCraftRecipesSynchronizedWithNexus=false
B:ImmersiveEngineeringRecipesSynchronizedWithNexus=false
B:GalaxySpaceRecipesSynchronizedWithNexus=false
```

При `applyToCraftingRecipes=true` после загрузки всех модов приоритет применяется к входам/выходам стандартных shaped/shapeless рецептов верстака, использующих ключи `oreCopper`, `oreTin`, `oreUranium`, `oreLead`, `ingotCopper`, `ingotTin`, `ingotLead`. Произвольные `IRecipe`, машинные рецепты и отдельные recipe handlers модов не переписываются.

Для GTNH NEI `2.9.31-GTNH` Nexus предоставляет необязательный клиентский plugin через `IConfigureNEI` и `API.hideItem`. Точные source-варианты скрываются только если Nexus — предпочтительный OreDictionary-кандидат, включён `hide<ModID>ItemsInNEI` и выставлен соответствующий `*RecipesSynchronizedWithNexus`. Hide-флаги включены по умолчанию, но sync-флаги по умолчанию `false`: исходные стеки остаются видимыми, пока не проверена полная синхронизация обычных и машинных рецептов форка. Только сам форк должен менять собственные machine recipe managers; выставляй sync-флаг в `true` после проверки всех рецептов и поведения NEI. `API.hideItem` не переписывает recipe managers. Без NEI Nexus работает без этой интеграции и без runtime-зависимости.

### Замена уже созданных чанков и логи

Для миграции старых чанков есть два режима:

1. Команда для игроков с уровнем прав 2 (`/haswellnexus replace-loaded`) ставит в очередь все уже загруженные чанки текущего измерения; обработка идёт порциями по два чанка за тик. Чанк, выгрузившийся до своей очереди, будет пропущен и учтён в итоговом отчёте.
2. `autoReplaceOnChunkLoad=true` включает постепенную замену при будущих загрузках старых чанков. По умолчанию выключено, чтобы не менять мир без явного согласия.

Серверный лог подтверждает доступность каждого source mapping при загрузке, постановку очереди и итоговое число обработанных чанков. При каждой замене выводится отдельная запись с source ID, metadata, измерением и точными `x, y, z`; также есть сводка по чанку. Поэтому отсутствие замен видно как `replacedBlocks=0`, а отсутствие исходного блока — в начальной таблице mappings. Команда не загружает все сохранённые region-файлы и не создаёт новые чанки; перед миграцией сделай резервную копию мира.
