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
- Текстура: при наличии исходного блока IC2 берётся его `IIcon` для нужной стороны. Если IC2 загружен, но исходный блок не зарегистрирован, используется ресурсный icon ID вида `ic2:blockOreTin`. Без IC2 используется ванильная текстура железной руды.
- При наличии исходного блока IC2 методы выбора дропа и metadata делегируются ему. Без него блок выпадает сам.
- Креативная вкладка: стандартная вкладка блоков Minecraft.

`Hardness`, `Resistance` и XP индивидуальны для каждого материала; точные значения приведены в [таблице руд](ores.md). Блоки регистрируются Haswell.Nexus под собственными IDs; они не занимают registry IDs IC2.
