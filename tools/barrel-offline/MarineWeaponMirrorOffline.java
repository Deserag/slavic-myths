package org.slavicmyths.marine;
import org.slavicmyths.content.weapons.marine.MarineWeaponState;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
public final class MarineWeaponMirrorOffline {
    public static void main(String[] args) {
        var random = new Random(20261205L);
        String[] actions = {"slam","anchor","wave","vortex","bubble","staffShot","perfectBlock"};
        int checks=0;
        for(int i=0;i<10000;i++) {
            var source=new CompoundTag();var target=new CompoundTag();
            target.putString("unrelated", "keep");
            for(String action:actions) {
                String key="MarineWeapon_"+action;
                if(random.nextBoolean())source.putLong(key,random.nextInt(50));
                switch(random.nextInt(4)) {
                    case 0 -> target.putLong(key,source.getLong(key));
                    case 1 -> target.putInt(key,source.getInt(key));
                    case 2 -> target.putString(key,"legacy");
                    default -> {}
                }
                if(!MarineWeaponState.cooldownKey(action).equals(key))throw new AssertionError("key");
            }
            source.putInt("MarineHarpoonHits",random.nextInt(4));
            source.putLong("MarineHarpoonReady",random.nextInt(20));
            var before=source.copy();var expected=target.copy();
            for(String action:actions)expected.putLong("MarineWeapon_"+action,source.getLong("MarineWeapon_"+action));
            expected.putInt("MarineHarpoonHits",source.getInt("MarineHarpoonHits"));
            expected.putLong("MarineHarpoonReady",source.getLong("MarineHarpoonReady"));
            boolean dirty=!expected.equals(target);
            if(MarineWeaponState.mirror(source,target)!=dirty)throw new AssertionError("dirty");checks++;
            if(!expected.equals(target))throw new AssertionError("legacy output");checks++;
            if(!source.equals(before))throw new AssertionError("source mutated");checks++;
            if(MarineWeaponState.mirror(source,target))throw new AssertionError("not idempotent");checks++;
        }
        System.out.println("Marine weapon mirror PASS: "+checks+" differential assertions");
    }
}
