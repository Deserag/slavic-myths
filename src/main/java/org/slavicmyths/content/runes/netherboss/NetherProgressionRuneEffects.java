package org.slavicmyths.content.runes.netherboss;
import org.slavicmyths.content.runes.Runes;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.DEBT;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.DEBT_CD;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.HUNGER;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.HUNGER_CD;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.ROOTS;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.ROOT_CD;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.after;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.before;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.debtBonus;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.debtMarks;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.dimension;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.hungerHeal;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.logout;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.noteSlowness;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.respawn;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.rootHits;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.slowCorrection;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.supports;
import static org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.tick;

/** Family-owned execution/presentation; the original facade preserves bootstrap and event/API entry points. */
final class NetherProgressionRuneEffects {
    private static final String KEY="NetherProgressionRunes";

    private static final ResourceLocation SLOW_MOD=ResourceLocation.fromNamespaceAndPath("slavicmyths","navya_roots_slow_resistance");

    private static final Map<ServerPlayer,Series> SERIES=new WeakHashMap<>();

    private static final Map<LivingEntity,Pending> PENDING=new WeakHashMap<>();

    private static final class Series {ItemStack weapon=ItemStack.EMPTY,boots=ItemStack.EMPTY;UUID target;int debt,hits;}

    private record Pending(ServerPlayer player,ItemStack weapon,DamageSource source,float health,boolean debt,boolean hunger,int marks){}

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

    public static void tick(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p){series(p);slow(p);}}

    public static void before(LivingDamageEvent.Pre e){
        var t=e.getEntity();var src=e.getSource();PENDING.remove(t);
        if(t.level().isClientSide||e.getNewDamage()<=0||!(src.getEntity() instanceof ServerPlayer p)||!eligible(p)||!melee(src,p)||!target(p,t))return;
        var w=p.getMainHandItem();boolean debt=equipped(w,DEBT)&&ready(p,DEBT),hunger=equipped(w,HUNGER)&&ready(p,HUNGER);
        if(!debt&&!hunger)return;
        var s=series(p);int marks=debt&&t.getUUID().equals(s.target)?s.debt:0;
        if(debt&&marks>0)e.setNewDamage((float)(e.getNewDamage()*(1+debtBonus(marks))));
        PENDING.put(t,new Pending(p,w,src,t.getHealth(),debt,hunger,marks));
    }

    public static void after(LivingDamageEvent.Post e){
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

    public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}

    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}

    public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    private NetherProgressionRuneEffects() {}
}
