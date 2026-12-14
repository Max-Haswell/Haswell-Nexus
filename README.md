# Haswell Nexus

Первая реализация задумки: собственные блоки руд для сборки сервера, настраиваемая генерация и стабильные имена для интеграции с другими модами.

## Wiki

Краткая документация по параметрам [руд, блоков и их генерации](docs/wiki/README.md).

## Принятые технические допущения

В репозитории изначально не было исходников. Идентификаторы `IC2:blockOreTin`, `IC2:blockOreCopper`, `IC2:blockOreLead` и `IC2:blockOreUran` указывают на старую версию IndustrialCraft 2, поэтому проект создан для **Minecraft 1.7.10 + Forge 10.13.4.1614**. Если сервер использует другую версию Minecraft/Forge, это нужно уточнить до дальнейшей разработки.

Mod ID — `haswellnexus` (lowercase, пригоден для Forge и имён ресурсов); отображаемое имя в игре — `Haswell Nexus`.

## Что уже заложено

- Регистрируются собственные блоки `haswellnexus:ore_tin`, `ore_copper`, `ore_lead`, `ore_uranium`.
- Ore-блоки Nexus всегда используют собственные локально упакованные текстуры, прочность, сопротивление, уровень кирки, XP и drop: добытая руда выпадает как соответствующий блок Nexus. Source-моды не запрашиваются для поведения дропа. Galaxy Space сопоставляется только со стандартной урановой рудой Overworld; planet-specific блоки не заменяются.
- Руды добавляются в OreDictionary под ключами `oreTin`, `oreCopper`, `oreLead`, `oreUranium`.
- Регистрируются собственные слитки меди, олова и свинца (`haswellnexus:ingot`, metadata 0/1/2) с ключами `ingotCopper`, `ingotTin`, `ingotLead`. Их текстуры упакованы в JAR Nexus и не ищутся в IC2 во время игры. В исследованной ветке IC2 нет PNG текстур меди/олова/свинца (есть только стальной слиток), поэтому Nexus использует локально скопированные NuclearCraft-иконки; соответствия исходным IC2 metadata 0/1/5 сохранены в данных Nexus. Для меди, олова и свинца Nexus регистрирует прямые рецепты печи: один соответствующий блок Nexus-руды даёт один Nexus-слиток и 0.5 XP — как прямое переплавление руды в IC2. Nexus не добавляет собственные machine recipes или дополнительные рецепты использования слитков.
- Параметры резервной генерации каждой руды настраиваются в `config/HaswellNexus.cfg`. При первом запуске после обновления старый `config/haswellnexus.cfg` автоматически переименуется, если файл ещё не был перенесён. Резервный генератор Haswell Nexus повторяет модель IC2 с переменным числом жил на чанк; при включённом источнике Nexus использует его генерацию и заменяет подходящие блоки после заполнения чанка.
- Названия блоков и комментарии конфигурации даны на русском.
- Публичная точка входа API имеет точное Java-имя `Haswell.Nexus.API` (пакет `Haswell.Nexus`, класс `API`) и находится отдельно от основного кода мода. Совместимые моды получают блок по стабильному идентификатору материала: `tin`, `copper`, `lead`, `uranium`.

Параметры сверены с форком IC2 `v2.2.933` (`BlocksItems.initBlocks()` и `IC2.generate()`):

| Материал | IC2 block | Базовый фактор частоты на 64 высоты | Блоков в жиле | Прочность / сопротивление | Кирка | XP |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Медь | `IC2:blockOreCopper` | 15 | 10 | 3 / 5 | 1 | 1 |
| Олово | `IC2:blockOreTin` | 25 | 6 | 3 / 5 | 1 | 1 |
| Уран | `IC2:blockOreUran` | 20 | 3 | 4 / 6 | 2 | 2 |
| Свинец | `IC2:blockOreLead` | 8 | 4 | 2 / 4 | 1 | 1 |

Дополнительные источники, включённые по умолчанию:

| Мод | Registry block | Metadata → материал | Ограничение |
| --- | --- | --- | --- |
| NuclearCraft | `NuclearCraft:blockOre` | 0 → медь, 1 → олово, 2 → свинец, 4 → уран | Без ограничения по измерению |
| Immersive Engineering | `ImmersiveEngineering:ore` | 0 → медь, 2 → свинец | Без ограничения по измерению |
| Galaxy Space | `GalaxySpace:ores` | 3 → уран | Только dimension 0 (обычный мир); планетные блоки не затрагиваются |

Каждое сопоставление имеет отдельный boolean-параметр в `[replacement]`; при выключении конверсия соответствующего блока отключается. Если source block всё ещё зарегистрирован, Nexus продолжает полагаться на генератор источника, чтобы не создавать дубли; глобальный `useSourceWorldgenForMappedOres=false` переключает на fallback-генератор Nexus. Для всех Nexus-руд используется `Material.rock`, замена обычного камня и соответствующие OreDictionary-ключи.

## Настройки генерации

При первом запуске Forge создаст параметры в категориях `[worldgen]`, `[replacement]` и `[priority]`. В `[worldgen]` задаются плотность и настройки руд Haswell Nexus; в `[replacement]` компактно указано соответствие исходной руды и блока Nexus:

```properties
[worldgen]
    B:copperOre=true
    I:copperChancePerChunkPercent=100
    I:copperBaseVeinsPer64=15
    I:copperVeinSize=10
    B:tinOre=true
    I:tinChancePerChunkPercent=100
    I:tinBaseVeinsPer64=25
    I:tinVeinSize=6
    D:oreDensityFactor=1.0
```

Такие же ключи создаются для урана и свинца. При fallback-генерации Nexus значение шанса `100` не добавляет дополнительный random-roll и использует скопированные параметры IC2; меньшее значение может пропустить генерацию этой руды в чанке, `0` отключает генерацию Haswell Nexus. Генератор сохраняет формулы IC2: `baseHeight = averageGroundLevel + 1`, `baseScale = round(baseHeight * oreDensityFactor)`, `baseCount = baseVeinsPer64 * baseScale / 64`, затем число попыток — `round(Gaussian * sqrt(baseCount) + baseCount)`. Высоты также совпадают с исходными: медь использует сумму случайных диапазонов `40/64`, `20/64` и смещение `10/64`; олово — диапазон `40/64`; уран и свинец — диапазон `64/64`. Все жилы заменяют `Blocks.stone`. Эти параметры Haswell Nexus используются, когда исходный блок не найден или отключён `useSourceWorldgenForMappedOres`.

Пример компактной карты замены:

```properties
[replacement]
B:autoReplaceOnChunkLoad=false
B:useSourceWorldgenForMappedOres=true
# IC2
B:IC2.blockOreCopper=true
B:IC2.blockOreTin=true
B:IC2.blockOreUran=true
B:IC2.blockOreLead=true
# NuclearCraft:blockOre metadata 0/1/2/4 = copper/tin/lead/uranium
B:NuclearCraft.blockOre.meta0=true
B:NuclearCraft.blockOre.meta1=true
B:NuclearCraft.blockOre.meta2=true
B:NuclearCraft.blockOre.meta4=true
# ImmersiveEngineering:ore metadata 0/2 = copper/lead
B:ImmersiveEngineering.ore.meta0=true
B:ImmersiveEngineering.ore.meta2=true
# GalaxySpace:ores metadata 3 = Overworld uranium only
B:GalaxySpace.ores.meta3=true
```

OreDictionary сам по себе не меняет блоки, уже записанные в чанках. Haswell Nexus дополнительно поддерживает приоритет источников для OreDictionary и стандартных рецептов верстака:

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

Первый mod ID с зарегистрированным кандидатом предпочтительнее для четырёх ключей руд Nexus (`oreCopper`, `oreTin`, `oreUranium`, `oreLead`) и трёх ключей слитков (`ingotCopper`, `ingotTin`, `ingotLead`). Порядок по умолчанию — vanilla (`minecraft`), Haswell Nexus, IC2, Immersive Engineering, NuclearCraft и Galaxy Space. Для доступа к слиткам есть `API.getIngotStack("copper")`, а `API.getPreferredOreStack("ingotCopper")` возвращает выбранный стек. Forge отдаёт OreDictionary-списки как неизменяемые, поэтому Nexus не меняет глобальный порядок `OreDictionary.getOres`. При включённой настройке после загрузки всех модов Nexus нормализует входы и выходы стандартных shaped/shapeless рецептов верстака, если они используют управляемые ключи. Машинные рецепты и произвольные пользовательские recipe handlers не переписываются.

Для GTNH NEI `2.9.31-GTNH` добавлен необязательный клиентский plugin, использующий `API.hideItem`. Он скрывает точные source-варианты из панели предметов, только если Nexus — предпочтительный OreDictionary-кандидат, включён `hide<ModID>ItemsInNEI` и явно подтверждена полная синхронизация рецептов. Hide-флаги включены по умолчанию, но все `*RecipesSynchronizedWithNexus`-флаги по умолчанию `false`, поэтому пока не доказано, что форк синхронизировал обычные и машинные рецепты, исходные стеки остаются видимыми. Выставляй sync-флаг в `true` только после изменения/проверки собственного кода форка, включая machine recipes. `API.hideItem` не переписывает и не удаляет записи рецептов. Без NEI интеграционный класс не загружается и обязательной зависимости нет.

Для новых чанков режим по умолчанию полагается на генераторы источников, чьи source blocks зарегистрированы в текущем измерении, и после генерации заменяет руды только для включённых mappings, чтобы избежать дублирования. При нескольких установленных источниках каждый может внести вклад в генерацию. Если все источники для материала отсутствуют, Nexus запускает резервный генератор; если источник зарегистрирован, но его собственная генерация отключена, при необходимости выключи `useSourceWorldgenForMappedOres` и настрой резервную генерацию Nexus. Galaxy Space сопоставляется только для dimension 0 и не затрагивает отдельные планетные блоки. Для старых чанков команда с уровнем прав оператора 2 (`/haswellnexus replace-loaded`) ставит в очередь замену **загруженных чанков текущего измерения**; сервер пишет в консоль найденные source-мappings, старт/итог операции и координаты каждого заменённого блока. Чанки, выгрузившиеся до обработки, будут пропущены и посчитаны в отчёте. Остальные старые чанки можно конвертировать постепенно, установив `autoReplaceOnChunkLoad=true`; перед миграцией сделай резервную копию мира. Сама замена блоков не удаляет исходные предметы из NEI; их скрытием управляют отдельные флаги интеграции выше. Машинные рецепты Nexus не переписывает.

## Интеграция с форком IC2

При `useSourceWorldgenForMappedOres=true` IC2 продолжает генерировать руды по своим настройкам, а Haswell Nexus заменяет блоки в только что созданном чанке по карте `[replacement]`; это сохраняет исходную частоту и не добавляет вторые жилы. Если нужна генерация по параметрам `[worldgen]` самого Nexus, установи `useSourceWorldgenForMappedOres=false` и отключи соответствующие руды в конфигурации IC2, чтобы не получить дубликаты. Nexus объявляет зависимость `before:IC2`, поэтому его блоки зарегистрированы до pre-init форка IC2.

Если форк компилируется с API Haswell Nexus, прямой вызов выглядит так:

```java
import Haswell.Nexus.API;

Block tinOre = API.getOreBlock("tin");
boolean useSourceWorldgen = API.usesSourceWorldgenForMappedOres();
boolean replaceCopper = API.isOreReplacementEnabled("copper");
```

Если форк должен оставаться без compile-time зависимости, используй поиск Forge Registry. Минимальная точка проверки:

```java
if (Loader.isModLoaded("haswellnexus")) {
    Block tinOre = GameRegistry.findBlock("haswellnexus", "ore_tin");
    Block copperOre = GameRegistry.findBlock("haswellnexus", "ore_copper");
    Block leadOre = GameRegistry.findBlock("haswellnexus", "ore_lead");
    Block uraniumOre = GameRegistry.findBlock("haswellnexus", "ore_uranium");

    // Подставить эти блоки в точки регистрации/рецептов IC2 и пропустить
    // регистрацию её собственного генератора руд.
}
```

Важно: пропуск генератора предотвращает появление дубликатов в новых чанках, но не удаляет IC2-блоки из реестра и не меняет уже созданные чанки. Это отдельные задачи для форка/миграции мира. Nexus-блоки всегда сохраняют собственные локальные текстуры, свойства и дроп, даже если IC2 и другие source-моды не установлены.

## Автоматические стабильные релизы

GitHub Actions собирает мод и публикует обычный **stable GitHub Release** при каждом push с изменениями в любую ветку; сам PR без нового push релиз не публикует. Patch-версия увеличивается на число новых non-merge коммитов после общей точки с последним стабильным релизом: 1 коммит даёт `+1`, 4 коммита — `+4` (количество изменённых файлов не учитывается). Если новых non-merge коммитов нет, сборка/публикация пропускается. Первый релиз сохраняет базовую версию `v1.0.0`; ручной запуск workflow с `version` позволяет пересобрать или исправить конкретный релиз. Неудачная сборка не создаёт релиз. Релизы не помечаются как pre-release. Важно: push в рабочую ветку тоже публикует публичный stable-релиз и может сделать его Latest. Заголовок — `Haswell Nexus - v<версия>`, JAR — `Haswell.Nexus-v<версия>.jar`.

Тело релиза автоматически оформляется в стиле проекта: таблица изменений с номерами и ссылками на коммиты после предыдущего стабильного тега, затем русскоязычный раздел «Установка» с именем JAR и конфигом.

Версия в имени JAR, `mcmod.info` и аннотации Forge `@Mod` берётся из одного параметра сборки.

## Локальная сборка

Проект использует ForgeGradle 1.2, Gradle Wrapper 2.0 (как в указанном форке IC2) и Java 8. Сборка с версией по умолчанию:

```bash
./gradlew setupDecompWorkspace build
```

В Windows используй `gradlew.bat`. Чтобы задать версию явно, например:

```bash
./gradlew setupDecompWorkspace build -PmodVersion=1.0.0
```

Сборка в рабочем контейнере не проверена: здесь отсутствует установленная Java, поэтому Gradle Wrapper не может запуститься. В дальнейшем по этой же схеме можно добавить новые материалы и формы предметов.
