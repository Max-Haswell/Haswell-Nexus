# Haswell Nexus

Первая реализация задумки: собственные блоки руд для сборки сервера, настраиваемая генерация и стабильные имена для интеграции с другими модами.

## Wiki

Краткая документация по параметрам [руд, блоков и их генерации](docs/wiki/README.md).

## Принятые технические допущения

В репозитории изначально не было исходников. Идентификаторы `IC2:blockOreTin`, `IC2:blockOreCopper`, `IC2:blockOreLead` и `IC2:blockOreUran` указывают на старую версию IndustrialCraft 2, поэтому проект создан для **Minecraft 1.7.10 + Forge 10.13.4.1614**. Если сервер использует другую версию Minecraft/Forge, это нужно уточнить до дальнейшей разработки.

Mod ID — `haswellnexus` (lowercase, пригоден для Forge и имён ресурсов); отображаемое имя в игре — `Haswell Nexus`.

## Что уже заложено

- Регистрируются собственные блоки `haswellnexus:ore_tin`, `ore_copper`, `ore_lead`, `ore_uranium`.
- При установленном IC2 блок пытается использовать иконку исходной руды, а также её базовое поведение добычи. Если исходный блок не зарегистрирован, используется ресурсная иконка IC2; без IC2 — ванильная текстура железной руды и сам блок в качестве дропа.
- Руды добавляются в OreDictionary под ключами `oreTin`, `oreCopper`, `oreLead`, `oreUranium`.
- Параметры генерации каждой руды настраиваются в `config/HaswellNexus.cfg`. При первом запуске после обновления старый `config/haswellnexus.cfg` автоматически переименуется, если файл ещё не был перенесён. При шансе `100%` применяется исходная IC2-модель с переменным числом жил на чанк; шанс ниже 100% добавляет возможность пропустить генерацию этой руды в чанке.
- Названия блоков и комментарии конфигурации даны на русском.
- Публичная точка входа API имеет точное Java-имя `Haswell.Nexus.API` (пакет `Haswell.Nexus`, класс `API`) и находится отдельно от основного кода мода. Совместимые моды получают блок по стабильному идентификатору материала: `tin`, `copper`, `lead`, `uranium`.

Параметры сверены с форком IC2 `v2.2.933` (`BlocksItems.initBlocks()` и `IC2.generate()`):

| Материал | IC2 block | Базовый фактор частоты на 64 высоты | Блоков в жиле | Прочность / сопротивление | Кирка | XP |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Медь | `IC2:blockOreCopper` | 15 | 10 | 3 / 5 | 1 | 1 |
| Олово | `IC2:blockOreTin` | 25 | 6 | 3 / 5 | 1 | 1 |
| Уран | `IC2:blockOreUran` | 20 | 3 | 4 / 6 | 2 | 2 |
| Свинец | `IC2:blockOreLead` | 8 | 4 | 2 / 4 | 1 | 1 |

Для всех используется `Material.rock`, замена обычного камня и соответствующие OreDictionary-ключи.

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
# IC2:blockOreCopper -> haswellnexus:ore_copper (медь)
B:IC2.blockOreCopper=true
# IC2:blockOreTin -> haswellnexus:ore_tin (олово)
B:IC2.blockOreTin=true
# IC2:blockOreUran -> haswellnexus:ore_uranium (уран)
B:IC2.blockOreUran=true
# IC2:blockOreLead -> haswellnexus:ore_lead (свинец)
B:IC2.blockOreLead=true
```

OreDictionary сам по себе не меняет блоки, уже записанные в чанках. Haswell Nexus дополнительно поддерживает приоритет источников для OreDictionary и стандартных рецептов верстака:

```properties
[priority]
S:modPriority <
    haswellnexus
    IC2
    minecraft
>
B:applyToCraftingRecipes=true
```

Первый mod ID с зарегистрированным кандидатом предпочтительнее для четырёх ключей руд Nexus (`oreCopper`, `oreTin`, `oreUranium`, `oreLead`); порядок по умолчанию — Haswell Nexus, затем IC2 и vanilla (`minecraft`). Для общего доступа к выбранному стеку есть `API.getPreferredOreStack("oreCopper")`. Forge отдаёт OreDictionary-списки как неизменяемые, поэтому Nexus не меняет глобальный порядок `OreDictionary.getOres`. При включённой настройке после загрузки всех модов Nexus нормализует входы и выходы стандартных shaped/shapeless рецептов ванильного верстака и Forge OreDictionary, если они используют эти четыре ключа; машинные рецепты и произвольные пользовательские recipe handlers не переписываются. UniDict остаётся вариантом для более широкой унификации.

Для новых чанков режим по умолчанию использует генератор IC2 и после генерации заменяет его руды на соответствующие блоки Haswell Nexus, чтобы не создавать двойные жилы. Если переключатель конкретного сопоставления выключен, руда IC2 остаётся без замены, а Nexus не запускает для неё вторую генерацию. Для уже созданных чанков команда с уровнем прав оператора 2 (`/haswellnexus replace-loaded`) ставит в очередь замену **загруженных чанков текущего измерения**; чанки, выгрузившиеся до обработки, будут пропущены и посчитаны в отчёте. Остальные старые чанки можно конвертировать постепенно, установив `autoReplaceOnChunkLoad=true`; перед миграцией сделай резервную копию мира. Замена блоков не удаляет IC2 из реестра блоков; обработка самих сохранённых блоков не переписывает рецепты.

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

Важно: просто пропустить генератор предотвращает появление дубликатов в новых чанках, но не удаляет IC2-блоки из реестра и не меняет уже созданные чанки. Это отдельные задачи для форка/миграции мира. Если форк полностью убирает исходные IC2-блоки, проверьте для него имена текстур (`ic2:blockOreTin` и т. п.) и нужные рецепты: при отсутствии исходного блока Nexus использует собственную руду как дроп.

## Автоматические стабильные релизы

GitHub Actions собирает мод и публикует обычный **stable GitHub Release** при каждом push в любую ветку, кроме коммитов с маркером `[skip stable release]`; сам PR без нового push релиз не публикует. Patch-версия увеличивается на число новых non-merge коммитов после общей точки с последним стабильным релизом: 1 коммит даёт `+1`, 4 коммита — `+4` (количество изменённых файлов не учитывается). Если новых non-merge коммитов нет, сборка/публикация пропускается. Первый релиз сохраняет базовую версию `v1.0.0`; ручной запуск workflow с `version` позволяет пересобрать или исправить конкретный релиз. Неудачная сборка не создаёт релиз. Релизы не помечаются как pre-release. Важно: push в рабочую ветку тоже публикует публичный stable-релиз и может сделать его Latest. Заголовок — `Haswell Nexus - v<версия>`, JAR — `Haswell.Nexus-v<версия>.jar`.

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

Сборка в рабочем контейнере не проверена: здесь отсутствуют Java и Gradle. В будущем реестр материалов можно расширить на слитки, пыль и другие формы, сохранив эту же схему стабильных идентификаторов и OreDictionary-имён.
