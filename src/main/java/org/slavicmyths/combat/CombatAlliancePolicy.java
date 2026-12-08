package org.slavicmyths.combat;

import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.entity.ai.EntityCombatOwnership;

/** Native dungeon alliance, UUID affiliation and scoreboard team resolution. */
final class CombatAlliancePolicy {
    private CombatAlliancePolicy() {}

    private static java.util.UUID playerOwner(LivingEntity e){return EntityCombatOwnership.playerOwner(e);}
    private static net.minecraft.world.scores.Team effectiveTeam(LivingEntity e){
        var own=e.getTeam();if(own!=null)return own;var owner=playerOwner(e);
        if(owner==null||!(e.level() instanceof net.minecraft.server.level.ServerLevel w))return null;
        var player=w.getServer().getPlayerList().getPlayer(owner);if(player!=null)return player.getTeam();
        // UUID cache lookup is local; never request profiles over the network or invent another faction ledger.
        var cache=w.getServer().getProfileCache();if(cache==null)return null;
        return cache.get(owner).map(p->w.getScoreboard().getPlayersTeam(p.getName())).orElse(null);
    }
    static boolean allied(LivingEntity a,LivingEntity b){
        if(org.slavicmyths.dungeon.DungeonGuardians.allied(a,b))return true;
        var x=EntityCombatOwnership.affiliation(a);var y=EntityCombatOwnership.affiliation(b);var at=effectiveTeam(a);var bt=effectiveTeam(b);
        return a.isAlliedTo(b)||b.isAlliedTo(a)||at!=null&&at.isAlliedTo(bt)
                ||x!=null&&(x.equals(b.getUUID())||x.equals(y))||y!=null&&y.equals(a.getUUID());
    }
}
