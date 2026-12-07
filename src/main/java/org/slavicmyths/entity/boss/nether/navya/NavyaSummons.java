package org.slavicmyths.entity.boss.nether.navya;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.slavicmyths.navya.NavyaContent;
import org.slavicmyths.navya.NavyaContent.Kind;

/** Native summoner link and two reserved helper slots. Unloaded helpers retain reservations. */
final class NavyaSummons {
    private final NavyaMob owner;
    private UUID summoner;
    private final Set<UUID> helpers=new HashSet<>();
    NavyaSummons(NavyaMob owner){this.owner=owner;}
    boolean summoned(){return summoner!=null;}
    int size(){return helpers.size();}
    void tick(){
        if(summoner!=null && owner.tickCount%100==0 && owner.level() instanceof ServerLevel server) {
            Entity parent=server.getEntity(summoner);
            // No owner chunk loads; an unloaded/dead summoner cannot sustain a loot farm.
            if(!(parent instanceof NavyaMob mob) || !mob.isAlive())owner.discard();
        }

    }
    void onDeath(){
        if(summoner!=null && owner.level() instanceof ServerLevel server && server.getEntity(summoner) instanceof NavyaMob parent)parent.summonState().helpers.remove(owner.getUUID());
    }
    void write(CompoundTag tag){
        if(summoner!=null)tag.putUUID("NavyaSummoner",summoner);
        var saved=new net.minecraft.nbt.ListTag();for(UUID helper:helpers)saved.add(net.minecraft.nbt.NbtUtils.createUUID(helper));tag.put("NavyaHelpers",saved);
    }
    void read(CompoundTag tag){
        summoner=tag.hasUUID("NavyaSummoner")?tag.getUUID("NavyaSummoner"):null;
        helpers.clear();for(var n:tag.getList("NavyaHelpers",11))if(helpers.size()<2)helpers.add(net.minecraft.nbt.NbtUtils.loadUUID(n));
    }
    void summon(ServerLevel server) {
        // Count only living marked helpers in loaded local space. Unloaded helpers
        // remain in the persisted UUID set and keep their reservation.
        helpers.removeIf(id->{Entity e=server.getEntity(id);return e!=null && !e.isAlive();});
        if(helpers.size()>=2)return;
        for(int i=helpers.size();i<2;i++) {
            var pos=owner.blockPosition().offset(i==0?-4:4,0,0);
            if(!server.hasChunkAt(pos) || !server.getWorldBorder().isWithinBounds(pos))continue;
            var helper=NavyaContent.MOBS.get(Kind.ROOTLING).get().create(server);
            if(helper==null)continue;helper.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
            if(!server.noCollision(helper) || !server.getBlockState(pos.below()).isFaceSturdy(server,pos.below(),Direction.UP))continue;
            helper.summonState().summoner=owner.getUUID();helper.setTarget(owner.getTarget());helper.setPersistenceRequired();
            if(server.addFreshEntity(helper))helpers.add(helper.getUUID());
        }
    }
}
