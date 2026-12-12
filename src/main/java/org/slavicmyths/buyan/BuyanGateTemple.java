package org.slavicmyths.buyan;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.slavicmyths.village.VillageRoles;

/** Additive temple on a saved Buyan plaza. No regeneration or custom building blocks. */
@EventBusSubscriber(modid="slavicmyths")
public final class BuyanGateTemple {
    private static final String BLUEPRINT = "/data/slavicmyths/buyan/world_creation_gate.blueprint";
    private static final int R = 16, TOP = 33;
    private static final String SAVE = "slavicmyths_buyan_gate_temple_v1";
    private BuyanGateTemple() {}

    private static final class State extends SavedData {
        private final Set<Long> built = new HashSet<>();
        static State get(ServerLevel world) {
            return world.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::read), SAVE);
        }
        static State read(CompoundTag tag, HolderLookup.Provider registries) {
            State state = new State();
            for(long id : tag.getLongArray("Built")) state.built.add(id);
            return state;
        }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putLongArray("Built", built.stream().mapToLong(Long::longValue).toArray());
            return tag;
        }
    }

    private static long key(BuyanState.Site site) { return ChunkPos.asLong(site.x(), site.z()); }
    static boolean isBuilt(ServerLevel world,BuyanState.Site site) {
        return State.get(world).built.contains(key(site))&&BuyanCityPlan.savedLayout(world,site)!=null;
    }
    static boolean inside(int x,int z) {
        return Math.abs(x)<=R && Math.abs(z)<=R && Math.abs(x)+Math.abs(z)<=2*R-5;
    }
    private static BlockState material(String id) {
        return switch(id) {
            case "D" -> Blocks.POLISHED_DIORITE.defaultBlockState();
            case "Q" -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
            case "G" -> Blocks.GOLD_BLOCK.defaultBlockState();
            case "B" -> Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
            case "L" -> Blocks.SEA_LANTERN.defaultBlockState();
            case "F" -> Blocks.BIRCH_FENCE.defaultBlockState();
            case "P" -> Blocks.QUARTZ_PILLAR.defaultBlockState();
            case "K" -> Blocks.BOOKSHELF.defaultBlockState();
            case "T" -> Blocks.LECTERN.defaultBlockState();
            case "S" -> Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH);
            case "N" -> Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH);
            case "C" -> Blocks.BLUE_TERRACOTTA.defaultBlockState();
            default -> throw new IllegalArgumentException("Unknown temple material "+id);
        };
    }

    static Map<BlockPos,BlockState> blueprint() {
        Map<BlockPos,BlockState> result = new LinkedHashMap<>();
        try(var stream = BuyanGateTemple.class.getResourceAsStream(BLUEPRINT)) {
            if(stream==null) throw new IllegalStateException("Missing temple blueprint");
            try(var reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))) {
                for(String row;(row=reader.readLine())!=null;) {
                    if(row.isBlank()||row.startsWith("#")) continue;
                    String[] a=row.split(" ");
                    if(a.length!=5) throw new IllegalArgumentException("Invalid temple row");
                    int y=Integer.parseInt(a[0]),z=Integer.parseInt(a[1]),x=Integer.parseInt(a[2]),n=Integer.parseInt(a[3]);
                    if(n<1||n>33||y<0||y>TOP) throw new IllegalArgumentException("Invalid temple run");
                    BlockState block=material(a[4]);
                    for(int i=0;i<n;i++) {
                        if(!inside(x+i,z)||result.putIfAbsent(new BlockPos(x+i,y,z),block)!=null)
                            throw new IllegalArgumentException("Overlapping or out-of-range temple run");
                    }
                }
            }
        } catch(java.io.IOException e) { throw new IllegalStateException("Cannot read temple blueprint",e); }
        if(result.size()<6000) throw new IllegalStateException("Incomplete temple blueprint");
        result.replaceAll((p,s)->{
            if(!s.is(Blocks.BIRCH_FENCE))return s;
            return s.setValue(FenceBlock.NORTH, result.containsKey(p.north()))
                .setValue(FenceBlock.SOUTH,result.containsKey(p.south()))
                .setValue(FenceBlock.WEST,result.containsKey(p.west()))
                .setValue(FenceBlock.EAST,result.containsKey(p.east()));
        });
        return result;
    }

    static BlockState plaza(int x,int z) {
        int ax=Math.abs(x),az=Math.abs(z),ring=Math.max(ax,az);
        if(ring<=6)return x==0&&z==0?Blocks.YELLOW_TERRACOTTA.defaultBlockState():Blocks.POLISHED_DIORITE.defaultBlockState();
        if(ring==17||(ax==az&&ring>=11&&ring<=19))return Blocks.RED_TERRACOTTA.defaultBlockState();
        if(ring==12||ring==8)return Blocks.BLUE_TERRACOTTA.defaultBlockState();
        if((ax==15&&z==0)||(az==15&&x==0))return Blocks.YELLOW_TERRACOTTA.defaultBlockState();
        return Blocks.SMOOTH_QUARTZ.defaultBlockState();
    }
    private static BuyanState.Site nearest(ServerLevel world,double x,double z) {
        return BuyanState.get(world).completedSites().stream()
            .filter(site->BuyanCityPlan.savedLayout(world,site)!=null)
            .min(Comparator.comparingDouble(site->Math.hypot(site.x()-x,site.z()-z))).orElse(null);
    }
    private static boolean onIsland(BuyanState.Site site,double x,double z) {
        return Math.hypot(site.x()-x,site.z()-z)<=site.radius();
    }
    private static String build(ServerLevel world,BuyanState.Site site) {
        State state=State.get(world);
        if(state.built.contains(key(site)))return "Храм Врат уже построен.";
        BuyanCityPlan.Layout layout=BuyanCityPlan.savedLayout(world,site);
        if(layout==null)return "Сначала необходимо завершить строительство Белого города.";
        BlockPos origin=new BlockPos(layout.centerX(),layout.centerY(),layout.centerZ());
        String error=placeAt(world,origin);
        if(error==null){state.built.add(key(site));state.setDirty();}
        return error;
    }
    static String placeAt(ServerLevel world,BlockPos origin) {
        if(origin.getY()<world.getMinBuildHeight()||origin.getY()+TOP>=world.getMaxBuildHeight())
            return "Для храма недостаточно высоты мира.";
        Map<BlockPos,BlockState> plan=blueprint();
        for(int cx=(origin.getX()-R)>>4;cx<=(origin.getX()+R)>>4;cx++)
            for(int cz=(origin.getZ()-R)>>4;cz<=(origin.getZ()+R)>>4;cz++)world.getChunk(cx,cz);
        // Validate the entire enclosed volume, not just blocks that get written.
        for(int x=-R;x<=R;x++)for(int z=-R;z<=R;z++)if(inside(x,z)){
            for(int y=0;y<=TOP;y++){
                BlockPos at=origin.offset(x,y,z);
                if(!world.getWorldBorder().isWithinBounds(at))return "Храм выходит за границу мира.";
                BlockState old=world.getBlockState(at);
                if(world.getBlockEntity(at)!=null||(y==0?!old.equals(plaza(x,z)):!old.isAir()))
                    return "Строительство остановлено: площадка занята, "+at.toShortString()+".";
            }
        }
        AABB volume=new AABB(origin.getX()-R,origin.getY(),origin.getZ()-R,
            origin.getX()+R+1,origin.getY()+TOP+1,origin.getZ()+R+1);
        for(var entity:world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,volume)) {
            for(var p:plan.keySet()){
                BlockPos at=origin.offset(p);
                AABB block=new AABB(at.getX(),at.getY(),at.getZ(),at.getX()+1,at.getY()+1,at.getZ()+1);
                if(entity.getBoundingBox().intersects(block))
                    return "Освободите место строительства от игроков и существ, затем повторите.";
            }
        }
        Map<BlockPos,BlockState> original=new LinkedHashMap<>();
        try {
            for(var entry:plan.entrySet()){
                BlockPos p=origin.offset(entry.getKey());
                BlockState before=world.getBlockState(p);
                if(before.equals(entry.getValue()))continue;
                original.put(p,before);
                if(!world.setBlock(p,entry.getValue(),2))throw new IllegalStateException("Placement failed at "+p);
            }
            for(var entry:plan.entrySet()){
                if(!world.getBlockState(origin.offset(entry.getKey())).equals(entry.getValue()))
                    throw new IllegalStateException("Temple verification failed at "+entry.getKey());
            }
        } catch(RuntimeException failure){
            List<BlockPos> undo=new ArrayList<>(original.keySet());
            for(int i=undo.size()-1;i>=0;i--)world.setBlock(undo.get(i),original.get(undo.get(i)),2);
            LogUtils.getLogger().error("Buyan gate temple placement failed",failure);
            return "Строительство храма не завершено. Изменения отменены.";
        }
        return null;
    }
    private static int execute(CommandSourceStack source, boolean orders) {
        ServerLevel world=source.getLevel();
        if(world.dimension()!=Level.OVERWORLD){source.sendFailure(Component.literal("Буян находится в обычном мире."));return 0;}
        double x=source.getPosition().x,z=source.getPosition().z;
        if(orders){
            if(!(source.getEntity() instanceof ServerPlayer p))return 0;
            var prince=world.getEntitiesOfClass(Villager.class,p.getBoundingBox().inflate(6),
                v->v.isAlive()&&"knyaz".equals(v.getData(VillageRoles.BUYAN_ROLE))&&v.distanceToSqr(p)<=36)
                .stream().min(Comparator.comparingDouble(v->v.distanceToSqr(p))).orElse(null);
            if(prince==null){source.sendFailure(Component.literal("Подойдите к князю Буяна."));return 0;}
            x=prince.getX();z=prince.getZ();
        }
        BuyanState.Site site=nearest(world,x,z);
        if(site==null||orders&&!onIsland(site,x,z)){source.sendFailure(Component.literal("Готовый город Буяна не найден."));return 0;}
        ServerPlayer claimant=orders?(ServerPlayer)source.getEntity():null;
        if(claimant!=null&&!BuyanGateTravel.canClaim(claimant))return 0;
        if(isBuilt(world,site)){
            if(claimant!=null)return BuyanGateTravel.claim(claimant,site)?1:0;
            source.sendFailure(Component.literal("Храм Врат уже построен."));return 0;
        }
        String error=build(world,site);
        if(error!=null){source.sendFailure(Component.literal(error));return 0;}
        if(claimant!=null&&!BuyanGateTravel.claim(claimant,site))return 0;
        source.sendSuccess(()->Component.literal("Храм Врат мироздания возведён на центральной площади Буяна."),true);
        return 1;
    }
    public static int generate(CommandSourceStack source){return execute(source,false);}
    public static int submitOrders(CommandSourceStack source){return execute(source,true);}
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event) {
        if(event.getHand()!=InteractionHand.MAIN_HAND||!(event.getEntity() instanceof ServerPlayer player)
            ||player.isSpectator()||!(event.getTarget() instanceof Villager villager)
            ||!"knyaz".equals(villager.getData(VillageRoles.BUYAN_ROLE)))return;
        if(player.serverLevel().dimension()!=Level.OVERWORLD)return;
        var site=nearest(player.serverLevel(),villager.getX(),villager.getZ());
        if(site==null||!onIsland(site,villager.getX(),villager.getZ()))return;
        if(player.isShiftKeyDown()){
            // Vanilla Villager refuses secondary use. Preserve its own pricing,
            // statistics and menu setup while routing the prince's trade gesture.
            player.setShiftKeyDown(false);
            try{event.setCancellationResult(villager.mobInteract(player,event.getHand()));}
            finally{player.setShiftKeyDown(true);}
            event.setCanceled(true);
            return;
        }
        player.sendSystemMessage(Component.translatable("buyan.final.prince").withStyle(ChatFormatting.GOLD));
        BuyanGateTravel.describeOrders(player);
        if(!BuyanGateTravel.claimed(player))
            player.sendSystemMessage(Component.translatable("buyan.final.submit").withStyle(s->s.withColor(ChatFormatting.GOLD)
                .withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/slavicmyths buyan submit_orders"))));
        player.sendSystemMessage(Component.translatable("buyan.final.trade").withStyle(ChatFormatting.GRAY));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
