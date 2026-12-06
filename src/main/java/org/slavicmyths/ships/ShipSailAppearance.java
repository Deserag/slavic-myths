package org.slavicmyths.ships;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/** Immutable sail presentation. Size uses the blueprint's existing sail tiers. */
public record ShipSailAppearance(int color,int type,List<Mark> marks,Map<Integer,ShipSailAppearance> overrides) {
    public ShipSailAppearance(int color,int type,List<Mark> marks){this(color,type,marks,Map.of());}
    public record Mark(String id,int color){
        public Mark{if(id==null||id.length()>128||ResourceLocation.tryParse(id)==null||color<0||color>15)throw new IllegalArgumentException("Invalid sail emblem layer");}
    }
    public static final String[] TYPES={"Прямой","Треугольный","Разрезной"};
    public static final ShipSailAppearance DEFAULT=new ShipSailAppearance(0,0,List.of());
    public ShipSailAppearance{
        if(color<0||color>15||type<0||type>=TYPES.length||marks==null||marks.size()>16)throw new IllegalArgumentException("Invalid sail appearance");
        marks=List.copyOf(marks);
        if(overrides==null||overrides.size()>4)throw new IllegalArgumentException("Invalid mast presentation");
        overrides=Map.copyOf(overrides);
        for(var e:overrides.entrySet())if(e.getKey()<0||e.getKey()>3||e.getValue()==null||!e.getValue().overrides().isEmpty())throw new IllegalArgumentException("Invalid nested mast presentation");
    }
    public ShipSailAppearance forMast(int mast){return overrides.getOrDefault(mast,overrides.isEmpty()?this:new ShipSailAppearance(color,type,marks));}
    public ShipSailAppearance withMast(int mast,ShipSailAppearance value){
        var next=new TreeMap<>(overrides);var base=new ShipSailAppearance(color,type,marks);
        var simple=new ShipSailAppearance(value.color(),value.type(),value.marks());
        if(simple.equals(base))next.remove(mast);else next.put(mast,simple);
        return new ShipSailAppearance(color,type,marks,next);
    }
    public ShipSailAppearance withColor(int value){var next=new TreeMap<Integer,ShipSailAppearance>();overrides.forEach((i,v)->next.put(i,v.withColor(value)));return new ShipSailAppearance(value,type,marks,next);}
    public ShipSailAppearance withType(int value){var next=new TreeMap<Integer,ShipSailAppearance>();overrides.forEach((i,v)->next.put(i,v.withType(value)));return new ShipSailAppearance(color,value,marks,next);}
    public ShipSailAppearance withoutMarks(){var next=new TreeMap<Integer,ShipSailAppearance>();overrides.forEach((i,v)->next.put(i,v.withoutMarks()));return new ShipSailAppearance(color,type,List.of(),next);}
    public static ShipSailAppearance fromBanner(ItemStack banner,int color,int type){
        if(!(banner.getItem() instanceof BannerItem))throw new IllegalArgumentException("A real banner is required");
        var layers=banner.getOrDefault(DataComponents.BANNER_PATTERNS,BannerPatternLayers.EMPTY);
        var result=new ArrayList<Mark>();
        if(layers.layers().size()>16)throw new IllegalArgumentException("Too many banner layers");
        for(var layer:layers.layers())result.add(new Mark(layer.pattern().unwrapKey().orElseThrow(()->new IllegalArgumentException("Unregistered banner pattern")).location().toString(),layer.color().getId()));
        return new ShipSailAppearance(color,type,result);
    }
    public boolean valid(RegistryAccess access){
        var registry=access.registryOrThrow(Registries.BANNER_PATTERN);
        return marks.stream().allMatch(m->registry.containsKey(ResourceLocation.parse(m.id())))&&overrides.values().stream().allMatch(v->v.valid(access));
    }
    public BannerPatternLayers layers(RegistryAccess access){
        var registry=access.registryOrThrow(Registries.BANNER_PATTERN);var result=new BannerPatternLayers.Builder();
        for(var mark:marks)registry.getHolder(ResourceKey.create(Registries.BANNER_PATTERN,ResourceLocation.parse(mark.id())))
            .ifPresent(h->result.add(h,DyeColor.byId(mark.color())));
        return result.build();
    }
    public CompoundTag save(){
        var tag=new CompoundTag();tag.putInt("Color",color);tag.putInt("Type",type);var list=new ListTag();
        for(var m:marks){var row=new CompoundTag();row.putString("Pattern",m.id());row.putInt("Color",m.color());list.add(row);}tag.put("Marks",list);
        if(!overrides.isEmpty()){var extra=new ListTag();new TreeMap<>(overrides).forEach((mast,look)->{var row=new CompoundTag();row.putInt("Mast",mast);row.put("Look",look.save());extra.add(row);});tag.put("Overrides",extra);}
        return tag;
    }
    public static ShipSailAppearance load(CompoundTag tag){
        if(!tag.contains("Color",Tag.TAG_INT)||!tag.contains("Type",Tag.TAG_INT)||!tag.contains("Marks",Tag.TAG_LIST))throw new IllegalArgumentException("Malformed sail presentation");
        if(tag.get("Marks") instanceof ListTag raw&&!raw.isEmpty()&&raw.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Invalid sail mark list");
        var marks=new ArrayList<Mark>();var rows=tag.getList("Marks",Tag.TAG_COMPOUND);if(rows.size()>16)throw new IllegalArgumentException("Too many sail marks");
        for(int i=0;i<rows.size();i++){var row=rows.getCompound(i);if(!row.contains("Pattern",Tag.TAG_STRING)||!row.contains("Color",Tag.TAG_INT))throw new IllegalArgumentException("Malformed sail mark");marks.add(new Mark(row.getString("Pattern"),row.getInt("Color")));}
        var overrides=new TreeMap<Integer,ShipSailAppearance>();
        if(tag.contains("Overrides")){
            if(!(tag.get("Overrides") instanceof ListTag raw)||raw.size()>4||(!raw.isEmpty()&&raw.getElementType()!=Tag.TAG_COMPOUND))throw new IllegalArgumentException("Malformed mast list");
            for(int i=0;i<raw.size();i++){var row=raw.getCompound(i);if(!row.contains("Mast",Tag.TAG_INT)||!row.contains("Look",Tag.TAG_COMPOUND)||row.getCompound("Look").contains("Overrides")||overrides.containsKey(row.getInt("Mast")))throw new IllegalArgumentException("Invalid mast override");overrides.put(row.getInt("Mast"),load(row.getCompound("Look")));}
        }
        return new ShipSailAppearance(tag.getInt("Color"),tag.getInt("Type"),marks,overrides);
    }
    public String wire(){var out=new StringBuilder(color+"|"+type+"|"+marks.stream().map(m->m.id()+"="+m.color()).collect(java.util.stream.Collectors.joining(";")));new TreeMap<>(overrides).forEach((i,v)->out.append("#").append(i).append("@").append(v.wire()));return out.toString();}
    public static ShipSailAppearance fromWire(String value){
        if(value.length()>14000)throw new IllegalArgumentException("Sail presentation too large");
        var segments=value.split("#",-1);if(segments.length>5)throw new IllegalArgumentException("Too many mast overrides");
        var overrides=new TreeMap<Integer,ShipSailAppearance>();
        for(int i=1;i<segments.length;i++){var pair=segments[i].split("@",-1);if(pair.length!=2||overrides.containsKey(Integer.parseInt(pair[0])))throw new IllegalArgumentException("Invalid mast metadata");overrides.put(Integer.parseInt(pair[0]),fromWire(pair[1]));}
        var parts=segments[0].split("\\|",-1);if(parts.length!=3)throw new IllegalArgumentException("Invalid sail presentation fields");
        var marks=new ArrayList<Mark>();if(!parts[2].isEmpty())for(String row:parts[2].split(";",-1)){var pair=row.split("=",-1);if(pair.length!=2)throw new IllegalArgumentException("Invalid sail mark");marks.add(new Mark(pair[0],Integer.parseInt(pair[1])));}
        return new ShipSailAppearance(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]),marks,overrides);
    }
    /** Tier I/II/III use one/two/three units per changed mast. */
    public static int dyeCost(ShipBuildConfiguration old,ShipBuildConfiguration next){
        return dyeCosts(old,next).values().stream().mapToInt(Integer::intValue).sum();
    }
    public static int clothCost(ShipBuildConfiguration old,ShipBuildConfiguration next){
        int total=0;
        for(int i=0;i<next.sailTiers().size();i++)
            if((i<old.sailTiers().size()?old.sails().forMast(i).type():0)!=next.sails().forMast(i).type())
                total=Math.addExact(total,next.sailTiers().get(i));
        return total;
    }
    public static boolean marksChanged(ShipBuildConfiguration old,ShipBuildConfiguration next){
        for(int i=0;i<next.sailTiers().size();i++)
            if(!(i<old.sailTiers().size()?old.sails().forMast(i).marks():List.of()).equals(next.sails().forMast(i).marks()))return true;
        return false;
    }
    /** Shared quote for the server transaction and the preview, grouped by actual dye. */
    public static Map<Item,Integer> dyeCosts(ShipBuildConfiguration old,ShipBuildConfiguration next){return dyeCosts(old,next,false);}
    public static Map<Item,Integer> dyeCosts(ShipBuildConfiguration old,ShipBuildConfiguration next,boolean imported){
        var result=new LinkedHashMap<Item,Integer>();
        for(int i=0;i<next.sailTiers().size();i++){
            var before=i<old.sailTiers().size()?old.sails().forMast(i):DEFAULT;
            var after=next.sails().forMast(i);int units=next.sailTiers().get(i);
            if(before.color()!=after.color())result.merge(DyeItem.byColor(DyeColor.byId(after.color())),units,Math::addExact);
            if(!imported){
                // Match each existing occurrence once: reordering/removal is free,
                // duplicate new layers and replacement colors are charged exactly once.
                var remaining=new ArrayList<>(before.marks());
                for(var mark:after.marks())if(!remaining.remove(mark))
                    result.merge(DyeItem.byColor(DyeColor.byId(mark.color())),units,Math::addExact);
            }
        }
        return Collections.unmodifiableMap(result);
    }
    public static boolean canPay(net.minecraft.world.entity.player.Player p,ShipBuildConfiguration old,ShipBuildConfiguration next){return canPay(p,old,next,false);}
    public static boolean canPay(net.minecraft.world.entity.player.Player p,ShipBuildConfiguration old,ShipBuildConfiguration next,boolean imported){
        return p.getAbilities().instabuild || dyeCosts(old,next,imported).entrySet().stream().allMatch(e->p.getInventory().countItem(e.getKey())>=e.getValue())&&p.getInventory().countItem(Items.WHITE_WOOL)>=clothCost(old,next);
    }
    public static void pay(net.minecraft.world.entity.player.Player p,ShipBuildConfiguration old,ShipBuildConfiguration next){pay(p,old,next,false);}
    public static void pay(net.minecraft.world.entity.player.Player p,ShipBuildConfiguration old,ShipBuildConfiguration next,boolean imported){
        if(p.getAbilities().instabuild)return;
        if(!canPay(p,old,next,imported))throw new IllegalStateException("Insufficient sail materials");
        dyeCosts(old,next,imported).forEach((item,n)->take(p,item,n));take(p,Items.WHITE_WOOL,clothCost(old,next));
    }
    private static void take(net.minecraft.world.entity.player.Player p,Item item,int count){
        for(int i=0;i<p.getInventory().getContainerSize()&&count>0;i++){var stack=p.getInventory().getItem(i);if(stack.is(item)){int n=Math.min(count,stack.getCount());stack.shrink(n);count-=n;}}
        if(count!=0)throw new IllegalStateException("Sail refit inventory changed");
    }
}
