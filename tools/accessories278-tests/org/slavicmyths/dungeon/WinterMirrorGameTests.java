package org.slavicmyths.dungeon;

import java.util.UUID;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.verify.Accessories278GameTests;
import org.slavicmyths.morozko.*;
import org.slavicmyths.karachun.*;
import org.slavicmyths.combat.WeaponProjectile;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class WinterMirrorGameTests {
    @GameTest(template="empty",timeoutTicks=200)
    public static void shadowCopiesFollowOwnerHits(GameTestHelper h){
        var w=h.getLevel();
        var p=Accessories278GameTests.player(h);
        var shadow=org.slavicmyths.entity.boss.nether.halls.ShadowDecoy.TYPE.get().create(w);
        var a=EntityType.PILLAGER.create(w);
        var b=EntityType.PILLAGER.create(w);
        p.moveTo(p.getX(),215,p.getZ());
        w.addNewPlayer(p);
        try {
            shadow.owner(p.getUUID());shadow.moveTo(p.position());shadow.setNoGravity(true);
            a.moveTo(p.position().add(1,0,0));b.moveTo(p.position().add(0,0,2));
            a.setNoAi(true);b.setNoAi(true);a.setNoGravity(true);b.setNoGravity(true);
            h.assertTrue(w.addFreshEntity(a)&&w.addFreshEntity(b)&&w.addFreshEntity(shadow),"shadow fixture");
            var ids=new net.minecraft.nbt.ListTag();
            ids.add(net.minecraft.nbt.NbtUtils.createUUID(shadow.getUUID()));
            var data=new net.minecraft.nbt.CompoundTag();data.put("Copies",ids);
            org.slavicmyths.rpg.PathData.data(p).put("ShadowFace",data);
            var arrow=new net.minecraft.world.entity.projectile.Arrow(EntityType.ARROW,w);
            arrow.setOwner(p);
            h.assertTrue(a.hurt(p.damageSources().playerAttack(p),2)&&b.hurt(p.damageSources().arrow(arrow,p),2),"owner hits");
            float first=a.getHealth(),last=b.getHealth();
            shadow.tick();
            h.assertTrue(b.getHealth()==last,"respect immunity");
            a.invulnerableTime=b.invulnerableTime=0;
            shadow.tick();
            h.assertTrue(a.getHealth()==first&&b.getHealth()<last,"shadow follows last arrow");
            last=b.getHealth();
            b.invulnerableTime=0;
            for(int i=0;i<25;i++)shadow.tick();
            h.assertTrue(b.getHealth()==last,"one response per hit");
        } finally {
            shadow.discard();a.discard();b.discard();
            w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void mirrorFollowsLastAttackAndRespectsImmunity(GameTestHelper h){
        var w=h.getLevel();
        var p=Accessories278GameTests.player(h);
        var copy=FrostContent.MIRROR_ENTITY.get().create(w);
        var a=EntityType.PILLAGER.create(w);
        var b=EntityType.PILLAGER.create(w);
        p.moveTo(p.getX(),210,p.getZ());
        w.addNewPlayer(p);
        try {
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
            p.tick();p.doTick();
            p.getPersistentData().putFloat("FrostAttackScale",1F);
            copy.configureClass(p,org.slavicmyths.rpg.classes.ClassState.currentCombatClass(p),200,1,1,1);
            copy.moveTo(p.position().add(1,0,0));copy.setNoGravity(true);
            a.moveTo(p.position().add(1,0,2));b.moveTo(p.position().add(3,0,0));
            a.setNoAi(true);b.setNoAi(true);a.setNoGravity(true);b.setNoGravity(true);
            h.assertTrue(w.addFreshEntity(a)&&w.addFreshEntity(b)&&w.addFreshEntity(copy),"mirror fixture");
            h.assertTrue(!copy.allowedTarget(p)&&!copy.allowedTarget(copy),"owner/self protection");
            copy.mirrorHit(a,1,false);copy.mirrorHit(b,2,false);copy.mirrorHit(a,1,false);
            float first=a.getHealth(),last=b.getHealth();
            b.invulnerableTime=19;
            for(int i=0;i<15;i++)copy.tick();
            h.assertTrue(a.getHealth()==first&&b.getHealth()==last&&copy.isAlive(),"no early hit or stale target");
            b.invulnerableTime=0;
            copy.tick();
            h.assertTrue(b.getHealth()<last&&a.getHealth()==first,"latest target hit after immunity");
            var blade=new WeaponProjectile(w,p,new ItemStack(Items.IRON_SWORD),false,true);
            blade.configureSummonedSabre(a.getUUID(),4);
            blade.setPos(p.getEyePosition());
            try {
                h.assertTrue(w.addFreshEntity(blade),"summoned blade");
                for(int i=0;i<12&&!blade.isRemoved();i++)blade.tick();
                h.assertTrue(a.getHealth()<first,"summoned blade reaches selected enemy");
            } finally {blade.discard();}
        } finally {
            copy.discard();a.discard();b.discard();
            w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void winterRespawnClearsStatus(GameTestHelper h){
        var p=Accessories278GameTests.player(h);
        FrostCold.data(p).putDouble("Value",70);
        NightStatus.add(p,UUID.randomUUID(),70,70,true);
        h.assertTrue(NightStatus.value(p,"Waning")>0,"waning fixture");
        var event=new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent(p,false);
        FrostEvents.respawn(event);NightEvents.respawn(event);
        h.assertTrue(!p.getPersistentData().contains(FrostCold.KEY)&&!p.getPersistentData().contains(NightStatus.KEY)
            &&NightStatus.visualFear(p)==0&&!NightStatus.night(p),"no residual cold, fear, waning or night");
        h.succeed();
    }
}
