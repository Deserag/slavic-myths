package org.slavicmyths.verify;

import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.rpg.classes.*;

@GameTestHolder("slavicmyths_classes") @PrefixGameTestTemplate(false)
public final class UnifiedClassGameTests {
    private static final class Connection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        Connection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class Listener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        Listener(ServerPlayer p){super(p.getServer(),new Connection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
    }
    private static ServerPlayer player(GameTestHelper h,String base){
        var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"ClassFixture"),ClientInformation.createDefault());p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(3,2,3)));h.assertTrue(ClassState.choose(p,base),"choose "+base);return p;
    }
    @GameTest(template="empty") public static void allClassPaths(GameTestHelper h){
        for(String base:ClassDefinitions.SELECTABLE_BASES){
            var p=player(h,base);var d=ClassState.data(p);var root=ClassCatalog.current(d);var next=ClassCatalog.next(d).getFirst();
            String active=root.skills().get(1),passive=root.skills().get(3);
            String other=base.equals("mage")?"druzhinnik":"mage";
            String foreign=ClassCatalog.nodes(other).getFirst().skills().getFirst();
            h.assertTrue(d.getString("Active0").isEmpty()&&ClassState.rank(p,active)==0,"Fresh character got free skill");
            h.assertTrue(!ClassState.advance(p,next.id())&&!ClassState.learn(p,next.skills().getFirst()),"Survival early upgrade");
            h.assertTrue(!ClassState.equip(p,active,0)&&!ClassState.learn(p,foreign),"Unlearned/foreign skill accepted");
            d.putInt("Points",1);h.assertTrue(ClassState.learn(p,active)&&d.getInt("Points")==0,"Survival skill cost");
            h.assertTrue(!ClassState.learn(p,passive)&&!ClassState.learn(p,active),"No points or duplicate learning");
            h.assertTrue(ClassState.equip(p,active,0)&&!ClassState.equip(p,active,3),"Active slot typing");
            p.setGameMode(GameType.CREATIVE);
            h.assertTrue(ClassState.learn(p,passive)&&ClassState.equip(p,passive,3)&&d.getInt("Points")==0,"Creative learning and passive slot");
            h.assertTrue(ClassState.equip(p,passive,4)&&d.getString("Passive").isEmpty()&&d.getString("Passive2").equals(passive)&&ClassState.equip(p,passive,3)&&d.getString("Passive2").isEmpty(),"Moving passive between slots");
            h.assertTrue(!ClassState.learn(p,foreign)&&!ClassState.equip(p,foreign,1)&&!ClassState.learn(p,next.skills().getFirst()),"Preview grants foreign/unreached ability");
            for(var n:ClassCatalog.nodes(base)){
                var before=ClassCatalog.current(d);if(!before.id().equals(n.id()))h.assertTrue(ClassState.advance(p,n.id()),"Creative choose "+n.id());
                h.assertTrue(ClassCatalog.current(d).id().equals(n.id())&&d.getInt("Level")>=n.level(),"Current level/class "+n.id());
                h.assertTrue(d.getString("Active0").equals(active)&&d.getString("Passive").equals(passive)&&ClassState.rank(p,active)==1&&ClassState.passive(p,passive)==1,"Promotion replaced equipped ancestor");
                if(n.stage()>1)h.assertTrue(ClassState.rank(p,n.skills().getFirst())==0,"Promotion auto-learned");
                h.assertTrue(!ClassRuntime.activate(p,2)&&!ClassState.equip(p,active,2),"Extra slot accepted");
            }
            h.assertTrue(ClassState.advance(p,root.id()),"Creative return root");
            h.assertTrue(ClassState.advance(p,next.id()),"Choose next class");
            String nextSkill=next.skills().getFirst();h.assertTrue(ClassState.learn(p,nextSkill)&&ClassState.equip(p,nextSkill,1),"Learn and equip next ability");
            h.assertTrue(ClassState.advance(p,root.id())&&d.getString("Active1").isEmpty()&&d.getCompound("Ranks").getInt(nextSkill)==1,"Out-of-lineage slot must clear but retain learning");
            h.assertTrue(ClassState.advance(p,next.id())&&ClassState.rank(p,nextSkill)==1,"Return restores skill access");
            h.assertTrue(ClassState.equip(p,nextSkill,1),"Reequip known ability");
            String old=ClassCatalog.current(d).id();d.putLong("Xp",23);d.putInt("Points",7);
            h.assertTrue(ClassState.choose(p,other),"Creative switch path");h.assertTrue(ClassState.choose(p,base),"Creative return path");
            h.assertTrue(ClassCatalog.current(d).id().equals(old)&&d.getLong("Xp")==23&&d.getInt("Points")==7&&d.getString("Active0").equals(active)&&d.getString("Active1").equals(nextSkill),"Path progress and skill slots lost");
            h.assertTrue(ClassState.equip(p,"",1)&&d.getString("Active1").isEmpty(),"Clear slot");
            p.setGameMode(GameType.SURVIVAL);
            h.assertTrue(!ClassState.choose(p,other),"Survival path change accepted");
            var leaf=ClassCatalog.nodes(base).stream().filter(n->n.stage()==5).findFirst().orElseThrow();h.assertTrue(!ClassState.advance(p,leaf.id()),"Survival skipped stages");
            if(base.equals("mage")){p.setGameMode(GameType.CREATIVE);String fire=root.skills().getFirst();h.assertTrue(ClassState.learn(p,fire)&&ClassState.equip(p,fire,0),"Select root fire after promotion");h.assertTrue(ClassRuntime.activate(p,0)&&ClassState.remaining(p,fire)>0,"Root spell execution after promotion");}
            else {h.assertTrue(ClassRuntime.activate(p,0),"Learned root active cannot cast after promotion");h.assertTrue(ClassState.remaining(p,active)>0,"Cooldown not recorded");}
        }
        h.succeed();
    }
}
