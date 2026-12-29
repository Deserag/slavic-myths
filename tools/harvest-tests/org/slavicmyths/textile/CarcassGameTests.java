package org.slavicmyths.textile;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class CarcassGameTests {
    @GameTest(template="empty")
    public static void horseLeatherBundlesWithoutMultiplyingEquipment(GameTestHelper h){
        var p=player(h);h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(true,h.getLevel().getServer());
        for(boolean knife:List.of(false,true)){
            var horse=EntityType.HORSE.create(h.getLevel());horse.moveTo(p.position());horse.setOwnerUUID(p.getUUID());
            h.assertTrue(CarcassAnimals.eligible(horse),"Owned horse excluded from harvesting");
            var armor=new ItemStack(Items.DIAMOND_HORSE_ARMOR);armor.set(DataComponents.CUSTOM_NAME,Component.literal("Keep my armour"));
            var drops=new ArrayList<ItemEntity>();
            for(var stack:List.of(new ItemStack(Items.LEATHER,2),new ItemStack(Items.SADDLE),armor))drops.add(new ItemEntity(h.getLevel(),horse.getX(),horse.getY(),horse.getZ(),stack));
            TextileEvents.drops(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(horse,h.getLevel().damageSources().playerAttack(p),drops,true));
            h.assertTrue(drops.size()==2&&drops.stream().noneMatch(d->d.getItem().is(Items.LEATHER)),"Horse equipment was bundled or native leather duplicated");
            h.assertTrue(drops.stream().anyMatch(d->d.getItem().is(Items.DIAMOND_HORSE_ARMOR)&&Component.literal("Keep my armour").equals(d.getItem().get(DataComponents.CUSTOM_NAME))),"Equipment components lost");
            var bags=h.getLevel().getEntitiesOfClass(Carcass.class,horse.getBoundingBox().inflate(2));h.assertTrue(bags.size()==1,"Expected one horse bundle");
            p.setItemSlot(EquipmentSlot.MAINHAND,knife?new ItemStack(Textiles.item("butchering_knife")):ItemStack.EMPTY);
            bags.getFirst().interact(p,InteractionHand.MAIN_HAND);
            h.assertTrue(collect(h,horse.position()).equals(Map.of(Items.LEATHER,knife?3:2)),"Incorrect horse yield or duplicated equipment");horse.discard();
        }h.succeed();
    }
    @GameTest(template="empty")
    public static void tugarinDurabilityExceedsDiamondWithoutExtraHitWear(GameTestHelper h){
        var tugarin=new ItemStack(org.slavicmyths.content.weapons.RareWeapons.TUGARIN.get());var diamond=new ItemStack(Items.DIAMOND_SWORD);
        h.assertTrue(tugarin.getMaxDamage()==2500&&diamond.getMaxDamage()==1561,"Incorrect Tugarin/diamond durability");
        var p=player(h);var target=EntityType.COW.create(h.getLevel());
        for(var sword:List.of(tugarin,diamond)){sword.getItem().hurtEnemy(sword,target,p);sword.getItem().postHurtEnemy(sword,target,p);h.assertTrue(sword.getDamageValue()==1,"Ordinary strike consumed extra durability");}
        tugarin.setDamageValue(200);var saved=tugarin.save(h.getLevel().registryAccess());
        var restored=ItemStack.parse(h.getLevel().registryAccess(),saved).orElseThrow();
        h.assertTrue(restored.getMaxDamage()==2500&&restored.getDamageValue()==200,"Saved weapon lost durability or repaired itself");
        System.out.println("TUGARIN_DURABILITY_PASS max=2500 diamond=1561 ordinaryHit=1 savedDamage=200");target.discard();h.succeed();
    }
    private static final class ProbeConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        ProbeConnection(){super(PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class ProbeListener extends ServerGamePacketListenerImpl {
        ProbeListener(ServerPlayer p){super(p.getServer(),new ProbeConnection(),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> p){}
        @Override public void send(Packet<?> p,PacketSendListener listener){}
    }
    private static ServerPlayer player(GameTestHelper h){
        var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"HarvestProbe"),ClientInformation.createDefault());
        p.connection=new ProbeListener(p);p.setGameMode(GameType.SURVIVAL);p.moveTo(h.absoluteVec(new Vec3(4,3,4)));p.setNoGravity(true);
        for(int i=0;i<61;i++)p.tick();
        return p;
    }
    private static Carcass bundle(GameTestHelper h,ItemStack... contents){
        var bag=Textiles.CARCASS.get().create(h.getLevel());
        if(bag==null)throw new IllegalStateException("No carcass entity");
        bag.setup(Carcass.Kind.GENERIC,false);bag.moveTo(h.absoluteVec(new Vec3(4,3,4)));
        var drops=new ArrayList<ItemEntity>();
        for(var stack:contents)drops.add(new ItemEntity(h.getLevel(),bag.getX(),bag.getY(),bag.getZ(),stack));
        bag.storeLoot(drops);h.getLevel().addFreshEntity(bag);return bag;
    }
    private static Map<Item,Integer> collect(GameTestHelper h,Vec3 center){
        Map<Item,Integer> counts=new HashMap<>();
        for(var entity:h.getLevel().getEntitiesOfClass(ItemEntity.class,new net.minecraft.world.phys.AABB(center,center).inflate(3))){
            counts.merge(entity.getItem().getItem(),entity.getItem().getCount(),Integer::sum);entity.discard();
        }
        return counts;
    }

    @GameTest(template="empty")
    public static void bareHandsAndUnrelatedToolsOpenExactlyOnce(GameTestHelper h){
        var p=player(h);var axe=new ItemStack(Items.IRON_AXE);p.setItemSlot(EquipmentSlot.MAINHAND,axe);
        var bag=bundle(h,new ItemStack(Items.BEEF,2),new ItemStack(Items.BLUE_WOOL),new ItemStack(Items.RABBIT_FOOT));var at=bag.position();
        h.assertTrue(bag.interact(p,InteractionHand.MAIN_HAND).consumesAction(),"Non-knife tool refused");
        h.assertTrue(axe.getDamageValue()==0,"Unrelated tool was damaged");
        h.assertTrue(collect(h,at).equals(Map.of(Items.BEEF,2,Items.BLUE_WOOL,1,Items.RABBIT_FOOT,1)),"Native resources changed without knife");
        h.assertTrue(!bag.interact(p,InteractionHand.MAIN_HAND).consumesAction()&&collect(h,at).isEmpty(),"Bundle opened twice");
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);bag=bundle(h,new ItemStack(Items.FEATHER,2));at=bag.position();
        h.assertTrue(bag.interact(p,InteractionHand.MAIN_HAND).consumesAction(),"Empty hand refused");
        h.assertTrue(collect(h,at).equals(Map.of(Items.FEATHER,2)),"Bare hand changed yield");h.succeed();
    }

    @GameTest(template="empty")
    public static void offhandKnifeBoostsCommonResourcesButNotRareFoot(GameTestHelper h){
        var p=player(h);var main=new ItemStack(Items.IRON_SWORD);var knife=new ItemStack(Textiles.item("butchering_knife"));
        p.setItemSlot(EquipmentSlot.MAINHAND,main);p.setItemSlot(EquipmentSlot.OFFHAND,knife);
        var bag=bundle(h,new ItemStack(Items.BEEF,2),new ItemStack(Items.BLUE_WOOL),new ItemStack(Items.RABBIT_FOOT));var at=bag.position();
        bag.interact(p,InteractionHand.MAIN_HAND);
        h.assertTrue(collect(h,at).equals(Map.of(Items.BEEF,3,Items.BLUE_WOOL,2,Items.RABBIT_FOOT,1)),"Knife bonus or rare loot incorrect");
        h.assertTrue(knife.getDamageValue()==1&&main.getDamageValue()==0,"Wrong hand/tool durability");h.succeed();
    }

    @GameTest(template="empty")
    public static void savedContentsKeepColorComponentsAndSnapshot(GameTestHelper h){
        var named=new ItemStack(Items.COOKED_BEEF,2);named.set(DataComponents.CUSTOM_NAME,Component.literal("Native loot"));
        var bag=bundle(h,named,new ItemStack(Items.LIME_WOOL));named.setCount(40);
        var tag=bag.saveWithoutId(new CompoundTag());var at=bag.position();bag.discard();
        var restored=Textiles.CARCASS.get().create(h.getLevel());if(restored==null)throw new IllegalStateException();restored.load(tag);h.getLevel().addFreshEntity(restored);
        restored.interact(player(h),InteractionHand.MAIN_HAND);
        var drops=h.getLevel().getEntitiesOfClass(ItemEntity.class,new net.minecraft.world.phys.AABB(at,at).inflate(3));
        h.assertTrue(drops.stream().anyMatch(e->e.getItem().is(Items.COOKED_BEEF)&&e.getItem().getCount()==2&&Component.literal("Native loot").equals(e.getItem().get(DataComponents.CUSTOM_NAME))),"Contents/components lost or source stack aliased");
        h.assertTrue(collect(h,at).equals(Map.of(Items.COOKED_BEEF,2,Items.LIME_WOOL,1)),"Saved loot changed");h.succeed();
    }

    @GameTest(template="empty")
    public static void nativeSheepDeathRetainsColorAndHonorsShearing(GameTestHelper h){
        var p=player(h);h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(true,h.getLevel().getServer());
        for(boolean sheared:List.of(false,true)){
            Sheep sheep=EntityType.SHEEP.create(h.getLevel());if(sheep==null)throw new IllegalStateException();
            sheep.moveTo(p.position());sheep.setNoAi(true);sheep.setColor(DyeColor.BLUE);sheep.setSheared(sheared);h.getLevel().addFreshEntity(sheep);
            var at=sheep.position();sheep.hurt(h.getLevel().damageSources().playerAttack(p),1000);
            var bags=h.getLevel().getEntitiesOfClass(Carcass.class,sheep.getBoundingBox().inflate(2));
            h.assertTrue(bags.size()==1,"Native sheep kill did not create one bundle");
            h.assertTrue(collect(h,at).isEmpty(),"Resources duplicated outside bundle");
            bags.get(0).interact(p,InteractionHand.MAIN_HAND);var loot=collect(h,at);
            h.assertTrue(loot.getOrDefault(Items.BLUE_WOOL,0)==(sheared?0:1),"Wrong colored/sheared wool");
            h.assertTrue(loot.getOrDefault(Items.WHITE_WOOL,0)==0,"Invented white wool");sheep.discard();
        }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void addedFaunaUseSharedHarvestAdmission(GameTestHelper h){
        for(String id:List.of("goose","duck","domestic_goat","brown_bear","forest_wolf","boar","stag","doe","aurochs","saiga","tarpan","jayran","jackal","striped_hyena","persian_leopard","pheasant","steppe_eagle","pike","carp","crayfish","silverwing","void_ray","void_turtle","air_serpent","sky_whale","rocktooth","celestial_deer","azure_fish","crimson_pollinator","void_angler")){
            var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);h.assertTrue(BuiltInRegistries.ENTITY_TYPE.containsKey(key),"Missing fauna fixture "+id);
            var entity=BuiltInRegistries.ENTITY_TYPE.get(key).create(h.getLevel());
            h.assertTrue(entity instanceof net.minecraft.world.entity.LivingEntity&&CarcassAnimals.eligible((net.minecraft.world.entity.LivingEntity)entity),"Fauna not harvestable: "+id);
            entity.discard();
        }
        var baby=EntityType.SHEEP.create(h.getLevel());if(baby==null)throw new IllegalStateException();baby.setBaby(true);h.assertTrue(!CarcassAnimals.eligible(baby),"Baby generated adult harvest");baby.discard();h.succeed();
    }

    @GameTest(template="empty")
    public static void nativeNewFaunaDeathsActuallyCreateBundles(GameTestHelper h){
        var p=player(h);h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(true,h.getLevel().getServer());
        for(String id:List.of("boar","aurochs","pike")){
            var type=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
            var animal=(net.minecraft.world.entity.Mob)type.create(h.getLevel());if(animal==null)throw new IllegalStateException();
            animal.moveTo(p.position());animal.setNoAi(true);h.getLevel().addFreshEntity(animal);var at=animal.position();
            animal.hurt(h.getLevel().damageSources().playerAttack(p),1000);
            var bags=h.getLevel().getEntitiesOfClass(Carcass.class,animal.getBoundingBox().inflate(2));
            h.assertTrue(bags.size()==1,"Native added animal did not create one bundle: "+id);
            h.assertTrue(collect(h,at).isEmpty(),"Native added animal duplicated its resources");
            bags.get(0).interact(p,InteractionHand.MAIN_HAND);var loot=collect(h,at);
            var meat=id.equals("aurochs")?Items.BEEF:BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id.equals("boar")?"raw_boar_meat":"raw_pike"));
            h.assertTrue(loot.getOrDefault(meat,0)>=1,"Native animal meat lost: "+id);animal.discard();
        }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void butcherAccessoryAppliesOnceAfterKnifeBonus(GameTestHelper h){
        var p=player(h);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Textiles.item("butchering_knife")));
        var bag=bundle(h,new ItemStack(Items.BEEF,2),new ItemStack(Items.BLUE_WOOL));bag.getPersistentData().putBoolean("ButcherAccessoryBonus",true);var at=bag.position();
        bag.interact(p,InteractionHand.MAIN_HAND);
        h.assertTrue(collect(h,at).equals(Map.of(Items.BEEF,6,Items.BLUE_WOOL,4)),"Accessory bonus doubled twice or omitted a wool color");h.succeed();
    }
}
