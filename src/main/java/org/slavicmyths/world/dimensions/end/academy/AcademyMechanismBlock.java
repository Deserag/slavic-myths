package org.slavicmyths.world.dimensions.end.academy;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Local, explicitly operated arcane circuits. Charge is persisted in block states; never loads chunks. */
public final class AcademyMechanismBlock extends Block {
    public enum Role { SOURCE,CONDUIT,CELL,ACTIVATOR,SEAL,ANCHOR,PORTAL,DEVICE,ABSORBER }
    public static final IntegerProperty CHARGE=IntegerProperty.create("charge",0,4);
    public static final BooleanProperty FAULT=BooleanProperty.create("fault");
    static final int LIMIT=128,RANGE=32;
    private final Role role;
    public AcademyMechanismBlock(Role role,Properties properties){
        super(properties);this.role=role;
        registerDefaultState(defaultBlockState().setValue(CHARGE,0).setValue(FAULT,false));
    }
    public Role role(){return role;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(CHARGE,FAULT);}
    public static int light(BlockState s){return s.getValue(FAULT)?4:s.getValue(CHARGE)>0?12:1;}
    private static boolean charged(BlockState s){return !s.getValue(FAULT)&&s.getValue(CHARGE)>0;}
    private static boolean bus(Role r){return r==Role.CONDUIT||r==Role.SOURCE||r==Role.CELL;}
    private static boolean donor(BlockState s){return s.getBlock() instanceof AcademyMechanismBlock b&&(b.role==Role.SOURCE||b.role==Role.CELL)&&charged(s);}
    private static boolean loaded(ServerLevel w,BlockPos p){return w.hasChunkAt(p)&&!w.isOutsideBuildHeight(p);}
    private static BlockPos find(ServerLevel w,BlockPos start,Predicate<BlockState> match){
        var queue=new ArrayDeque<BlockPos>();var seen=new HashSet<BlockPos>();
        queue.add(start);seen.add(start);
        while(!queue.isEmpty()){
            var p=queue.removeFirst();if(!loaded(w,p))continue;
            var s=w.getBlockState(p);
            if(!(s.getBlock() instanceof AcademyMechanismBlock b)||s.getValue(FAULT))continue;
            if(!p.equals(start)&&match.test(s))return p;
            if(!p.equals(start)&&!bus(b.role))continue;
            for(var d:Direction.values()){
                var n=p.relative(d);
                if(seen.size()>=LIMIT||n.distManhattan(start)>RANGE||!loaded(w,n)||seen.contains(n))continue;
                if(w.getBlockState(n).getBlock() instanceof AcademyMechanismBlock){seen.add(n);queue.addLast(n);}
            }
        }
        return null;
    }
    private static boolean setCharge(ServerLevel w,BlockPos p,int charge){
        var s=w.getBlockState(p);return w.setBlock(p,s.setValue(CHARGE,charge),Block.UPDATE_ALL);
    }
    public static boolean supply(ServerLevel w,BlockPos p){
        if(!loaded(w,p))return false;
        var s=w.getBlockState(p);
        return s.getBlock() instanceof AcademyMechanismBlock b&&b.role==Role.SOURCE&&!s.getValue(FAULT)&&s.getValue(CHARGE)==0&&setCharge(w,p,4);
    }
    /** One unit is moved, not copied. The receiver never drains an unloaded or damaged source. */
    public static boolean draw(ServerLevel w,BlockPos target){
        if(!loaded(w,target))return false;
        var s=w.getBlockState(target);
        if(!(s.getBlock() instanceof AcademyMechanismBlock b)||s.getValue(FAULT)||b.role==Role.SOURCE||b.role==Role.CONDUIT||s.getValue(CHARGE)>=4)return false;
        var source=find(w,target,AcademyMechanismBlock::donor);
        if(source==null)return false;
        int previous=w.getBlockState(source).getValue(CHARGE);
        if(!setCharge(w,source,previous-1))return false;
        if(!setCharge(w,target,s.getValue(CHARGE)+1)){setCharge(w,source,previous);return false;}
        return true;
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos p,Player player,BlockHitResult hit){
        if(player.isSpectator())return InteractionResult.PASS;
        if(!(level instanceof ServerLevel w))return InteractionResult.SUCCESS;
        var hand=player.getMainHandItem();
        if(s.getValue(FAULT)){
            if(!hand.is(Items.AMETHYST_SHARD)){message(player,"fault");return InteractionResult.CONSUME;}
            if(w.setBlock(p,s.setValue(FAULT,false).setValue(CHARGE,0),Block.UPDATE_ALL)){
                if(!player.isCreative())hand.shrink(1);message(player,"repaired");
            }
            return InteractionResult.CONSUME;
        }
        int charge=s.getValue(CHARGE);
        if(role==Role.SOURCE){
            if(hand.is(Items.AMETHYST_SHARD)&&supply(w,p)&&!player.isCreative())hand.shrink(1);
            player.displayClientMessage(Component.translatable("slavicmyths.academy.charge",w.getBlockState(p).getValue(CHARGE)),true);
            return InteractionResult.CONSUME;
        }
        if(role==Role.CONDUIT){
            boolean available=find(w,p,AcademyMechanismBlock::donor)!=null;
            if((charge>0)!=available)setCharge(w,p,available?1:0);
            message(player,available?"connected":"unpowered");return InteractionResult.CONSUME;
        }
        if(role==Role.PORTAL&&charge>0&&!player.isShiftKeyDown()){
            if(player instanceof ServerPlayer sp&&travel(w,p,sp))message(player,"travel");
            else message(player,"portal_unavailable");
            return InteractionResult.CONSUME;
        }
        if(role==Role.CELL&&!player.isShiftKeyDown()){
            message(player,draw(w,p)?"charged":"unpowered");
            player.displayClientMessage(Component.translatable("slavicmyths.academy.charge",w.getBlockState(p).getValue(CHARGE)),true);
            return InteractionResult.CONSUME;
        }
        if(charge>0){
            if(role==Role.SEAL&&!w.getEntities((net.minecraft.world.entity.Entity)null,new AABB(p)).isEmpty()){message(player,"occupied");return InteractionResult.CONSUME;}
            setCharge(w,p,0);message(player,"disabled");return InteractionResult.CONSUME;
        }
        if(!draw(w,p)){message(player,"unpowered");return InteractionResult.CONSUME;}
        if(role==Role.ABSORBER){setCharge(w,p,0);message(player,"absorbed");}
        else message(player,"charged");
        return InteractionResult.CONSUME;
    }
    private static boolean travel(ServerLevel w,BlockPos from,ServerPlayer player){
        var to=find(w,from,s->s.getBlock() instanceof AcademyMechanismBlock b&&b.role==Role.PORTAL&&charged(s));
        if(to==null)return false;
        // A powered anchor must be connected to the same loaded circuit.
        if(find(w,from,s->s.getBlock() instanceof AcademyMechanismBlock b&&b.role==Role.ANCHOR&&charged(s))==null)return false;
        for(var d:Direction.Plane.HORIZONTAL){
            var landing=to.relative(d);
            if(!loaded(w,landing)||!loaded(w,landing.above())||!loaded(w,landing.below()))continue;
            if(!w.getBlockState(landing.below()).isFaceSturdy(w,landing.below(),Direction.UP))continue;
            double x=landing.getX()+.5,y=landing.getY(),z=landing.getZ()+.5;
            if(!w.getWorldBorder().isWithinBounds(landing)||!w.noCollision(player,player.getBoundingBox().move(x-player.getX(),y-player.getY(),z-player.getZ())))continue;
            if(!w.getFluidState(landing).isEmpty()||!w.getFluidState(landing.above()).isEmpty())continue;
            int a=w.getBlockState(from).getValue(CHARGE),b=w.getBlockState(to).getValue(CHARGE);
            if(!setCharge(w,from,a-1))return false;
            if(!setCharge(w,to,b-1)){setCharge(w,from,a);return false;}
            player.teleportTo(x,y,z);return true;
        }
        return false;
    }
    private static void message(Player p,String key){p.displayClientMessage(Component.translatable("slavicmyths.academy."+key),true);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext ctx){
        return role==Role.SEAL?Shapes.block():role==Role.CONDUIT?Block.box(0,5,0,16,11,16):Block.box(1,0,1,15,16,15);
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext ctx){
        return role==Role.SEAL&&charged(s)?Shapes.or(Block.box(0,0,0,2,16,16),Block.box(14,0,0,16,16,16),Block.box(2,0,0,14,2,16),Block.box(2,14,0,14,16,16)):getShape(s,w,p,ctx);
    }
    @Override protected boolean isSignalSource(BlockState s){return role==Role.ACTIVATOR;}
    @Override protected int getSignal(BlockState s,BlockGetter w,BlockPos p,Direction d){return role==Role.ACTIVATOR&&charged(s)?15:0;}
    @Override protected boolean hasAnalogOutputSignal(BlockState s){return role==Role.SOURCE||role==Role.CELL;}
    @Override protected int getAnalogOutputSignal(BlockState s,Level w,BlockPos p){return s.getValue(FAULT)?0:s.getValue(CHARGE)*15/4;}
    @Override public void animateTick(BlockState s,Level w,BlockPos p,RandomSource random){
        if(s.getValue(FAULT)||charged(s)&&random.nextInt(3)==0){
            w.addParticle(s.getValue(FAULT)?ParticleTypes.SMOKE:ParticleTypes.PORTAL,p.getX()+.25+random.nextDouble()*.5,p.getY()+.65+random.nextDouble()*.5,p.getZ()+.25+random.nextDouble()*.5,0,.03,0);
        }
    }
}
