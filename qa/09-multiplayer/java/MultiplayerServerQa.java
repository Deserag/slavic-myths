package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class MultiplayerServerQa {
    private static int ticks,stage;
    private static boolean ended;
    private static final String A="QaPlayerA",B="QaPlayerB";
    private static final List<String> checks=new ArrayList<>();
    private static UUID aid,bid;
    private static BlockPos marker;
    private static double ax,ay,az,bx,by,bz;
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void pass(String name){checks.add(name);System.out.println("MP_QA_PASS "+name);}
    private static void write(Path path,String value)throws Exception{Path tmp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(tmp,value);Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
    private static ItemStack stack(String id){var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));require(item!=Items.AIR,"missing fixture item "+id);return new ItemStack(item);}
    private static String held(ServerPlayer p){return BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString();}
    private static void fixture(ServerPlayer p,String id,int nonce){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().selected=0;p.setItemInHand(InteractionHand.MAIN_HAND,stack(id));p.setItemSlot(EquipmentSlot.HEAD,stack("end_lord_helmet"));p.getPersistentData().putInt("SlavicQaMpNonce",nonce);}
    private static void state(ServerPlayer p,UUID id,String item,int nonce,double x,double y,double z){
        require(p.getUUID().equals(id),"UUID mismatch "+p.getScoreboardName());
        require(held(p).equals("slavicmyths:"+item),"held item lost "+p.getScoreboardName());
        require(p.getItemBySlot(EquipmentSlot.HEAD).is(stack("end_lord_helmet").getItem()),"helmet lost "+p.getScoreboardName());
        require(p.getInventory().countItem(stack(item).getItem())==1,"lost or duplicate item "+p.getScoreboardName());
        require(p.getPersistentData().getInt("SlavicQaMpNonce")==nonce,"personal data mismatch");
        require(p.serverLevel().dimension().equals(Level.OVERWORLD)&&p.position().distanceTo(new net.minecraft.world.phys.Vec3(x,y,z))<3,"position/dimension mismatch "+p.getScoreboardName());
    }
    private static boolean observed(Path dir,String phase,ServerPlayer a,ServerPlayer b)throws Exception{
        Path pa=dir.resolve(phase+"-"+A+".txt"),pb=dir.resolve(phase+"-"+B+".txt");
        if(!Files.isRegularFile(pa)||!Files.isRegularFile(pb))return false;
        String aa=a.getUUID()+"|"+b.getUUID()+"|slavicmyths:silver_sword|slavicmyths:iron_spear|slavicmyths:end_lord_helmet";
        String bb=b.getUUID()+"|"+a.getUUID()+"|slavicmyths:iron_spear|slavicmyths:silver_sword|slavicmyths:end_lord_helmet";
        require(Files.readString(pa).equals(aa)&&Files.readString(pb).equals(bb),"client/server observation differs "+phase);return true;
    }
    private static void finish(MinecraftServer server,Path dir,String phase)throws Exception{
        ended=true;write(dir.resolve(phase+"-server.txt"),String.join("\n",checks)+"\nMP_QA_COMPLETE "+phase+"\n");server.halt(false);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.mpqa");if(root==null||ended||++ticks%10!=0)return;
        var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer(),"not a dedicated server");require(ticks<12000,"server QA deadline stage "+stage);
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);var w=server.overworld();
            boolean restart=Files.exists(dir.resolve("restart-mode"));
            if(stage==0){
                if(a==null||b==null)return;
                require(server.getPlayerList().getPlayers().size()==2&&!a.getUUID().equals(b.getUUID()),"wrong client count or duplicate UUID");
                require(!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"not TCP clients");
                if(restart){
                    var data=Files.readAllLines(dir.resolve("checkpoint.txt"));aid=UUID.fromString(data.get(0));bid=UUID.fromString(data.get(1));
                    var xyz=data.get(2).split(",");marker=new BlockPos(Integer.parseInt(xyz[0]),Integer.parseInt(xyz[1]),Integer.parseInt(xyz[2]));
                    var pos=data.get(3).split(",");ax=Double.parseDouble(pos[0]);ay=Double.parseDouble(pos[1]);az=Double.parseDouble(pos[2]);bx=Double.parseDouble(pos[3]);by=Double.parseDouble(pos[4]);bz=Double.parseDouble(pos[5]);
                    state(a,aid,"silver_sword",101,ax,ay,az);state(b,bid,"iron_spear",202,bx,by,bz);
                    require(w.getBlockState(marker).is(Blocks.GOLD_BLOCK),"saved world marker lost");pass("SAVE-001 dedicated process persisted world marker and both player UUIDs");
                    pass("SAVE-002 subset inventory helmet positions and personal NBT restored");
                    write(dir.resolve("phase.txt"),"restart");stage=4;return;
                }
                pass("MP-001 two distinct actual TCP clients");
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                var spawn=w.getSharedSpawnPos();int x=spawn.getX(),z=spawn.getZ(),y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
                for(int dx=-2;dx<=5;dx++)for(int dz=-2;dz<=2;dz++){w.setBlock(new BlockPos(x+dx,y-1,z+dz),Blocks.STONE.defaultBlockState(),2);for(int dy=0;dy<3;dy++)w.setBlock(new BlockPos(x+dx,y+dy,z+dz),Blocks.AIR.defaultBlockState(),2);}
                marker=new BlockPos(x,y-1,z);w.setBlock(marker,Blocks.GOLD_BLOCK.defaultBlockState(),2);
                fixture(a,"silver_sword",101);fixture(b,"iron_spear",202);
                ax=x+.5;ay=y;az=z+.5;bx=x+3.5;by=y;bz=z+.5;
                a.teleportTo(w,ax,ay,az,-90,0);b.teleportTo(w,bx,by,bz,90,0);
                aid=a.getUUID();bid=b.getUUID();write(dir.resolve("phase.txt"),"initial");stage=1;return;
            }
            if(stage==1&&a!=null&&b!=null&&observed(dir,"initial",a,b)){
                pass("MP-002 subset both clients see peer and distinct held weapon plus own helmet");
                write(dir.resolve("disconnect-a"),"disconnect");stage=2;return;
            }
            if(stage==2&&a==null&&b!=null){
                pass("MP-008 peer stays connected while first player leaves");write(dir.resolve("reconnect-ready"),"ready");stage=3;return;
            }
            if(stage==3&&a!=null&&b!=null){
                state(a,aid,"silver_sword",101,ax,ay,az);state(b,bid,"iron_spear",202,bx,by,bz);
                if(!Files.readString(dir.resolve("phase.txt")).trim().equals("reconnect"))write(dir.resolve("phase.txt"),"reconnect");
                if(!observed(dir,"reconnect",a,b))return;
                pass("MP-008 reconnect restores own inventory position and peer visibility");
                write(dir.resolve("checkpoint.txt"),aid+"\n"+bid+"\n"+marker.getX()+","+marker.getY()+","+marker.getZ()+"\n"+ax+","+ay+","+az+","+bx+","+by+","+bz+"\n");
                finish(server,dir,"initial");return;
            }
            if(stage==4&&a!=null&&b!=null&&observed(dir,"restart",a,b)){pass("SAVE-001 both new client processes observe saved equipment");finish(server,dir,"restart");}
        }catch(Throwable failure){failure.printStackTrace();ended=true;try{write(dir.resolve("failure.txt"),failure.toString());}catch(Exception ignored){}server.halt(false);}
    }
}
