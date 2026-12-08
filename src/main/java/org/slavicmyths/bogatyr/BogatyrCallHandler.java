package org.slavicmyths.bogatyr;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity;

/** Native summon cooldown and grabbed-player struggle admission. */
final class BogatyrCallHandler {
    private BogatyrCallHandler() {}

    static void handle(Player sender, BogatyrNetwork.Call payload) {
        if(!(sender instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator())return;if(payload.action()==0){long now=p.level().getGameTime();var n=p.getPersistentData();if(n.getLong("BogatyrCallLast")+20>now)return;n.putLong("BogatyrCallLast",now);BogatyrLedger.call(p);}else if(payload.action()==2){long now=p.level().getGameTime();var n=p.getPersistentData();if(n.getLong("BogatyrCallLast")+20>now)return;n.putLong("BogatyrCallLast",now);org.slavicmyths.marinka.WitchYard.call(p);}else if(payload.action()==1){for(var b:p.level().getEntitiesOfClass(IdolishcheEntity.class,p.getBoundingBox().inflate(12),b->b.grabbed(p)))b.struggle(p);}
    }
}
