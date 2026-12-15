package org.slavicmyths.content.runes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.slavicmyths.combat.CreatureProperties;
import org.slavicmyths.progression.AdvancementMilestones;

@EventBusSubscriber(modid="slavicmyths")
public final class SoulRewards {
    private static final String PAID="slavicmyths:soul_reward_paid";
    public static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
    public static ItemStack soul(int tier,int count){return new ItemStack(item(SoulRules.soul(tier)),count);}
    public static ItemStack fragment(int tier,int count){return new ItemStack(item(SoulRules.fragment(tier)),count);}
    private static boolean enabled(LivingEntity e){return !e.level().isClientSide&&e.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);}
    private static boolean eligible(ServerPlayer p,LivingEntity e){return p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof FakePlayer)&&p.level()==e.level();}
    private static ServerPlayer winner(LivingEntity e,DamageSource source){
        if(!AdvancementMilestones.combatDeath(source))return null;
        return source.getEntity() instanceof ServerPlayer direct?direct:e.getKillCredit() instanceof ServerPlayer credited?credited:null;
    }
    private static boolean excluded(LivingEntity e){
        var traits=CreatureProperties.traits(e);var n=e.getPersistentData();
        return SoulRules.ambientNoReward(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath())
            ||(e instanceof org.slavicmyths.entity.boss.nether.navya.NavyaMob navya&&navya.summoned())
            ||(e instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit&&spirit.morClone())
            ||traits.contains(CreatureProperties.Trait.SUMMONED)||traits.contains(CreatureProperties.Trait.PROJECTION)
            ||n.getBoolean("RuneSummoned")||n.getBoolean("SlavicViySummoned")||n.hasUUID("MotherDragonSummon")||n.hasUUID("MotherDragonOwner")
            ||(e instanceof net.minecraft.world.entity.TamableAnimal a&&a.isTame());
    }
    private static void add(LivingDropsEvent event,ItemStack stack){var e=event.getEntity();var drop=new ItemEntity(e.level(),e.getX(),e.getY()+.5,e.getZ(),stack);drop.setDefaultPickUpDelay();event.getDrops().add(drop);}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void drops(LivingDropsEvent event){
        var e=event.getEntity();var id=BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if(!id.getNamespace().equals("slavicmyths")||SoulRules.nativeReward(id.getPath()))return;
        String rewardId=e instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit
            ?SoulRules.rewardId(id.getPath(),spirit.mor.kind(),spirit.morState()==2):id.getPath();
        int boss=SoulRules.bossTier(rewardId),mob=SoulRules.creatureTier(rewardId);
        if(boss==0&&mob==0||event.isCanceled()||!enabled(e)||e.getPersistentData().getBoolean(PAID))return;
        event.getDrops().removeIf(d->{var k=BuiltInRegistries.ITEM.getKey(d.getItem().getItem());return k.getNamespace().equals("slavicmyths")&&SoulRules.isSoul(k.getPath());});
        if(e.getPersistentData().getBoolean(PAID)||excluded(e)||!eligible(winner(e,event.getSource()),e))return;
        if(e instanceof org.slavicmyths.entity.boss.end.koschei.Koschei k&&!k.rewardEligible())return;
        e.getPersistentData().putBoolean(PAID,true);
        var random=e.getRandom();
        if(boss>0){boolean fin=SoulRules.finalBoss(rewardId);add(event,soul(boss,fin?2+random.nextInt(2):1));add(event,fragment(boss,fin?8+random.nextInt(5):boss==1?2+random.nextInt(3):4+random.nextInt(3)));return;}
        int chance=SoulRules.fragmentChance(rewardId,mob);
        if(random.nextInt(100)<chance)add(event,fragment(mob,mob==5?1+random.nextInt(3):mob==3?2+random.nextInt(2):mob>=2?1+random.nextInt(2):1));
        if(random.nextInt(100)<SoulRules.soulChance(mob))add(event,soul(mob,1));
    }
    public static void nativeVictory(LivingEntity boss,ServerPlayer p,int tier,boolean fin){
        if(!enabled(boss)||!eligible(p,boss)||excluded(boss)||boss.getPersistentData().getBoolean(PAID))return;
        boss.getPersistentData().putBoolean(PAID,true);
        give(p,soul(tier,fin?2:1));give(p,fragment(tier,fin?8:4));
    }
    public static void nativeDeath(LivingEntity boss,DamageSource source,int tier,boolean fin){nativeVictory(boss,winner(boss,source),tier,fin);}
    public static void give(ServerPlayer p,ItemStack stack){p.getInventory().add(stack);if(!stack.isEmpty())p.drop(stack,false);}
    private SoulRewards(){}
}
