import org.slavicmyths.entity.boss.deadbog.DeadBogBossRules;
import org.slavicmyths.entity.boss.deadbog.DeadBogBossRules.Skill;

/** Standalone Java 21 regression check; no Minecraft dependencies. */
public final class DeadBogBossRulesCheck {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        require(DeadBogBossRules.MAX_HP == 1300F, "boss HP");
        require(DeadBogBossRules.phase(781F) == 1, "above second phase threshold");
        require(DeadBogBossRules.phase(780F) == 2, "second phase threshold");
        require(DeadBogBossRules.phase(326F) == 2, "above third phase threshold");
        require(DeadBogBossRules.phase(325F) == 3, "third phase threshold");
        int lastPhase = 1, lastBroken = 0;
        for (int hp = 1300; hp >= 0; hp--) {
            int phase = DeadBogBossRules.phase(hp);
            int broken = DeadBogBossRules.brokenBranches(hp);
            int expected = hp > 780 ? 1 : hp > 325 ? 2 : 3;
            require(phase == expected && phase >= lastPhase, "phase at HP=" + hp);
            require(broken == (hp > 325 ? 0 : Math.min(5, 1 + (325 - hp) / 65)), "branch loss at HP=" + hp);
            require(broken >= lastBroken, "branch loss must be monotonic");
            lastPhase = phase;
            lastBroken = broken;
        }
        require(lastBroken == 5, "maximum branch loss");
        require(DeadBogBossRules.cooldown(1) > DeadBogBossRules.cooldown(2) && DeadBogBossRules.cooldown(2) > DeadBogBossRules.cooldown(3), "phase acceleration");
        Skill[][] rotations = {
            {Skill.SWEEP, Skill.ROOT_SLAM},
            {Skill.SWEEP, Skill.ROOT_GRASP, Skill.ROOT_SLAM, Skill.AWAKEN_GROVE},
            {Skill.HEART_SHOCK, Skill.ROOT_GRASP, Skill.SWEEP, Skill.ROOT_SLAM}
        };
        for (int phase = 1; phase <= rotations.length; phase++) {
            Skill[] expected = rotations[phase - 1];
            for (int cursor : new int[]{Integer.MIN_VALUE, -9, -1, 0, 1, 2, 3, 4, 17, Integer.MAX_VALUE}) {
                require(DeadBogBossRules.rotation(phase, cursor) == expected[Math.floorMod(cursor, expected.length)], "rotation phase=" + phase + " cursor=" + cursor);
            }
        }
        for (Skill skill : Skill.values()) {
            require(Skill.byId(skill.ordinal()) == skill, "skill ID round trip");
            if (skill != Skill.NONE) {
                require(skill.windup > 0 && skill.reach > 0 && skill.reach <= DeadBogBossRules.TARGET_RANGE, "skill timing/range " + skill);
                require(skill == Skill.AWAKEN_GROVE ? skill.damage == 0 : skill.damage > 0, "skill damage " + skill);
            }
        }
        require(Skill.byId(-1) == Skill.NONE && Skill.byId(Skill.values().length) == Skill.NONE, "invalid skill IDs");
        System.out.println("Dead Bog boss rules: PASS (1301 HP values, 30 rotation cases, skill IDs and timing)");
    }
}
