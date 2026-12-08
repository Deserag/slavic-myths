package org.slavicmyths.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.combat.CombatTargeting.Context;
import org.slavicmyths.entity.ai.EntityCombatOwnership;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import static org.slavicmyths.combat.CombatTargeting.PROTECTED;

/** Physical, protected-target and native PvP admission; intent is evaluated separately. */
final class CombatAdmissionPolicy {
    private CombatAdmissionPolicy() {}

    static boolean physical(LivingEntity owner,LivingEntity target,Context context){
        if(owner==null||target==null||owner==target||owner.level()!=target.level()
                ||owner.isSpectator()||!owner.isAlive()||!target.isAlive()||target.isRemoved()
                ||target.isSpectator()||CreatureSafety.protectedPlayer(target)||target.isInvulnerable()
                ||target instanceof net.minecraft.world.entity.decoration.ArmorStand)return false;
        // Keep protected-target semantics for selection/skills, while native hit delegates retain their own hurt contract.
        boolean nativePopulationHunt=context==Context.NATIVE_HUNT
                &&owner instanceof net.minecraft.world.entity.monster.Monster
                &&target instanceof net.minecraft.world.entity.npc.AbstractVillager;
        if(target.getType().is(PROTECTED)&&context!=Context.NATIVE_DAMAGE&&!nativePopulationHunt)return false;
        if(target instanceof Player other){
            var responsible=EntityCombatOwnership.playerOwner(owner);
            if(responsible!=null&&owner.level() instanceof net.minecraft.server.level.ServerLevel w){
                var player=w.getServer().getPlayerList().getPlayer(responsible);
                if(!w.getServer().isPvpAllowed()||player==null||!player.isAlive()||player.isSpectator()||!player.canHarmPlayer(other))return false;
            }
        }
        if(owner instanceof Player player){
            if(target instanceof Player other&&(!player.canHarmPlayer(other)
                    ||player.getServer()!=null&&!player.getServer().isPvpAllowed()))return false;
            if(target instanceof LandSpiritEntity spirit&&spirit.permits(player))return false;
        }
        return true;
    }
}
