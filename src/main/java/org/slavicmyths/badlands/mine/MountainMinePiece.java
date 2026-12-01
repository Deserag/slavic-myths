package org.slavicmyths.badlands.mine;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.badlands.light.BadlandsLights;

public final class MountainMinePiece extends StructurePiece {
    private final MountainMinePlan plan;
    private final BlockPos origin;
    private final int entranceHeight;
    public MountainMinePiece(MountainMinePlan plan,BlockPos origin,int entranceHeight){
        super(MountainMineStructure.PIECE.get(),0,new BoundingBox(origin.getX()-MountainMinePlan.RADIUS,origin.getY()+MountainMinePlan.BOTTOM,origin.getZ()-MountainMinePlan.RADIUS,
            origin.getX()+MountainMinePlan.RADIUS,origin.getY()+Math.max(MountainMinePlan.TOP,entranceHeight+2),origin.getZ()+MountainMinePlan.RADIUS));
        this.plan=plan;this.origin=origin;this.entranceHeight=entranceHeight;
    }
    public MountainMinePiece(CompoundTag n){
        super(MountainMineStructure.PIECE.get(),n);
        plan=new MountainMinePlan(n.getLong("Seed"),n.getInt("MineVersion"));origin=BlockPos.of(n.getLong("Origin"));entranceHeight=n.getInt("EntranceHeight");
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag n){
        n.putInt("MineVersion",plan.version);n.putLong("Seed",plan.seed);n.putLong("Origin",origin.asLong());n.putInt("EntranceHeight",entranceHeight);
    }
    private BlockState stone(int x,int y,int z,MountainMinePlan.Zone zone){
        int wy=origin.getY()+y;
        int v=(int)Math.floorMod(plan.hash(x,y,z),100);
        int vein=plan.vein(x,y,z);
        if(vein>=0){
            if(vein<13)return (wy<0?Blocks.DEEPSLATE_COPPER_ORE:Blocks.COPPER_ORE).defaultBlockState();
            if(vein<23)return (wy<0?Blocks.DEEPSLATE_IRON_ORE:Blocks.IRON_ORE).defaultBlockState();
            if(vein<30&&wy<=32)return (wy<0?Blocks.DEEPSLATE_GOLD_ORE:Blocks.GOLD_ORE).defaultBlockState();
            if(vein<33&&wy<=16)return (wy<0?Blocks.DEEPSLATE_DIAMOND_ORE:Blocks.DIAMOND_ORE).defaultBlockState();
            if(vein<38&&wy<=16)return (wy<0?Blocks.DEEPSLATE_REDSTONE_ORE:Blocks.REDSTONE_ORE).defaultBlockState();
            if(vein<44&&wy<=64)return (wy<0?Blocks.DEEPSLATE_LAPIS_ORE:Blocks.LAPIS_ORE).defaultBlockState();
            if(vein<50&&wy>=0)return Blocks.COAL_ORE.defaultBlockState();
            if(vein<57)return MountainMineBlocks.get("malachite_ore").defaultBlockState();
            if(vein<64)return MountainMineBlocks.get("jasper_ore").defaultBlockState();
            if(vein<71)return MountainMineBlocks.get("agate_ore").defaultBlockState();
            if(vein<77&&wy<=72)return ModBlocks.SILVER_ORE.get().defaultBlockState();
        }
        if(plan.version>=2){
            if(zone==MountainMinePlan.Zone.GEODE&&v<32)return Blocks.CALCITE.defaultBlockState();
            if(zone==MountainMinePlan.Zone.WORKSHOP)return MountainMineBlocks.get(v<12?"cracked_mountain_stone_bricks":"mountain_stone_bricks").defaultBlockState();
            if(zone==MountainMinePlan.Zone.HUB&&v<15)return MountainMineBlocks.get("mountain_stone_bricks").defaultBlockState();
        }
        if(zone==MountainMinePlan.Zone.CRYSTAL&&v<22)return MountainMineBlocks.get("mineralized_stone").defaultBlockState();
        if(zone==MountainMinePlan.Zone.DEPOSIT&&v<7)return MountainMineBlocks.get("ore_rubble").defaultBlockState();
        if(zone==MountainMinePlan.Zone.MINE&&v<8)return MountainMineBlocks.get(v<2?"cracked_mountain_stone_bricks":"mountain_stone_bricks").defaultBlockState();
        return MountainMineBlocks.get(wy<0?"dark_mountain_slate":v<12?"copper_bearing_stone":"layered_mountain_stone").defaultBlockState();
    }
    // Deterministic floor lighting: preserve ores, dripstone growth, solid floors and headroom.
    // The strongest existing source is reserved for the largest chambers.
    public static BlockState floorLight(MountainMinePlan plan,int x,int z,MountainMinePlan.Column inner){
        if(inner==null)return null;
        int spacing=inner.zone()==MountainMinePlan.Zone.TUNNEL?4:6;
        if(Math.floorMod(x,spacing)!=0||Math.floorMod(z,spacing)!=0)return null;
        int vein=plan.vein(x,inner.floor(),z);
        if(vein>=0&&vein<77)return null;
        if(inner.zone()==MountainMinePlan.Zone.CRYSTAL&&(Math.floorMod(plan.hash(x,0,z),29)==0||Math.floorMod(plan.hash(x+1,0,z),29)==0))return null;
        return switch(inner.zone()){
            case LAIR,CRYSTAL,GEODE,CAVERN -> BadlandsLights.SUN_HEART.get().defaultBlockState();
            default -> BadlandsLights.GLOWING_COAL.get().defaultBlockState();
        };
    }
    private BlockState formation(int x,int y,int z,MountainMinePlan.Column inner){
        if(inner.zone()==MountainMinePlan.Zone.CRYSTAL){
            long h=plan.hash(x,0,z);
            if(Math.floorMod(h,29)==0){
                if(y==inner.floor()+1)return Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(BlockStateProperties.VERTICAL_DIRECTION,Direction.UP);
                if(y==inner.roof()-1)return Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(BlockStateProperties.VERTICAL_DIRECTION,Direction.DOWN);
            }
            if(Math.floorMod(h,41)==0&&y==inner.floor()+1)return org.slavicmyths.badlands.BadlandsBlocks.get("malachite_block").defaultBlockState();
        }
        if(plan.version>=2){
            int h=y-inner.floor(),v=(int)Math.floorMod(plan.hash(x,0,z),100);
            if(inner.zone()==MountainMinePlan.Zone.WORKSHOP){
                if(h==1&&Math.floorMod(x,7)==0&&Math.floorMod(z,5)==0)return Blocks.CRAFTING_TABLE.defaultBlockState();
                if(h==1&&Math.floorMod(x,7)==1&&Math.floorMod(z,5)==0)return Blocks.FURNACE.defaultBlockState();
                if(h==2&&Math.floorMod(x,11)==0&&Math.floorMod(z,9)==0)return Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,false);
                if(h==1&&Math.floorMod(x,11)==0&&Math.floorMod(z,9)==0)return MountainMineBlocks.get("mountain_stone_bricks").defaultBlockState();
            }
            if(inner.zone()==MountainMinePlan.Zone.GEODE&&h==1){
                if(v<7)return Blocks.AMETHYST_BLOCK.defaultBlockState();
                if(v<12)return org.slavicmyths.badlands.BadlandsBlocks.get("agate_block").defaultBlockState();
                if(v<17)return org.slavicmyths.badlands.BadlandsBlocks.get("jasper_block").defaultBlockState();
            }
            if(inner.zone()==MountainMinePlan.Zone.CAVERN&&v<4&&h<=Math.min(3,inner.roof()-inner.floor()-2))
                return MountainMineBlocks.get("layered_mountain_stone").defaultBlockState();
            if(inner.zone()==MountainMinePlan.Zone.HUB&&h==1&&v<3)return MountainMineBlocks.get("luminous_dripstone_base").defaultBlockState();
        }
        if(inner.zone()==MountainMinePlan.Zone.MINE&&Math.floorMod(x,13)==0&&Math.floorMod(z,11)==0&&y>inner.floor()&&y<inner.roof())return Blocks.OAK_LOG.defaultBlockState();
        if(y==inner.floor()+1&&(inner.zone()==MountainMinePlan.Zone.TUNNEL||inner.zone()==MountainMinePlan.Zone.ENTRY||inner.zone()==MountainMinePlan.Zone.MINE)
            &&Math.floorMod(x,6)==2&&Math.floorMod(z,6)==2)return BadlandsLights.FIRE_TORCH.get().defaultBlockState();
        return Blocks.CAVE_AIR.defaultBlockState();
    }
    @Override public void postProcess(WorldGenLevel w,StructureManager sm,ChunkGenerator g,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        render(w,clip);
        BlockPos center=AspidLairRecords.center(origin,plan);
        if((center.getX()>>4)==chunk.x&&(center.getZ()>>4)==chunk.z){
            var level=w.getLevel();level.getServer().execute(()->AspidLairRecords.get(level).register(center));
        }
    }
    void completeManual(net.minecraft.server.level.ServerLevel w){AspidLairRecords.get(w).register(AspidLairRecords.center(origin,plan));}
    // Shared with the bounded developer generation command.
    void render(WorldGenLevel w,BoundingBox clip){
        var bounds=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        for(int wx=Math.max(bounds.minX(),clip.minX());wx<=Math.min(bounds.maxX(),clip.maxX());wx++)for(int wz=Math.max(bounds.minZ(),clip.minZ());wz<=Math.min(bounds.maxZ(),clip.maxZ());wz++){
            int x=wx-origin.getX(),z=wz-origin.getZ();
            var outer=plan.column(x,z,2);var inner=plan.column(x,z,0);
            boolean shaft=Math.abs(x-plan.entry.x())<=2&&Math.abs(z-plan.entry.z())<=2;
            if(outer==null&&!shaft)continue;
            int lo=outer==null?plan.entry.y():outer.floor()-2;
            int hi=outer==null?plan.entry.y()+1:outer.roof()+2;
            if(inner!=null){lo=Math.min(lo,inner.floor()-2);hi=Math.max(hi,inner.roof()+2);}
            if(shaft){lo=Math.min(lo,plan.entry.y());hi=Math.max(hi,entranceHeight+1);}
            for(int y=Math.max(lo,clip.minY()-origin.getY());y<=Math.min(hi,clip.maxY()-origin.getY());y++){
                p.set(wx,origin.getY()+y,wz);
                if(w.getBlockState(p).is(Blocks.BEDROCK)||w.getBlockEntity(p)!=null)continue;
                BlockState state;
                if(shaft&&y>plan.entry.y()&&y<=entranceHeight){
                    int dx=x-plan.entry.x(),dz=z-plan.entry.z();
                    if(dz==2&&dx==0||y>plan.entry.y()+4&&(Math.abs(dx)==2||Math.abs(dz)==2))state=dx==2&&dz==0&&Math.floorMod(y-plan.entry.y(),5)==0?BadlandsLights.GLOWING_COAL.get().defaultBlockState():MountainMineBlocks.get("mountain_stone_bricks").defaultBlockState();
                    else if(dz==1&&dx==0)state=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
                    else state=Blocks.CAVE_AIR.defaultBlockState();
                }else if(shaft&&y==entranceHeight+1)state=Blocks.AIR.defaultBlockState();
                else if(inner!=null&&y>inner.floor()&&y<inner.roof())state=formation(x,y,z,inner);
                else if(inner!=null&&inner.zone()==MountainMinePlan.Zone.CRYSTAL&&(y==inner.floor()||y==inner.roof())&&Math.floorMod(plan.hash(x,0,z),29)==0)
                    state=Blocks.DRIPSTONE_BLOCK.defaultBlockState();
                else if(inner!=null&&inner.zone()==MountainMinePlan.Zone.CRYSTAL&&y==inner.roof()+1&&Math.floorMod(plan.hash(x,0,z),29)==0)
                    state=Blocks.WATER.defaultBlockState();
                else if(inner!=null&&inner.zone()==MountainMinePlan.Zone.CRYSTAL&&(y==inner.floor()||y==inner.roof())&&Math.floorMod(plan.hash(x+1,0,z),29)==0)
                    state=MountainMineBlocks.get("luminous_dripstone_base").defaultBlockState();
                else if(inner!=null&&y==inner.floor()){
                    BlockState light=floorLight(plan,x,z,inner);
                    state=light!=null?light:stone(x,y,z,outer==null?MountainMinePlan.Zone.ENTRY:outer.zone());
                }
                else state=stone(x,y,z,outer==null?MountainMinePlan.Zone.ENTRY:outer.zone());
                w.setBlock(p,state,2);
            }
        }
    }
}
