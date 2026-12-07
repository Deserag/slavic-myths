# Где находится код оружия

Точка входа для поиска оружия — `org.slavicmyths.content.weapons`.

| Регион | Пакет | Что внутри |
| --- | --- | --- |
| Badlands | `content/weapons/badlands` | определения, предметы, боевые навыки, HUD |
| Пустыня | `content/weapons/desert` | определения, состояние, параметры, предметы, навыки, HUD |
| Море | `content/weapons/marine` | определения, состояние, предметы, правила, навыки, HUD |
| Нижний мир | `content/weapons/nether` | определения, состояние, предметы, правила, навыки, HUD |
| Степь | `content/weapons/steppe` | определения, состояние, очередь, предметы, навыки, HUD |
| Зима | `content/weapons/winter` | определения, состояние, параметры, предметы, навыки, HUD |

Общий каталог определений — `WeaponDefinitionCatalog` (172 логических ID: 163 типизированных и 9 явно классифицированных неоружейных записей); каталог материалов и их регистрации — `WeaponCatalog`; начальные компоненты — `WeaponDefaults`; особые редкие предметы — `RareWeapons`. HUD-метаданные региона — `<region>/*WeaponHud`, общий индекс — `WeaponHudCatalog`. Ввод и общие боевые контракты остаются в `combat`, отображение — в `client`. Шесть региональных семейств собраны по каталогам. Оружие отдельных боссов остаётся рядом с механикой своего владельца; ID сверяются через `WeaponDefinitionCatalog` и `RegisteredWeaponCatalog`. `NativeWeaponSpec` типизирует 61 оружие с собственной реализацией: численные параметры остаются у нативных предметов и навыков, а не дублируются в индексе. Клиентские рендереры остаются в `client`, общие правила ввода — в `combat`.

## Оружие отдельных боссов и систем

Эти предметы остаются рядом с механикой, которой они принадлежат. Их регистрационные ID проверяются через `RegisteredWeaponCatalog`, а расположение исходников указано здесь:

| Владелец | Исходники |
| --- | --- |
| Артефакты | `artifact/VelesStaffItem`, `VelesStaffNetwork` |
| Бандиты | `bandit/NightingaleDagger`, `BossWeaponSounds` |
| Полоз | `poloz/PolozWhip` |
| Глубины | `depth/PoolSpear` |
| Финист | `finist/FinistBow` |
| Знахарство | `znakharstvo/ZnakharStaff` |
| Пустынное лечение | `desert/HealingStaffItem` |
| Моревой | `morovoy/MorovoyStaff` |
| Карачун | `karachun/NightScythe` |
| Морозко | `morozko/FrostStaff`, `FrostStaffTargeting` |
| Курган | `kurgan/BurialWeapon` |
| Капитан | `winterboss/ShipCaptainAxe` |
| Сёстры | `sisters/BossRewardWeapons`, `GneteyaGreatHammer`, `GneteyaHammerNetwork` |
| Общие предметы | `item/SpearItem`, `ThunderAxeItem`, `ThunderSpearCombat`, `StormStaffItem`, `MythShieldItem`, `HeavyWeaponItem` |

Клиентские модели и рендереры находятся в `client`; боевые входы и общая обработка урона — в `combat`. Они разделены по ответственности, поэтому не переносятся в серверные региональные пакеты оружия.
