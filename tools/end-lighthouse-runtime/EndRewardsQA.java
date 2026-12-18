package org.slavicmyths.hellqa;

import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.content.weapons.end.*;
import org.slavicmyths.content.weapons.academy.*;
import org.slavicmyths.content.armor.end.EndArmor;
import org.slavicmyths.content.runes.end.EndRunes;
import org.slavicmyths.entity.boss.end.academy.*;
import org.slavicmyths.entity.boss.end.koschei.*;
import org.slavicmyths.entity.boss.end.sirin.SirinContent;
import org.slavicmyths.entity.boss.end.stargazer.StargazerContent;
import org.slavicmyths.entity.boss.end.whale.WhaleContent;
import org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsContent;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class EndRewardsQA {
    private static final class Connection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        Connection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class Listener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        Listener(ServerPlayer p){super(p.getServer(),new Connection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener l){}
    }
    private static ServerPlayer player(GameTestHelper t){
        var w=t.getLevel();var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"EndRewardQA"),ClientInformation.createDefault());
        p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);
        p.moveTo(t.absoluteVec(new net.minecraft.world.phys.Vec3(1,2,1)));return p;
    }
    private static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));}
    private static int count(LivingDropsEvent e,Item i){return e.getDrops().stream().filter(d->d.getItem().is(i)).mapToInt(d->d.getItem().getCount()).sum();}
    private static LivingDropsEvent event(LivingEntity b,ServerPlayer p){return new LivingDropsEvent(b,p.serverLevel().damageSources().playerAttack(p),new ArrayList<>(),true);}
    private static LivingEntity boss(GameTestHelper t,EntityType<?> type){
        var b=(LivingEntity)type.create(t.getLevel());t.assertTrue(b!=null,"missing boss "+type);b.setHealth(0);return b;
    }
    @GameTest(template="empty")
    public static void needleRecipeRequiresEveryIngredient(GameTestHelper t){
        var w=t.getLevel();
        var recipe=(ShapelessRecipe)w.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("slavicmyths","koschei_death_needle")).orElseThrow().value();
        var ids=List.of("slavicmyths:ancient_serpent_steel","slavicmyths:gorynych_scale","slavicmyths:deep_sea_serpent_scale","slavicmyths:morovoy_fire_zmey_bone","minecraft:dragon_breath","slavicmyths:koschei_primordial_dragon_fragment");
        var stacks=new ArrayList<ItemStack>(Collections.nCopies(9,ItemStack.EMPTY));
        for(int i=0;i<ids.size();i++){var it=item(ids.get(i));t.assertTrue(it!=Items.AIR,"missing registry "+ids.get(i));stacks.set(i,new ItemStack(it));}
        var input=CraftingInput.of(3,3,stacks);
        t.assertTrue(recipe.matches(input,w),"complete needle recipe rejected");
        var result=recipe.assemble(input,w.registryAccess());t.assertTrue(result.is(KoscheiContent.NEEDLE.get())&&result.getCount()==1,"incorrect needle result");
        for(int i=0;i<ids.size();i++){
            var missing=new ArrayList<>(stacks);missing.set(i,ItemStack.EMPTY);
            t.assertTrue(!recipe.matches(CraftingInput.of(3,3,missing),w),"missing ingredient accepted "+ids.get(i));
            missing.set(i,new ItemStack(Items.DIRT));t.assertTrue(!recipe.matches(CraftingInput.of(3,3,missing),w),"incorrect substitute accepted "+ids.get(i));
        }
        var remainder=recipe.getRemainingItems(input);
        t.assertTrue(remainder.size()==input.size(),"incorrect remainder slot count");
        for(int i=0;i<remainder.size();i++){
            var stack=remainder.get(i);
            if(i==ids.indexOf("minecraft:dragon_breath")){
                t.assertTrue(stack.is(Items.GLASS_BOTTLE)&&stack.getCount()==1,"dragon breath must return exactly one empty bottle");
            }else{
                t.assertTrue(stack.isEmpty(),"unexpected retained ingredient in slot "+i+": "+stack);
            }
        }
        System.out.println("END_REWARDS_NEEDLE_PASS six registry ingredients, 12 rejection cases, output and remainder");
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void distinctEndBossesCanRewardSamePlayer(GameTestHelper t){
        var p=player(t);var types=List.of(SirinContent.TYPE.get(),StargazerContent.TYPE.get(),WhaleContent.TYPE.get(),ChernorizetsContent.TYPE.get());
        var weapons=List.of(EndWeaponSpec.GRIMOIRE,EndWeaponSpec.ASTROLABE,EndWeaponSpec.ORGAN,EndWeaponSpec.CHAIN);
        var materials=List.of("end_dream_page","end_star_core","end_whale_resonance","end_oblivion_seal");
        var runes=List.of("eternal_sleep_v","constellations_v","sky_resonance_v","oblivion_v");
        for(int i=0;i<types.size();i++){
            int weapon=0,rune=0;
            for(int n=0;n<64;n++){
                var b=boss(t,types.get(i));b.getRandom().setSeed(7103L+n*109L+i*10007L);
                var e=event(b,p);EndWeaponLoot.drop(e);
                t.assertTrue(count(e,EndWeapons.material(materials.get(i)))==2,"guaranteed material missing from distinct boss "+i+"/"+n);
                int a=count(e,EndWeapons.item(weapons.get(i))),r=count(e,EndRunes.item(runes.get(i)));
                t.assertTrue(a<=1&&r<=1,"multiple rare rewards in one event");
                if(n==0)t.assertTrue(a==1,"first eligible weapon was not guaranteed "+i);
                weapon+=a;rune+=r;
                b.discard();
            }
            t.assertTrue(weapon>0&&weapon<64&&rune>0&&rune<64,"rare reward never drops or always drops "+i);
            var independent=player(t);var firstBoss=boss(t,types.get(i));
            try{var firstEvent=event(firstBoss,independent);EndWeaponLoot.drop(firstEvent);t.assertTrue(count(firstEvent,EndWeapons.item(weapons.get(i)))==1,"second player did not get independent first guarantee "+i);}finally{firstBoss.discard();}
            System.out.println("END_REWARDS_REPEAT boss="+types.get(i)+" kills=64 materials=128 weapons="+weapon+" runes="+rune);
        }
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void academyRewardsRepeatAcrossInstances(GameTestHelper t){
        var p=player(t);var types=List.of(MagisterContent.TYPE.get(),MentorContent.TYPE.get(),BookwormContent.TYPE.get(),DreamEaterContent.TYPE.get(),ArchalchemistContent.TYPE.get(),VoidArchitectContent.TYPE.get());
        var specs=List.of(AcademyWeaponSpec.REALITY,AcademyWeaponSpec.MENTOR,AcademyWeaponSpec.ARCHIVE,AcademyWeaponSpec.DREAM,AcademyWeaponSpec.ALCHEMY,AcademyWeaponSpec.RING);
        var seals=List.of("reality","mentor","archive","dream","alchemy","architect");
        for(int i=0;i<types.size();i++)for(int n=0;n<2;n++){
            var b=boss(t,types.get(i));var e=event(b,p);AcademyRewardLoot.drop(e);
            t.assertTrue(count(e,AcademyRewards.item(specs.get(i)))==1&&count(e,EndArmor.seal(seals.get(i)))==2,"Academy repeat reward missing "+i+"/"+n);b.discard();
        }
        for(int n=0;n<2;n++){var b=boss(t,PrimordialMorContent.TYPE.get());var e=event(b,p);AcademyRewardLoot.drop(e);
            for(var armor:AcademyRewards.armor())t.assertTrue(count(e,armor)==1,"final armor missing "+armor);b.discard();}
        System.out.println("END_REWARDS_ACADEMY_REPEAT_PASS 14 distinct boss instances");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void rewardGuards(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var fake=FakePlayerFactory.get(w,new GameProfile(UUID.randomUUID(),"EndRewardFake"));
        var live=SirinContent.TYPE.get().create(w);var living=event(live,p);EndWeaponLoot.drop(living);t.assertTrue(living.getDrops().isEmpty(),"living boss rewarded");live.discard();
        var a=boss(t,SirinContent.TYPE.get());var b=boss(t,MagisterContent.TYPE.get());
        try{
            var fakeEnd=event(a,fake);EndWeaponLoot.drop(fakeEnd);t.assertTrue(fakeEnd.getDrops().isEmpty(),"fake player End reward");
            var fakeAcademy=event(b,fake);AcademyRewardLoot.drop(fakeAcademy);t.assertTrue(fakeAcademy.getDrops().isEmpty(),"fake player Academy reward");
            var noPlayer=new LivingDropsEvent(a,w.damageSources().generic(),new ArrayList<>(),false);EndWeaponLoot.drop(noPlayer);t.assertTrue(noPlayer.getDrops().isEmpty(),"uncredited End reward");
            p.setGameMode(GameType.CREATIVE);var creative=event(a,p);EndWeaponLoot.drop(creative);t.assertTrue(creative.getDrops().isEmpty(),"creative reward");
            p.setGameMode(GameType.SURVIVAL);var rule=w.getGameRules().getRule(GameRules.RULE_DOMOBLOOT);boolean prior=rule.get();
            try{rule.set(false,w.getServer());var disabled=event(b,p);AcademyRewardLoot.drop(disabled);t.assertTrue(disabled.getDrops().isEmpty(),"disabled loot rewarded");}finally{rule.set(prior,w.getServer());}
            var koschei=boss(t,KoscheiContent.TYPE.get());var premature=event(koschei,p);EndWeaponLoot.drop(premature);t.assertTrue(premature.getDrops().isEmpty(),"Koschei rewarded without final needle hit");koschei.discard();
        }finally{a.discard();b.discard();}
        System.out.println("END_REWARDS_GUARDS_PASS live, fake, uncredited, creative, loot disabled, premature Koschei");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void fragmentAfterRecordedKoscheiVictory(GameTestHelper t){
        var p=player(t);
        t.assertTrue(KoscheiProgression.grantDragonFragment(p),"initial fragment missing");
        p.getInventory().clearContent();
        org.slavicmyths.progression.Knowledge.award(p,"defeat_koschei");
        t.assertTrue(org.slavicmyths.progression.Knowledge.knows(p,"defeat_koschei"),"victory fixture failed");
        t.assertTrue(!KoscheiProgression.grantDragonFragment(p),"fragment granted after recorded victory");
        System.out.println("END_REWARDS_POST_KOSCHEI_PASS recorded victory blocks recovery");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void serpentFortressSteelIsAvailable(GameTestHelper t){
        var w=t.getLevel();
        var steel=item("slavicmyths:ancient_serpent_steel");
        t.assertTrue(steel!=Items.AIR,"steel not registered");
        var plan=new org.slavicmyths.serpenthill.HillPlan(20261217L);
        t.assertTrue(plan.rewardContainers().stream().anyMatch(c->c.x()==45&&c.y()==81&&c.z()==44),"main chest missing from authored fortress");
        var route=org.slavicmyths.loot.OverworldRewards276.fortress(45,81,44,false);
        t.assertTrue(route.equals("rewards276/overworld/fortress_main"),"main chest routes to wrong loot table");
        var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("slavicmyths",route));
        var table=w.getServer().reloadableRegistries().getLootTable(key);
        var params=new net.minecraft.world.level.storage.loot.LootParams.Builder(w)
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,t.absolutePos(new net.minecraft.core.BlockPos(1,2,1)).getCenter())
            .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        int min=99,max=0;
        for(int i=0;i<256;i++){
            int n=table.getRandomItems(params,20261217L+i).stream().filter(s->s.is(steel)).mapToInt(ItemStack::getCount).sum();
            t.assertTrue(n>=2&&n<=6,"fortress main steel outside 2..6 at seed "+i+": "+n);
            min=Math.min(min,n);max=Math.max(max,n);
        }
        var cacheKey=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("slavicmyths",org.slavicmyths.loot.OverworldRewards276.fortress(83,81,55,false)));
        var cache=w.getServer().reloadableRegistries().getLootTable(cacheKey);int hits=0;
        for(int i=0;i<256;i++){
            int n=cache.getRandomItems(params,20262217L+i).stream().filter(s->s.is(steel)).mapToInt(ItemStack::getCount).sum();
            t.assertTrue(n>=0&&n<=2,"cache steel outside 0..2: "+n);if(n>0)hits++;
        }
        t.assertTrue(hits>0&&hits<256,"ordinary cache steel probability collapsed");
        var at=t.absolutePos(new net.minecraft.core.BlockPos(1,2,1));
        w.setBlock(at,net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(),3);
        var chest=(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity)w.getBlockEntity(at);
        t.assertTrue(chest!=null,"native chest missing");chest.setLootTable(key,20261217L);
        chest.unpackLootTable(player(t));
        var before=new ArrayList<ItemStack>();int total=0;
        for(int i=0;i<chest.getContainerSize();i++){var stack=chest.getItem(i);before.add(stack.copy());if(stack.is(steel))total+=stack.getCount();}
        t.assertTrue(total>=2&&total<=6&&chest.getLootTable()==null,"native main chest failed to yield steel");
        chest.unpackLootTable(player(t));
        for(int i=0;i<before.size();i++)t.assertTrue(ItemStack.matches(before.get(i),chest.getItem(i)),"second player rerolled chest slot "+i);
        chest.clearContent();w.removeBlock(at,false);
        System.out.println("END_INGREDIENT_STEEL_PASS main=256 range="+min+".."+max+" cacheHits="+hits+"/256 actualChest="+total);
        t.succeed();
    }
    @GameTest(template="empty")
    public static void serpentBossMaterialCallbacks(GameTestHelper t){
        var p=player(t);
        var sea=boss(t,org.slavicmyths.marine.DeepSeaSerpentContent.BOSS.get());
        var fire=boss(t,org.slavicmyths.morovoy.MorovoyFireZmeyContent.BOSS.get());
        try{
            var a=event(sea,p);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(a);
            t.assertTrue(!a.isCanceled()&&count(a,item("slavicmyths:deep_sea_serpent_scale"))==5,"marine scale callback missing or duplicated");
            var b=event(fire,p);org.slavicmyths.sisters.BossLootV25.drops(b);
            int n=count(b,item("slavicmyths:morovoy_fire_zmey_bone"));
            t.assertTrue(n>=2&&n<=3,"fire serpent bone callback missing or duplicated");
            var replay=event(fire,p);org.slavicmyths.sisters.BossLootV25.drops(replay);
            t.assertTrue(count(replay,item("slavicmyths:morovoy_fire_zmey_bone"))==0,"same fire serpent reward replayed");
            System.out.println("END_INGREDIENT_BOSS_PASS marine=5 fire="+n+" replay=0");
        }finally{sea.discard();fire.discard();}
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void gorynychScaleClaimAndRecovery(GameTestHelper t){
        var p=player(t);var w=t.getLevel();var id=UUID.randomUUID();
        var ledger=org.slavicmyths.gorynych.GorynychLedger.get(w);var row=ledger.row(id);
        var scale=item("slavicmyths:gorynych_scale");
        row.putInt("State",org.slavicmyths.gorynych.GorynychRules.PURIFIED);
        ledger.participant(id,p.getUUID());
        t.assertTrue(!org.slavicmyths.gorynych.GorynychRewards.claim(p,id),"unqualified survival player claimed scale");
        org.slavicmyths.quest185.Quest185Story.data(p).putBoolean("Likho",true);
        var claims=org.slavicmyths.gorynych.GorynychLedger.part(org.slavicmyths.rpg.PathData.data(p),"Guardian194Claims");
        claims.putBoolean("Fire",true);claims.putBoolean("Water",true);
        p.getInventory().add(new ItemStack(org.slavicmyths.quest185.Quest185Content.WARD.get()));
        t.assertTrue(org.slavicmyths.serpenthill.HillEvents.protectedPlayer(p),"survival gate fixture not eligible");
        t.assertTrue(org.slavicmyths.gorynych.GorynychRewards.claim(p,id),"qualified survival claim rejected");
        t.assertTrue(p.getInventory().countItem(scale)==4,"initial scale claim did not yield four");
        t.assertTrue(!org.slavicmyths.gorynych.GorynychRewards.claim(p,id),"initial claim replayed");
        p.getInventory().clearContent();
        org.slavicmyths.gorynych.GorynychRewards.interact(p,id);
        t.assertTrue(p.getInventory().countItem(scale)==0,"shedding bypassed cooldown");
        var personal=org.slavicmyths.gorynych.GorynychLedger.part(org.slavicmyths.rpg.PathData.data(p),"Gorynych196");
        var receipt=org.slavicmyths.gorynych.GorynychLedger.part(personal,id.toString());
        receipt.putLong("ShedAt",w.getGameTime());
        org.slavicmyths.gorynych.GorynychRewards.interact(p,id);
        t.assertTrue(p.getInventory().countItem(scale)==1,"scale recovery after cooldown failed");
        org.slavicmyths.gorynych.GorynychRewards.interact(p,id);
        t.assertTrue(p.getInventory().countItem(scale)==1,"shedding replay bypassed new cooldown");
        System.out.println("END_INGREDIENT_GORYNYCH_PASS initial=4 lost=4 recovered=1 cooldown guarded");
        t.succeed();
    }
}
