package org.slavicmyths.content.accessories.znakharstvo;

/** Stable template identities and presentation metadata; no game dependencies. */
public enum JewelryDefinition {
    VITALITY("vitality", "живучести", "Дополнительные 4 HP (2 сердца)."),
    VAMPIRISM("vampirism", "вампиризма", "Восстанавливает 10% урона ближнего боя, не более 2 HP за удар."),
    CLEANSING("cleansing", "очищения", "Снимает один обычный вредный эффект раз в 60 секунд."),
    HEALER("healer", "лекаря", "Увеличивает получаемое исцеление на 15%."),
    POISONER("poisoner", "отравителя", "Отравляет цель на 3 секунды; перерыв 10 секунд."),
    LAST_CHANCE("last_chance", "последнего шанса", "Спасает от смерти, оставляя 1 HP; перерыв 15 минут.");
    private final String id;
    private final String displayName;
    private final String description;
    JewelryDefinition(String id, String displayName, String description) {
        this.id = id; this.displayName = displayName; this.description = description;
    }
    public String id() { return id; }
    public String displayName() { return displayName; }
    public String description() { return description; }
}
