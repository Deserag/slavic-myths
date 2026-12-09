package org.slavicmyths.hellqa;

import org.slavicmyths.entity.boss.end.stargazer.*;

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
import org.slavicmyths.world.dimensions.end.ObservatoryProjectorBlock;

/** Exercises the real registered resident and server casts. Never packaged in the main mod. */
public final class StarNativeQA {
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
    public static void run(ServerLevel w,BlockPos origin,ObservatoryProjectorBlock.Tile tile){
        BlockPos center=StarEncounter.arenaCenter(origin);Vec3 home=Vec3.atBottomCenterOf(center);
        ServerPlayer p=new ServerPlayer(w.getServer(),w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"StargazerQA"),ClientInformation.createDefault());
        p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);
        p.moveTo(home.add(-3,0,0));p.setNoGravity(true);p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);p.setHealth(1000);
        w.addNewPlayer(p);
        Stargazer boss=null;
        try{
            for(int i=0;i<65;i++){p.tick();p.doTick();}
            var spawn=ObservatoryProjectorBlock.Tile.class.getDeclaredMethod("trySpawnResident",ServerLevel.class);
            spawn.setAccessible(true);spawn.invoke(tile,w);
            var residents=w.getEntitiesOfClass(Stargazer.class,new AABB(home,home).inflate(20));
            check(residents.size()==1,"natural resident count "+residents.size());
            boss=residents.getFirst();check(boss.arena().equals(center),"incorrect arena binding");
            spawn.invoke(tile,w);check(w.getEntitiesOfClass(Stargazer.class,new AABB(home,home).inflate(20)).size()==1,"duplicate resident");
            check(boss.getHealth()==3000&&boss.getMaxHealth()==3000,"uncapped 3000 HP");
            boss.aiStep();check(boss.getTarget()==null&&boss.phase()==1,"not neutral before provocation");
            var barField=Stargazer.class.getDeclaredField("bar");barField.setAccessible(true);
            var bossBar=(net.minecraft.server.level.ServerBossEvent)barField.get(boss);
            boss.startSeenByPlayer(p);
            check(bossBar.isVisible()&&bossBar.getPlayers().contains(p)&&bossBar.getProgress()==1F,"neutral bossbar not visible");
            check(boss.hurt(p.damageSources().playerAttack(p),10),"survival provocation rejected");
            boss.aiStep();check(boss.getTarget()==p,"provocation did not engage");
            boss.setHealth(3000*.65F);boss.aiStep();check(boss.phase()==2,"phase II");
            boss.setHealth(3000*.30F);boss.aiStep();check(boss.phase()==3,"phase III");
            // The test mod must not share a package with the production module.
            var controllerClass=Class.forName("org.slavicmyths.entity.boss.end.stargazer.StarCombat");
            var castClass=Class.forName(controllerClass.getName()+"$Cast");
            var constructor=controllerClass.getDeclaredConstructor(Stargazer.class);constructor.setAccessible(true);
            var begin=controllerClass.getDeclaredMethod("begin",StarSkill.class,net.minecraft.world.entity.player.Player.class);begin.setAccessible(true);
            var advance=controllerClass.getDeclaredMethod("advanceCast",ServerLevel.class,castClass);advance.setAccessible(true);
            var publish=Stargazer.class.getDeclaredMethod("publish",StarSkill.class,int.class);publish.setAccessible(true);
            int casts=0,damaging=0;
            Vec3 from=home.add(-7,0,0),target=home.add(-3,0,0);
            for(var skill:StarSkill.values())if(skill!=StarSkill.NONE){
                boss.moveTo(from);boss.setDeltaMovement(Vec3.ZERO);
                p.removeAllEffects();p.setHealth(1000);p.setDeltaMovement(Vec3.ZERO);p.invulnerableTime=0;
                p.moveTo(skill==StarSkill.DASH?home.add(5,0,4):target);
                Vec3 before=p.position();
                var controller=constructor.newInstance(boss);var cast=begin.invoke(controller,skill,p);
                boolean visual=false,echo=false,satellite=false;
                for(int tick=0;tick<skill.duration;tick++){
                    // The rapid combo must work under real vanilla immunity without resetting the timer.
                    if(skill!=StarSkill.COMBO)p.invulnerableTime=0;
                    advance.invoke(controller,w,cast);
                    if(tick+1<skill.windup)check(p.getHealth()==1000,"damage before telegraph "+skill);
                    visual|=boss.meteors().length>0;echo|=boss.echoes().length>0;satellite|=boss.satellites().length>0;
                }
                check(boss.skill()==skill&&boss.skillTick()==skill.duration,"attack animation clock "+skill);
                float loss=1000-p.getHealth();if(loss>0)damaging++;
                if(skill==StarSkill.COMBO)check(loss>36,"rapid combo lost independent impacts: "+loss);
                if(skill==StarSkill.SLASH||skill==StarSkill.SKY_CUT||skill==StarSkill.RING_CUT||skill==StarSkill.METEORS||skill==StarSkill.GREAT_METEOR||skill==StarSkill.APOCALYPSE)
                    check(loss>0,"native hit missing "+skill);
                if(skill==StarSkill.GRAVITY)check(p.hasEffect(MobEffects.LEVITATION)&&p.hasEffect(MobEffects.SLOW_FALLING),"gravity/landing protection missing");
                if(skill==StarSkill.SHIFT)check(p.position().distanceToSqr(before)>1&&StarArena.safe(w,p,p.position(),center),"unsafe/missing teleport");
                if(skill==StarSkill.ECLIPSE)check(echo&&p.hasEffect(MobEffects.DARKNESS),"eclipse silhouettes or darkness missing");
                if(skill==StarSkill.METEORS||skill==StarSkill.GREAT_METEOR||skill==StarSkill.APOCALYPSE)check(visual,"meteor visual missing");
                if(skill==StarSkill.ORBITS)check(satellite,"satellite positions absent");
                publish.invoke(boss,StarSkill.NONE,0);check(boss.meteors().length==0&&boss.echoes().length==0&&boss.satellites().length==0,"cast visual cleanup");
                casts++;System.out.println("STARGAZER_QA_SKILL "+skill+" actualLoss="+loss+" meteor="+visual+" echo="+echo+" satellite="+satellite);
            }
            check(casts==16,"not all 16 skill paths exercised");
            p.setGameMode(GameType.SPECTATOR);boss.aiStep();check(boss.getTarget()==null&&boss.getHealth()==3000*.30F,"retreat changed health or target");
            boss.discard();spawn.invoke(tile,w);
            check(w.getEntitiesOfClass(Stargazer.class,new AABB(home,home).inflate(20)).isEmpty(),"resident respawned");
            System.out.println("STARGAZER_QA_PASS single resident, 3000 HP, neutral/provoked, 3 phases, all "+casts+" skills exercised, actual damage paths="+damaging+", control/visual cleanup and no respawn");
        }catch(ReflectiveOperationException ex){throw new GameTestAssertException("Stargazer fixture reflection: "+ex);}
        finally{if(boss!=null&&!boss.isRemoved())boss.discard();w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
}
