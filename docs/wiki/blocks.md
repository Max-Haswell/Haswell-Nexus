# Блоки Haswell.Nexus

## Идентификаторы и локализация

Одна руда — один отдельный блок, без вариантов metadata:

| Материал | Registry ID | Ключ названия |
| --- | --- | --- |
| Медь | `haswellnexus:ore_copper` | `tile.haswellnexus.ore_copper.name` |
| Олово | `haswellnexus:ore_tin` | `tile.haswellnexus.ore_tin.name` |
| Уран | `haswellnexus:ore_uranium` | `tile.haswellnexus.ore_uranium.name` |
| Свинец | `haswellnexus:ore_lead` | `tile.haswellnexus.ore_lead.name` |

Русские и английские отображаемые названия находятся в `assets/haswellnexus/lang/ru_RU.lang` и `en_US.lang`.

## Общие свойства

- Java-класс: `ru.haswell.nexus.block.NexusOreBlock`.
- Материал: `Material.rock`.
- Звук: камень (`Block.soundTypeStone`).
- Инструмент: кирка; уровень зависит от руды и указан в [таблице руд](ores.md).
- Текстура: статический локальный PNG `assets/haswellnexus/textures/blocks/ore_<material>.png`, упакованный в Nexus JAR; изображение source-блока и IC2 registry во время рендеринга не запрашиваются.
- Hardness, resistance, harvest level и XP берутся из локального `OreDefinition` и одинаковы независимо от source-модов.
- Если включённый source block зарегистрирован, Nexus может сохранить его item-drop и metadata для совместимости с устаревшими машинными рецептами. Без source block Nexus ore выпадает как собственный блок.
- Копии текстур NuclearCraft и соответствующая лицензия перечислены в `META-INF/NOTICE` и `META-INF/licenses/`.
- Креативная вкладка: стандартная вкладка блоков Minecraft.

`Hardness`, `Resistance` и XP индивидуальны для каждого материала; точные значения приведены в [таблице руд](ores.md). Блоки регистрируются Haswell.Nexus под собственными IDs; они не занимают registry IDs IC2.
