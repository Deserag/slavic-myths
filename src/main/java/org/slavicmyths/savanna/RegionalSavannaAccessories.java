package org.slavicmyths.savanna;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.item.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;

/** Savanna speed and glass-cannon ornaments; effects apply only from equipped Curios. */
@EventBusSubscriber(modid="slavicmyths")
public final class RegionalSavannaAccessories {
    public record Spec(String id,String slot,Rarity rarity,double movement,double attackSpeed,double damage,double health,double vulnerability,double sprint){}
    public static final List<Spec> SPECS=List.of(
        new Spec("steppe_amber_ring","ring",Rarity.UNCOMMON,0.1,0.05,0,0,0,0),
        new Spec("steppe_fang_necklace","necklace",Rarity.UNCOMMON,0,0.1,0.12,-2,0,0),
        new Spec("steppe_scout_headband","head",Rarity.UNCOMMON,0.12,0,0,0,0,0),
        new Spec("steppe_ruby_ring","ring",Rarity.RARE,0,0,0.25,0,0.15,0),
        new Spec("steppe_wind_charm","charm",Rarity.RARE,0,0,0,0,0,0.25),
        new Spec("steppe_hunter_belt","belt",Rarity.RARE,0.2,0.1,0,0,0.1,0),
        new Spec("steppe_claw_ring","ring",Rarity.UNCOMMON,0,0.18,0,0,0,0),
        new Spec("steppe_feather_necklace","necklace",Rarity.RARE,0.1,0,0,0,0.12,0.15),
        new Spec("steppe_skull_ring","ring",Rarity.EPIC,0,0,0.35,-4,0.1,0),
        new Spec("steppe_amber_heart","charm",Rarity.EPIC,0,0,0.5,-4,0.2,0),
        new Spec("steppe_warlord_necklace","necklace",Rarity.EPIC,0,0.25,0.25,-4,0,0),
        new Spec("steppe_twin_shard_ring","ring",Rarity.EPIC,0.2,0,0.3,-4,0,0));
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Set<String> SECONDARY=Set.of("rune_echo","rune_execute","reward_reflection","thorns","on_fire","cut","rare_bleeding","wolf_cut","poison","desert_poison","winter_frostbite","desert_infected_wound","desert_sun_burn","desert_sand_vortex");
    public record Stats(double movement,double attackSpeed,double damage,double health,double vulnerability){}
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity p,String id){return p!=null&&p.isAlive()&&!p.isSpectator()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}
    public static Stats stats(LivingEntity p){
        double movement=0,attack=0,damage=0,health=0,vulnerability=0;
        for(var spec:SPECS)if(wears(p,spec.id())){
            movement+=spec.movement()+(p.isSprinting()?spec.sprint():0);
            attack+=spec.attackSpeed();damage+=spec.damage();health+=spec.health();vulnerability+=spec.vulnerability();
        }
        // Identical rings are counted once. Regional bonuses are additive and bounded.
        return new Stats(Math.min(.60,movement),Math.min(.50,attack),Math.min(.80,damage),Math.max(-10,health),Math.min(.50,vulnerability));
    }
    private static void mod(LivingEntity p,Holder<Attribute> attr,String name,double amount,AttributeModifier.Operation operation){
        var a=p.getAttribute(attr);if(a==null)return;
        var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","savanna_"+name);var old=a.getModifier(id);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(id);
        if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,operation));
    }
    public static void refresh(ServerPlayer p){
        var s=stats(p);var mul=AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        mod(p,Attributes.MOVEMENT_SPEED,"movement",s.movement(),mul);
        mod(p,Attributes.ATTACK_SPEED,"attack_speed",s.attackSpeed(),mul);
        // Keep at least one heart after other additive health penalties.
        var health=p.getAttribute(Attributes.MAX_HEALTH);
        if(health!=null){
            var old=health.getModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","savanna_health"));
            double without=health.getValue()-(old==null?0:old.amount());
            mod(p,Attributes.MAX_HEALTH,"health",Math.min(0,Math.max(s.health(),2-without)),AttributeModifier.Operation.ADD_VALUE);
        }
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p)refresh(p);}
    public static boolean direct(DamageSource s,ServerPlayer p){
        if(s.getEntity()!=p||s.getDirectEntity()==null||s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        String id=s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId());
        return !SECONDARY.contains(id)&&(s.getDirectEntity()==p||s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile);
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent e){
        var t=e.getEntity();var source=e.getSource();
        if(t.level().isClientSide||e.getAmount()<=0||source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        double n=e.getAmount();
        if(source.getEntity() instanceof ServerPlayer p&&p.isAlive()&&!p.isSpectator()&&p!=t&&direct(source,p)&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t))n*=1+stats(p).damage();
        if(t instanceof ServerPlayer p)n*=1+stats(p).vulnerability();
        e.setAmount((float)n);
    }
    private RegionalSavannaAccessories(){}
}
