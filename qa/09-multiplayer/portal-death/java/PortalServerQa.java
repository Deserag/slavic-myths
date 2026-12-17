package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class PortalServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB",OW="minecraft:overworld",END="minecraft:the_end",NETHER="minecraft:the_nether";
    private static int ticks,stage,requestedAt,ackedAt,passed,failed;
    private static boolean initialized,done;
    private static UUID ua,ub;
    private static BlockPos home,portalOw,portalNether,endPortal,dropA,dropB;
    private static ServerPlayer deadA,deadB;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void check(String id,boolean ok,String detail){rows.add((ok?"PASS ":"FAIL ")+id+" "+detail);if(ok)passed++;else failed++;System.out.println("PORTAL_QA_RESULT "+rows.getLast());}
    private static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    private static String dim(ServerPlayer p){return p.serverLevel().dimension().location().toString();}
    private static void ask(Path dir,int next,String who,String da,String db,String action)throws Exception{stage=next;requestedAt=ticks;ackedAt=0;write(dir.resolve("request.txt"),stage+"|"+who+"|"+da+"|"+db+"|"+action);}
    private static boolean one(Path dir,ServerPlayer p,UUID id,String dimension,String action)throws Exception{var f=dir.resolve("ack-"+stage+"-"+p.getScoreboardName()+".txt");if(!Files.isRegularFile(f))return false;require(Files.readString(f).equals(stage+"|"+id+"|"+dimension+"|"+action),"bad receipt "+stage);return true;}
    private static boolean ack(Path dir,ServerPlayer a,ServerPlayer b,String who,String da,String db,String action)throws Exception{
        boolean ok=(who.equals(B)||one(dir,a,ua,da,action))&&(who.equals(A)||one(dir,b,ub,db,action));
        if(!ok){require(ticks-requestedAt<1800,"no client receipt "+stage);return false;}if(ackedAt==0){ackedAt=ticks;return false;}return ticks-ackedAt>=20;
    }
    private static void platform(ServerLevel w,BlockPos p){for(int dx:new int[]{-3,3})for(int dz:new int[]{-3,3})w.getChunk(p.offset(dx,0,dz));for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){w.setBlock(p.offset(x,-1,z),Blocks.OBSIDIAN.defaultBlockState(),2);for(int y=0;y<4;y++)w.setBlock(p.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}}
    private static void portal(ServerLevel w,BlockPos p){
        platform(w,p);
        // Complete the obsidian frame before ignition. Inserting portal blocks into a
        // partially built frame lets vanilla shape updates invalidate the test portal.
        for(int x=-1;x<=2;x++)for(int y=-1;y<=3;y++){
            boolean frame=x==-1||x==2||y==-1||y==3;
            if(frame)w.setBlockAndUpdate(p.offset(x,y,0),Blocks.OBSIDIAN.defaultBlockState());
        }
        w.setBlockAndUpdate(p,Blocks.FIRE.defaultBlockState());
        assertPortal(w,p);
    }
    private static void assertPortal(ServerLevel w,BlockPos p){
        for(int x=0;x<=1;x++)for(int y=0;y<=2;y++){
            var state=w.getBlockState(p.offset(x,y,0));
            require(state.is(Blocks.NETHER_PORTAL)&&state.getValue(NetherPortalBlock.AXIS)==Direction.Axis.X,
                "Invalid native portal fixture "+w.dimension().location()+" "+p.offset(x,y,0)+" "+state);
        }
    }
    private static void at(ServerPlayer p,BlockPos pos){p.teleportTo(p.serverLevel(),pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);}
    private static ItemStack marked(int n,UUID id){var stack=new ItemStack(Items.DIAMOND,n);var tag=new CompoundTag();tag.putUUID("QaDropOwner",id);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));return stack;}
    private static boolean marked(ItemStack stack,UUID id){var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();return stack.is(Items.DIAMOND)&&tag.hasUUID("QaDropOwner")&&tag.getUUID("QaDropOwner").equals(id);}
    private static int held(ServerPlayer p,UUID id){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(marked(s,id))n+=s.getCount();}return n;}
    private static int dropped(ServerLevel w,BlockPos pos,UUID id){return w.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(12),v->v.isAlive()&&marked(v.getItem(),id)).stream().mapToInt(v->v.getItem().getCount()).sum();}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.portalqa");if(root==null||done)return;
        ticks++;var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<24000,"suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(a==null||b==null){require(!initialized,"unexpected disconnect");return;}
            var w=server.overworld();var end=server.getLevel(Level.END);var nether=server.getLevel(Level.NETHER);
            require(end!=null&&nether!=null,"missing dimensions");
            if(!initialized){
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two TCP clients required");
                ua=a.getUUID();ub=b.getUUID();home=new BlockPos(0,80,0);portalOw=new BlockPos(80,80,0);portalNether=new BlockPos(10,80,0);endPortal=new BlockPos(12,80,0);
                platform(w,home);portal(w,portalOw);portal(nether,portalNether);platform(w,endPortal);
                w.setBlockAndUpdate(endPortal,Blocks.END_PORTAL.defaultBlockState());
                w.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(false,server);w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().setItem(0,marked(p==a?7:13,p.getUUID()));p.setRespawnPosition(Level.OVERWORLD,home,0,true,false);at(p,home);}
                initialized=true;ask(dir,1,"both",OW,OW,"observe");return;
            }
            if(stage==1&&ack(dir,a,b,"both",OW,OW,"observe")){
                // Give the client time to load the distant portal chunk before entering the frame.
                at(a,portalOw.offset(0,0,2));requestedAt=ticks;stage=9;return;
            }
            if(stage==9){if(ticks-requestedAt<60)return;assertPortal(w,portalOw);at(a,portalOw);ask(dir,2,"both",NETHER,OW,"observe");return;}
            if((stage==2||stage==4||stage==5)&&(ticks-requestedAt)%100==0){
                System.out.println("PORTAL_QA_WAIT stage="+stage+" A="+dim(a)+" "+a.position()+" block="+a.serverLevel().getBlockState(a.blockPosition())+" B="+dim(b)+" "+b.position()+" block="+b.serverLevel().getBlockState(b.blockPosition()));
            }
            if(stage==2&&ack(dir,a,b,"both",NETHER,OW,"observe")){
                check("PD-01",dim(a).equals(NETHER)&&dim(b).equals(OW)&&held(a,ua)==7&&held(b,ub)==13,"actual Nether portal travel without cross-player state mixing");
                // Leave the portal while its normal cooldown expires; no dimension teleport is performed by QA.
                var safe=portalNether.offset(0,0,5);platform(nether,safe);at(a,safe);requestedAt=ticks;stage=3;return;
            }
            if(stage==3){if(ticks-requestedAt<340)return;assertPortal(nether,portalNether);at(a,portalNether);ask(dir,4,"both",OW,OW,"observe");return;}
            if(stage==4&&ack(dir,a,b,"both",OW,OW,"observe")){
                check("PD-02",dim(a).equals(OW)&&dim(b).equals(OW)&&held(a,ua)==7,"return through actual Nether portal after cooldown");
                at(b,endPortal);ask(dir,5,"both",OW,END,"observe");return;
            }
            if(stage==5&&ack(dir,a,b,"both",OW,END,"observe")){
                check("PD-03",dim(b).equals(END)&&dim(a).equals(OW)&&held(b,ub)==13&&held(a,ua)==7,"actual End portal travel, first player unaffected");
                dropB=new BlockPos(100,65,20);platform(end,dropB);at(b,dropB);deadB=b;b.kill();ask(dir,6,B,OW,END,"respawn");return;
            }
            if(stage==6&&ack(dir,a,b,B,OW,END,"respawn")){
                if(b==deadB||!b.isAlive()){require(ticks-requestedAt<1800,"B respawn timeout");return;}
                check("PD-04",dim(b).equals(OW)&&held(b,ub)==0&&dropped(end,dropB,ub)==13,"normal death: exact B items dropped in End and not retained");
                check("PD-05",a.isAlive()&&held(a,ua)==7&&held(a,ub)==0,"A inventory unaffected by B death");
                dropA=home.offset(8,0,8);platform(w,dropA);at(a,dropA);deadA=a;a.kill();ask(dir,7,A,OW,OW,"respawn");return;
            }
            if(stage==7&&ack(dir,a,b,A,OW,OW,"respawn")){
                if(a==deadA||!a.isAlive()){require(ticks-requestedAt<1800,"A respawn timeout");return;}
                check("PD-06",held(a,ua)==0&&dropped(w,dropA,ua)==7&&held(b,ua)==0,"normal death: exact A items dropped in Overworld, no duplicate");
                ask(dir,8,"both",OW,OW,"observe");return;
            }
            if(stage==8&&ack(dir,a,b,"both",OW,OW,"observe")){
                int groundA=dropped(w,dropA,ua),heldA=held(a,ua),heldB=held(b,ua);
                check("PD-07",a.isAlive()&&b.isAlive()&&a.getUUID().equals(ua)&&b.getUUID().equals(ub)&&dim(a).equals(OW)&&dim(b).equals(OW)&&groundA==7&&heldA==0&&heldB==0,
                    "both clients observe successful independent respawn; ground="+groundA+" held="+heldA+"/"+heldB+" alive="+a.isAlive()+"/"+b.isAlive()+" A="+a.position()+" B="+b.position()+" dim="+dim(a)+"/"+dim(b));
                done=true;write(dir.resolve("portal-result.txt"),String.join("\n",rows)+"\nMP_PORTAL_COMPLETE passed="+passed+" failed="+failed+"\n");server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
