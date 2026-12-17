package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.posad.*;
import org.slavicmyths.posad.PosadPopulationPlan.Role;
import org.slavicmyths.registry.ModEntities;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class SettlementQA {
    private static final List<Role> ROLES=List.of(Role.CIVILIAN,Role.FARMER,Role.MUSHROOM_GROWER,Role.HERBALIST,Role.COOK,Role.STOREKEEPER);
    private static final class TestConnection extends net.minecraft.network.Connection{
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class TestListener extends net.minecraft.server.network.ServerGamePacketListenerImpl{
        TestListener(ServerPlayer p){super(p.getServer(),new TestConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener l){}
    }
    private static ServerPlayer player(GameTestHelper t,String name){
        var w=t.getLevel();var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
        p.connection=new TestListener(p);p.setGameMode(GameType.SURVIVAL);p.setPos(t.absoluteVec(new Vec3(3,3,3)));return p;
    }
    private static PosadResidentEntity npc(GameTestHelper t,Role role,UUID city){
        var m=PosadPopulationPlan.roster().stream().filter(x->x.role()==role).findFirst().orElseThrow();
        var pos=t.absolutePos(new BlockPos(3,3,3));var n=ModEntities.POSAD_RESIDENT.get().create(t.getLevel());
        n.configure(new PosadPopulationPlan.WorldMember(UUID.randomUUID(),m,pos.getX(),pos.getZ()),city,pos);
        n.setPos(Vec3.atCenterOf(pos));n.setNoAi(true);n.setNoGravity(true);return n;
    }
    private static MerchantMenu open(GameTestHelper t,PosadResidentEntity n,ServerPlayer p){
        n.interact(p,InteractionHand.MAIN_HAND);
        t.assertTrue(p.containerMenu instanceof MerchantMenu&&n.getTradingPlayer()==p,"Actual merchant menu did not open");
        return (MerchantMenu)p.containerMenu;
    }
    private static int offerIndex(PosadResidentEntity n,String output){
        for(int i=0;i<n.getOffers().size();i++)if(BuiltInRegistries.ITEM.getKey(n.getOffers().get(i).getResult().getItem()).toString().equals(output))return i;
        throw new AssertionError("Missing merchant output "+output);
    }
    private static void pay(MerchantMenu menu,int index,MerchantOffer offer){
        menu.setCarried(ItemStack.EMPTY);menu.setSelectionHint(index);
        menu.slots.get(0).set(offer.getCostA().copy());menu.slots.get(1).set(offer.getCostB().copy());
    }
    private static CompoundTag saved(PosadResidentEntity n){var tag=new CompoundTag();n.saveWithoutId(tag);return tag;}
    private static PosadResidentEntity copy(GameTestHelper t,CompoundTag tag){
        var n=ModEntities.POSAD_RESIDENT.get().create(t.getLevel());n.load(tag);n.setNoAi(true);n.setNoGravity(true);return n;
    }
    private static void economyTick(GameTestHelper t,PosadResidentEntity n){n.tickCount=1199;t.getLevel().tickNonPassenger(n);}
    @GameTest(template="empty")
    public static void rosterRotationAndSettlementIdentity(GameTestHelper t){
        String dim="minecraft:the_nether";int x=-543,y=64,z=391;var roster=PosadPopulationPlan.roster();
        t.assertTrue(roster.size()==17&&roster.stream().map(PosadPopulationPlan.Member::role).distinct().count()==12,"Population contract changed");
        var first=PosadPopulationPlan.at(dim,x,y,z,0);var city=PosadPopulationPlan.settlementId(dim,x,y,z);
        var distinct=new HashSet<UUID>();
        for(int turns=0;turns<4;turns++){
            var rows=PosadPopulationPlan.at(dim,x,y,z,turns);var coords=new HashSet<String>();
            for(int i=0;i<rows.size();i++){
                var row=rows.get(i);var old=first.get(i);int dx=old.worldX()-x,dz=old.worldZ()-z;
                for(int r=0;r<turns;r++){int next=112-dz;dz=dx;dx=next;}
                t.assertTrue(row.identity().equals(old.identity())&&row.identity().equals(PosadPopulationPlan.memberId(city,row.member().key())),"Rotation changed UUID");
                t.assertTrue(row.worldX()==x+dx&&row.worldZ()==z+dz&&coords.add(dx+":"+dz),"Rotation/coordinate collision");
                if(turns==0)distinct.add(row.identity());
            }
        }
        t.assertTrue(distinct.size()==17,"Duplicate resident UUID");
        for(var other:List.of(PosadPopulationPlan.at(dim,x+113,y,z,0),PosadPopulationPlan.at(dim,x,y+1,z,0),PosadPopulationPlan.at("minecraft:overworld",x,y,z,0)))
            t.assertTrue(other.stream().noneMatch(r->distinct.contains(r.identity())),"Cross-city/dimension identity collision");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void civilianProfessionHealthHomeAndIdentityRoundTrip(GameTestHelper t){
        var roles=new ArrayList<>(ROLES);roles.add(Role.POSADNIK);roles.add(Role.CRAFTER);roles.add(Role.BLACKSMITH);
        for(var role:roles){
            var city=UUID.randomUUID();var n=npc(t,role,city);var tag=saved(n);var r=copy(t,tag);
            try{
                t.assertTrue(r.role()==role&&r.city().equals(city)&&r.getUUID().equals(n.getUUID()),"Identity or profession lost "+role);
                t.assertTrue(r.getMaxHealth()==role.health()&&r.getHealth()==n.getHealth()&&!r.removeWhenFarAway(10000),"Health or persistence "+role);
                var after=saved(r);
                t.assertTrue(after.getLong("PosadHome")==tag.getLong("PosadHome")&&after.getString("PosadMember").equals(tag.getString("PosadMember")),"Home/member lost");
            }finally{n.discard();r.discard();}
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void civilianCatalogAllTiersAndNoDirectProfitCycle(GameTestHelper t){
        var registry=t.getLevel().registryAccess();var entries=new ArrayList<MerchantOffer>();int total=0;
        for(var role:ROLES){
            var previous=new HashSet<String>();
            for(int tier=1;tier<=5;tier++){
                var ids=new IdentityHashMap<MerchantOffer,String>();
                var offers=PosadTradeCatalog.create(role,tier,Map.of(),ids,registry);
                var current=new HashSet<>(ids.values());
                t.assertTrue(!offers.isEmpty()&&current.size()==offers.size()&&current.containsAll(previous),"Lost or duplicate offers "+role+" "+tier);
                for(var o:offers){
                    t.assertTrue(!o.getCostA().isEmpty()&&!o.getResult().isEmpty()&&o.getUses()==0&&o.getMaxUses()>0,"Invalid live trade");
                    t.assertTrue(o.getCostA().getCount()<=o.getCostA().getMaxStackSize()&&o.getResult().getCount()<=o.getResult().getMaxStackSize(),"Oversized trade stack");
                    if(PosadTradeCatalog.fixed(role))t.assertTrue(o.getXp()==0,"Fixed role has XP");
                }
                if(tier==5){total+=offers.size();entries.addAll(offers);}
                previous=current;
            }
        }
        for(var a:entries)for(var b:entries){
            if(!a.getCostB().isEmpty()||!b.getCostB().isEmpty())continue;
            if(a.getCostA().is(b.getResult().getItem())&&b.getCostA().is(a.getResult().getItem()))
                t.assertTrue((long)a.getResult().getCount()*b.getResult().getCount()<=(long)a.getCostA().getCount()*b.getCostA().getCount(),"Profitable direct trade cycle: "+a.getCostA()+" -> "+a.getResult()+" -> "+b.getResult());
        }
        t.assertTrue(total>=70,"Civilian offer coverage unexpectedly low "+total);
        System.out.println("SETTLEMENT_QA civilian offers="+total+" tier matrices="+(ROLES.size()*5)+" direct cycles checked");t.succeed();
    }
    @GameTest(template="empty")
    public static void paidTwoIngredientTradeRejectsMissingPayment(GameTestHelper t){
        var p=player(t,"PosadBarterQA");var n=npc(t,Role.COOK,UUID.randomUUID());var menu=open(t,n,p);
        try{
            int index=offerIndex(n,"slavicmyths:meat_stew"); // catalog has more than one offer; select exact two-cost barter
            for(int i=0;i<n.getOffers().size();i++){var o=n.getOffers().get(i);if(o.getResult().is(n.getOffers().get(index).getResult().getItem())&&!o.getCostB().isEmpty()){index=i;break;}}
            var offer=n.getOffers().get(index);t.assertTrue(!offer.getCostB().isEmpty(),"Two-cost stew barter absent");
            pay(menu,index,offer);menu.slots.get(1).set(ItemStack.EMPTY);
            var active=(MerchantContainer)menu.slots.get(0).container;
            t.assertTrue(!offer.satisfiedBy(menu.slots.get(0).getItem(),menu.slots.get(1).getItem()),"Selected two-cost offer accepts missing payment");
            if(!menu.slots.get(2).getItem().isEmpty())t.assertTrue(active.getActiveOffer()!=null&&active.getActiveOffer().satisfiedBy(active.getItem(0),active.getItem(1)),"Unpaid output");
            pay(menu,index,offer);var expected=offer.getResult().copy();menu.clicked(2,0,ClickType.PICKUP,p);
            t.assertTrue(ItemStack.isSameItemSameComponents(menu.getCarried(),expected)&&menu.getCarried().getCount()==expected.getCount(),"Wrong barter output");
            t.assertTrue(menu.slots.get(0).getItem().isEmpty()&&menu.slots.get(1).getItem().isEmpty()&&offer.getUses()==1,"Barter did not consume both inputs exactly once");
            menu.setCarried(ItemStack.EMPTY);menu.clicked(2,0,ClickType.PICKUP,p);
            t.assertTrue(menu.getCarried().isEmpty()&&offer.getUses()==1,"Repeated unpaid barter");
        }finally{p.closeContainer();n.discard();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void farmerStockExhaustionSurvivesTierUpgradeAndReload(GameTestHelper t){
        var p=player(t,"PosadStockQA");var n=npc(t,Role.FARMER,UUID.randomUUID());var menu=open(t,n,p);
        try{
            int initial=n.getOffers().size(),max=n.getOffers().getFirst().getMaxUses(),delivered=0;
            for(int i=0;i<max;i++){
                var offer=n.getOffers().getFirst();pay(menu,0,offer);menu.clicked(2,0,ClickType.PICKUP,p);
                t.assertTrue(menu.getCarried().is(offer.getResult().getItem())&&menu.getCarried().getCount()==offer.getResult().getCount()&&menu.slots.get(0).getItem().isEmpty(),"Paid stock purchase "+i);
                delivered+=menu.getCarried().getCount();
                t.assertTrue(n.getOffers().getFirst().getUses()==i+1,"Stock reset or lost at tier change "+i);
            }
            t.assertTrue(n.getVillagerXp()==max*2&&n.getOffers().size()>initial&&n.getOffers().getFirst().isOutOfStock(),"Tier/exhaustion mismatch");
            var exhausted=n.getOffers().getFirst();pay(menu,0,exhausted);
            var active=(MerchantContainer)menu.slots.get(0).container;
            t.assertTrue(active.getActiveOffer()!=exhausted||menu.slots.get(2).getItem().isEmpty(),"Exhausted stock still yields output");
            p.closeContainer();
            var restored=copy(t,saved(n));
            try{t.assertTrue(restored.getVillagerXp()==max*2&&restored.getOffers().getFirst().isOutOfStock()&&restored.getOffers().getFirst().getUses()==max,"Exhaustion or XP lost on reload");}
            finally{restored.discard();}
            System.out.println("SETTLEMENT_QA paid farmer purchases="+max+" delivered="+delivered+" xp="+n.getVillagerXp());
        }finally{if(p.containerMenu!=p.inventoryMenu)p.closeContainer();n.discard();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void restockLimitHomeDistanceAndNextDay(GameTestHelper t){
        var n=npc(t,Role.FARMER,UUID.randomUUID());var tag=saved(n);n.discard();
        long day=t.getLevel().getDayTime()/24000L;
        var stock=new ListTag();var row=new CompoundTag();row.putString("Offer","farmer_sale_1_1");row.putInt("Uses",10);stock.add(row);tag.put("PosadTradeStock",stock);
        tag.putLong("PosadTradeDay",day);tag.putInt("PosadTradeRestocks",2);
        var limit=copy(t,tag);
        try{economyTick(t,limit);t.assertTrue(limit.getOffers().getFirst().isOutOfStock()&&saved(limit).getInt("PosadTradeRestocks")==2,"Exceeded daily restock limit");}
        finally{limit.discard();}
        tag.putLong("PosadTradeDay",day-1);
        var next=copy(t,tag);
        try{
            Vec3 home=next.position();next.setPos(home.add(12,0,0));economyTick(t,next);
            t.assertTrue(next.getOffers().getFirst().isOutOfStock(),"Restocked far from home");
            next.setPos(home);economyTick(t,next);
            t.assertTrue(next.getOffers().getFirst().getUses()==0&&saved(next).getInt("PosadTradeRestocks")==1&&saved(next).getLong("PosadTradeDay")==day,"Next-day home restock failed");
        }finally{next.discard();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void grievanceIsolatedAndActiveMerchantSessionClosed(GameTestHelper t){
        var a=player(t,"PosadGuiltyQA");var b=player(t,"PosadInnocentQA");var city=UUID.randomUUID();var other=UUID.randomUUID();
        var records=PosadGrievances.get(t.getLevel());var n=npc(t,Role.FARMER,city);var separate=npc(t,Role.FARMER,other);
        try{
            open(t,n,a);n.interact(b,InteractionHand.MAIN_HAND);
            t.assertTrue(n.getTradingPlayer()==a&&!(b.containerMenu instanceof MerchantMenu),"Second client stole session");
            records.attacked(city,a.getUUID());economyTick(t,n);
            t.assertTrue(n.getTradingPlayer()==null&&!(a.containerMenu instanceof MerchantMenu),"Hostility did not close active menu");
            t.assertTrue(records.hostile(city,a.getUUID())&&!records.hostile(city,b.getUUID())&&!records.hostile(other,a.getUUID()),"Grievance leaked to other player/city");
            n.interact(a,InteractionHand.MAIN_HAND);t.assertTrue(!(a.containerMenu instanceof MerchantMenu),"Hostile player reopened trade");
            open(t,n,b);b.closeContainer();open(t,separate,a);
            a.closeContainer();
            var tag=records.save(new CompoundTag(),t.getLevel().registryAccess());
            var cities=tag.getList("Cities",10);boolean found=false;
            for(var raw:cities){var c=(CompoundTag)raw;if(!c.getUUID("Id").equals(city))continue;for(var entry:c.getList("Aggressors",10)){var e=(CompoundTag)entry;if(e.getUUID("Player").equals(a.getUUID())&&e.getLong("Until")>System.currentTimeMillis())found=true;}}
            t.assertTrue(found,"Grievance deadline not encoded");
        }finally{if(a.containerMenu!=a.inventoryMenu)a.closeContainer();if(b.containerMenu!=b.inventoryMenu)b.closeContainer();n.discard();separate.discard();}
        t.succeed();
    }
    @GameTest(template="empty",batch="settlement_spawn")
    public static void buildingSpawnBlockedRetryAndNoReplacementAfterDeath(GameTestHelper t){
        var w=t.getLevel();var origin=t.absolutePos(new BlockPos(3,3,3));var target=origin.offset(6,0,7);
        String template="posadnik_terem_2_2_9";var city=PosadPopulationPlan.settlementId(w.dimension().location().toString(),origin.getX()-60,origin.getY(),origin.getZ()-78);
        var id=PosadPopulationPlan.memberId(city,"posadnik");var records=PosadGrievances.get(w);
        t.assertTrue(!records.spawned(city,"posadnik"),"Reused city fixture");
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
            var floor=target.offset(x,0,z);w.getChunk(floor);w.setBlock(floor,Blocks.MAGMA_BLOCK.defaultBlockState(),2);
            for(int y=1;y<=5;y++)w.setBlock(floor.above(y),Blocks.AIR.defaultBlockState(),2);
        }
        var blocked=PosadResidentSpawner.populateBuilding(w,template,origin,7,8);
        t.assertTrue(blocked.added()==0&&blocked.blocked()==1&&!records.spawned(city,"posadnik"),"Unsafe floor spawned or permanently reserved resident");
        w.setBlock(target,Blocks.STONE.defaultBlockState(),3);
        var retry=PosadResidentSpawner.populateBuilding(w,template,origin,7,8);
        t.assertTrue(retry.added()==1&&retry.blocked()==0&&records.spawned(city,"posadnik"),"Safe retry did not populate");
        var resident=w.getEntity(id);
        t.assertTrue(resident instanceof PosadResidentEntity&&((PosadResidentEntity)resident).city().equals(city),"Inserted identity/city mismatch");
        try{
            var again=PosadResidentSpawner.populateBuilding(w,template,origin,7,8);
            t.assertTrue(again.existing()==1&&again.added()==0,"Existing resident duplicated");
            resident.discard();
            var after=PosadResidentSpawner.populateBuilding(w,template,origin,7,8);
            t.assertTrue(after.existing()==1&&after.added()==0&&w.getEntity(id)==null,"Removed resident respawned into one-time slot");
        }finally{resident.discard();}
        t.succeed();
    }
}
