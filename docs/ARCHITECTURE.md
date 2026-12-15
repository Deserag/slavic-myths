# Архитектура Slavic Myths

Срез дерева исходников `e2d307b7508cd88bf449507521b260adee0d3025` (15.12.2026). Minecraft 1.21.1, NeoForge 21.1.255, Java 21, один mod ID `slavicmyths` и один production JAR. Версии и зависимости определяются [gradle.properties](../gradle.properties) и [build.gradle](../build.gradle). Это карта навигации по фактическим путям, не утверждение о завершении архитектурного рефакторинга.

## Источники реализации

| Область | Источник |
|---|---|
| Bootstrap и регистрации | [SlavicMyths.java](../src/main/java/org/slavicmyths/SlavicMyths.java), [registry](../src/main/java/org/slavicmyths/registry), [ModGear](../src/main/java/org/slavicmyths/item/ModGear.java) |
| Оружие | [content/weapons](../src/main/java/org/slavicmyths/content/weapons), [WeaponDefinitionCatalog](../src/main/java/org/slavicmyths/content/weapons/WeaponDefinitionCatalog.java), [combat](../src/main/java/org/slavicmyths/combat) |
| Ввод оружия | [WeaponSkillInput](../src/main/java/org/slavicmyths/client/WeaponSkillInput.java), [WeaponSkillBindings](../src/main/java/org/slavicmyths/combat/WeaponSkillBindings.java), [WeaponCooldownKeys](../src/main/java/org/slavicmyths/combat/cooldowns/WeaponCooldownKeys.java); серверные владельцы реального исполнения |
| Броня, аксессуары, руны | [content](../src/main/java/org/slavicmyths/content); конкретные регистрации, эффекты и сохранение проверять по текущему коду |
| Существа и боссы | [entity](../src/main/java/org/slavicmyths/entity), [ModEntities](../src/main/java/org/slavicmyths/registry/ModEntities.java); отдельные тематические пакеты также существуют |
| Мир | [world](../src/main/java/org/slavicmyths/world), [worldgen](../src/main/java/org/slavicmyths/worldgen), региональные модули и data JSON |
| Поселения, Чудь и корабли | [posad](../src/main/java/org/slavicmyths/posad), [chud](../src/main/java/org/slavicmyths/chud), [ships](../src/main/java/org/slavicmyths/ships) |
| Классы | [ClassDefinitions](../src/main/java/org/slavicmyths/rpg/classes/ClassDefinitions.java), [ClassState](../src/main/java/org/slavicmyths/rpg/classes/ClassState.java), [rpg](../src/main/java/org/slavicmyths/rpg) |
| Клиент | [client](../src/main/java/org/slavicmyths/client): рендереры, HUD, анимации, экраны и ввод |
| Ресурсы и генерация | [src/main/resources](../src/main/resources), [Gradle](../gradle), [tools](../tools); некоторые старые docs-пакеты пока являются входами генераторов |
| Проверки | [gradle/verification](../gradle/verification), opt-in source sets, [TESTING.md](TESTING.md) |

На указанном снимке в `src/main/java` 3008 Java-файлов, в `src/main/resources` 18869 файлов. Это подсчёт Git tree, не количество зарегистрированных игровых объектов.

## Инварианты изменений

- Сохранить registry ID, modid, NBT/Data Components, network payload ID, совместимость миров, существующий баланс и семантику ввода. Рефакторинг не разрешает ребаланс.
- Common/server не зависит от клиентских классов. Сервер определяет боевые последствия, состояние, награды и владение; клиент отображает и отправляет ограниченные запросы.
- Один источник параметра; не дублировать значения в tooltip/HUD и исполнении. Проверять реальных потребителей перед переносом.
- Существующие пакеты ещё не полностью соответствуют целевому дереву. Не переносить массово до проверки регистрации, зависимостей, mixin, reflection, генераторов и тестов.
- Исходные и сгенерированные ресурсы не должны поставлять два файла с одним путём в JAR. Приоритет утверждённого арта сохранять адресно, не скрывать конфликт глобальным duplicatesStrategy.
- Тестовые классы, локальные отчёты и временные миры не входят в production JAR.

## Действующие технические документы

- [Целевой архитектурный стандарт](refactoring/ARCHITECTURE_STANDARD.md), [чек-лист рефакторинга](refactoring/CHECKLIST.md), [распределение ответственности](../ARCHITECTURE_WORK_SPLIT.md).
- [Требования к контенту](requirements/README.md), [визуальный стандарт](requirements/EQUIPMENT_VISUAL_STANDARD.md), [контракт ввода](requirements/WEAPON_SKILL_INPUT_STANDARD_20261122.md).
- [Состояние](PROJECT_STATUS.md), [план](ROADMAP.md), [тестирование](TESTING.md).

## История

[Предыдущая полная редакция](https://github.com/Deserag/slavic-myths/blob/e2d307b7508cd88bf449507521b260adee0d3025/docs/ARCHITECTURE.md) содержит прежние технические решения, отчёты, пути и SHA для воспроизведения исторических этапов. Проверять их против текущего HEAD. Сохранённые в архиве значения не заменяют текущую реализацию. [Архив](ARCHIVE_INDEX.md).
