package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.EarlyAccessories;
import org.slavicmyths.content.accessories.ExchangeAccessoryMenu;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

/** Server-owned exchange accessory effects; never mutates a weapon's base attributes. */
@EventBusSubscriber(modid="slavicmyths")
public final class ExchangeAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=AccessoryDefinitions.EXCHANGEACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();



    static ResourceLocation key(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));ExchangeAccessoryMenu.register();}
    public static Item item(String id){return ITEMS.get(id).get();}
    static boolean equipped(LivingEntity e,String id){return e instanceof ServerPlayer p&&!p.isSpectator()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}
    public static boolean wears(LivingEntity e,String id){return e.isAlive()&&equipped(e,id);}
    public static boolean eligible(ServerPlayer p){return ExchangeAccessoryEffects.eligible(p);}









    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){ExchangeAccessoryEffects.tick(e);}
    @SubscribeEvent public static void heal(LivingHealEvent e){ExchangeAccessoryEffects.heal(e);}
    /** Invoked after vanilla heal completes; actual HP delta, not the requested heal. */
    public static void healed(LivingEntity entity,float before){ExchangeAccessoryEffects.healed(entity,before);}
    @SubscribeEvent(priority=EventPriority.NORMAL) public static void incoming(LivingIncomingDamageEvent e){ExchangeAccessoryEffects.incoming(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void critical(LivingDamageEvent.Pre e){ExchangeAccessoryEffects.critical(e);}
    public static boolean asleep(Mob m){return ExchangeAccessoryEffects.asleep(m);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hit(LivingDamageEvent.Post e){ExchangeAccessoryEffects.hit(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void block(LivingShieldBlockEvent e){ExchangeAccessoryEffects.block(e);}
    /** The vanilla totem is checked first, before LivingDeathEvent; never consumes a totem. */
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){ExchangeAccessoryEffects.death(e);}
    public static int morVictories(ServerPlayer p){return ExchangeAccessoryEffects.morVictories(p);}
    public static boolean reflected(Projectile projectile){return ExchangeAccessoryEffects.reflected(projectile);}
    public static boolean reflectionRoll(ServerPlayer p,LivingEntity caster){return ExchangeAccessoryEffects.reflectionRoll(p,caster);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void projectile(ProjectileImpactEvent e){ExchangeAccessoryEffects.projectile(e);}
    /** Use only at confirmed active-skill cooldown commits, never on a generic item cooldown. */
    public static int skillCooldown(ServerPlayer p,String skill,boolean magical,int ticks){return ExchangeAccessoryEffects.skillCooldown(p,skill,magical,ticks);}
    public static int skillCooldown(ServerPlayer p,ItemStack weapon,String skill,boolean magical,int ticks){return ExchangeAccessoryEffects.skillCooldown(p,weapon,skill,magical,ticks);}
    private ExchangeAccessories(){}
}
