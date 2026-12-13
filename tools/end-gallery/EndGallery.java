package org.slavicmyths.verify.safety;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.nio.file.Files;
import java.nio.file.Path;

@EventBusSubscriber(modid="ship_client_safety")
public final class EndGallery {
    static final int FLOOR = 64;
    static final int VIEW_Z = 0;
    static final int FIRST_CENTER = 16;
    static final int ROOM_STEP = 25;
    static final String[] BOSSES = {
        "academy_void_architect","academy_magister","academy_primordial_mor",
        "academy_mentor","academy_bookworm","academy_dream_eater","academy_archalchemist",
        "koschei","sirin","stargazer","lighthouse_guardian","chernorizets",
        "mother_of_dragons","mother_of_dragons","great_sky_whale"
    };

    static int center(int i) {
        return i==14?445:i==13?347:FIRST_CENTER+i*ROOM_STEP;
    }

    @SubscribeEvent
    public static void build(ServerStartedEvent event) throws Exception {
        if (!Boolean.getBoolean("slavicmyths.endGallery")) return;
        ServerLevel world = event.getServer().overworld();
        if (!event.getServer().getWorldData().getLevelName().equals("End Gallery")) {
            throw new IllegalStateException("Select the isolated End Gallery save");
        }
        var spawn = new BlockPos(3,FLOOR+1,VIEW_Z);
        if (world.getBlockState(spawn.below()).is(Blocks.POLISHED_BLACKSTONE)) return;
        var ids = Files.readAllLines(Path.of("blocks.txt")).stream()
            .filter(line -> !line.isBlank() && !line.startsWith("#")).distinct().toList();
        var rules = world.getGameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,event.getServer());
        rules.getRule(GameRules.RULE_RANDOMTICKING).set(0,event.getServer());
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false,event.getServer());
        world.setDayTime(6000);
        world.setDefaultSpawnPos(spawn,-90);
        int corridorEnd=Math.max(452,ids.size()*3+7);
        fill(world,0,FLOOR,-4,corridorEnd,FLOOR,4,Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        fill(world,0,FLOOR,0,corridorEnd,FLOOR,0,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        for(int i=0;i<ids.size();i++) showcase(world,ids.get(i),i*3+5);
        for(int i=0;i<BOSSES.length;i++) room(world,i);
        sign(world,new BlockPos(1,FLOOR+1,-2),Component.literal("END GALLERY"),Component.literal("Bosses: north"),Component.literal("Blocks: south"));
        System.out.printf("END_GALLERY_READY rooms=%d blocks=%d%n",BOSSES.length,ids.size());
    }

    private static void room(ServerLevel w,int i) {
        String id=BOSSES[i];
        boolean whale=id.equals("great_sky_whale");
        boolean dragon=i==13;
        int x=center(i);
        int half=whale?65:dragon?17:11;
        int rear=whale?-132:dragon?-57:-40;
        int top=FLOOR+(whale?63:dragon?37:30);
        var glass=Blocks.GLASS.defaultBlockState();
        fill(w,x-half,FLOOR,rear,x+half,FLOOR,-5,Blocks.SMOOTH_BASALT.defaultBlockState());
        fill(w,x-half,FLOOR+1,-5,x+half,top,-5,glass);
        fill(w,x-half,FLOOR+1,rear,x+half,top,rear,glass);
        fill(w,x-half,FLOOR+1,rear+1,x-half,top,-6,glass);
        fill(w,x+half,FLOOR+1,rear+1,x+half,top,-6,glass);
        fill(w,x-half,top,rear,x+half,top,-5,glass);
        for(int px=x-half+3;px<=x+half-2;px+=6)
            fill(w,px,FLOOR,rear+3,px,FLOOR,-8,Blocks.SEA_LANTERN.defaultBlockState());
        var type=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
        if (!(type.create(w) instanceof Mob boss)) throw new IllegalStateException("Missing boss "+id);
        int y=FLOOR+(whale?15:dragon?8:1);
        int z=whale?-62:dragon?-29:-19;
        boss.moveTo(x+.5,y,z+.5,0,0);
        boss.setYBodyRot(0);
        boss.setYHeadRot(0);
        boss.setNoAi(true);
        boss.setInvulnerable(true);
        boss.setPersistenceRequired();
        boss.setNoGravity(true);
        if(dragon){
            var n=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            n.putInt("MotherPhase",2);
            n.putBoolean("MotherDragonForm",true);
            n.putBoolean("MotherAir",true);
            boss.load(n);
        }
        if(!w.addFreshEntity(boss)) throw new IllegalStateException("Could not place "+id);
        sign(w,new BlockPos(x,FLOOR+1,-3),type.getDescription(),
            dragon?Component.literal("Dragon form"):Component.empty(),Component.empty());
        System.out.printf("END_GALLERY_BOSS %s x=%d y=%d z=%d%n",id,x,y,z);
    }

    private static void showcase(ServerLevel w,String id,int x) {
        var block=BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
        if(block==Blocks.AIR)throw new IllegalStateException("Unknown exhibit block "+id);
        var at=new BlockPos(x,FLOOR+2,7);
        fill(w,x-1,FLOOR,5,x+1,FLOOR,9,Blocks.SMOOTH_STONE.defaultBlockState());
        set(w,at.below(),Blocks.SEA_LANTERN.defaultBlockState());
        var state=block.defaultBlockState();
        if(state.hasProperty(BlockStateProperties.PERSISTENT))state=state.setValue(BlockStateProperties.PERSISTENT,true);
        if(!state.canSurvive(w,at)){
            for(var substrate:new Block[]{Blocks.DIRT,Blocks.END_STONE,Blocks.SAND,Blocks.STONE}){
                set(w,at.below(),substrate.defaultBlockState());
                if(state.canSurvive(w,at)) break;
            }
        }
        if(state.hasProperty(BlockStateProperties.WATERLOGGED)&&id.startsWith("lake_"))
            state=state.setValue(BlockStateProperties.WATERLOGGED,true);
        if(block instanceof DoorBlock){
            set(w,at,state.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));
            set(w,at.above(),state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
        }else set(w,at,state);
        sign(w,new BlockPos(x,FLOOR+1,5),block.getName(),Component.empty(),Component.empty());
    }

    static void sign(ServerLevel w,BlockPos at,Component a,Component b,Component c) {
        set(w,at,Blocks.BIRCH_SIGN.defaultBlockState());
        if(w.getBlockEntity(at) instanceof SignBlockEntity sign){
            sign.setText(sign.getFrontText().setMessage(0,a).setMessage(1,b).setMessage(2,c),true);
            sign.setText(sign.getBackText().setMessage(0,a).setMessage(1,b).setMessage(2,c),false);
            sign.setChanged();
        }
    }

    static void fill(ServerLevel w,int x0,int y0,int z0,int x1,int y1,int z1,BlockState state) {
        var at=new BlockPos.MutableBlockPos();
        for(int z=z0;z<=z1;z++)for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)set(w,at.set(x,y,z),state);
    }

    static void set(ServerLevel w,BlockPos at,BlockState state) {
        w.setBlock(at,state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
    }
}
