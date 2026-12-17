package org.slavicmyths.verify;

import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.entity.boss.end.academy.*;
import org.slavicmyths.entity.boss.end.koschei.*;
import org.slavicmyths.progression.Knowledge;
import org.slavicmyths.worldgen.ManualStructureRecords;

@EventBusSubscriber(modid="slavicmyths")
public final class BossServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB",VICTORY="defeat_koschei",SWORD="minecraft:diamond_sword",NEEDLE="slavicmyths:koschei_death_needle";
    private static int ticks,stage,requestedAt,ackedAt,passed,failed,blocked;
    private static boolean initialized,done,trackingHandshake;
    private static UUID site,other;
    private static BlockPos arena;
    private static Magister magister;
    private static Koschei koschei;
    private static float before;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void result(String id,String status,String detail){rows.add(status+" "+id+" "+detail);if(status.equals("PASS"))passed++;else if(status.equals("FAIL"))failed++;else blocked++;System.out.println("MP_BOSS_RESULT "+rows.getLast());}
    private static void check(String id,boolean ok,String detail){result(id,ok?"PASS":"FAIL",detail);}
    private static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    private static void equip(ServerPlayer p,Item item){p.getInventory().setItem(0,new ItemStack(item));p.getInventory().selected=0;}
    private static void position(ServerPlayer a,ServerPlayer b,ServerLevel w){a.teleportTo(w,arena.getX()+.5,arena.getY(),arena.getZ()-1.5,0,0);b.teleportTo(w,arena.getX()+.5,arena.getY(),arena.getZ()+2.5,180,0);}
    private static void request(Path dir,int next,String who,LivingEntity entity,int phase,String action)throws Exception{
        stage=next;requestedAt=ticks;ackedAt=0;write(dir.resolve("request.txt"),stage+"|"+who+"|"+entity.getId()+"|"+entity.getUUID()+"|"+phase+"|"+action);
    }
    private static boolean ackOne(Path dir,ServerPlayer p,ServerPlayer peer,LivingEntity entity,int phase,String action)throws Exception{
        Path file=dir.resolve("ack-"+stage+"-"+p.getScoreboardName()+".txt");
        if(!Files.isRegularFile(file))return false;
        String want=stage+"|"+p.getUUID()+"|"+peer.getUUID()+"|"+entity.getUUID()+"|"+phase+"|"+action;
        require(Files.readString(file).equals(want),"bad client receipt "+stage+" "+p.getScoreboardName());return true;
    }
    private static boolean ack(Path dir,ServerPlayer p,ServerPlayer peer,LivingEntity boss,int phase,String action,boolean both)throws Exception{
        boolean ok=ackOne(dir,p,peer,boss,phase,action)&&(!both||ackOne(dir,peer,p,boss,phase,action));
        if(!ok){if((ticks-requestedAt)%100==0)System.out.println("MP_BOSS_SERVER_WAIT stage="+stage+" id="+boss.getId()+" uuid="+boss.getUUID()+" alive="+boss.isAlive()+" removed="+boss.isRemoved()+" reason="+boss.getRemovalReason()+" level="+boss.level().dimension().location()+" pos="+boss.position()+" health="+boss.getHealth()+" phase="+(boss instanceof Magister m?m.phase():boss instanceof Koschei k?k.phase():-1)+" A="+p.position()+" B="+peer.position()+" indexed="+(p.serverLevel().getEntity(boss.getUUID())==boss));require(ticks-requestedAt<1200,"no client receipt stage "+stage);return false;}
        if(ackedAt==0){ackedAt=ticks;return false;}return ticks-ackedAt>=25;
    }
    private static void nearThreshold(LivingEntity boss,float threshold){boss.setHealth(threshold+.1F);before=boss.getHealth();}
    private static int fragments(ServerPlayer p){return p.getInventory().countItem(KoscheiContent.DRAGON_FRAGMENT.get());}
    private static int needles(ServerPlayer p){return p.getInventory().countItem(KoscheiContent.NEEDLE.get());}
    private static void removeFragment(ServerPlayer p){for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(KoscheiContent.DRAGON_FRAGMENT.get()))p.getInventory().setItem(i,ItemStack.EMPTY);}
    @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(System.getProperty("slavicmyths.mpbosses")!=null&&event.getTarget() instanceof Magister m)System.out.println("MP_BOSS_TRACK player="+event.getEntity().getUUID()+" id="+m.getId()+" uuid="+m.getUUID()+" pos="+m.position());
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        String root=System.getProperty("slavicmyths.mpbosses");if(root==null||done)return;
        ticks++;var server=event.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<18000,"dedicated suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(a==null||b==null){require(!initialized,"client left during test");return;}
            var w=server.overworld();var progress=AcademyProgress.get(w);
            if(!initialized){
                require(server.getPlayerList().getPlayers().size()==2&&!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two TCP clients required");
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                w.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,server);
                var spawn=w.getSharedSpawnPos();int x=(spawn.getX()>>4)*16+8,z=(spawn.getZ()>>4)*16+8,y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);w.getChunk(x>>4,z>>4);
                arena=new BlockPos(x,y,z);
                for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){w.setBlock(arena.offset(dx,-1,dz),Blocks.STONE.defaultBlockState(),2);for(int dy=0;dy<5;dy++)w.setBlock(arena.offset(dx,dy,dz),Blocks.AIR.defaultBlockState(),2);}
                server.setDifficulty(Difficulty.NORMAL,true);
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();equip(p,Items.DIAMOND_SWORD);p.removeAllEffects();p.getAbilities().invulnerable=true;p.onUpdateAbilities();}
                position(a,b,w);site=UUID.randomUUID();other=UUID.randomUUID();
                var records=ManualStructureRecords.get(w);var arrival=arena.offset(0,-50,39);
                records.add(site,"site/academy_main",0,arrival,new BoundingBox(x-5,y-1,z-5,x+5,y+5,z+5));
                initialized=true;requestedAt=ticks;return;
            }
            if(stage==0&&trackingHandshake){
                require(magister.isAlive()&&w.getEntity(magister.getUUID())==magister,"Native boss removed before tracking acknowledgement: "+magister.getRemovalReason());
                if(!ack(dir,a,b,magister,1,"observe",true))return;
                require(magister.isAlive()&&w.getEntity(magister.getUUID())==magister,"Native boss lost before attack");
                nearThreshold(magister,magister.getMaxHealth()*.65F);request(dir,1,A,magister,1,SWORD);return;
            }
            if(stage==0){
                var list=w.getEntitiesOfClass(Magister.class,a.getBoundingBox().inflate(15),m->site.equals(m.siteId())&&m.isAlive());
                if(list.isEmpty()){require(ticks-requestedAt<1200,"Magister did not spawn from native encounter");return;}
                require(list.size()==1,"duplicate Magister at spawn");magister=list.getFirst();
                // Keep native encounter difficulty and phase AI. Only fixture players are protected.
                require(w.getDifficulty()==Difficulty.NORMAL,"Native encounter difficulty changed");
                // The native encounter may spawn offset from the QA floor. Preserve site UUID,
                // but bind and place the resident at the controlled combat fixture.
                magister.bind(arena);magister.moveTo(arena.getX()+.5,arena.getY(),arena.getZ()+.5,0,0);
                magister.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);position(a,b,w);
                trackingHandshake=true;
                System.out.println("MP_BOSS_NATIVE_SPAWN id="+magister.getId()+" uuid="+magister.getUUID()+" pos="+magister.position()+" health="+magister.getHealth());
                request(dir,0,"both",magister,1,"observe");return;
            }
            if(stage==1&&ack(dir,a,b,magister,1,SWORD,false)){
                check("MP-B01",magister.getHealth()<before&&magister.phase()==2&&progress.count(site)==0,"A damage and phase 1->2 without victory");
                request(dir,2,"both",magister,2,"observe");return;
            }
            if(stage==2&&ack(dir,a,b,magister,2,"observe",true)){
                check("MP-B02",magister.phase()==2,"both clients observe native phase 2");
                nearThreshold(magister,magister.getMaxHealth()*.30F);
                request(dir,3,B,magister,2,SWORD);return;
            }
            if(stage==3&&ack(dir,b,a,magister,2,SWORD,false)){
                check("MP-B03",magister.getHealth()<before&&magister.phase()==3&&progress.count(site)==0,"B damage and phase 2->3");
                request(dir,4,"both",magister,3,"observe");return;
            }
            if(stage==4&&ack(dir,a,b,magister,3,"observe",true)){
                check("MP-B04",magister.phase()==3,"both clients observe native phase 3");
                magister.setHealth(.1F);request(dir,5,A,magister,3,SWORD);return;
            }
            if(stage==5&&ack(dir,a,b,magister,3,SWORD,false)){
                check("MP-B05",!magister.isAlive()&&progress.count(site)==1&&progress.has(site,AcademyProgress.Seal.MAGISTER)&&progress.count(other)==0,"one global seal for site, unrelated site unchanged");
                requestedAt=ticks;stage=6;return;
            }
            if(stage==6){
                if(ticks-requestedAt<120)return;
                check("MP-B06",progress.count(site)==1&&w.getEntitiesOfClass(Magister.class,a.getBoundingBox().inflate(30),m->site.equals(m.siteId())&&m.isAlive()).isEmpty(),"completed room does not respawn resident");
                ManualStructureRecords.get(w).remove(site);
                boolean clean=!Knowledge.knows(a,VICTORY)&&!Knowledge.knows(b,VICTORY);
                boolean ga=KoscheiProgression.grantDragonFragment(a),gb=KoscheiProgression.grantDragonFragment(b);
                check("MP-B07",clean&&ga&&gb&&fragments(a)==1&&fragments(b)==1&&!KoscheiProgression.grantDragonFragment(a)&&!KoscheiProgression.grantDragonFragment(b),"independent fragment grants, no duplicate while carrying");
                removeFragment(a);removeFragment(b);
                check("MP-B08",KoscheiProgression.grantDragonFragment(a)&&KoscheiProgression.grantDragonFragment(b)&&fragments(a)==1&&fragments(b)==1,"recovery before victory for both");
                removeFragment(a);removeFragment(b);
                koschei=KoscheiContent.TYPE.get().create(w);require(koschei!=null,"missing Koschei");
                koschei.bind(arena);koschei.setNoAi(true);koschei.moveTo(arena.getX()+.5,arena.getY(),arena.getZ()+.5,0,0);require(w.addFreshEntity(koschei),"Koschei fixture spawn failed");
                position(a,b,w);nearThreshold(koschei,KoscheiRules.floor(1,koschei.getMaxHealth()));request(dir,7,A,koschei,1,SWORD);return;
            }
            if(stage>=7&&stage<=10){
                int phase=stage-6;var attacker=phase%2==1?a:b;var peer=attacker==a?b:a;
                if(!ack(dir,attacker,peer,koschei,phase,SWORD,false))return;
                check(String.format("MP-B%02d",phase+8),koschei.isAlive()&&koschei.phase()==phase+1&&koschei.getHealth()<before,"Koschei phase "+phase+"->"+(phase+1)+" attacker="+attacker.getScoreboardName());
                if(phase<4){nearThreshold(koschei,KoscheiRules.floor(phase+1,koschei.getMaxHealth()));request(dir,stage+1,peer.getScoreboardName(),koschei,phase+1,SWORD);}
                else request(dir,11,"both",koschei,5,"observe");return;
            }
            if(stage==11&&ack(dir,a,b,koschei,5,"observe",true)){
                check("MP-B13",koschei.phase()==5&&koschei.getHealth()==1&&!Knowledge.knows(a,VICTORY)&&!Knowledge.knows(b,VICTORY),"both clients see terminal state, no early victory");
                request(dir,12,A,koschei,5,SWORD);return;
            }
            if(stage==12&&ack(dir,a,b,koschei,5,SWORD,false)){
                check("MP-B14",koschei.isAlive()&&koschei.getHealth()==1,"ordinary sword cannot finalize");
                equip(b,KoscheiContent.NEEDLE.get());request(dir,13,B,koschei,5,NEEDLE);return;
            }
            if(stage==13&&ack(dir,b,a,koschei,5,NEEDLE,false)){
                check("MP-B15",!koschei.isAlive()&&needles(b)==0,"actual needle attack finalizes and consumes one needle");
                boolean av=Knowledge.knows(a,VICTORY),bv=Knowledge.knows(b,VICTORY);
                check("MP-B16",av&&bv,"both contributors receive native victory A="+av+" B="+bv);
                if(av&&bv)check("MP-B17",!KoscheiProgression.grantDragonFragment(a)&&!KoscheiProgression.grantDragonFragment(b)&&fragments(a)==0&&fragments(b)==0,"post-victory repeat grant blocked");
                else result("MP-B17","BLOCKED","native victory precondition not met; do not infer fragment gate defect");
                done=true;write(dir.resolve("bosses-result.txt"),String.join("\n",rows)+"\nMP_BOSSES_COMPLETE passed="+passed+" failed="+failed+" blocked="+blocked+"\n");server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
