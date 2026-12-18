package org.slavicmyths.content.weapons.end;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.rewards.BossWeaponRewardRules;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.slavicmyths.entity.boss.end.koschei.Koschei;
import org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian;
import org.slavicmyths.entity.boss.end.sirin.Sirin;
import org.slavicmyths.entity.boss.end.stargazer.Stargazer;
import org.slavicmyths.entity.boss.end.whale.GreatSkyWhale;
import org.slavicmyths.entity.boss.end.chernorizets.Chernorizets;
import org.slavicmyths.entity.boss.end.dragonmother.MotherDragon;

@EventBusSubscriber(modid="slavicmyths")
public final class EndWeaponLoot {
    private record Reward(EndWeaponSpec weapon,String material,int chance){}
    private static boolean eligible(ServerPlayer p,LivingEntity boss){return p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof FakePlayer)&&p.level()==boss.level();}
    private static CompoundTag ledger(ServerPlayer player) {
        var data=player.getPersistentData();
        if(!data.contains(Player.PERSISTED_NBT_TAG,10))data.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var persisted=data.getCompound(Player.PERSISTED_NBT_TAG);
        if(!persisted.contains("EndWeaponFirstVictories",10))persisted.put("EndWeaponFirstVictories",new CompoundTag());
        return persisted.getCompound("EndWeaponFirstVictories");
    }
    @SubscribeEvent public static void drop(LivingDropsEvent event){
        var boss=event.getEntity();if(boss.level().isClientSide||boss.isAlive()||!boss.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var player=event.getSource().getEntity() instanceof ServerPlayer direct?direct:boss.getKillCredit() instanceof ServerPlayer credited?credited:null;
        if(!eligible(player,boss))return;
        if(boss instanceof Koschei k&&!k.rewardEligible())return;
        Reward reward=boss instanceof Koschei?new Reward(EndWeaponSpec.KLADENETS,null,100):
            boss instanceof LighthouseGuardian?new Reward(EndWeaponSpec.LANTERN,"end_watcher_prism",35):
            boss instanceof Sirin?new Reward(EndWeaponSpec.GRIMOIRE,"end_dream_page",35):
            boss instanceof GreatSkyWhale?new Reward(EndWeaponSpec.ORGAN,"end_whale_resonance",30):
            boss instanceof Stargazer?new Reward(EndWeaponSpec.ASTROLABE,"end_star_core",35):
            boss instanceof Chernorizets?new Reward(EndWeaponSpec.CHAIN,"end_oblivion_seal",30):null;
        if(reward==null)return;
        String rune=boss instanceof Koschei?"stolen_soul_v":boss instanceof LighthouseGuardian?"eternal_light_v":boss instanceof GreatSkyWhale?"sky_resonance_v":boss instanceof Sirin?"eternal_sleep_v":boss instanceof Stargazer?"constellations_v":boss instanceof Chernorizets?"oblivion_v":null;
        int chance=boss instanceof Koschei?org.slavicmyths.content.runes.end.EndRuneRules.SOUL_DROP:boss instanceof LighthouseGuardian?org.slavicmyths.content.runes.end.EndRuneRules.LIGHT_DROP:boss instanceof Sirin?org.slavicmyths.content.runes.end.EndRuneRules.SLEEP_DROP:boss instanceof Stargazer?org.slavicmyths.content.runes.end.EndRuneRules.STAR_DROP:boss instanceof Chernorizets?org.slavicmyths.content.runes.end.EndRuneRules.OBLIVION_DROP:org.slavicmyths.content.runes.end.EndRuneRules.RESONANCE_DROP;
        if(rune!=null&&boss.getRandom().nextInt(100)<chance)add(event,new ItemStack(org.slavicmyths.content.runes.end.EndRunes.item(rune)));
        if(reward.material!=null)add(event,new ItemStack(EndWeapons.material(reward.material),2));
        var state=ledger(player);
        if(BossWeaponRewardRules.drops(state.getBoolean(reward.weapon.id),reward.chance,boss.getRandom().nextInt(100))){
            add(event,new ItemStack(EndWeapons.item(reward.weapon)));
            state.putBoolean(reward.weapon.id,true);
        }
    }
    private static void add(LivingDropsEvent event,ItemStack stack){
        var b=event.getEntity();var drop=new ItemEntity(b.level(),b.getX(),b.getY()+.8,b.getZ(),stack);drop.setDefaultPickUpDelay();event.getDrops().add(drop);
    }
    public static void motherVictory(MotherDragon boss,ServerPlayer p){
        if(!eligible(p,boss)||!boss.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        org.slavicmyths.content.runes.SoulRewards.nativeVictory(boss,p,5,true);
        give(p,new ItemStack(EndWeapons.material("end_dragon_bone"),4));
        var state=ledger(p);
        if(BossWeaponRewardRules.drops(state.getBoolean(EndWeaponSpec.BONE.id),40,boss.getRandom().nextInt(100))){
            give(p,new ItemStack(EndWeapons.item(EndWeaponSpec.BONE)));
            state.putBoolean(EndWeaponSpec.BONE.id,true);
        }
        if(boss.getRandom().nextInt(100)<org.slavicmyths.content.runes.end.EndRuneRules.DRAGON_DROP)give(p,new ItemStack(org.slavicmyths.content.runes.end.EndRunes.item("dragon_heritage_v")));
    }
    private static void give(ServerPlayer p,ItemStack stack){if(!p.addItem(stack))p.drop(stack,false);}
    private EndWeaponLoot(){}
}
