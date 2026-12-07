package org.slavicmyths.entity.boss.serpent.poloz.persistence;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import org.slavicmyths.poloz.PolozEvent;

/** Stable world-event schema; native SavedData identity and lifecycle stay in PolozEvent. */
public final class PolozEventPersistence {
 private PolozEventPersistence(){}
 @FunctionalInterface public interface YawReader {float get();}
 @FunctionalInterface public interface YawWriter {void set(float value);}
 public static CompoundTag write(CompoundTag n,PolozEvent d,YawReader yaw){var refundTags=new CompoundTag();d.hornRefunds.forEach((id,used)->refundTags.putBoolean(id.toString(),used));n.put("HornRefunds",refundTags);var participantTags=new ListTag();for(UUID id:d.participants)participantTags.add(StringTag.valueOf(id.toString()));n.put("Participants",participantTags);n.putString("State",d.state.name());if(d.event!=null)n.putUUID("Event",d.event);if(d.boss!=null)n.putUUID("Boss",d.boss);if(d.owner!=null)n.putUUID("Owner",d.owner);if(d.token!=null)n.putUUID("Token",d.token);n.putLong("Ritual",d.ritual.asLong());n.putLong("Spawn",d.spawn.asLong());n.putInt("Elapsed",d.elapsed);n.putLong("Cooldown",d.cooldownUntil);n.putInt("Cost",d.cost);n.putBoolean("PreviousHorn",d.previousHorn);n.putBoolean("RefundPending",d.refundPending);n.putFloat("Yaw",yaw.get());n.putInt("EmptyTicks",d.emptyTicks);return n;}
 public static void read(CompoundTag n,PolozEvent d,YawWriter yaw){var refundTags=n.getCompound("HornRefunds");for(String id:refundTags.getAllKeys())try{d.hornRefunds.put(UUID.fromString(id),refundTags.getBoolean(id));}catch(IllegalArgumentException ignored){}for(var participant:n.getList("Participants",Tag.TAG_STRING))try{d.participants.add(UUID.fromString(participant.getAsString()));}catch(IllegalArgumentException ignored){}try{d.state=PolozEvent.State.valueOf(n.getString("State"));}catch(IllegalArgumentException ignored){}d.event=n.hasUUID("Event")?n.getUUID("Event"):null;d.boss=n.hasUUID("Boss")?n.getUUID("Boss"):null;d.owner=n.hasUUID("Owner")?n.getUUID("Owner"):null;d.token=n.hasUUID("Token")?n.getUUID("Token"):null;d.ritual=BlockPos.of(n.getLong("Ritual"));d.spawn=BlockPos.of(n.getLong("Spawn"));d.elapsed=Math.max(0,n.getInt("Elapsed"));d.cooldownUntil=n.getLong("Cooldown");d.cost=Math.clamp(n.getInt("Cost"),0,4);d.previousHorn=n.getBoolean("PreviousHorn");d.refundPending=n.getBoolean("RefundPending");yaw.set(n.getFloat("Yaw"));d.emptyTicks=Math.clamp(n.getInt("EmptyTicks"),0,6000);}
}
