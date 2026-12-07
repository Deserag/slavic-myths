package org.slavicmyths.content.runes.netherboss;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.netherboss.*;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.*;
import org.slavicmyths.rpg.classes.ClassControl;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;

/** Three passive boss runes. Timers belong to the player, never the item copy. */
@EventBusSubscriber(modid="slavicmyths")
public final class NetherProgressionRunes {
    public static final String ROOTS=org.slavicmyths.content.runes.RuneIds.NAVYA_ROOTS,DEBT=org.slavicmyths.content.runes.RuneIds.UNPAID_DEBT,HUNGER=org.slavicmyths.content.runes.RuneIds.BEAST_HUNGER;
    public static final List<String> IDS=NetherRuneDefinitions.IDS;
    public static final int ROOT_CD=NetherRuneDefinitions.ROOT_COOLDOWN_TICKS,DEBT_CD=NetherRuneDefinitions.DEBT_COOLDOWN_TICKS,HUNGER_CD=NetherRuneDefinitions.HUNGER_COOLDOWN_TICKS;

    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();

    public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(id.equals(ROOTS)?Rarity.RARE:Rarity.EPIC))));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack stack,String id){return id.equals(ROOTS)?RuneRework.boots(stack):rune(id)&&Set.of("sword","dagger","spear","heavy","whip").contains(Runes.category(stack));}

    public static int debtMarks(ServerPlayer p){return NetherProgressionRuneEffects.debtMarks(p);}
    public static int rootHits(ServerPlayer p){return NetherProgressionRuneEffects.rootHits(p);}
    public static double debtBonus(int marks){return NetherProgressionRuneEffects.debtBonus(marks);}
    public static float hungerHeal(float actual,float hp,float max){return NetherProgressionRuneEffects.hungerHeal(actual, hp, max);}

    // Capture source at effect application. Do not weaken scripted/boss control.
    public static void noteSlowness(LivingEntity target,MobEffectInstance effect,Entity source){NetherProgressionRuneEffects.noteSlowness(target, effect, source);}

    public static double slowCorrection(int amplifier){return NetherProgressionRuneEffects.slowCorrection(amplifier);}

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){NetherProgressionRuneEffects.tick(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){NetherProgressionRuneEffects.before(e);}
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){NetherProgressionRuneEffects.after(e);}

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){NetherProgressionRuneEffects.logout(e);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){NetherProgressionRuneEffects.dimension(e);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){NetherProgressionRuneEffects.respawn(e);}
    private NetherProgressionRunes(){}
}
