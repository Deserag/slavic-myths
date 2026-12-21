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
    @GameTest(template="empty",timeoutTicks=200) public static void expandedTaleBook(GameTestHelper h){
        var p=player(h,"mage");
        var data=org.slavicmyths.tales.TaleData.get(h.getLevel());
        var before=data.player(p.getUUID()).getCompound("Entries").copy();
        var snapshot=org.slavicmyths.tales.TaleService.snapshot(p);
        var graph=snapshot.getList("Advancements",10);
        var graphIds=new HashSet<String>();var roots=new HashSet<String>();var groups=new HashSet<String>();
        for(var raw:graph){var n=(net.minecraft.nbt.CompoundTag)raw;graphIds.add(n.getString("Id"));groups.add(n.getString("Group"));if(n.getString("Parent").isEmpty())roots.add(n.getString("Id"));}
        h.assertTrue(groups.equals(Set.of("peaceful","exploration","combat","stories","crafting")),"Unexpected advancement groups "+groups);
        h.assertTrue(roots.containsAll(Set.of("slavicmyths:root","slavicmyths:tab_exploration","slavicmyths:tab_combat","slavicmyths:tab_stories","slavicmyths:tab_crafting")),"Missing five tab roots");
        for(var raw:graph){var n=(net.minecraft.nbt.CompoundTag)raw;h.assertTrue(n.getString("Parent").isEmpty()||graphIds.contains(n.getString("Parent")),"Missing displayed parent "+n.getString("Id"));}
        for(String id:List.of("ilya_friendship","dobrynya_nikitich_friendship","alyosha_popovich_friendship","finist_friendship","craft_earth_world","craft_sisters_armor"))h.assertTrue(graphIds.contains("slavicmyths:"+id),"Missing v4 visible achievement "+id);
        System.out.println("ADVANCEMENT_BOOK_GROUPS "+groups+" visible="+graphIds.size()+" roots="+roots.size());
        var catalog=snapshot.getList("Catalog",10);
        var recipes=snapshot.getCompound("Recipes");
        var ids=new HashSet<String>();var items=new HashSet<String>();var entities=new HashSet<String>();
        int pages=0,recipeLinks=0;
        for(var raw:catalog){
            var n=(net.minecraft.nbt.CompoundTag)raw;String id=n.getString("Id");
            h.assertTrue(ids.add(id),"duplicate tale "+id);
            if(!n.getString("Entity").isEmpty())entities.add(n.getString("Entity"));
            if(n.getBoolean("Reference")){
                h.assertTrue(n.getInt("Initial")==1,"reference stage "+id);
                h.assertTrue(!data.promote(p.getUUID(),id,4,0,true),"reference granted personal discovery "+id);
                var list=n.getList("Items",8);h.assertTrue(list.size()<=16,"oversize catalog group");
                if(!list.isEmpty())pages++;
                for(var item:list){String key=item.getAsString();h.assertTrue(items.add(key),"duplicate reference item "+key);h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(key)),"unregistered reference "+key);}
                for(var recipe:n.getList("Recipes",8)){recipeLinks++;h.assertTrue(recipes.contains(recipe.getAsString()),"missing recipe link "+recipe);}
            }
        }
        for(String id:List.of("maslenitsa","kupala","dozhinnik","ice_queen","viy","tryaseya","ant_queen","storm_idol","skarapeya","manual_class_paths","manual_znakharstvo","manual_shipyard","place_malachite_kingdom","place_sun_temple"))h.assertTrue(ids.contains("slavicmyths:"+id),"missing expanded entry "+id);
        for(String id:List.of("znakhar_table","lore_book","shipyard_workbench","perunite_sword"))h.assertTrue(items.contains("slavicmyths:"+id),"missing reference item "+id);
        for(String id:List.of("tsar_pike","zhelva","auka","gneteya","basilisk","morovoy_raven"))h.assertTrue(entities.contains("slavicmyths:"+id),"missing bestiary entry "+id);
        h.assertTrue(pages>30&&recipeLinks>100,"reference index too small");
        h.assertTrue(recipes.contains("slavicmyths:tale_znakhar/coating_poison"),"custom alchemy recipe missing");
        h.assertTrue(data.player(p.getUUID()).getCompound("Entries").equals(before),"reading the catalog changed discoveries");
        var wire=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),p.registryAccess());
        org.slavicmyths.tales.TaleNetwork.Snapshot.CODEC.encode(wire,new org.slavicmyths.tales.TaleNetwork.Snapshot(snapshot,true,true));
        int bytes=wire.readableBytes();
        h.assertTrue(bytes<900000,"Book payload too large "+bytes);
        try{
            var decoded=org.slavicmyths.tales.TaleNetwork.Snapshot.CODEC.decode(wire);
            h.assertTrue(decoded.data().equals(snapshot)&&decoded.open()&&decoded.full()&&!wire.isReadable(),"full book codec roundtrip");
        }finally{wire.release();}
        var delta=new net.minecraft.nbt.CompoundTag();delta.putString("test","incremental update");
        var deltaWire=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),p.registryAccess());
        try{
            org.slavicmyths.tales.TaleNetwork.Snapshot.CODEC.encode(deltaWire,new org.slavicmyths.tales.TaleNetwork.Snapshot(delta,false,false));
            var decoded=org.slavicmyths.tales.TaleNetwork.Snapshot.CODEC.decode(deltaWire);
            h.assertTrue(decoded.data().equals(delta)&&!decoded.open()&&!decoded.full()&&!deltaWire.isReadable(),"delta book codec roundtrip");
        }finally{deltaWire.release();}
        var badWire=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),p.registryAccess());
        try{
            badWire.writeByteArray(new byte[]{1,2,3});badWire.writeBoolean(false);badWire.writeBoolean(false);
            boolean rejected=false;
            try{org.slavicmyths.tales.TaleNetwork.Snapshot.CODEC.decode(badWire);}catch(IllegalArgumentException ex){rejected=true;}
            h.assertTrue(rejected,"malformed compressed book accepted");
        }finally{badWire.release();}
        var oversizedWire=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),p.registryAccess());
        try{
            oversizedWire.writeVarInt(850001);
            boolean rejected=false;
            try{org.slavicmyths.tales.TaleNetwork.Snapshot.CODEC.decode(oversizedWire);}catch(RuntimeException ex){rejected=true;}
            h.assertTrue(rejected,"oversized book packet accepted");
        }finally{oversizedWire.release();}
        System.out.println("TALE_EXPANSION_PASS entries="+ids.size()+" creatures="+entities.size()+" items="+items.size()+" pages="+pages+" recipeLinks="+recipeLinks+" wireBytes="+bytes);
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200) public static void regionalAdvancementContract(GameTestHelper h){
        var p=player(h,"mage");
        var other=player(h,"okhotnik");
        var region=org.slavicmyths.progression.RegionalAdvancements.COMPOSITES;
        var direct=org.slavicmyths.progression.RegionalAdvancements.DIRECT;
        for(var e:direct.entrySet()){
            var key=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",e.getKey());
            h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(key),"Unknown direct boss "+e.getKey());
            h.assertTrue(p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",e.getValue()))!=null,"Missing direct achievement "+e.getValue());
        }
        for(var e:region.entrySet()){
            var key=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",e.getKey());
            var holder=p.server.getAdvancements().get(key);
            h.assertTrue(holder!=null,"Missing composite "+e.getKey());
            h.assertTrue(holder.value().criteria().keySet().equals(new HashSet<>(e.getValue())),"Composite criteria mismatch "+e.getKey());
        }
        var requirements=region.get("conquer_desert");
        var composite=p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","conquer_desert"));
        var progress=p.getAdvancements().getOrStartProgress(composite);
        h.assertTrue(!progress.isDone(),"Fresh composite already completed");
        // Test actual server award dispatch in reverse order, independently of display parents.
        for(int i=requirements.size()-1;i>=0;i--){
            org.slavicmyths.progression.AdvancementMilestones.award(p,requirements.get(i));
            h.assertTrue(progress.isDone()==(i==0),"Composite completed early or failed "+i);
        }
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(other,"conquer_desert"),"Progress leaked to another player");
        p.setGameMode(GameType.CREATIVE);
        org.slavicmyths.progression.RegionalAdvancements.discover(p,"biome/slavicmyths:dead_bog");
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(p,"discover_dead_bog"),"Creative discovery credited");
        p.setGameMode(GameType.SURVIVAL);
        org.slavicmyths.progression.RegionalAdvancements.discover(p,"biome/slavicmyths:dead_bog");
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"discover_dead_bog"),"Survival discovery failed");
        // Exercise the post-death hook using a registered direct marine boss.
        var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","tsar_pike"));
        var entity=type.create(h.getLevel());h.assertTrue(entity instanceof net.minecraft.world.entity.LivingEntity,"Missing pike test fixture");
        var boss=(net.minecraft.world.entity.LivingEntity)entity;boss.setHealth(0);boss.die(p.damageSources().playerAttack(p));
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"victory_tsar_pike"),"Accepted death was not credited");
        var summoned=(net.minecraft.world.entity.LivingEntity)type.create(h.getLevel());summoned.getPersistentData().putBoolean("RuneSummoned",true);summoned.setHealth(0);summoned.die(other.damageSources().playerAttack(other));
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(other,"victory_tsar_pike"),"Summoned boss granted achievement");
        var administrative=(net.minecraft.world.entity.LivingEntity)type.create(h.getLevel());administrative.setHealth(0);administrative.die(administrative.damageSources().genericKill());
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(other,"victory_tsar_pike"),"Administrative death granted achievement");
        // Newly registered End boss: the actual death transition, not inventory or a direct award.
        var starType=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","stargazer"));
        var star=(net.minecraft.world.entity.LivingEntity)starType.create(h.getLevel());
        h.assertTrue(star!=null,"Missing Stargazer fixture");
        star.setHealth(0);star.die(p.damageSources().playerAttack(p));
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"victory_stargazer"),"Stargazer death was not credited");
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(p,"conquer_end"),"End composite completed early");
        org.slavicmyths.progression.AdvancementMilestones.award(p,"victory_lighthouse_guardian");
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"conquer_end"),"End composite failed");
        var starSummon=(net.minecraft.world.entity.LivingEntity)starType.create(h.getLevel());
        starSummon.getPersistentData().putBoolean("RuneSummoned",true);
        starSummon.setHealth(0);starSummon.die(other.damageSources().playerAttack(other));
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(other,"victory_stargazer"),"Summoned Stargazer credited");
        org.slavicmyths.progression.RegionalAdvancements.discover(p,"structure/slavicmyths:star_observatory");
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"discover_star_observatory"),"Observatory discovery routing failed");
        System.out.println("REGIONAL_NATIVE_PASS direct="+direct.size()+" composites="+region.size());
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200) public static void craftAndClassAchievementContract(GameTestHelper h){
        var p=player(h,"mage");var q=player(h,"druzhinnik");
        var holder=p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","farm_all_crops"));
        var progress=p.getAdvancements().getOrStartProgress(holder);
        org.slavicmyths.progression.RegionalAdvancements.criterion(p,"farm_all_crops","rye_crop");
        org.slavicmyths.progression.RegionalAdvancements.criterion(p,"farm_all_crops","rye_crop");
        h.assertTrue(!progress.isDone()&&progress.getPercent()>0&&progress.getPercent()<.10f,"Repeated harvest inflated distinct criterion");
        for(var raw:org.slavicmyths.tales.TaleService.advancements(p)){var n=(net.minecraft.nbt.CompoundTag)raw;if(n.getString("Id").equals("slavicmyths:farm_all_crops"))h.assertTrue(n.getInt("CriteriaDone")==1&&n.getInt("CriteriaTotal")==12,"Book criterion counter");}
        for(String key:holder.value().criteria().keySet())org.slavicmyths.progression.RegionalAdvancements.criterion(p,"farm_all_crops",key);
        h.assertTrue(progress.isDone(),"Complete crop set not credited");
        org.slavicmyths.progression.RegionalAdvancements.craftedZnakhar(p,"coating_frost_3");
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"znakhar_poison_iii")&&!org.slavicmyths.progression.Knowledge.knows(p,"znakhar_all_poisons"),"Poison milestones");
        for(String key:List.of("poison","paralysis","weakness","necrotic","sleep","mor","bleed","exhaustion","frost"))org.slavicmyths.progression.RegionalAdvancements.craftedZnakhar(p,"coating_"+key+"_3");
        h.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"znakhar_all_poisons"),"All poison recipes did not complete");
        var d=ClassState.data(q);var root=ClassCatalog.current(d);String first=root.skills().getFirst();
        d.putInt("Points",1);h.assertTrue(ClassState.learn(q,first)&&org.slavicmyths.progression.Knowledge.knows(q,"learn_first_skill"),"Survival learning hook");
        var next=ClassCatalog.next(d).getFirst();d.putInt("Level",10);
        h.assertTrue(ClassState.advance(q,next.id())&&org.slavicmyths.progression.Knowledge.knows(q,"class_ii"),"Survival promotion hook");
        q.setGameMode(GameType.CREATIVE);
        h.assertTrue(ClassState.advance(q,ClassCatalog.nodes("druzhinnik").stream().filter(n->n.stage()==5).findFirst().orElseThrow().id()),"Creative test promotion failed");
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(q,"class_v"),"Creative class achievement");
        // Exercise result-specific callbacks without awarding from item possession.
        var registry=net.minecraft.core.registries.BuiltInRegistries.ITEM;
        var dragon=p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","craft_dragon_armor"));
        var dragonProgress=p.getAdvancements().getOrStartProgress(dragon);
        org.slavicmyths.progression.RegionalAdvancements.craftedDragonArmor(p,new net.minecraft.world.item.ItemStack(registry.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","three_breath_crossbow"))));
        h.assertTrue(dragonProgress.getPercent()==0F,"Shared crossbow recipe credited dragon armor");
        for(String suffix:List.of("helmet","chestplate","leggings","boots")){
            var piece=new net.minecraft.world.item.ItemStack(registry.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","dragon_"+suffix)));
            org.slavicmyths.progression.RegionalAdvancements.craftedDragonArmor(q,piece);
            org.slavicmyths.progression.RegionalAdvancements.craftedDragonArmor(p,piece);
            org.slavicmyths.progression.RegionalAdvancements.craftedDragonArmor(p,piece);
            h.assertTrue(dragonProgress.isDone()==suffix.equals("boots"),"Dragon collection completed at wrong criterion");
        }
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(q,"craft_dragon_armor"),"Creative dragon armor credited");
        var poloz=p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","craft_poloz_armor"));
        var polozProgress=p.getAdvancements().getOrStartProgress(poloz);
        for(String suffix:List.of("helmet","chestplate","leggings","boots")){
            var piece=new net.minecraft.world.item.ItemStack(registry.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","poloz_"+suffix)));
            org.slavicmyths.progression.RegionalAdvancements.upgradedPolozArmor(q,piece);
            org.slavicmyths.progression.RegionalAdvancements.upgradedPolozArmor(p,piece);
            org.slavicmyths.progression.RegionalAdvancements.upgradedPolozArmor(p,piece);
            h.assertTrue(polozProgress.isDone()==suffix.equals("boots"),"Poloz collection completed at wrong criterion");
        }
        h.assertTrue(!org.slavicmyths.progression.Knowledge.knows(q,"craft_poloz_armor"),"Creative Poloz armor credited");
        System.out.println("CRAFT_CLASS_ADVANCEMENT_PASS");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200) public static void firstSlotIntent(GameTestHelper h){
        for(String base:ClassDefinitions.SELECTABLE_BASES){
            var p=player(h,base);
            String skill=ClassCatalog.current(ClassState.data(p)).skills().getFirst();
            h.assertTrue(ClassState.learn(p,skill)&&ClassState.equip(p,skill,0),"Learn and equip first active: "+base);
            h.assertTrue(ClassState.data(p).getString("Active0").equals(skill),"First slot persistence: "+base);
            net.minecraft.world.entity.monster.Zombie target=null;
            if(base.equals("druzhinnik")){
                p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                p.setYRot(0);p.setXRot(0);
                target=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
                h.assertTrue(target!=null,"Missing melee test target");
                target.setNoAi(true);target.setNoGravity(true);
                target.moveTo(p.getX(),p.getY(),p.getZ()+2,0,0);
                target.setTarget(p);
                h.getLevel().addFreshEntity(target);
            }
            var intent=new ClassNetwork.Intent(ClassNetwork.ACTIVATE,"",0);
            h.assertTrue(ClassNetwork.handle(p,intent),"First slot server intent rejected: "+base);
            long cooldown=ClassState.remaining(p,skill);
            h.assertTrue(cooldown>0,"First slot did not start cooldown: "+base);
            p.getPersistentData().remove("ClassSkillRequest0Until");
            h.assertTrue(!ClassNetwork.handle(p,intent)&&ClassState.remaining(p,skill)==cooldown,"Cooldown rejection changed state: "+base);
            if(target!=null)target.discard();
        }
        h.succeed();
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
