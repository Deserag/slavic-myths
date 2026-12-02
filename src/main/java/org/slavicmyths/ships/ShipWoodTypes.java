package org.slavicmyths.ships;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Registered timber families, including mod wood sets. No new block IDs. */
public final class ShipWoodTypes {
    private static Block find(String id) { var key=ResourceLocation.tryParse(id);return key!=null&&BuiltInRegistries.BLOCK.containsKey(key)?BuiltInRegistries.BLOCK.get(key):null; }
    private static String base(String wood){return wood.substring(0,wood.length()-7);}
    private static Block member(String wood,String suffix){
        String b=base(wood);Block result=find(b+"_"+suffix);
        if(result==null&&suffix.equals("stripped_log")) result=find(b.substring(0,b.indexOf(':')+1)+"stripped_"+b.substring(b.indexOf(':')+1)+"_log");
        String ns=b.substring(0,b.indexOf(':')+1),name=b.substring(b.indexOf(':')+1);
        if(result==null&&suffix.equals("log"))result=find(b+"_stem");
        if(result==null&&suffix.equals("stripped_log"))result=find(ns+"stripped_"+name+"_stem");
        if(result==null&&name.equals("bamboo")&&suffix.equals("log"))result=find(ns+"bamboo_block");
        if(result==null&&name.equals("bamboo")&&suffix.equals("stripped_log"))result=find(ns+"stripped_bamboo_block");
        // Some complete timber sets (blackwood) have no stripped variant.
        if(result==null&&suffix.equals("stripped_log"))result=find(b+"_log");
        return result;
    }
    public static boolean supported(String wood){
        if(wood.equals("original"))return true;
        return find(wood)!=null&&member(wood,"stairs") instanceof StairBlock
            &&member(wood,"fence") instanceof FenceBlock&&member(wood,"log") instanceof RotatedPillarBlock
            &&member(wood,"stripped_log") instanceof RotatedPillarBlock;
    }
    public static List<String> available(){
        var result=new ArrayList<String>();result.add("original");
        BuiltInRegistries.BLOCK.keySet().stream().map(Object::toString).filter(id->id.endsWith("_planks"))
            .sorted().filter(ShipWoodTypes::supported).forEach(result::add);
        return List.copyOf(result);
    }
    public static Item planks(String wood){if(!supported(wood)||wood.equals("original"))return Blocks.SPRUCE_PLANKS.asItem();return find(wood).asItem();}
    public static String label(String wood){return wood.equals("original")?"Исходное дерево":planks(wood).getDescription().getString();}
    @SuppressWarnings({"rawtypes","unchecked"}) private static BlockState copy(BlockState from,Block to){
        BlockState result=to.defaultBlockState();
        for(Property property:from.getProperties()){
            Property target=to.getStateDefinition().getProperty(property.getName());
            if(target!=null){var value=target.getValue(property.getName(from.getValue(property)));if(value.isPresent())result=result.setValue(target,(Comparable)value.get());}
        }
        return result;
    }
    private record StateKey(BlockState state,String wood){}
    private static final Map<StateKey,BlockState> STATES=new java.util.concurrent.ConcurrentHashMap<>();
    public static BlockState apply(BlockState state,String wood){
        if(wood.equals("original"))return state;
        return STATES.computeIfAbsent(new StateKey(state,wood),k->resolve(k.state(),k.wood()));
    }
    private static BlockState resolve(BlockState state,String wood){
        if(wood.equals("original"))return state;
        if(!supported(wood))throw new IllegalArgumentException("Incomplete registered timber family: "+wood);
        Block replacement=null;
        if(state.is(Blocks.SPRUCE_PLANKS)||state.is(Blocks.DARK_OAK_PLANKS))replacement=find(wood);
        else if(state.is(Blocks.STRIPPED_SPRUCE_LOG)||state.is(Blocks.STRIPPED_DARK_OAK_LOG))replacement=member(wood,"stripped_log");
        else if(state.is(Blocks.DARK_OAK_LOG))replacement=member(wood,"log");
        else if(state.is(Blocks.SPRUCE_STAIRS))replacement=member(wood,"stairs");
        else if(state.is(Blocks.SPRUCE_FENCE))replacement=member(wood,"fence");
        else if(state.is(Blocks.OAK_DOOR) && member(wood,"door") instanceof DoorBlock)replacement=member(wood,"door");
        // Helm marker, ladders, lights and cargo retain their identities.
        return replacement==null?state:copy(state,replacement);
    }
    private record RefitKey(ShipBuildConfiguration before,ShipBuildConfiguration after){}
    private static final Map<RefitKey,Integer> COSTS=Collections.synchronizedMap(new LinkedHashMap<RefitKey,Integer>(64,.75F,true){
        @Override protected boolean removeEldestEntry(Map.Entry<RefitKey,Integer> entry){return size()>48;}
    });
    public static int cost(ShipBuildConfiguration old,ShipBuildConfiguration next){
        if(old.wood().equals(next.wood()))return 0;
        var key=new RefitKey(old,next);Integer cached=COSTS.get(key);if(cached!=null)return cached;
        int result=computeCost(old,next);COSTS.put(key,result);return result;
    }
    private static int computeCost(ShipBuildConfiguration old,ShipBuildConfiguration next){
        var before=ShipModularBlockHull.localPalette(old);var after=ShipModularBlockHull.localPalette(next);
        int changed=0;for(var e:after.entrySet())if(!e.getValue().equals(before.get(e.getKey())))changed++;
        return (changed+2)/3;
    }
    public static boolean canPay(net.minecraft.world.entity.player.Player p,ShipBuildConfiguration old,ShipBuildConfiguration next){
        return p.getAbilities().instabuild||p.getInventory().countItem(planks(next.wood()))>=cost(old,next);
    }
    public static void pay(net.minecraft.world.entity.player.Player p,ShipBuildConfiguration old,ShipBuildConfiguration next){
        if(p.getAbilities().instabuild)return;
        int left=cost(old,next);Item item=planks(next.wood());
        for(int i=0;i<p.getInventory().getContainerSize()&&left>0;i++){var stack=p.getInventory().getItem(i);if(stack.is(item)){int n=Math.min(left,stack.getCount());stack.shrink(n);left-=n;}}
        if(left!=0)throw new IllegalStateException("Timber inventory changed during refit");
    }
    private ShipWoodTypes(){}
}
