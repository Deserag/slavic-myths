# Релизная проверка

- Чистая установка
- Новый мир
- Старый мир
- Регресс на одном SHA
- JAR
- Известные ограничения

Реестр и критерии: [catalog.json](../catalog.json). Дополнительные проверки фиксируются в реестре до реализации.

`required.json` and `gate.py` collect required workflows by exact SHA; no older PASS can close a candidate. Push runs evidence-only; manual strict mode fails until every required run passes and defect/coverage gaps are closed. This is a gate, not a workflow dispatcher or final regression run. Final regression follows defect fixes.
