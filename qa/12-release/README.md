# Релизная проверка

- Чистая установка
- Новый мир
- Старый мир
- Регресс на одном SHA
- JAR
- Известные ограничения

Реестр и критерии: [catalog.json](../catalog.json). Дополнительные проверки фиксируются в реестре до реализации.

`required.json` and `gate.py` collect required workflows by exact SHA; no older PASS can close a candidate. Push runs evidence-only; manual strict mode fails until every required run passes and defect/coverage gaps are closed. This is a gate, not a workflow dispatcher or final regression run. Final regression follows defect fixes.

## Проверка самого релизного контроля

`python qa/12-release/gate_test.py` — 13 независимых offline-проверок: исторический SHA не считается текущим, последняя попытка имеет приоритет, пропущенные/нейтральные/незавершённые задания и пустая выдача не дают PASS, ошибки API и неполная пагинация блокируют допуск, открытые дефекты и пробелы не скрываются. Проверяется существование каждого файла обязательного workflow. Порог строгий: все jobs должны завершиться success; условные пропуски требуют явного пересмотра контракта, а не автоматического исключения.

Сводка push-запуска может быть зелёной при INCOMPLETE кандидате: она доказывает только работу сборщика доказательств. Для допуска нужен отдельный строгий запуск на неизменяемом SHA после завершения всех обязательных проверок.
