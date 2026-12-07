package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.EarlyAccessories;
import org.slavicmyths.content.accessories.MilitiaAccessories;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rewards.RewardEvents;
import org.slavicmyths.rewards.RewardLedger;

/** Boss-trophy accessories: authoritative server effects, one effect per equipped item. */
@EventBusSubscriber(modid="slavicmyths")
public final class BossAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=AccessoryDefinitions.BOSSACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();



    record SuppressedHit(UUID player,DamageSource source){}







    static ResourceLocation key(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity p,String id){return p instanceof ServerPlayer player&&player.isAlive()&&!player.isSpectator()&&!FolkAccessoryItem.equipped(player,item(id)).isEmpty();}







    public static boolean pierces(DamageSource s,LivingEntity target){return BossAccessoryEffects.pierces(s,target);}
    public static MobEffectInstance incomingEffect(LivingEntity target,MobEffectInstance effect){return BossAccessoryEffects.incomingEffect(target,effect);}

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){BossAccessoryEffects.tick(e);}



    @SubscribeEvent public static void summonTick(EntityTickEvent.Post e){BossAccessoryEffects.summonTick(e);}



    @SubscribeEvent public static void applied(MobEffectEvent.Added e){BossAccessoryEffects.applied(e);}




    @SubscribeEvent(priority=EventPriority.NORMAL) public static void incoming(LivingIncomingDamageEvent e){BossAccessoryEffects.incoming(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void finalDamage(LivingDamageEvent.Pre e){BossAccessoryEffects.finalDamage(e);}


    @SubscribeEvent public static void burnCleanup(EntityTickEvent.Post e){BossAccessoryEffects.burnCleanup(e);}
    public static Vec3 behind(ServerPlayer p,LivingEntity attacker){return BossAccessoryEffects.behind(p,attacker);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void after(LivingDamageEvent.Post e){BossAccessoryEffects.after(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void death(LivingDeathEvent e){BossAccessoryEffects.death(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){BossAccessoryEffects.drops(e);}
    /** Call from the existing personal victory/claim ledger, not raw mob death for story bosses. */
    public static void storyVictory(ServerPlayer p,int index){BossAccessoryEffects.storyVictory(p,index);}
    private BossAccessories(){}
}
