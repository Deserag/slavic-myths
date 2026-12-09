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
            h.assertTrue(!ClassState.advance(p,next.id()),"Survival early upgrade");
            p.setGameMode(GameType.CREATIVE);
            for(var n:ClassCatalog.nodes(base)){
                var before=ClassCatalog.current(d);if(!before.id().equals(n.id()))h.assertTrue(ClassState.advance(p,n.id()),"Creative choose "+n.id());
                h.assertTrue(ClassCatalog.current(d).id().equals(n.id())&&d.getInt("Level")>=n.level(),"Current level/class "+n.id());
                for(String id:n.skills())h.assertTrue(ClassState.rank(p,id)==1,"Skill assigned "+id);
                h.assertTrue(!ClassRuntime.activate(p,2)&&!ClassState.equip(p,n.skills().getFirst(),0),"Extra slot accepted");
            }
            h.assertTrue(ClassState.advance(p,root.id()),"Creative return root");
            String old=ClassCatalog.current(d).id();d.putLong("Xp",23);d.putInt("Points",7);String other=base.equals("mage")?"druzhinnik":"mage";
            h.assertTrue(ClassState.choose(p,other),"Creative switch path");h.assertTrue(ClassState.choose(p,base),"Creative return path");
            h.assertTrue(ClassCatalog.current(d).id().equals(old)&&d.getLong("Xp")==23&&d.getInt("Points")==7,"Path progress lost");
            p.setGameMode(GameType.SURVIVAL);
            h.assertTrue(!ClassState.choose(p,other),"Survival path change accepted");
            var leaf=ClassCatalog.nodes(base).stream().filter(n->n.stage()==5).findFirst().orElseThrow();h.assertTrue(!ClassState.advance(p,leaf.id()),"Survival skipped stages");
            d.putInt("Level",next.level());h.assertTrue(ClassState.advance(p,next.id()),"Survival legitimate promotion");
        }
        h.succeed();
    }
}
