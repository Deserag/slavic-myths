package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.entity.boss.end.academy.*;

@EventBusSubscriber(modid="slavicmyths")
public final class LogoutServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB";
    private static int ticks,stage,requestedAt,ackedAt,passed,failed;
    private static boolean initialized,done;
    private static UUID ua,ub;
    private static ServerPlayer oldA;
    private static Magister boss;
    private static float afterHit;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void check(String id,boolean ok,String detail){rows.add((ok?"PASS ":"FAIL ")+id+" "+detail);if(ok)passed++;else failed++;System.out.println("MP_LOGOUT_RESULT "+rows.getLast());}
    private static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    private static void ask(Path dir,int next)throws Exception{stage=next;requestedAt=ticks;ackedAt=0;write(dir.resolve("request.txt"),stage+"|"+boss.getId()+"|"+boss.getUUID());}
    private static boolean one(Path dir,ServerPlayer p,UUID id)throws Exception{var file=dir.resolve("ack-"+stage+"-"+p.getScoreboardName()+".txt");if(!Files.isRegularFile(file))return false;require(Files.readString(file).equals(stage+"|"+id+"|"+boss.getUUID()),"wrong client receipt");return true;}
    private static boolean ack(Path dir,ServerPlayer a,ServerPlayer b)throws Exception{
        if(!one(dir,a,ua)||!one(dir,b,ub)){require(ticks-requestedAt<1200,"no boss visibility receipt stage "+stage);return false;}
        if(ackedAt==0){ackedAt=ticks;return false;}return ticks-ackedAt>=20;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.logoutqa");if(root==null||done)return;
        ticks++;var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<15000,"logout suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);var w=server.overworld();
            if(a==null||b==null){
                if(initialized&&stage==2&&a==null&&b!=null){
                    if(ticks-requestedAt<60)return;
                    check("LOG-03",boss.isAlive()&&boss.getTarget()==b&&boss.getTarget()!=oldA,"boss retargeted connected player after A logout");
                    check("LOG-04",b.isAlive()&&b.getUUID().equals(ub)&&boss.getHealth()>0&&boss.getHealth()<=afterHit+.01F,"other player and encounter remain active");
                    write(dir.resolve("reconnect-ready"),"ready");stage=3;return;
                }
                require(!initialized||a==null&&b!=null&&(stage==2||stage==3),"unexpected disconnect");return;
            }
            if(!initialized){
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two TCP players required");
                ua=a.getUUID();ub=b.getUUID();oldA=a;w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                var spawn=w.getSharedSpawnPos();var at=new BlockPos(spawn.getX(),w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn.getX(),spawn.getZ()),spawn.getZ());
                for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){w.setBlock(at.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<5;y++)w.setBlock(at.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().setItem(0,new ItemStack(Items.DIAMOND_SWORD));p.getInventory().setItem(9,new ItemStack(Items.DIAMOND,p==a?7:13));p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,6000,4));}
                a.teleportTo(w,at.getX()+.5,at.getY(),at.getZ()+2.5,180,0);b.teleportTo(w,at.getX()+.5,at.getY(),at.getZ()+8.5,180,0);
                boss=MagisterContent.TYPE.get().create(w);require(boss!=null,"magister fixture");boss.bind(at);boss.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);require(w.addFreshEntity(boss),"boss spawn");
                float before=boss.getHealth();require(boss.hurt(w.damageSources().playerAttack(a),30)&&boss.getHealth()<before,"native damage fixture rejected");afterHit=boss.getHealth();initialized=true;requestedAt=ticks;return;
            }
            if(stage==0){if(ticks-requestedAt<20)return;
                check("LOG-01",boss.isAlive()&&boss.active()&&boss.getTarget()==a,"real A is native active encounter target");
                ask(dir,1);return;
            }
            if(stage==1&&ack(dir,a,b)){
                check("LOG-02",boss.isAlive()&&a.isAlive()&&b.isAlive(),"both clients see active boss before logout");
                write(dir.resolve("disconnect-a"),"disconnect");requestedAt=ticks;stage=2;return;
            }
            if(stage==2){require(ticks-requestedAt<1200,"A did not disconnect");return;}
            if(stage==3){
                check("LOG-05",a!=oldA&&a.getUUID().equals(ua)&&a.isAlive()&&a.getInventory().countItem(Items.DIAMOND)==7&&b.getInventory().countItem(Items.DIAMOND)==13,"reconnect replaces server player object and preserves inventory");
                ask(dir,4);return;
            }
            if(stage==4&&ack(dir,a,b)){
                check("LOG-06",boss.isAlive()&&boss.getTarget()!=oldA&&(boss.getTarget()==a||boss.getTarget()==b),"no stale target reference after relog; both clients see original boss");
                done=true;write(dir.resolve("logout-result.txt"),String.join("\n",rows)+"\nMP_LOGOUT_COMPLETE passed="+passed+" failed="+failed+"\n");server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
