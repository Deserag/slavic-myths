package org.slavicmyths.sisters;

import org.slavicmyths.entity.boss.sisters.GluheyaBoss;
import org.slavicmyths.entity.boss.sisters.rules.GluheyaAttackRules;


import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("slavicmyths_marine_armor")
@PrefixGameTestTemplate(false)
public final class GluheyaGameTests {
    @GameTest(template="empty",timeoutTicks=80)
    public static void registrationAndPhaseTransition(GameTestHelper t){
        for(int x=1;x<=5;x++)for(int z=1;z<=5;z++)
            t.setBlock(new BlockPos(x,1,z),Blocks.STONE);
        var boss=SistersContent.GLUHEYA.get().create(t.getLevel());
        t.assertTrue(boss!=null,"Gluheya entity missing");
        boss.moveTo(t.absoluteVec(new Vec3(3,2,3)));
        t.getLevel().addFreshEntity(boss);
        t.assertTrue(SistersContent.GLUHEYA_EGG.get() instanceof SpawnEggItem,"Gluheya spawn egg missing");
        t.assertTrue(Math.abs(boss.getBbHeight()-3.75F)<.02F,"Gluheya hitbox changed");
        t.assertTrue(boss.getMaxHealth()==1400F&&!boss.secondPhase(),"Gluheya initial phase or health changed");
        boss.setHealth(701F);
        boss.tick();
        t.assertTrue(!boss.secondPhase()&&boss.action()!=GluheyaBoss.SHIFT,"Premature phase change");
        boss.setHealth(700F);
        boss.tick();
        t.assertTrue(boss.action()==GluheyaBoss.SHIFT,"Phase transition not started");
        boss.tick();
        t.assertTrue(boss.secondPhase(),"Second phase not enabled");
        t.assertTrue(Math.abs(boss.getAttributeValue(Attributes.ARMOR)-10D)<.01D,"Second phase armor changed");
        t.assertTrue(Math.abs(boss.getAttributeValue(Attributes.MOVEMENT_SPEED)-.37D)<.01D,"Second phase movement speed changed");
        boss.discard();
        t.succeed();
    }

    @GameTest(template="empty")
    public static void silenceRingOnlyWhenTargetWithinItsRange(GameTestHelper t){
        t.assertTrue(GluheyaAttackRules.phaseOneAttack(2,81D)==GluheyaBoss.SILENCE_RING,"Ring unavailable in range");
        t.assertTrue(GluheyaAttackRules.phaseOneAttack(2,121D)==GluheyaBoss.FAST_WAVE,"Ring chosen outside its range");
        t.assertTrue(GluheyaAttackRules.phaseOneAttack(1,121D)==GluheyaBoss.LONG_BELL,"Long bell selection changed");
        t.assertTrue(GluheyaAttackRules.phaseOneAttack(3,121D)==GluheyaBoss.BELL_STORM,"Bell storm selection changed");
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void retaliatesAgainstWolf(GameTestHelper t){
        for(int x=1;x<=5;x++)for(int z=1;z<=5;z++)
            t.setBlock(new BlockPos(x,1,z),Blocks.STONE);
        var boss=SistersContent.GLUHEYA.get().create(t.getLevel());
        var wolf=net.minecraft.world.entity.EntityType.WOLF.create(t.getLevel());
        t.assertTrue(boss!=null&&wolf!=null,"Missing test entities");
        boss.moveTo(t.absoluteVec(new Vec3(3,2,3)));
        wolf.moveTo(t.absoluteVec(new Vec3(4,2,3)));
        t.getLevel().addFreshEntity(boss);
        t.getLevel().addFreshEntity(wolf);
        wolf.setTarget(boss);
        t.assertTrue(boss.canPursue(wolf),"An attacking wolf must be a legal retaliation target");
        t.assertTrue(boss.hurt(boss.damageSources().mobAttack(wolf),10F),"Wolf damage blocked");
        t.assertTrue(org.slavicmyths.entity.boss.targeting.BossThreat.recordedAttacker(boss,wolf),"Wolf was not recorded as actual attacker");
        t.assertTrue(boss.getTarget()==wolf,"Boss did not retaliate against wolf");
        wolf.discard();boss.discard();t.succeed();
    }
}
