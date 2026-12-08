package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.military.*;
import org.slavicmyths.village.VillageRoles;

/** Temporary, player-owned city guards. No jobs, trades, loot, XP or persistent followers. */
@EventBusSubscriber(modid="slavicmyths")
public final class MilitiaAccessories {
    public static final String OWNER="MilitiaAccessoryOwner";
    private static final String UNTIL="MilitiaAccessoryUntil",ATTACKER="MilitiaAccessoryAttacker",READY="MilitiaAccessoryReady";
    public static boolean summoned(Entity e){return e.getPersistentData().hasUUID(OWNER);}
    private static ServerPlayer owner(Entity e){
        if(!summoned(e)||!(e.level() instanceof ServerLevel l))return null;
        return l.getServer().getPlayerList().getPlayer(e.getPersistentData().getUUID(OWNER));
    }
    private static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static boolean threat(ServerPlayer p,LivingEntity target){
        return p!=null&&p.isAlive()&&!p.isSpectator()&&target!=null&&target!=p&&target.isAlive()&&target.level()==p.level()&&!summoned(target)
            &&!(target instanceof Player)&&!(target instanceof AbstractVillager)&&!(target instanceof IronGolem)
            &&!(target instanceof TamableAnimal pet&&pet.isTame())
            &&CombatTargeting.canAttack(p,target)&&!CombatTargeting.sceneProtected(target)
            &&(CombatTargeting.isHostileTo(p,target)||target instanceof Mob mob&&mob.getTarget()==p||p.getLastHurtByMob()==target);
    }
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!(e.getEntity() instanceof ServerPlayer p)||!eligible(p)||!(e.getSource().getEntity() instanceof LivingEntity attacker)||!threat(p,attacker))return;
        boolean rare=PeacefulAccessories.wears(p,"voivode_belt");
        if(!rare&&!PeacefulAccessories.wears(p,"loyal_companion_belt"))return;
        var state=MilitaryQuests.state(p);
        if(now(p)<state.getLong(READY)||p.getRandom().nextFloat()>=(rare?.25F:.20F))return;
        if(spawn(p,attacker,rare)){state.putLong(READY,now(p)+2400);p.getCooldowns().addCooldown(PeacefulAccessories.item("loyal_companion_belt"),2400);p.getCooldowns().addCooldown(PeacefulAccessories.item("voivode_belt"),2400);}
    }
    private static boolean spawn(ServerPlayer p,LivingEntity attacker,boolean rare){
        return spawnGroup(p,attacker,rare?3:2,rare?4:2,rare?900:600,false);
    }
    public static boolean spawnClass(ServerPlayer p,int count,int duration){
        if(p==null||!p.isAlive()||p.isSpectator()||count<1||count>5)return false;
        return spawnGroup(p,null,count,count,duration,true);
    }
    private static boolean spawnGroup(ServerPlayer p,LivingEntity attacker,int guards,int total,int duration,boolean classSource){
        ServerLevel l=p.serverLevel();
        List<Mob> made=new ArrayList<>();Set<BlockPos> used=new HashSet<>();
        for(int i=0;i<total;i++){
            Mob m=i<guards?EntityType.VILLAGER.create(l):EntityType.IRON_GOLEM.create(l);
            if(m==null)return false;
            BlockPos spot=null;
            search:for(int radius=2;radius<=5;radius++)for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
                if(Math.max(Math.abs(x),Math.abs(z))!=radius)continue;
                for(int y=0;y>=-1;y--){
                    BlockPos at=p.blockPosition().offset(x,y,z);
                    if(used.contains(at)||!l.hasChunkAt(at)||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP)||!l.getFluidState(at).isEmpty())continue;
                    m.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);
                    if(l.noCollision(m)&&made.stream().noneMatch(other->other.getBoundingBox().intersects(m.getBoundingBox()))){spot=at.immutable();break search;}
                }
            }
            if(spot==null)return false;
            used.add(spot);
            var n=m.getPersistentData();n.putUUID(OWNER,p.getUUID());if(attacker!=null)n.putUUID(ATTACKER,attacker.getUUID());n.putLong(UNTIL,now(p)+duration);
            if(classSource){n.putString("WarriorSummonClass",org.slavicmyths.rpg.classes.DruzhinnikCombat.id(p));n.putFloat("WarriorSummonDamage",(float)Math.max(1,p.getAttributeValue(Attributes.ATTACK_DAMAGE)*.5));n.putBoolean("ClassXpArtificial",true);}
            m.setPersistenceRequired();m.setCanPickUpLoot(false);
            if(m instanceof Villager v){
                v.setVillagerData(v.getVillagerData().setProfession(VillageRoles.ROLES.get("druzhinnik").get()));
                v.setData(Military.ARCHETYPE,1);v.setData(Military.ACTION,1);
                var hp=v.getAttribute(Attributes.MAX_HEALTH);if(hp!=null)hp.setBaseValue(30);v.setHealth(v.getMaxHealth());
                v.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));v.setDropChance(EquipmentSlot.MAINHAND,0);
                if(attacker!=null){v.getPersistentData().putUUID("GuardAggressor",attacker.getUUID());v.getPersistentData().putLong("GuardAggressorUntil",l.getGameTime()+1000);}
            }else if(m instanceof IronGolem g)g.setPlayerCreated(true);
            made.add(m);
        }
        List<Mob> added=new ArrayList<>();
        for(Mob m:made){if(!l.addFreshEntity(m)){added.forEach(Entity::discard);return false;}added.add(m);}
        return true;
    }
    private static LivingEntity target(Mob m,ServerPlayer p,ServerLevel l){
        var n=m.getPersistentData();var old=n.hasUUID(ATTACKER)?l.getEntity(n.getUUID(ATTACKER)):null;
        if(old instanceof LivingEntity living&&threat(p,living)&&living.distanceToSqr(p)<=32*32)return living;
        return l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(16),e->threat(p,e)).stream().min(Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof Mob m)||!summoned(m)||!(m.level() instanceof ServerLevel l))return;
        ServerPlayer p=owner(m);var n=m.getPersistentData();
        if(p==null||!p.isAlive()||p.isSpectator()||(!n.contains("WarriorSummonClass")&&!eligible(p))||n.contains("WarriorSummonClass")&&!n.getString("WarriorSummonClass").equals(org.slavicmyths.rpg.classes.DruzhinnikCombat.id(p))||p.level()!=l||now(p)>=n.getLong(UNTIL)||m.distanceToSqr(p)>48*48){m.discard();return;}
        if(m.tickCount%5!=0)return;
        LivingEntity enemy=target(m,p,l);
        if(m instanceof Villager v){
            v.setData(Military.ACTION,enemy==null?0:1);
            if(enemy==null){if(m.distanceToSqr(p)>9)m.getNavigation().moveTo(p,1);else m.getNavigation().stop();return;}
            n.putUUID("GuardAggressor",enemy.getUUID());n.putLong("GuardAggressorUntil",l.getGameTime()+40);v.setLastHurtByMob(enemy);
            v.getLookControl().setLookAt(enemy,30,30);
            if(v.distanceToSqr(enemy)<=6.25&&v.hasLineOfSight(enemy)){
                v.getNavigation().stop();if(l.getGameTime()>=n.getLong("MilitiaAttackAt")){n.putLong("MilitiaAttackAt",l.getGameTime()+24);v.swing(InteractionHand.MAIN_HAND);enemy.hurt(l.damageSources().mobAttack(v),n.contains("WarriorSummonClass")?n.getFloat("WarriorSummonDamage"):5);}
            }else v.getNavigation().moveTo(enemy,1);
        }else if(m instanceof IronGolem g){g.setTarget(enemy);if(enemy==null&&g.distanceToSqr(p)>16)g.getNavigation().moveTo(p,1);}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void targeting(LivingChangeTargetEvent e){
        if(summoned(e.getEntity())&&e.getNewAboutToBeSetTarget()!=null&&!threat(owner(e.getEntity()),e.getNewAboutToBeSetTarget()))e.setNewAboutToBeSetTarget(null);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void damage(LivingIncomingDamageEvent e){
        if(e.getSource().getEntity() instanceof LivingEntity attacker&&summoned(attacker)&&!threat(owner(attacker),e.getEntity()))e.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){if(summoned(e.getEntity()))e.getDrops().clear();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void experience(LivingExperienceDropEvent e){if(summoned(e.getEntity()))e.setDroppedExperience(0);}
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract e){if(summoned(e.getTarget())){e.setCancellationResult(InteractionResult.FAIL);e.setCanceled(true);}}
    @SubscribeEvent public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific e){if(summoned(e.getTarget())){e.setCancellationResult(InteractionResult.FAIL);e.setCanceled(true);}}
    public static void previewReward(ServerPlayer p,net.minecraft.nbt.CompoundTag view){
        if(view.getBoolean("Claimed")||view.getBoolean("Abandoned"))return;
        var state=MilitaryQuests.state(p);String id=view.getString("Id"),reward=null;
        if(id.equals("bandit_threat")&&!state.getBoolean("LoyalCompanionAwarded"))reward="loyal_companion_belt";
        if(id.equals("defend_settlement")&&state.getBoolean("LoyalCompanionAwarded")&&!state.getBoolean("VoivodeAwarded"))reward="voivode_belt";
        if(reward!=null){var list=view.getList("Rewards",10);list.add(new ItemStack(PeacefulAccessories.item(reward)).save(p.registryAccess()));view.put("Rewards",list);}
    }
    public static void questReward(ServerPlayer p,String id){
        var state=MilitaryQuests.state(p);String reward=null;
        if(id.equals("bandit_threat")&&!state.getBoolean("LoyalCompanionAwarded")){state.putBoolean("LoyalCompanionAwarded",true);reward="loyal_companion_belt";}
        if(id.equals("defend_settlement")&&state.getBoolean("LoyalCompanionAwarded")&&!state.getBoolean("VoivodeAwarded")){state.putBoolean("VoivodeAwarded",true);reward="voivode_belt";}
        if(reward!=null){var s=new ItemStack(PeacefulAccessories.item(reward));if(!p.getInventory().add(s))p.drop(s,false);}
    }
    private MilitiaAccessories(){}
}
