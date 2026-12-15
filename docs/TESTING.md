# Проверки Slavic Myths — Minecraft 1.21.1 / NeoForge 21.1.255

Актуальная конфигурация определяется [build.gradle](../build.gradle) и [gradle.properties](../gradle.properties). Java 21. Команды выполнять из корня репозитория в PowerShell; проверять текущий HEAD. Предыдущий smoke-план Forge 1.16.5 находится [в архиве](https://github.com/Deserag/slavic-myths/blob/3d5bb9a4cbed8a5807eda387828fe4c19a7d25af/docs/TESTING.md) и не является инструкцией для этой версии.

## Существующие проверки

```powershell
.\gradlew.bat clean build --console=plain
.\gradlew.bat check --console=plain
python tools/verify_current_resources.py
.\gradlew.bat -PunifiedClassGameCheck runUnifiedClassGameChecks --console=plain
```

Запускать последовательно. `check` запускает подключённые Gradle-проверки; не означает прохождение всех GameTest. Перед дополнительными сценариями сверить задачи в `gradle/verification/` и соответствующий opt-in Gradle-профиль. Python-проверка ресурсов требует Pillow. Сборка не подтверждает качество боя или производительность.

Обычный клиент: `.\gradlew.bat runClient` (только с разрешения, отдельный тестовый мир; не запускать пользовательское сохранение). Обычный клиент не является автоматизированным тестом.

## Инвентаризация инструментов и зависимостей

```powershell
python tools/audit/repository_tool_inventory.py --self-test
python tools/audit/repository_tool_inventory.py
```

Запускать из чистого checkout. Отчёт `build/reports/refactoring/repository-tools.json` содержит снимок HEAD, буквальные ссылки и слабые совпадения имён; отсутствие совпадений не доказывает, что инструмент не используется. Перед удалением проверить динамические пути, ручные вызовы, Gradle, CI и входы генераторов. [Production Java 21](https://github.com/Deserag/slavic-myths/actions/workflows/production-java21.yml) публикует этот отчёт как артефакт `repository-tools-inventory` для `main` и прежней ветки очистки. Отчёт не включать в Git; тесты не отключать ради очистки.

## План единого автоматизированного QA (ещё не реализован)

- Сервер: хитбоксы, столкновения, застревание, навигация, фактические атаки и урон, фазы, смерть/завершение боя, награды, очистка временных сущностей; разные арены и сохранение/повторная загрузка.
- Оружие, броня, руны и аксессуары: реальные входы, эффекты, перезарядки, сетевое состояние и сохранение. Отдельно проверять применимые комбинации и исключения.
- Клиент: производительность (FPS, время кадра), серверные MSPT/TPS, память. Скриншоты по умолчанию не создавать; визуальная проверка отдельная.
- Отчёты: JSON с expected/actual, registry ID, seed, сценарием, commit SHA, окружением и статусом PASS/FAIL/SKIP/ERROR; агрегат и сырые логи в локальной `qa-reports/`, исключённой из Git. Не считать непроведённые проверки успешными.
- Тестовый код и данные не включать в релизный JAR. Не менять обычные миры. Не объявлять тест пройденным без фактического запуска.
