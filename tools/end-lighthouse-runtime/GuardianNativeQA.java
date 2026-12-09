package org.slavicmyths.hellqa;

import org.slavicmyths.entity.boss.end.lighthouse.*;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.PacketSendListener;
import net.minecraft.server.level.*;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.world.dimensions.end.LighthouseCoreBlock;

/** Physical boss fixture in the naturally generated lighthouse, never a production test hook. */
public final class GuardianNativeQA {
    private static void check(boolean yes,String what){if(!yes)throw new GameTestAssertException(what);}
    private static final class FixtureConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        FixtureConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class Listener extends ServerGamePacketListenerImpl {
        Listener(ServerPlayer p){super(p.getServer(),new FixtureConnection(),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> packet){}
        @Override public void send(Packet<?> packet,PacketSendListener listener){}
    }
    public static void run(ServerLevel w,BlockPos origin,LighthouseCoreBlock.Tile tile){
        Vec3 home=Vec3.atBottomCenterOf(origin.above());
        ServerPlayer p=new ServerPlayer(w.getServer(),w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"LighthouseQA"),ClientInformation.createDefault());
        p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);
        p.moveTo(home.add(3,0,0));p.setNoGravity(true);p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);p.setHealth(1000);
        w.addNewPlayer(p);
        LighthouseGuardian boss=null;
        try{
            for(int i=0;i<65;i++){p.tick();p.doTick();}
            var spawn=LighthouseCoreBlock.Tile.class.getDeclaredMethod("trySpawnGuardian",ServerLevel.class);
            spawn.setAccessible(true);spawn.invoke(tile,w);
            var guardians=w.getEntitiesOfClass(LighthouseGuardian.class,new AABB(home,home).inflate(20));
            check(guardians.size()==1,"natural guardian count "+guardians.size());
            boss=guardians.getFirst();check(boss.bound(),"natural guardian not bound");
            spawn.invoke(tile,w);
            check(w.getEntitiesOfClass(LighthouseGuardian.class,new AABB(home,home).inflate(20)).size()==1,"duplicate natural guardian");
            var saved=tile.saveWithoutMetadata(w.registryAccess());
            check(saved.getBoolean("GuardianSpawned")&&saved.getUUID("Guardian").equals(boss.getUUID()),"resident UUID not persisted");
            check(boss.getHealth()==2700&&boss.getMaxHealth()==2700&&boss.getAttributeValue(Attributes.MAX_HEALTH)==2700,"uncapped 2700 HP");
            var barField=LighthouseGuardian.class.getDeclaredField("bar");barField.setAccessible(true);
            var bar=(net.minecraft.server.level.ServerBossEvent)barField.get(boss);
            boss.startSeenByPlayer(p);check(bar.isVisible()&&bar.getPlayers().contains(p)&&bar.getProgress()==1F,"neutral bossbar visibility");
            check(org.slavicmyths.entity.boss.shared.BossBarPalette.levelForId("lighthouse_guardian")==8,"shared boss palette");
            check(tile.spawnGuardianForCommand(w),"manual spawn idempotent on existing resident");
            boss.aiStep();check(!boss.fighting()&&boss.getTarget()==null&&boss.phase()==1,"not neutral before provocation");
            check(boss.hurt(p.damageSources().playerAttack(p),10),"survival provocation rejected");
            boss.aiStep();check(boss.fighting()&&boss.getTarget()==p,"provocation did not engage");
            boss.setHealth(2700*.65F);boss.aiStep();check(boss.phase()==2&&boss.flying(),"phase II and levitation");
            boss.setHealth(2700*.30F);boss.aiStep();check(boss.phase()==3,"phase III");
            // Drive the real per-skill server controller against a stationary, high-health
            // survival fixture. Native hit/effect logic, not a second implementation.
            Class<?> type=Class.forName("org.slavicmyths.entity.boss.end.lighthouse.GuardianCombat");
            Class<?> castType=Class.forName(type.getName()+"$Cast");
            var constructor=type.getDeclaredConstructor(LighthouseGuardian.class);constructor.setAccessible(true);
            var begin=type.getDeclaredMethod("begin",GuardianSkill.class,net.minecraft.world.entity.player.Player.class);begin.setAccessible(true);
            var advance=type.getDeclaredMethod("advance",ServerLevel.class,castType,net.minecraft.world.entity.player.Player.class,boolean.class);advance.setAccessible(true);
            var publish=LighthouseGuardian.class.getDeclaredMethod("publish",boolean.class,GuardianSkill.class,int.class);publish.setAccessible(true);
            var death=LighthouseGuardian.class.getDeclaredMethod("tickDeath");death.setAccessible(true);
            int casts=0,damaging=0;
            boss.moveTo(home);boss.setDeltaMovement(Vec3.ZERO);
            for(var skill:GuardianSkill.values())if(skill!=GuardianSkill.NONE){
                p.removeAllEffects();p.setHealth(1000);p.setDeltaMovement(Vec3.ZERO);p.invulnerableTime=0;
                Vec3 target=home.add(skill==GuardianSkill.DARK_ORB?8:3,0,0);
                if(skill==GuardianSkill.BEACON_LIGHT||skill==GuardianSkill.BEACON_POLARITY){
                    double angle=(w.getGameTime()%1200)*Math.PI/600;
                    target=home.add(Math.cos(angle)*5,0,Math.sin(angle)*5);
                }
                p.moveTo(target);
                var controller=constructor.newInstance(boss);var cast=begin.invoke(controller,skill,p);
                if(skill==GuardianSkill.HALO_GRID)p.moveTo(target.add(-2,0,0));
                for(int tick=0;tick<skill.duration;tick++){
                    p.invulnerableTime=0;advance.invoke(controller,w,cast,p,skill.halo);
                    if(tick+1<skill.windup)check(p.getHealth()==1000,"damage before telegraph "+skill);
                }
                check(boss.skill(skill.halo)==skill&&boss.skillTick(skill.halo)==skill.duration,"attack animation clock "+skill);
                float loss=1000-p.getHealth();if(loss>0)damaging++;
                if(skill==GuardianSkill.DARK_VEIL)check(p.hasEffect(MobEffects.DARKNESS),"darkness field missing native effect");
                if(skill==GuardianSkill.LIGHT_RAY)check(loss>0&&p.hasEffect(MobEffects.BLINDNESS),"light ray damage/blindness");
                if(skill==GuardianSkill.STAFF_STRIKE||skill==GuardianSkill.DARK_RAY||skill==GuardianSkill.HALO_GUARD||skill==GuardianSkill.BEACON_LIGHT)
                    check(loss>0,"native hit missing "+skill);
                publish.invoke(boss,skill.halo,GuardianSkill.NONE,0);boss.opticalMode(0);casts++;
                System.out.println("GUARDIAN_QA_SKILL "+skill+" actualLoss="+loss+" darkness="+p.hasEffect(MobEffects.DARKNESS)+" blindness="+p.hasEffect(MobEffects.BLINDNESS));
            }
            check(casts==18,"not all 18 native cast paths exercised");
            p.setGameMode(GameType.SPECTATOR);boss.aiStep();
            check(!boss.fighting()&&boss.getHealth()==2700*.30F,"retreat changed boss health or active state");
            tile.opticalMode(2);boss.setHealth(0);boss.die(boss.damageSources().generic());
            check(tile.opticalMode()==0,"death did not restore light");
            boss.deathTime=0;for(int i=0;i<64;i++)death.invoke(boss);check(!boss.isRemoved(),"death animation removed too early");
            death.invoke(boss);check(boss.isRemoved(),"death did not finish");
            spawn.invoke(tile,w);check(w.getEntitiesOfClass(LighthouseGuardian.class,new AABB(home,home).inflate(20)).isEmpty(),"defeated resident respawned");
            System.out.println("GUARDIAN_QA_PASS natural single resident, 2700 HP, neutral/provoked, 3 phases, all "+casts+" skills exercised, actual damage paths="+damaging+", death/optics/no respawn");
        }catch(ReflectiveOperationException ex){throw new GameTestAssertException("Guardian fixture reflection: "+ex);}
        finally{if(boss!=null&&!boss.isRemoved())boss.discard();w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
}
