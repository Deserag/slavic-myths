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
}
