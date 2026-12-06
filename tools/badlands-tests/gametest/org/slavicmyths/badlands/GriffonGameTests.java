package org.slavicmyths.badlands;
import org.slavicmyths.entity.boss.badlands.GriffonVulture;
import org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules;
import org.slavicmyths.entity.boss.badlands.rules.GoldLizardRules;

import org.slavicmyths.entity.boss.badlands.GriffonBoss;


import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.entity.boss.shared.BossBarPalette;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class GriffonGameTests {
    private static GriffonBoss boss(GameTestHelper h){
        var b=ModEntities.GREAT_GRIFFON_VULTURE.get().create(h.getLevel());
        if(b==null)throw new IllegalStateException("Boss not registered");
        return b;
    }
    private static GriffonVulture bird(GameTestHelper h){
        var b=ModEntities.GRIFFON_VULTURE.get().create(h.getLevel());
        if(b==null)throw new IllegalStateException("Bird not registered");
        return b;
    }
    @GameTest(template="empty")
    public static void registeredStatsAndParts(GameTestHelper h){
        var b=boss(h);var v=bird(h);
        h.assertTrue(b.getMaxHealth()==1000&&v.getMaxHealth()==22,"incorrect HP");
        h.assertTrue(b.getAttributeValue(Attributes.ATTACK_DAMAGE)==24&&b.getAttributeValue(Attributes.ARMOR)==12,"incorrect boss stats");
        h.assertTrue(b.getParts().length==7&&b.isMultipartEntity(),"incorrect multipart layout");
        h.assertTrue(BossBarPalette.levelForId("great_griffon_vulture")==6,"wrong danger level");
        h.assertTrue(b.getTarget()==null&&v.getTarget()==null&&!b.inCombat(),"new birds must be neutral");
        h.assertTrue(ModEntities.GREAT_GRIFFON_VULTURE.get()!=null,"missing type");
        h.assertTrue(org.slavicmyths.registry.ModItems.GREAT_GRIFFON_VULTURE_SPAWN_EGG.get()!=null,"missing boss egg");
        b.discard();v.discard();h.succeed();
    }
    @GameTest(template="empty")
    public static void phasePersistsAcrossReload(GameTestHelper h){
        var b=boss(h);
        b.setHealth(499);
        var tag=new CompoundTag();b.addAdditionalSaveData(tag);
        var restored=boss(h);
        restored.setHealth(499);
        restored.readAdditionalSaveData(tag);
        h.assertTrue(restored.phase()==2,"phase not restored below threshold");
        h.assertTrue(!restored.airborne()&&restored.action()==GriffonBossRules.REST,"unsafe action on reload");
        b.discard();restored.discard();h.succeed();
    }
    @GameTest(template="empty")
    public static void flockOwnershipRoundTrip(GameTestHelper h){
        var b=boss(h);var v=bird(h);var other=boss(h);
        v.bindBoss(b);
        h.assertTrue(v.belongsTo(b.getUUID())&&!v.belongsTo(other.getUUID()),"wrong flock membership");
        var tag=new CompoundTag();v.addAdditionalSaveData(tag);
        var restored=bird(h);restored.readAdditionalSaveData(tag);
        h.assertTrue(restored.belongsTo(b.getUUID()),"lost saved flock ownership");
        restored.releaseBoss();
        h.assertTrue(!restored.belongsTo(b.getUUID())&&restored.getTarget()==null,"failed flock release");
        b.discard();other.discard();v.discard();restored.discard();h.succeed();
    }
    @GameTest(template="empty")
    public static void wingDamageIsSharedHealth(GameTestHelper h){
        var b=boss(h);
        b.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));
        b.setNoAi(true);b.setNoGravity(true);
        h.assertTrue(h.getLevel().addFreshEntity(b),"failed to add boss");
        float before=b.getHealth();
        h.assertTrue(b.getParts()[1].hurt(h.getLevel().damageSources().generic(),40),"wing damage rejected");
        h.assertTrue(b.getHealth()<before&&b.getHealth()>before-40,"wing damage not delegated or multiplier missing");
        h.assertTrue(b.getTarget()==null,"non-player damage provoked boss");
        b.discard();h.succeed();
    }
    @GameTest(template="empty")
    public static void goldLizardStatsAndReload(GameTestHelper h){
        var b=ModEntities.GOLD_LIZARD.get().create(h.getLevel());
        h.assertTrue(b!=null,"missing gold lizard");
        h.assertTrue(b.getMaxHealth()==1200&&b.getHealth()==1200,"incorrect health or vanilla cap");
        h.assertTrue(BossBarPalette.levelForId("gold_lizard")==6,"wrong danger level");
        h.assertTrue(org.slavicmyths.registry.ModItems.GOLD_LIZARD_SPAWN_EGG.get()!=null,"missing egg");
        b.setHealth(419);
        var tag=new CompoundTag();b.addAdditionalSaveData(tag);b.readAdditionalSaveData(tag);
        h.assertTrue(b.phase()==3&&b.action()==GoldLizardRules.IDLE&&!b.underground(),"unsafe phase restoration");
        b.discard();h.succeed();
    }
}
