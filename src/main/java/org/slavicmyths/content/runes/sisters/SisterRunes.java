package org.slavicmyths.content.runes.sisters;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.sisters.*;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.*;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;

/** Passive rune powers from the six remaining sisters and Viy. No boss curse is copied to players. */
@EventBusSubscriber(modid="slavicmyths")
public final class SisterRunes {
    public static final String PRESSURE=org.slavicmyths.content.runes.RuneIds.CRUSHING_PRESSURE,ICE=org.slavicmyths.content.runes.RuneIds.ICY_FEVER,FIRE=org.slavicmyths.content.runes.RuneIds.FIERY_RETRIBUTION,SILENCE=org.slavicmyths.content.runes.RuneIds.SILENCE,FRACTURE=org.slavicmyths.content.runes.RuneIds.FRACTURE,HARVEST=org.slavicmyths.content.runes.RuneIds.DEADLY_HARVEST,GAZE=org.slavicmyths.content.runes.RuneIds.CURSED_GAZE;
    public static final List<String> IDS=org.slavicmyths.content.runes.RuneFamilyDefinitions.SISTERRUNES_IDS;
    private static final Set<String> MELEE=org.slavicmyths.content.runes.RuneFamilyDefinitions.SISTERRUNES_MELEE;
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();

    public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(Set.of(PRESSURE,ICE,FIRE).contains(id)?Rarity.RARE:Rarity.EPIC))));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack stack,String id){
        String c=Runes.category(stack);
        return switch(id){
            case PRESSURE->c.equals("heavy");
            case FRACTURE->c.equals("heavy")&&fractureWeapon(stack);
            case ICE->c.equals("bow");
            case FIRE->c.equals("shield");
            case SILENCE->c.equals("sword")||c.equals("dagger");
            case HARVEST->MELEE.contains(c);
            case GAZE->stack.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.HELMET;
            default->false;
        };
    }
    private static boolean fractureWeapon(ItemStack stack){
        if(stack.getItem() instanceof AxeItem||stack.getItem() instanceof net.minecraft.world.item.MaceItem)return true;
        String path=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.contains("hammer")||path.contains("mace")||path.contains("axe")||path.equals("club")||path.endsWith("chekan");
    }

    public static boolean silenced(LivingEntity e){return SisterRuneEffects.silenced(e);}
    public static int nextFracture(int previous){return SisterRuneEffects.nextFracture(previous);}
    public static boolean belowHarvestThreshold(float health,float max){return SisterRuneEffects.belowHarvestThreshold(health, max);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void attack(AttackEntityEvent e){SisterRuneEffects.attack(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){SisterRuneEffects.before(e);}
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){SisterRuneEffects.after(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void shield(LivingShieldBlockEvent e){SisterRuneEffects.shield(e);}

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){SisterRuneEffects.tick(e);}

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){SisterRuneEffects.logout(e);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){SisterRuneEffects.dimension(e);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){SisterRuneEffects.respawn(e);}
    static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("slavicmyths",key);}
public static final class PressureEffect extends MobEffect {
        public PressureEffect(){super(MobEffectCategory.HARMFUL,0xC48A54);
            addAttributeModifier(Attributes.ARMOR,id("rune_pressure_armor"),-.30,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE,id("rune_pressure_knockback"),-.25,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }
public static final class FractureRuneEffect extends MobEffect {
        public FractureRuneEffect(){super(MobEffectCategory.HARMFUL,0xB74336);
            addAttributeModifier(Attributes.MOVEMENT_SPEED,id("rune_fracture_movement"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->-.15);
            addAttributeModifier(Attributes.ATTACK_SPEED,id("rune_fracture_attack"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=1?-.25:0);
            addAttributeModifier(Attributes.ARMOR,id("rune_fracture_armor"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=2?-.30:0);
        }
    }
public static final class SilenceEffect extends MobEffect {public SilenceEffect(){super(MobEffectCategory.HARMFUL,0xC4B8D7);}}
public static final class HarvestEffect extends MobEffect {public HarvestEffect(){super(MobEffectCategory.HARMFUL,0xA7DA66);}}
    private SisterRunes(){}
}
