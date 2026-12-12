package org.slavicmyths.entity.boss.end.academy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
@EventBusSubscriber(modid="slavicmyths")
public final class MentorDamageHooks {
    @SubscribeEvent public static void pierce(LivingDamageEvent.Pre e){
        if(e.getNewDamage()>0&&e.getSource().getEntity() instanceof Mentor b&&b.piercing()){
            float blocked=e.getContainer().getReduction(DamageContainer.Reduction.ARMOR);
            e.setNewDamage(e.getNewDamage()+Math.max(0,blocked)*.25F);
        }
    }
}
