package org.slavicmyths.entity.boss.mor.ninemor;

import net.minecraft.world.entity.LivingEntity;

/** Three independent tail cooldowns; native synchronization stays on the boss. */
final class NineMorTails {
    private final NineMorSerpent boss;
    private final int[] tailCooldown={60,95,130};
    private final int[] tailSwingAge=new int[3];
    NineMorTails(NineMorSerpent boss){this.boss=boss;}
    int cooldown(int tail){return tailCooldown[tail];}
    void cooldown(int tail,int value){tailCooldown[tail]=value;}
    void tick(LivingEntity target) {
        int mask = 0;
        for (int i = 0; i < 3; i++) {
            if (tailCooldown[i] > 0) tailCooldown[i]--;
            if (tailSwingAge[i] > 0) {
                tailSwingAge[i]--;
                mask |= 1 << i;
            }
            if (target != null && tailCooldown[i] <= 0 && boss.distanceToSqr(target) < 75D) {
                tailCooldown[i] = org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.tailRest(i,bound->boss.getRandom().nextInt(bound));
                tailSwingAge[i] = org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.TAIL_SWING;
                if (target.hurt(boss.damageSources().mobAttack(boss), 7.0F))
                    target.knockback(.8D, boss.getX() - target.getX(), boss.getZ() - target.getZ());
                boss.sound("tail_sweep", .8F);
                mask |= 1 << i;
            }
        }
        boss.setTailMask(mask);
    }

}
