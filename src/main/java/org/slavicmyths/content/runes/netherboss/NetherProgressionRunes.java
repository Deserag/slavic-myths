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
    public static final String ROOTS="navya_roots",DEBT="unpaid_debt",HUNGER="beast_hunger";
    public static final List<String> IDS=List.of(ROOTS,DEBT,HUNGER);
    public static final int ROOT_CD=500,DEBT_CD=160,HUNGER_CD=100;
    private static final String KEY="NetherProgressionRunes";
    private static final ResourceLocation SLOW_MOD=ResourceLocation.fromNamespaceAndPath("slavicmyths","navya_roots_slow_resistance");
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<ServerPlayer,Series> SERIES=new WeakHashMap<>();
    private static final Map<LivingEntity,Pending> PENDING=new WeakHashMap<>();
    private static final class Series {ItemStack weapon=ItemStack.EMPTY,boots=ItemStack.EMPTY;UUID target;int debt,hits;}
    private record Pending(ServerPlayer player,ItemStack weapon,DamageSource source,float health,boolean debt,boolean hunger,int marks){}
    public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(id.equals(ROOTS)?Rarity.RARE:Rarity.EPIC))));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack stack,String id){return id.equals(ROOTS)?RuneRework.boots(stack):rune(id)&&Set.of("sword","dagger","spear","heavy","whip").contains(Runes.category(stack));}
    private static boolean equipped(ItemStack stack,String id){return supports(stack,id)&&Runes.has(stack,id);}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag data(ServerPlayer p){var n=PathData.data(p);if(!n.contains(KEY,10))n.put(KEY,new CompoundTag());return n.getCompound(KEY);}
    private static boolean ready(ServerPlayer p,String id){return data(p).getLong(id)<=now(p);}
    private static void cooldown(ServerPlayer p,String id,int ticks){data(p).putLong(id,now(p)+ticks);}
    private static Series series(ServerPlayer p){
        var s=SERIES.computeIfAbsent(p,x->new Series());var w=p.getMainHandItem();var b=p.getItemBySlot(EquipmentSlot.FEET);
        if(s.weapon!=w||!equipped(w,DEBT)||!eligible(p)){s.weapon=w;s.target=null;s.debt=0;}
        if(s.boots!=b||!equipped(b,ROOTS)||!eligible(p)){s.boots=b;s.hits=0;}
        return s;
    }
    public static int debtMarks(ServerPlayer p){return series(p).debt;}
    public static int rootHits(ServerPlayer p){return series(p).hits;}
    public static double debtBonus(int marks){return .08*Math.clamp(marks,0,5);}
    public static float hungerHeal(float actual,float hp,float max){boolean desperate=hp<.30F*max;return Math.min(desperate?6F:4F,Math.max(0,actual)*(desperate?.20F:.10F));}
    private static boolean melee(DamageSource s,ServerPlayer p){return s.is(DamageTypes.PLAYER_ATTACK)&&s.getEntity()==p&&s.getDirectEntity()==p&&!org.slavicmyths.poloz.PolozRewardEvents.secondary(p);}
    private static boolean target(ServerPlayer p,LivingEntity t){return p!=t&&t.isAlive()&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t)&&CombatTargeting.affiliation(t)==null;}
    private static boolean hostile(ServerPlayer p,LivingEntity t){return target(p,t)&&CombatTargeting.isHostileTo(p,t);}
    // Capture source at effect application. Do not weaken scripted/boss control.
    public static void noteSlowness(LivingEntity target,MobEffectInstance effect,Entity source){
        if(!(target instanceof ServerPlayer p)||effect==null||!effect.getEffect().equals(MobEffects.MOVEMENT_SLOWDOWN))return;
        if(source instanceof Projectile projectile)source=projectile.getOwner();
        boolean boss=source instanceof LivingEntity a&&(CombatTargeting.bossMode(a)||a.getType().is(CombatTargeting.BOSS)||CombatTargeting.sceneProtected(a));
        data(p).putBoolean("ProtectedSlow",boss||protectedSlow(p));
    }
    private static boolean protectedSlow(ServerPlayer p){
        var n=p.getPersistentData();var a=p.getLastHurtByMob();
        return MobEffects.MOVEMENT_SLOWDOWN.is(ClassControl.PROTECTED)||org.slavicmyths.mor.MorBlockExposure.applying(p)||n.contains(org.slavicmyths.morozko.FrostCold.KEY)||n.getBoolean("Quest185Ground."+MobEffects.MOVEMENT_SLOWDOWN.value().getDescriptionId())||
            a!=null&&p.tickCount-p.getLastHurtByMobTimestamp()<=1&&(a.getType().is(CombatTargeting.BOSS)||CombatTargeting.bossMode(a)||CombatTargeting.sceneProtected(a));
    }
    public static double slowCorrection(int amplifier){double penalty=.15*(amplifier+1);return penalty>=1?0:(1-penalty*.5)/(1-penalty)-1;}
    private static void slow(ServerPlayer p){
        var effect=p.getEffect(MobEffects.MOVEMENT_SLOWDOWN);var n=data(p);
        if(effect==null)n.remove("ProtectedSlow");
        double amount=effect!=null&&eligible(p)&&equipped(p.getItemBySlot(EquipmentSlot.FEET),ROOTS)&&!n.getBoolean("ProtectedSlow")&&!protectedSlow(p)?slowCorrection(effect.getAmplifier()):0;
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a==null)return;var old=a.getModifier(SLOW_MOD);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(SLOW_MOD);
        if(amount>0)a.addTransientModifier(new AttributeModifier(SLOW_MOD,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p){series(p);slow(p);}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){
        var t=e.getEntity();var src=e.getSource();PENDING.remove(t);
        if(t.level().isClientSide||e.getNewDamage()<=0||!(src.getEntity() instanceof ServerPlayer p)||!eligible(p)||!melee(src,p)||!target(p,t))return;
        var w=p.getMainHandItem();boolean debt=equipped(w,DEBT)&&ready(p,DEBT),hunger=equipped(w,HUNGER)&&ready(p,HUNGER);
        if(!debt&&!hunger)return;
        var s=series(p);int marks=debt&&t.getUUID().equals(s.target)?s.debt:0;
        if(debt&&marks>0)e.setNewDamage((float)(e.getNewDamage()*(1+debtBonus(marks))));
        PENDING.put(t,new Pending(p,w,src,t.getHealth(),debt,hunger,marks));
    }
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){
        var t=e.getEntity();var pending=PENDING.remove(t);
        if(t.level().isClientSide||e.getNewDamage()<=0)return;
        if(pending!=null&&pending.source()==e.getSource()){
            var p=pending.player();
            if(eligible(p)&&p.getMainHandItem()==pending.weapon()){
                float actual=Math.min(pending.health(),e.getNewDamage());
                if(actual>0&&pending.debt()&&equipped(pending.weapon(),DEBT)&&ready(p,DEBT)){
                    var s=series(p);s.target=t.getUUID();
                    if(pending.marks()>=5){s.debt=0;s.target=null;cooldown(p,DEBT,DEBT_CD);}
                    else{s.debt=pending.marks()+1;if(!t.isAlive()){s.debt=0;s.target=null;}}
                }
                if(actual>0&&pending.hunger()&&equipped(pending.weapon(),HUNGER)&&ready(p,HUNGER)){
                    float heal=hungerHeal(actual,p.getHealth(),p.getMaxHealth());
                    if(heal>0&&p.getHealth()<p.getMaxHealth()){p.heal(heal);cooldown(p,HUNGER,HUNGER_CD);}
                }
            }
        }
        if(!(t instanceof ServerPlayer p)||!eligible(p)||!equipped(p.getItemBySlot(EquipmentSlot.FEET),ROOTS)||!ready(p,ROOTS))return;
        if(!(e.getSource().getEntity() instanceof LivingEntity attacker)||!RegionalSavannaAccessories.direct(e.getSource())||!hostile(p,attacker))return;
        var s=series(p);if(++s.hits<3)return;s.hits=0;cooldown(p,ROOTS,ROOT_CD);
        for(var enemy:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(4),a->p.distanceToSqr(a)<=16&&hostile(p,a)&&!(a instanceof Player)&&!a.getType().is(CombatTargeting.BOSS)&&!CombatTargeting.bossMode(a)&&CombatTargeting.canControl(p,a)&&!CombatTargeting.controlResistant(a)&&p.hasLineOfSight(a))){
            enemy.addEffect(new MobEffectInstance(ModEffects.CLASS_ROOT,60,0),p);
            if(enemy instanceof Mob m)m.getNavigation().stop();
        }
    }
    private static void clear(ServerPlayer p){SERIES.remove(p);PENDING.values().removeIf(x->x.player()==p);var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a!=null)a.removeModifier(SLOW_MOD);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    private NetherProgressionRunes(){}
}
