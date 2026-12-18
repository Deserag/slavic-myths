package org.slavicmyths.recoveryqa;

import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.registry.*;
import org.slavicmyths.kitchen.*;
import org.slavicmyths.textile.*;
import org.slavicmyths.ritual.*;
import org.slavicmyths.storage.*;
import org.slavicmyths.posad.*;
import org.slavicmyths.posad.PosadPopulationPlan.Role;

@EventBusSubscriber(modid="slavicmyths")
public final class DiskRecovery {
    private static final BlockPos BASE=new BlockPos(1024,80,1024),K=BASE.offset(3,0,3),W=BASE.offset(6,0,3),D=BASE.offset(9,0,3),A=BASE.offset(3,0,8),C=BASE.offset(6,0,8),N=BASE.offset(10,0,10);
    private static final int CX=BASE.getX()>>4,CZ=BASE.getZ()>>4;
    private static final UUID RESIDENT=UUID.fromString("6b4522a0-747c-4c96-8f1b-4bb93bb51665"),CITY=UUID.fromString("38697ab3-f24a-44bd-8dc6-29622296f482"),GUEST=UUID.fromString("7cf4d996-88c4-432b-922a-8d434876ec4c");
    private static Session active;
    private static void require(boolean value,String reason){if(!value)throw new IllegalStateException(reason);}
    private static Item item(String id){var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);require(BuiltInRegistries.ITEM.containsKey(key),"Missing "+key);return BuiltInRegistries.ITEM.get(key);}
    @SubscribeEvent public static void start(ServerStartedEvent e)throws Exception{
        var dir=System.getProperty("slavicmyths.diskrecovery");
        if(dir==null)return;
        active=new Session(e.getServer().overworld(),Path.of(dir));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(active==null||active.done)return;
        try{active.tick();}catch(Throwable ex){ex.printStackTrace();active.done=true;try{Files.writeString(active.root.resolve("failure.txt"),ex.toString());}catch(Exception ignored){}e.getServer().halt(false);}
    }
    private static final class Session{
        final ServerLevel w;final Path root;final boolean resume;
        int stage,ticks;boolean done;
        KitchenTile oldKitchen;PosadResidentEntity oldResident;
        final List<String> checks=new ArrayList<>();
        Session(ServerLevel w,Path root)throws Exception{
            this.w=w;this.root=root;resume=Files.exists(root.resolve("resume.flag"));
            require(!resume||Files.exists(root.resolve("durable.txt")),"Missing durable checkpoint");
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,w.getServer());w.setDayTime(6000);
            w.setChunkForced(CX,CZ,true);w.getChunk(CX,CZ);
        }
        void check(String id,boolean ok,String detail){
            require(ok,id+" "+detail);String line="PASS "+id+" "+detail;checks.add(line);System.out.println("DISK_QA "+line);
        }
        void next(int n){stage=n;ticks=0;}
        void place(BlockPos at,Block b){w.setBlockAndUpdate(at,b.defaultBlockState());}
        KitchenTile kitchen(){require(w.getBlockEntity(K) instanceof KitchenTile,"Missing kitchen");return (KitchenTile)w.getBlockEntity(K);}
        TextileStation wheel(){require(w.getBlockEntity(W) instanceof TextileStation,"Missing wheel");return (TextileStation)w.getBlockEntity(W);}
        StorageTile dryer(){require(w.getBlockEntity(D) instanceof StorageTile,"Missing dryer");return (StorageTile)w.getBlockEntity(D);}
        AltarTileEntity altar(){require(w.getBlockEntity(A) instanceof AltarTileEntity,"Missing altar");return (AltarTileEntity)w.getBlockEntity(A);}
        ChestBlockEntity chest(){require(w.getBlockEntity(C) instanceof ChestBlockEntity,"Missing chest");return (ChestBlockEntity)w.getBlockEntity(C);}
        PosadResidentEntity resident(){require(w.getEntity(RESIDENT) instanceof PosadResidentEntity,"Missing resident");return (PosadResidentEntity)w.getEntity(RESIDENT);}
        boolean loaded(){return w.getChunkSource().getChunkNow(CX,CZ)!=null;}
        void setup(){
            for(int x=1;x<15;x++)for(int z=1;z<15;z++)w.setBlock(BASE.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
            place(K,ModBlocks.KITCHEN_TABLE.get());place(W,Textiles.BLOCKS.get("spinning_wheel").get());place(A,ModBlocks.ALTAR.get());place(C,Blocks.CHEST);
            var rack=(StorageBlock)Household.BLOCKS.get(Household.Kind.DRY).get();var state=rack.defaultBlockState().setValue(StorageBlock.FACING,Direction.NORTH);
            w.setBlock(D,state,2);rack.setPlacedBy(w,D,state,null,new ItemStack(rack));
            var p=FakePlayerFactory.get(w,new GameProfile(GUEST,"DiskRecoveryQA"));p.getInventory().clearContent();p.getAbilities().instabuild=false;p.setPos(Vec3.atCenterOf(D));
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.RED_MUSHROOM));
            dryer().interact(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(D).add(-.3,0,0),Direction.NORTH,D,false));
            require(dryer().time[0]>0&&p.getMainHandItem().isEmpty(),"Dryer input not paid");
            dryer().progress[0]=Math.max(0,dryer().time[0]-100);dryer().setChanged();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(FirstRitual.ingredient(0)));altar().offer(p,InteractionHand.MAIN_HAND);
            require(altar().getStep()==1&&p.getMainHandItem().isEmpty(),"Altar input not paid");
            var k=kitchen();k.inventory.setItem(0,new ItemStack(item("rolling_pin")));k.inventory.setItem(2,new ItemStack(item("rye_flour"),3));k.inventory.setItem(3,new ItemStack(Items.WATER_BUCKET));
            require(wheel().insert(new ItemStack(item("flax_fiber"),8),8)==8,"Wheel input not accepted");
            var stack=new ItemStack(item("ovinnaya_zola"),7);var tag=new CompoundTag();tag.putInt("disk_qa_nonce",821606);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));chest().setItem(0,stack);chest().setItem(1,new ItemStack(Items.APPLE,17));
            var member=PosadPopulationPlan.roster().stream().filter(m->m.role()==Role.FARMER).findFirst().orElseThrow();
            var n=ModEntities.POSAD_RESIDENT.get().create(w);require(n!=null,"Resident factory");n.configure(new PosadPopulationPlan.WorldMember(RESIDENT,member,N.getX(),N.getZ()),CITY,N);n.setPos(Vec3.atCenterOf(N));n.setNoAi(true);n.setNoGravity(true);n.setPersistenceRequired();require(w.addFreshEntity(n),"Resident spawn failed");
            PosadGrievances.get(w).attacked(CITY,GUEST);
            oldKitchen=k;oldResident=n;
        }
        boolean chestOk(){
            var s=chest().getItem(0);var custom=s.get(DataComponents.CUSTOM_DATA);
            return s.is(item("ovinnaya_zola"))&&s.getCount()==7&&custom!=null&&custom.copyTag().getInt("disk_qa_nonce")==821606&&chest().getItem(1).is(Items.APPLE)&&chest().getItem(1).getCount()==17;
        }
        boolean blockedKitchenOk(){
            var k=kitchen();return k.busy()&&k.pending.is(item("rye_bread"))&&k.pending.getCount()==1&&k.inventory.getItem(2).isEmpty()&&k.inventory.getItem(3).isEmpty()&&k.inventory.getItem(6).is(Items.STONE)&&k.inventory.getItem(6).getCount()==64&&k.inventory.getItem(7).is(Items.BUCKET)&&k.inventory.getItem(7).getCount()==1;
        }
        boolean wheelOk(){
            var tag=wheel().saveWithoutMetadata(w.registryAccess());
            return tag.getInt("Input")+2*tag.getInt("Output")==8&&tag.getInt("Progress")>=0&&tag.getInt("Progress")<100;
        }
        boolean dryerOk(){
            var d=dryer();
            if(d.time[0]>0)return d.getItem(0).is(Items.RED_MUSHROOM)&&d.getItem(0).getCount()==1&&d.results[0].is(item("dried_mushrooms"))&&d.results[0].getCount()==1&&d.progress[0]>=0&&d.progress[0]<d.time[0];
            return d.getItem(0).is(item("dried_mushrooms"))&&d.getItem(0).getCount()==1&&d.results[0].isEmpty()&&d.progress[0]==0;
        }
        boolean residentOk(){
            var n=resident();return n.isAlive()&&n.getUUID().equals(RESIDENT)&&CITY.equals(n.city())&&n.role()==Role.FARMER&&w.getEntitiesOfClass(PosadResidentEntity.class,new AABB(BASE).inflate(20),e->CITY.equals(e.city())).size()==1;
        }
        boolean paidState(){return chestOk()&&blockedKitchenOk()&&wheelOk()&&dryerOk()&&altar().getStep()==1&&residentOk();}
        void receipt(String name)throws Exception{var tmp=root.resolve(name+".tmp");Files.writeString(tmp,String.join("\n",checks)+"\n");Files.move(tmp,root.resolve(name),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
        void tick()throws Exception{
            ticks++;
            if(stage==0){
                if(ticks<40||!loaded())return;
                if(resume){
                    if(w.getEntity(RESIDENT)==null){require(ticks<600,"Resident missing after restart");return;}
                    check("REC-05",chestOk()&&residentOk()&&PosadGrievances.get(w).hostile(CITY,GUEST),"disk restart preserves item components, entity identity and SavedData");
                    check("REC-06",blockedKitchenOk()&&wheelOk()&&dryerOk()&&altar().getStep()==1,"disk restart retains paid operations, no repeated input");
                    kitchen().inventory.setItem(6,ItemStack.EMPTY);next(4);return;
                }
                setup();next(1);return;
            }
            if(stage==1){
                if(ticks<10)return;
                require(kitchen().busy(),"Kitchen did not start native recipe");kitchen().inventory.setItem(6,new ItemStack(Items.STONE,64));
                check("REC-01",paidState(),"native paid kitchen, wheel, dryer and altar; exact chest data and resident");
                w.getServer().saveEverything(true,true,true);w.setChunkForced(CX,CZ,false);next(2);return;
            }
            if(stage==2){
                // ChunkMap drops the accessible holder before asynchronous save/unload callbacks
                // mark live block-entity and entity objects removed. Never reload early.
                boolean chunkPresent=loaded(),entityPresent=w.getEntity(RESIDENT)!=null;
                boolean blockRemoved=oldKitchen.isRemoved(),entityRemoved=oldResident.isRemoved();
                if(ticks%100==0)System.out.println("DISK_QA_UNLOAD_WAIT tick="+ticks+" chunk="+chunkPresent+" entity="+entityPresent+" blockRemoved="+blockRemoved+" entityRemoved="+entityRemoved);
                require(ticks<1800,"Remote chunk or entity never fully unloaded: chunk="+chunkPresent+" entity="+entityPresent+" blockRemoved="+blockRemoved+" entityRemoved="+entityRemoved);
                if(chunkPresent||entityPresent||!blockRemoved||!entityRemoved)return;
                check("REC-02",true,"actual chunk absent, resident absent and both old instances removed");
                w.setChunkForced(CX,CZ,true);w.getChunk(CX,CZ);next(3);return;
            }
            if(stage==3){
                if(ticks<40||!loaded()||w.getEntity(RESIDENT)==null){require(ticks<600,"Chunk reload did not restore entity");return;}
                check("REC-03",kitchen()!=oldKitchen&&resident()!=oldResident&&paidState(),"new chunk/entity instances preserve exact paid state");
                check("REC-04",PosadGrievances.get(w).hostile(CITY,GUEST),"settlement SavedData survives chunk unload");
                w.getServer().saveEverything(true,true,true);receipt("durable.txt");System.out.println("DISK_QA_DURABLE_FLUSH");done=true;return;
            }
            if(stage==4){
                var k=kitchen();if(k.busy()||wheel().npcOutput().getCount()!=4||dryer().time[0]>0){require(ticks<1200,"Native production failed to finish");return;}
                require(k.inventory.getItem(6).is(item("rye_bread"))&&k.inventory.getItem(6).getCount()==1,"Bread result lost");
                require(dryerOk(),"Dryer result lost");next(5);return;
            }
            if(stage==5&&ticks>=40){
                var k=kitchen();
                check("REC-07",!k.busy()&&k.pending.isEmpty()&&k.inventory.getItem(6).is(item("rye_bread"))&&k.inventory.getItem(6).getCount()==1&&k.inventory.getItem(7).is(Items.BUCKET)&&k.inventory.getItem(7).getCount()==1&&wheelOk()&&wheel().npcOutput().getCount()==4&&dryerOk(),"native completion exactly once, no extra output after 40 ticks");
                var p=FakePlayerFactory.get(w,new GameProfile(GUEST,"DiskRecoveryQA"));p.getInventory().clearContent();p.getAbilities().instabuild=false;p.setPos(Vec3.atCenterOf(A));
                for(int i=1;i<FirstRitual.STEPS;i++){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(FirstRitual.ingredient(i)));altar().offer(p,InteractionHand.MAIN_HAND);}
                check("REC-08",altar().getStep()==0&&p.getInventory().countItem(FirstRitual.result().getItem())==1&&chestOk()&&residentOk(),"partially paid ritual completed once after real restart");
                w.setChunkForced(CX,CZ,false);w.getServer().saveEverything(true,true,true);receipt("recovered.txt");done=true;w.getServer().halt(false);
            }
        }
    }
    private DiskRecovery(){}
}
