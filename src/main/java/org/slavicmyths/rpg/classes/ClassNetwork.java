package org.slavicmyths.rpg.classes;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.Event;

public final class ClassNetwork {
    /** Stable wire action values; these integers are part of the existing client/server protocol. */
    public static final int CHOOSE_BASE=0,LEARN=1,EQUIP=2,ADVANCE=3,ACTIVATE=4,HUD=5,OPEN_SCREEN=6,ULTIMATE=7;
    public record Intent(int action,String id,int slot) implements CustomPacketPayload {
        public static final Type<Intent> TYPE=new Type<>(ClassState.id("class_intent"));
        public static final StreamCodec<FriendlyByteBuf,Intent> CODEC=StreamCodec.of((b,p)->{b.writeVarInt(p.action);b.writeUtf(p.id,64);b.writeVarInt(p.slot);},b->new Intent(b.readVarInt(),b.readUtf(64),b.readVarInt()));
        public Type<Intent> type(){return TYPE;}
    }
    public record Open() implements CustomPacketPayload {
        public static final Type<Open> TYPE=new Type<>(ClassState.id("class_open"));
        public static final StreamCodec<FriendlyByteBuf,Open> CODEC=StreamCodec.of((b,p)->{},b->new Open());
        public Type<Open> type(){return TYPE;}
    }
    public static final class OpenEvent extends Event {}
    public static void register(RegisterPayloadHandlersEvent event){var r=event.registrar("classes-3");
        r.playToClient(Open.TYPE,Open.CODEC,(p,c)->NeoForge.EVENT_BUS.post(new OpenEvent()));
        r.playToServer(Intent.TYPE,Intent.CODEC,(i,c)->{if(c.player() instanceof ServerPlayer p)handle(p,i);});
    }
    public static boolean handle(ServerPlayer p,Intent i){
        if(!p.isAlive()||p.isSpectator()||i.id().length()>64||i.action()<CHOOSE_BASE||i.action()>ULTIMATE||i.action()==ACTIVATE&&(i.slot()<0||i.slot()>2))return false;
        if((i.action()==ACTIVATE||i.action()==ULTIMATE)&&p.hasEffect(org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsContent.SILENCE))return false;
        long now=ClassState.now(p);var temp=p.getPersistentData();String gate=i.action()==ACTIVATE?"ClassSkillRequest"+i.slot()+"Until":"ClassRequestUntil";if(temp.getLong(gate)>now)return false;temp.putLong(gate,now+2);
        return switch(i.action()){
            case CHOOSE_BASE -> ClassDefinitions.SELECTABLE_BASES.contains(i.id())&&ClassState.choose(p,i.id());
            case LEARN -> ClassState.learn(p,i.id());
            case EQUIP -> ClassState.equip(p,i.id(),i.slot());
            case ADVANCE -> ClassState.advance(p,i.id());
            case ACTIVATE -> {boolean success=ClassRuntime.activate(p,i.slot());if(!success)castFailure(p,i.slot());yield success;}
            case HUD -> {ClassState.data(p).putBoolean("Hud",i.slot()!=0);ClassState.sync(p);yield true;}
            case OPEN_SCREEN -> {open(p);yield true;}
            case ULTIMATE -> ClassUltimateRuntime.activate(p);
            default -> false;
        };
    }
    private static void castFailure(ServerPlayer p,int slot){
        var d=ClassState.data(p);
        String id=d.getString("Active"+slot);
        var skill=ClassDefinitions.SKILLS.get(id);
        if(skill==null||ClassState.rank(p,id)==0||ClassState.fixedSlots(d)&&slot>1){
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("classes.slavicmyths.cast_empty",slot+1),true);
            return;
        }
        var name=net.minecraft.network.chat.Component.translatable(skill.key());
        long left=ClassState.remaining(p,id);
        p.displayClientMessage(left>0
                ?net.minecraft.network.chat.Component.translatable("classes.slavicmyths.cast_cooldown",name,(left+19)/20)
                :net.minecraft.network.chat.Component.translatable("classes.slavicmyths.cast_conditions",name),true);
    }
    public static void open(ServerPlayer p){ClassState.sync(p);PacketDistributor.sendToPlayer(p,new Open());}
    public static void send(int action,String id,int slot){PacketDistributor.sendToServer(new Intent(action,id,slot));}
    private ClassNetwork(){}
}
