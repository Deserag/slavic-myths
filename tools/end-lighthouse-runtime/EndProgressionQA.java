package org.slavicmyths.hellqa;

import org.slavicmyths.entity.boss.end.academy.*;

import org.slavicmyths.guardians.GuardianLedger;
import org.slavicmyths.guardians.GuardianContent;
import org.slavicmyths.gorynych.GorynychLedger;
import org.slavicmyths.gorynych.GorynychRewards;
import org.slavicmyths.gorynych.GorynychRules;
import org.slavicmyths.gorynych.GorynychContent;
import org.slavicmyths.quest185.Quest185Events;
import org.slavicmyths.quest185.Quest185Content;
import org.slavicmyths.gorynych.GorynychUpgrade;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.quest185.Quest185Story;
import org.slavicmyths.serpenthill.HillEvents;
import net.minecraft.world.item.ItemStack;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.entity.boss.end.koschei.KoscheiContent;
import org.slavicmyths.entity.boss.end.koschei.KoscheiProgression;
import org.slavicmyths.worldgen.ManualStructureRecords;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class EndProgressionQA {
    private static void bind(LivingEntity boss,UUID site,BlockPos arena){
        var data=new CompoundTag();boss.addAdditionalSaveData(data);data.putUUID("AcademySite",site);data.putLong("Arena",arena.asLong());boss.readAdditionalSaveData(data);
    }
    private static SavedData encounterLedger(Class<?> encounter,ServerLevel w){
        try{var method=encounter.getDeclaredMethod("ledger",ServerLevel.class);method.setAccessible(true);return (SavedData)method.invoke(null,w);}
        catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private static CompoundTag ledgerTag(SavedData ledger,String name){
        try{var field=ledger.getClass().getDeclaredField(name);field.setAccessible(true);return (CompoundTag)field.get(ledger);}
        catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    // The hill supplies one of the death needle ingredients. Check the entire
    // party against the same cleared sites, without spawning four structures.
    @GameTest(template="empty",timeoutTicks=200)
    public static void serpentHillParty(GameTestHelper t) {
        var w=t.getLevel();
        var ledger=GuardianLedger.get(w);
        UUID fire=UUID.randomUUID(), water=UUID.randomUUID(), hill=UUID.randomUUID();
        for (var id : java.util.List.of(fire,water)) {
            var site=new CompoundTag();
            site.putLong("Origin",t.absolutePos(BlockPos.ZERO).asLong());
            site.putBoolean("Spring",id.equals(water));
            ledger.ensure(id,site);
        }
        var dragon=GorynychLedger.get(w);
        dragon.row(hill).putInt("State",GorynychRules.PURIFIED);
        var recipe=(GorynychUpgrade)w.getRecipeManager().byKey(
                ResourceLocation.fromNamespaceAndPath("slavicmyths","mor_ward")).orElseThrow().value();
        var party=java.util.stream.IntStream.range(0,4)
                .mapToObj(i->progressionPlayer(w,"HillParty"+i)).toList();
        t.assertTrue(!ledger.claim(party.getFirst(),fire),"sealed pedestal paid out");
        ledger.stage(fire,"CLEARED");
        ledger.stage(water,"CLEARED");
        for (var p : party) {
            var inventory=p.getInventory();
            t.assertTrue(ledger.claim(p,fire)&&ledger.claim(p,water),"another member consumed the shared pedestal");
            t.assertTrue(!ledger.claim(p,fire)&&!ledger.claim(p,water),"duplicate claim");
            t.assertTrue(inventory.countItem(GuardianContent.FIRE_FRAGMENT.get())==1
                    &&inventory.countItem(GuardianContent.WATER_FRAGMENT.get())==1,"wrong fragment count");
            var input=CraftingInput.of(3,1,java.util.List.of(inventory.getItem(0).copy(),
                    inventory.getItem(1).copy(),new ItemStack(org.slavicmyths.poloz.PolozContent.EYE.get())));
            t.assertTrue(recipe.matches(input,w),"guardian recipe rejected fragments and eye");
            var crafted=recipe.assemble(input,w.registryAccess());
            t.assertTrue(crafted.is(Quest185Content.WARD.get())&&crafted.getCount()==1,"incorrect crafted ward");
            inventory.clearContent();
            t.assertTrue(inventory.add(Quest185Story.reward(0)),"ward quest reward missing");
            t.assertTrue(!HillEvents.protectedPlayer(p),"missing personal Likho victory");
            var likho=org.slavicmyths.registry.ModEntities.LIKHO_ONE_EYED.get().create(w);
            t.assertTrue(likho!=null&&likho.mor.apply(true),"could not create blighted Likho");
            Quest185Events.death(new LivingDeathEvent(likho,w.damageSources().playerAttack(p)));
            t.assertTrue(HillEvents.protectedPlayer(p),"protection lost when fragments spent");
            Quest185Content.WARD.get().use(w,p,InteractionHand.MAIN_HAND);
            t.assertTrue(p.getMainHandItem().isEmpty()&&p.hasEffect(Quest185Content.WARD_EFFECT)
                    &&HillEvents.protectedPlayer(p),"ordinary ward must be consumed and protect");
            p.removeEffect(Quest185Content.WARD_EFFECT);
            t.assertTrue(!HillEvents.protectedPlayer(p),"protection without ward");
            p.setItemInHand(InteractionHand.MAIN_HAND,crafted);
            Quest185Content.WARD.get().use(w,p,InteractionHand.MAIN_HAND);
            t.assertTrue(p.getMainHandItem().is(Quest185Content.WARD.get())&&p.hasEffect(Quest185Content.WARD_EFFECT),
                    "crafted ward must survive activation");
            p.removeEffect(Quest185Content.WARD_EFFECT);
            t.assertTrue(HillEvents.protectedPlayer(p),"carried crafted ward after expiration");
            inventory.clearContent();
            t.assertTrue(inventory.add(Quest185Story.reward(7)),"second ward quest reward missing");
            t.assertTrue(!GorynychRewards.claim(p,hill),"bystander claimed scales");
            dragon.participant(hill,p.getUUID());
            t.assertTrue(GorynychRewards.claim(p,hill)&&!GorynychRewards.claim(p,hill),"participant reward count");
            t.assertTrue(inventory.countItem(GorynychContent.item("gorynych_scale"))==4,"incorrect scale count");
        }
        var guest=progressionPlayer(w,"HillGuest");
        Quest185Story.data(guest).putBoolean("Likho",true);
        guest.getInventory().add(Quest185Story.reward(0));
        guest.getInventory().add(new ItemStack(GuardianContent.FIRE_FRAGMENT.get()));
        guest.getInventory().add(new ItemStack(GuardianContent.WATER_FRAGMENT.get()));
        t.assertTrue(!HillEvents.protectedPlayer(guest),"transferred fragments bypassed personal claims");
        System.out.println("HILL_PARTY_PASS four players, two shared sites, four personal kills, ordinary and reusable wards, 16 scales");
        t.succeed();
    }

    @GameTest(template="empty")
    public static void finalBossSiteIsolation(GameTestHelper t){
        var w=t.getLevel();var a=UUID.randomUUID();var b=UUID.randomUUID();
        var progress=AcademyProgress.get(w);var boss=PrimordialMorContent.TYPE.get().create(w);
        var other=PrimordialMorContent.TYPE.get().create(w);
        t.assertTrue(boss!=null&&other!=null,"final boss registration");
        bind(boss,a,t.absolutePos(new BlockPos(1,2,1)));
        bind(other,b,t.absolutePos(new BlockPos(2,2,1)));
        int count=0;
        for(var seal:AcademyProgress.Seal.values()){
            t.assertTrue(progress.record(a,seal),"new seal not accepted");
            t.assertTrue(!progress.record(a,seal),"duplicate seal accepted");
            count++;
            t.assertTrue(progress.count(a)==count&&progress.count(b)==0,"site isolation or seal count");
            t.assertTrue(boss.unlocked()==(count==6)&&!other.unlocked(),"incorrect final unlock at "+count+" seals");
        }
        var restored=AcademyProgress.load(progress.save(new CompoundTag(),w.registryAccess()));
        t.assertTrue(restored.complete(a)&&!restored.complete(b),"saved progress lost isolation");
        boss.discard();other.discard();
        System.out.println("END_PROGRESSION_SITE_ISOLATION_PASS six seals, duplicate, separate complex, save/load, native unlock");
        t.succeed();
    }

    private static int drops(LivingEntity boss,net.minecraft.server.level.ServerPlayer player){
        boss.setHealth(0);
        var event=new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(boss,
                player.serverLevel().damageSources().playerAttack(player),new java.util.ArrayList<>(),true);
        org.slavicmyths.content.weapons.academy.AcademyRewardLoot.drop(event);
        return event.getDrops().size();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyResidentRewards(GameTestHelper t){
        var w=t.getLevel();var arrival=t.absolutePos(new BlockPos(1,2,1));
        var records=ManualStructureRecords.get(w);var site=UUID.randomUUID();String key=site.toString();
        records.add(site,"site/academy",0,arrival,new BoundingBox(arrival.getX(),arrival.getY(),arrival.getZ(),arrival.getX(),arrival.getY(),arrival.getZ()));
        var entry=records.entries().stream().filter(x->x.id().equals(site)).findFirst().orElseThrow();
        var player=progressionPlayer(w,"AcademyWinner");
        var other=progressionPlayer(w,"AcademyOther");
        var fake=FakePlayerFactory.get(w,new GameProfile(UUID.randomUUID(),"AcademyFake"));
        var types=java.util.List.of(MagisterContent.TYPE.get(),MentorContent.TYPE.get(),BookwormContent.TYPE.get(),
                DreamEaterContent.TYPE.get(),ArchalchemistContent.TYPE.get(),VoidArchitectContent.TYPE.get(),PrimordialMorContent.TYPE.get());
        var handlers=java.util.List.of(MagisterEncounter.class,MentorEncounter.class,BookwormEncounter.class,
                DreamEaterEncounter.class,ArchalchemistEncounter.class,VoidArchitectEncounter.class,PrimordialMorEncounter.class);
        try{
            for(int i=0;i<types.size();i++){
                var handler=handlers.get(i);var ledger=encounterLedger(handler,w);
                var residents=ledgerTag(ledger,"residents");
                var flags=ledgerTag(ledger,i==6?"defeated":"spawned");
                boolean worldArg=i!=0&&i!=6;
                var center=worldArg?handler.getDeclaredMethod("center",ServerLevel.class,ManualStructureRecords.Entry.class)
                                   :handler.getDeclaredMethod("center",ManualStructureRecords.Entry.class);
                center.setAccessible(true);
                var arena=(BlockPos)(worldArg?center.invoke(null,w,entry):center.invoke(null,entry));
                var death=handler.getMethod("death",LivingDeathEvent.class);
                for(int mode=0;mode<3;mode++){
                    var b=(LivingEntity)types.get(i).create(w);
                    bind(b,site,arena);b.moveTo(arena.getX()+.5,arena.getY(),arena.getZ()+.5,0,0);
                    for(var actor:java.util.List.of(player,fake,other))actor.moveTo(b.getX(),b.getY(),b.getZ(),0,0);
                    residents.putUUID(key,b.getUUID());if(i<6)flags.putBoolean(key,true);
                    try{
                        var source=mode==0?w.damageSources().generic():w.damageSources().playerAttack(mode==1?fake:player);
                        death.invoke(null,new LivingDeathEvent(b,source));
                        if(mode<2){
                            t.assertTrue(!residents.hasUUID(key)&&!flags.getBoolean(key),"retry blocked "+i);
                            t.assertTrue(drops(b,player)==0,"unearned resident reward "+i);
                        }else{
                            t.assertTrue(drops(b,other)==0,"wrong recipient "+i);
                            t.assertTrue(drops(b,player)>0,"missing reward "+i);
                            t.assertTrue(drops(b,player)==0,"duplicate reward "+i);
                            t.assertTrue(i==6?flags.getBoolean(key):AcademyProgress.get(w).count(site)==i+1,"missing progress "+i);
                        }
                    }finally{b.discard();residents.remove(key);flags.remove(key);ledger.setDirty();}
                }
            }
        }catch(ReflectiveOperationException error){throw new AssertionError(error);}
        finally{records.remove(site);}
        System.out.println("ACADEMY_RESIDENT_REWARDS_PASS seven encounters, environmental, fake, winner, replay");
        t.succeed();
    }

    @GameTest(template="empty")
    public static void magisterVictoryAuthority(GameTestHelper t){
        var w=t.getLevel();var site=UUID.randomUUID();var foreign=UUID.randomUUID();
        var arena=t.absolutePos(new BlockPos(1,2,1));
        var arrival=arena.offset(0,-50,39);
        var records=ManualStructureRecords.get(w);
        records.add(site,"site/academy",0,arrival,new BoundingBox(arena.getX()-1,arena.getY()-1,arena.getZ()-1,arena.getX()+1,arena.getY()+1,arena.getZ()+1));
        var ledger=encounterLedger(MagisterEncounter.class,w);var spawned=ledgerTag(ledger,"spawned");var residents=ledgerTag(ledger,"residents");
        var resident=MagisterContent.TYPE.get().create(w);
        var impostor=MagisterContent.TYPE.get().create(w);
        t.assertTrue(resident!=null&&impostor!=null,"magister registration");
        var player=progressionPlayer(w,"EndProgressionQA");
        player.moveTo(arena.getX()+.5,arena.getY(),arena.getZ()+.5,0,0);
        bind(resident,site,arena);bind(impostor,foreign,arena);
        String key=site.toString();
        spawned.putBoolean(key,true);residents.putUUID(key,resident.getUUID());
        var progress=AcademyProgress.get(w);
        try{
            MagisterEncounter.death(new LivingDeathEvent(impostor,w.damageSources().playerAttack(player)));
            t.assertTrue(progress.count(site)==0&&progress.count(foreign)==0,"foreign resident credited");
            var canceled=new LivingDeathEvent(resident,w.damageSources().playerAttack(player));canceled.setCanceled(true);
            MagisterEncounter.death(canceled);
            t.assertTrue(progress.count(site)==0,"canceled death credited");
            MagisterEncounter.death(new LivingDeathEvent(resident,w.damageSources().generic()));
            t.assertTrue(progress.count(site)==0&&!spawned.getBoolean(key)&&!residents.hasUUID(key),"environmental death did not release encounter");
            spawned.putBoolean(key,true);residents.putUUID(key,resident.getUUID());
            player.moveTo(arena.getX()+100,arena.getY(),arena.getZ()+.5,0,0);
            MagisterEncounter.death(new LivingDeathEvent(resident,w.damageSources().playerAttack(player)));
            t.assertTrue(progress.count(site)==0&&!spawned.getBoolean(key),"out of arena victory credited or locked");
            spawned.putBoolean(key,true);residents.putUUID(key,resident.getUUID());
            player.moveTo(arena.getX()+.5,arena.getY(),arena.getZ()+.5,0,0);
            var accepted=new LivingDeathEvent(resident,w.damageSources().playerAttack(player));
            MagisterEncounter.death(accepted);MagisterEncounter.death(accepted);
            t.assertTrue(progress.count(site)==1&&progress.has(site,AcademyProgress.Seal.MAGISTER),"eligible or duplicate victory handling");
            System.out.println("END_PROGRESSION_MAGISTER_AUTHORITY_PASS foreign, canceled, environmental, outside arena, accepted, replay");
        }finally{
            records.remove(site);spawned.remove(key);residents.remove(key);ledger.setDirty();
            resident.discard();impostor.discard();
        }
        t.succeed();
    }

    @GameTest(template="empty")
    public static void lostFragmentBeforeKoscheiVictory(GameTestHelper t){
        var w=t.getLevel();
        var player=FakePlayerFactory.get(w,new GameProfile(UUID.randomUUID(),"FragmentRecoveryQA"));
        player.getInventory().clearContent();
        t.assertTrue(KoscheiProgression.grantDragonFragment(player),"first fragment not granted");
        t.assertTrue(player.getInventory().countItem(KoscheiContent.DRAGON_FRAGMENT.get())==1,"first fragment missing");
        t.assertTrue(!KoscheiProgression.grantDragonFragment(player),"duplicate while carrying fragment");
        player.getInventory().clearContent();
        player.getInventory().add(new net.minecraft.world.item.ItemStack(KoscheiContent.NEEDLE.get()));
        t.assertTrue(!KoscheiProgression.grantDragonFragment(player),"duplicate while carrying needle");
        player.getInventory().clearContent();
        boolean second=KoscheiProgression.grantDragonFragment(player);
        int count=player.getInventory().countItem(KoscheiContent.DRAGON_FRAGMENT.get());
        System.out.println("END_PROGRESSION_FRAGMENT_RECOVERY secondGrant="+second+" count="+count+" priorKoscheiVictory=false");
        t.assertTrue(second&&count==1,"lost fragment cannot be reacquired before Koschei victory");
        player.getInventory().clearContent();t.succeed();
    }

    // FakePlayer suppresses (and may return transient) advancement progress.
    // Use the same native ServerPlayer/discard-only transport pattern as GuardianNativeQA.
    private static final class ProgressConnection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        ProgressConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class ProgressListener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        ProgressListener(net.minecraft.server.level.ServerPlayer p){super(p.getServer(),new ProgressConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
    }
    private static net.minecraft.server.level.ServerPlayer progressionPlayer(ServerLevel w,String name){
        var p=new net.minecraft.server.level.ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),name),net.minecraft.server.level.ClientInformation.createDefault());
        p.connection=new ProgressListener(p);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        return p;
    }
    @GameTest(template="empty")
    public static void dragonFragmentAfterKoscheiVictory(GameTestHelper t){
        var w=t.getLevel();
        var player=progressionPlayer(w,"PostKoscheiQA");
        var other=progressionPlayer(w,"OtherKoscheiQA");
        player.getInventory().clearContent();other.getInventory().clearContent();
        t.assertTrue(KoscheiProgression.grantDragonFragment(player),"initial fragment missing");
        player.getInventory().clearContent();
        t.assertTrue(!org.slavicmyths.progression.Knowledge.knows(player,"defeat_koschei"),"fixture already victorious");
        t.assertTrue(KoscheiProgression.grantDragonFragment(player),"lost fragment not recoverable before victory");
        player.getInventory().clearContent();
        org.slavicmyths.progression.Knowledge.award(player,"defeat_koschei");
        t.assertTrue(org.slavicmyths.progression.Knowledge.knows(player,"defeat_koschei"),"Native ServerPlayer victory advancement absent");
        player.getInventory().clearContent();
        t.assertTrue(!KoscheiProgression.grantDragonFragment(player),"fragment granted again after Koschei victory");
        t.assertTrue(player.getInventory().countItem(KoscheiContent.DRAGON_FRAGMENT.get())==0,"unexpected fragment");
        t.assertTrue(!org.slavicmyths.progression.Knowledge.knows(other,"defeat_koschei"),"victory leaked to another player");
        t.assertTrue(KoscheiProgression.grantDragonFragment(other),"another player locked by first victory");
        other.getInventory().clearContent();
        System.out.println("END_PROGRESSION_POST_KOSCHEI_PASS recovery before victory, blocked after victory, independent player");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void destroyedResidentsReleaseOnlyUnfinishedSites(GameTestHelper t){
        var w=t.getLevel();var arena=t.absolutePos(new BlockPos(1,2,1));
        var types=java.util.List.of(MagisterContent.TYPE.get(),MentorContent.TYPE.get(),BookwormContent.TYPE.get(),DreamEaterContent.TYPE.get(),ArchalchemistContent.TYPE.get(),VoidArchitectContent.TYPE.get(),PrimordialMorContent.TYPE.get());
        var handlers=java.util.List.of(MagisterEncounter.class,MentorEncounter.class,BookwormEncounter.class,DreamEaterEncounter.class,ArchalchemistEncounter.class,VoidArchitectEncounter.class,PrimordialMorEncounter.class);
        var seals=AcademyProgress.Seal.values();
        for(int i=0;i<types.size();i++){
            var ledger=encounterLedger(handlers.get(i),w);var residents=ledgerTag(ledger,"residents");
            var spawned=i<6?ledgerTag(ledger,"spawned"):null;
            var defeated=i==6?ledgerTag(ledger,"defeated"):null;
            for(int mode=0;mode<4;mode++){
                var site=UUID.randomUUID();String key=site.toString();
                var boss=(LivingEntity)types.get(i).create(w);
                t.assertTrue(boss!=null,"missing resident "+i);
                bind(boss,site,arena);boss.moveTo(arena.getX()+.5,arena.getY(),arena.getZ()+.5,0,0);
                UUID resident=mode==2?UUID.randomUUID():boss.getUUID();
                residents.putUUID(key,resident);if(spawned!=null)spawned.putBoolean(key,true);
                if(mode==3){if(defeated!=null)defeated.putBoolean(key,true);else AcademyProgress.get(w).record(site,seals[i]);}
                try{
                    var reason=mode==1?net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_TO_CHUNK:net.minecraft.world.entity.Entity.RemovalReason.DISCARDED;
                    boss.remove(reason);
                    // Explicit event fixture: no chunk-ticket timing assumptions.
                    handlers.get(i).getMethod("removed",net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent.class)
                        .invoke(null,new net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent(boss,w));
                    t.assertTrue(residents.hasUUID(key)==(mode!=0),"resident release mismatch boss="+i+" mode="+mode);
                    if(spawned!=null)t.assertTrue(spawned.getBoolean(key)==(mode!=0),"spawn flag mismatch boss="+i+" mode="+mode);
                    if(mode!=0)t.assertTrue(residents.getUUID(key).equals(resident),"wrong resident overwritten");
                    if(mode==3)t.assertTrue(defeated!=null?defeated.getBoolean(key):AcademyProgress.get(w).has(site,seals[i]),"victory lost");
                }catch(ReflectiveOperationException e){throw new AssertionError(e);}
                finally{residents.remove(key);if(spawned!=null)spawned.remove(key);if(defeated!=null)defeated.remove(key);ledger.setDirty();}
            }
        }
        System.out.println("END_PROGRESSION_RESIDENT_RECOVERY_PASS seven bosses, 28 cases: destruction, unload, foreign UUID, completed site");
        t.succeed();
    }
}
