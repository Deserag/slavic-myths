package org.slavicmyths.buyan;

import java.util.Comparator;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.registry.ModItems;

/** Server-owned travel and reward state, independent of the temple blueprint. */
@EventBusSubscriber(modid="slavicmyths")
public final class BuyanGateTravel {
    private static final String SAVE="slavicmyths_buyan_gate_travel_v1";
    private static final String RETRY="SlavicBuyanGateRetry";
    private BuyanGateTravel(){}

    private static final class State extends SavedData {
        private CompoundTag claims=new CompoundTag(), trips=new CompoundTag();
        static State get(ServerLevel overworld) {
            return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::read), SAVE);
        }
        static State read(CompoundTag n, HolderLookup.Provider registries) {
            State s=new State();s.claims=n.getCompound("Claims");s.trips=n.getCompound("Trips");return s;
        }
        @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider registries) {
            n.put("Claims",claims.copy());n.put("Trips",trips.copy());return n;
        }
        CompoundTag trip(ServerPlayer p){return trips.getCompound(p.getUUID().toString());}
        void trip(ServerPlayer p,CompoundTag n){trips.put(p.getUUID().toString(),n);setDirty();}
        void clear(ServerPlayer p){String id=p.getUUID().toString();if(trips.contains(id)){trips.remove(id);setDirty();}}
    }

    /** Returns true only after delivery. Existing built temples can claim once as well. */
    static boolean claim(ServerPlayer p,BuyanState.Site site) {
        State s=State.get(p.server.overworld());
        String key=p.getUUID()+":"+site.x()+":"+site.z();
        if(s.claims.getBoolean(key)){
            p.displayClientMessage(Component.translatableWithFallback("buyan.gate.claimed","Камень возвращения уже получен."),false);
            return false;
        }
        ItemStack stone=new ItemStack(ModItems.BUYAN_RETURN_STONE.get());
        if(!p.getInventory().add(stone)){
            p.displayClientMessage(Component.translatableWithFallback("buyan.gate.inventory_full","Освободите место в инвентаре и снова сдайте заказы."),false);
            return false;
        }
        s.claims.putBoolean(key,true);s.setDirty();
        p.sendSystemMessage(Component.translatableWithFallback("buyan.gate.reward","Получена награда: Камень возвращения на Буян.").withStyle(ChatFormatting.GOLD));
        return true;
    }

    private static boolean onIsland(ServerPlayer p,BuyanState.Site site){
        return p.serverLevel().dimension().equals(Level.OVERWORLD)
            &&Math.hypot(p.getX()-site.x(),p.getZ()-site.z())<=site.radius();
    }
    private static BuyanState.Site builtSite(ServerLevel w,int x,int z){
        return BuyanState.get(w).completedSites().stream().filter(s->s.x()==x&&s.z()==z&&BuyanGateTemple.isBuilt(w,s)).findFirst().orElse(null);
    }
    private static BuyanState.Site nearest(ServerLevel w,ServerPlayer p){
        return BuyanState.get(w).completedSites().stream().filter(s->BuyanGateTemple.isBuilt(w,s))
            .min(Comparator.comparingDouble(s->Math.hypot(p.getX()-s.x(),p.getZ()-s.z()))).orElse(null);
    }
    private static BlockPos origin(ServerLevel w,BuyanState.Site site){
        var layout=BuyanCityPlan.savedLayout(w,site);
        return new BlockPos(layout.centerX(),layout.centerY(),layout.centerZ());
    }
    private static boolean gateZone(BlockPos o,Vec3 v){
        double x=v.x-o.getX(), y=v.y-o.getY(), z=v.z-o.getZ();
        return x>=-2&&x<3&&y>=2&&y<9&&z>=0&&z<1;
    }
    private static boolean safe(ServerLevel w,ServerPlayer p,Vec3 v){
        BlockPos at=BlockPos.containing(v);
        if(at.getY()<=w.getMinBuildHeight()||at.getY()+2>=w.getMaxBuildHeight()||!w.getWorldBorder().isWithinBounds(at))return false;
        w.getChunk(at.getX()>>4,at.getZ()>>4);
        AABB box=p.getBoundingBox().move(v.x-p.getX(),v.y-p.getY(),v.z-p.getZ());
        if(!w.noCollision(p,box)||!w.getFluidState(at).isEmpty()||!w.getFluidState(at.above()).isEmpty())return false;
        var below=w.getBlockState(at.below());
        return below.isFaceSturdy(w,at.below(),net.minecraft.core.Direction.UP)
            &&!below.is(Blocks.MAGMA_BLOCK)&&!below.is(Blocks.CAMPFIRE)&&!below.is(Blocks.SOUL_CAMPFIRE)
            &&!below.is(Blocks.CACTUS)&&!w.getBlockState(at).is(Blocks.FIRE)&&!w.getBlockState(at).is(Blocks.SOUL_FIRE)
            &&!w.getBlockState(at).is(Blocks.POWDER_SNOW);
    }
    private static Vec3 safeNear(ServerLevel w,ServerPlayer p,Vec3 target){
        if(safe(w,p,target))return target;
        BlockPos base=BlockPos.containing(target);
        for(int r=0;r<=5;r++)for(int dy:new int[]{0,1,-1,2,-2,3,-3})
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                if(Math.max(Math.abs(x),Math.abs(z))!=r)continue;
                Vec3 candidate=Vec3.atBottomCenterOf(base.offset(x,dy,z));
                if(safe(w,p,candidate))return candidate;
            }
        return null;
    }
    private static boolean move(ServerPlayer p,ServerLevel w,Vec3 pos,float yaw,float pitch){
        if(!p.teleportTo(w,pos.x,pos.y,pos.z,Set.of(),yaw,pitch))return false;
        p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        p.getPersistentData().putLong(RETRY,p.server.overworld().getGameTime()+20);
        w.sendParticles(ParticleTypes.PORTAL,pos.x,pos.y+1,pos.z,32,.5,.8,.5,.12);
        return true;
    }
    private static boolean arrive(ServerPlayer p){
        ServerLevel w=p.server.overworld();State state=State.get(w);
        BuyanState.Site site=nearest(w,p);
        if(site==null){message(p,"Врата мироздания ещё не построены.");return false;}
        if(onIsland(p,site)){message(p,"Вы уже на Буяне. Точка возврата не изменена.");return false;}
        BlockPos o=origin(w,site);
        Vec3 dest=Vec3.atBottomCenterOf(o.offset(0,1,10));
        if(!safe(w,p,dest)){message(p,"Площадка прибытия занята.");return false;}
        CompoundTag trip=new CompoundTag();
        trip.putString("Dimension",p.serverLevel().dimension().location().toString());
        trip.putDouble("X",p.getX());trip.putDouble("Y",p.getY());trip.putDouble("Z",p.getZ());
        trip.putFloat("Yaw",p.getYRot());trip.putFloat("Pitch",p.getXRot());
        trip.putInt("SiteX",site.x());trip.putInt("SiteZ",site.z());
        if(!move(p,w,dest,180,0))return false;
        state.trip(p,trip);
        message(p,"Вы прибыли на Буян. Врата вернут вас в исходное место.");
        return true;
    }
    private static void message(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);}
    private static void leave(ServerPlayer p,BuyanState.Site site,State state){
        CompoundTag trip=state.trip(p);
        if(trip.contains("Dimension")&&trip.getInt("SiteX")==site.x()&&trip.getInt("SiteZ")==site.z()){
            ResourceLocation id=ResourceLocation.tryParse(trip.getString("Dimension"));
            ServerLevel target=id==null?null:p.server.getLevel(ResourceKey.create(Registries.DIMENSION,id));
            Vec3 dest=target==null?null:safeNear(target,p,new Vec3(trip.getDouble("X"),trip.getDouble("Y"),trip.getDouble("Z")));
            if(dest==null){message(p,"Исходное место недоступно. Точка возврата сохранена.");return;}
            if(move(p,target,dest,trip.getFloat("Yaw"),trip.getFloat("Pitch"))){state.clear(p);message(p,"Вы вернулись в исходное место.");}
            return;
        }
        // Native living-player respawn lookup preserves the bed/anchor and does not consume an anchor charge.
        DimensionTransition spawn=p.findRespawnPositionAndUseSpawnBlock(true,DimensionTransition.DO_NOTHING);
        Vec3 dest=safeNear(spawn.newLevel(),p,spawn.pos());
        if(dest==null){message(p,"Безопасная точка возрождения недоступна.");return;}
        if(move(p,spawn.newLevel(),dest,spawn.yRot(),spawn.xRot())){state.clear(p);message(p,"Вы возвращены на точку возрождения.");}
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator())return;
        ServerLevel w=p.server.overworld();State state=State.get(w);
        CompoundTag trip=state.trip(p);
        if(trip.contains("Dimension")){
            BuyanState.Site recorded=builtSite(w,trip.getInt("SiteX"),trip.getInt("SiteZ"));
            if(recorded==null||!onIsland(p,recorded))state.clear(p);
        }
        if(!p.serverLevel().dimension().equals(Level.OVERWORLD))return;
        for(var site:BuyanState.get(w).completedSites()){
            if(Math.abs(p.getX()-site.x())>24||Math.abs(p.getZ()-site.z())>24||!BuyanGateTemple.isBuilt(w,site))continue;
            BlockPos o=origin(w,site);
            if(Math.abs(p.getY()-o.getY())>18)continue;
            long time=w.getGameTime();
            if(time%10==0)w.sendParticles(ParticleTypes.END_ROD,o.getX()+.5,o.getY()+5,o.getZ()+.5,8,1.8,2.4,.15,.015);
            if(!gateZone(o,p.position())||time<p.getPersistentData().getLong(RETRY))continue;
            p.getPersistentData().putLong(RETRY,time+40);
            leave(p,site,state);
            break;
        }
    }
    @SubscribeEvent public static void clone(PlayerEvent.Clone event){
        if(event.isWasDeath()&&event.getEntity() instanceof ServerPlayer p)State.get(p.server.overworld()).clear(p);
    }
    public static final class ReturnStone extends Item {
        public ReturnStone(){super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));}
        @Override public Component getName(ItemStack stack){
            return Component.translatableWithFallback(getDescriptionId(),"Камень возвращения на Буян").withStyle(ChatFormatting.GOLD);
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,java.util.List<Component> lines,TooltipFlag flags){
            lines.add(Component.translatableWithFallback("item.slavicmyths.buyan_return_stone.desc","ПКМ: перемещение на Буян. Врата возвращают в исходную точку.").withStyle(ChatFormatting.AQUA));
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
            ItemStack stack=player.getItemInHand(hand);
            if(player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);
            if(player instanceof ServerPlayer p){
                if(!arrive(p))return InteractionResultHolder.fail(stack);
                p.getCooldowns().addCooldown(this,600);
            }
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
    }
}
