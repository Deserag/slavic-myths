package org.slavicmyths.content.weapons;

import java.util.List;
import java.util.function.ToLongFunction;

/** Immutable presentation contract. Native cooldowns and server-synchronized clocks stay distinct. */
public record WeaponHudSlot(String icon, String label, Cooldown cooldown) {
    public WeaponHudSlot {
        if (icon == null || icon.isBlank() || cooldown == null
                || !java.util.Set.of("", "L", "R", "S+L", "S+R").contains(label)) {
            throw new IllegalArgumentException("Invalid weapon HUD slot");
        }
    }
    public enum Kind { READY, NATIVE, KEY, INDEPENDENT, MAX_DEADLINE, MAX_WITH_INDEPENDENT, FROST, NIGHT }
    public record Cooldown(Kind kind, List<String> keys) {
        public Cooldown {
            java.util.Objects.requireNonNull(kind);
            keys = List.copyOf(keys);
            int count = keys.size();
            boolean valid = switch (kind) {
                case READY, NATIVE -> count == 0;
                case KEY, INDEPENDENT, FROST, NIGHT -> count == 1;
                case MAX_DEADLINE -> count == 2;
                case MAX_WITH_INDEPENDENT -> count == 2 || count == 3;
            };
            if (!valid || keys.stream().anyMatch(String::isEmpty)) {
                throw new IllegalArgumentException("Invalid weapon HUD cooldown: " + kind + " " + keys);
            }
        }
        public long remaining(ToLongFunction<String> saved, long now,
                ToLongFunction<String> frost, ToLongFunction<String> night) {
            return switch (kind) {
                case READY -> 0;
                case NATIVE -> Long.MIN_VALUE;
                case KEY -> saved.applyAsLong(keys.getFirst()) - now;
                case INDEPENDENT -> Math.max(0L, saved.applyAsLong(keys.getFirst()) - now);
                case MAX_DEADLINE -> Math.max(saved.applyAsLong(keys.get(0)), saved.applyAsLong(keys.get(1))) - now;
                case MAX_WITH_INDEPENDENT -> {
                    long base = keys.size() == 3
                            ? Math.max(saved.applyAsLong(keys.get(0)), saved.applyAsLong(keys.get(1))) - now
                            : saved.applyAsLong(keys.get(0)) - now;
                    yield Math.max(base, Math.max(0L, saved.applyAsLong(keys.getLast()) - now));
                }
                case FROST -> frost.applyAsLong(keys.getFirst());
                case NIGHT -> night.applyAsLong(keys.getFirst());
            };
        }
    }

    public static WeaponHudSlot slot(String icon, String label, Kind kind, String... keys) {
        return new WeaponHudSlot(icon, label, new Cooldown(kind, List.of(keys)));
    }
}
