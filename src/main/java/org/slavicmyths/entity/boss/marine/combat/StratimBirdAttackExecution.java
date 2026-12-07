package org.slavicmyths.entity.boss.marine.combat;

import java.util.function.BiConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.marine.rules.StratimBirdRules.*;

/** Native flight attack timeline. Entity owns action clock, hit journal and world callbacks. */
public final class StratimBirdAttackExecution {
    private StratimBirdAttackExecution() {}

    @FunctionalInterface
    public interface Hit {
        void apply(double radius, float damage, double push, int limit);
    }

    public static void execute(int state,int elapsed,IntSupplier age,Supplier<Vec3> target,
            BiConsumer<Vec3,Double> fly,Hit hit,Runnable stormParticles,Runnable clearDamage) {
        switch(state){
            case BEAK -> {if(elapsed==11)hit.apply(5,22,.65,1);}
            case TALONS -> {if(elapsed>=13&&elapsed<=17)hit.apply(6,25,1,2);}
            case DIVE -> {
                if(target!=null && elapsed<29)fly.accept(target.get().add(0,1,0),1.25);
                if(elapsed>=20&&elapsed<=32)hit.apply(5,33,1.35,2);
            }
            case GUST -> {
                if(elapsed==15)hit.apply(13,17,1.6,24);
                if(elapsed>8&&elapsed<25&&age.getAsInt()%3==0)stormParticles.run();
            }
            case STORM -> {
                if(elapsed%4==0)stormParticles.run();
                if(elapsed==25||elapsed==45||elapsed==65)hit.apply(17,12,.6,30);
                if(elapsed==35||elapsed==55)clearDamage.run();
            }
            default -> {}
        }
    }
}
