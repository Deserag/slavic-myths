package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.znakharstvo.*;
import org.slavicmyths.ritual.*;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.posad.PosadPopulationPlan.Role;
import org.slavicmyths.posad.PosadTradeCatalog;
import org.slavicmyths.industry.ChudTools;
import org.slavicmyths.content.runes.tools.ToolRuneRules;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class CivilSystemsQA {
    private static ServerPlayer player(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"CivilQA"));
        p.getInventory().clearContent();p.getInventory().selected=0;p.getAbilities().instabuild=false;
        p.removeAllEffects();p.setHealth(p.getMaxHealth());
        var pos=t.absolutePos(new BlockPos(1,2,1));p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+.5);
        return p;
    }
    private static void held(ServerPlayer p,Item item,int count){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item,count));}
    private static int count(ServerPlayer p,Item item){return p.getInventory().countItem(item);}
    private static int index(String id,boolean catalyst){
        var list=ZnakharRecipes.all();
        for(int i=0;i<list.size();i++)if(list.get(i).id().equals(id)&&(!list.get(i).catalysts().isEmpty())==catalyst)return i;
        throw new AssertionError("Missing recipe "+id);
    }
    private static ZnakharMenu menu(GameTestHelper t,ServerPlayer p){
        var pos=t.absolutePos(new BlockPos(1,1,1));
        t.getLevel().setBlockAndUpdate(pos,ZnakharContent.TABLE.get().defaultBlockState());
        return new ZnakharMenu(42,p.getInventory(),pos);
    }
    @GameTest(template="empty")
    public static void herbalRecipesResolveWithoutCombatItems(GameTestHelper t){
        int seen=0;var resultIds=new HashSet<String>();
        for(var r:ZnakharRecipes.all()){
            String id=r.id();
            if(!(id.endsWith("_base")||id.endsWith("_extract")||id.endsWith("_powder")||id.startsWith("bandage_")||id.startsWith("decoction_")||id.startsWith("vitality_")))continue;
            t.assertTrue(ZnakharRecipes.valid(r),"Invalid healing recipe "+id);
            t.assertTrue(!r.result().isEmpty()&&r.count()<=r.result().getMaxStackSize(),"Invalid result "+id);
            for(var part:r.input())t.assertTrue(part.count()>0&&!part.stack().isEmpty(),"Invalid input "+id+" "+part.id());
            for(var part:r.catalysts())t.assertTrue(part.count()>0&&!part.stack().isEmpty(),"Invalid catalyst "+id+" "+part.id());
            resultIds.add(id);seen++;
        }
        t.assertTrue(seen>=25&&resultIds.size()>=20,"Unexpectedly incomplete medicinal coverage");
        System.out.println("CIVIL_QA herbal recipes="+seen+" outputs="+resultIds.size());t.succeed();
    }
    @GameTest(template="empty")
    public static void herbalTableConsumesAndRejectsRepeat(GameTestHelper t){
        var p=player(t);var m=menu(t,p);int i=index("bone_powder",false);
        held(p,Items.BONE,1);
        t.assertTrue(m.clickMenuButton(p,ZnakharMenu.SELECT_RECIPE+i)&&m.ready(),"Could not fill bone recipe");
        t.assertTrue(m.clickMenuButton(p,0),"Craft rejected");
        t.assertTrue(m.getSlot(13).getItem().is(ZnakharContent.item("bone_powder"))&&m.getSlot(13).getItem().getCount()==2,"Wrong output");
        t.assertTrue(count(p,Items.BONE)==0&&!m.clickMenuButton(p,0),"Repeated craft without input");
        t.assertTrue(m.getSlot(13).getItem().getCount()==2,"Duplicated result");
        m.quickMoveStack(p,13);t.assertTrue(count(p,ZnakharContent.item("bone_powder"))==2&&m.getSlot(13).getItem().isEmpty(),"Output transfer mismatch");
        m.removed(p);p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void herbalTableDamagesCatalystExactlyOnce(GameTestHelper t){
        var p=player(t);var m=menu(t,p);int i=index("herbal_powder",true);
        var r=ZnakharRecipes.all().get(i);int slot=0;
        for(var part:r.input())p.getInventory().setItem(slot++,part.stack());
        p.getInventory().setItem(slot,new ItemStack(Items.SHEARS));
        t.assertTrue(m.clickMenuButton(p,ZnakharMenu.SELECT_RECIPE+i)&&m.ready(),"Catalyst recipe unavailable");
        t.assertTrue(m.clickMenuButton(p,0),"Catalyst craft rejected");
        int tools=0,damage=0;
        for(int s=9;s<13;s++){var stack=m.getSlot(s).getItem();if(stack.is(Items.SHEARS)){tools+=stack.getCount();damage+=stack.getDamageValue();}}
        t.assertTrue(tools==1&&damage==1,"Catalyst lost, duplicated or not damaged");
        t.assertTrue(!m.clickMenuButton(p,0)&&m.getSlot(13).getItem().getCount()==2,"Repeat produced extra powder");
        m.removed(p);p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void healingAndCleanseConsumeOnlyOnSuccessfulUse(GameTestHelper t){
        var p=player(t);var heal=ZnakharContent.item("bandage_heal");
        held(p,heal,2);heal.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,heal)==2&&!p.getCooldowns().isOnCooldown(heal),"Full-health use must not consume or start cooldown");
        p.setHealth(8);heal.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        t.assertTrue(p.getHealth()==14&&count(p,heal)==1,"Healing amount or consumption");
        heal.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        t.assertTrue(p.getHealth()==14&&count(p,heal)==1,"Cooldown did not stop repeated use");
        var cleanse=ZnakharContent.item("decoction_cleanse");
        p.addEffect(new MobEffectInstance(MobEffects.WITHER,200));
        held(p,cleanse,1);cleanse.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,cleanse)==1&&p.hasEffect(MobEffects.WITHER)&&count(p,ZnakharContent.item("clay_vessel"))==0&&!p.getCooldowns().isOnCooldown(cleanse),"No eligible debuff: no consumption or free vessel");
        p.addEffect(new MobEffectInstance(MobEffects.POISON,200));
        cleanse.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        t.assertTrue(!p.hasEffect(MobEffects.POISON)&&p.hasEffect(MobEffects.WITHER),"Cleanse removed wrong effects");
        t.assertTrue(count(p,cleanse)==0&&count(p,ZnakharContent.item("clay_vessel"))==1,"Clay vessel return or consumption incorrect");
        p.removeAllEffects();p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void weakerVitalityCannotConsumeOrReplaceStrongEffect(GameTestHelper t){
        var p=player(t);var strong=ZnakharContent.item("vitality_4_4");var weak=ZnakharContent.item("vitality_1_1");
        held(p,strong,1);strong.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        var effect=p.getEffect(MobEffects.HEALTH_BOOST);
        t.assertTrue(effect!=null&&effect.getAmplifier()==3&&effect.getDuration()==28800,"Wrong top vitality effect");
        t.assertTrue(count(p,strong)==0&&count(p,ZnakharContent.item("clay_vessel"))==1,"Strong potion did not return exactly one clay vessel");
        // Preserve the returned container if Inventory.add reused the emptied hand slot.
        // Overwriting that slot with the weaker potion would make the test itself lose the clay vessel.
        if(p.getMainHandItem().is(ZnakharContent.item("clay_vessel"))){
            t.assertTrue(p.getInventory().getItem(1).isEmpty(),"Fixture vessel destination not empty");
            p.getInventory().setItem(1,p.getMainHandItem().copy());p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        }
        held(p,weak,1);weak.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,weak)==1&&p.getEffect(MobEffects.HEALTH_BOOST).getAmplifier()==3&&count(p,ZnakharContent.item("clay_vessel"))==1,"Weaker effect consumed or replaced strong effect");
        p.removeAllEffects();p.getInventory().clearContent();t.succeed();
    }

    @GameTest(template="empty")
    public static void znakharAllRecipesAndVitalityTiers(GameTestHelper t){
        var recipes=ZnakharRecipes.all();var outputs=new HashSet<String>();
        t.assertTrue(recipes.size()==104,"Expected 104 recipe variants");
        for(var r:recipes){
            t.assertTrue(ZnakharRecipes.valid(r)&&r.count()>0&&r.count()<=r.result().getMaxStackSize(),"Invalid result "+r.id());
            outputs.add(r.id());
            for(var part:r.input())t.assertTrue(part.count()>0&&!part.id().equals("minecraft:glass_bottle")&&!part.stack().isEmpty(),"Invalid input "+r.id()+" "+part.id());
            for(var part:r.catalysts())t.assertTrue(part.count()>0&&!part.stack().isEmpty(),"Invalid catalyst "+r.id());
        }
        t.assertTrue(outputs.size()==93,"Unexpected output coverage");
        var p=player(t);int[] duration={3600,7200,14400,28800};
        for(int power=1;power<=4;power++)for(int time=1;time<=4;time++){
            p.removeAllEffects();p.getInventory().clearContent();
            var dose=ZnakharContent.item("vitality_"+power+"_"+time);
            held(p,dose,2);dose.use(t.getLevel(),p,InteractionHand.MAIN_HAND);
            var active=p.getEffect(MobEffects.HEALTH_BOOST);
            t.assertTrue(active!=null&&active.getAmplifier()==power-1&&active.getDuration()==duration[time-1],"Vitality tier "+power+"/"+time);
            t.assertTrue(count(p,dose)==1&&count(p,ZnakharContent.item("clay_vessel"))==1,"Exactly one dose and vessel "+power+"/"+time);
        }
        p.removeAllEffects();p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void znakharAllCoatingTiersAndNoOverwrite(GameTestHelper t){
        var p=player(t);var level=t.getLevel();int[] hits={10,25,50};long[] ticks={3600,7200,14400};
        for(String kind:List.of("poison","paralysis","weakness","necrotic","sleep","mor","bleed","exhaustion","frost"))for(int tier=1;tier<=3;tier++){
            var coating=ZnakharContent.item("coating_"+kind+(tier==1?"":"_"+tier));
            var weapon=new ItemStack(Items.IRON_SWORD);
            p.setItemInHand(InteractionHand.OFF_HAND,weapon);held(p,coating,2);
            coating.use(level,p,InteractionHand.MAIN_HAND);
            var data=weapon.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getCompound("SlavicZnakharCoating");
            t.assertTrue(data.getString("Kind").equals(kind)&&data.getInt("Hits")==hits[tier-1]&&data.getLong("Until")-level.getServer().overworld().getGameTime()==ticks[tier-1],"Coating tier "+kind+"/"+tier);
            t.assertTrue(count(p,coating)==1,"Coating consumption "+kind+"/"+tier);
            for(int i=0;i<20;i++)p.getCooldowns().tick();
            coating.use(level,p,InteractionHand.MAIN_HAND);
            t.assertTrue(count(p,coating)==1&&!p.getCooldowns().isOnCooldown(coating),"Existing coating overwritten or wasted "+kind+"/"+tier);
            t.assertTrue(weapon.copy().getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getCompound("SlavicZnakharCoating").equals(data),"Coating state lost on stack copy");
        }
        p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void znakharStaffCapacityAndNoWaste(GameTestHelper t){
        var p=player(t);var level=t.getLevel();var hand=InteractionHand.MAIN_HAND;
        var staff=ZnakharContent.item("staff_heal");var refill=ZnakharContent.item("charge_heal");held(p,staff,1);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(refill,12));
        staff.use(level,p,hand);
        t.assertTrue(p.getOffhandItem().getCount()==2,"Staff capacity is ten");
        staff.use(level,p,hand);
        t.assertTrue(p.getOffhandItem().getCount()==2,"Full staff must not consume refills");
        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        staff.use(level,p,hand);
        t.assertTrue(!p.getCooldowns().isOnCooldown(staff),"Full-health staff must not start cooldown");
        var stack=p.getMainHandItem();
        t.assertTrue(stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getInt("SlavicZnakharCharges")==10,"Full-health staff must keep charge");
        p.setHealth(8);staff.use(level,p,hand);
        t.assertTrue(p.getHealth()==14&&p.getCooldowns().isOnCooldown(staff),"Actual staff heal and cooldown");
        t.assertTrue(stack.copy().getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getInt("SlavicZnakharCharges")==9,"One charge spent and survives stack copy");
        p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void znakharRedundantBuffsDoNotConsume(GameTestHelper t){
        var p=player(t);var level=t.getLevel();
        var guard=ZnakharContent.item("decoction_guard");
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,3000,1));
        held(p,guard,2);guard.use(level,p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,guard)==2&&count(p,ZnakharContent.item("clay_vessel"))==0&&!p.getCooldowns().isOnCooldown(guard),"Stronger guard must not waste dose");
        var swift=ZnakharContent.item("bandage_swift");
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,1000,1));
        held(p,swift,2);swift.use(level,p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,swift)==1&&p.hasEffect(MobEffects.DIG_SPEED)&&p.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier()==1,"Mixed buff should apply useful half only");
        var food=ZnakharContent.item("bandage_food");p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(20F);
        held(p,food,2);food.use(level,p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,food)==2&&!p.getCooldowns().isOnCooldown(food),"Fully saturated food must not be wasted");
        p.removeAllEffects();p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void firstRitualWrongOrderAndExactReward(GameTestHelper t){
        var p=player(t);var pos=t.absolutePos(new BlockPos(1,1,1));
        t.getLevel().setBlockAndUpdate(pos,ModBlocks.ALTAR.get().defaultBlockState());
        var altar=(AltarTileEntity)t.getLevel().getBlockEntity(pos);
        t.assertTrue(altar!=null&&altar.getStep()==0,"Altar missing");
        held(p,Items.DIAMOND,2);altar.offer(p,InteractionHand.MAIN_HAND);
        t.assertTrue(altar.getStep()==0&&count(p,Items.DIAMOND)==2,"Invalid first ingredient consumed");
        for(int i=0;i<FirstRitual.STEPS;i++){
            var item=FirstRitual.ingredient(i);held(p,item,2);altar.offer(p,InteractionHand.MAIN_HAND);
            t.assertTrue(count(p,item)==1,"Wrong consumed amount step "+i);
            t.assertTrue(altar.getStep()==(i+1)%FirstRitual.STEPS,"Wrong step "+i);
            if(i==0){held(p,Items.DIAMOND,1);altar.offer(p,InteractionHand.MAIN_HAND);t.assertTrue(altar.getStep()==1&&count(p,Items.DIAMOND)==1,"Out-of-order ingredient changed ritual");}
        }
        t.assertTrue(count(p,FirstRitual.result().getItem())==1,"Ritual reward missing or duplicate");
        held(p,Items.DIAMOND,1);altar.offer(p,InteractionHand.MAIN_HAND);
        t.assertTrue(count(p,FirstRitual.result().getItem())==1,"Repeat without inputs gave reward");
        p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void posadCivilianTradesAndExhaustedOffers(GameTestHelper t){
        var registry=t.getLevel().registryAccess();int seen=0;
        for(var role:List.of(Role.CIVILIAN,Role.FARMER,Role.MUSHROOM_GROWER,Role.HERBALIST,Role.COOK,Role.STOREKEEPER)){
            var ids=new IdentityHashMap<MerchantOffer,String>();
            var offers=PosadTradeCatalog.create(role,1,Map.of(),ids,registry);
            t.assertTrue(!offers.isEmpty()&&offers.size()==ids.size(),"Missing or duplicate trade ids "+role);
            for(var offer:offers){
                seen++;var a=offer.getCostA().copy();var b=offer.getCostB().copy();
                t.assertTrue(!a.isEmpty()&&!offer.getResult().isEmpty()&&offer.getMaxUses()>0,"Invalid trade "+ids.get(offer));
                var shortA=a.copy();shortA.shrink(1);
                t.assertTrue(!offer.take(shortA,b.copy()),"Insufficient payment accepted "+ids.get(offer));
                var paidA=a.copy();var paidB=b.copy();
                t.assertTrue(offer.take(paidA,paidB)&&paidA.isEmpty()&&paidB.isEmpty(),"Exact payment failed "+ids.get(offer));
            }
            var first=offers.getFirst();String key=ids.get(first);
            var rebuilt=PosadTradeCatalog.create(role,1,Map.of(key,first.getMaxUses()),ids,registry);
            var exhausted=rebuilt.stream().filter(x->key.equals(ids.get(x))).findFirst().orElseThrow();
            t.assertTrue(exhausted.isOutOfStock()&&exhausted.getUses()==exhausted.getMaxUses(),"Spent trade uses not restored "+key);
        }
        t.assertTrue(seen>=6,"No civilian economy coverage");
        System.out.println("CIVIL_QA tier-one offers="+seen);t.succeed();
    }
    @GameTest(template="empty")
    public static void posadTierBoundaries(GameTestHelper t){
        for(var role:List.of(Role.FARMER,Role.HERBALIST,Role.COOK,Role.STOREKEEPER)){
            int[] xp={0,9,10,69,70,149,150,249,250,10000},expected={1,1,2,2,3,3,4,4,5,5};
            for(int i=0;i<xp.length;i++)t.assertTrue(PosadTradeCatalog.tier(role,xp[i])==expected[i],"Tier boundary "+role+" "+xp[i]);
        }
        for(var role:List.of(Role.CIVILIAN,Role.POSADNIK))t.assertTrue(PosadTradeCatalog.tier(role,10000)==1,"Fixed role leveled");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void chudToolModesPreserveDurabilityAndEnchantments(GameTestHelper t){
        var p=player(t);var w=t.getLevel();var fortune=w.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.FORTUNE).orElseThrow();
        var silk=w.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.SILK_TOUCH).orElseThrow();
        held(p,ChudTools.PICKAXE.get(),1);var s=p.getMainHandItem();s.setDamageValue(123);s.enchant(fortune,3);
        t.assertTrue(s.getItem().getEnchantmentLevel(s,fortune)==3&&s.getItem().getEnchantmentLevel(s,silk)==0,"Initial mode");
        p.setShiftKeyDown(true);s.getItem().use(w,p,InteractionHand.MAIN_HAND);s=p.getMainHandItem();
        t.assertTrue(ChudTools.silk(s)&&s.getItem().getEnchantmentLevel(s,fortune)==0&&s.getItem().getEnchantmentLevel(s,silk)==1&&s.getDamageValue()==123,"Silk mode leaked Fortune or durability");
        s.getItem().use(w,p,InteractionHand.MAIN_HAND);s=p.getMainHandItem();
        t.assertTrue(!ChudTools.silk(s)&&s.getItem().getEnchantmentLevel(s,fortune)==3&&s.getDamageValue()==123,"Fortune restoration failed");
        held(p,ChudTools.AXE.get(),1);p.getMainHandItem().setDamageValue(77);
        for(var expected:List.of(ChudTools.MULTI_PICK.get(),ChudTools.SHOVEL.get(),ChudTools.AXE.get())){
            p.getMainHandItem().getItem().use(w,p,InteractionHand.MAIN_HAND);
            t.assertTrue(p.getMainHandItem().is(expected)&&p.getMainHandItem().getCount()==1&&p.getMainHandItem().getDamageValue()==77,"Tool conversion lost identity/durability");
        }
        p.setShiftKeyDown(false);p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void chudMiningPlaneAllSixFaces(GameTestHelper t){
        var origin=new BlockPos(13,71,-9);
        for(var face:Direction.values()){
            var plane=ToolRuneRules.plane(origin,face,3);
            t.assertTrue(plane.size()==9&&new HashSet<>(plane).size()==9&&plane.contains(origin),"Not nine unique cells "+face);
            for(var pos:plane){
                int dx=pos.getX()-origin.getX(),dy=pos.getY()-origin.getY(),dz=pos.getZ()-origin.getZ();
                t.assertTrue(Math.abs(dx)<=1&&Math.abs(dy)<=1&&Math.abs(dz)<=1,"Outside radius");
                t.assertTrue(switch(face.getAxis()){case X->dx==0;case Y->dy==0;case Z->dz==0;},"Wrong plane "+face);
            }
        }
        t.succeed();
    }
}
