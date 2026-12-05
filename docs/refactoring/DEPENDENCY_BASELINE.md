# Baseline архитектурных зависимостей — 2026-12-05

Источник: GitHub Actions [47494600669](https://github.com/Deserag/slavic-myths/actions/runs/47494600669), HEAD a1aee65c17f16ed4f93f31ca6e9e09e40775a910, артефакт architecture-inventory (15922310429). JSON фактически скачан и изучен.

| Метрика | Значение |
|---|---:|
| Java-файлы | 2033 |
| Java-пакеты | 148 |
| Верхнеуровневые группы (с root) | 105 |
| Направленные связи групп | 1192 |
| Сильно связные компоненты размером > 1 | 1 |
| Размер крупнейшей SCC | 104 |
| Файлы с wildcard imports | 1299 |
| Кандидаты common -> client | 28 |

SCC означает взаимную достижимость через цепочки, не 104 прямых цикла и не доказательство runtime-ошибки. Граф эвристический, по импортам/FQ references; не учитывает все динамические связи. Кандидаты client включают корректные dist-gated и JEI классы, их необходимо классифицировать, а не массово удалять. Не заявлять, что все 28 являются дефектами.

## Первые направления
- registry/bootstrap: много зависимостей с обеих сторон; отделить wiring от runtime contracts.
- storage -> armorer (DryingRecipe через registry), storage -> rpg (SackMenu через menu registry), storage -> kitchen (tags и give), storage -> brewing (Fermentation). Начать с общих чистых правил и убрать дубли, затем постепенно переносить инфраструктурные контракты.
- client -> sisters (29 файлов), marine (25), registry (24), badlands (23), entity (22): не переносить до проверки регистрации, client-only и mixin.
- Следующий анализ: отдельно оценить граф без bootstrap/client/compat, подтвердить связи на уровне классов, выделить зависимости для небольших вертикальных срезов. Для общей карты source-level SCC использовать отчёт CI; полноценный compiler/runtime graph, reflection, mixin и event lifecycle остаются открытыми.

## Проверки исходного snapshot
CI clean build PASS; inventory self-test PASS; inventory artifact PASS; verifyFermentationOffline PASS. Игровые тесты, dedicated server, FPS/TPS и MSPT — NOT_RUN.

## Проверка графа без инфраструктурных узлов
На том же JSON-отчёте построены индуцированные подграфы (Tarjan/SCC через NetworkX):

| Исключены верхние группы | Осталось групп | Связей | Крупнейшая SCC |
|---|---:|---:|---:|
| root, client, compat, registry | 101 | 836 | 93 |
| те же + commands | 100 | 754 | 91 |

Даже исключение наиболее очевидных инфраструктурных узлов не устраняет крупную циклическую связность. Поэтому простое перемещение bootstrap или client не решит задачу. Это приближённый срез: feature-local client и bootstrap внутри остальных пакетов ещё остаются в графе.
