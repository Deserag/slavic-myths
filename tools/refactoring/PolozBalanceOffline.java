package org.slavicmyths.refactoring;

import org.slavicmyths.poloz.PolozRules;

/** Pure-Java compatibility checks. No Minecraft runtime or registry bootstrap. */
public final class PolozBalanceOffline {
    private static int checks;

    private static void need(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {
        need(PolozRules.MAX_HEALTH == 3000, "max HP");
        need(PolozRules.BASE_DAMAGE == 26, "base damage");
        need(PolozRules.BASE_MOVEMENT_SPEED == .23, "base movement");
        need(PolozRules.KNOCKBACK_RESISTANCE == 1, "knockback");
        need(PolozRules.FOLLOW_RANGE == 80, "follow range");
        for (float hp = -1; hp <= 3001; hp += .5f) {
            need(PolozRules.phase(hp) == (hp <= 900 ? 3 : hp <= 2100 ? 2 : 1), "phase " + hp);
        }
        for (float hp : new float[]{Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY,
                Math.nextUp(900f), Math.nextDown(900f), Math.nextUp(2100f), Math.nextDown(2100f)}) {
            need(PolozRules.phase(hp) == (hp <= 900 ? 3 : hp <= 2100 ? 2 : 1), "phase edge " + hp);
        }
        for (int skill = -1; skill <= 8; skill++) {
            float expected = 26 * switch (skill) {
                case 1 -> 1f; case 2 -> 1.35f; case 3 -> .8f;
                case 4 -> .7f; case 5 -> .65f; default -> 0f;
            };
            need(Float.floatToIntBits(PolozRules.damage(skill)) == Float.floatToIntBits(expected), "damage " + skill);
            for (int phase = 1; phase <= 3; phase++) {
                int cooldown = switch (skill) {
                    case 1 -> new int[]{440, 360, 300}[phase - 1];
                    case 2 -> new int[]{600, 520, 440}[phase - 1];
                    case 3 -> new int[]{560, 460, 380}[phase - 1];
                    case 4 -> new int[]{360, 320, 280}[phase - 1];
                    case 5 -> 1100;
                    default -> phase == 3 ? 700 : 900;
                };
                need(PolozRules.cooldown(skill, phase) == cooldown, "cooldown " + skill + "/" + phase);
            }
        }
        for (int phase = 0; phase <= 4; phase++) {
            for (boolean water : new boolean[]{false, true}) {
                double expected = (water ? .18 : .23) * (phase == 1 ? 1 : phase == 2 ? 1.1 : 1.2);
                need(Double.doubleToLongBits(PolozRules.movementSpeed(water, phase))
                        == Double.doubleToLongBits(expected), "movement " + phase + "/" + water);
            }
        }
        System.out.println("Poloz balance offline PASS: " + checks + " assertions");
    }
}
