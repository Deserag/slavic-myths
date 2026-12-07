package org.slavicmyths.poloz;

import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.entity.registry.PolozEntityRegistry;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
public final class PolozRegistration {
 @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){PolozEntityRegistry.attributes(e,PolozContent.BOSS);}
}
