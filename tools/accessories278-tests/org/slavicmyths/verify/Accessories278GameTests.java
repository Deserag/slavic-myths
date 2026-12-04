package org.slavicmyths.verify;

import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.item.*;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.*;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class Accessories278GameTests {
    private static final class Connection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        Connection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class Listener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        Listener(ServerPlayer p){super(p.getServer(),new Connection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener listener){}
    }
    private static ServerPlayer player(GameTestHelper t){
        var p=new ServerPlayer(t.getLevel().getServer(),t.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"CharmProbe"),ClientInformation.createDefault());
        p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.moveTo(t.absoluteVec(new Vec3(3,20,3)));p.setNoGravity(true);
        for(int i=0;i<61;i++)p.tick();return p;
    }
    private static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
    private static void equip(ServerPlayer p,String slot,int index,ItemStack s){CuriosApi.getCuriosInventory(p).orElseThrow().setEquippedCurio(slot,index,s);p.tick();p.doTick();}
    private static float damage(ServerPlayer p,net.minecraft.world.damagesource.DamageSource source){p.setHealth(20);p.invulnerableTime=0;p.hurt(source,10);return 20-p.getHealth();}
    private static void near(GameTestHelper t,double actual,double expected,String label){t.assertTrue(Math.abs(actual-expected)<.002,label+" actual="+actual+" expected="+expected);}
    private static void legacyTalent(ServerPlayer p){var d=org.slavicmyths.rpg.PathData.data(p);d.remove("Class2");var skills=new net.minecraft.nbt.CompoundTag();skills.putInt("charm_power",1);d.put("Skills",skills);}

    @GameTest(template="empty") public static void cookRequiresActualExtraction(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("cook_charm")));
        p.getRandom().setSeed(555);
        var contents=new net.minecraft.world.SimpleContainer(3);
        contents.setItem(2,new ItemStack(Items.COOKED_BEEF,64));
        var slot=new net.minecraft.world.inventory.FurnaceResultSlot(p,contents,2,0,0);
        slot.onTake(p,contents.getItem(2).copy());
        t.assertTrue(p.getInventory().countItem(Items.COOKED_BEEF)==0,"no portions extracted: no bonus");
        p.getRandom().setSeed(555);
        var rng=net.minecraft.util.RandomSource.create(555);int expected=0;
        for(int i=0;i<64;i++)if(rng.nextFloat()<.15F)expected++;
        var taken=slot.remove(64);slot.onTake(p,taken);
        t.assertTrue(expected>0&&p.getInventory().countItem(Items.COOKED_BEEF)==expected,"one roll per extracted portion");
        slot.onTake(p,taken);
        t.assertTrue(p.getInventory().countItem(Items.COOKED_BEEF)==expected,"no repeated reward");
        t.succeed();
    }
    @GameTest(template="empty") public static void accessoryCreativeOrder(GameTestHelper t){
        var items=org.slavicmyths.registry.ModItemGroup.items(10);
        int rank=-1,active=-1,slot=-1;
        for(var item:items){
            String id=BuiltInRegistries.ITEM.getKey(item).getPath();
            int r=org.slavicmyths.registry.AccessoryPresentation.rank(item.components().getOrDefault(net.minecraft.core.component.DataComponents.RARITY,Rarity.COMMON));
            int a=org.slavicmyths.registry.AccessoryPresentation.isActive(id)?1:0;
            int s=org.slavicmyths.registry.AccessoryPresentation.slotOrder(id);
            t.assertTrue(r>rank||r==rank&&(a>active||a==active&&s>=slot),"accessory order "+id);
            rank=r;active=a;slot=s;
        }
        t.assertTrue(items.contains(item("badlands_copper_crown"))&&items.contains(item("gneteya_amulet")),"catalog entries");
        for(String id:List.of("tailwind_feather","viy_ring","ring_of_grey_pack","badlands_copper_crown","hunter_charm","obereg_ohotnika","amulet_two_winters"))t.assertTrue(org.slavicmyths.registry.AccessoryPresentation.isActive(id),"manual ability "+id);
        t.assertTrue(org.slavicmyths.registry.AccessoryPresentation.slotOrder("amber_charm")==2,"passive charm slot");
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulAccessoriesRegistry(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.accessories.PeacefulAccessories.SPECS;
        t.assertTrue(specs.size()==13,"all peaceful accessories");
        for(var spec:specs){
            var s=new ItemStack(org.slavicmyths.accessories.PeacefulAccessories.item(spec.id()));
            t.assertTrue(s.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),s),"slot "+spec.id());
            equip(p,spec.slot(),0,s);
            t.assertTrue(org.slavicmyths.accessories.PeacefulAccessories.wears(p,spec.id()),"wearing "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);
            t.assertTrue(!org.slavicmyths.accessories.PeacefulAccessories.wears(p,spec.id()),"removed "+spec.id());
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulMerchantAndRaidRewards(GameTestHelper t){
        var p=player(t);var v=EntityType.VILLAGER.create(t.getLevel());
        t.assertTrue(v!=null,"merchant");
        var offer=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20),new ItemStack(Items.BREAD),5,1,.05F);
        var sell=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.WHEAT,20),new ItemStack(Items.EMERALD),5,1,.05F);
        v.getOffers().clear();v.getOffers().add(offer);v.getOffers().add(sell);
        org.slavicmyths.accessories.PeacefulAccessories.raidVictory(p);
        org.slavicmyths.accessories.PeacefulAccessories.raidVictory(p);
        t.assertTrue(p.getInventory().countItem(item("defender_amulet"))==1,"one raid reward");
        equip(p,"charm",0,new ItemStack(item("merchant_charm")));
        v.setTradingPlayer(p);
        var menu=new net.minecraft.world.inventory.MerchantMenu(11,p.getInventory(),v);
        near(t,offer.getCostA().getCount(),18,"merchant ten percent");
        menu.removed(p);near(t,offer.getCostA().getCount(),20,"merchant reset");
        equip(p,"ring",0,new ItemStack(item("defender_amulet")));
        v.setTradingPlayer(p);menu=new net.minecraft.world.inventory.MerchantMenu(12,p.getInventory(),v);
        near(t,offer.getCostA().getCount(),15,"defender twenty five percent no stacking");
        near(t,sell.getCostA().getCount(),20,"sell offer untouched");
        menu.removed(p);near(t,offer.getCostA().getCount(),20,"defender reset");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"charm",0,ItemStack.EMPTY);
        near(t,org.slavicmyths.accessories.PeacefulAccessories.discount(p),0,"unequipped discount");
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulMilitiaRewardsAndMaterials(GameTestHelper t){
        var p=player(t);
        org.slavicmyths.accessories.MilitiaAccessories.questReward(p,"defend_settlement");
        t.assertTrue(p.getInventory().countItem(item("voivode_belt"))==0,"requires earlier reward");
        for(int i=0;i<2;i++)org.slavicmyths.accessories.MilitiaAccessories.questReward(p,"bandit_threat");
        for(int i=0;i<2;i++)org.slavicmyths.accessories.MilitiaAccessories.questReward(p,"defend_settlement");
        t.assertTrue(p.getInventory().countItem(item("loyal_companion_belt"))==1&&p.getInventory().countItem(item("voivode_belt"))==1,"one of each quest reward");
        t.assertTrue(org.slavicmyths.accessories.PeacefulAccessories.loot(new ItemStack(Items.BEEF)),"food");
        t.assertTrue(org.slavicmyths.accessories.PeacefulAccessories.loot(new ItemStack(item("black_hyena_fang"))),"repeatable trophy");
        t.assertTrue(!org.slavicmyths.accessories.PeacefulAccessories.loot(new ItemStack(Items.DIAMOND_SWORD)),"no weapon duplicate");
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyKurganRewards(GameTestHelper t){
        for(int tier=0;tier<3;tier++)for(int seed=0;seed<6;seed++){
            var plan=org.slavicmyths.kurgan.KurganPlan.create(tier,seed);
            var selected=org.slavicmyths.kurgan.EarlyKurganLoot.selected(plan);
            t.assertTrue(selected.size()==(tier==0?2:3)&&new HashSet<>(selected).size()==selected.size(),"distinct jewelry containers");
            int found=0;
            for(var room:plan.rooms)for(int i=0;i<org.slavicmyths.kurgan.KurganLayout.rewards(room);i++){
                String table=org.slavicmyths.kurgan.EarlyKurganLoot.table(plan,room,i);
                if(table.startsWith("early_accessories/")){found++;t.assertTrue(selected.contains(room.id*16+i),"selected marker");}
            }
            t.assertTrue(found==selected.size(),"all selected containers mapped");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyJewelryDamageAndHealing(GameTestHelper t){
        var p=player(t);var cow=EntityType.COW.create(t.getLevel());t.assertTrue(cow!=null,"cow");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        t.assertTrue(org.slavicmyths.accessories.EarlyAccessories.melee(p.damageSources().playerAttack(p),p),"melee sword");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
        t.assertTrue(!org.slavicmyths.accessories.EarlyAccessories.melee(p.damageSources().playerAttack(p),p),"bow excluded");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        float old=cow.getHealth();cow.hurt(p.damageSources().playerAttack(p),4);float base=old-cow.getHealth();
        cow.setHealth(old);cow.invulnerableTime=0;
        equip(p,"ring",0,new ItemStack(org.slavicmyths.accessories.EarlyAccessories.item("iron_ring")));
        cow.hurt(p.damageSources().playerAttack(p),4);near(t,old-cow.getHealth(),base+1,"iron ring actual damage");
        equip(p,"necklace",0,new ItemStack(org.slavicmyths.accessories.EarlyAccessories.item("amber_beads")));
        p.setHealth(10);p.heal(5);near(t,p.getHealth(),16,"amber heal");
        equip(p,"necklace",0,ItemStack.EMPTY);p.setHealth(10);p.heal(5);near(t,p.getHealth(),15,"heal unequip");
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyJewelryAttributes(GameTestHelper t){
        var p=player(t);var attr=net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
        double base=p.getAttributeValue(attr);var ring=org.slavicmyths.accessories.EarlyAccessories.item("copper_ring");
        equip(p,"ring",0,new ItemStack(ring));near(t,p.getAttributeValue(attr),base+2,"copper health");
        equip(p,"ring",1,new ItemStack(ring));near(t,p.getAttributeValue(attr),base+2,"duplicate does not stack");
        equip(p,"ring",1,new ItemStack(org.slavicmyths.accessories.EarlyAccessories.item("blood_sacrifice_ring")));near(t,p.getAttributeValue(attr),base-2,"blood penalty");
        equip(p,"head",0,new ItemStack(org.slavicmyths.accessories.EarlyAccessories.item("copper_headband")));near(t,p.getAttributeValue(attr),base,"head health");
        equip(p,"head",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);near(t,p.getAttributeValue(attr),base,"removed all effects");t.succeed();
    }
    @GameTest(template="empty") public static void allNativeSlotValidatorsAndCapacity(GameTestHelper t)throws Exception{
        var p=player(t);int count=0,physical=0;
        for(String slot:List.of("head","necklace","ring","belt","charm")){
            var handler=CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler(slot).orElseThrow();physical+=handler.getSlots();
            var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,ResourceLocation.fromNamespaceAndPath("curios",slot));
            for(var holder:BuiltInRegistries.ITEM.getTagOrEmpty(tag)){
                var s=new ItemStack(holder);var context=new SlotContext(slot,p,0,false,true);
                t.assertTrue(CuriosApi.isStackValid(context,s),"native slot validator rejected "+holder.getRegisteredName());
                t.assertTrue(CuriosApi.getCurio(s).orElseThrow().canEquip(context),"curio canEquip rejected "+holder.getRegisteredName());
                equip(p,slot,0,s);t.assertTrue(CuriosApi.getCuriosInventory(p).orElseThrow().findCurio(slot,0).orElseThrow().stack().is(holder),"equipped wrong item");
                equip(p,slot,0,ItemStack.EMPTY);count++;
            }
        }
        for(var id:List.of("tide_ring","abyss_necklace","storm_bracelet","tailwind_feather","tsar_pike_belt","zhelva_amulet","bauk_cloak")){
            var expected=List.of("ring","necklace","charm","belt","head").get(org.slavicmyths.registry.AccessoryPresentation.slotOrder(id));
            var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,ResourceLocation.fromNamespaceAndPath("curios",expected));
            var stack=new ItemStack(item(id));
            t.assertTrue(stack.is(tag)&&CuriosApi.isStackValid(new SlotContext(expected,p,0,false,true),stack),"restored slot "+id);
        }
        t.assertTrue(count>=92&&physical==6,"registry/capacity count="+count+" places="+physical);t.succeed();
    }
    @GameTest(template="empty") public static void amberActualDamageShieldDuplicateAndUnequip(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        float base=damage(p,p.damageSources().inFire());equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));
        near(t,damage(p,p.damageSources().inFire())/base,.85,"shield+amber protection");
        p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(ModItems.AMBER_CHARM.get()));near(t,damage(p,p.damageSources().inFire())/base,.85,"duplicate protection");
        equip(p,"charm",0,ItemStack.EMPTY);near(t,damage(p,p.damageSources().inFire())/base,.85,"old offhand");
        p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));near(t,damage(p,p.damageSources().inFire())/base,1,"unequip");
        equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));near(t,damage(p,p.damageSources().fall()),10,"wrong damage type");t.succeed();
    }
    @GameTest(template="empty") public static void perunAndTravelerActualDamage(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        float lightning=damage(p,p.damageSources().lightningBolt()),fall=damage(p,p.damageSources().fall());
        equip(p,"charm",0,new ItemStack(ModItems.PERUN_CHARM.get()));near(t,damage(p,p.damageSources().lightningBolt())/lightning,.7,"Perun");
        equip(p,"charm",0,new ItemStack(ModItems.TRAVELER_CHARM.get()));near(t,damage(p,p.damageSources().fall())/fall,.85,"traveler");
        near(t,damage(p,p.damageSources().lightningBolt())/lightning,1,"replace removes Perun");
        equip(p,"charm",0,ItemStack.EMPTY);near(t,damage(p,p.damageSources().fall())/fall,1,"remove traveler");t.succeed();
    }
    @GameTest(template="empty") public static void forestActualTaggedAttackerAndTwoPlayers(GameTestHelper t){
        var a=player(t);var b=player(t);var leshy=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("slavicmyths:leshy")).create(t.getLevel());
        var source=a.damageSources().mobAttack((LivingEntity)leshy);float base=damage(a,source);
        equip(a,"charm",0,new ItemStack(ModItems.FOREST_CHARM.get()));a.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        near(t,damage(a,source)/base,.85,"forest spirit");near(t,damage(b,source)/base,1,"other player");
        var cow=EntityType.COW.create(t.getLevel());near(t,damage(a,a.damageSources().mobAttack(cow))/base,1,"ordinary mob");
        equip(a,"charm",0,ItemStack.EMPTY);near(t,damage(a,source)/base,1,"forest unequip");t.succeed();
    }
    @GameTest(template="empty") public static void talentAndEquipmentRegression(GameTestHelper t){
        var p=player(t);
        equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));legacyTalent(p);near(t,damage(p,p.damageSources().inFire()),8,"legacy talent fire");
        equip(p,"charm",0,new ItemStack(ModItems.PERUN_CHARM.get()));legacyTalent(p);near(t,damage(p,p.damageSources().lightningBolt()),6.5,"legacy talent lightning");
        equip(p,"ring",0,new ItemStack(ModItems.PERUN_RING.get()));legacyTalent(p);near(t,damage(p,p.damageSources().lightningBolt()),6.5*.65,"existing ring combines once");
        equip(p,"ring",1,new ItemStack(ModItems.PERUN_RING.get()));legacyTalent(p);near(t,damage(p,p.damageSources().lightningBolt()),6.5*.65,"two identical rings no doubling");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);legacyTalent(p);near(t,damage(p,p.damageSources().lightningBolt()),6.5,"ring remove");t.succeed();
    }
    @GameTest(template="empty") public static void unequipAndDeathDoNotLeaveCharmModifier(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));p.kill();t.assertTrue(!p.isAlive(),"death");
        var fresh=player(t);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone(fresh,p,true));
        near(t,damage(fresh,fresh.damageSources().inFire()),10,"no leaked protection after clone");t.succeed();
    }
    @GameTest(template="empty") public static void inactiveSlotsAndSerializedInventory(GameTestHelper t){
        var p=player(t);var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
        equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));
        inv.setSlotActive("charm",0,false);near(t,damage(p,p.damageSources().inFire()),10,"inactive charm");
        inv.setSlotActive("charm",0,true);near(t,damage(p,p.damageSources().inFire()),8.5,"reactivate charm");
        equip(p,"ring",0,new ItemStack(ModItems.PERUN_RING.get()));
        inv.setSlotActive("ring",0,false);near(t,damage(p,p.damageSources().lightningBolt()),10,"inactive ring");
        inv.setSlotActive("ring",0,true);near(t,damage(p,p.damageSources().lightningBolt()),6.5,"reactivate ring");
        var saved=inv.saveInventory(false);equip(p,"charm",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);
        inv.loadInventory(saved);near(t,damage(p,p.damageSources().inFire()),8.5,"Curios NBT protection");
        near(t,damage(p,p.damageSources().lightningBolt()),6.5,"Curios NBT ring");
        for(String slot:List.of("head","necklace","belt","ring")){
            var context=new SlotContext(slot,p,0,false,true);var s=new ItemStack(ModItems.AMBER_CHARM.get());
            t.assertTrue(!CuriosApi.isStackValid(context,s),"passive charm accepted in "+slot);
        }
        t.assertTrue(!CuriosApi.isStackValid(new SlotContext("charm",p,0,false,true),new ItemStack(item("hunter_charm"))),"active hunter accepted as passive");t.succeed();
    }
    private static void actualAccessoryTrade(GameTestHelper t,ServerPlayer p,net.minecraft.world.item.trading.Merchant trader,int index,String id){
        trader.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(70,p.getInventory(),trader);menu.setSelectionHint(index);var offer=trader.getOffers().get(index);
        menu.getSlot(0).set(offer.getCostA().copy());
        t.assertTrue(menu.getSlot(2).getItem().is(item(id)),"actual sale result "+id);var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);
        t.assertTrue(menu.getSlot(0).getItem().isEmpty(),"sale consumes exact currency "+id);t.assertTrue(result.is(item(id))&&offer.isOutOfStock(),"one sale exhausts accessory stock "+id);menu.removed(p);
    }
    @GameTest(template="empty") public static void butcherActualSteppeTrophies(GameTestHelper t){
        var p=player(t);var rule=t.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT);boolean old=rule.get();rule.set(true,p.getServer());
        try{
            for(String id:List.of("black_hyena","hyena_bodyguard","steppe_pack_jackal")){
                var counts=new ArrayList<Map<Item,Integer>>();
                for(int pass=0;pass<2;pass++){
                    equip(p,"necklace",0,pass==0?ItemStack.EMPTY:new ItemStack(item("butcher_amulet")));
                    var mob=(LivingEntity)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)).create(t.getLevel());t.assertTrue(mob!=null,"native trophy creature "+id);mob.moveTo(p.position());
                    var data=mob.saveWithoutId(new net.minecraft.nbt.CompoundTag());String prefix=id.equals("steppe_pack_jackal")?"Jackal":"Hyena";data.putUUID(prefix+"Pack",new UUID(0,0));data.putInt(prefix+"Slot",0);mob.load(data);mob.getRandom().setSeed(555);t.getLevel().addFreshEntity(mob);mob.hurt(p.damageSources().playerAttack(p),100000);t.assertTrue(!mob.isAlive(),"native trophy death "+id);
                    var map=new HashMap<Item,Integer>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4))){map.merge(drop.getItem().getItem(),drop.getItem().getCount(),Integer::sum);drop.discard();}counts.add(map);mob.discard();
                }
                t.assertTrue(!counts.get(0).isEmpty(),"native repeatable trophy drop exists "+id);
                for(var entry:counts.get(0).entrySet()){int factor=org.slavicmyths.accessories.PeacefulAccessories.loot(new ItemStack(entry.getKey()))?2:1;near(t,counts.get(1).getOrDefault(entry.getKey(),0),entry.getValue()*factor,"actual final native trophy count "+id+" "+entry.getKey());}
                if(id.equals("black_hyena"))t.assertTrue(counts.get(0).getOrDefault(item("black_hyena_fang"),0)>0,"native fang comes from SteppeDrops");
            }
            equip(p,"necklace",0,new ItemStack(item("butcher_amulet")));rule.set(false,p.getServer());var cow=EntityType.COW.create(t.getLevel());cow.moveTo(p.position());t.getLevel().addFreshEntity(cow);cow.hurt(p.damageSources().playerAttack(p),10000);
            t.assertTrue(t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4)).isEmpty(),"doMobLoot false creates no accessory drops");t.succeed();
        }finally{rule.set(old,p.getServer());}
    }
    @GameTest(template="empty") public static void merchantActualPricesPaymentsAndSecondPlayer(GameTestHelper t){
        var p=player(t);var other=player(t);
        for(int percent:new int[]{10,25}){
            equip(p,"charm",0,new ItemStack(item("merchant_charm")));equip(p,"ring",0,percent==25?new ItemStack(item("defender_amulet")):ItemStack.EMPTY);
            for(int price=1;price<=64;price++){
                var v=EntityType.VILLAGER.create(t.getLevel());var offer=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,price),new ItemStack(Items.BREAD),1,1,.05F);var offers=new net.minecraft.world.item.trading.MerchantOffers();offers.add(offer);v.setOffers(offers);v.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(86,p.getInventory(),v);
                int expected=Math.max(1,price*(100-percent)/100);near(t,offer.getCostA().getCount(),expected,"native current price rounding "+price+" / "+percent);
                menu.getSlot(0).set(new ItemStack(Items.EMERALD,expected));t.assertTrue(menu.getSlot(2).getItem().is(Items.BREAD),"discounted actual sale accepts payment");var received=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,received);t.assertTrue(menu.getSlot(0).getItem().isEmpty()&&received.is(Items.BREAD),"native sale consumes exact discounted currency");menu.removed(p);offer.resetUses();
                v.setTradingPlayer(other);var next=new net.minecraft.world.inventory.MerchantMenu(87,other.getInventory(),v);near(t,offer.getCostA().getCount(),price,"discount does not leak to second native player");next.removed(other);
            }
        }
        var v=EntityType.VILLAGER.create(t.getLevel());var offers=new net.minecraft.world.item.trading.MerchantOffers();
        var two=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20),Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.DIAMOND,2)),new ItemStack(Items.BREAD),1,1,.05F);two.addToSpecialPriceDiff(-4);offers.add(two);
        var secondCurrency=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.WHEAT,20),Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20)),new ItemStack(Items.BREAD),1,1,.05F);offers.add(secondCurrency);v.setOffers(offers);v.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(88,p.getInventory(),v);
        near(t,two.getCostA().getCount(),12,"discount applies to current reputation-adjusted price");near(t,two.getCostB().getCount(),2,"second noncurrency input preserved");near(t,secondCurrency.getCostA().getCount(),20,"noncurrency first input preserved");near(t,secondCurrency.getCostB().getCount(),20,"second-input currency is outside current discount contract");
        menu.getSlot(0).set(new ItemStack(Items.EMERALD,12));menu.getSlot(1).set(new ItemStack(Items.DIAMOND,2));var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);t.assertTrue(result.is(Items.BREAD)&&menu.getSlot(0).getItem().isEmpty()&&menu.getSlot(1).getItem().isEmpty(),"native two-input trade consumes both exact costs");menu.removed(p);t.succeed();
    }
    @GameTest(template="empty") public static void wisdomActualOrbAndMending(GameTestHelper t){
        var p=player(t);equip(p,"ring",0,new ItemStack(item("wisdom_ring")));var tool=new ItemStack(Items.IRON_PICKAXE);
        tool.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING),1);tool.setDamageValue(10);p.setItemSlot(EquipmentSlot.MAINHAND,tool);
        p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),13).playerTouch(p);
        near(t,tool.getDamageValue(),0,"native Mending spends XP before wisdom bonus");near(t,p.totalExperience,10,"only eight remaining native orb XP receive twenty five percent");
        tool.setDamageValue(10);p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),5).playerTouch(p);near(t,tool.getDamageValue(),0,"fully spent orb repairs tool");near(t,p.totalExperience,10,"fully spent Mending orb gives no bonus XP");
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);p.getRandom().setSeed(555);int before=p.totalExperience;for(int i=0;i<4096;i++){p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),1).playerTouch(p);}
        t.assertTrue(Math.abs((p.totalExperience-before)/4096.0-1.25)<.03,"small native orbs retain expected wisdom bonus without recursion");t.succeed();
    }
    @GameTest(template="empty") public static void workerActualEnchantmentsAndEffects(GameTestHelper t){
        var p=player(t);var blocks=List.of(net.minecraft.world.level.block.Blocks.STONE,net.minecraft.world.level.block.Blocks.OAK_LOG,net.minecraft.world.level.block.Blocks.DIRT,net.minecraft.world.level.block.Blocks.HAY_BLOCK);
        var tools=new ArrayList<Item>(List.of(Items.IRON_PICKAXE,Items.IRON_AXE,Items.IRON_SHOVEL,Items.IRON_HOE,Items.WOODEN_PICKAXE,Items.STICK));
        for(var candidate:BuiltInRegistries.ITEM)if(BuiltInRegistries.ITEM.getKey(candidate).getNamespace().equals("slavicmyths")&&org.slavicmyths.accessories.PeacefulAccessories.workingTool(new ItemStack(candidate)))tools.add(candidate);
        var efficiency=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
        for(var type:tools)for(var block:blocks)for(int enchant:new int[]{0,1,5})for(int effect=0;effect<4;effect++){
            var tool=new ItemStack(type);if(enchant>0&&type!=Items.STICK)tool.enchant(efficiency,enchant);p.setItemSlot(EquipmentSlot.MAINHAND,tool);p.removeAllEffects();
            if(effect>0)p.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect==3?net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN:net.minecraft.world.effect.MobEffects.DIG_SPEED,200,effect==2?1:0));
            equip(p,"ring",0,ItemStack.EMPTY);p.setOnGround(true);double base=p.getDestroySpeed(block.defaultBlockState());
            equip(p,"ring",0,new ItemStack(item("worker_ring")));p.setOnGround(true);double factor=org.slavicmyths.accessories.PeacefulAccessories.workingTool(tool)&&tool.getDestroySpeed(block.defaultBlockState())>1?1.25:1;
            near(t,p.getDestroySpeed(block.defaultBlockState()),base*factor,"native tool enchant/effect mining "+type+" "+block+" "+enchant+" "+effect);
        }
        p.removeAllEffects();var pick=new ItemStack(Items.DIAMOND_PICKAXE);pick.enchant(efficiency,5);p.setItemSlot(EquipmentSlot.MAINHAND,pick);p.tick();p.doTick();p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SPEED,200,1));p.setOnGround(true);
        near(t,p.getDestroySpeed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()),59.5,"actual Efficiency V Haste II worker formula");
        equip(p,"ring",1,new ItemStack(org.slavicmyths.industry.IndustryAccessories.RING.get()));p.setOnGround(true);near(t,p.getDestroySpeed(net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState()),66.64,"actual prospector and worker multiply");
        org.slavicmyths.item.ItemState.runes(pick,4,List.of("mining_1","mining_2","mastery_iv"));p.setOnGround(true);near(t,p.getDestroySpeed(net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState()),89.964,"actual combined mining rune cap");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200) public static void defenderActualBanditRaidVictory(GameTestHelper t)throws Exception{
        var p=player(t);p.moveTo(p.position().add(300,0,300));t.getLevel().addNewPlayer(p);
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var raids=org.slavicmyths.military.BanditRaids.get(t.getLevel());var anchor=p.blockPosition();
        try{
            t.getLevel().setBlockAndUpdate(anchor,org.slavicmyths.military.Military.TABLE.get().defaultBlockState());
            var offers=org.slavicmyths.military.MilitaryQuests.available(p,anchor);
            var first=offers.stream().filter(q->q.getString("Id").equals("bandit_threat")).findFirst().orElseThrow();
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,first.getString("Key"),0),"accept prerequisite quest for native raid reward");
            for(int i=0;i<first.getInt("Amount");i++){var bandit=org.slavicmyths.registry.ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());bandit.moveTo(p.position());bandit.hurt(p.damageSources().playerAttack(p),10000);}
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,first.getString("Key"),2),"claim native prerequisite quest");
            var defend=offers.stream().filter(q->q.getString("Id").equals("defend_settlement")).findFirst().orElseThrow();
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),0),"accept native defend quest");
            t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),2),"defend cannot claim before victory");
            for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)t.getLevel().getChunk((anchor.getX()>>4)+x,(anchor.getZ()>>4)+z);
            t.assertTrue(raids.start(t.getLevel(),anchor,UUID.randomUUID(),true),"native bandit raid spawns full group");
            var raid=raids.inspect(anchor);var attackers=raid.getList("Attackers",10);t.assertTrue(attackers.size()>=3,"actual native raiders exist");
            near(t,p.getInventory().countItem(item("defender_amulet")),0,"starting raid does not grant victory reward");
            for(var tag:attackers){var mob=t.getLevel().getEntity(((net.minecraft.nbt.CompoundTag)tag).getUUID("Id"));t.assertTrue(mob instanceof org.slavicmyths.bandit.BanditEntity,"actual bandit entity");mob.setInvulnerable(false);((LivingEntity)mob).invulnerableTime=0;mob.hurt(p.damageSources().playerAttack(p),10000);t.assertTrue(!mob.isAlive(),"native raider killed");}
            t.assertTrue(raids.inspect(anchor).getString("EndReason").equals("VICTORY"),"native bandit raid finalizes victory");
            near(t,p.getInventory().countItem(item("defender_amulet")),1,"native bandit victory grants one defender");raids.tick(t.getLevel());near(t,p.getInventory().countItem(item("defender_amulet")),1,"repeated raid tick does not duplicate reward");
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),2),"native bandit victory completes defend quest");near(t,p.getInventory().countItem(item("voivode_belt")),1,"native second quest grants voivode after companion");t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),2),"second quest cannot claim twice");t.succeed();
        }finally{players.remove(p.getUUID());t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
    @GameTest(template="empty") public static void militiaActualQuestClaim(GameTestHelper t){
        var p=player(t);var table=p.blockPosition();t.getLevel().setBlockAndUpdate(table,org.slavicmyths.military.Military.TABLE.get().defaultBlockState());
        var menu=new org.slavicmyths.military.MilitaryMenu(85,p.getInventory(),table);p.containerMenu=menu;t.assertTrue(menu.stillValid(p),"native military menu valid");
        var offered=org.slavicmyths.military.MilitaryQuests.available(p,table);var quest=offered.stream().filter(q->q.getString("Id").equals("bandit_threat")).findFirst().orElseThrow();String key=quest.getString("Key");
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,table,key,0),"accept actual board offer");
        t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,table,key,2),"unfinished quest cannot claim belt");
        var snapshot=org.slavicmyths.military.MilitaryQuests.snapshot(p,table);t.assertTrue(snapshot.getList("Quests",10).stream().anyMatch(tag->((net.minecraft.nbt.CompoundTag)tag).getString("Key").equals(key)),"quest server preview exists");
        for(int i=0;i<quest.getInt("Amount");i++){var bandit=org.slavicmyths.registry.ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());bandit.moveTo(p.position());bandit.hurt(p.damageSources().playerAttack(p),10000);t.assertTrue(!bandit.isAlive(),"actual quest bandit killed");}
        var accepted=org.slavicmyths.military.MilitaryQuests.accepted(p,key);near(t,accepted.getInt("Progress"),quest.getInt("Amount"),"native kills credit accepted quest");
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,table,key,2),"native quest claim succeeds");
        near(t,p.getInventory().countItem(item("loyal_companion_belt")),1,"native claim grants companion belt");near(t,p.getInventory().countItem(item("ancient_coin")),8,"original coin reward preserved");near(t,p.getInventory().countItem(Items.ARROW),12,"original arrow reward preserved");
        t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,table,key,2),"repeat native claim rejected");near(t,p.getInventory().countItem(item("loyal_companion_belt")),1,"repeat claim no belt duplicate");p.containerMenu=p.inventoryMenu;t.succeed();
    }
    @GameTest(template="empty") public static void accessoryActualPlayerSaveReload(GameTestHelper t){
        var original=player(t);original.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE));equip(original,"ring",0,new ItemStack(item("weapon_master_ring")));equip(original,"belt",0,new ItemStack(item("builder_belt")));
        double health=original.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),reach=original.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE);
        t.assertTrue(health>4&&reach>4.5,"equipped native attributes before player save");
        var saved=original.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=player(t);restored.load(saved);
        for(int i=0;i<80;i++){restored.tick();restored.doTick();}
        t.assertTrue(!org.slavicmyths.item.FolkAccessoryItem.equipped(restored,item("weapon_master_ring")).isEmpty(),"native player save reload retains Curios ring");
        near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),health,"player reload does not stack attack speed modifier");near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),reach,"player reload does not stack reach modifier");
        equip(restored,"ring",0,ItemStack.EMPTY);equip(restored,"belt",0,ItemStack.EMPTY);
        near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),4,"unequip after reload clears attack speed modifier");near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),4.5,"unequip after reload clears reach modifier");
        var empty=restored.saveWithoutId(new net.minecraft.nbt.CompoundTag());var again=player(t);again.load(empty);for(int i=0;i<80;i++){again.tick();again.doTick();}
        near(t,again.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),4,"next native save load retains no attack speed bonus");near(t,again.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),4.5,"next native save load retains no reach bonus");t.succeed();
    }
    @GameTest(template="empty") public static void peacefulActualVillagerSalesAndRestock(GameTestHelper t){
        var p=player(t);var cases=Map.ofEntries(Map.entry("minecraft:librarian",List.of("wisdom_ring")),Map.entry("minecraft:toolsmith",List.of("worker_ring")),Map.entry("minecraft:armorer",List.of("craftsman_belt")),Map.entry("minecraft:cleric",List.of("alchemist_headband")),Map.entry("minecraft:mason",List.of("builder_belt")),Map.entry("minecraft:fisherman",List.of("fisher_necklace")),Map.entry("minecraft:shepherd",List.of("herder_necklace")),Map.entry("minecraft:butcher",List.of("butcher_amulet","cook_charm")),Map.entry("slavicmyths:herder",List.of("herder_necklace")),Map.entry("slavicmyths:cook",List.of("cook_charm")));
        // GameTest enables every feature flag; select standard survival features temporarily.
        var world=t.getLevel().getServer().getWorldData();var config=world.getDataConfiguration();
        world.setDataConfiguration(new net.minecraft.world.level.WorldDataConfiguration(config.dataPacks(),net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
        try {
        for(var entry:cases.entrySet()){
            var found=new HashSet<String>();
            for(int seed=0;seed<512&&!found.containsAll(entry.getValue());seed++){
                var v=EntityType.VILLAGER.create(t.getLevel());v.setVillagerData(v.getVillagerData().setProfession(BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse(entry.getKey()))).setLevel(3));v.getRandom().setSeed(seed*0x9E3779B97F4A7C15L);
                for(int index=0;index<v.getOffers().size();index++){
                    var offer=v.getOffers().get(index);String id=BuiltInRegistries.ITEM.getKey(offer.getResult().getItem()).getPath();
                    if(entry.getValue().contains(id)&&found.add(id)){actualAccessoryTrade(t,p,v,index,id);v.restock();t.assertTrue(!offer.isOutOfStock(),"native villager restock restores accessory stock "+id);}
                }
            }
            t.assertTrue(found.containsAll(entry.getValue()),"all approved sales reachable in native profession offers "+entry.getKey()+" pool="+java.util.Arrays.toString(net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse(entry.getKey()))).get(3))+" experimental="+t.getLevel().enabledFeatures().contains(net.minecraft.world.flag.FeatureFlags.TRADE_REBALANCE));
        }
        boolean found=false;for(int seed=0;seed<512&&!found;seed++){
            var v=EntityType.WANDERING_TRADER.create(t.getLevel());v.getRandom().setSeed(seed*0x9E3779B97F4A7C15L);for(int index=0;index<v.getOffers().size();index++)if(v.getOffers().get(index).getResult().is(item("merchant_charm"))){actualAccessoryTrade(t,p,v,index,"merchant_charm");found=true;break;}
        }
        t.assertTrue(found,"wandering trader actually sells merchant charm");
        }finally{world.setDataConfiguration(config);}t.succeed();
    }
    @GameTest(template="empty") public static void defenderNotGrantedByAdvancementAlone(GameTestHelper t){
        var p=player(t);var advancement=p.getServer().getAdvancements().get(ResourceLocation.parse("minecraft:adventure/hero_of_the_village"));
        for(var criterion:advancement.value().criteria().keySet())p.getAdvancements().award(advancement,criterion);
        near(t,p.getInventory().countItem(item("defender_amulet")),0,"advancement grant without actual raid victory must not award defender");t.succeed();
    }
    @GameTest(template="empty") public static void defenderActualRaidVictoryAfterPriorAdvancement(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);var advancement=p.getServer().getAdvancements().get(ResourceLocation.parse("minecraft:adventure/hero_of_the_village"));
        for(var criterion:advancement.value().criteria().keySet())p.getAdvancements().award(advancement,criterion);
        p.getInventory().clearContent();org.slavicmyths.military.MilitaryQuests.state(p).remove("DefenderAccessoryGranted");
        var center=p.blockPosition();var poi=t.getLevel().getPoiManager();var home=t.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE).getHolderOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME);
        poi.add(center,home);t.assertTrue(poi.take(h->h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),(h,pos)->pos.equals(center),center,1).isPresent(),"occupied native village point");
        t.assertTrue(t.getLevel().isVillage(center),"raid fixture is a native village");
        var saved=new net.minecraft.nbt.CompoundTag();saved.putInt("Id",12345);saved.putBoolean("Started",true);saved.putBoolean("Active",true);saved.putInt("GroupsSpawned",1);saved.putInt("NumGroups",1);saved.putInt("PostRaidTicks",40);saved.putInt("CX",center.getX());saved.putInt("CY",center.getY());saved.putInt("CZ",center.getZ());saved.putString("Status","ongoing");
        var raid=new net.minecraft.world.entity.raid.Raid(t.getLevel(),saved);var raider=EntityType.PILLAGER.create(t.getLevel());raid.joinRaid(1,raider,center.offset(3,0,0),false);raider.hurt(p.damageSources().playerAttack(p),1000);
        t.runAfterDelay(2,()->{
            try{raid.tick();t.assertTrue(raid.isVictory(),"native raid reaches victory after last raider death");near(t,p.getInventory().countItem(item("defender_amulet")),1,"actual victory rewards player with preexisting advancement");raid.tick();near(t,p.getInventory().countItem(item("defender_amulet")),1,"victory reward remains one time");t.succeed();}
            finally{raid.stop();poi.remove(center);t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void classActualWardAndUltimateRetry(GameTestHelper t){
        var p=player(t);var state=org.slavicmyths.rpg.classes.ClassState.data(p);state.putString("Base","vedun");state.putInt("Level",40);state.putString("Active0","ward");var ranks=new net.minecraft.nbt.CompoundTag();ranks.putInt("ward",1);state.put("Ranks",ranks);
        equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        t.assertTrue(org.slavicmyths.rpg.classes.ClassRuntime.activate(p,0),"native class ward activates");t.assertTrue(p.getAbsorptionAmount()>0,"actual ward protection applied");
        near(t,org.slavicmyths.rpg.classes.ClassState.remaining(p,"ward"),Math.ceil(org.slavicmyths.rpg.classes.ClassBalance.cooldown(state,"ward",1)*.75),"actual class ward cooldown shortened");
        state.putString("First","volhv");state.putString("Second","oberezhnik");state.putString("Third","khranitel_kruga");var trials=new net.minecraft.nbt.CompoundTag();trials.putBoolean("oberezhnikDone",true);state.put("Trials",trials);
        equip(p,"ring",0,new ItemStack(item("timeless_ring")));long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        try{
            p.getRandom().setSeed(seed);t.assertTrue(org.slavicmyths.rpg.classes.ClassUltimateRuntime.activate(p),"native ultimate activates");near(t,org.slavicmyths.rpg.classes.ClassState.remaining(p,"sacred_circle"),0,"ultimate grants one immediate retry");
            p.getRandom().setSeed(seed);t.assertTrue(org.slavicmyths.rpg.classes.ClassUltimateRuntime.activate(p),"native ultimate retry activates");near(t,org.slavicmyths.rpg.classes.ClassState.remaining(p,"sacred_circle"),1650,"ultimate retry restores shortened cooldown");
            t.assertTrue(!org.slavicmyths.rpg.classes.ClassUltimateRuntime.activate(p),"ultimate cannot infinitely reset itself");t.succeed();
        }finally{org.slavicmyths.rpg.classes.ClassUltimateRuntime.clear(p);}
    }
    @GameTest(template="empty") public static void winterActualStaffFormCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(item("ice_queen_spear_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        var handler=(org.slavicmyths.combat.WeaponInputHandler)held.getItem();handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK);
        t.assertTrue(org.slavicmyths.winter.WinterLegendItem.staffMode(held),"native queen weapon switches to staff form");
        near(t,org.slavicmyths.rpg.PathData.data(p).getLong("CD_winter_mode")-p.getServer().overworld().getGameTime(),10,"mode switch delay remains unchanged");
        handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK);
        near(t,org.slavicmyths.rpg.PathData.data(p).getLong("CD_winter_staff_0")-p.getServer().overworld().getGameTime(),9,"native winter staff shot uses spellcaster cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void winterActualPhysicalSkillCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(item("absolute_silence_sword"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));
        var handler=(org.slavicmyths.combat.WeaponInputHandler)held.getItem();handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK);
        t.assertTrue(!org.slavicmyths.rpg.PathData.data(p).contains("CD_winter_silence_0"),"ordinary melee does not create active skill cooldown");
        handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK);
        near(t,org.slavicmyths.rpg.PathData.data(p).getLong("CD_winter_silence_1")-p.getServer().overworld().getGameTime(),102,"native winter physical skill uses weapon master cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void timelessDoesNotResetScythePassive(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.karachun.NightContent.SCYTHE.get()));equip(p,"ring",0,new ItemStack(item("timeless_ring")));p.setHealth(5);
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;p.getRandom().setSeed(seed);
        var cow=EntityType.COW.create(t.getLevel());org.slavicmyths.karachun.NightCombat.damage(p,cow,p.getMainHandItem(),1);
        near(t,org.slavicmyths.karachun.NightLedger.get(p.serverLevel()).player(p.getUUID()).getLong("LifeReady")-org.slavicmyths.karachun.NightCombat.now(p),org.slavicmyths.karachun.NightConfig.ticks("lifeCooldown"),"passive life steal cooldown unchanged by timeless");
        t.assertTrue(!org.slavicmyths.rpg.PathData.data(p).contains("ExchangeAccessoryRetry_night_scythe_LifeReady"),"passive does not consume retry chance");t.succeed();
    }
    @GameTest(template="empty") public static void timelessDoesNotResetCrownAccessory(GameTestHelper t){
        var p=player(t);equip(p,"head",0,new ItemStack(item("ice_crown")));equip(p,"ring",0,new ItemStack(item("timeless_ring")));
        var floor=p.blockPosition().below();for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;p.getRandom().setSeed(seed);
        t.assertTrue(org.slavicmyths.morozko.FrostSkills.crown(p),"native crown ability succeeds");
        near(t,org.slavicmyths.morozko.FrostSkills.data(p).getLong("CrownReady")-org.slavicmyths.morozko.FrostSkills.now(p),org.slavicmyths.morozko.FrostRules.MIRROR_CD,"crown accessory cooldown is not a weapon skill cooldown");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100) public static void commanderActualVelesGuardian(GameTestHelper t)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var held=new ItemStack(item("veles_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);var floor=p.blockPosition().below();for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        t.assertTrue(held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"native Veles guardian summoned without cooldown accessories");
        near(t,p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getLong("SlavicGuardianReady")-org.slavicmyths.artifact.ArtifactEvents.now(t.getLevel()),2400,"Veles baseline cooldown unchanged without accessory");
        net.minecraft.world.entity.Mob[] guardian=new net.minecraft.world.entity.Mob[1];double[] base=new double[1];
        t.runAfterDelay(2,()->{
            var group=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(16),e->e.getPersistentData().hasUUID("SlavicGuardianOwner")&&p.getUUID().equals(e.getPersistentData().getUUID("SlavicGuardianOwner")));
            t.assertTrue(group.size()==1,"one real Veles guardian");guardian[0]=group.get(0);guardian[0].setNoAi(true);base[0]=guardian[0].getMaxHealth();guardian[0].setHealth((float)(base[0]*.5));equip(p,"belt",0,new ItemStack(item("commander_belt")));
        });
        t.runAfterDelay(24,()->{
            try{near(t,guardian[0].getMaxHealth(),base[0]*1.3,"commander recognizes actual Veles guardian owner");near(t,guardian[0].getHealth(),base[0]*.65,"actual guardian health fraction preserved");t.succeed();}
            finally{players.remove(p.getUUID());if(guardian[0]!=null)guardian[0].discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void stormActualStaffCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(item("storm_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        t.assertTrue(held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"actual storm pulse cast");
        for(int i=0;i<24;i++)p.getCooldowns().tick();t.assertTrue(!p.getCooldowns().isOnCooldown(held.getItem()),"spellcaster reduces native storm pulse cooldown to twenty four ticks");t.succeed();
    }
    @GameTest(template="empty") public static void znakharActualChargedHealingCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(org.slavicmyths.znakharstvo.ZnakharContent.item("staff_heal"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));p.setHealth(5);
        t.assertTrue(!held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"empty healing staff cannot cast");
        p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(org.slavicmyths.znakharstvo.ZnakharContent.item("charge_heal"),3));held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        t.assertTrue(p.getOffhandItem().isEmpty(),"native charging consumes refills");held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);near(t,p.getHealth(),11,"actual charged staff heals six HP");
        near(t,held.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getInt("SlavicZnakharCharges"),2,"successful healing consumes exactly one charge");
        for(int i=0;i<75;i++)p.getCooldowns().tick();t.assertTrue(!p.getCooldowns().isOnCooldown(held.getItem()),"spellcaster reduces successful healing cooldown to seventy five ticks");t.succeed();
    }
    @GameTest(template="empty") public static void velesActualSuccessfulSummonCooldown(GameTestHelper t)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var held=new ItemStack(item("veles_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        var floor=p.blockPosition().below();for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        try{
            t.assertTrue(held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"actual Veles summon succeeds");
            near(t,p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getLong("SlavicGuardianReady")-org.slavicmyths.artifact.ArtifactEvents.now(t.getLevel()),1800,"spellcaster reduces successful guardian summon cooldown");t.succeed();
        }finally{players.remove(p.getUUID());for(var mob:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(16),e->e.getPersistentData().hasUUID("SlavicGuardianOwner")&&p.getUUID().equals(e.getPersistentData().getUUID("SlavicGuardianOwner"))))mob.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
    @GameTest(template="empty") public static void marineActualStaffCooldown(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.marine.MarineWeapons.STAFF.get()));equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        org.slavicmyths.marine.MarineWeaponAbilities.staffShot(p);near(t,p.getPersistentData().getLong("MarineWeapon_staffShot")-p.level().getGameTime(),30,"actual marine staff shot spellcaster cooldown");
        t.assertTrue(org.slavicmyths.marine.MarineWeaponAbilities.bubble(p),"actual marine bubble cast");near(t,p.getPersistentData().getLong("MarineWeapon_bubble")-p.level().getGameTime(),300,"actual marine bubble spellcaster cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void morovoyActualStaffCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(org.slavicmyths.morovoy.MorovoyStaff.STAFF.get());p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        ((org.slavicmyths.combat.WeaponInputHandler)held.getItem()).onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK);
        near(t,p.getPersistentData().getLong("MorStaff25_bolt")-p.level().getGameTime(),9,"actual Mor staff cast spellcaster cooldown");
        near(t,held.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getLong("MorStaff25_bolt"),p.getPersistentData().getLong("MorStaff25_bolt"),"Mor staff HUD deadline matches server");t.succeed();
    }
    @GameTest(template="empty") public static void nightActualActiveCooldown(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.karachun.NightContent.SCYTHE.get()));equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));p.setShiftKeyDown(true);
        org.slavicmyths.karachun.NightCombat.action(p,1);
        var data=org.slavicmyths.karachun.NightLedger.get(p.serverLevel()).player(p.getUUID());
        t.assertTrue(p.getPersistentData().contains(org.slavicmyths.karachun.NightCombat.KEY),"actual scythe active cast began");
        near(t,data.getLong("BreathReady")-org.slavicmyths.karachun.NightCombat.now(p),Math.ceil(org.slavicmyths.karachun.NightConfig.ticks("breathCooldown")*.85),"actual physical scythe cooldown uses weapon master");org.slavicmyths.karachun.NightCombat.cancel(p);t.succeed();
    }
    @GameTest(template="empty") public static void frostActualActiveCooldownAndTimelessRetry(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.morozko.FrostContent.STAFF.get()));p.attackStrengthTicker=100;
        org.slavicmyths.morozko.FrostSkills.shoot(p);long now=org.slavicmyths.morozko.FrostSkills.now(p);var data=org.slavicmyths.morozko.FrostSkills.data(p);
        near(t,data.getLong("BoltReady")-now,16,"native frost cast baseline cooldown");
        equip(p,"head",0,new ItemStack(item("spellcaster_headband")));data.putLong("BoltReady",0);p.attackStrengthTicker=100;org.slavicmyths.morozko.FrostSkills.shoot(p);
        near(t,data.getLong("BoltReady")-now,12,"native frost cast uses spellcaster cooldown");
        equip(p,"ring",0,new ItemStack(item("timeless_ring")));long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        data.putLong("BoltReady",0);p.attackStrengthTicker=100;p.getRandom().setSeed(seed);org.slavicmyths.morozko.FrostSkills.shoot(p);
        near(t,data.getLong("BoltReady")-now,0,"native frost cast grants one retry");
        p.attackStrengthTicker=100;p.getRandom().setSeed(seed);org.slavicmyths.morozko.FrostSkills.shoot(p);near(t,data.getLong("BoltReady")-now,12,"native second cast cannot recursively reset cooldown");
        p.setShiftKeyDown(true);org.slavicmyths.morozko.FrostSkills.action(p,1);t.assertTrue(!data.contains("IcicleReady"),"failed no-target skill does not commit cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void guardianActualShieldHealingAndCooldown(GameTestHelper t){
        var p=player(t);equip(p,"head",0,new ItemStack(item("guardian_headband")));p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        var attacker=EntityType.ZOMBIE.create(t.getLevel());attacker.moveTo(p.position().add(0,0,3));p.setYRot(0);p.setXRot(0);p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
        for(int i=0;i<6;i++){p.tick();p.doTick();}
        t.assertTrue(p.isBlocking(),"native shield is actively blocking");p.setHealth(10);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),10);
        near(t,p.getHealth(),14,"actual hostile shield block heals four HP");
        p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),10);near(t,p.getHealth(),14,"shield heal respects cooldown");
        p.stopUsingItem();p.setHealth(10);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),2);near(t,p.getHealth(),8,"holding shield without blocking does not heal");t.succeed();
    }
    @GameTest(template="empty") public static void morokActualBlinkAndSingleCounter(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));equip(p,"charm",0,new ItemStack(item("morok_cloak")));
        var floor=p.blockPosition().below();for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var attacker=EntityType.ZOMBIE.create(t.getLevel());attacker.moveTo(p.position().add(0,0,3));attacker.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);var before=p.position();p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),2);
        t.assertTrue(p.position().distanceToSqr(before)>.1,"actual hostile hit blinks to safe ground");
        float full=attacker.getMaxHealth();attacker.setHealth(full);attacker.invulnerableTime=0;attacker.hurt(p.damageSources().playerAttack(p),2);near(t,full-attacker.getHealth(),3,"one actual melee counter gains fifty percent");
        attacker.setHealth(full);attacker.invulnerableTime=0;attacker.hurt(p.damageSources().playerAttack(p),2);near(t,full-attacker.getHealth(),2,"counter consumed once");
        before=p.position();p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),2);near(t,p.position().distanceToSqr(before),0,"blink cooldown prevents repeat teleport");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100) public static void commanderActualSummonHealthAndDamage(GameTestHelper t)throws Exception{
        var p=player(t);equip(p,"belt",0,new ItemStack(item("commander_belt")));
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var ally=EntityType.ZOMBIE.create(t.getLevel());ally.setNoAi(true);ally.moveTo(p.position().add(2,0,0));ally.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));ally.setHealth(10);ally.getPersistentData().putUUID(org.slavicmyths.accessories.MilitiaAccessories.OWNER,p.getUUID());ally.getPersistentData().putLong("MilitiaAccessoryUntil",t.getLevel().getGameTime()+5000);t.getLevel().addFreshEntity(ally);
        var enemy=EntityType.ZOMBIE.create(t.getLevel());enemy.setNoAi(true);enemy.moveTo(p.position().add(4,0,0));enemy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);t.getLevel().addFreshEntity(enemy);
        t.runAfterDelay(22,()->{
            near(t,ally.getMaxHealth(),26,"commander increases actual owned summon maximum health");near(t,ally.getHealth(),13,"summon keeps health fraction instead of receiving free full heal");
            enemy.setHealth(enemy.getMaxHealth());enemy.invulnerableTime=0;float hp=enemy.getHealth();enemy.hurt(enemy.damageSources().mobAttack(ally),2);near(t,hp-enemy.getHealth(),2.5,"commander actual summon damage");
            equip(p,"belt",0,ItemStack.EMPTY);
        });
        t.runAfterDelay(43,()->{
            try{near(t,ally.getMaxHealth(),20,"commander removed from summon maximum health");near(t,ally.getHealth(),10,"summon health fraction preserved on removal");t.succeed();}
            finally{players.remove(p.getUUID());ally.discard();enemy.discard();}
        });
    }
    @GameTest(template="empty") public static void suppressionActualSummonKillAndFollowup(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("suppression_charm")));
        var boss=org.slavicmyths.marinka.MarinkaContent.MARINKA.get().create(t.getLevel());boss.setNoAi(true);boss.setNoGravity(true);boss.moveTo(p.position().add(4,0,0));t.getLevel().addFreshEntity(boss);
        t.runAfterDelay(1,()->{
            try{
                boss.active=true;var summon=org.slavicmyths.marinka.MarinkaContent.TUR.get().create(t.getLevel());summon.boss=boss.getUUID();summon.setTarget(p);float full=summon.getMaxHealth();
                summon.hurt(p.damageSources().playerAttack(p),2);near(t,full-summon.getHealth(),3,"suppression actual hostile summon damage");
                var rescued=org.slavicmyths.marinka.MarinkaContent.TUR.get().create(t.getLevel());rescued.boss=boss.getUUID();rescued.setTarget(p);
                java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDeathEvent> cancel=event->{if(event.getEntity()==rescued){rescued.setHealth(1);event.setCanceled(true);}};
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);
                try{rescued.hurt(p.damageSources().playerAttack(p),100);}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);}
                t.assertTrue(p.getPersistentData().getLong("BossAccessorySuppression")==0,"canceled death does not grant suppression bonus");rescued.discard();
                summon.invulnerableTime=0;summon.hurt(p.damageSources().playerAttack(p),100);
                var cow=EntityType.COW.create(t.getLevel());full=cow.getMaxHealth();cow.hurt(p.damageSources().playerAttack(p),2);near(t,full-cow.getHealth(),2.4,"actual summon kill starts followup damage bonus");
                equip(p,"charm",0,ItemStack.EMPTY);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),2);near(t,full-cow.getHealth(),2,"removed suppression clears followup bonus");t.succeed();
            }finally{boss.discard();}
        });
    }
    @GameTest(template="empty") public static void elementsActualAlternationAndTargetBoundary(GameTestHelper t){
        var p=player(t);equip(p,"head",0,new ItemStack(item("three_elements_headband")));var cow=EntityType.COW.create(t.getLevel());float full=cow.getMaxHealth();
        var cold=org.slavicmyths.combat.MythDamageSources.caused("morozko_frost",p);var storm=new net.minecraft.world.damagesource.DamageSource(p.damageSources().lightningBolt().typeHolder(),p);
        cow.setHealth(full);cow.hurt(cold,2);near(t,full-cow.getHealth(),2,"first elemental hit is baseline");
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(storm,2);near(t,full-cow.getHealth(),2.8,"different element same target gains forty percent once");
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(storm,2);near(t,full-cow.getHealth(),2,"same element does not chain");
        var other=EntityType.COW.create(t.getLevel());other.hurt(cold,2);near(t,other.getMaxHealth()-other.getHealth(),2,"different target does not inherit elemental chain");
        equip(p,"head",0,ItemStack.EMPTY);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(storm,2);near(t,full-cow.getHealth(),2,"removed headband does not amplify");t.succeed();
    }
    @GameTest(template="empty") public static void bossActualPoisonAttributionAndCorruption(GameTestHelper t)throws Exception{
        var p=player(t);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var cow=EntityType.COW.create(t.getLevel());
        try{
            equip(p,"ring",0,new ItemStack(item("mor_blood_ring")));equip(p,"necklace",0,new ItemStack(item("corruption_necklace")));
            cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200),p);
            float full=cow.getMaxHealth();cow.setHealth(full);cow.hurt(p.damageSources().playerAttack(p),2);
            near(t,full-cow.getHealth(),2.2,"one harmful effect amplifies direct hit once");
            cow.setHealth(full);cow.invulnerableTime=0;cow.tick();
            near(t,full-cow.getHealth(),1.4,"native poison tick uses original owner without corruption recursion");
            equip(p,"ring",0,ItemStack.EMPTY);cow.removeAllEffects();cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200),p);cow.setHealth(full);cow.invulnerableTime=0;cow.tick();
            near(t,full-cow.getHealth(),1,"removed ring does not amplify native poison");t.succeed();
        }finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void swampActualNativePoisonReduction(GameTestHelper t){
        var p=player(t);equip(p,"necklace",0,new ItemStack(item("swamp_guard_necklace")));
        p.setHealth(p.getMaxHealth());p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200));p.invulnerableTime=0;p.tick();p.doTick();
        near(t,p.getMaxHealth()-p.getHealth(),.5,"swamp necklace halves actual NeoForge poison tick");
        equip(p,"necklace",0,ItemStack.EMPTY);p.removeAllEffects();p.setHealth(p.getMaxHealth());p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200));p.invulnerableTime=0;p.tick();p.doTick();
        near(t,p.getMaxHealth()-p.getHealth(),1,"removed swamp necklace does not halve poison");t.succeed();
    }
    @GameTest(template="empty") public static void firebirdActualOwnedBurn(GameTestHelper t)throws Exception{
        var p=player(t);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        try{
            equip(p,"necklace",0,new ItemStack(item("firebird_amulet")));
            var cow=EntityType.COW.create(t.getLevel());float full=cow.getMaxHealth();
            cow.hurt(p.damageSources().playerAttack(p),1);t.assertTrue(cow.getRemainingFireTicks()>=80,"successful hit ignites target");
            cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(cow.damageSources().onFire(),1);near(t,full-cow.getHealth(),1,"accessory ignition alone does not double burn");
            var sword=new ItemStack(Items.IRON_SWORD);sword.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT),1);p.setItemSlot(EquipmentSlot.MAINHAND,sword);
            cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),1);
            cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(cow.damageSources().onFire(),1);near(t,full-cow.getHealth(),2,"owned native ignition doubles burn once");
            equip(p,"necklace",0,ItemStack.EMPTY);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(cow.damageSources().onFire(),1);near(t,full-cow.getHealth(),1,"removed firebird stops burn amplification");t.succeed();
        }finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void polozActualHeavyHitAndCooldown(GameTestHelper t){
        var p=player(t);var zombie=EntityType.ZOMBIE.create(t.getLevel());equip(p,"belt",0,new ItemStack(item("great_poloz_belt")));
        near(t,damage(p,p.damageSources().mobAttack(zombie)),5,"poloz halves real heavy hostile hit");
        near(t,damage(p,p.damageSources().mobAttack(zombie)),10,"poloz cannot repeat during cooldown");
        near(t,damage(p,p.damageSources().fall()),10,"poloz excludes environmental fall");t.succeed();
    }
    @GameTest(template="empty") public static void reflectionActualWitchCollision(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("reflection_necklace")));equip(p,"ring",0,new ItemStack(item("lucky_ring")));
        var boss=org.slavicmyths.marinka.MarinkaContent.MARINKA.get().create(t.getLevel());boss.debug=true;boss.setNoAi(true);boss.setNoGravity(true);boss.moveTo(p.position().add(4,0,0));boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);t.getLevel().addFreshEntity(boss);
        t.runAfterDelay(1,()->{
            var bolt=org.slavicmyths.marinka.MarinkaContent.BOLT.get().create(t.getLevel());
            try{
                boss.active=true;boss.begin(org.slavicmyths.marinka.WitchAction.IDLE);boss.setTarget(p);bolt.boss=boss.getUUID();bolt.setOwner(boss);bolt.armingTicks=0;bolt.setPos(p.getEyePosition().add(3,0,0));bolt.launch(new Vec3(-1,0,0));t.getLevel().addFreshEntity(bolt);
                t.assertTrue(bolt.activeBoss()==boss,"witch projectile resolves active boss");
                t.assertTrue(org.slavicmyths.combat.CombatTargeting.canAttack(boss,p,org.slavicmyths.combat.CombatTargeting.Context.NATIVE_DAMAGE),"witch can legally hit player");
                t.assertTrue(org.slavicmyths.combat.CombatTargeting.isHostileTo(p,boss),"active attacking witch is hostile");
                long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);
                float hp=p.getHealth(),bossHp=boss.getHealth();for(int i=0;i<16&&!bolt.isRemoved();i++)bolt.tick();
                t.assertTrue(bolt.reflected&&bolt.getOwner()==p,"custom witch collision reflects and changes owner pos="+bolt.position()+" player="+p.position()+" removed="+bolt.isRemoved()+" hp="+p.getHealth());
                near(t,p.getHealth(),hp,"witch reflection protects wearer");
                near(t,bossHp-boss.getHealth(),13,"witch reflected hit preserves thirteen damage without lucky recursion");t.succeed();
            }finally{bolt.discard();boss.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void reflectionActualProjectileReturnsToCaster(GameTestHelper t)throws Exception{reflectionProjectile(t,false);}
    @GameTest(template="empty") public static void reflectionActualFrostReturnsToCaster(GameTestHelper t)throws Exception{reflectionProjectile(t,true);}
    private static void reflectionProjectile(GameTestHelper t,boolean frost)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("reflection_necklace")));equip(p,"ring",0,new ItemStack(item("lucky_ring")));
        var caster=EntityType.ZOMBIE.create(t.getLevel());caster.moveTo(p.position().add(4,0,0));caster.setNoAi(true);caster.setNoGravity(true);caster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);t.getLevel().addFreshEntity(caster);
        net.minecraft.world.entity.projectile.Projectile bolt;
        if(frost){var shard=org.slavicmyths.morozko.FrostContent.SHARD.get().create(t.getLevel());var damage=shard.getClass().getDeclaredField("damage");damage.setAccessible(true);damage.setFloat(shard,3);shard.setOwner(caster);bolt=shard;}
        else{var mor=org.slavicmyths.mor.MorContent.BOLT.get().create(t.getLevel());mor.configure(caster,false,3);bolt=mor;}bolt.setPos(p.getEyePosition().add(3,0,0));bolt.setDeltaMovement(-1,0,0);t.getLevel().addFreshEntity(bolt);
        t.runAfterDelay(1,()->{
            try{
                long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);
                float hp=p.getHealth(),casterHp=caster.getHealth();
                for(int i=0;i<16&&!bolt.isRemoved();i++)bolt.tick();
                t.assertTrue(org.slavicmyths.accessories.ExchangeAccessories.reflected(bolt)&&bolt.getOwner()==p,"native collision changes projectile owner once");
                near(t,p.getHealth(),hp,"reflected projectile does not damage wearer");
                near(t,casterHp-caster.getHealth(),3,"reflected projectile hits original caster without lucky recursion");t.succeed();
            }finally{bolt.discard();caster.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void builderActualPlacementWithoutRemoteBreakOrChest(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(net.minecraft.world.level.block.Blocks.STONE,8));
        var pos=p.blockPosition().offset(5,0,0);t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        t.assertTrue(!p.canInteractWithBlock(pos,0),"target beyond ordinary block reach");
        equip(p,"belt",0,new ItemStack(item("builder_belt")));
        t.assertTrue(p.canInteractWithBlock(pos,0),"target within construction reach");
        t.assertTrue(!p.gameMode.destroyBlock(pos),"construction belt must not permit remote destruction");
        p.gameMode.useItemOn(p,t.getLevel(),p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(pos.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,pos,false));
        t.assertTrue(p.containerMenu==p.inventoryMenu,"construction belt must not open remote chest");
        t.assertTrue(t.getLevel().getBlockState(pos.above()).is(net.minecraft.world.level.block.Blocks.STONE),"actual block placed at extended reach");
        t.getLevel().setBlockAndUpdate(pos.above(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ResourceLocation.parse("slavicmyths:test_other_range"),2,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        p.gameMode.useItemOn(p,t.getLevel(),p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(pos.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,pos,false));
        t.assertTrue(p.containerMenu!=p.inventoryMenu,"independent range modifier preserves ordinary chest interaction");p.closeContainer();
        p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE).removeModifier(ResourceLocation.parse("slavicmyths:test_other_range"));
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(net.minecraft.world.level.block.Blocks.STONE,8));p.tick();p.doTick();
        var off=pos.offset(0,0,1);t.getLevel().setBlockAndUpdate(off,net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        p.gameMode.useItemOn(p,t.getLevel(),p.getOffhandItem(),net.minecraft.world.InteractionHand.OFF_HAND,new net.minecraft.world.phys.BlockHitResult(off.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,off,false));
        t.assertTrue(p.containerMenu==p.inventoryMenu&&t.getLevel().getBlockState(off.above()).is(net.minecraft.world.level.block.Blocks.STONE),"offhand construction places without opening remote chest");
        equip(p,"belt",0,ItemStack.EMPTY);t.assertTrue(!p.canInteractWithBlock(pos,0),"construction reach removed");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=700) public static void militiaActualSummonCooldownAndExpiry(GameTestHelper t)throws Exception{militiaLifecycle(t,false);}
    @GameTest(template="empty",timeoutTicks=1000) public static void voivodeActualSummonCooldownAndExpiry(GameTestHelper t)throws Exception{militiaLifecycle(t,true);}
    private static void militiaLifecycle(GameTestHelper t,boolean rare)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var floor=p.blockPosition().below();for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        equip(p,"belt",0,new ItemStack(item(rare?"voivode_belt":"loyal_companion_belt")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        final long chanceSeed=seed;p.getRandom().setSeed(seed);p.hurt(p.damageSources().fall(),1);
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady")==0,"fall does not summon");
        var zombie=EntityType.ZOMBIE.create(t.getLevel());zombie.moveTo(p.position().add(3,0,0));zombie.setNoAi(true);zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);zombie.setHealth(1000);t.getLevel().addFreshEntity(zombie);
        p.invulnerableTime=0;p.getRandom().setSeed(seed);p.hurt(p.damageSources().mobAttack(zombie),1);
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady")>t.getLevel().getGameTime(),"actual hostile hit starts shared cooldown");
        final long ready=org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady");
        t.runAfterDelay(2,()->{
            var group=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(32),e->org.slavicmyths.accessories.MilitiaAccessories.summoned(e)&&p.getUUID().equals(e.getPersistentData().getUUID(org.slavicmyths.accessories.MilitiaAccessories.OWNER)));
            t.assertTrue(group.size()==(rare?4:2),"complete actual summoned group");
            float hp=p.getHealth();p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(group.get(0)),1);near(t,p.getHealth(),hp,"guard cannot damage owner");
            equip(p,"belt",0,new ItemStack(item("voivode_belt")));p.invulnerableTime=0;p.getRandom().setSeed(chanceSeed);p.hurt(p.damageSources().mobAttack(zombie),1);
            near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),ready,"shared cooldown preserved after belt swap");
            t.assertTrue(group.stream().filter(e->e instanceof net.minecraft.world.entity.animal.IronGolem).count()==(rare?1:0),"correct iron golem count");
        });
        t.runAfterDelay(rare?905:605,()->{
            try{
                t.assertTrue(t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(48),e->org.slavicmyths.accessories.MilitiaAccessories.summoned(e)&&p.getUUID().equals(e.getPersistentData().getUUID(org.slavicmyths.accessories.MilitiaAccessories.OWNER))).isEmpty(),"actual summoned group expires after thirty seconds despite belt swap");t.succeed();
            }finally{players.remove(p.getUUID());zombie.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void militiaActualShieldAndFailedGroup(GameTestHelper t){
        var p=player(t);equip(p,"belt",0,new ItemStack(item("loyal_companion_belt")));var pos=p.blockPosition();
        var enemy=EntityType.ZOMBIE.create(t.getLevel());enemy.moveTo(p.position().add(0,0,3));enemy.setNoAi(true);enemy.setNoGravity(true);t.getLevel().addFreshEntity(enemy);
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.SHIELD));p.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);for(int i=0;i<6;i++)p.tick();p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(enemy),2);
        near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"fully blocked actual shield hit does not summon");p.stopUsingItem();
        var other=player(t);p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().playerAttack(other),1);near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"native PvP hit does not summon militia");
        var wolf=EntityType.WOLF.create(t.getLevel());wolf.tame(p);p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(wolf),1);near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"tamed pet hit does not summon militia");
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=-1;y<=2;y++)t.getLevel().setBlockAndUpdate(pos.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        t.getLevel().setBlockAndUpdate(pos.offset(2,-1,0),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(enemy),1);
        t.assertTrue(t.getLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(10),org.slavicmyths.accessories.MilitiaAccessories::summoned).isEmpty(),"one available spawn point cannot leave partial native militia group");near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"failed native group does not spend shared cooldown");
        enemy.discard();t.succeed();
    }
    @GameTest(template="empty") public static void cookActualFurnaceAndSmokerMenus(GameTestHelper t){
        for(boolean smoker:new boolean[]{false,true})for(int mode=0;mode<5;mode++){
            var p=player(t);equip(p,"charm",0,new ItemStack(item("cook_charm")));var pos=p.blockPosition();var state=(smoker?net.minecraft.world.level.block.Blocks.SMOKER:net.minecraft.world.level.block.Blocks.FURNACE).defaultBlockState();
            net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace=smoker?new net.minecraft.world.level.block.entity.SmokerBlockEntity(pos,state):new net.minecraft.world.level.block.entity.FurnaceBlockEntity(pos,state);furnace.setLevel(t.getLevel());furnace.setItem(2,new ItemStack(Items.COOKED_BEEF,64));
            net.minecraft.world.inventory.AbstractContainerMenu menu=smoker?new net.minecraft.world.inventory.SmokerMenu(91,p.getInventory(),furnace,new net.minecraft.world.inventory.SimpleContainerData(4)):new net.minecraft.world.inventory.FurnaceMenu(91,p.getInventory(),furnace,new net.minecraft.world.inventory.SimpleContainerData(4));
            if(mode==2||mode==3)for(int slot=0;slot<36;slot++)p.getInventory().setItem(slot,new ItemStack(Items.DIRT,64));
            var rng=net.minecraft.util.RandomSource.create(555);int expected=0;for(int i=0;i<64;i++)if(rng.nextFloat()<.15F)expected++;p.getRandom().setSeed(555);
            var before=new HashSet<UUID>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4)))before.add(drop.getUUID());
            if(mode==0||mode==2)menu.quickMoveStack(p,2);else if(mode==4)furnace.removeItem(2,64);else menu.clicked(2,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            int extra=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4),drop->!before.contains(drop.getUUID())&&drop.getItem().is(Items.COOKED_BEEF)).stream().mapToInt(drop->drop.getItem().getCount()).sum();
            if(mode==0){near(t,p.getInventory().countItem(Items.COOKED_BEEF),64+expected,"native shift extraction plus exact bonus");near(t,furnace.getItem(2).getCount(),0,"native shift empties result");}
            if(mode==1){near(t,menu.getCarried().getCount(),64,"native cursor obtains actual output");near(t,p.getInventory().countItem(Items.COOKED_BEEF),expected,"native cursor extraction bonus once");}
            if(mode==2){near(t,furnace.getItem(2).getCount(),64,"full inventory prevents shift extraction");near(t,extra,0,"failed extraction creates no bonus");}
            if(mode==3){near(t,menu.getCarried().getCount(),64,"full inventory still permits cursor extraction");near(t,extra,expected,"full inventory drops exact earned bonus");}
            if(mode==4){near(t,p.getInventory().countItem(Items.COOKED_BEEF)+extra,0,"automation container extraction grants no player bonus");}
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void alchemistActualBatchOwnershipFailures(GameTestHelper t)throws Exception{
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)field.get(t.getLevel().getServer().getPlayerList());
        var pos=t.absolutePos(new net.minecraft.core.BlockPos(6,3,6));var state=net.minecraft.world.level.block.Blocks.BREWING_STAND.defaultBlockState();t.getLevel().setBlockAndUpdate(pos,state);
        for(int scenario=0;scenario<10;scenario++){
            var p=player(t);p.moveTo(pos.getCenter().add(0,2,0));equip(p,"head",0,new ItemStack(item("alchemist_headband")));players.put(p.getUUID(),p);
            t.getLevel().removeBlockEntity(pos);var stand=new net.minecraft.world.level.block.entity.BrewingStandBlockEntity(pos,state);t.getLevel().setBlockEntity(stand);
            int bottles=scenario<3?scenario+1:3;for(int i=0;i<bottles;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));stand.setItem(4,new ItemStack(Items.BLAZE_POWDER));
            var menu=new net.minecraft.world.inventory.BrewingStandMenu(90,p.getInventory(),stand,new net.minecraft.world.inventory.SimpleContainerData(4));menu.setCarried(new ItemStack(Items.NETHER_WART,2));menu.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.15F)seed++;p.getRandom().setSeed(seed);int expected=scenario<3?2:1;
            try{
                switch(scenario){
                    case 3 -> equip(p,"head",0,ItemStack.EMPTY);
                    case 4 -> p.moveTo(p.position().add(20,0,0));
                    case 5 -> players.remove(p.getUUID());
                    case 6 -> stand.setItem(0,ItemStack.EMPTY);
                    case 7 -> {stand.setItem(3,new ItemStack(Items.NETHER_WART,3));expected=2;}
                    case 8 -> {var saved=stand.saveWithFullMetadata(p.registryAccess());stand=(net.minecraft.world.level.block.entity.BrewingStandBlockEntity)net.minecraft.world.level.block.entity.BlockEntity.loadStatic(pos,state,saved,p.registryAccess());t.getLevel().removeBlockEntity(pos);t.getLevel().setBlockEntity(stand);}
                    case 9 -> p.setHealth(0);
                }
                for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,state,stand);
                near(t,stand.getItem(3).getCount(),expected,"native alchemy ownership scenario "+scenario);
                for(int i=scenario==6?1:0;i<bottles;i++)t.assertTrue(stand.getItem(i).get(net.minecraft.core.component.DataComponents.POTION_CONTENTS).is(net.minecraft.world.item.alchemy.Potions.AWKWARD),"native batch transformed before ingredient assertion "+scenario);
            }finally{players.remove(p.getUUID());}
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void alchemistActualBrewingAndAutomation(GameTestHelper t)throws Exception{
        var p=player(t);equip(p,"head",0,new ItemStack(item("alchemist_headband")));
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var pos=t.absolutePos(new net.minecraft.core.BlockPos(3,2,3));
        t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.BREWING_STAND.defaultBlockState());
        var stand=(net.minecraft.world.level.block.entity.BrewingStandBlockEntity)t.getLevel().getBlockEntity(pos);p.moveTo(pos.getCenter().add(0,2,0));
        try{
            for(int i=0;i<3;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));
            stand.setItem(4,new ItemStack(Items.BLAZE_POWDER));
            var menu=new net.minecraft.world.inventory.BrewingStandMenu(33,p.getInventory(),stand,new net.minecraft.world.inventory.SimpleContainerData(4));
            menu.setCarried(new ItemStack(Items.NETHER_WART,2));menu.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.15F)seed++;p.getRandom().setSeed(seed);
            for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,stand.getBlockState(),stand);
            for(int i=0;i<3;i++)t.assertTrue(stand.getItem(i).get(net.minecraft.core.component.DataComponents.POTION_CONTENTS).is(net.minecraft.world.item.alchemy.Potions.AWKWARD),"native potion transformed");
            near(t,stand.getItem(3).getCount(),2,"one ingredient saved after real manual batch");
            for(int i=0;i<3;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));
            p.getRandom().setSeed(seed);
            for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,stand.getBlockState(),stand);
            near(t,stand.getItem(3).getCount(),1,"automated next batch does not reuse manual ownership");
            for(int i=0;i<3;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));
            menu.setCarried(new ItemStack(Items.NETHER_WART));menu.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            equip(p,"head",0,ItemStack.EMPTY);p.getRandom().setSeed(seed);
            for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,stand.getBlockState(),stand);
            near(t,stand.getItem(3).getCount(),1,"removed headband does not refund ingredient");t.succeed();
        }finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void herderActualSpeciesAndFailedSpawn(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("herder_necklace")));
        var types=List.of(EntityType.COW,EntityType.SHEEP,EntityType.PIG,EntityType.CHICKEN,org.slavicmyths.husbandry.Husbandry.GOOSE.get(),org.slavicmyths.husbandry.Husbandry.DUCK.get(),org.slavicmyths.husbandry.Husbandry.GOAT.get());
        var parents=new ArrayList<net.minecraft.world.entity.animal.Animal>();var failed=new ArrayList<net.minecraft.world.entity.animal.Animal>();
        for(var type:types){
            var a=(net.minecraft.world.entity.animal.Animal)type.create(t.getLevel());var b=(net.minecraft.world.entity.animal.Animal)type.create(t.getLevel());a.moveTo(p.position());b.moveTo(p.position().add(1,0,0));a.setNoAi(true);b.setNoAi(true);t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);a.setInLove(p);b.setInLove(p);a.spawnChildFromBreeding(t.getLevel(),b);parents.add(a);parents.add(b);
        }
        var a=EntityType.COW.create(t.getLevel());var b=EntityType.COW.create(t.getLevel());a.moveTo(p.position());b.moveTo(p.position());a.setNoAi(true);b.setNoAi(true);t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);a.setInLove(p);b.setInLove(p);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> cancel=event->{if(event.getEntity() instanceof net.minecraft.world.entity.animal.Cow child&&child!=a&&child!=b&&child.isBaby())event.setCanceled(true);};
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);try{a.spawnChildFromBreeding(t.getLevel(),b);}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);}failed.add(a);failed.add(b);
        t.runAfterDelay(3,()->{try{for(var parent:parents)t.assertTrue(Math.abs(parent.getAge()-4200)<6,"native successful species parent cooldown "+parent.getType()+" "+parent.getAge());for(var parent:failed)t.assertTrue(parent.getAge()>5990,"failed native offspring insertion grants no herder bonus "+parent.getAge());t.succeed();}finally{t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}});
    }
    @GameTest(template="empty") public static void herderActualBreedingAndCancellation(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("herder_necklace")));
        var parents=new java.util.ArrayList<net.minecraft.world.entity.animal.Cow>();
        for(int pass=0;pass<2;pass++){
            var a=EntityType.COW.create(t.getLevel());var b=EntityType.COW.create(t.getLevel());
            a.moveTo(p.position().add(pass*6,0,0));b.moveTo(a.position().add(1,0,0));t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);
            a.setInLove(p);b.setInLove(p);parents.add(a);parents.add(b);
            java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent> cancel=event->{if(event.getParentA()==a)event.setCanceled(true);};
            if(pass==1)net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);
            try{a.spawnChildFromBreeding(t.getLevel(),b);}finally{if(pass==1)net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);}
        }
        t.runAfterDelay(2,()->{
            try{
                for(int i=0;i<2;i++)t.assertTrue(Math.abs(parents.get(i).getAge()-4200)<5,"successful parent cooldown "+parents.get(i).getAge());
                for(int i=2;i<4;i++)t.assertTrue(parents.get(i).getAge()>5990,"canceled breeding gets no bonus "+parents.get(i).getAge());
                t.succeed();
            }finally{t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void craftsmanActualDurabilityAndUnbreaking(GameTestHelper t){
        var p=player(t);equip(p,"belt",0,new ItemStack(item("craftsman_belt")));
        var enchant=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING);
        var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();int samples=4096;
        for(int level=0;level<=3;level++){
            var tool=new ItemStack(Items.IRON_PICKAXE);if(level>0)tool.enchant(enchant,level);
            p.setItemSlot(EquipmentSlot.MAINHAND,tool);p.getRandom().setSeed(555);t.getLevel().getRandom().setSeed(555);
            int lost=0;
            for(int i=0;i<samples;i++){tool.setDamageValue(0);tool.mineBlock(t.getLevel(),stone,p.blockPosition(),p);lost+=tool.getDamageValue();}
            double fraction=lost/(double)samples,expected=.8/(level+1);
            t.assertTrue(Math.abs(fraction-expected)<.03,"actual durability loss Unbreaking "+level+" fraction="+fraction+" expected="+expected);
        }
        var tool=new ItemStack(Items.IRON_PICKAXE);p.setItemSlot(EquipmentSlot.MAINHAND,tool);
        tool.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);near(t,tool.getDamageValue(),1,"generic durability outside mining not free");
        equip(p,"belt",0,ItemStack.EMPTY);tool.setDamageValue(0);tool.mineBlock(t.getLevel(),stone,p.blockPosition(),p);
        near(t,tool.getDamageValue(),1,"removed craftsman does not save durability");t.succeed();
    }
    private static int fishingTimer(net.minecraft.world.entity.projectile.FishingHook hook,String name)throws Exception{
        var field=hook.getClass().getDeclaredField(name);field.setAccessible(true);return field.getInt(hook);
    }
    private static void fishingTimer(net.minecraft.world.entity.projectile.FishingHook hook,String name,int value)throws Exception{
        var field=hook.getClass().getDeclaredField(name);field.setAccessible(true);field.setInt(hook,value);
    }
    @GameTest(template="empty") public static void fishingActualNativeTimers(GameTestHelper t)throws Exception{
        var p=player(t);var method=net.minecraft.world.entity.projectile.FishingHook.class.getDeclaredMethod("catchingFish",net.minecraft.core.BlockPos.class);method.setAccessible(true);
        for(int lure=0;lure<=3;lure++){
            equip(p,"necklace",0,ItemStack.EMPTY);
            var base=new net.minecraft.world.entity.projectile.FishingHook(p,t.getLevel(),0,lure*100);
            base.getRandom().setSeed(555);method.invoke(base,p.blockPosition());
            int original=fishingTimer(base,"timeUntilLured");
            equip(p,"necklace",0,new ItemStack(item("fisher_necklace")));
            var boosted=new net.minecraft.world.entity.projectile.FishingHook(p,t.getLevel(),0,lure*100);
            boosted.getRandom().setSeed(555);method.invoke(boosted,p.blockPosition());
            near(t,fishingTimer(boosted,"timeUntilLured"),Math.max(1,Math.ceil(original*.8)),"native initial lure timer "+lure);
            fishingTimer(base,"timeUntilLured",1);fishingTimer(boosted,"timeUntilLured",1);
            equip(p,"necklace",0,ItemStack.EMPTY);base.getRandom().setSeed(555);method.invoke(base,p.blockPosition());
            int hooked=fishingTimer(base,"timeUntilHooked");
            equip(p,"necklace",0,new ItemStack(item("fisher_necklace")));boosted.getRandom().setSeed(555);method.invoke(boosted,p.blockPosition());
            near(t,fishingTimer(boosted,"timeUntilHooked"),Math.max(1,Math.ceil(hooked*.8)),"native transition one to zero "+lure);
            base.discard();boosted.discard();
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void crusherActualArmorAndBeastThreshold(GameTestHelper t){
        var p=player(t);var cow=EntityType.COW.create(t.getLevel());
        cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(20);
        float full=cow.getMaxHealth();cow.setHealth(full);cow.hurt(p.damageSources().playerAttack(p),8);
        near(t,full-cow.getHealth(),2.88,"vanilla twenty armor actual damage");
        equip(p,"ring",0,new ItemStack(item("crusher_ring")));
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),8);
        near(t,full-cow.getHealth(),4.48,"crusher ignores twenty five percent actual armor points");
        equip(p,"ring",0,ItemStack.EMPTY);
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),8);
        near(t,full-cow.getHealth(),2.88,"crusher removed");
        var speed=net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED;double base=p.getAttributeValue(speed);
        p.setHealth(p.getMaxHealth()*.39F);equip(p,"ring",0,new ItemStack(item("beast_essence_ring")));
        near(t,p.getAttributeValue(speed),base*1.3,"beast low health attack speed");
        p.setHealth(p.getMaxHealth()*.4F);p.tick();p.doTick();near(t,p.getAttributeValue(speed),base,"beast strict forty percent boundary");t.succeed();
    }
    @GameTest(template="empty") public static void healerSharesActualRestoredHealth(GameTestHelper t){
        var p=player(t);var wolf=EntityType.WOLF.create(t.getLevel());wolf.setTame(true,true);wolf.setOwnerUUID(p.getUUID());wolf.moveTo(p.position());wolf.setHealth(5);t.getLevel().addFreshEntity(wolf);
        equip(p,"charm",0,new ItemStack(item("healer_charm")));
        p.setHealth(p.getMaxHealth()-1);p.heal(10);
        near(t,wolf.getHealth(),5.25,"only one actual restored HP shares one quarter HP");
        p.heal(10);near(t,wolf.getHealth(),5.25,"overhealing does not share");
        equip(p,"charm",0,ItemStack.EMPTY);p.setHealth(p.getMaxHealth()-1);p.heal(1);
        near(t,wolf.getHealth(),5.25,"removed healer does not share");wolf.discard();t.succeed();
    }
    @GameTest(template="empty") public static void exchangeActualSleepAndExhaustion(GameTestHelper t){
        var p=player(t);var zombie=EntityType.ZOMBIE.create(t.getLevel());zombie.moveTo(p.position());
        equip(p,"ring",0,new ItemStack(item("exhaustion_ring")));
        zombie.hurt(p.damageSources().indirectMagic(p,p),2);
        t.assertTrue(zombie.getPersistentData().getLong("ExchangeAccessoryExhaustion")>t.getLevel().getGameTime(),"magical hit applies exhaustion");
        near(t,damage(p,p.damageSources().mobAttack(zombie)),8.5,"exhausted enemy actual damage");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"necklace",0,new ItemStack(item("dream_necklace")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;
        zombie.invulnerableTime=0;p.getRandom().setSeed(seed);zombie.hurt(p.damageSources().playerAttack(p),1);
        t.assertTrue(org.slavicmyths.accessories.ExchangeAccessories.asleep(zombie),"successful actual hit sleeps hostile mob");
        zombie.invulnerableTime=0;zombie.hurt(p.damageSources().playerAttack(p),1);
        t.assertTrue(!org.slavicmyths.accessories.ExchangeAccessories.asleep(zombie),"next hit wakes without reapplying sleep");t.succeed();
    }
    @GameTest(template="empty") public static void exchangeActualPaymentAndDuplicateRequest(GameTestHelper t){
        var p=player(t);var v=EntityType.VILLAGER.create(t.getLevel());v.moveTo(p.position());
        v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.CLERIC).setLevel(3));
        t.getLevel().addFreshEntity(v);
        var menu=new org.slavicmyths.accessories.ExchangeAccessoryMenu(17,p.getInventory(),v.getId(),2);
        p.getInventory().setItem(0,new ItemStack(item("ovinnaya_zola"),8));
        t.assertTrue(menu.clickMenuButton(p,0),"valid exchange succeeds");
        near(t,p.getInventory().countItem(item("ovinnaya_zola")),4,"actual resources consumed");
        near(t,p.getInventory().countItem(item("longevity_necklace")),1,"actual accessory received");
        t.assertTrue(!menu.clickMenuButton(p,0),"duplicate immediate request rejected");
        near(t,p.getInventory().countItem(item("ovinnaya_zola")),4,"duplicate does not consume resources");
        t.assertTrue(!menu.clickMenuButton(p,99),"invalid offer rejected");
        var forged=new org.slavicmyths.accessories.ExchangeAccessoryMenu(18,p.getInventory(),v.getId(),3);
        t.assertTrue(!forged.clickMenuButton(p,0),"wrong vendor packet rejected");t.succeed();
    }
    @GameTest(template="empty") public static void butcherActualGooseDrops(GameTestHelper t){
        var p=player(t);int[] counts=new int[2];
        var boxes=new java.util.ArrayList<net.minecraft.world.phys.AABB>();
        t.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT).set(true,t.getLevel().getServer());
        for(int pass=0;pass<2;pass++){
            if(pass==1)equip(p,"necklace",0,new ItemStack(item("butcher_amulet")));
            var goose=(LivingEntity)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("slavicmyths:goose")).create(t.getLevel());
            t.assertTrue(goose.isAlive(),"new goose alive");
            goose.moveTo(p.position().add(pass*8,0,0));goose.getRandom().setSeed(555);t.getLevel().addFreshEntity(goose);
            boxes.add(goose.getBoundingBox().inflate(3));goose.hurt(p.damageSources().playerAttack(p),1000);
            t.assertTrue(!goose.isAlive(),"goose killed through damage");
        }
        t.runAfterDelay(2,()->{
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item("butchering_knife")));
            for(int pass=0;pass<2;pass++){
                var carcasses=t.getLevel().getEntitiesOfClass(org.slavicmyths.textile.Carcass.class,boxes.get(pass));
                t.assertTrue(carcasses.size()==1,"one real carcass per kill");
                var carcass=carcasses.get(0);carcass.getRandom().setSeed(555);
                t.assertTrue(carcass.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction(),"actual knife processing");
                carcass.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);
            }
            t.runAfterDelay(2,()->{
                for(int pass=0;pass<2;pass++)for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,boxes.get(pass))){
                    if(drop.getItem().is(item("raw_goose")))counts[pass]+=drop.getItem().getCount();drop.discard();
                }
                t.assertTrue(counts[0]>0,"real carcass meat dropped");
                near(t,counts[1],counts[0]*2,"butcher doubles real carcass meat once");t.succeed();
            });
        });
    }
    @GameTest(template="empty") public static void exchangeActualCombatAndCleanse(GameTestHelper t){
        var p=player(t);var cow=EntityType.COW.create(t.getLevel());
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
            float full=cow.getMaxHealth();cow.setHealth(full);cow.hurt(p.damageSources().playerAttack(p),2);float base=full-cow.getHealth();
        equip(p,"belt",0,new ItemStack(item("heavyweight_belt")));
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),2);
        near(t,full-cow.getHealth(),base*1.3,"heavyweight actual physical hit");
        equip(p,"belt",0,ItemStack.EMPTY);
        equip(p,"ring",0,new ItemStack(item("lucky_ring")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        p.getRandom().setSeed(seed);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),2);
        near(t,full-cow.getHealth(),base*2,"lucky actual double damage");
        equip(p,"ring",0,ItemStack.EMPTY);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,200));
        equip(p,"head",0,new ItemStack(item("pure_blood_headband")));
        t.assertTrue(!p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"cleanse actual harmful effect");
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,200));p.tick();p.doTick();
        t.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"cleanse respects cooldown");
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulActualExperienceAndMining(GameTestHelper t){
        var p=player(t);p.giveExperiencePoints(40);near(t,p.totalExperience,40,"base XP");
        equip(p,"ring",0,new ItemStack(item("wisdom_ring")));p.giveExperiencePoints(40);
        near(t,p.totalExperience,90,"wisdom actual XP");
        equip(p,"ring",1,new ItemStack(item("wisdom_ring")));p.giveExperiencePoints(40);
        near(t,p.totalExperience,140,"wisdom duplicates do not stack");
        p.giveExperiencePoints(-20);near(t,p.totalExperience,120,"XP expense is unchanged");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        p.setOnGround(true);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_PICKAXE));
        float base=p.getDestroySpeed(stone);
        equip(p,"ring",0,new ItemStack(item("worker_ring")));
        p.setOnGround(true);
        near(t,p.getDestroySpeed(stone),base*1.25,"actual mining speed");
        equip(p,"ring",1,new ItemStack(item("worker_ring")));
        p.setOnGround(true);
        near(t,p.getDestroySpeed(stone),base*1.25,"worker duplicates do not stack");
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        near(t,p.getDestroySpeed(stone),1,"hand does not gain worker bonus");
        t.succeed();
    }
    @GameTest(template="empty") public static void bossAccessoriesSlotsAndEffects(GameTestHelper t){
        var p=player(t);
        for(var spec:org.slavicmyths.accessories.BossAccessories.SPECS){
            var stack=new ItemStack(item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"boss rarity "+spec.id());
            equip(p,spec.slot(),0,stack);
            t.assertTrue(org.slavicmyths.accessories.BossAccessories.wears(p,spec.id()),"boss equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);
            t.assertTrue(!org.slavicmyths.accessories.BossAccessories.wears(p,spec.id()),"boss removed "+spec.id());
        }
        equip(p,"necklace",0,new ItemStack(item("swamp_guard_necklace")));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,200));
        near(t,p.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN).getDuration(),100,"swamp slows half duration");
        p.removeAllEffects();equip(p,"necklace",0,ItemStack.EMPTY);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,200));
        near(t,p.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN).getDuration(),200,"swamp removed");
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyInactiveSlots(GameTestHelper t){
        var p=player(t);var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
        for(var entry:org.slavicmyths.accessories.Accessories.SLOTS.entrySet()){
            equip(p,entry.getValue(),0,new ItemStack(item(entry.getKey())));
            t.assertTrue(org.slavicmyths.accessories.Accessories.wears(p,entry.getKey()),"active "+entry.getKey());
            inv.setSlotActive(entry.getValue(),0,false);
            t.assertTrue(!org.slavicmyths.accessories.Accessories.wears(p,entry.getKey()),"inactive "+entry.getKey());
            inv.setSlotActive(entry.getValue(),0,true);equip(p,entry.getValue(),0,ItemStack.EMPTY);
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeSecondWindActualLethalDamage(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("second_wind_charm")));
        p.setHealth(2);p.invulnerableTime=0;p.hurt(p.damageSources().fall(),100);
        t.assertTrue(p.isAlive(),"second wind prevents ordinary lethal damage");
        near(t,p.getHealth(),p.getMaxHealth()*.30,"second wind restores thirty percent");
        p.invulnerableTime=0;p.hurt(p.damageSources().fall(),100);
        t.assertTrue(!p.isAlive(),"second wind cannot repeat during ten minute cooldown");
        var q=player(t);equip(q,"charm",0,new ItemStack(item("second_wind_charm")));
        q.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.TOTEM_OF_UNDYING));
        q.setHealth(2);q.invulnerableTime=0;q.hurt(q.damageSources().fall(),100);
        t.assertTrue(q.isAlive()&&q.getOffhandItem().isEmpty(),"vanilla totem takes priority");
        t.assertTrue(org.slavicmyths.rpg.PathData.data(q).getLong("ExchangeAccessorySecondWind")==0,"totem does not consume accessory cooldown");
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeCatalogAndNativeSlots(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.accessories.ExchangeAccessories.SPECS;
        var catalog=org.slavicmyths.accessories.ExchangeAccessoryMenu.CATALOG;
        t.assertTrue(specs.size()==16&&catalog.size()==4,"sixteen accessories and four vendors");
        t.assertTrue(catalog.stream().map(List::size).toList().equals(List.of(4,4,5,3)),"approved vendor distribution");
        var ids=new HashSet<String>();int epic=0;
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique spec "+spec.id());
            var stack=new ItemStack(org.slavicmyths.accessories.ExchangeAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            if(spec.rarity()==Rarity.EPIC)epic++;else t.assertTrue(spec.rarity()==Rarity.RARE,"rare "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);
            t.assertTrue(org.slavicmyths.accessories.ExchangeAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);
            t.assertTrue(!org.slavicmyths.accessories.ExchangeAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var offers=new HashSet<String>();
        for(var vendor:catalog)for(var offer:vendor){
            t.assertTrue(offers.add(offer.id()),"unique exchange "+offer.id());
            t.assertTrue(offer.output().is(item(offer.id()))&&offer.needs().length>0,"exchange output and price "+offer.id());
            t.assertTrue(!org.slavicmyths.accessories.ExchangeAccessoryMenu.canBuyMaterials(p,offer),"empty inventory cannot purchase "+offer.id());
        }
        t.assertTrue(epic==2&&offers.equals(ids),"exact catalog and rarity coverage");t.succeed();
    }
    @GameTest(template="empty") public static void exchangeHealthAndHealing(GameTestHelper t){
        var p=player(t);var health=net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
        double base=p.getAttributeValue(health);p.setHealth(10);
        equip(p,"belt",0,new ItemStack(item("vitality_belt")));
        near(t,p.getAttributeValue(health),base*1.30,"vitality maximum health");
        near(t,p.getHealth(),10,"vitality does not heal on equip");
        p.setHealth(p.getMaxHealth());equip(p,"belt",0,ItemStack.EMPTY);
        near(t,p.getAttributeValue(health),base,"vitality removed");near(t,p.getHealth(),base,"health clamped after removal");
        equip(p,"necklace",0,new ItemStack(item("longevity_necklace")));
        p.setHealth(10);p.heal(4);near(t,p.getHealth(),16,"longevity healing multiplier");
        equip(p,"necklace",0,ItemStack.EMPTY);p.setHealth(10);p.heal(4);near(t,p.getHealth(),14,"longevity removed");
        p.setHealth(10);equip(p,"ring",0,new ItemStack(item("vital_regen_ring")));
        near(t,p.getHealth(),11,"regeneration one health");
        p.tick();p.doTick();near(t,p.getHealth(),11,"regeneration cannot repeat immediately");
        equip(p,"ring",0,ItemStack.EMPTY);p.tick();p.doTick();near(t,p.getHealth(),11,"regeneration removed");
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeAttributesAndFallDamage(GameTestHelper t){
        var p=player(t);
        var speed=net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED;
        var resistance=net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE;
        double base=p.getAttributeValue(speed),kb=p.getAttributeValue(resistance);
        equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));
        equip(p,"ring",1,new ItemStack(item("weapon_master_ring")));
        near(t,p.getAttributeValue(speed),base*1.25,"weapon master no duplicate stacking");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        near(t,p.getAttributeValue(speed),base,"weapon master removed");
        equip(p,"belt",0,new ItemStack(item("heavyweight_belt")));
        near(t,p.getAttributeValue(resistance),kb+.50,"heavyweight resistance");
        equip(p,"belt",0,new ItemStack(item("catstep_belt")));
        near(t,p.getAttributeValue(resistance),kb,"heavyweight removed");
        near(t,damage(p,p.damageSources().fall()),5,"catstep fall damage");
        equip(p,"belt",0,ItemStack.EMPTY);near(t,damage(p,p.damageSources().fall()),10,"catstep removed");
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeSkillCooldownAndRetry(GameTestHelper t){
        var p=player(t);
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"probe",true,100),100,"base cooldown");
        equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"magic",true,100),75,"spellcaster active cooldown");
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"physical",false,100),85,"weapon master active cooldown");
        equip(p,"ring",1,new ItemStack(item("timeless_ring")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.20F)seed++;
        p.getRandom().setSeed(seed);
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"retry",true,100),0,"timeless grants immediate retry");
        p.getRandom().setSeed(seed);
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"retry",true,100),75,"retry cannot recursively reset itself");
        p.getRandom().setSeed(seed);
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"different",true,100),0,"retry scoped by skill");
        equip(p,"head",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        near(t,org.slavicmyths.accessories.ExchangeAccessories.skillCooldown(p,"unequipped",true,100),100,"no unequipped bonus");
        t.succeed();
    }

    @GameTest(template="empty") public static void netherAccessoryRegistryAndRewards(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.accessories.NetherAccessories.SPECS;var ids=new HashSet<String>();
        t.assertTrue(specs.size()==13,"all Nether accessories");
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique Nether item "+spec.id());
            var stack=new ItemStack(org.slavicmyths.accessories.NetherAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.accessories.NetherAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.accessories.NetherAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);
        for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        t.assertTrue(org.slavicmyths.accessories.NetherAccessories.bossReward("posten")==item("four_faces_accessory_crown"),"Posten reward");
        t.assertTrue(org.slavicmyths.accessories.NetherAccessories.bossReward("magma")==item("volcanic_heart_ring"),"Magma reward");
        t.assertTrue(org.slavicmyths.accessories.NetherAccessories.bossReward("guardian_head")==item("living_roots_belt"),"Guardian reward");
        t.assertTrue(org.slavicmyths.accessories.NetherAccessories.bossReward("zharenitsa_head")==item("absorbed_flame_necklace"),"Zharenitsa reward");
        t.succeed();
    }
    @GameTest(template="empty") public static void salamanderActualEnvironmentalDamage(GameTestHelper t){
        var p=player(t);var sources=p.damageSources();
        float lava=damage(p,sources.lava()),floor=damage(p,sources.hotFloor()),fire=damage(p,sources.inFire());
        t.assertTrue(lava>0&&floor>0&&fire>0,"environmental baseline");
        equip(p,"belt",0,new ItemStack(item("salamander_belt")));
        near(t,damage(p,sources.lava()),0,"lava immunity");
        near(t,damage(p,sources.hotFloor()),0,"magma block immunity");
        near(t,damage(p,sources.inFire()),fire,"ordinary fire remains");
        equip(p,"belt",0,ItemStack.EMPTY);
        near(t,damage(p,sources.lava()),lava,"lava after unequip");
        near(t,damage(p,sources.hotFloor()),floor,"hot floor after unequip");
        t.succeed();
    }
    @GameTest(template="empty") public static void iceCrownFriendlyProjectilesAndDamage(GameTestHelper t){
        var p=player(t);var level=t.getLevel();level.addNewPlayer(p);
        var a=org.slavicmyths.morozko.FrostContent.MIRROR_ENTITY.get().create(level);
        var b=org.slavicmyths.morozko.FrostContent.MIRROR_ENTITY.get().create(level);
        var enemy=EntityType.ZOMBIE.create(level);
        t.assertTrue(a!=null&&b!=null&&enemy!=null,"ice copies and enemy");
        try{
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
            a.configure(p);a.crownSide(1);b.configure(p);b.crownSide(-1);
            var shot=new net.minecraft.world.entity.projectile.Arrow(level,p,new ItemStack(Items.ARROW),p.getMainHandItem());
            var ca=new net.minecraft.world.entity.projectile.Arrow(level,a,new ItemStack(Items.ARROW),a.getMainHandItem());
            var cb=new net.minecraft.world.entity.projectile.Arrow(level,b,new ItemStack(Items.ARROW),b.getMainHandItem());
            t.assertTrue(!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(shot,a)&&!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(shot,b),"owner arrow skips both copies");
            t.assertTrue(!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(ca,b)&&!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(cb,a)&&!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(ca,p),"copies skip each other and owner");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(ca,enemy),"enemy remains hittable");
            var base=enemy.getHealth();
            t.assertTrue(enemy.hurt(enemy.damageSources().arrow(shot,p),4),"player arrow damage");
            float after=enemy.getHealth();int window=enemy.invulnerableTime;
            t.assertTrue(after<base,"owner hit recorded");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.hurt(ca,enemy,enemy.damageSources().arrow(ca,a),4),"copy one hits during owner cooldown");
            float second=enemy.getHealth();
            t.assertTrue(second<after&&enemy.invulnerableTime==window,"first clone damage without altering native cooldown");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.hurt(cb,enemy,enemy.damageSources().arrow(cb,b),4),"copy two hits during owner cooldown");
            t.assertTrue(enemy.getHealth()<second&&enemy.invulnerableTime==window,"second clone damage without altering native cooldown");
            t.assertTrue(!enemy.hurt(enemy.damageSources().arrow(shot,p),4),"ordinary duplicate still respects native cooldown");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.aim(Vec3.ZERO,new Vec3(32,0,0),3).y>0,"long range arrow uses ballistic compensation");
        }finally{a.discard();b.discard();enemy.discard();p.discard();}
        t.succeed();
    }
    @GameTest(template="empty") public static void winterRegionalAccessoriesRegistry(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.winter.RegionalWinterAccessories.SPECS;var ids=new HashSet<String>();
        t.assertTrue(specs.size()==12,"all twelve regional winter items");
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique winter item "+spec.id());var stack=new ItemStack(org.slavicmyths.winter.RegionalWinterAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.winter.RegionalWinterAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.winter.RegionalWinterAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        t.succeed();
    }
    @GameTest(template="empty") public static void winterRegionalColdAndFrostbite(GameTestHelper t){
        var p=player(t);float base=damage(p,p.damageSources().freeze());
        equip(p,"necklace",0,new ItemStack(item("ice_crystal_necklace")));near(t,damage(p,p.damageSources().freeze()),base*.7,"cold resistance");
        equip(p,"head",0,new ItemStack(item("northern_traveler_headband")));near(t,damage(p,p.damageSources().freeze()),0,"freeze immunity");
        equip(p,"head",0,new ItemStack(item("auka_crown")));near(t,org.slavicmyths.winter.RegionalWinterAccessories.frostDuration(p,120),180,"frost duration");near(t,org.slavicmyths.winter.RegionalWinterAccessories.frostDamage(p,10),13.5,"frost damage");
        equip(p,"necklace",0,new ItemStack(item("eternal_winter_necklace")));near(t,org.slavicmyths.winter.RegionalWinterAccessories.scaleRadius(p,8),10,"ice radius");t.assertTrue(org.slavicmyths.winter.RegionalWinterAccessories.longShot(p),"ice range");
        equip(p,"head",0,ItemStack.EMPTY);equip(p,"necklace",0,ItemStack.EMPTY);
        near(t,org.slavicmyths.winter.RegionalWinterAccessories.frostDuration(p,120),120,"duration after unequip");near(t,org.slavicmyths.winter.RegionalWinterAccessories.scaleRadius(p,8),8,"radius after unequip");
        t.succeed();
    }
    @GameTest(template="empty") public static void trialKeyAndCasketRules(GameTestHelper t){
        var rng=new Random(731);var E=org.slavicmyths.dungeon.TrialRewardRules.Enemy.FINAL;var L=org.slavicmyths.dungeon.TrialRewardRules.Key.LEGENDARY;
        int doubles=0;
        for(int i=0;i<10000;i++){var keys=org.slavicmyths.dungeon.TrialRewardRules.keys(E,0,0,rng);long count=keys.stream().filter(k->k==L).count();t.assertTrue(count>=1&&count<=2,"one or two legendary final keys");if(count==2)doubles++;}
        t.assertTrue(doubles>400&&doubles<600,"5 percent bonus legendary: "+doubles);
        near(t,org.slavicmyths.dungeon.TrialRewardRules.chance(org.slavicmyths.dungeon.TrialRewardRules.Enemy.NORMAL,org.slavicmyths.dungeon.TrialRewardRules.Key.NORMAL,3,0),.0875,"Looting III relative bonus");
        for(var tier:org.slavicmyths.dungeon.TrialRewardRules.Key.values())for(int i=0;i<500;i++){
            var items=org.slavicmyths.dungeon.TrialRewardRules.casket(tier,org.slavicmyths.dungeon.TrialRegionalLoot.DESERT,5,rng);
            t.assertTrue(items.size()>=1&&items.size()<=3,"1 to 3 accessories");t.assertTrue(items.stream().map(x->x.id()).distinct().count()==items.size(),"no duplicates");
            t.assertTrue(items.stream().filter(x->x.rank()==org.slavicmyths.dungeon.TrialRewardRules.Rank.LEGENDARY).count()<=1,"one legendary maximum");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void regionalDesertRegistryAndResistance(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.desert.RegionalDesertAccessories.SPECS;var ids=new HashSet<String>();
        t.assertTrue(specs.size()==16,"all desert accessories");
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique desert item "+spec.id());var stack=new ItemStack(org.slavicmyths.desert.RegionalDesertAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.desert.RegionalDesertAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.desert.RegionalDesertAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.catalogReady("desert"),"all desert catalog IDs registered");
        t.assertTrue(!org.slavicmyths.dungeon.TrialRegionalLoot.ready("desert"),"caskets remain disabled");
        equip(p,"head",0,new ItemStack(item("desert_traveler_headband")));
        var slow=new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,100);
        t.assertTrue(!p.addEffect(slow),"slowness rejected");equip(p,"head",0,ItemStack.EMPTY);
        t.assertTrue(p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,100)),"slow works after unequip");
        p.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        equip(p,"necklace",0,new ItemStack(item("chitin_necklace")));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,100));
        t.assertTrue(p.getEffect(net.minecraft.world.effect.MobEffects.POISON).getDuration()==70,"30% poison duration");
        p.removeEffect(net.minecraft.world.effect.MobEffects.POISON);equip(p,"necklace",0,ItemStack.EMPTY);
        equip(p,"necklace",0,new ItemStack(item("scorching_sun_necklace")));
        near(t,org.slavicmyths.desert.RegionalDesertAccessories.solarRadius(p,5),6.5,"solar radius");
        near(t,org.slavicmyths.desert.RegionalDesertAccessories.solarSkill(p,10),13.5,"solar skill");
        t.succeed();
    }
    @GameTest(template="empty") public static void regionalDesertPoisonAttribution(GameTestHelper t){
        var p=player(t);var level=t.getLevel();level.addNewPlayer(p);
        var target=EntityType.CREEPER.create(level);
        t.assertTrue(target!=null,"poison test target");
        try{
            target.setPos(p.getX()+3,p.getY(),p.getZ());target.setNoAi(true);level.addFreshEntity(target);
            equip(p,"head",0,new ItemStack(item("venom_lord_crown")));
            equip(p,"ring",0,new ItemStack(item("venom_blood_ring")));
            equip(p,"necklace",0,new ItemStack(item("serpent_venom_necklace")));
            var poison=net.minecraft.world.effect.MobEffects.POISON;
            t.assertTrue(target.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison,100),p),"player poison application");
            t.assertTrue(target.getEffect(poison).getDuration()==150,"player poison duration bonus");
            near(t,org.slavicmyths.desert.RegionalDesertAccessories.poisonMultiplier(p,target),1.3*1.35*1.15,"one toxicity level");
            for(int i=1;i<=5;i++)target.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison,100+i*20),p);
            near(t,org.slavicmyths.desert.RegionalDesertAccessories.poisonMultiplier(p,target),1.3*1.35*1.75,"toxicity cap");
            target.setHealth(target.getMaxHealth());target.invulnerableTime=0;
            t.assertTrue(target.hurt(target.damageSources().magic(),1),"native poison damage");
            t.assertTrue(target.getMaxHealth()-target.getHealth()>2,"native poison receives source-tracked bonus");
            equip(p,"head",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);equip(p,"necklace",0,ItemStack.EMPTY);
            near(t,org.slavicmyths.desert.RegionalDesertAccessories.poisonMultiplier(p,target),1,"poison bonus removed");
        }finally{target.discard();p.discard();}
        t.succeed();
    }

    @GameTest(template="empty") public static void regionalSavannaRegistryAndTradeoffs(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.savanna.RegionalSavannaAccessories.SPECS;
        t.assertTrue(specs.size()==14,"all original savanna accessories");
        var ids=new HashSet<String>();
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique savanna item "+spec.id());var stack=new ItemStack(org.slavicmyths.savanna.RegionalSavannaAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.savanna.RegionalSavannaAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.savanna.RegionalSavannaAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        org.slavicmyths.savanna.RegionalSavannaAccessories.refresh(p);
        double health=p.getMaxHealth();
        equip(p,"necklace",0,new ItemStack(item("fragile_might_necklace")));
        org.slavicmyths.savanna.RegionalSavannaAccessories.refresh(p);
        near(t,p.getMaxHealth(),health*.60,"fragile might health");near(t,org.slavicmyths.savanna.RegionalSavannaAccessories.damageBonus(p),1,"fragile might damage");
        equip(p,"necklace",0,ItemStack.EMPTY);org.slavicmyths.savanna.RegionalSavannaAccessories.refresh(p);near(t,p.getMaxHealth(),health,"health restored");
        equip(p,"belt",0,new ItemStack(item("saiga_belt")));
        near(t,org.slavicmyths.savanna.RegionalSavannaAccessories.exhaustion(p,4),3,"25 percent less exhaustion");
        equip(p,"belt",0,ItemStack.EMPTY);
        equip(p,"ring",0,new ItemStack(item("swift_strike_ring")));equip(p,"ring",1,new ItemStack(item("swift_strike_ring")));
        var attr=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
        org.slavicmyths.savanna.RegionalSavannaAccessories.refresh(p);
        near(t,attr.getModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","savanna_attack")).amount(),.20,"duplicate ring not stacked");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.catalogReady("savanna"),"all savanna reward IDs registered");
        t.assertTrue(!org.slavicmyths.dungeon.TrialRegionalLoot.ready("savanna"),"trial rewards stay off");
        t.succeed();
    }

    @GameTest(template="empty") public static void regionalBadlandsRegistryAndDefense(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.badlands.RegionalBadlandsAccessories.SPECS;
        t.assertTrue(specs.size()==16,"all agreed badlands accessories");
        var ids=new HashSet<String>();
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique badlands item "+spec.id());var stack=new ItemStack(org.slavicmyths.badlands.RegionalBadlandsAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.badlands.RegionalBadlandsAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.badlands.RegionalBadlandsAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        org.slavicmyths.badlands.RegionalBadlandsAccessories.refresh(p);
        double hp=p.getMaxHealth();var armor=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        double base=armor.getValue();
        equip(p,"ring",0,new ItemStack(item("malachite_signet")));equip(p,"ring",1,new ItemStack(item("malachite_signet")));
        org.slavicmyths.badlands.RegionalBadlandsAccessories.refresh(p);near(t,armor.getValue(),base+4,"duplicate ring not stacked");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        equip(p,"necklace",0,new ItemStack(item("jasper_necklace")));
        org.slavicmyths.badlands.RegionalBadlandsAccessories.refresh(p);near(t,p.getMaxHealth(),hp+4,"jasper health");
        equip(p,"necklace",0,ItemStack.EMPTY);org.slavicmyths.badlands.RegionalBadlandsAccessories.refresh(p);near(t,p.getMaxHealth(),hp,"health restored");
        equip(p,"belt",0,new ItemStack(item("stone_step_belt")));near(t,org.slavicmyths.badlands.RegionalBadlandsAccessories.physicalReduction(p),.15,"stone step protection");
        equip(p,"belt",0,ItemStack.EMPTY);
        equip(p,"charm",0,new ItemStack(item("mountain_wanderer_charm")));
        near(t,damage(p,p.damageSources().fall()),3,"fall damage reduced 70 percent");
        equip(p,"charm",0,ItemStack.EMPTY);
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.catalogReady("badlands"),"all badlands rewards registered");
        t.assertTrue(!org.slavicmyths.dungeon.TrialRegionalLoot.ready("badlands"),"caskets remain disabled");
        p.discard();t.succeed();
    }

    @GameTest(template="empty") public static void netherProgressionRuneContracts(GameTestHelper t){
        var boots=new ItemStack(Items.DIAMOND_BOOTS);var sword=new ItemStack(Items.DIAMOND_SWORD);var bow=new ItemStack(Items.BOW);
        for(String id:org.slavicmyths.netherboss.NetherProgressionRunes.IDS){
            var rune=new ItemStack(org.slavicmyths.netherboss.NetherProgressionRunes.item(id));
            t.assertTrue(org.slavicmyths.rpg.Runes.rune(rune).equals(id),"registered "+id);
            t.assertTrue(org.slavicmyths.rpg.RuneDefinition.ALL.containsKey(id),"definition "+id);
            t.assertTrue(rune.getRarity()==(id.equals("navya_roots")?Rarity.RARE:Rarity.EPIC),"rarity "+id);
            t.assertTrue(org.slavicmyths.rpg.Runes.compatible(boots,id)==id.equals("navya_roots"),"boots "+id);
            t.assertTrue(org.slavicmyths.rpg.Runes.compatible(sword,id)!=id.equals("navya_roots"),"melee "+id);
            t.assertTrue(!org.slavicmyths.rpg.Runes.compatible(bow,id),"not bow "+id);
            t.assertTrue(org.slavicmyths.rpg.Runes.installationReason(1,2,2,List.of(id),id,true).equals("duplicate_rune"),"no duplicate "+id);
        }
        for(int marks=0;marks<=5;marks++)near(t,org.slavicmyths.netherboss.NetherProgressionRunes.debtBonus(marks),.08*marks,"debt "+marks);
        near(t,org.slavicmyths.netherboss.NetherProgressionRunes.hungerHeal(20,15,20),2,"normal hunger");
        near(t,org.slavicmyths.netherboss.NetherProgressionRunes.hungerHeal(100,15,20),4,"normal cap");
        near(t,org.slavicmyths.netherboss.NetherProgressionRunes.hungerHeal(20,5,20),4,"low health hunger");
        near(t,org.slavicmyths.netherboss.NetherProgressionRunes.hungerHeal(100,5,20),6,"low health cap");
        near(t,.85*(1+org.slavicmyths.netherboss.NetherProgressionRunes.slowCorrection(0)),.925,"half slowness I");
        near(t,.70*(1+org.slavicmyths.netherboss.NetherProgressionRunes.slowCorrection(1)),.85,"half slowness II");
        t.succeed();
    }

    @GameTest(template="empty") public static void sisterRuneContracts(GameTestHelper t){
        var sword=new ItemStack(Items.DIAMOND_SWORD);var axe=new ItemStack(Items.DIAMOND_AXE);var bow=new ItemStack(Items.BOW);
        var crossbow=new ItemStack(Items.CROSSBOW);var shield=new ItemStack(Items.SHIELD);var helmet=new ItemStack(Items.DIAMOND_HELMET);
        var boots=new ItemStack(Items.DIAMOND_BOOTS);
        var ids=org.slavicmyths.sisters.SisterRunes.IDS;
        t.assertTrue(ids.size()==7&&new HashSet<>(ids).size()==7,"seven new runes");
        for(String id:ids){
            var rune=new ItemStack(org.slavicmyths.sisters.SisterRunes.item(id));
            t.assertTrue(org.slavicmyths.rpg.Runes.rune(rune).equals(id),"registered "+id);
            t.assertTrue(org.slavicmyths.rpg.RuneDefinition.ALL.containsKey(id),"definition "+id);
            t.assertTrue(rune.getRarity()==(Set.of("crushing_pressure","icy_fever","fiery_retribution").contains(id)?Rarity.RARE:Rarity.EPIC),"rarity "+id);
            for(var stack:List.of(sword,axe,bow,crossbow,shield,helmet,boots)){
                boolean supported=org.slavicmyths.sisters.SisterRunes.supports(stack,id);
                t.assertTrue(org.slavicmyths.rpg.Runes.compatible(stack,id)==(supported&&org.slavicmyths.rpg.Runes.capacity(stack)>0),"compatibility "+id);
            }
            t.assertTrue(org.slavicmyths.rpg.Runes.installationReason(1,2,2,List.of(id),id,true).equals("duplicate_rune"),"no duplicate "+id);
        }
        t.assertTrue(org.slavicmyths.sisters.SisterRunes.supports(axe,"fracture"),"axe fracture");
        t.assertTrue(!org.slavicmyths.sisters.SisterRunes.supports(sword,"fracture"),"not sword fracture");
        t.assertTrue(org.slavicmyths.sisters.SisterRunes.supports(bow,"icy_fever")&&org.slavicmyths.sisters.SisterRunes.supports(crossbow,"icy_fever"),"ranged fever");
        t.assertTrue(org.slavicmyths.sisters.SisterRunes.supports(shield,"fiery_retribution"),"shield wave");
        t.assertTrue(org.slavicmyths.sisters.SisterRunes.supports(helmet,"cursed_gaze")&&!org.slavicmyths.sisters.SisterRunes.supports(boots,"cursed_gaze"),"helmet gaze");
        t.assertTrue(org.slavicmyths.sisters.SisterRunes.nextFracture(-1)==0&&org.slavicmyths.sisters.SisterRunes.nextFracture(0)==1&&org.slavicmyths.sisters.SisterRunes.nextFracture(1)==2&&org.slavicmyths.sisters.SisterRunes.nextFracture(2)==2,"fracture tiers");
        t.assertTrue(org.slavicmyths.sisters.SisterRunes.belowHarvestThreshold(7,100)&&!org.slavicmyths.sisters.SisterRunes.belowHarvestThreshold(8,100),"strict eight percent threshold");
        t.assertTrue(org.slavicmyths.sisters.TremorRune.ITEM.get().getDefaultInstance().getRarity()==Rarity.EPIC,"original tremor rarity retained");
        t.succeed();
    }
}
