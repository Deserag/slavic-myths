# Финальный технический аудит — фактический результат

Статус: IN_PROGRESS. Не OWNER ACCEPTED и не полное подтверждение всех эффектов 122 украшений.
База: feature/accessory-audit, faf0a1b4b93685e2ebaa3415d96c2b7623bc0559. Получена fast-forward, исходное дерево чистое. CI базы: https://github.com/Deserag/slavic-myths/actions/runs/47313430877 — success.

## IMPLEMENTED
- Амулет мясника: учтён реальный путь добычи через тушу системы разделки. При создании туши фиксируется право убийцы на бонус; при разделке или истечении жизни удваиваются только разрешённые материалы. Классифицированы домашние гусь/утка/коза и их сырое/готовое мясо. Базовые количества без амулета сохранены. Повторный interact после разделки не создаёт ресурсов.
- Локализованы подсказки и сообщение Оберега Гнетеи; добавлены имена и подсказки Оберега Девятой Жизни и Плаща князя земель на RU/EN. Изображения и характеристики не менялись.
- Добавлены 10 GameTests. Все исходные 19 сохранены.

## BUILD
Java 21.0.12, NeoForge 21.1.255, Minecraft 1.21.1.
`gradlew.bat --no-daemon clean build --console=plain` — PASS, 3m40s; 3000 планировок.
`python tools/verify_early_accessories.py` — PASS.
JAR: build/libs/slavicmyths-2.6.1-ocean-accessories-20261121.jar.
SHA256: 138AB0C3A69B4E1E031B83ABDB69E5FFBDFF79FD96B39F0DE7FD60F35E3CD1C4.

## AUTOMATED TESTS / RUNTIME
`gradlew.bat --no-daemon -Paccessories278Check runAccessories278Checks --console=plain` — 29/29 PASS, 34s.
Лог: run-accessories278-20261025/logs/latest.log, 2026-12-04 13:42:18; координаты -2772186 -59 -6830222 (время execution host в логе).
Новые тесты: bossAccessoriesSlotsAndEffects; earlyInactiveSlots; exchangeSecondWindActualLethalDamage; peacefulActualExperienceAndMining; exchangeActualCombatAndCleanse; butcherActualGooseDrops; exchangeActualPaymentAndDuplicateRequest; exchangeActualSleepAndExhaustion; healerSharesActualRestoredHealth; crusherActualArmorAndBeastThreshold.

## GAMEPLAY
Реальные серверные пути: giveExperiencePoints, getDestroySpeed, hurt/death/totem, addEffect, heal и фактический HP союзника, расчёт брони, создание туши после убийства и её interact ножом, итоговые ItemEntity, серверное списание оплаты и выдача товара, отклонение повторного запроса и неподходящего продавца.
Новые первоначальные падения тестов включали ошибочные условия: отсутствие onGround после tick, расчёт от 20 HP вместо максимума коровы 10 HP, ожидание мяса вместо туши. Эти условия исправлены; ожидания процентов сохранены. Проверка реальной разделки после исправления PASS. Не утверждается, что вся требуемая матрица воспроизведена до/после.

## VISUAL / INSTALLATION
Клиент запущен с отдельным gameDirectory work/accessory-final-client, громкость 0.1. Ресурсы загрузились. После запрета владельцем управления компьютером ввод и управление окнами прекращены, тестовый клиент остановлен. Все иконки и меню внутри мира не просмотрены: NOT_RUN. JAR в пользовательские профили не устанавливался.
В логе клиента есть предупреждения о моделях голов морских боссов и winter_armor_ingot, субтитрах Tryaseya и README.txt в models; это вне scope и не исправлялось.

## REGRESSIONS / ACCEPTANCE MATRIX
| REQUIREMENT | EVIDENCE | STATUS |
|---|---|---|
| 122 уникальных записи каталога | creative_catalog.tsv, проверка уникальности | PASS |
| Модели и прямые ссылки на текстуры всех 122 | JSON и наличие файлов | PASS |
| Имена RU/EN всех 122 | JSON локализации после исправлений | PASS |
| Сортировка редкости/слота/активности | accessoryCreativeOrder | PASS |
| Слоты, дубликаты, отключение, сериализация | прежние тесты и earlyInactiveSlots | PASS |
| Проверенные фактические эффекты выше | 29 GameTests, указанные реальные пути | PASS |
| Полная матрица всех эффектов каждого украшения | см. FINAL_AUDIT_CATALOG.md; полного доказательства нет | NOT_RUN |
| Все оружейные/классовые способности и ультимейты с Безвременьем | прежний тест dispatcher; полного покрытия callsites нет | NOT_RUN |
| Все отражаемые снаряды и их собственные столкновения | полного runtime покрытия нет | NOT_RUN |
| Все боссы/добыча/выживание без OP | полного прохождения нет | NOT_RUN |
| Все сочетания 13 хозяйственных украшений из #555 | покрытие частичное | NOT_RUN |
| MP/relog/restart/dimension для каждого эффекта | полного покрытия нет | NOT_RUN |
| Все иконки, меню и HUD в мире | управление компьютером запрещено владельцем | NOT_RUN |
| Текстуры/оружие/броня/баланс боссов | diff ограничен аксессуарами, локализацией, интеграцией туши, тестами | PASS |

## NOT_RUN / BLOCKED
Полные функциональные проверки, указанные NOT_RUN, остаются незавершёнными; внешнего технического блокера для серверного расширения тестов не установлено. Управление клиентом запрещено владельцем, поэтому UI/визуальная приёмка недоступна этим способом. Предварительные цены и привязка лечебных обменов не менялись и требуют решения владельца. Эта работа не закрывает #555/#556/#559 и не доказывает готовность релиза.
