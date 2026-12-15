# #602 G04 — редкие и особые руны

15.12.2026 владелец одобрил референс семи редких и особых рун. Извлечены именно утверждённые семь силуэтов; удалён фон, адаптация к исходному 32×32, ограниченная палитра и бинарная прозрачность. SHA-256 исходного листа `ac449e4b640fc3fc88b75f38948a737a8dcec9562d4454cfa9919faac6fd5d1d`. Полный лист в чате, в Git сохранены мастер-спрайты и [manifest](../../../tools/rune-art-g04/manifest.json).

| Руна | ID | Фактический спрайт |
|---|---|---|
| Парящего оружия | `rune_floating_weapon` | ![rune_floating_weapon](../../../tools/rune-art-g04/rune_floating_weapon.png) |
| Полёта | `rune_flight` | ![rune_flight](../../../tools/rune-art-g04/rune_flight.png) |
| Редкая защита | `rune_rare_protection` | ![rune_rare_protection](../../../tools/rune-art-g04/rune_rare_protection.png) |
| Смерти | `rune_death` | ![rune_death](../../../tools/rune-art-g04/rune_death.png) |
| Берсерка | `rune_berserker` | ![rune_berserker](../../../tools/rune-art-g04/rune_berserker.png) |
| Жертвы | `rune_sacrifice` | ![rune_sacrifice](../../../tools/rune-art-g04/rune_sacrifice.png) |
| Зловещей ауры | `rune_ominous_aura` | ![rune_ominous_aura](../../../tools/rune-art-g04/rune_ominous_aura.png) |

- Локально проверено 7/7 PNG: 32×32, бинарная alpha, семь различных RGBA и alpha-масок; Git blob SHA совпадают с вычисленными локально.
- Исторические rare_rune_resources_1343.py и underground_mob_resources.py копируют новые канонические мастер-файлы. Осколки остаются отдельной группой G14; их исходная генерация не изменена.
- Не изменены модели, Java, ID, рецепты, лут, редкость, эффекты, версия и другие игровые ресурсы. G11 (сёстры-лихорадки и Вий) сохраняется по решению владельца без правок.
- Gradle, реальный клиент, проверка GUI/сокетов — NOT_RUN / OWNER_PENDING. Референс утверждён, игровой вид ещё не принимался.
