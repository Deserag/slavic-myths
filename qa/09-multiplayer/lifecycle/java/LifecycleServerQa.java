package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.entity.boss.end.academy.AcademyProgress;
import org.slavicmyths.rpg.classes.*;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.registry.*;
import org.slavicmyths.flight.FlyingVessel;
import org.slavicmyths.worldgen.ManualStructureRecords;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid="slavicmyths")
public final class LifecycleServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB",OW="minecraft:overworld",END="minecraft:the_end",NETHER="minecraft:the_nether";
    private static int ticks,stage,requestedAt,ackedAt,passed,failed;
    private static boolean initialized,done;
    private static UUID ua,ub,site,foreign,vesselId;
    private static BlockPos home,chestPos;
    private static ServerPlayer deadA,deadB;
    private static String skillA,skillB;
    private static long cdA,cdB;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void check(String id,boolean ok,String detail){rows.add((ok?"PASS ":"FAIL ")+id+" "+detail);if(ok)passed++;else failed++;System.out.println("MP_LIFECYCLE_RESULT "+rows.getLast());}
    private static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    private static String dim(ServerPlayer p){return p.serverLevel().dimension().location().toString();}
    private static void ask(Path dir,int next,String who,String da,String db,String action)throws Exception{stage=next;requestedAt=ticks;ackedAt=0;write(dir.resolve("request.txt"),stage+"|"+who+"|"+da+"|"+db+"|"+action);}
    private static boolean one(Path dir,ServerPlayer p,UUID id,String dimension,String action)throws Exception{var f=dir.resolve("ack-"+stage+"-"+p.getScoreboardName()+".txt");if(!Files.isRegularFile(f))return false;require(Files.readString(f).equals(stage+"|"+id+"|"+dimension+"|"+action),"bad receipt "+stage);return true;}
    private static boolean ack(Path dir,ServerPlayer a,ServerPlayer b,String who,String da,String db,String action)throws Exception{
        boolean ok=(who.equals(B)||one(dir,a,ua,da,action))&&(who.equals(A)||one(dir,b,ub,db,action));
        if(!ok){require(ticks-requestedAt<1200,"no client receipt "+stage);return false;}if(ackedAt==0){ackedAt=ticks;return false;}return ticks-ackedAt>=30;
    }
    private static void platform(ServerLevel w,BlockPos p){w.getChunk(p);for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){w.setBlock(p.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<4;y++)w.setBlock(p.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}}
    private static void travel(ServerPlayer p,ServerLevel w,BlockPos at){p.teleportTo(w,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);}
    private static String setupClass(ServerPlayer p,String base){
        require(ClassState.choose(p,base),"class fixture choose "+base);
        var d=ClassState.data(p);var n=ClassCatalog.current(d);require(n!=null,"missing class root");
        String skill=n.skills().stream().filter(id->ClassDefinitions.SKILLS.get(id).kind()==ClassDefinitions.Kind.ACTIVE).findFirst().orElseThrow();
        d.putInt("Points",1);require(ClassState.learn(p,skill)&&ClassState.equip(p,skill,0),"class fixture learn/equip");
        ClassState.cooldown(p,skill,24000);return skill;
    }
    private static long deadline(ServerPlayer p,String skill){return ClassState.data(p).getCompound("Cooldowns").getLong(skill);}
    private static Item accessory(String id){return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
    private static void curios(ServerPlayer p,String id){var inv=CuriosApi.getCuriosInventory(p).orElseThrow();inv.setEquippedCurio("ring",0,new ItemStack(accessory(id)));}
    private static boolean curio(ServerPlayer p,String id){return CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("ring").orElseThrow().getStacks().getStackInSlot(0).is(accessory(id));}
    private static boolean classOk(ServerPlayer p,String base,String skill,long deadline){return ClassState.data(p).getString("Base").equals(base)&&ClassState.rank(p,skill)>0&&ClassState.data(p).getString("Active0").equals(skill)&&deadline(p,skill)==deadline&&ClassState.remaining(p,skill)>0;}
    private static boolean inventory(ServerPlayer p,int n){return p.getInventory().countItem(Items.DIAMOND)==n;}
    private static String coordinates(BlockPos p){return p.getX()+","+p.getY()+","+p.getZ();}
    private static BlockPos parse(String s){var v=s.split(",");return new BlockPos(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]));}
    private static ItemStack legacyPouch(){
        var old=new CompoundTag();var entry=new CompoundTag();entry.putString("id","minecraft:diamond");entry.putByte("Count",(byte)3);entry.putByte("Slot",(byte)8);var list=new ListTag();list.add(entry);old.put("HuntTrophies",list);old.putString("ForeignKey","preserved");
        var pouch=new ItemStack(ModItems.MESHOCHEK_TROFEEV.get());pouch.set(DataComponents.CUSTOM_DATA,CustomData.of(old));pouch.remove(ItemState.TROPHIES.get());return pouch;
    }
    private static void finish(net.minecraft.server.MinecraftServer server,Path dir,String name)throws Exception{done=true;write(dir.resolve(name+"-result.txt"),String.join("\n",rows)+"\nMP_LIFECYCLE_COMPLETE "+name+"\n");server.halt(false);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.mplifecycle");if(root==null||done)return;
        ticks++;var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<24000,"suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(a==null||b==null){require(!initialized,"unexpected disconnect");return;}
            var w=server.overworld();var end=server.getLevel(Level.END);var nether=server.getLevel(Level.NETHER);
            require(end!=null&&nether!=null,"missing dimensions");
            var progress=AcademyProgress.get(w);boolean restart=Files.exists(dir.resolve("restart-mode"));
            if(!initialized){
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two TCP clients required");
                initialized=true;
                if(restart){
                    var data=Files.readAllLines(dir.resolve("checkpoint.txt"));ua=UUID.fromString(data.get(0));ub=UUID.fromString(data.get(1));site=UUID.fromString(data.get(2));foreign=UUID.fromString(data.get(3));vesselId=UUID.fromString(data.get(4));home=parse(data.get(5));chestPos=parse(data.get(6));skillA=data.get(7);skillB=data.get(8);cdA=Long.parseLong(data.get(9));cdB=Long.parseLong(data.get(10));
                    require(a.getUUID().equals(ua)&&b.getUUID().equals(ub),"restart UUID mismatch");
                    check("LC-08",dim(a).equals(END)&&dim(b).equals(NETHER),"distinct dimensions restored from disk");
                    check("LC-09",classOk(a,"mage",skillA,cdA)&&classOk(b,"druzhinnik",skillB,cdB),"class, equipped skills, rank, absolute cooldown survive restart");
                    check("LC-10",curio(a,"spark_ring")&&curio(b,"spark_ring")&&inventory(a,7)&&inventory(b,13),"Curios and inventory restored");
                    check("LC-11",progress.count(site)==1&&progress.has(site,AcademyProgress.Seal.MAGISTER)&&progress.count(foreign)==0&&ManualStructureRecords.get(w).entries().stream().anyMatch(x->x.id().equals(site))&&!progress.record(site,AcademyProgress.Seal.MAGISTER),"saved site ledger, no duplicate seal");
                    w.getChunk(home);var v=w.getEntity(vesselId);
                    check("LC-12",v instanceof FlyingVessel boat&&boat.mortar&&boat.owns(a)&&!boat.owns(b)&&boat.cargo.getItem(0).is(Items.GOLD_INGOT)&&boat.cargo.getItem(0).getCount()==17&&boat.cargo.getItem(8).is(Items.DIAMOND)&&boat.cargo.getItem(8).getCount()==5,"saved flying mortar owner UUID and cargo");
                    w.getChunk(chestPos);var chest=(ChestBlockEntity)w.getBlockEntity(chestPos);require(chest!=null,"migration chest absent");var stack=chest.getItem(0);
                    var original=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
                    var items=ItemState.inventory(stack,false,w.registryAccess());var after=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
                    check("LC-13",original.contains("HuntTrophies")&&items.get(8).is(Items.DIAMOND)&&items.get(8).getCount()==3&&!after.contains("HuntTrophies")&&after.getString("ForeignKey").equals("preserved"),"legacy nested stack migration after disk save");
                    var copy=ItemStack.parseOptional(w.registryAccess(),(CompoundTag)stack.saveOptional(w.registryAccess()));
                    check("LC-14",ItemState.inventory(copy,false,w.registryAccess()).get(8).getCount()==3,"migrated component serializes again");
                    ask(dir,20,"both",END,NETHER,"observe");return;
                }
                ua=a.getUUID();ub=b.getUUID();site=UUID.randomUUID();foreign=UUID.randomUUID();
                var spawn=w.getSharedSpawnPos();home=new BlockPos(spawn.getX(),w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn.getX(),spawn.getZ()),spawn.getZ());
                platform(w,home);platform(end,new BlockPos(16,100,16));platform(nether,new BlockPos(16,100,16));
                w.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true,server);w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().setItem(0,new ItemStack(Items.DIAMOND,p==a?7:13));p.setRespawnPosition(Level.OVERWORLD,home,0,true,false);travel(p,w,home);}
                skillA=setupClass(a,"mage");skillB=setupClass(b,"druzhinnik");cdA=deadline(a,skillA);cdB=deadline(b,skillB);
                curios(a,"spark_ring");curios(b,"spark_ring");require(curio(a,"spark_ring")&&curio(b,"spark_ring"),"curio fixture");
                ManualStructureRecords.get(w).add(site,"site/academy",0,home,new BoundingBox(home.getX()-2,home.getY()-1,home.getZ()-2,home.getX()+2,home.getY()+2,home.getZ()+2));require(progress.record(site,AcademyProgress.Seal.MAGISTER),"site fixture");
                var vessel=ModEntities.FLYING_MORTAR.get().create(w);require(vessel!=null,"mortar fixture");vessel.fromItem(new ItemStack(ModItems.FLYING_MORTAR.get()),ua);vessel.setPos(home.getX()+2.5,home.getY()+.1,home.getZ()+2.5);vessel.cargo.setItem(0,new ItemStack(Items.GOLD_INGOT,17));vessel.cargo.setItem(8,new ItemStack(Items.DIAMOND,5));require(w.addFreshEntity(vessel),"mortar spawn");vesselId=vessel.getUUID();
                chestPos=home.offset(-2,0,2);w.setBlockAndUpdate(chestPos,Blocks.CHEST.defaultBlockState());var chest=(ChestBlockEntity)w.getBlockEntity(chestPos);require(chest!=null,"legacy chest");chest.setItem(0,legacyPouch());chest.setChanged();
                ask(dir,1,"both",OW,OW,"observe");return;
            }
            if(stage==1&&ack(dir,a,b,"both",OW,OW,"observe")){
                travel(a,end,new BlockPos(16,100,16));ask(dir,2,"both",END,OW,"observe");return;
            }
            if(stage==2&&ack(dir,a,b,"both",END,OW,"observe")){
                check("LC-01",dim(a).equals(END)&&dim(b).equals(OW)&&inventory(a,7)&&inventory(b,13),"A dimension change, B independent");
                travel(b,nether,new BlockPos(16,100,16));ask(dir,3,"both",END,NETHER,"observe");return;
            }
            if(stage==3&&ack(dir,a,b,"both",END,NETHER,"observe")){
                check("LC-02",dim(a).equals(END)&&dim(b).equals(NETHER)&&classOk(a,"mage",skillA,cdA)&&classOk(b,"druzhinnik",skillB,cdB),"simultaneous different dimensions retain class state");
                deadA=a;a.addEffect(new MobEffectInstance(MobEffects.POISON,600,0));a.kill();ask(dir,4,A,END,NETHER,"respawn");return;
            }
            if(stage==4&&ack(dir,a,b,A,END,NETHER,"respawn")){
                if(a==deadA||!a.isAlive()){require(ticks-requestedAt<1200,"A respawn timeout");return;}
                check("LC-03",dim(a).equals(OW)&&dim(b).equals(NETHER)&&!a.hasEffect(MobEffects.POISON)&&inventory(a,7)&&inventory(b,13),"A respawn independent, keepInventory, effect cleared");
                deadB=b;b.addEffect(new MobEffectInstance(MobEffects.POISON,600,0));b.kill();ask(dir,5,B,OW,NETHER,"respawn");return;
            }
            if(stage==5&&ack(dir,a,b,B,OW,NETHER,"respawn")){
                if(b==deadB||!b.isAlive()){require(ticks-requestedAt<1200,"B respawn timeout");return;}
                check("LC-04",dim(b).equals(OW)&&a.isAlive()&&!b.hasEffect(MobEffects.POISON)&&inventory(a,7)&&inventory(b,13),"B respawn independent");
                check("LC-05",classOk(a,"mage",skillA,cdA)&&classOk(b,"druzhinnik",skillB,cdB),"class and cooldown survive clone");
                check("LC-06",curio(a,"spark_ring")&&curio(b,"spark_ring"),"Curios survive keepInventory respawn");
                travel(a,end,new BlockPos(16,100,16));travel(b,nether,new BlockPos(16,100,16));ask(dir,6,"both",END,NETHER,"observe");return;
            }
            if(stage==6&&ack(dir,a,b,"both",END,NETHER,"observe")){
                check("LC-07",dim(a).equals(END)&&dim(b).equals(NETHER),"both can travel again after respawn");
                write(dir.resolve("checkpoint.txt"),String.join("\n",ua.toString(),ub.toString(),site.toString(),foreign.toString(),vesselId.toString(),coordinates(home),coordinates(chestPos),skillA,skillB,Long.toString(cdA),Long.toString(cdB))+"\n");finish(server,dir,"initial");return;
            }
            if(stage==20&&ack(dir,a,b,"both",END,NETHER,"observe")){
                check("LC-15",a.isAlive()&&b.isAlive()&&dim(a).equals(END)&&dim(b).equals(NETHER),"new clients observe restored dimensions");finish(server,dir,"restart");
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
