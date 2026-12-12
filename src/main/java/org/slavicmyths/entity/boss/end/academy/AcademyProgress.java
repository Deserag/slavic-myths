package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Six site-scoped victory flags, not items. No final encounter is opened until all six exist. */
public final class AcademyProgress extends SavedData {
    public enum Seal { MAGISTER,MENTOR,LIBRARIAN,DREAM_EATER,ALCHEMIST,VOID_ARCHITECT }
    private final CompoundTag sites=new CompoundTag();
    public static AcademyProgress get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(AcademyProgress::new,(tag,lookup)->load(tag),null),"slavicmyths_academy_progress");}
    public boolean has(UUID site,Seal seal){return (mask(site)&(1<<seal.ordinal()))!=0;}
    public int count(UUID site){return Integer.bitCount(mask(site));}
    public boolean complete(UUID site){return mask(site)==63;}
    private int mask(UUID site){return sites.getInt(site.toString())&63;}
    public boolean record(UUID site,Seal seal){
        int old=mask(site),next=old|1<<seal.ordinal();if(old==next)return false;
        sites.putInt(site.toString(),next);setDirty();return true;
    }
    public static AcademyProgress load(CompoundTag tag){var d=new AcademyProgress();var saved=tag.getCompound("Seals");for(String key:saved.getAllKeys())try{UUID.fromString(key);d.sites.putInt(key,saved.getInt(key)&63);}catch(IllegalArgumentException ignored){}return d;}
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){tag.put("Seals",sites.copy());return tag;}
}
