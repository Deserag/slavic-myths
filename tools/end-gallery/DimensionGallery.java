package org.slavicmyths.verify.safety;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.entity.creatures.end.EndFaunaSpecies;
import org.slavicmyths.worldgen.GalleryExhibits;
import org.slavicmyths.entity.creatures.end.dragon.EndDragonProfile;
import org.slavicmyths.entity.creatures.end.dragon.EndFamilyDragon;
import org.slavicmyths.entity.creatures.end.sirin.SirinGuard;
import org.slavicmyths.entity.creatures.end.sirin.SirinGuardProfile;

@EventBusSubscriber(modid="ship_client_safety")
public final class DimensionGallery {
    private static final int FLOOR=70;
    private static final BlockPos ENTRANCE=new BlockPos(2,FLOOR+1,0);
    private record Spec(String id,int width,int depth,int height,int rise,int variant,boolean water) {}
    private record Exhibit(Spec spec,UUID uuid,BlockPos center,int side) {}
    private static final List<Exhibit> exhibits=new ArrayList<>();
    private static final java.util.Set<ChunkPos> tickets=new java.util.HashSet<>();
    private static int ticks;
    private static volatile boolean saved;
    private static final String[] NETHER={
        "zharenitsa","magma_lord","posten","grove_guardian","cursed_mytar","bauk","morova_deva","trizna_prince",
        "posad_resident","nether_retainer","coal_crawler","ash_spirit","pekelnik","sparkling","heat_salamander",
        "slag_crab","vent_golem","sheptun","oskolnik","gulokryl","ekhovik","griboshmyg","navka","rootling",
        "bone_crawler","navya_wisp",
        "minecraft:wither","minecraft:ghast","minecraft:blaze","minecraft:magma_cube","minecraft:wither_skeleton",
        "minecraft:piglin","minecraft:piglin_brute","minecraft:zombified_piglin","minecraft:hoglin","minecraft:zoglin",
        "minecraft:strider","minecraft:skeleton","minecraft:enderman"
    };
    private static final String[] END_SUPPORT={
        "academy_mor_student_spirit","academy_mor_student_zombie","academy_archive_book",
        "academy_dream_mirror","academy_magister_folio","academy_magister_echo","academy_mentor_student",
        "academy_mentor_root","academy_mentor_core","mother_bone_construct","ritual_idol","ritual_spirit","koschei_skeleton",
        "minecraft:enderman","minecraft:shulker","minecraft:endermite","minecraft:ender_dragon"
    };

    private static List<Spec> end(){
        var specs=new ArrayList<Spec>();
        for(int i=0;i<EndGallery.BOSSES.length;i++){
            String id=EndGallery.BOSSES[i];
            specs.add(switch(id){
                case "great_sky_whale" -> new Spec(id,170,152,62,18,0,false);
                case "academy_bookworm" -> new Spec(id,42,45,21,0,0,false);
                case "academy_primordial_mor" -> new Spec(id,28,30,17,0,0,false);
                case "mother_of_dragons" -> i==13 ? new Spec(id,38,44,32,8,1,false) : normal(id);
                default -> normal(id);
            });
        }
        for(var kind:EndFaunaSpecies.values()){
            boolean water=kind.aquatic();
            int width=Math.max(9,(int)Math.ceil(kind.width*1.6)+4),depth=Math.max(10,(int)Math.ceil(kind.length*1.6)+4);
            specs.add(new Spec(kind.id,width,depth,Math.max(9,(int)Math.ceil(kind.height)+10),
                kind==EndFaunaSpecies.SKY_WHALE?8:kind.ground()||water?0:3,0,water));
        }
        for(int variant=0;variant<3;variant++){
            specs.add(new Spec("end_family_dragon",26,28,18,variant==0?0:3,variant,false));
            specs.add(new Spec("sirin_guard",11,12,10,0,variant,false));
        }
        for(String id:END_SUPPORT)specs.add(id.equals("minecraft:ender_dragon")?
            new Spec(id,39,44,25,7,0,false):normal(id));
        return specs;
    }

    private static Spec normal(String id){
        boolean large=id.equals("minecraft:ghast")||id.equals("minecraft:wither");
        return new Spec(id,large?17:11,large?21:15,large?16:12,large?3:0,0,false);
    }

    @SubscribeEvent
    public static void build(ServerStartedEvent event){
        if(!Boolean.getBoolean("slavicmyths.dimensionGallery"))return;
        if(!event.getServer().getWorldData().getLevelName().equals(GalleryExhibits.WORLD))
            throw new IllegalStateException("Select the isolated creatures gallery save");
        var world=event.getServer().overworld();
        if(!world.getBlockState(ENTRANCE.below()).isAir())
            throw new IllegalStateException("Gallery entrance already occupied");
        var rules=world.getGameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,event.getServer());
        rules.getRule(GameRules.RULE_RANDOMTICKING).set(0,event.getServer());
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false,event.getServer());
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false,event.getServer());
        rules.getRule(GameRules.RULE_MOBGRIEFING).set(false,event.getServer());
        rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0,event.getServer());
        world.setDayTime(6000);
        world.setDefaultSpawnPos(ENTRANCE,-90);
        int north=buildSide(world,java.util.Arrays.stream(NETHER).map(DimensionGallery::normal).toList(),-1);
        int south=buildSide(world,end(),1);
        int length=Math.max(north,south);
        EndGallery.fill(world,0,FLOOR,-5,length,FLOOR,5,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        EndGallery.fill(world,0,FLOOR,-5,length,FLOOR,-5,Blocks.RED_NETHER_BRICKS.defaultBlockState());
        EndGallery.fill(world,0,FLOOR,5,length,FLOOR,5,Blocks.PURPUR_BLOCK.defaultBlockState());
        for(int x=0;x<=length;x+=8)EndGallery.set(world,new BlockPos(x,FLOOR,0),Blocks.SEA_LANTERN.defaultBlockState());
        EndGallery.sign(world,new BlockPos(2,FLOOR+1,-3),Component.literal("?? / NETHER"),Component.empty(),Component.empty());
        EndGallery.sign(world,new BlockPos(2,FLOOR+1,3),Component.literal("???? / END"),Component.empty(),Component.empty());
        System.out.printf("DIMENSION_GALLERY_BUILT nether=%d end=%d%n",NETHER.length,exhibits.size()-NETHER.length);
    }

    private static int buildSide(ServerLevel world,List<Spec> specs,int side){
        int left=8,index=0;
        for(var spec:specs){
            int right=left+spec.width-1,x=(left+right)/2;
            int front=side*6,back=side*(6+spec.depth);
            int minZ=Math.min(front,back),maxZ=Math.max(front,back);
            int top=FLOOR+spec.height;
            BlockState frame=(side<0?Blocks.POLISHED_BLACKSTONE_BRICKS:Blocks.END_STONE_BRICKS).defaultBlockState();
            var glass=Blocks.GLASS.defaultBlockState();
            EndGallery.fill(world,left,FLOOR,minZ,right,FLOOR,maxZ,frame);
            EndGallery.fill(world,left,FLOOR+1,minZ,left,top,maxZ,frame);
            EndGallery.fill(world,right,FLOOR+1,minZ,right,top,maxZ,frame);
            EndGallery.fill(world,left+1,FLOOR+1,back,right-1,top,back,frame);
            EndGallery.fill(world,left+1,FLOOR+1,front,right-1,top,front,glass);
            EndGallery.fill(world,left+1,top,minZ+1,right-1,top,maxZ-1,glass);
            for(int z=minZ+2;z<maxZ;z+=4)EndGallery.set(world,new BlockPos(x,FLOOR,z),Blocks.SEA_LANTERN.defaultBlockState());
            if(spec.water)EndGallery.fill(world,left+1,FLOOR+1,minZ+1,right-1,FLOOR+4,maxZ-1,Blocks.WATER.defaultBlockState());
            var at=new BlockPos(x,FLOOR+1+spec.rise,(front+back)/2);
            place(world,spec,at,side);
            var id=key(spec.id);
            var type=BuiltInRegistries.ENTITY_TYPE.get(id);
            String label=variantLabel(spec);
            EndGallery.sign(world,new BlockPos(x,FLOOR+1,side*4),Component.literal(String.format("%02d",++index)),
                type.getDescription(),Component.literal(label));
            left=right+3;
        }
        return left;
    }

    private static void place(ServerLevel world,Spec spec,BlockPos at,int side){
        var id=key(spec.id);
        var type=BuiltInRegistries.ENTITY_TYPE.get(id);
        if(!BuiltInRegistries.ENTITY_TYPE.containsKey(id))throw new IllegalStateException("Unknown exhibit "+id);
        var entity=type.create(world);
        if(entity==null)throw new IllegalStateException("Could not create "+id);
        float yaw=side<0?0:180;
        entity.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,yaw,0);
        if(entity instanceof Mob mob){
            mob.setYBodyRot(yaw);
            mob.setYHeadRot(yaw);
            if(mob instanceof EndFamilyDragon dragon)dragon.configure(EndDragonProfile.byId(spec.variant),at);
            if(mob instanceof SirinGuard guard)guard.configure(SirinGuardProfile.byId(spec.variant),at);
            if(mob instanceof org.slavicmyths.entity.boss.end.academy.Bookworm worm)worm.bind(at);
            if(spec.id.equals("mother_of_dragons")&&spec.variant==1){
                var n=mob.saveWithoutId(new CompoundTag());
                n.putInt("MotherPhase",2);
                n.putBoolean("MotherDragonForm",true);
                n.putBoolean("MotherAir",true);
                mob.load(n);
            }
            if(mob instanceof net.minecraft.world.entity.monster.piglin.AbstractPiglin piglin)piglin.setImmuneToZombification(true);
            if(mob instanceof net.minecraft.world.entity.monster.hoglin.Hoglin hoglin)hoglin.setImmuneToZombification(true);
            if(mob instanceof net.minecraft.world.entity.monster.MagmaCube cube)cube.setSize(3,true);
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        entity.addTag(GalleryExhibits.TAG);
        entity.setInvulnerable(true);
        entity.setSilent(true);
        entity.setNoGravity(true);
        var chunk=new ChunkPos(at);
        if(tickets.add(chunk))world.setChunkForced(chunk.x,chunk.z,true);
        if(!world.addFreshEntity(entity))throw new IllegalStateException("Could not place "+id);
        exhibits.add(new Exhibit(spec,entity.getUUID(),at,side));
    }

    private static ResourceLocation key(String id){
        return ResourceLocation.parse(id.contains(":")?id:"slavicmyths:"+id);
    }

    private static String variantLabel(Spec spec){
        return switch(spec.id){
            case "mother_of_dragons" -> spec.variant==0?"Human":"Dragon";
            case "end_family_dragon" -> EndDragonProfile.byId(spec.variant).name();
            case "sirin_guard" -> SirinGuardProfile.byId(spec.variant).name();
            default -> "";
        };
    }

    @SubscribeEvent
    public static void verify(ServerTickEvent.Post event){
        if(!Boolean.getBoolean("slavicmyths.dimensionGallery")||saved||exhibits.isEmpty())return;
        var world=event.getServer().overworld();
        if(world.players().isEmpty()||++ticks<100)return;
        for(var exhibit:exhibits){
            var entity=world.getEntity(exhibit.uuid);
            if(entity==null||!entity.isAlive()||!GalleryExhibits.contains(entity)
                    ||entity instanceof Mob mob&&!mob.isNoAi()
                    ||entity.position().distanceToSqr(exhibit.center.getX()+.5,exhibit.center.getY(),exhibit.center.getZ()+.5)>16)
                throw new IllegalStateException("Missing or displaced exhibit "+exhibit.spec.id);
            System.out.printf("DIMENSION_GALLERY_VERIFIED %s %s %s%n",exhibit.side<0?"nether":"end",key(exhibit.spec.id),exhibit.uuid);
        }
        var visitor=world.players().getFirst();
        visitor.teleportTo(world,2.5,FLOOR+1,.5,-90,0);
        if(!event.getServer().saveEverything(false,true,true))throw new IllegalStateException("Gallery save failed");
        for(var chunk:tickets)world.setChunkForced(chunk.x,chunk.z,false);
        if(!event.getServer().saveEverything(false,true,true))throw new IllegalStateException("Gallery final save failed");
        saved=true;
        System.out.printf("DIMENSION_GALLERY_SAVED total=%d%n",exhibits.size());
    }

    @EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
    public static final class CloseAfterSave{
        @SubscribeEvent
        public static void close(ClientTickEvent.Post event){
            if(saved&&Boolean.getBoolean("slavicmyths.dimensionGallery"))Minecraft.getInstance().stop();
        }
    }

    private DimensionGallery(){}
}
