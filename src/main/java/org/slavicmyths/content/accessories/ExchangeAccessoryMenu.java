package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.ExchangeAccessories;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.entity.boss.story.bayun.BayunEntity;
import org.slavicmyths.yaga.*;
import org.slavicmyths.rewards.RewardLedger;
import org.slavicmyths.rpg.RpgMenu;

@EventBusSubscriber(modid="slavicmyths")
public final class ExchangeAccessoryMenu extends AbstractContainerMenu {
    public static final DeferredHolder<MenuType<?>,MenuType<ExchangeAccessoryMenu>> TYPE=RpgMenu.MENUS.register("accessory_exchange",()->IMenuTypeExtension.create((id,inv,b)->new ExchangeAccessoryMenu(id,inv,b.readVarInt(),b.readVarInt())));
    public static void register(){}
    public record Offer(String id,String gate,YagaServices.Need[] needs){
        public ItemStack output(){return new ItemStack(ExchangeAccessories.item(id));}
    }
    private static YagaServices.Need n(String id,int count){return new YagaServices.Need(id,count);}
    private static Offer offer(String id,String gate,YagaServices.Need...needs){return new Offer(id,gate,needs);}
    public static final List<List<Offer>> CATALOG=List.of(
        List.of(offer("spellcaster_headband","",n("eye_of_mor",1),n("soul",2)),offer("exhaustion_ring","",n("ashen_heart",1),n("soul",2)),offer("reflection_necklace","marinka",n("empowered_soul",2)),offer("second_wind_charm","mor_all",n("mor_dust",16),n("eye_of_mor",2),n("ashen_heart",2))),
        List.of(offer("lucky_ring","",n("nit_durnoy_doli",1),n("soul",2)),offer("dream_necklace","trust85",n("empowered_soul",4)),offer("catstep_belt","",n("uzel_podveya",1),n("soul",2)),offer("timeless_ring","marinka_kartaus",n("empowered_soul",2),n("perunite_dust",4),n("minecraft:diamond",2))),
        List.of(offer("longevity_necklace","",n("ovinnaya_zola",4)),offer("healer_charm","",n("soul",4),n("empowered_soul",2)),offer("pure_blood_headband","",n("mor_dust",8)),offer("vital_regen_ring","",n("silver_ingot",4),n("soul",2)),offer("vitality_belt","",n("empowered_soul",2),n("perunite",2),n("minecraft:gold_ingot",4))),
        List.of(offer("heavyweight_belt","tugarin",n("empowered_soul",2)),offer("weapon_master_ring","kalin",n("empowered_soul",2)),offer("guardian_headband","idol",n("empowered_soul",2)))
    );
    public final int npcId,vendor;
    private final Player owner;
    private final SimpleContainerData allowed=new SimpleContainerData(1);
    public ExchangeAccessoryMenu(int id,Inventory inv,int npcId,int vendor){super(TYPE.get(),id);this.owner=inv.player;this.npcId=npcId;this.vendor=vendor;addDataSlots(allowed);
        for(int r=0;r<3;r++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+r*9+col,85+col*18,148+r*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inv,col,85+col*18,206));
        update();
    }
    public List<Offer> offers(){return vendor>=0&&vendor<CATALOG.size()?CATALOG.get(vendor):List.of();}
    public boolean allowed(int index){return (allowed.get(0)&(1<<index))!=0;}
    private Entity npc(){return owner.level().getEntity(npcId);}
    private static int role(Villager v){String id=BuiltInRegistries.VILLAGER_PROFESSION.getKey(v.getVillagerData().getProfession()).toString();
        if(v.getVillagerData().getLevel()<3||v.isBaby())return -1;
        if(id.equals("minecraft:cleric"))return 2;
        return Set.of("minecraft:armorer","minecraft:weaponsmith","minecraft:toolsmith").contains(id)?3:-1;
    }
    public static void open(ServerPlayer p,Entity npc,int vendor){
        if(!valid(p,npc,vendor))return;
        p.openMenu(new SimpleMenuProvider((id,inv,pl)->new ExchangeAccessoryMenu(id,inv,npc.getId(),vendor),Component.translatable("exchange_accessories.title."+vendor)),b->{b.writeVarInt(npc.getId());b.writeVarInt(vendor);});
    }
    private static boolean valid(ServerPlayer p,Entity npc,int vendor){
        if(!ExchangeAccessories.eligible(p)||npc==null||!npc.isAlive()||p.level()!=npc.level()||p.distanceToSqr(npc)>64)return false;
        if(vendor==0&&npc instanceof BabaYaga y){var progress=YagaData.get(p.serverLevel()).progress(p.getUUID());return y.canonical()&&(y.isEggSummoned()||progress.intro>=2)&&!progress.blocked(p.level().getGameTime())&&progress.stage>=3;}
        if(vendor==1&&npc instanceof BayunEntity cat)return cat.canTalk(p)&&cat.trust(p)>=60;
        return npc instanceof Villager v&&role(v)==vendor&&vendor>=2;
    }
    public static boolean gate(ServerPlayer p,Offer offer,Entity npc){return switch(offer.gate()){
        case ""->true;
        case "marinka"->RewardLedger.count(p,1)>0;
        case "mor_all"->ExchangeAccessories.morVictories(p)==63;
        case "trust85"->npc instanceof BayunEntity cat&&cat.trust(p)>=85;
        case "marinka_kartaus"->RewardLedger.count(p,1)>0&&RewardLedger.count(p,3)>0;
        case "tugarin"->YagaServices.killed(p,"steppe_champion");
        case "kalin"->RewardLedger.count(p,4)>0;
        case "idol"->RewardLedger.count(p,0)>0;
        default->false;
    };}
    private void update(){if(owner instanceof ServerPlayer p){int mask=0;var offers=offers();for(int i=0;i<offers.size();i++)if(gate(p,offers.get(i),npc()))mask|=1<<i;allowed.set(0,mask);}}
    @Override public boolean stillValid(Player p){return p==owner&&(p.level().isClientSide||p instanceof ServerPlayer server&&valid(server,npc(),vendor));}
    @Override public void broadcastChanges(){update();super.broadcastChanges();}
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    private static net.minecraft.world.SimpleContainer payment(Player p,Offer offer){
        var copy=new net.minecraft.world.SimpleContainer(36);
        for(int i=0;i<36;i++)copy.setItem(i,p.getInventory().getItem(i).copy());
        if(!YagaServices.has(copy,offer.needs()))return null;
        YagaServices.consume(copy,offer.needs());
        return copy.addItem(offer.output()).isEmpty()?copy:null;
    }
    public static boolean canBuyMaterials(Player p,Offer offer){return payment(p,offer)!=null;}
    @Override public boolean clickMenuButton(Player p,int index){
        if(!(p instanceof ServerPlayer server)||!stillValid(p)||index<0||index>=offers().size())return false;
        var offer=offers().get(index);if(!gate(server,offer,npc()))return false;
        var copy=payment(p,offer);if(copy==null)return false;
        long time=p.level().getGameTime();var data=p.getPersistentData();if(data.getLong("ExchangeAccessoryBuyUntil")>time)return false;
        data.putLong("ExchangeAccessoryBuyUntil",time+8);for(int i=0;i<36;i++)p.getInventory().setItem(i,copy.getItem(i));p.getInventory().setChanged();broadcastChanges();return true;
    }
    /** Optional specialist exchange, leaving ordinary villager trading untouched. */
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p)||!p.isSecondaryUseActive()||!(e.getTarget() instanceof Villager v))return;
        int role=role(v);if(role<0||!valid(p,v,role))return;
        open(p,v,role);e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
    }
}
