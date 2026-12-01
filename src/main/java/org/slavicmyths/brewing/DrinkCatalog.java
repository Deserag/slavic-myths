package org.slavicmyths.brewing;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Player;

/** Single source for balance, vessel type, quality, output and the player-facing guide. */
public final class DrinkCatalog {
 public enum Kind { BEER, MEAD, WINE, CIDER, KVASS, SOFT }
 public record Effect(String id,int level,int seconds) {}
 public record Drink(String id,String ru,String en,Kind kind,int rank,String effects,String special,int color) {
  public boolean soft(){return kind==Kind.SOFT||kind==Kind.KVASS;}
  public boolean fermented(){return kind!=Kind.SOFT;}
  public boolean mug(){return kind==Kind.BEER||soft();}
  public int servings(){return soft()?8:rank>=4?2:rank==3?4:rank==2?6:8;}
  public int load(){return soft()?0:rank>=4?3:rank>=2?2:1;}
  public String itemId(){return id+(mug()?"_mug":"_bottle");}
  public String base(){return switch(kind){case BEER->"light_beer_wort";case KVASS->"kvass_wort";case CIDER->"cider_must";default->"mead_must";};}
  public List<Effect> parsed(){if(effects.isEmpty())return List.of();return Arrays.stream(effects.split(",")).map(s->{String[] a=s.split(":");return new Effect(a[0],Integer.parseInt(a[1]),Integer.parseInt(a[2]));}).toList();}
  public int level(Effect e,String q){return q.equals("young")?1:e.level();}
  public Component name(){return Component.translatableWithFallback("item.slavicmyths."+itemId(),ru).withStyle(switch(rank){case 1->ChatFormatting.GREEN;case 2->ChatFormatting.AQUA;case 3->ChatFormatting.LIGHT_PURPLE;case 4->ChatFormatting.GOLD;default->ChatFormatting.WHITE;});}
 }
 public static final List<Drink> ALL=List.of(
  new Drink("rye_beer","Ржаное пиво","Rye beer",Kind.BEER,0,"saturation:1:6","",0xc18543),
  new Drink("wheat_beer","Пшеничное пиво","Wheat beer",Kind.BEER,0,"speed:1:60","",0xe5c66f),
  new Drink("juniper_beer","Можжевеловое пиво","Juniper beer",Kind.BEER,1,"regeneration:1:10","",0x9ca25a),
  new Drink("spiced_beer","Пряное пиво","Spiced beer",Kind.BEER,1,"strength:1:45","",0xc87938),
  new Drink("nettle_beer","Крапивное пиво","Nettle beer",Kind.BEER,1,"resistance:1:45","",0x7d9952),
  new Drink("bogatyr_beer","Богатырское пиво","Bogatyr beer",Kind.BEER,2,"strength:2:60","",0xb96b29),
  new Drink("miner_beer","Пиво землекопа","Miner's beer",Kind.BEER,2,"haste:2:90","",0xa99143),
  new Drink("traveller_beer","Пиво странника","Traveller's beer",Kind.BEER,2,"speed:2:90","",0x9d8b63),
  new Drink("honey_spiced_beer","Медово-пряное пиво","Honey spiced beer",Kind.BEER,2,"absorption:2:60","",0xf0ac45),
  new Drink("apple_mead","Яблочная медовуха","Apple mead",Kind.MEAD,1,"regeneration:1:20","",0xcab35b),
  new Drink("raspberry_mead","Малиновая медовуха","Raspberry mead",Kind.MEAD,2,"regeneration:2:15","",0xc64e65),
  new Drink("blueberry_mead","Черничная медовуха","Blueberry mead",Kind.MEAD,1,"night_vision:1:300","",0x555fbd),
  new Drink("lingonberry_mead","Брусничная медовуха","Lingonberry mead",Kind.MEAD,2,"resistance:2:60","",0xa93d55),
  new Drink("juniper_mead","Можжевеловая медовуха","Juniper mead",Kind.MEAD,2,"speed:2:60","",0x82985a),
  new Drink("spiced_mead","Пряная медовуха","Spiced mead",Kind.MEAD,2,"strength:2:60","",0xc98e39),
  new Drink("healer_mead","Медовуха знахаря","Healer's mead",Kind.MEAD,2,"regeneration:2:20","cleanse",0x83c18a),
  new Drink("guardian_mead","Медовуха защитника","Guardian mead",Kind.MEAD,2,"resistance:2:45,absorption:2:45","",0xe0c67b),
  new Drink("firebird_mead","Медовуха Жар-птицы","Firebird mead",Kind.MEAD,4,"","rescue",0xf8a83e),
  new Drink("upyr_wine","Кровавое вино Упыря","Upyr blood wine",Kind.WINE,3,"","blood",0x8c263c),
  new Drink("nav_wine","Призрачное вино Нави","Nav ghost wine",Kind.WINE,3,"invisibility:1:60","ghost",0xa493d3),
  new Drink("mor_beer","Моровое пиво","Mor beer",Kind.BEER,3,"","mor",0x769c53),
  new Drink("fire_cider","Огненный сидр","Fire cider",Kind.CIDER,2,"fire_resistance:1:180","",0xe26128),
  new Drink("forest_mead","Лесная медовуха","Forest mead",Kind.MEAD,3,"regeneration:2:45,resistance:1:45","",0x62a16e),
  new Drink("berserker_wine","Вино берсерка","Berserker wine",Kind.WINE,3,"strength:2:60,speed:2:60","berserk",0x9e4040),
  new Drink("unyielding_drink","Напиток несокрушимости","Unyielding drink",Kind.MEAD,4,"resistance:2:90,absorption:2:90","",0xb8aee0),
  new Drink("raspberry_wine","Малиновое вино","Raspberry wine",Kind.WINE,1,"regeneration:1:12","",0xc75467),
  new Drink("blueberry_wine","Черничное вино","Blueberry wine",Kind.WINE,1,"night_vision:1:120","",0x4c55a2),
  new Drink("blackcurrant_wine","Смородиновое вино","Blackcurrant wine",Kind.WINE,1,"luck:1:60","",0x583d78),
  new Drink("lingonberry_liqueur","Брусничная наливка","Lingonberry liqueur",Kind.WINE,1,"resistance:1:45","",0xad3754),
  new Drink("cranberry_liqueur","Клюквенная наливка","Cranberry liqueur",Kind.WINE,1,"","cleanse",0xb9474a),
  new Drink("berry_wine","Ягодное вино","Berry wine",Kind.WINE,0,"saturation:1:5","",0x863a70),
  new Drink("sbiten","Сбитень","Sbiten",Kind.SOFT,0,"","warm",0xd6a34f),
  new Drink("chamomile_tea","Ромашковый чай","Chamomile tea",Kind.SOFT,0,"","weakness",0xd7d477),
  new Drink("herbal_tea","Травяной чай","Herbal tea",Kind.SOFT,0,"saturation:1:4","",0x8eaa64),
  new Drink("juniper_infusion","Можжевеловый настой","Juniper infusion",Kind.SOFT,0,"","slowness",0x879a73),
  new Drink("honey_kvass","Медовый квас","Honey kvass",Kind.KVASS,0,"saturation:1:4","",0xc3974c),
  new Drink("apple_kvass","Яблочный квас","Apple kvass",Kind.KVASS,0,"saturation:1:4","",0xb3a357),
  new Drink("raspberry_mors","Малиновый морс","Raspberry mors",Kind.SOFT,0,"saturation:1:3","",0xc94365),
  new Drink("cranberry_mors","Клюквенный морс","Cranberry mors",Kind.SOFT,0,"saturation:1:3","",0xb8314b),
  new Drink("blueberry_mors","Черничный морс","Blueberry mors",Kind.SOFT,0,"saturation:1:3","",0x535aa4));
 private static final Map<String,Drink> BY_ID=new LinkedHashMap<>();
 static {for(Drink d:ALL)BY_ID.put(d.id(),d);}
 public static Drink get(String id){return BY_ID.get(id);}
 public static boolean exists(String id){return BY_ID.containsKey(id);}
 public static int servings(String id){Drink d=get(id);return d==null?8:d.servings();}
 public static Rarity rarity(Drink d){return switch(d.rank()){case 0->Rarity.COMMON;case 1->Rarity.UNCOMMON;case 2->Rarity.RARE;default->Rarity.EPIC;};}
 public static ItemStack batch(Drink d){
  ItemStack s=new ItemStack(Brewing.item(d.base()));var n=BeverageItem.data(s);n.putString("BrewVariant",d.id());BeverageItem.data(s,n);return s;
 }
 public static String batchBeverage(ItemStack s){
  String key=Brewing.key(s),legacy=Brewing.BATCHES.get(key);
  if(legacy==null||!s.is(Brewing.item(key)))return null;
  String id=BeverageItem.data(s).getString("BrewVariant");if(id.isEmpty())return legacy;
  Drink d=get(id);return d!=null&&d.fermented()&&d.base().equals(key)?id:null;
 }
 private static Holder<MobEffect> effect(String id){
  return switch(id){
   case "saturation"->MobEffects.SATURATION;
   case "speed"->MobEffects.MOVEMENT_SPEED;
   case "regeneration"->MobEffects.REGENERATION;
   case "strength"->MobEffects.DAMAGE_BOOST;
   case "resistance"->MobEffects.DAMAGE_RESISTANCE;
   case "haste"->MobEffects.DIG_SPEED;
   case "absorption"->MobEffects.ABSORPTION;
   case "night_vision"->MobEffects.NIGHT_VISION;
   case "invisibility"->MobEffects.INVISIBILITY;
   case "fire_resistance"->MobEffects.FIRE_RESISTANCE;
   case "luck"->MobEffects.LUCK;
   default->null;
  };
 }
 public static List<Component> details(Drink d,String q){
  List<Component> lines=new ArrayList<>();
  if(q.equals("spoiled")){lines.add(Component.literal("Испорчено: тошнота, отравление"));return lines;}
  for(Effect e:d.parsed()){var effect=effect(e.id());if(effect!=null)lines.add(Component.translatable(effect.value().getDescriptionId()).append(" "+(d.level(e,q)==2?"II":"I")+" · "+BrewRules.duration(e.seconds(),q)+" сек."));}
  String special=DrinkPowers.description(d.special(),q);
  if(!special.isEmpty())lines.add(Component.literal(special));
  return lines;
 }
 public static void apply(Player p,Drink d,String q){
  for(Effect e:d.parsed()){
   var effect=effect(e.id());
   int sec=BrewRules.duration(e.seconds(),q);if(sec>0&&effect!=null)p.addEffect(new MobEffectInstance(effect,sec*20,d.level(e,q)-1));
  }
  if(p instanceof net.minecraft.server.level.ServerPlayer server)DrinkPowers.apply(server,d.special(),q);
 }
 private DrinkCatalog(){}
}
