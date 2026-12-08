package org.slavicmyths.sivka;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.sivka.SivkaBonds.Bond;

/** Native bond snapshot schema; whistle item token and entity lifecycle remain with their owners. */
final class SivkaBondPersistence {
    private SivkaBondPersistence() {}

    static CompoundTag save(Bond b) {var n=new CompoundTag();n.putUUID("Owner",b.owner);n.putUUID("Bond",b.id);if(b.entity!=null)n.putUUID("Entity",b.entity);n.putInt("Stage",b.stage);n.putLong("Play",b.play);n.putLong("Expiry",b.expiry);n.putLong("Token",b.token);n.putLong("Generation",b.generation);n.putLong("Feed",b.lastFeed);n.putLong("Call",b.lastCall);n.putLong("Recovery",b.recovery);n.putBoolean("Expired",b.expired);n.putString("Dimension",b.dimension);n.putLong("Last",b.last.asLong());n.putFloat("Health",b.health);return n;}

    static Bond load(CompoundTag n){var b=new Bond(n.getUUID("Owner"));b.id=n.getUUID("Bond");b.entity=n.hasUUID("Entity")?n.getUUID("Entity"):null;b.stage=Math.clamp(n.getInt("Stage"),0,7);b.play=Math.max(0,n.getLong("Play"));b.expiry=n.getLong("Expiry");b.token=n.getLong("Token");b.generation=n.getLong("Generation");b.lastFeed=n.getLong("Feed");b.lastCall=n.getLong("Call");b.recovery=n.getLong("Recovery");b.expired=n.getBoolean("Expired");b.dimension=n.getString("Dimension");b.last=BlockPos.of(n.getLong("Last"));b.health=Math.clamp(n.getFloat("Health"),1,80);return b;}
}
