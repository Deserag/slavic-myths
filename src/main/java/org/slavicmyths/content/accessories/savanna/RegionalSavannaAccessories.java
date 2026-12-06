package org.slavicmyths.content.accessories.savanna;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.savanna.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalSavannaAccessories {
    public record Spec(String id,String slot,Rarity rarity){}
    public static final List<Spec> SPECS=AccessoryDefinitions.REGIONALSAVANNAACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();


    // Technical tuning where the original design provided no numeric value.
    public static final int POLKAN_RAMP=60;
    public static final double POLKAN_MAX_SPEED=.30,CROWN_MAX_DAMAGE=.60,CROWN_MAX_ATTACK=.40,CROWN_MAX_SPEED=.30,SHADOW_SLOW=.20;

    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){return e!=null&&e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}











    public static boolean direct(DamageSource s){return RegionalSavannaAccessoryEffects.direct(s);}


    public static int hyena(ServerPlayer p){return RegionalSavannaAccessoryEffects.hyena(p);}
    public static int strikes(ServerPlayer p){return RegionalSavannaAccessoryEffects.strikes(p);}
    public static double polkan(ServerPlayer p){return RegionalSavannaAccessoryEffects.polkan(p);}

    public static double damageBonus(ServerPlayer p){return RegionalSavannaAccessoryEffects.damageBonus(p);}
    public static double vulnerability(ServerPlayer p){return RegionalSavannaAccessoryEffects.vulnerability(p);}

    public static void refresh(ServerPlayer p){RegionalSavannaAccessoryEffects.refresh(p);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){RegionalSavannaAccessoryEffects.tick(e);}
    public static float exhaustion(ServerPlayer p,float amount){return RegionalSavannaAccessoryEffects.exhaustion(p,amount);}
    public static void activateShadow(ServerPlayer p){RegionalSavannaAccessoryEffects.activateShadow(p);}
    public static boolean blockOrdinaryControl(LivingEntity target,MobEffectInstance effect,Entity source){return RegionalSavannaAccessoryEffects.blockOrdinaryControl(target,effect,source);}
    @SubscribeEvent(priority=EventPriority.HIGH) public static void damage(LivingIncomingDamageEvent e){RegionalSavannaAccessoryEffects.damage(e);}
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){RegionalSavannaAccessoryEffects.hit(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void kill(LivingDeathEvent e){RegionalSavannaAccessoryEffects.kill(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){RegionalSavannaAccessoryEffects.drops(e);}
    private RegionalSavannaAccessories(){}
}
