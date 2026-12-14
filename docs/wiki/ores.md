# Руды и слитки Haswell Nexus

Nexus регистрирует собственные блоки медной, оловянной, урановой и свинцовой руды. Source-блоки необязательны: интеграция использует прямые registry IDs и не требует compile-time зависимости от IC2, NuclearCraft, Immersive Engineering или Galaxy Space.

## Таблица руд

| Материал | Nexus registry ID | Основной IC2 ID | Hardness | Resistance | Уровень кирки | XP | OreDictionary |
|---|---|---|---:|---:|---:|---:|---|
| Медь | `haswellnexus:ore_copper` | `IC2:blockOreCopper` | 3.0 | 5.0 | 1 | 1 | `oreCopper` |
| Олово | `haswellnexus:ore_tin` | `IC2:blockOreTin` | 3.0 | 5.0 | 1 | 1 | `oreTin` |
| Уран | `haswellnexus:ore_uranium` | `IC2:blockOreUran` | 4.0 | 6.0 | 2 | 2 | `oreUranium` |
| Свинец | `haswellnexus:ore_lead` | `IC2:blockOreLead` | 2.0 | 4.0 | 1 | 1 | `oreLead` |

## Дополнительные источники замены

Все сопоставления включены по умолчанию и имеют собственные переключатели в категории `[replacement]`. Текстуры всех четырёх Nexus-руд также скопированы в `assets/haswellnexus/textures/blocks/` из NuclearCraft `blockOre0/1/2/4` (метаданные copper/tin/lead/uranium); они не загружаются из source-модов во время игры. Лицензия и источники копий упакованы в `META-INF/NOTICE` и `META-INF/licenses/NuclearCraft-MIT.txt`.

| Мод | Source registry block | Metadata → Nexus material | Scope |
|---|---|---|---|
| IC2 | `IC2:blockOreCopper` | 0 → медь | Все измерения |
| IC2 | `IC2:blockOreTin` | 0 → олово | Все измерения |
| IC2 | `IC2:blockOreUran` | 0 → уран | Все измерения |
| IC2 | `IC2:blockOreLead` | 0 → свинец | Все измерения |
| NuclearCraft | `NuclearCraft:blockOre` | 0 → медь, 1 → олово, 2 → свинец, 4 → уран | Все измерения |
| Immersive Engineering | `ImmersiveEngineering:ore` | 0 → медь, 2 → свинец | Все измерения |
| Galaxy Space | `GalaxySpace:ores` | 3 → уран | Только dimension 0 (обычный мир) |

У Galaxy Space заменяется только общий uranium-ore block в обычном мире. Отдельные планетные блоки Galaxy Space не сопоставляются и остаются нетронутыми. Source mappings также используются при проверке наличия чужого worldgen и при замене старых/новых блоков.

## Слитки Nexus

| Материал | Nexus item | Nexus metadata | OreDictionary | IC2 metadata reference |
|---|---|---:|---|---|
| Медь | `haswellnexus:ingot` | 0 | `ingotCopper` | `IC2:itemIngot:0` |
| Олово | `haswellnexus:ingot` | 1 | `ingotTin` | `IC2:itemIngot:1` |
| Свинец | `haswellnexus:ingot` | 2 | `ingotLead` | `IC2:itemIngot:5` |

Все три иконки лежат в ресурсах Nexus и читаются только из собственного JAR. В ветке IC2, с которой сверялись эти соответствия, нет PNG-файлов медного, оловянного и свинцового слитков — присутствует только текстура стали. Поэтому локальные иконки скопированы из NuclearCraft (`assets/nc/textures/items/materials/0.png`, `1.png`, `2.png`); оригинальная MIT-лицензия и источник упакованы в `META-INF`. Nexus не вызывает IC2 item registry во время отрисовки. Слитки — собственный item Nexus, а не alias на IC2; OreDictionary содержит отдельные Nexus stacks и стандартные `ingotCopper`, `ingotTin`, `ingotLead` keys.

API:

```java
ItemStack copper = Haswell.Nexus.API.getIngotStack("copper");
String copperKey = Haswell.Nexus.API.getIngotOreDictionaryName("copper");
ItemStack preferred = Haswell.Nexus.API.getPreferredOreStack("ingotCopper");
```

## Поведение при добыче

- Текстуры, hardness, resistance, harvest level и XP принадлежат Nexus и задаются локальными ресурсами/`OreDefinition`; иконки и block properties source-модов не читаются.
- При добыче Nexus-руда всегда выпадает собственным блоком Nexus, с количеством 1 и metadata 0; текстуры, свойства, drop и XP не делегируются source-модам.
- Все четыре блока и три слитка регистрируются в OreDictionary под ключами из таблиц.
- Nexus регистрирует прямые рецепты печи для меди, олова и свинца: один соответствующий блок Nexus-руды переплавляется в один Nexus-слиток с 0.5 XP. Это повторяет прямой furnace route IC2. В Nexus нет собственных machine-рецептов и дополнительных рецептов использования этих слитков; usage-рецепты машин должны быть добавлены в самих форках.
- Для GTNH NEI `2.9.31-GTNH` есть необязательная клиентская интеграция. Source stacks скрываются только если Nexus выбран предпочтительным OreDictionary-кандидатом, включён соответствующий `hide<ModID>ItemsInNEI` и выставлен `*RecipesSynchronizedWithNexus`. Hide-флаги включены по умолчанию, но sync-флаги по умолчанию `false`, так что исходные руды/слитки остаются в панели NEI до проверки синхронизации стандартных и машинных рецептов соответствующего форка. Менять машинные recipe managers обязан сам форк; `API.hideItem` не меняет записи рецептов. В NEI `API.hideItem` скрывает предметы из панели и может отфильтровать скрытый вариант ингредиента при отображении, поэтому этот gate обязателен.
- Source mappings нужны для поиска исходных блоков при необязательной замене/worldgen, имеют отдельные config toggles и используются NEI-интеграцией для точного item metadata исходной руды.
- Без GTNH NEI Nexus продолжает работать; NEI — необязательная compile-only интеграция, а скрытие из NEI не меняет реальные рецепты, OreDictionary или доступность предметов в игровом мире.

Уровень кирки — Forge `setHarvestLevel("pickaxe", level)`: `1` соответствует каменной кирке, `2` — железной. Опыт задаётся как количество XP, которое блок выбрасывает при разрушении игроком.
