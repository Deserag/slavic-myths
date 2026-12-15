package org.slavicmyths.entity.boss.marine.abyss;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;

/** One bar and one accumulation ledger per participant, never a shared global value. */
final class DepthPressure {
    private static final class State {
        final ServerBossEvent bar=new ServerBossEvent(Component.empty(),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
        int pressure;long lastHit;
    }
    private final Map<UUID,State> states=new HashMap<>();
    private final AbyssLord boss;
    DepthPressure(AbyssLord boss){this.boss=boss;}
    private State attach(ServerPlayer p){
        return states.computeIfAbsent(p.getUUID(),id->{boss.showHealth(p);var s=new State();s.bar.setProgress(0);s.bar.setName(label(0));s.bar.addPlayer(p);return s;});
    }
    private static Component label(int n){return Component.translatable("boss.slavicmyths.abyss_pressure",n);}
    void add(Player p,int amount){
        if(!(p instanceof ServerPlayer player)||!boss.eligible(p))return;
        var s=attach(player);
        if(org.slavicmyths.content.accessories.marine.SeaLordCrownEffects.wears(player)){s.pressure=0;update(s);return;}
        if(amount>0&&org.slavicmyths.marine.rewards.MarineBossRewards.wears(player,"depth_pressure_ward"))amount=Math.max(1,Math.round(amount*.60F));
        s.pressure=Math.min(100,s.pressure+amount);s.lastHit=boss.level().getGameTime();
        update(s);
    }
    private void update(State s){s.bar.setProgress(s.pressure/100F);s.bar.setName(label(s.pressure));}
    void tick(ServerLevel w){
        long now=w.getGameTime();
        for(var p:w.players())if(boss.insideArena(p))attach(p);
        var iterator=states.entrySet().iterator();
        while(iterator.hasNext()){
            var e=iterator.next();var p=w.getServer().getPlayerList().getPlayer(e.getKey());var s=e.getValue();
            if(p==null||!boss.insideArena(p)){s.bar.removeAllPlayers();iterator.remove();continue;}
            if(p.isCreative()||org.slavicmyths.content.accessories.marine.SeaLordCrownEffects.wears(p)){s.pressure=0;update(s);continue;}
            if(now%20!=0)continue;
            if(now-s.lastHit>=80)s.pressure=Math.max(0,s.pressure-5);
            int n=s.pressure;
            if(n>=20)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,25,n>=100?3:n>=40?1:0,false,false),boss);
            if(n>=60)p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,25,0,false,false),boss);
            if(n>=80&&now%40==0)p.hurt(boss.damageSources().mobAttack(boss),n>=100?4:2);
            update(s);
        }
    }
    float damageMultiplier(Player p){if(org.slavicmyths.content.accessories.marine.SeaLordCrownEffects.wears(p))return 1F;var s=states.get(p.getUUID());return s!=null&&s.pressure>=60?1.15F:1F;}
    void detach(ServerPlayer p){var s=states.remove(p.getUUID());if(s!=null)s.bar.removeAllPlayers();}
    void clear(){for(var s:states.values())s.bar.removeAllPlayers();states.clear();}
}
