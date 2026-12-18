# Сохранение данных

- Перезапуск сервера
- Инвентарь
- Классы
- Структуры
- Боссы
- Выход во время боя
- Корабли и груз
- Измерения

Реестр и критерии: [catalog.json](../catalog.json). Запланированные сценарии ещё не означают реализованные тесты.

Выделенный сервер и перезапуск двух реальных клиентов дополнительно покрываются `../09-multiplayer/driver.py`. Набор не заменяет полную проверку навыков, Curios, структур, грузов и боя.

`../09-multiplayer/lifecycle/` — отдельные JVM и две клиентские сессии, класс/ранг/слот/абсолютный кулдаун, Curios, предметы, отдельные измерения, ledger печати, UUID владельца и груз ступы, legacy nested NBT после сохранения в сундуке. Это частичное SAVE-002..005, не полная миграция старого мира и не экипаж морского корабля.

## DISK-RECOVERY: actual chunk and disk recovery

`qa-disk-recovery.yml` runs 8 assertions in two isolated server JVMs. Paid kitchen (blocked output), textile, drying, partial altar, chest custom components, resident and settlement grievance are created in a remote forced chunk. The actual chunk/entity must unload and reload as new instances. After explicit save flush, the Python driver terminates only the disposable server with SIGKILL and verifies the saved file hashes. Second JVM opens the same world and verifies exact outputs, continued paid transactions and no duplicate completion. No guarantee for unsaved or mid-write data, pre-port migration, real clients or every saved system. Run: https://github.com/Deserag/slavic-myths/actions/runs/50045804959.

## WORLD-LIFECYCLE: закрытие нагруженного натурального мира

`../08-performance/world-lifecycle/` и `qa-world-lifecycle.yml`: после 1200/12000/36000 тиков обычной нагрузки в трёх измерениях сервер начинает последнюю оплаченную партию прядения и изменяет контрольные предметы с custom data, затем вызывает штатный halt без предварительного saveEverything и снятия force-load. Драйвер требует нулевого кода выхода, реальных файлов региона и сущностей каждой площадки, журнала штатного сохранения и JFR. Новая JVM открывает тот же каталог, без повторного добавления force-load, сверяет контрольные предметы, UUID живых существ, сохранённый незавершённый вход/выход производства, точное завершение партии, прирост тиков и реальную выгрузку всех площадок/сущностей перед вторым штатным закрытием. Таймаут/принудительное завершение никогда не считается PASS. Это не аварийное отключение питания, не полная проверка любого SavedData и не клиентские сохранения; аварийное восстановление покрывается отдельно.
