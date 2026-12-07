package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.entity.boss.nether.halls.ShadowDecoy;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class NetherAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=AccessoryDefinitions.NETHERACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();

    private static final Map<String,String> BOSSES=Map.of("guardian_head","living_roots_belt","zharenitsa_head","absorbed_flame_necklace","magma","volcanic_heart_ring","posten","four_faces_accessory_crown");


    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()).fireResistant(),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static Item bossReward(String kind){String id=BOSSES.get(kind);return id==null?null:item(id);}
    public static boolean wears(LivingEntity e,String id){return e instanceof ServerPlayer p&&p.isAlive()&&!p.isSpectator()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}









    public static MobEffectInstance incomingEffect(LivingEntity entity,MobEffectInstance effect){return NetherAccessoryEffects.incomingEffect(entity,effect);}
    @SubscribeEvent(priority=EventPriority.HIGH) public static void incoming(LivingIncomingDamageEvent e){NetherAccessoryEffects.incoming(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void pre(LivingDamageEvent.Pre e){NetherAccessoryEffects.pre(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(LivingDamageEvent.Post e){NetherAccessoryEffects.post(e);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){NetherAccessoryEffects.tick(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){NetherAccessoryEffects.death(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){NetherAccessoryEffects.drops(e);}

    @SubscribeEvent public static void target(LivingChangeTargetEvent e){NetherAccessoryEffects.target(e);}
    private NetherAccessories(){}
}
