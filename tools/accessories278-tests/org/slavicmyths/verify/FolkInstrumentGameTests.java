package org.slavicmyths.verify;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.music.FolkInstrumentItem;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class FolkInstrumentGameTests {
    private static final class TestConnection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class SoundListener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        int notes;
        SoundListener(net.minecraft.server.level.ServerPlayer p){super(p.getServer(),new TestConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){
            if(packet instanceof net.minecraft.network.protocol.game.ClientboundSoundPacket sound
                &&sound.getSound().value().getLocation().getPath().equals("folk_svirel"))notes++;
        }
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){send(packet);}
    }
    private static void tick(net.minecraft.server.level.ServerPlayer p){p.tick();p.doTick();}
    private static ItemStack instrument(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", "folk_"+name)));
    }
    @GameTest(template="empty", timeoutTicks=300) public static void allInstrumentTunesEmitAndStop(GameTestHelper h) {
        var p=Accessories278GameTests.player(h);p.setInvulnerable(true);
        var notes=new ArrayList<String>();
        Consumer<PlayLevelSoundEvent.AtPosition> listener=e->{
            if(e.getLevel()==h.getLevel()&&e.getSound()!=null&&e.getSound().value().getLocation().getPath().startsWith("folk_")) {
                h.assertTrue(e.getSource()==SoundSource.PLAYERS,"player sound category");
                h.assertTrue(e.getOriginalPitch()>=.5F&&e.getOriginalPitch()<=2F,"legal instrument pitch");
                h.assertTrue(e.getPosition().distanceTo(p.position().add(0,1,0))<.001,"performer spatial origin");
                notes.add(e.getSound().value().getLocation()+":"+e.getOriginalPitch());
            }
        };
        NeoForge.EVENT_BUS.addListener(listener);
        try {
            for(String name:List.of("gusli","balalaika","domra","gudok","svirel","buben")) {
                var stack=instrument(name);p.setItemInHand(InteractionHand.MAIN_HAND,stack);
                var signatures=new HashSet<String>();
                for(int tune=0;tune<3;tune++) {
                    h.assertTrue(FolkInstrumentItem.tune(stack)==tune,"selected tune "+name);
                    notes.clear();p.setShiftKeyDown(false);p.gameMode.useItem(p,h.getLevel(),stack,InteractionHand.MAIN_HAND);
                    h.assertTrue(p.isUsingItem(),"native use started "+name);
                    for(int i=0;i<320;i++)tick(p);
                    h.assertTrue(notes.size()>5,"actual emitted notes "+name+" tune "+tune);
                    h.assertTrue(notes.stream().allMatch(n->n.startsWith("slavicmyths:folk_"+name+":")),"correct sound identity "+name);
                    signatures.add(String.join("|",notes));
                    var target=EntityType.PIG.create(h.getLevel());
                    var attack=new AttackEntityEvent(p,target);NeoForge.EVENT_BUS.post(attack);
                    h.assertTrue(attack.isCanceled(),"attack blocked while performing");
                    p.stopUsingItem();int count=notes.size();for(int i=0;i<40;i++)tick(p);
                    h.assertTrue(notes.size()==count,"no notes after release "+name);
                    p.setShiftKeyDown(true);p.gameMode.useItem(p,h.getLevel(),stack,InteractionHand.MAIN_HAND);
                    h.assertTrue(!p.isUsingItem(),"cycling does not perform");
                    for(int i=0;i<7;i++)tick(p);
                }
                h.assertTrue(signatures.size()==3,"three distinct emitted phrases "+name);
                h.assertTrue(FolkInstrumentItem.tune(stack)==0,"tune wraps "+name);
                System.out.println("FOLK_RUNTIME instrument="+name+" tunes=3 nativeUse=true stop=true");
            }
            h.succeed();
        } finally {NeoForge.EVENT_BUS.unregister(listener);p.discard();}
    }
    @GameTest(template="empty") public static void instrumentHandsAndPassenger(GameTestHelper h) {
        var p=Accessories278GameTests.player(h);p.setInvulnerable(true);var stack=instrument("svirel");var item=(FolkInstrumentItem)stack.getItem();
        try {
            p.setItemInHand(InteractionHand.MAIN_HAND,stack);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.SHIELD));
            h.assertTrue(!item.use(h.getLevel(),p,InteractionHand.MAIN_HAND).getResult().consumesAction()&&!p.isUsingItem(),"occupied second hand rejects use");
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);item.use(h.getLevel(),p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.isUsingItem(),"free hands permit use");
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.STICK));tick(p);
            h.assertTrue(!p.isUsingItem(),"equipping offhand interrupts performance");
            p.setItemInHand(InteractionHand.OFF_HAND,stack);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            h.assertTrue(!item.use(h.getLevel(),p,InteractionHand.OFF_HAND).getResult().consumesAction(),"offhand instrument rejected");
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);p.setItemInHand(InteractionHand.MAIN_HAND,stack);
            var mount=EntityType.PIG.create(h.getLevel());p.startRiding(mount,true);
            h.assertTrue(p.isPassenger(),"passenger fixture");
            h.assertTrue(!item.use(h.getLevel(),p,InteractionHand.MAIN_HAND).getResult().consumesAction(),"riding rejects use");
            p.stopRiding();mount.discard();h.succeed();
        } finally {p.discard();}
    }
    @GameTest(template="empty") public static void instrumentTuneSaveRoundTrip(GameTestHelper h) {
        var p=Accessories278GameTests.player(h);p.setInvulnerable(true);
        try {
            var stack=instrument("gudok");p.setItemInHand(InteractionHand.MAIN_HAND,stack);p.setShiftKeyDown(true);
            ((FolkInstrumentItem)stack.getItem()).use(h.getLevel(),p,InteractionHand.MAIN_HAND);
            h.assertTrue(FolkInstrumentItem.tune(stack)==1,"tune changed");
            var saved=stack.save(h.getLevel().registryAccess());
            var restored=ItemStack.parse(h.getLevel().registryAccess(),saved).orElseThrow();
            h.assertTrue(restored.is(stack.getItem())&&FolkInstrumentItem.tune(restored)==1,"chosen tune survives item codec save/load");
            h.succeed();
        } finally {p.discard();}
    }
    @SuppressWarnings("unchecked")
    @GameTest(template="empty") public static void instrumentSpatialBroadcast(GameTestHelper h) throws Exception {
        var performer=Accessories278GameTests.player(h);performer.setInvulnerable(true);var near=Accessories278GameTests.player(h);var far=Accessories278GameTests.player(h);
        // Public getPlayers() is an immutable view. Register only these temporary
        // connection probes in the actual broadcast list and always remove them.
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("players");field.setAccessible(true);
        var players=(List<net.minecraft.server.level.ServerPlayer>)field.get(h.getLevel().getServer().getPlayerList());
        var own=new SoundListener(performer);var nearby=new SoundListener(near);var distant=new SoundListener(far);
        performer.connection=own;near.connection=nearby;far.connection=distant;
        near.moveTo(performer.position().add(3,0,0));far.moveTo(performer.position().add(512,0,0));
        players.addAll(List.of(performer,near,far));
        try {
            var stack=instrument("svirel");performer.setItemInHand(InteractionHand.MAIN_HAND,stack);
            performer.gameMode.useItem(performer,h.getLevel(),stack,InteractionHand.MAIN_HAND);
            for(int i=0;i<80;i++)tick(performer);
            h.assertTrue(own.notes>5&&nearby.notes==own.notes,"server delivers every note to performer and nearby listener");
            h.assertTrue(distant.notes==0,"spatial sound does not reach distant listener");
            performer.stopUsingItem();int count=own.notes;for(int i=0;i<40;i++)tick(performer);
            h.assertTrue(own.notes==count&&nearby.notes==count,"no queued loop after release");
            System.out.println("FOLK_BROADCAST performer="+own.notes+" nearby="+nearby.notes+" distant="+distant.notes);h.succeed();
        } finally {players.removeAll(List.of(performer,near,far));performer.discard();near.discard();far.discard();}
    }
}
