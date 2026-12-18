package org.slavicmyths.verify;
import org.slavicmyths.content.accessories.FolkAccessoryItem;

import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.item.*;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.*;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class Accessories278GameTests {
    private static final class Connection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        Connection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class Listener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        Listener(ServerPlayer p){super(p.getServer(),new Connection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener listener){}
    }
    public static ServerPlayer player(GameTestHelper t){
        var p=new ServerPlayer(t.getLevel().getServer(),t.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"CharmProbe"),ClientInformation.createDefault());
        p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.moveTo(t.absoluteVec(new Vec3(3,20,3)));p.setNoGravity(true);
        for(int i=0;i<61;i++)p.tick();return p;
    }
    private static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
    private static void equip(ServerPlayer p,String slot,int index,ItemStack s){CuriosApi.getCuriosInventory(p).orElseThrow().setEquippedCurio(slot,index,s);p.tick();p.doTick();}
    private static float damage(ServerPlayer p,net.minecraft.world.damagesource.DamageSource source){p.setHealth(20);p.invulnerableTime=0;p.hurt(source,10);return 20-p.getHealth();}
    private static void near(GameTestHelper t,double actual,double expected,String label){t.assertTrue(Math.abs(actual-expected)<.002,label+" actual="+actual+" expected="+expected);}
    private static void legacyTalent(ServerPlayer p){var d=org.slavicmyths.rpg.PathData.data(p);d.remove("Class2");var skills=new net.minecraft.nbt.CompoundTag();skills.putInt("charm_power",1);d.put("Skills",skills);}

    @GameTest(template="empty") public static void cookRequiresActualExtraction(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("cook_charm")));
        p.getRandom().setSeed(555);
        var contents=new net.minecraft.world.SimpleContainer(3);
        contents.setItem(2,new ItemStack(Items.COOKED_BEEF,64));
        var slot=new net.minecraft.world.inventory.FurnaceResultSlot(p,contents,2,0,0);
        slot.onTake(p,contents.getItem(2).copy());
        t.assertTrue(p.getInventory().countItem(Items.COOKED_BEEF)==0,"no portions extracted: no bonus");
        p.getRandom().setSeed(555);
        var rng=net.minecraft.util.RandomSource.create(555);int expected=0;
        for(int i=0;i<64;i++)if(rng.nextFloat()<.15F)expected++;
        var taken=slot.remove(64);slot.onTake(p,taken);
        t.assertTrue(expected>0&&p.getInventory().countItem(Items.COOKED_BEEF)==expected,"one roll per extracted portion");
        slot.onTake(p,taken);
        t.assertTrue(p.getInventory().countItem(Items.COOKED_BEEF)==expected,"no repeated reward");
        t.succeed();
    }
    @GameTest(template="empty") public static void catalogNativeSlotsAndAttributeCleanup(GameTestHelper t){
        var slots=List.of("ring","necklace","charm","belt","head");int tested=0;
        for(var item:org.slavicmyths.registry.ModItemGroup.items(10)){
            String id=BuiltInRegistries.ITEM.getKey(item).getPath();var p=player(t);var stack=new ItemStack(item);var valid=new ArrayList<String>();
            for(String slot:slots)if(CuriosApi.isStackValid(new SlotContext(slot,p,0,false,true),stack))valid.add(slot);
            t.assertTrue(valid.size()<=1,"catalog item cannot enter multiple native slot types "+id+" "+valid);
            var baseline=new HashMap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>,Double>();for(var attribute:p.getAttributes().getSyncableAttributes())baseline.put(attribute.getAttribute(),attribute.getValue());
            if(valid.isEmpty()){var entry=org.slavicmyths.registry.CreativeCatalog.entry(id);t.assertTrue(entry!=null&&entry.group().contains("use"),"wearable catalog item has native Curios slot "+id);p.getInventory().setItem(9,stack);}
            else{String slot=valid.getFirst();int expected=org.slavicmyths.registry.AccessoryPresentation.slotOrder(id);if(expected<5)t.assertTrue(slot.equals(slots.get(expected)),"native slot agrees with declared catalog type "+id);equip(p,slot,0,stack);t.assertTrue(CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler(slot).orElseThrow().getStacks().getStackInSlot(0).is(item),"native equipped item "+id);equip(p,slot,0,ItemStack.EMPTY);}
            for(int tick=0;tick<40;tick++){p.tick();p.doTick();}
            for(var attribute:p.getAttributes().getSyncableAttributes())near(t,attribute.getValue(),baseline.getOrDefault(attribute.getAttribute(),attribute.getBaseValue()),"no residual native attribute after unequip "+id+" "+attribute.getAttribute());tested++;
        }
        t.assertTrue(tested>=193,"all current catalog accessories checked");System.out.println("ACCESSORY_NATIVE_CATALOG_COUNT="+tested);t.succeed();
    }
    @GameTest(template="empty") public static void legacyActualBathSparkAndFallConditions(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("bath_ward")));p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200));near(t,p.getEffect(net.minecraft.world.effect.MobEffects.POISON).getDuration(),160,"native ordinary poison shortened twenty percent");p.removeEffect(net.minecraft.world.effect.MobEffects.POISON);p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,200));near(t,p.getEffect(net.minecraft.world.effect.MobEffects.WEAKNESS).getDuration(),200,"bath cooldown prevents repeated shortening");equip(p,"charm",0,ItemStack.EMPTY);
        var zombie=EntityType.ZOMBIE.create(t.getLevel());zombie.moveTo(p.position().add(2,0,0));zombie.setNoAi(true);t.getLevel().addFreshEntity(zombie);equip(p,"ring",0,new ItemStack(item("spark_ring")));long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);zombie.hurt(p.damageSources().playerAttack(p),1);t.assertTrue(zombie.isOnFire()&&zombie.getRemainingFireTicks()==60,"native melee ignites hostile target for three seconds");zombie.clearFire();zombie.invulnerableTime=0;p.getRandom().setSeed(seed);zombie.hurt(p.damageSources().playerAttack(p),1);t.assertTrue(!zombie.isOnFire(),"spark cooldown prevents immediate repeat");equip(p,"ring",0,ItemStack.EMPTY);zombie.discard();
        var fallen=player(t);equip(fallen,"belt",0,new ItemStack(item("podvey_belt")));fallen.fallDistance=12;near(t,damage(fallen,fallen.damageSources().fall()),3,"native qualifying fall reduced seventy percent");fallen.fallDistance=12;near(t,damage(fallen,fallen.damageSources().fall()),10,"fall cooldown prevents repeat reduction");equip(fallen,"belt",0,ItemStack.EMPTY);fallen.fallDistance=12;near(t,damage(fallen,fallen.damageSources().fall()),10,"removed fall belt grants no reduction");t.succeed();
    }
    @GameTest(template="empty") public static void runeActualEternalFlameAndHeavyweight(GameTestHelper t){
        var p=player(t);var sword=new ItemStack(Items.IRON_SWORD);org.slavicmyths.item.ItemState.runes(sword,4,List.of("eternal_flame"));p.setItemSlot(EquipmentSlot.MAINHAND,sword);equip(p,"belt",0,new ItemStack(item("heavyweight_belt")));var target=EntityType.ZOMBIE.create(t.getLevel());target.moveTo(p.position().add(2,0,0));target.setNoAi(true);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);t.getLevel().addFreshEntity(target);
        float hp=target.getHealth();target.hurt(p.damageSources().playerAttack(p),10);near(t,hp-target.getHealth(),13,"first native hit applies heavyweight without premature flame bonus");t.assertTrue(target.isOnFire(),"successful native rune hit ignites target");hp=target.getHealth();target.invulnerableTime=0;target.hurt(p.damageSources().playerAttack(p),10);near(t,hp-target.getHealth(),16.9,"native burning hit combines rune and accessory once");equip(p,"belt",0,ItemStack.EMPTY);hp=target.getHealth();target.invulnerableTime=0;target.hurt(p.damageSources().playerAttack(p),10);near(t,hp-target.getHealth(),13,"removed accessory leaves only rune bonus");org.slavicmyths.item.ItemState.runes(sword,4,List.of());hp=target.getHealth();target.invulnerableTime=0;target.hurt(p.damageSources().playerAttack(p),10);near(t,hp-target.getHealth(),10,"removed rune leaves no burning damage multiplier");target.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualUnyieldingAndVitality(GameTestHelper t){
        var p=player(t);var chest=new ItemStack(Items.IRON_CHESTPLATE);org.slavicmyths.item.ItemState.runes(chest,4,List.of("unyielding"));p.setItemSlot(EquipmentSlot.CHEST,chest);equip(p,"belt",0,new ItemStack(item("vitality_belt")));near(t,p.getMaxHealth(),36.4,"native rune and accessory health multipliers combine once");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),14,"native rune adds eight armor to chestplate");p.setItemSlot(EquipmentSlot.CHEST,ItemStack.EMPTY);p.tick();p.doTick();near(t,p.getMaxHealth(),26,"removing rune chest preserves only vitality belt");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),0,"removed rune armor leaves no defense modifier");equip(p,"belt",0,ItemStack.EMPTY);near(t,p.getMaxHealth(),20,"removing both restores native base health");t.succeed();
    }
    private static net.minecraft.world.entity.monster.Pillager runeTarget(GameTestHelper t,ServerPlayer p){
        var z=EntityType.PILLAGER.create(t.getLevel());z.moveTo(p.position().add(2,0,0));z.setNoAi(true);z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);z.setHealth(1000);t.getLevel().addFreshEntity(z);return z;
    }
    private static ItemStack runeGear(ServerPlayer p,EquipmentSlot slot,Item type,String... ids){var s=new ItemStack(type);org.slavicmyths.item.ItemState.runes(s,4,List.of(ids));p.setItemSlot(slot,s);p.tick();p.doTick();return s;}
    private static float runeHit(ServerPlayer p,net.minecraft.world.entity.LivingEntity z,float amount){float hp=z.getHealth();z.invulnerableTime=0;z.hurt(p.damageSources().playerAttack(p),amount);return hp-z.getHealth();}
    @GameTest(template="empty") public static void runeActualDebtSeriesAndHungerHealing(GameTestHelper t){
        var p=player(t);var z=runeTarget(t,p);var w=runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"unpaid_debt");
        for(int n=0;n<6;n++)near(t,runeHit(p,z,10),10*(1+.08*n),"native debt hit "+n);
        near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.debtMarks(p),0,"sixth hit clears debt");near(t,runeHit(p,z,10),10,"debt cooldown suppresses bonus");
        var q=player(t);var a=runeTarget(t,q);runeGear(q,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"unpaid_debt");runeHit(q,a,10);near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.debtMarks(q),1,"first debt mark");var b=runeTarget(t,q);near(t,runeHit(q,b,10),10,"new target resets debt bonus");runeGear(q,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"unpaid_debt");near(t,runeHit(q,b,10),10,"new weapon resets debt bonus");
        var h=player(t);var prey=runeTarget(t,h);runeGear(h,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"beast_hunger");equip(h,"necklace",0,new ItemStack(item("longevity_necklace")));h.setHealth(10);runeHit(h,prey,20);near(t,h.getHealth(),13,"actual two HP hunger healing multiplied by longevity once");runeHit(h,prey,20);near(t,h.getHealth(),13,"hunger cooldown prevents repeat heal");
        var low=player(t);runeGear(low,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"beast_hunger");low.setHealth(5);var dying=runeTarget(t,low);dying.setHealth(3);runeHit(low,dying,100);near(t,low.getHealth(),5.6,"overkill healing bounded by actual three HP at low health");
        z.discard();a.discard();b.discard();prey.discard();dying.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualRootsSlownessAndRetaliation(GameTestHelper t){
        var p=player(t);double speed=p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);runeGear(p,EquipmentSlot.FEET,Items.DIAMOND_BOOTS,"navya_roots");p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,200,1));p.tick();p.doTick();near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED),speed*.85,"native slowness II halved");p.setItemSlot(EquipmentSlot.FEET,ItemStack.EMPTY);p.tick();p.doTick();near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED),speed*.70,"removal restores full native slowness");p.removeAllEffects();runeGear(p,EquipmentSlot.FEET,Items.DIAMOND_BOOTS,"navya_roots");var z=runeTarget(t,p);z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(90);z.setHealth(90);
        for(int n=0;n<3;n++){p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(z),1);}t.assertTrue(z.hasEffect(org.slavicmyths.registry.ModEffects.CLASS_ROOT),"third actual hostile hit roots nearby enemy");near(t,z.getEffect(org.slavicmyths.registry.ModEffects.CLASS_ROOT).getDuration(),60,"root lasts three seconds");z.removeEffect(org.slavicmyths.registry.ModEffects.CLASS_ROOT);for(int n=0;n<3;n++){p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(z),1);}t.assertTrue(!z.hasEffect(org.slavicmyths.registry.ModEffects.CLASS_ROOT),"root cooldown prevents repeat");z.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualSteamTargetAndCooldown(GameTestHelper t){
        var p=player(t);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"elemental_union");var a=runeTarget(t,p);var b=runeTarget(t,p);b.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(90);b.setHealth(90);near(t,runeHit(p,a,10),10,"first steam hit");near(t,runeHit(p,b,10),10,"different target starts new steam series");near(t,runeHit(p,b,10),18,"same target second hit adds eight HP");t.assertTrue(!b.isOnFire()&&b.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"steam extinguishes and slows");near(t,runeHit(p,b,10),10,"steam cooldown suppresses repeated bonus");a.discard();b.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualSisterPressureSilenceHarvest(GameTestHelper t){
        var p=player(t);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_AXE,"crushing_pressure");var z=runeTarget(t,p);for(int n=0;n<2;n++)runeHit(p,z,1);t.assertTrue(!z.hasEffect(org.slavicmyths.registry.ModEffects.RUNE_PRESSURE),"pressure waits for third hit");runeHit(p,z,1);t.assertTrue(z.hasEffect(org.slavicmyths.registry.ModEffects.RUNE_PRESSURE),"third native hit pressure");near(t,z.getEffect(org.slavicmyths.registry.ModEffects.RUNE_PRESSURE).getDuration(),120,"pressure duration");z.removeEffect(org.slavicmyths.registry.ModEffects.RUNE_PRESSURE);for(int n=0;n<3;n++)runeHit(p,z,1);t.assertTrue(!z.hasEffect(org.slavicmyths.registry.ModEffects.RUNE_PRESSURE),"pressure cooldown");
        runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"silence");for(int n=0;n<4;n++)runeHit(p,z,1);t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.silenced(z)&&z.getEffect(net.minecraft.world.effect.MobEffects.WEAKNESS).getAmplifier()==2,"four actual hits silence and weakness III");
        runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"deadly_harvest");for(int n=0;n<5;n++)runeHit(p,z,1);t.assertTrue(z.hasEffect(org.slavicmyths.registry.ModEffects.RUNE_HARVEST),"fifth hit marks harvest");near(t,runeHit(p,z,10),12,"marked native hit boosted twenty percent");z.setHealth(79);runeHit(p,z,1);t.assertTrue(!z.isAlive(),"below eight percent harvest executes ordinary hostile");z.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialArmorMatrixAndEpicSelection(GameTestHelper t){
        String[] ids={"trial_health","trial_guard","trial_tempering","trial_vitality","trial_fortress","trial_steel","trial_titan","trial_bastion","trial_immortal"};
        double[] hp={24,20,20,23,26,20,40,20,20},armor={3,5,3,3,3,11,3,6,3},tough={2,2,4,2,2,2,2,2,2};
        for(int i=0;i<ids.length;i++){var p=player(t);runeGear(p,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,ids[i]);near(t,p.getMaxHealth(),hp[i],ids[i]+" native health");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),armor[i],ids[i]+" native armor");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS),tough[i],ids[i]+" native toughness");p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);p.tick();p.doTick();near(t,p.getMaxHealth(),20,ids[i]+" health cleanup");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),0,ids[i]+" armor cleanup");}
        var p=player(t);runeGear(p,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,"trial_titan");runeGear(p,EquipmentSlot.CHEST,Items.DIAMOND_CHESTPLATE,"trial_bastion");equip(p,"belt",0,new ItemStack(item("vitality_belt")));near(t,p.getMaxHealth(),52,"titan and vitality belt combine once");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),11,"second distinct epic inactive");runeGear(p,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,"trial_bastion");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),22,"duplicate epic armor doubles only once");t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialMightAndCooldownJewelry(GameTestHelper t){
        var p=player(t);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_might");equip(p,"belt",0,new ItemStack(item("heavyweight_belt")));var z=runeTarget(t,p);near(t,runeHit(p,z,10),14.3,"trial might and heavyweight native damage combine once");equip(p,"belt",0,ItemStack.EMPTY);
        String[] ids={"trial_recovery","trial_focus","trial_mastery","trial_time"};int[] expected={90,80,70,50};
        for(int i=0;i<ids.length;i++){var w=runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,ids[i]);org.slavicmyths.combat.IndependentWeaponCooldowns.start(p,w,"audit_rune",false,100);long now=p.level().getGameTime();near(t,org.slavicmyths.rpg.PathData.data(p).getLong(org.slavicmyths.combat.IndependentWeaponCooldowns.key("audit_rune",false))-now,expected[i],ids[i]+" actual persisted skill deadline");}
        z.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualSisterShieldGazeAndChargedFracture(GameTestHelper t){
        var p=player(t);var z=runeTarget(t,p);z.moveTo(p.position().add(0,0,3));p.setYRot(0);p.setXRot(0);runeGear(p,EquipmentSlot.OFFHAND,Items.SHIELD,"fiery_retribution");p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);for(int n=0;n<6;n++){p.tick();p.doTick();}t.assertTrue(p.isBlocking(),"rune shield actually blocking");
        for(int n=0;n<3;n++){p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(z),1);}near(t,z.getHealth(),1000,"first three shield blocks do not retaliate");p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(z),1);near(t,z.getHealth(),990,"fourth real shield block deals ten fire damage");t.assertTrue(z.isOnFire(),"shield wave ignites enemy");p.stopUsingItem();
        z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(90);z.setHealth(90);runeGear(p,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,"cursed_gaze");for(int n=0;n<40;n++){p.tick();p.doTick();}t.assertTrue(z.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)&&z.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN).getAmplifier()==2,"continuous native look ray triggers cursed gaze");
        runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_AXE,"fracture");for(int n=0;n<3;n++){p.attackStrengthTicker=100;z.invulnerableTime=0;p.attack(z);t.assertTrue(z.hasEffect(org.slavicmyths.registry.ModEffects.RUNE_FRACTURE),"charged native attack applies fracture");near(t,z.getEffect(org.slavicmyths.registry.ModEffects.RUNE_FRACTURE).getAmplifier(),n,"native fracture tier");}z.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualIceArrowSnapshots(GameTestHelper t){
        for(int effect=0;effect<4;effect++){var p=player(t);var z=runeTarget(t,p);z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(90);z.setHealth(90);var bow=runeGear(p,EquipmentSlot.MAINHAND,Items.BOW,"icy_fever");long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextInt(4)!=effect)seed++;
            for(int n=0;n<3;n++){var arrow=new net.minecraft.world.entity.projectile.Arrow(t.getLevel(),p,new ItemStack(Items.ARROW),bow);p.getRandom().setSeed(seed);z.invulnerableTime=0;z.hurt(p.damageSources().arrow(arrow,p),1);arrow.discard();}
            var status=switch(effect){case 0->net.minecraft.world.effect.MobEffects.POISON;case 1->net.minecraft.world.effect.MobEffects.WITHER;case 2->net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;default->net.minecraft.world.effect.MobEffects.WEAKNESS;};t.assertTrue(z.hasEffect(status),"third actual arrow source triggers fever choice "+effect);near(t,z.getEffect(status).getDuration(),100,"fever duration "+effect);z.discard();
        }t.succeed();
    }
    @GameTest(template="empty") public static void runeActualImmortalSecondWindAndTotem(GameTestHelper t){
        var p=player(t);runeGear(p,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,"trial_immortal");equip(p,"charm",0,new ItemStack(item("second_wind_charm")));p.invulnerableTime=0;p.hurt(p.damageSources().generic(),10000);t.assertTrue(p.isAlive(),"first native lethal hit rescued");var data=org.slavicmyths.rpg.PathData.data(p);boolean immortal=data.getLong("TrialImmortalUntil")>0,wind=data.getLong("ExchangeAccessorySecondWind")>0;t.assertTrue(immortal!=wind,"one lethal event consumes exactly one rescue cooldown");p.invulnerableTime=0;p.hurt(p.damageSources().generic(),10000);t.assertTrue(p.isAlive(),"second native lethal hit uses remaining independent rescue");p.invulnerableTime=0;p.hurt(p.damageSources().generic(),10000);t.assertTrue(!p.isAlive(),"third lethal hit cannot bypass both cooldowns");
        var q=player(t);runeGear(q,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,"trial_immortal");q.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.TOTEM_OF_UNDYING));q.hurt(q.damageSources().generic(),10000);t.assertTrue(q.isAlive()&&q.getOffhandItem().isEmpty(),"native totem consumed first");near(t,org.slavicmyths.rpg.PathData.data(q).getLong("TrialImmortalUntil"),0,"totem does not consume rune rescue");t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialRandomEffectsAndEcho(GameTestHelper t){
        String[] ids={"trial_frostbite","trial_poison","trial_stagger","trial_ignition","trial_echo"};
        for(String id:ids){var p=player(t);var z=runeTarget(t,p);z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(90);z.setHealth(90);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,id);long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextDouble()>=.15)seed++;p.getRandom().setSeed(seed);float dealt=runeHit(p,z,10);
            switch(id){case "trial_frostbite"->t.assertTrue(z.hasEffect(org.slavicmyths.registry.ModEffects.AUKA_FROST),"native trial frostbite");case "trial_poison"->t.assertTrue(z.hasEffect(net.minecraft.world.effect.MobEffects.POISON)&&z.getEffect(net.minecraft.world.effect.MobEffects.POISON).getAmplifier()==1,"native trial poison II");case "trial_stagger"->t.assertTrue(z.hasEffect(org.slavicmyths.registry.ModEffects.DISORIENTATION),"native trial stagger");case "trial_ignition"->t.assertTrue(z.isOnFire()&&z.hasEffect(org.slavicmyths.registry.ModEffects.SOLAR_BURN),"native trial ignition");case "trial_echo"->near(t,dealt,20,"native trial echo doubles once");}z.discard();
        }t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialElementDamageMatrix(GameTestHelper t){
        String[] ids={"trial_blood","trial_mor","trial_ice","trial_fire","trial_elements","trial_doom"};String[] sources={"cut","mor_block","morozko_frost","solar_burn","morozko_frost","cut"};double[] expected={13,13,13,13,15,17.5};
        for(int i=0;i<ids.length;i++){var p=player(t);var z=runeTarget(t,p);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,ids[i]);float hp=z.getHealth();z.hurt(org.slavicmyths.combat.MythDamageSources.periodic(sources[i],p),10);near(t,hp-z.getHealth(),expected[i],ids[i]+" actual registered elemental damage");z.discard();}t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialArrowWeaponAttribution(GameTestHelper t){
        var p=player(t);var z=runeTarget(t,p);var plain=new ItemStack(Items.BOW);var runed=plain.copy();org.slavicmyths.item.ItemState.runes(runed,4,List.of("trial_might"));var oldShot=new net.minecraft.world.entity.projectile.Arrow(t.getLevel(),p,new ItemStack(Items.ARROW),plain);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_might");float hp=z.getHealth();z.hurt(p.damageSources().arrow(oldShot,p),10);near(t,hp-z.getHealth(),10,"equipping rune after plain shot cannot enhance old projectile");var shot=new net.minecraft.world.entity.projectile.Arrow(t.getLevel(),p,new ItemStack(Items.ARROW),runed);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STICK));z.invulnerableTime=0;hp=z.getHealth();z.hurt(p.damageSources().arrow(shot,p),10);near(t,hp-z.getHealth(),11,"original runed bow preserved after weapon switch");oldShot.discard();shot.discard();z.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialBleedingThunderAndToxin(GameTestHelper t){
        var p=player(t);var z=runeTarget(t,p);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_laceration");long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextDouble()>=.15)seed++;p.getRandom().setSeed(seed);runeHit(p,z,1);t.assertTrue(org.slavicmyths.combat.RareBleedEffect.current(z)!=null,"native trial laceration applies physiological bleeding");
        var q=player(t);var target=runeTarget(t,q);runeGear(q,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_thunder");q.getRandom().setSeed(seed);near(t,runeHit(q,target,10),16,"native thunder adds six actual damage without secondary recursion");
        runeGear(q,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_toxin");var holder=q.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getOrThrow(net.neoforged.neoforge.common.NeoForgeMod.POISON_DAMAGE);var source=new net.minecraft.world.damagesource.DamageSource(holder,null,q);target.invulnerableTime=0;float hp=target.getHealth();target.hurt(source,10);near(t,hp-target.getHealth(),13,"attributed native poison damage amplified by toxin rune");z.discard();target.discard();t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialStaffCooldownAndJewelry(GameTestHelper t){
        var p=player(t);runeGear(p,EquipmentSlot.MAINHAND,org.slavicmyths.morozko.FrostContent.STAFF.get(),"trial_time");equip(p,"head",0,new ItemStack(item("spellcaster_headband")));p.attackStrengthTicker=100;org.slavicmyths.morozko.FrostSkills.shoot(p);long now=org.slavicmyths.morozko.FrostSkills.now(p);near(t,org.slavicmyths.morozko.FrostSkills.data(p).getLong("BoltReady")-now,6,"actual successful frost cast combines time rune and spellcaster once");t.succeed();
    }
    @GameTest(template="empty") public static void runeActualTrialNativePoisonAttribution(GameTestHelper t)throws Exception{
        var p=player(t);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);@SuppressWarnings("unchecked")var players=(Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        try{runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_toxin");var z=runeTarget(t,p);z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(90);z.setHealth(90);z.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,50,1),p);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STICK));float hp=z.getHealth();for(int n=0;n<3;n++)z.tick();near(t,hp-z.getHealth(),1.3,"actual vanilla poison tick retains original toxin rune after switching weapon");z.removeAllEffects();z.invulnerableTime=0;z.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,50,1),p);runeGear(p,EquipmentSlot.MAINHAND,Items.DIAMOND_SWORD,"trial_toxin");hp=z.getHealth();for(int n=0;n<3;n++)z.tick();near(t,hp-z.getHealth(),1,"equipping rune later cannot enhance existing plain poison");z.discard();t.succeed();}finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void accessoryCreativeOrder(GameTestHelper t){
        var items=org.slavicmyths.registry.ModItemGroup.items(10);
        int rank=-1,active=-1,slot=-1;
        for(var item:items){
            String id=BuiltInRegistries.ITEM.getKey(item).getPath();
            int r=org.slavicmyths.registry.AccessoryPresentation.rank(item.components().getOrDefault(net.minecraft.core.component.DataComponents.RARITY,Rarity.COMMON));
            int a=org.slavicmyths.registry.AccessoryPresentation.isActive(id)?1:0;
            int s=org.slavicmyths.registry.AccessoryPresentation.slotOrder(id);
            t.assertTrue(r>rank||r==rank&&(a>active||a==active&&s>=slot),"accessory order "+id);
            rank=r;active=a;slot=s;
        }
        t.assertTrue(items.contains(item("badlands_copper_crown"))&&items.contains(item("gneteya_amulet")),"catalog entries");
        for(String id:List.of("tailwind_feather","viy_ring","ring_of_grey_pack","badlands_copper_crown","hunter_charm","obereg_ohotnika","amulet_two_winters"))t.assertTrue(org.slavicmyths.registry.AccessoryPresentation.isActive(id),"manual ability "+id);
        t.assertTrue(org.slavicmyths.registry.AccessoryPresentation.slotOrder("amber_charm")==2,"passive charm slot");
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulAccessoriesRegistry(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.PeacefulAccessories.SPECS;
        t.assertTrue(specs.size()==13,"all peaceful accessories");
        for(var spec:specs){
            var s=new ItemStack(org.slavicmyths.content.accessories.PeacefulAccessories.item(spec.id()));
            t.assertTrue(s.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),s),"slot "+spec.id());
            equip(p,spec.slot(),0,s);
            t.assertTrue(org.slavicmyths.content.accessories.PeacefulAccessories.wears(p,spec.id()),"wearing "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);
            t.assertTrue(!org.slavicmyths.content.accessories.PeacefulAccessories.wears(p,spec.id()),"removed "+spec.id());
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulMerchantAndRaidRewards(GameTestHelper t){
        var p=player(t);var v=EntityType.VILLAGER.create(t.getLevel());
        t.assertTrue(v!=null,"merchant");
        var offer=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20),new ItemStack(Items.BREAD),5,1,.05F);
        var sell=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.WHEAT,20),new ItemStack(Items.EMERALD),5,1,.05F);
        v.getOffers().clear();v.getOffers().add(offer);v.getOffers().add(sell);
        org.slavicmyths.content.accessories.PeacefulAccessories.raidVictory(p);
        org.slavicmyths.content.accessories.PeacefulAccessories.raidVictory(p);
        t.assertTrue(p.getInventory().countItem(item("defender_amulet"))==1,"one raid reward");
        equip(p,"charm",0,new ItemStack(item("merchant_charm")));
        v.setTradingPlayer(p);
        var menu=new net.minecraft.world.inventory.MerchantMenu(11,p.getInventory(),v);
        near(t,offer.getCostA().getCount(),18,"merchant ten percent");
        menu.removed(p);near(t,offer.getCostA().getCount(),20,"merchant reset");
        equip(p,"ring",0,new ItemStack(item("defender_amulet")));
        v.setTradingPlayer(p);menu=new net.minecraft.world.inventory.MerchantMenu(12,p.getInventory(),v);
        near(t,offer.getCostA().getCount(),15,"defender twenty five percent no stacking");
        near(t,sell.getCostA().getCount(),20,"sell offer untouched");
        menu.removed(p);near(t,offer.getCostA().getCount(),20,"defender reset");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"charm",0,ItemStack.EMPTY);
        near(t,org.slavicmyths.content.accessories.PeacefulAccessories.discount(p),0,"unequipped discount");
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulMilitiaRewardsAndMaterials(GameTestHelper t){
        var p=player(t);
        org.slavicmyths.content.accessories.MilitiaAccessories.questReward(p,"defend_settlement");
        t.assertTrue(p.getInventory().countItem(item("voivode_belt"))==0,"requires earlier reward");
        for(int i=0;i<2;i++)org.slavicmyths.content.accessories.MilitiaAccessories.questReward(p,"bandit_threat");
        for(int i=0;i<2;i++)org.slavicmyths.content.accessories.MilitiaAccessories.questReward(p,"defend_settlement");
        t.assertTrue(p.getInventory().countItem(item("loyal_companion_belt"))==1&&p.getInventory().countItem(item("voivode_belt"))==1,"one of each quest reward");
        t.assertTrue(org.slavicmyths.content.accessories.PeacefulAccessories.loot(new ItemStack(Items.BEEF)),"food");
        t.assertTrue(org.slavicmyths.content.accessories.PeacefulAccessories.loot(new ItemStack(item("black_hyena_fang"))),"repeatable trophy");
        t.assertTrue(!org.slavicmyths.content.accessories.PeacefulAccessories.loot(new ItemStack(Items.DIAMOND_SWORD)),"no weapon duplicate");
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyKurganRewards(GameTestHelper t){
        for(int tier=0;tier<3;tier++)for(int seed=0;seed<6;seed++){
            var plan=org.slavicmyths.kurgan.KurganPlan.create(tier,seed);
            var selected=org.slavicmyths.kurgan.EarlyKurganLoot.selected(plan);
            t.assertTrue(selected.size()==(tier==0?2:3)&&new HashSet<>(selected).size()==selected.size(),"distinct jewelry containers");
            int found=0;
            for(var room:plan.rooms)for(int i=0;i<org.slavicmyths.kurgan.KurganLayout.rewards(room);i++){
                String table=org.slavicmyths.kurgan.EarlyKurganLoot.table(plan,room,i);
                if(table.startsWith("early_accessories/")){found++;t.assertTrue(selected.contains(room.id*16+i),"selected marker");}
            }
            t.assertTrue(found==selected.size(),"all selected containers mapped");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyJewelryDamageAndHealing(GameTestHelper t){
        var p=player(t);var cow=EntityType.COW.create(t.getLevel());t.assertTrue(cow!=null,"cow");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        t.assertTrue(org.slavicmyths.content.accessories.EarlyAccessories.melee(p.damageSources().playerAttack(p),p),"melee sword");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
        t.assertTrue(!org.slavicmyths.content.accessories.EarlyAccessories.melee(p.damageSources().playerAttack(p),p),"bow excluded");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        float old=cow.getHealth();cow.hurt(p.damageSources().playerAttack(p),4);float base=old-cow.getHealth();
        cow.setHealth(old);cow.invulnerableTime=0;
        equip(p,"ring",0,new ItemStack(org.slavicmyths.content.accessories.EarlyAccessories.item("iron_ring")));
        cow.hurt(p.damageSources().playerAttack(p),4);near(t,old-cow.getHealth(),base+1,"iron ring actual damage");
        equip(p,"necklace",0,new ItemStack(org.slavicmyths.content.accessories.EarlyAccessories.item("amber_beads")));
        p.setHealth(10);p.heal(5);near(t,p.getHealth(),16,"amber heal");
        equip(p,"necklace",0,ItemStack.EMPTY);p.setHealth(10);p.heal(5);near(t,p.getHealth(),15,"heal unequip");
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyJewelryAttributes(GameTestHelper t){
        var p=player(t);var attr=net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
        double base=p.getAttributeValue(attr);var ring=org.slavicmyths.content.accessories.EarlyAccessories.item("copper_ring");
        equip(p,"ring",0,new ItemStack(ring));near(t,p.getAttributeValue(attr),base+2,"copper health");
        equip(p,"ring",1,new ItemStack(ring));near(t,p.getAttributeValue(attr),base+2,"duplicate does not stack");
        equip(p,"ring",1,new ItemStack(org.slavicmyths.content.accessories.EarlyAccessories.item("blood_sacrifice_ring")));near(t,p.getAttributeValue(attr),base-2,"blood penalty");
        equip(p,"head",0,new ItemStack(org.slavicmyths.content.accessories.EarlyAccessories.item("copper_headband")));near(t,p.getAttributeValue(attr),base,"head health");
        equip(p,"head",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);near(t,p.getAttributeValue(attr),base,"removed all effects");t.succeed();
    }
    @GameTest(template="empty") public static void allNativeSlotValidatorsAndCapacity(GameTestHelper t)throws Exception{
        var p=player(t);int count=0,physical=0;
        for(String slot:List.of("head","necklace","ring","belt","charm")){
            var handler=CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler(slot).orElseThrow();physical+=handler.getSlots();
            var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,ResourceLocation.fromNamespaceAndPath("curios",slot));
            for(var holder:BuiltInRegistries.ITEM.getTagOrEmpty(tag)){
                var s=new ItemStack(holder);var context=new SlotContext(slot,p,0,false,true);
                t.assertTrue(CuriosApi.isStackValid(context,s),"native slot validator rejected "+holder.getRegisteredName());
                t.assertTrue(CuriosApi.getCurio(s).orElseThrow().canEquip(context),"curio canEquip rejected "+holder.getRegisteredName());
                equip(p,slot,0,s);t.assertTrue(CuriosApi.getCuriosInventory(p).orElseThrow().findCurio(slot,0).orElseThrow().stack().is(holder),"equipped wrong item");
                equip(p,slot,0,ItemStack.EMPTY);count++;
            }
        }
        for(var id:List.of("tide_ring","abyss_necklace","storm_bracelet","tailwind_feather","tsar_pike_belt","zhelva_amulet","bauk_cloak")){
            var expected=List.of("ring","necklace","charm","belt","head").get(org.slavicmyths.registry.AccessoryPresentation.slotOrder(id));
            var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,ResourceLocation.fromNamespaceAndPath("curios",expected));
            var stack=new ItemStack(item(id));
            t.assertTrue(stack.is(tag)&&CuriosApi.isStackValid(new SlotContext(expected,p,0,false,true),stack),"restored slot "+id);
        }
        t.assertTrue(count>=92&&physical==6,"registry/capacity count="+count+" places="+physical);t.succeed();
    }
    @GameTest(template="empty") public static void amberActualDamageShieldDuplicateAndUnequip(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        float base=damage(p,p.damageSources().inFire());equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));
        near(t,damage(p,p.damageSources().inFire())/base,.85,"shield+amber protection");
        p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(ModItems.AMBER_CHARM.get()));near(t,damage(p,p.damageSources().inFire())/base,.85,"duplicate protection");
        equip(p,"charm",0,ItemStack.EMPTY);near(t,damage(p,p.damageSources().inFire())/base,.85,"old offhand");
        p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));near(t,damage(p,p.damageSources().inFire())/base,1,"unequip");
        equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));near(t,damage(p,p.damageSources().fall()),10,"wrong damage type");t.succeed();
    }
    @GameTest(template="empty") public static void perunAndTravelerActualDamage(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        float lightning=damage(p,p.damageSources().lightningBolt()),fall=damage(p,p.damageSources().fall());
        equip(p,"charm",0,new ItemStack(ModItems.PERUN_CHARM.get()));near(t,damage(p,p.damageSources().lightningBolt())/lightning,.7,"Perun");
        equip(p,"charm",0,new ItemStack(ModItems.TRAVELER_CHARM.get()));near(t,damage(p,p.damageSources().fall())/fall,.85,"traveler");
        near(t,damage(p,p.damageSources().lightningBolt())/lightning,1,"replace removes Perun");
        equip(p,"charm",0,ItemStack.EMPTY);near(t,damage(p,p.damageSources().fall())/fall,1,"remove traveler");t.succeed();
    }
    @GameTest(template="empty") public static void forestActualTaggedAttackerAndTwoPlayers(GameTestHelper t){
        var a=player(t);var b=player(t);var leshy=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("slavicmyths:leshy")).create(t.getLevel());
        var source=a.damageSources().mobAttack((LivingEntity)leshy);float base=damage(a,source);
        equip(a,"charm",0,new ItemStack(ModItems.FOREST_CHARM.get()));a.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        near(t,damage(a,source)/base,.85,"forest spirit");near(t,damage(b,source)/base,1,"other player");
        var cow=EntityType.COW.create(t.getLevel());near(t,damage(a,a.damageSources().mobAttack(cow))/base,1,"ordinary mob");
        equip(a,"charm",0,ItemStack.EMPTY);near(t,damage(a,source)/base,1,"forest unequip");t.succeed();
    }
    @GameTest(template="empty") public static void talentAndEquipmentRegression(GameTestHelper t){
        var p=player(t);
        // Model a legacy saved player, then complete the same migration used at login.
        // Resetting Class2 immediately before hurt() races other incoming-damage
        // subscribers that lazily initialize it. The resulting order is not a game contract.
        legacyTalent(p);
        var paths=org.slavicmyths.rpg.PathData.data(p);paths.putString("Main","vedun");
        t.assertTrue(org.slavicmyths.rpg.PathData.has(p,"charm_power"),"legacy skill present before migration");
        var migrated=org.slavicmyths.rpg.classes.ClassState.data(p);
        t.assertTrue(migrated.getCompound("LegacyPaths").getCompound("Skills").getInt("charm_power")==1
            &&migrated.getCompound("Ranks").getInt("ward_power")==1,"legacy talent retained and mapped");
        t.assertTrue(!org.slavicmyths.rpg.PathData.has(p,"charm_power"),"legacy bonuses disabled after Class2 migration");
        equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));near(t,damage(p,p.damageSources().inFire()),8.5,"migrated player amber protection");
        equip(p,"charm",0,new ItemStack(ModItems.PERUN_CHARM.get()));near(t,damage(p,p.damageSources().lightningBolt()),7,"migrated player lightning protection");
        equip(p,"ring",0,new ItemStack(ModItems.PERUN_RING.get()));near(t,damage(p,p.damageSources().lightningBolt()),7*.65,"existing ring combines once");
        equip(p,"ring",1,new ItemStack(ModItems.PERUN_RING.get()));near(t,damage(p,p.damageSources().lightningBolt()),7*.65,"two identical rings no doubling");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);near(t,damage(p,p.damageSources().lightningBolt()),7,"ring remove");
        t.assertTrue(org.slavicmyths.rpg.PathData.data(p).contains("Class2",10),"migration not reset by equipment changes");t.succeed();
    }
    @GameTest(template="empty") public static void unequipAndDeathDoNotLeaveCharmModifier(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));p.kill();t.assertTrue(!p.isAlive(),"death");
        var fresh=player(t);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone(fresh,p,true));
        near(t,damage(fresh,fresh.damageSources().inFire()),10,"no leaked protection after clone");t.succeed();
    }
    @GameTest(template="empty") public static void inactiveSlotsAndSerializedInventory(GameTestHelper t){
        var p=player(t);var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
        equip(p,"charm",0,new ItemStack(ModItems.AMBER_CHARM.get()));
        inv.setSlotActive("charm",0,false);near(t,damage(p,p.damageSources().inFire()),10,"inactive charm");
        inv.setSlotActive("charm",0,true);near(t,damage(p,p.damageSources().inFire()),8.5,"reactivate charm");
        equip(p,"ring",0,new ItemStack(ModItems.PERUN_RING.get()));
        inv.setSlotActive("ring",0,false);near(t,damage(p,p.damageSources().lightningBolt()),10,"inactive ring");
        inv.setSlotActive("ring",0,true);near(t,damage(p,p.damageSources().lightningBolt()),6.5,"reactivate ring");
        var saved=inv.saveInventory(false);equip(p,"charm",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);
        inv.loadInventory(saved);near(t,damage(p,p.damageSources().inFire()),8.5,"Curios NBT protection");
        near(t,damage(p,p.damageSources().lightningBolt()),6.5,"Curios NBT ring");
        for(String slot:List.of("head","necklace","belt","ring")){
            var context=new SlotContext(slot,p,0,false,true);var s=new ItemStack(ModItems.AMBER_CHARM.get());
            t.assertTrue(!CuriosApi.isStackValid(context,s),"passive charm accepted in "+slot);
        }
        t.assertTrue(!CuriosApi.isStackValid(new SlotContext("charm",p,0,false,true),new ItemStack(item("hunter_charm"))),"active hunter accepted as passive");t.succeed();
    }
    private static void actualAccessoryTrade(GameTestHelper t,ServerPlayer p,net.minecraft.world.item.trading.Merchant trader,int index,String id){
        trader.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(70,p.getInventory(),trader);menu.setSelectionHint(index);var offer=trader.getOffers().get(index);
        menu.getSlot(0).set(offer.getCostA().copy());
        t.assertTrue(menu.getSlot(2).getItem().is(item(id)),"actual sale result "+id);var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);
        t.assertTrue(menu.getSlot(0).getItem().isEmpty(),"sale consumes exact currency "+id);t.assertTrue(result.is(item(id))&&offer.isOutOfStock(),"one sale exhausts accessory stock "+id);menu.removed(p);
    }
    @GameTest(template="empty") public static void butcherActualSteppeTrophies(GameTestHelper t){
        var p=player(t);var rule=t.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT);boolean old=rule.get();rule.set(true,p.getServer());
        try{
            for(String id:List.of("black_hyena","hyena_bodyguard","steppe_pack_jackal")){
                var counts=new ArrayList<Map<Item,Integer>>();
                for(int pass=0;pass<2;pass++){
                    equip(p,"necklace",0,pass==0?ItemStack.EMPTY:new ItemStack(item("butcher_amulet")));
                    var mob=(LivingEntity)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)).create(t.getLevel());t.assertTrue(mob!=null,"native trophy creature "+id);mob.moveTo(p.position());
                    var data=mob.saveWithoutId(new net.minecraft.nbt.CompoundTag());String prefix=id.equals("steppe_pack_jackal")?"Jackal":"Hyena";data.putUUID(prefix+"Pack",new UUID(0,0));data.putInt(prefix+"Slot",0);mob.load(data);mob.getRandom().setSeed(555);t.getLevel().addFreshEntity(mob);mob.hurt(p.damageSources().playerAttack(p),100000);t.assertTrue(!mob.isAlive(),"native trophy death "+id);
                    var map=new HashMap<Item,Integer>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4))){map.merge(drop.getItem().getItem(),drop.getItem().getCount(),Integer::sum);drop.discard();}counts.add(map);mob.discard();
                }
                t.assertTrue(!counts.get(0).isEmpty(),"native repeatable trophy drop exists "+id);
                for(var entry:counts.get(0).entrySet()){int factor=org.slavicmyths.content.accessories.PeacefulAccessories.loot(new ItemStack(entry.getKey()))?2:1;near(t,counts.get(1).getOrDefault(entry.getKey(),0),entry.getValue()*factor,"actual final native trophy count "+id+" "+entry.getKey());}
                if(id.equals("black_hyena"))t.assertTrue(counts.get(0).getOrDefault(item("black_hyena_fang"),0)>0,"native fang comes from SteppeDrops");
            }
            equip(p,"necklace",0,new ItemStack(item("butcher_amulet")));rule.set(false,p.getServer());var cow=EntityType.COW.create(t.getLevel());cow.moveTo(p.position());t.getLevel().addFreshEntity(cow);cow.hurt(p.damageSources().playerAttack(p),10000);
            t.assertTrue(t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4)).isEmpty(),"doMobLoot false creates no accessory drops");t.succeed();
        }finally{rule.set(old,p.getServer());}
    }
    @GameTest(template="empty") public static void merchantActualHeroReputationAndDemand(GameTestHelper t){
        for(int percent:new int[]{10,25})for(int hero=0;hero<5;hero++)for(int demand:new int[]{0,20})for(boolean reputation:new boolean[]{false,true}){
            var p=player(t);p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HERO_OF_THE_VILLAGE,2000,hero));
            var v=EntityType.VILLAGER.create(t.getLevel());v.moveTo(p.position());v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.FARMER));
            if(reputation)v.getGossips().add(p.getUUID(),net.minecraft.world.entity.ai.gossip.GossipType.MAJOR_POSITIVE,20);
            var offer=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20),Optional.empty(),new ItemStack(Items.BREAD),0,12,1,.05F,demand);var offers=new net.minecraft.world.item.trading.MerchantOffers();offers.add(offer);v.setOffers(offers);
            v.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);t.assertTrue(p.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu,"native villager interaction opens trading menu");int ordinary=offer.getCostA().getCount();p.closeContainer();
            equip(p,percent==25?"ring":"charm",0,new ItemStack(item(percent==25?"defender_amulet":"merchant_charm")));
            v.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);t.assertTrue(p.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu,"reopen actual discounted native menu");var menu=(net.minecraft.world.inventory.MerchantMenu)p.containerMenu;int expected=Math.max(1,ordinary*(100-percent)/100);
            near(t,offer.getCostA().getCount(),expected,"native Hero I-V reputation and demand retain current-price discount");menu.getSlot(0).set(new ItemStack(Items.EMERALD,expected));var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);t.assertTrue(result.is(Items.BREAD)&&menu.getSlot(0).getItem().isEmpty(),"native Hero/reputation/demand sale consumes exact discounted payment");p.closeContainer();
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void merchantActualPricesPaymentsAndSecondPlayer(GameTestHelper t){
        var p=player(t);var other=player(t);
        for(int percent:new int[]{10,25}){
            equip(p,"charm",0,new ItemStack(item("merchant_charm")));equip(p,"ring",0,percent==25?new ItemStack(item("defender_amulet")):ItemStack.EMPTY);
            for(int price=1;price<=64;price++){
                var v=EntityType.VILLAGER.create(t.getLevel());var offer=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,price),new ItemStack(Items.BREAD),1,1,.05F);var offers=new net.minecraft.world.item.trading.MerchantOffers();offers.add(offer);v.setOffers(offers);v.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(86,p.getInventory(),v);
                int expected=Math.max(1,price*(100-percent)/100);near(t,offer.getCostA().getCount(),expected,"native current price rounding "+price+" / "+percent);
                menu.getSlot(0).set(new ItemStack(Items.EMERALD,expected));t.assertTrue(menu.getSlot(2).getItem().is(Items.BREAD),"discounted actual sale accepts payment");var received=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,received);t.assertTrue(menu.getSlot(0).getItem().isEmpty()&&received.is(Items.BREAD),"native sale consumes exact discounted currency");menu.removed(p);offer.resetUses();
                v.setTradingPlayer(other);var next=new net.minecraft.world.inventory.MerchantMenu(87,other.getInventory(),v);near(t,offer.getCostA().getCount(),price,"discount does not leak to second native player");next.removed(other);
            }
        }
        var v=EntityType.VILLAGER.create(t.getLevel());var offers=new net.minecraft.world.item.trading.MerchantOffers();
        var two=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20),Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.DIAMOND,2)),new ItemStack(Items.BREAD),1,1,.05F);two.addToSpecialPriceDiff(-4);offers.add(two);
        var secondCurrency=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.WHEAT,20),Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20)),new ItemStack(Items.BREAD),1,1,.05F);offers.add(secondCurrency);v.setOffers(offers);v.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(88,p.getInventory(),v);
        near(t,two.getCostA().getCount(),12,"discount applies to current reputation-adjusted price");near(t,two.getCostB().getCount(),2,"second noncurrency input preserved");near(t,secondCurrency.getCostA().getCount(),20,"noncurrency first input preserved");near(t,secondCurrency.getCostB().getCount(),20,"second-input currency is outside current discount contract");
        menu.getSlot(0).set(new ItemStack(Items.EMERALD,12));menu.getSlot(1).set(new ItemStack(Items.DIAMOND,2));var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);t.assertTrue(result.is(Items.BREAD)&&menu.getSlot(0).getItem().isEmpty()&&menu.getSlot(1).getItem().isEmpty(),"native two-input trade consumes both exact costs");menu.removed(p);t.succeed();
    }
    private static void collectActualWisdomOrbs(GameTestHelper t,ServerPlayer p,String source){
        var orbs=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class,p.getBoundingBox().inflate(8));t.assertTrue(!orbs.isEmpty(),"native "+source+" creates actual XP orbs");long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextInt(4)!=0)seed++;int before=p.totalExperience,expected=0;
        for(var orb:orbs){int units=0;while(!orb.isRemoved()&&units++<128){int value=orb.getValue();expected+=(int)Math.ceil(value*1.25);p.getRandom().setSeed(seed);p.takeXpDelay=0;orb.playerTouch(p);int after=p.totalExperience;orb.playerTouch(p);near(t,p.totalExperience,after,"native XP pickup cooldown prevents duplicate "+source+" delivery");}t.assertTrue(orb.isRemoved(),"native "+source+" orb fully consumed");}
        near(t,p.totalExperience-before,expected,"actual "+source+" XP reaches wisdom through native pickup and controlled rounding");
    }
    @GameTest(template="empty") public static void wisdomActualKillMineSmeltTradeAndCommands(GameTestHelper t){
        for(int source=0;source<4;source++){
            var p=player(t);equip(p,"ring",0,new ItemStack(item("wisdom_ring")));var pos=p.blockPosition().offset(2,0,0);
            if(source==0){var cow=EntityType.COW.create(t.getLevel());cow.moveTo(pos.getBottomCenter());t.getLevel().addFreshEntity(cow);cow.hurt(p.damageSources().playerAttack(p),1000);t.assertTrue(!cow.isAlive(),"native kill produces experience source");}
            if(source==1){p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_PICKAXE));p.tick();p.doTick();t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState());t.assertTrue(p.gameMode.destroyBlock(pos),"native ore mining produces experience source");}
            if(source==2){t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState());var furnace=(net.minecraft.world.level.block.entity.FurnaceBlockEntity)t.getLevel().getBlockEntity(pos);furnace.setItem(0,new ItemStack(Items.RAW_GOLD,4));furnace.setItem(1,new ItemStack(Items.COAL));for(int tick=0;tick<1000&&furnace.getItem(2).getCount()<4;tick++)net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.serverTick(t.getLevel(),pos,t.getLevel().getBlockState(pos),furnace);t.assertTrue(furnace.getItem(2).is(Items.GOLD_INGOT)&&furnace.getItem(2).getCount()==4,"four real native smelts finish");var menu=new net.minecraft.world.inventory.FurnaceMenu(98,p.getInventory(),furnace,new net.minecraft.world.inventory.SimpleContainerData(4));menu.quickMoveStack(p,2);}
            if(source==3){var trader=EntityType.VILLAGER.create(t.getLevel());trader.moveTo(pos.getBottomCenter());var offers=new net.minecraft.world.item.trading.MerchantOffers();offers.add(new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,2),new ItemStack(Items.BREAD),12,1,.05F));trader.setOffers(offers);trader.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(99,p.getInventory(),trader);menu.getSlot(0).set(new ItemStack(Items.EMERALD,2));var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);t.assertTrue(result.is(Items.BREAD),"actual native trade completes before XP collection");menu.removed(p);}
            collectActualWisdomOrbs(t,p,new String[]{"kill","ore","smelt","trade"}[source]);
        }
        var p=player(t);equip(p,"ring",0,new ItemStack(item("wisdom_ring")));var commands=p.getServer().getCommands();var context=p.createCommandSourceStack().withPermission(4);commands.performPrefixedCommand(context,"experience add @s 8 points");near(t,p.totalExperience,10,"native positive points command uses wisdom XP gain");commands.performPrefixedCommand(context,"experience add @s -4 points");near(t,p.totalExperience,6,"native negative points command is not amplified");commands.performPrefixedCommand(context,"experience set @s 4 points");near(t,p.experienceProgress*p.getXpNeededForNextLevel(),4,"native points setter remains exact");int level=p.experienceLevel;commands.performPrefixedCommand(context,"experience add @s 2 levels");near(t,p.experienceLevel,level+2,"native level command is not converted into wisdom points bonus");commands.performPrefixedCommand(context,"experience add @s -1 levels");near(t,p.experienceLevel,level+1,"native level expense remains exact");equip(p,"ring",0,ItemStack.EMPTY);p.getInventory().setItem(9,new ItemStack(item("wisdom_ring")));int before=p.totalExperience;commands.performPrefixedCommand(context,"experience add @s 8 points");near(t,p.totalExperience-before,8,"ordinary-inventory wisdom ring cannot amplify native command XP");t.succeed();
    }
    @GameTest(template="empty") public static void wisdomActualOrbAndMending(GameTestHelper t){
        var p=player(t);equip(p,"ring",0,new ItemStack(item("wisdom_ring")));var tool=new ItemStack(Items.IRON_PICKAXE);
        tool.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING),1);tool.setDamageValue(10);p.setItemSlot(EquipmentSlot.MAINHAND,tool);
        p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),13).playerTouch(p);
        near(t,tool.getDamageValue(),0,"native Mending spends XP before wisdom bonus");near(t,p.totalExperience,10,"only eight remaining native orb XP receive twenty five percent");
        tool.setDamageValue(10);p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),5).playerTouch(p);near(t,tool.getDamageValue(),0,"fully spent orb repairs tool");near(t,p.totalExperience,10,"fully spent Mending orb gives no bonus XP");
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);p.getRandom().setSeed(555);int before=p.totalExperience;for(int i=0;i<4096;i++){p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),1).playerTouch(p);}
        t.assertTrue(Math.abs((p.totalExperience-before)/4096.0-1.25)<.03,"small native orbs retain expected wisdom bonus without recursion");t.succeed();
    }
    @GameTest(template="empty") public static void workerActualDepthsInNativeNether(GameTestHelper t){
        var level=t.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);t.assertTrue(level!=null,"native Nether test dimension exists");var pos=new net.minecraft.core.BlockPos(0,8,0);var ore=pos.offset(2,0,0);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=0;y<3;y++)level.setBlockAndUpdate(pos.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos.below(),net.minecraft.world.level.block.Blocks.NETHERRACK.defaultBlockState());var state=net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState();level.setBlockAndUpdate(ore,state);
        t.assertTrue(ore.getY()<=level.getSeaLevel()-16&&!level.canSeeSky(ore.above()),"native noise-generated Nether meets Depths depth and sky conditions");
        var p=new ServerPlayer(level.getServer(),level,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"DepthsProbe"),ClientInformation.createDefault());p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.moveTo(pos.getBottomCenter());p.setNoGravity(true);var pick=new ItemStack(Items.DIAMOND_PICKAXE);pick.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY),5);p.setItemSlot(EquipmentSlot.MAINHAND,pick);for(int i=0;i<61;i++){p.tick();p.doTick();}
        var combinations=List.of(List.of("mining_1","depths_iii"),List.of("mining_2","depths_iii"),List.of("mastery_iv","depths_iii"),List.of("mining_2","depths_iii","mastery_iv"));
        for(int i=0;i<combinations.size();i++){
            org.slavicmyths.item.ItemState.runes(pick,4,combinations.get(i));equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);p.setOnGround(true);double factor=i<2?1.30:1.35;near(t,p.getDigSpeed(state,ore),34*factor,"actual Depths native multiplicative cap");
            equip(p,"ring",0,new ItemStack(item("worker_ring")));equip(p,"ring",1,new ItemStack(org.slavicmyths.content.accessories.industry.IndustryAccessories.RING.get()));p.setOnGround(true);near(t,p.getDigSpeed(state,ore),34*factor*1.25*1.12,"actual Depths cap with worker and prospector");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void workerActualWaterFlightAndRuneCaps(GameTestHelper t){
        var p=player(t);var pos=p.blockPosition();var ore=pos.offset(4,0,0);var state=net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState();t.getLevel().setBlockAndUpdate(ore,state);
        t.assertTrue(ore.getY()>t.getLevel().getSeaLevel()-16||t.getLevel().canSeeSky(ore.above()),"native surface fixture does not satisfy Depths condition");
        var pick=new ItemStack(Items.DIAMOND_PICKAXE);pick.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY),5);p.setItemSlot(EquipmentSlot.MAINHAND,pick);
        var combinations=List.of(List.of("mining_1","depths_iii"),List.of("mining_2","depths_iii"),List.of("mastery_iv","depths_iii"),List.of("mining_2","depths_iii","mastery_iv"));
        for(boolean water:new boolean[]{false,true})for(boolean ground:new boolean[]{false,true})for(int runes=0;runes<combinations.size();runes++){
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=-1;y<=2;y++)t.getLevel().setBlockAndUpdate(pos.offset(x,y,z),(water?net.minecraft.world.level.block.Blocks.WATER:net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
            p.moveTo(pos.getCenter());org.slavicmyths.item.ItemState.runes(pick,4,combinations.get(runes));equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);p.tick();p.doTick();p.setOnGround(ground);
            t.assertTrue(p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)==water,"native eye fluid status matches water fixture");double vanilla=34*(water?.2:1)*(ground?1:.2);double runeFactor=new double[]{1.10,1.20,1.25,1.35}[runes];near(t,p.getDigSpeed(state,ore),vanilla*runeFactor,"native surface rune cap without jewelry");
            equip(p,"ring",0,new ItemStack(item("worker_ring")));equip(p,"ring",1,new ItemStack(org.slavicmyths.content.accessories.industry.IndustryAccessories.RING.get()));p.setOnGround(ground);near(t,p.getDigSpeed(state,ore),vanilla*runeFactor*1.25*1.12,"native water/flight/rune cap and both accessory multipliers");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void workerActualOreLootEnchantmentsAndTier(GameTestHelper t){
        var p=player(t);var pos=p.blockPosition().offset(2,0,0);var enchantments=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        for(int mode=0;mode<4;mode++){
            var counts=new ArrayList<Map<Item,Integer>>();
            for(int equipped=0;equipped<2;equipped++){
                equip(p,"ring",0,equipped==0?ItemStack.EMPTY:new ItemStack(item("worker_ring")));var pick=new ItemStack(mode==3?Items.WOODEN_PICKAXE:Items.IRON_PICKAXE);if(mode==1)pick.enchant(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE),3);if(mode==2)pick.enchant(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH),1);p.setItemSlot(EquipmentSlot.MAINHAND,pick);p.tick();p.doTick();t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState());t.getLevel().getRandom().setSeed(555);t.getLevel().getRandomSequence(ResourceLocation.parse("minecraft:blocks/diamond_ore")).setSeed(555);p.getRandom().setSeed(555);t.assertTrue(p.gameMode.destroyBlock(pos),"native survival ore break succeeds");
                var map=new HashMap<Item,Integer>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(pos).inflate(2))){map.merge(drop.getItem().getItem(),drop.getItem().getCount(),Integer::sum);drop.discard();}counts.add(map);
            }
            t.assertTrue(counts.get(0).equals(counts.get(1)),"worker does not alter native Fortune/Silk/incorrect-tier loot mode "+mode);if(mode==3)t.assertTrue(counts.get(0).isEmpty(),"incorrect native tool tier cannot harvest diamond ore");else if(mode==2)near(t,counts.get(0).getOrDefault(Items.DIAMOND_ORE,0),1,"native Silk Touch retains ore block");else t.assertTrue(counts.get(0).getOrDefault(Items.DIAMOND,0)>0,"correct native tool harvests diamonds");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void workerActualEnchantmentsAndEffects(GameTestHelper t){
        var p=player(t);var blocks=List.of(net.minecraft.world.level.block.Blocks.STONE,net.minecraft.world.level.block.Blocks.OAK_LOG,net.minecraft.world.level.block.Blocks.DIRT,net.minecraft.world.level.block.Blocks.HAY_BLOCK);
        var tools=new ArrayList<Item>(List.of(Items.IRON_PICKAXE,Items.IRON_AXE,Items.IRON_SHOVEL,Items.IRON_HOE,Items.WOODEN_PICKAXE,Items.STICK));
        for(var candidate:BuiltInRegistries.ITEM)if(BuiltInRegistries.ITEM.getKey(candidate).getNamespace().equals("slavicmyths")&&org.slavicmyths.content.accessories.PeacefulAccessories.workingTool(new ItemStack(candidate)))tools.add(candidate);
        var efficiency=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
        for(var type:tools)for(var block:blocks)for(int enchant:new int[]{0,1,5})for(int effect=0;effect<4;effect++){
            var tool=new ItemStack(type);if(enchant>0&&type!=Items.STICK)tool.enchant(efficiency,enchant);p.setItemSlot(EquipmentSlot.MAINHAND,tool);p.removeAllEffects();
            if(effect>0)p.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect==3?net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN:net.minecraft.world.effect.MobEffects.DIG_SPEED,200,effect==2?1:0));
            equip(p,"ring",0,ItemStack.EMPTY);p.setOnGround(true);double base=p.getDestroySpeed(block.defaultBlockState());
            equip(p,"ring",0,new ItemStack(item("worker_ring")));p.setOnGround(true);double factor=org.slavicmyths.content.accessories.PeacefulAccessories.workingTool(tool)&&tool.getDestroySpeed(block.defaultBlockState())>1?1.25:1;
            near(t,p.getDestroySpeed(block.defaultBlockState()),base*factor,"native tool enchant/effect mining "+type+" "+block+" "+enchant+" "+effect);
        }
        p.removeAllEffects();var pick=new ItemStack(Items.DIAMOND_PICKAXE);pick.enchant(efficiency,5);p.setItemSlot(EquipmentSlot.MAINHAND,pick);p.tick();p.doTick();p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SPEED,200,1));p.setOnGround(true);
        near(t,p.getDestroySpeed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()),59.5,"actual Efficiency V Haste II worker formula");
        equip(p,"ring",1,new ItemStack(org.slavicmyths.content.accessories.industry.IndustryAccessories.RING.get()));p.setOnGround(true);near(t,p.getDestroySpeed(net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState()),66.64,"actual prospector and worker multiply");
        org.slavicmyths.item.ItemState.runes(pick,4,List.of("mining_1","mining_2","mastery_iv"));p.setOnGround(true);near(t,p.getDestroySpeed(net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState()),89.964,"actual combined mining rune cap");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200) public static void defenderActualBanditRaidVictory(GameTestHelper t)throws Exception{
        var p=player(t);p.moveTo(p.position().add(300,0,300));t.getLevel().addNewPlayer(p);
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var raids=org.slavicmyths.military.BanditRaids.get(t.getLevel());var anchor=p.blockPosition();
        var forced=new HashSet<Long>();for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){int cx=(anchor.getX()>>4)+x,cz=(anchor.getZ()>>4)+z;long key=net.minecraft.world.level.ChunkPos.asLong(cx,cz);if(!t.getLevel().getForcedChunks().contains(key)){t.getLevel().setChunkForced(cx,cz,true);forced.add(key);}t.getLevel().getChunk(cx,cz);}
        t.runAfterDelay(5,()->{try{
            t.getLevel().setBlockAndUpdate(anchor,org.slavicmyths.military.Military.TABLE.get().defaultBlockState());
            var offers=org.slavicmyths.military.MilitaryQuests.available(p,anchor);
            var first=offers.stream().filter(q->q.getString("Id").equals("bandit_threat")).findFirst().orElseThrow();
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,first.getString("Key"),0),"accept prerequisite quest for native raid reward");
            for(int i=0;i<first.getInt("Amount");i++){var bandit=org.slavicmyths.registry.ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());bandit.moveTo(p.position());bandit.hurt(p.damageSources().playerAttack(p),10000);}
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,first.getString("Key"),2),"claim native prerequisite quest");
            var defend=offers.stream().filter(q->q.getString("Id").equals("defend_settlement")).findFirst().orElseThrow();
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),0),"accept native defend quest");
            t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),2),"defend cannot claim before victory");
            for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)t.getLevel().getChunk((anchor.getX()>>4)+x,(anchor.getZ()>>4)+z);
            var spawned=startActualBanditRaid(t,raids,anchor);
            var raid=raids.inspect(anchor);var attackers=raid.getList("Attackers",10);t.assertTrue(attackers.size()>=3,"actual native raiders exist");
            near(t,p.getInventory().countItem(item("defender_amulet")),0,"starting raid does not grant victory reward");
            for(var tag:attackers){var id=((net.minecraft.nbt.CompoundTag)tag).getUUID("Id");var mob=spawned.stream().filter(entity->entity.getUUID().equals(id)).findFirst().orElseThrow();t.assertTrue(mob.level()==t.getLevel()&&!mob.isRemoved(),"actual bandit entity");mob.setInvulnerable(false);((LivingEntity)mob).invulnerableTime=0;mob.hurt(p.damageSources().playerAttack(p),10000);t.assertTrue(!mob.isAlive(),"native raider killed");}
            t.assertTrue(raids.inspect(anchor).getString("EndReason").equals("VICTORY"),"native bandit raid finalizes victory");
            near(t,p.getInventory().countItem(item("defender_amulet")),1,"native bandit victory grants one defender");raids.tick(t.getLevel());near(t,p.getInventory().countItem(item("defender_amulet")),1,"repeated raid tick does not duplicate reward");
            t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),2),"native bandit victory completes defend quest");near(t,p.getInventory().countItem(item("voivode_belt")),1,"native second quest grants voivode after companion");t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,anchor,defend.getString("Key"),2),"second quest cannot claim twice");t.succeed();
        }finally{players.remove(p.getUUID());t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);for(long key:forced){var chunk=new net.minecraft.world.level.ChunkPos(key);t.getLevel().setChunkForced(chunk.x,chunk.z,false);}}});
    }
    @GameTest(template="empty") public static void militiaActualQuestClaim(GameTestHelper t){
        var p=player(t);var table=p.blockPosition();t.getLevel().setBlockAndUpdate(table,org.slavicmyths.military.Military.TABLE.get().defaultBlockState());
        var menu=new org.slavicmyths.military.MilitaryMenu(85,p.getInventory(),table);p.containerMenu=menu;t.assertTrue(menu.stillValid(p),"native military menu valid");
        var offered=org.slavicmyths.military.MilitaryQuests.available(p,table);var quest=offered.stream().filter(q->q.getString("Id").equals("bandit_threat")).findFirst().orElseThrow();String key=quest.getString("Key");
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,table,key,0),"accept actual board offer");
        t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,table,key,2),"unfinished quest cannot claim belt");
        var snapshot=org.slavicmyths.military.MilitaryQuests.snapshot(p,table);t.assertTrue(snapshot.getList("Quests",10).stream().anyMatch(tag->((net.minecraft.nbt.CompoundTag)tag).getString("Key").equals(key)),"quest server preview exists");
        for(int i=0;i<quest.getInt("Amount");i++){var bandit=org.slavicmyths.registry.ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());bandit.moveTo(p.position());bandit.hurt(p.damageSources().playerAttack(p),10000);t.assertTrue(!bandit.isAlive(),"actual quest bandit killed");}
        var accepted=org.slavicmyths.military.MilitaryQuests.accepted(p,key);near(t,accepted.getInt("Progress"),quest.getInt("Amount"),"native kills credit accepted quest");
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.action(p,table,key,2),"native quest claim succeeds");
        near(t,p.getInventory().countItem(item("loyal_companion_belt")),1,"native claim grants companion belt");near(t,p.getInventory().countItem(item("ancient_coin")),8,"original coin reward preserved");near(t,p.getInventory().countItem(Items.ARROW),12,"original arrow reward preserved");
        t.assertTrue(!org.slavicmyths.military.MilitaryQuests.action(p,table,key,2),"repeat native claim rejected");near(t,p.getInventory().countItem(item("loyal_companion_belt")),1,"repeat claim no belt duplicate");p.containerMenu=p.inventoryMenu;t.succeed();
    }
    @GameTest(template="empty") public static void accessoryActualDeathAndNativeClone(GameTestHelper t){
        var rule=t.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY);boolean prior=rule.get();
        try{
            for(boolean keep:new boolean[]{false,true}){
                rule.set(keep,t.getLevel().getServer());var old=player(t);equip(old,"ring",0,new ItemStack(item("weapon_master_ring")));equip(old,"belt",0,new ItemStack(item("vitality_belt")));equip(old,"charm",0,new ItemStack(item("second_wind_charm")));org.slavicmyths.content.accessories.PeacefulAccessories.raidVictory(old);
                old.invulnerableTime=0;old.hurt(old.damageSources().generic(),10000);t.assertTrue(old.isAlive(),"native second wind triggers before clone fixture");long cooldown=org.slavicmyths.rpg.PathData.data(old).getLong("ExchangeAccessorySecondWind");t.assertTrue(cooldown>t.getLevel().getGameTime(),"native second wind stores real persistent cooldown");equip(old,"charm",0,ItemStack.EMPTY);old.invulnerableTime=0;old.hurt(old.damageSources().generic(),10000);t.assertTrue(old.isDeadOrDying(),"actual lethal native hit reaches death");
                var restored=new ServerPlayer(old.getServer(),old.serverLevel(),old.getGameProfile(),ClientInformation.createDefault());restored.connection=new Listener(restored);restored.moveTo(old.position());restored.setNoGravity(true);restored.restoreFrom(old,false);for(int i=0;i<61;i++){restored.tick();restored.doTick();}
                near(t,restored.getMaxHealth(),keep?26:20,"native clone reapplies only retained health accessory");near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),keep?5:4,"native clone has no orphan attack-speed modifier");t.assertTrue(org.slavicmyths.content.accessories.FolkAccessoryItem.equipped(restored,item("vitality_belt")).isEmpty()!=keep,"Curios native death/clone obeys keepInventory");
                near(t,org.slavicmyths.rpg.PathData.data(restored).getLong("ExchangeAccessorySecondWind"),cooldown,"native clone cannot reset second wind cooldown");t.assertTrue(org.slavicmyths.military.MilitaryQuests.state(restored).getBoolean("DefenderAccessoryGranted"),"native clone retains one-time raid reward flag");int rewards=restored.getInventory().countItem(item("defender_amulet"));org.slavicmyths.content.accessories.PeacefulAccessories.raidVictory(restored);near(t,restored.getInventory().countItem(item("defender_amulet")),rewards,"death and native clone cannot duplicate raid reward");
                equip(restored,"ring",0,ItemStack.EMPTY);equip(restored,"belt",0,ItemStack.EMPTY);near(t,restored.getMaxHealth(),20,"unequip after native clone removes retained health bonus");near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),4,"unequip after native clone removes retained attack-speed bonus");
            }
        }finally{rule.set(prior,t.getLevel().getServer());}t.succeed();
    }
    @GameTest(template="empty") public static void accessoryActualDimensionTransition(GameTestHelper t)throws Exception{
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE));equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));equip(p,"belt",0,new ItemStack(item("builder_belt")));equip(p,"charm",0,new ItemStack(item("second_wind_charm")));p.hurt(p.damageSources().generic(),10000);t.assertTrue(p.isAlive(),"native second wind establishes dimension-transfer cooldown");long cooldown=org.slavicmyths.rpg.PathData.data(p).getLong("ExchangeAccessorySecondWind");equip(p,"charm",0,ItemStack.EMPTY);
        var level=t.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);var pos=new net.minecraft.core.BlockPos(12,80,12);for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=0;y<3;y++)level.setBlockAndUpdate(pos.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos.below(),net.minecraft.world.level.block.Blocks.NETHERRACK.defaultBlockState());t.getLevel().addNewPlayer(p);
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        try{
            var moved=p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(level,pos.getBottomCenter(),Vec3.ZERO,0,0,net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));t.assertTrue(moved==p&&p.level()==level,"native player dimension transition completed");for(int i=0;i<61;i++){p.tick();p.doTick();}
            t.assertTrue(!org.slavicmyths.content.accessories.FolkAccessoryItem.equipped(p,item("weapon_master_ring")).isEmpty(),"native dimension transfer retains Curios equipment");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),5,"dimension transfer does not stack attack-speed bonus");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),5.5,"dimension transfer retains one placement range bonus");near(t,org.slavicmyths.rpg.PathData.data(p).getLong("ExchangeAccessorySecondWind"),cooldown,"dimension transfer preserves global second-wind deadline");
            equip(p,"ring",0,ItemStack.EMPTY);equip(p,"belt",0,ItemStack.EMPTY);near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),4,"unequip after dimension transfer removes attack speed");near(t,p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),4.5,"unequip after dimension transfer removes placement reach");t.succeed();
        }finally{players.remove(p.getUUID());p.serverLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
    @GameTest(template="empty") public static void accessoryActualPlayerSaveReload(GameTestHelper t){
        var original=player(t);original.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE));equip(original,"ring",0,new ItemStack(item("weapon_master_ring")));equip(original,"belt",0,new ItemStack(item("builder_belt")));
        double health=original.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),reach=original.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE);
        t.assertTrue(health>4&&reach>4.5,"equipped native attributes before player save");
        var saved=original.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=player(t);restored.load(saved);
        for(int i=0;i<80;i++){restored.tick();restored.doTick();}
        t.assertTrue(!org.slavicmyths.content.accessories.FolkAccessoryItem.equipped(restored,item("weapon_master_ring")).isEmpty(),"native player save reload retains Curios ring");
        near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),health,"player reload does not stack attack speed modifier");near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),reach,"player reload does not stack reach modifier");
        equip(restored,"ring",0,ItemStack.EMPTY);equip(restored,"belt",0,ItemStack.EMPTY);
        near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),4,"unequip after reload clears attack speed modifier");near(t,restored.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),4.5,"unequip after reload clears reach modifier");
        var empty=restored.saveWithoutId(new net.minecraft.nbt.CompoundTag());var again=player(t);again.load(empty);for(int i=0;i<80;i++){again.tick();again.doTick();}
        near(t,again.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED),4,"next native save load retains no attack speed bonus");near(t,again.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE),4.5,"next native save load retains no reach bonus");t.succeed();
    }
    @GameTest(template="empty") public static void peacefulActualVillagerSalesAndRestock(GameTestHelper t){
        var p=player(t);var cases=Map.ofEntries(Map.entry("minecraft:librarian",List.of("wisdom_ring")),Map.entry("minecraft:toolsmith",List.of("worker_ring")),Map.entry("minecraft:armorer",List.of("craftsman_belt")),Map.entry("minecraft:cleric",List.of("alchemist_headband")),Map.entry("minecraft:mason",List.of("builder_belt")),Map.entry("minecraft:fisherman",List.of("fisher_necklace")),Map.entry("minecraft:shepherd",List.of("herder_necklace")),Map.entry("minecraft:butcher",List.of("butcher_amulet","cook_charm")),Map.entry("slavicmyths:herder",List.of("herder_necklace")),Map.entry("slavicmyths:cook",List.of("cook_charm")));
        // GameTest enables every feature flag; select standard survival features temporarily.
        var world=t.getLevel().getServer().getWorldData();var config=world.getDataConfiguration();
        world.setDataConfiguration(new net.minecraft.world.level.WorldDataConfiguration(config.dataPacks(),net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
        try {
        for(var entry:cases.entrySet()){
            var found=new HashSet<String>();
            for(int seed=0;seed<512&&!found.containsAll(entry.getValue());seed++){
                var v=EntityType.VILLAGER.create(t.getLevel());v.setVillagerData(v.getVillagerData().setProfession(BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse(entry.getKey()))).setLevel(3));v.getRandom().setSeed(seed*0x9E3779B97F4A7C15L);
                for(int index=0;index<v.getOffers().size();index++){
                    var offer=v.getOffers().get(index);String id=BuiltInRegistries.ITEM.getKey(offer.getResult().getItem()).getPath();
                    if(entry.getValue().contains(id)&&found.add(id)){actualAccessoryTrade(t,p,v,index,id);v.restock();t.assertTrue(!offer.isOutOfStock(),"native villager restock restores accessory stock "+id);}
                }
            }
            t.assertTrue(found.containsAll(entry.getValue()),"all approved sales reachable in native profession offers "+entry.getKey()+" pool="+java.util.Arrays.toString(net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse(entry.getKey()))).get(3))+" experimental="+t.getLevel().enabledFeatures().contains(net.minecraft.world.flag.FeatureFlags.TRADE_REBALANCE));
        }
        boolean found=false;for(int seed=0;seed<512&&!found;seed++){
            var v=EntityType.WANDERING_TRADER.create(t.getLevel());v.getRandom().setSeed(seed*0x9E3779B97F4A7C15L);for(int index=0;index<v.getOffers().size();index++)if(v.getOffers().get(index).getResult().is(item("merchant_charm"))){actualAccessoryTrade(t,p,v,index,"merchant_charm");found=true;break;}
        }
        t.assertTrue(found,"wandering trader actually sells merchant charm");
        }finally{world.setDataConfiguration(config);}t.succeed();
    }
    @GameTest(template="empty") public static void defenderNotGrantedByAdvancementAlone(GameTestHelper t){
        var p=player(t);var advancement=p.getServer().getAdvancements().get(ResourceLocation.parse("minecraft:adventure/hero_of_the_village"));
        for(var criterion:advancement.value().criteria().keySet())p.getAdvancements().award(advancement,criterion);
        near(t,p.getInventory().countItem(item("defender_amulet")),0,"advancement grant without actual raid victory must not award defender");t.succeed();
    }
    @GameTest(template="empty") public static void defenderActualRaidFullInventoryAndRepeat(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);for(int slot=0;slot<36;slot++)p.getInventory().setItem(slot,new ItemStack(Items.DIRT,64));t.assertTrue(!p.hasPermissions(2),"raid reward recipient has no operator permissions");var center=p.blockPosition();var poi=t.getLevel().getPoiManager();var home=t.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE).getHolderOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME);poi.add(center,home);poi.take(h->h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),(h,pos)->pos.equals(center),center,1);
        var saved=new net.minecraft.nbt.CompoundTag();saved.putInt("Id",23456);saved.putBoolean("Started",true);saved.putBoolean("Active",true);saved.putInt("GroupsSpawned",1);saved.putInt("NumGroups",1);saved.putInt("PostRaidTicks",40);saved.putInt("CX",center.getX());saved.putInt("CY",center.getY());saved.putInt("CZ",center.getZ());saved.putString("Status","ongoing");var raid=new net.minecraft.world.entity.raid.Raid(t.getLevel(),saved);var raider=EntityType.PILLAGER.create(t.getLevel());raid.joinRaid(1,raider,center.offset(3,0,0),false);raider.hurt(p.damageSources().playerAttack(p),1000);
        t.runAfterDelay(2,()->{
            var gifts=new ArrayList<net.minecraft.world.entity.item.ItemEntity>();java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> observe=event->{if(event.getLevel()==t.getLevel()&&event.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity item&&item.getItem().is(item("defender_amulet")))gifts.add(item);};net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,observe);
            try{
                raid.tick();t.assertTrue(raid.isVictory(),"native full-inventory raid reaches victory");near(t,p.getInventory().countItem(item("defender_amulet")),0,"full native inventory retains no hidden reward copy");t.assertTrue(gifts.size()==1&&!gifts.get(0).isRemoved()&&gifts.get(0).getItem().getCount()==1,"native victory drops exactly one real reward for full inventory");t.assertTrue(org.slavicmyths.military.MilitaryQuests.state(p).getBoolean("DefenderAccessoryGranted"),"full inventory still records one-time reward delivery");
                saved.putInt("Id",23457);var repeat=new net.minecraft.world.entity.raid.Raid(t.getLevel(),saved);try{var next=EntityType.PILLAGER.create(t.getLevel());repeat.joinRaid(1,next,center.offset(4,0,0),false);next.hurt(p.damageSources().playerAttack(p),1000);repeat.tick();t.assertTrue(repeat.isVictory(),"second actual native raid also wins");t.assertTrue(gifts.size()==1,"repeat native victory cannot duplicate full-inventory reward");}finally{repeat.stop();}t.succeed();
            }finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(observe);raid.stop();poi.remove(center);t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void defenderActualRaidVictoryAfterPriorAdvancement(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);var advancement=p.getServer().getAdvancements().get(ResourceLocation.parse("minecraft:adventure/hero_of_the_village"));
        for(var criterion:advancement.value().criteria().keySet())p.getAdvancements().award(advancement,criterion);
        p.getInventory().clearContent();org.slavicmyths.military.MilitaryQuests.state(p).remove("DefenderAccessoryGranted");
        var center=p.blockPosition();var poi=t.getLevel().getPoiManager();var home=t.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE).getHolderOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME);
        poi.add(center,home);t.assertTrue(poi.take(h->h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),(h,pos)->pos.equals(center),center,1).isPresent(),"occupied native village point");
        t.assertTrue(t.getLevel().isVillage(center),"raid fixture is a native village");
        var saved=new net.minecraft.nbt.CompoundTag();saved.putInt("Id",12345);saved.putBoolean("Started",true);saved.putBoolean("Active",true);saved.putInt("GroupsSpawned",1);saved.putInt("NumGroups",1);saved.putInt("PostRaidTicks",40);saved.putInt("CX",center.getX());saved.putInt("CY",center.getY());saved.putInt("CZ",center.getZ());saved.putString("Status","ongoing");
        var raid=new net.minecraft.world.entity.raid.Raid(t.getLevel(),saved);var raider=EntityType.PILLAGER.create(t.getLevel());raid.joinRaid(1,raider,center.offset(3,0,0),false);raider.hurt(p.damageSources().playerAttack(p),1000);
        t.runAfterDelay(2,()->{
            try{raid.tick();t.assertTrue(raid.isVictory(),"native raid reaches victory after last raider death");near(t,p.getInventory().countItem(item("defender_amulet")),1,"actual victory rewards player with preexisting advancement");raid.tick();near(t,p.getInventory().countItem(item("defender_amulet")),1,"victory reward remains one time");t.succeed();}
            finally{raid.stop();poi.remove(center);t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void classActualWardAndUltimateRetry(GameTestHelper t){
        var p=player(t);var state=org.slavicmyths.rpg.classes.ClassState.data(p);state.putString("Base","vedun");state.putInt("Level",40);state.putString("Active0","ward");var ranks=new net.minecraft.nbt.CompoundTag();ranks.putInt("ward",1);state.put("Ranks",ranks);
        equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        t.assertTrue(org.slavicmyths.rpg.classes.ClassRuntime.activate(p,0),"native class ward activates");t.assertTrue(p.getAbsorptionAmount()>0,"actual ward protection applied");
        near(t,org.slavicmyths.rpg.classes.ClassState.remaining(p,"ward"),Math.ceil(org.slavicmyths.rpg.classes.ClassBalance.cooldown(state,"ward",1)*.75),"actual class ward cooldown shortened");
        state.putString("First","volhv");state.putString("Second","oberezhnik");state.putString("Third","khranitel_kruga");var trials=new net.minecraft.nbt.CompoundTag();trials.putBoolean("oberezhnikDone",true);state.put("Trials",trials);
        equip(p,"ring",0,new ItemStack(item("timeless_ring")));long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        try{
            p.getRandom().setSeed(seed);t.assertTrue(org.slavicmyths.rpg.classes.ClassUltimateRuntime.activate(p),"native ultimate activates");near(t,org.slavicmyths.rpg.classes.ClassState.remaining(p,"sacred_circle"),0,"ultimate grants one immediate retry");
            p.getRandom().setSeed(seed);t.assertTrue(org.slavicmyths.rpg.classes.ClassUltimateRuntime.activate(p),"native ultimate retry activates");near(t,org.slavicmyths.rpg.classes.ClassState.remaining(p,"sacred_circle"),1650,"ultimate retry restores shortened cooldown");
            t.assertTrue(!org.slavicmyths.rpg.classes.ClassUltimateRuntime.activate(p),"ultimate cannot infinitely reset itself");t.succeed();
        }finally{org.slavicmyths.rpg.classes.ClassUltimateRuntime.clear(p);}
    }
    @GameTest(template="empty") public static void winterActualStaffFormCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(item("ice_queen_spear_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        var handler=(org.slavicmyths.combat.WeaponInputHandler)held.getItem();handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK);
        t.assertTrue(org.slavicmyths.content.weapons.winter.WinterLegendItem.staffMode(held),"native queen weapon switches to staff form");
        near(t,org.slavicmyths.rpg.PathData.data(p).getLong("CD_winter_mode")-p.getServer().overworld().getGameTime(),10,"mode switch delay remains unchanged");
        handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK);
        near(t,org.slavicmyths.rpg.PathData.data(p).getLong("CD_winter_staff_0")-p.getServer().overworld().getGameTime(),9,"native winter staff shot uses spellcaster cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void winterActualPhysicalSkillCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(item("absolute_silence_sword"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));
        var handler=(org.slavicmyths.combat.WeaponInputHandler)held.getItem();handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK);
        t.assertTrue(!org.slavicmyths.rpg.PathData.data(p).contains("CD_winter_silence_0"),"ordinary melee does not create active skill cooldown");
        handler.onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK);
        near(t,org.slavicmyths.rpg.PathData.data(p).getLong("CD_winter_silence_1")-p.getServer().overworld().getGameTime(),102,"native winter physical skill uses weapon master cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void timelessDoesNotResetScythePassive(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.karachun.NightContent.SCYTHE.get()));equip(p,"ring",0,new ItemStack(item("timeless_ring")));p.setHealth(5);
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;p.getRandom().setSeed(seed);
        var cow=EntityType.COW.create(t.getLevel());org.slavicmyths.karachun.NightCombat.damage(p,cow,p.getMainHandItem(),1);
        near(t,org.slavicmyths.karachun.NightLedger.get(p.serverLevel()).player(p.getUUID()).getLong("LifeReady")-org.slavicmyths.karachun.NightCombat.now(p),org.slavicmyths.karachun.NightConfig.ticks("lifeCooldown"),"passive life steal cooldown unchanged by timeless");
        t.assertTrue(!org.slavicmyths.rpg.PathData.data(p).contains("ExchangeAccessoryRetry_night_scythe_LifeReady"),"passive does not consume retry chance");t.succeed();
    }
    @GameTest(template="empty") public static void timelessDoesNotResetCrownAccessory(GameTestHelper t){
        var p=player(t);equip(p,"head",0,new ItemStack(item("ice_crown")));equip(p,"ring",0,new ItemStack(item("timeless_ring")));
        var floor=p.blockPosition().below();for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;p.getRandom().setSeed(seed);
        t.assertTrue(org.slavicmyths.morozko.FrostSkills.crown(p),"native crown ability succeeds");
        near(t,org.slavicmyths.morozko.FrostSkills.data(p).getLong("CrownReady")-org.slavicmyths.morozko.FrostSkills.now(p),org.slavicmyths.morozko.FrostRules.MIRROR_CD,"crown accessory cooldown is not a weapon skill cooldown");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100) public static void commanderActualVelesGuardian(GameTestHelper t)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var held=new ItemStack(item("veles_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);var floor=p.blockPosition().below();for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        t.assertTrue(held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"native Veles guardian summoned without cooldown accessories");
        near(t,p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getLong("SlavicGuardianReady")-org.slavicmyths.artifact.ArtifactEvents.now(t.getLevel()),2400,"Veles baseline cooldown unchanged without accessory");
        net.minecraft.world.entity.Mob[] guardian=new net.minecraft.world.entity.Mob[1];double[] base=new double[1];
        t.runAfterDelay(2,()->{
            var group=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(16),e->e.getPersistentData().hasUUID("SlavicGuardianOwner")&&p.getUUID().equals(e.getPersistentData().getUUID("SlavicGuardianOwner")));
            t.assertTrue(group.size()==1,"one real Veles guardian");guardian[0]=group.get(0);guardian[0].setNoAi(true);base[0]=guardian[0].getMaxHealth();guardian[0].setHealth((float)(base[0]*.5));equip(p,"belt",0,new ItemStack(item("commander_belt")));
        });
        t.runAfterDelay(24,()->{
            try{near(t,guardian[0].getMaxHealth(),base[0]*1.3,"commander recognizes actual Veles guardian owner");near(t,guardian[0].getHealth(),base[0]*.65,"actual guardian health fraction preserved");t.succeed();}
            finally{players.remove(p.getUUID());if(guardian[0]!=null)guardian[0].discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void stormActualStaffCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(item("storm_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        t.assertTrue(held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"actual storm pulse cast");
        for(int i=0;i<24;i++)p.getCooldowns().tick();t.assertTrue(!p.getCooldowns().isOnCooldown(held.getItem()),"spellcaster reduces native storm pulse cooldown to twenty four ticks");t.succeed();
    }
    @GameTest(template="empty") public static void znakharRegisteredRecipesAndContainers(GameTestHelper t){
        var recipes=org.slavicmyths.znakharstvo.ZnakharRecipes.all();
        t.assertTrue(recipes.size()>=104,"all existing recipe variants retained");
        for(var recipe:recipes){
            t.assertTrue(org.slavicmyths.znakharstvo.ZnakharRecipes.valid(recipe),"unregistered ingredient or result: "+recipe.id());
            t.assertTrue(recipe.input().stream().noneMatch(part->part.id().equals("minecraft:glass_bottle")),"legacy glass ingredient: "+recipe.id());
        }
        var p=player(t);var vessel=item("znakhar_clay_vessel");
        var dose=new ItemStack(item("znakhar_vitality_1_1"),2);
        p.setItemSlot(EquipmentSlot.MAINHAND,dose);
        dose.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        t.assertTrue(dose.getCount()==1,"one decoction consumed");
        t.assertTrue(p.getInventory().countItem(vessel)==1&&p.getInventory().countItem(Items.GLASS_BOTTLE)==0,"only empty clay vessel returned");
        dose.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        t.assertTrue(dose.getCount()==1&&p.getInventory().countItem(vessel)==1,"cooldown cannot generate another vessel");
        var doll=new ItemStack(item("znakhar_doll_bound"));
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,doll,n->n.putUUID("ZnakharSample",UUID.randomUUID()));
        var compound=new ItemStack(item("znakhar_ritual_weakness"),2);
        p.setItemSlot(EquipmentSlot.MAINHAND,compound);p.setItemSlot(EquipmentSlot.OFFHAND,doll);
        compound.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        t.assertTrue(compound.getCount()==1&&p.getInventory().countItem(item("cloth_bag"))==1,"one ritual compound consumed and cloth bag returned");
        compound.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        t.assertTrue(compound.getCount()==1&&p.getInventory().countItem(item("cloth_bag"))==1&&p.getInventory().countItem(Items.GLASS_BOTTLE)==0,"loaded doll cannot generate extra containers");
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=240) public static void znakharActualClayPress(GameTestHelper t){
        var p=player(t);var level=t.getLevel();var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
        var pos=t.absolutePos(new net.minecraft.core.BlockPos(1,2,1));
        var block=BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","fruit_press"));
        level.setBlockAndUpdate(pos,block.defaultBlockState());
        var press=(org.slavicmyths.brewing.BrewTile)level.getBlockEntity(pos);
        t.assertTrue(press!=null,"real press block entity");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.GLASS_BOTTLE));
        press.interact(p,hand);
        t.assertTrue(p.getMainHandItem().is(Items.GLASS_BOTTLE)&&press.items.get(8).isEmpty(),"new glass cannot enter extract mode");
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item("znakhar_clay_vessel")));
        press.interact(p,hand);
        t.assertTrue(p.getMainHandItem().isEmpty()&&press.items.get(8).is(item("znakhar_clay_vessel")),"clay vessel accepted once");
        for(String herb:List.of("chamomile","yarrow","wild_aloe")){
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item(herb)));press.interact(p,hand);
            t.assertTrue(p.getMainHandItem().isEmpty(),"herb accepted: "+herb);
        }
        press.interact(p,hand);
        t.assertTrue(press.total==160&&press.pending.is(item("znakhar_healing_extract"))&&press.items.get(8).isEmpty(),"press consumes vessel and starts real timer");
        t.runAfterDelay(165,()->{
            t.assertTrue(press.total==0&&press.items.get(1).is(item("znakhar_healing_extract")),"native ticking completes extract");
            press.interact(p,hand);
            t.assertTrue(p.getInventory().countItem(item("znakhar_healing_extract"))==1,"extract collected once");
            t.succeed();
        });
    }
    @GameTest(template="empty") public static void znakharDollRejectsDisabledPvp(GameTestHelper t){
        var caster=player(t);var victim=player(t);var level=t.getLevel();var server=level.getServer();boolean old=server.isPvpAllowed();
        victim.moveTo(caster.position().add(2,0,0));level.addNewPlayer(victim);
        try{
            t.assertTrue(level.getEntity(victim.getUUID())==victim,"target loaded within ritual distance");
            server.setPvpAllowed(false);
            var doll=new ItemStack(item("znakhar_doll_bound"));
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,doll,n->{n.putUUID("ZnakharSample",victim.getUUID());n.putString("ZnakharRitualCharge","weakness");});
            caster.setItemSlot(EquipmentSlot.MAINHAND,doll);
            doll.getItem().use(level,caster,net.minecraft.world.InteractionHand.MAIN_HAND);
            t.assertTrue(!victim.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"disabled PvP cannot be bypassed by ritual");
            t.assertTrue(doll.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getString("ZnakharRitualCharge").equals("weakness"),"rejected cast keeps charge");
        }finally{server.setPvpAllowed(old);level.removePlayerImmediately(victim,Entity.RemovalReason.DISCARDED);}
        t.succeed();
    }
    @GameTest(template="empty") public static void znakharRescueDoesNotSpendOtherProtections(GameTestHelper t){
        var p=player(t);
        runeGear(p,EquipmentSlot.HEAD,Items.DIAMOND_HELMET,"trial_immortal");
        var jewel=new ItemStack(item("bath_ward"));
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,jewel,n->n.putString("ZnakharJewelryEffect","last_chance"));
        equip(p,"charm",0,jewel);
        var relic=new ItemStack(item("znakhar_relic_ghost"));p.getInventory().setItem(9,relic);
        var event=new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p,p.damageSources().generic());
        org.slavicmyths.znakharstvo.ZnakharRelics.rescue(event);
        t.assertTrue(event.isCanceled()&&relic.isEmpty(),"first rescue consumes its relic");
        float health=p.getHealth();
        org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelry.rescue(event);
        org.slavicmyths.content.runes.TrialRunes.rescue(event);
        near(t,p.getHealth(),health,"canceled death does not overwrite rescue health");
        t.assertTrue(org.slavicmyths.rpg.PathData.data(p).getLong("TrialImmortalUntil")==0,"armor rune cooldown not spent");
        t.assertTrue(p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getLong("ZnakharJewelryReady_last_chance")==0,"jewelry cooldown not spent");
        t.succeed();
    }

    @GameTest(template="empty") public static void znakharActualChargedHealingCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(org.slavicmyths.znakharstvo.ZnakharContent.item("staff_heal"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));p.setHealth(5);
        t.assertTrue(!held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"empty healing staff cannot cast");
        p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(org.slavicmyths.znakharstvo.ZnakharContent.item("charge_heal"),3));held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        t.assertTrue(p.getOffhandItem().isEmpty(),"native charging consumes refills");held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);near(t,p.getHealth(),11,"actual charged staff heals six HP");
        near(t,held.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getInt("SlavicZnakharCharges"),2,"successful healing consumes exactly one charge");
        for(int i=0;i<75;i++)p.getCooldowns().tick();t.assertTrue(!p.getCooldowns().isOnCooldown(held.getItem()),"spellcaster reduces successful healing cooldown to seventy five ticks");t.succeed();
    }
    @GameTest(template="empty") public static void velesActualSuccessfulSummonCooldown(GameTestHelper t)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var held=new ItemStack(item("veles_staff"));p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        var floor=p.blockPosition().below();for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        try{
            t.assertTrue(held.getItem().use(t.getLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(),"actual Veles summon succeeds");
            near(t,p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getLong("SlavicGuardianReady")-org.slavicmyths.artifact.ArtifactEvents.now(t.getLevel()),1800,"spellcaster reduces successful guardian summon cooldown");t.succeed();
        }finally{players.remove(p.getUUID());for(var mob:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(16),e->e.getPersistentData().hasUUID("SlavicGuardianOwner")&&p.getUUID().equals(e.getPersistentData().getUUID("SlavicGuardianOwner"))))mob.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    }
    @GameTest(template="empty") public static void marineActualStaffCooldown(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.content.weapons.marine.MarineWeapons.STAFF.get()));equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        org.slavicmyths.content.weapons.marine.MarineWeaponAbilities.staffShot(p);near(t,p.getPersistentData().getLong("MarineWeapon_staffShot")-p.level().getGameTime(),30,"actual marine staff shot spellcaster cooldown");
        t.assertTrue(org.slavicmyths.content.weapons.marine.MarineWeaponAbilities.bubble(p),"actual marine bubble cast");near(t,p.getPersistentData().getLong("MarineWeapon_bubble")-p.level().getGameTime(),300,"actual marine bubble spellcaster cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void morovoyActualStaffCooldown(GameTestHelper t){
        var p=player(t);var held=new ItemStack(org.slavicmyths.morovoy.MorovoyStaff.STAFF.get());p.setItemSlot(EquipmentSlot.MAINHAND,held);equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        ((org.slavicmyths.combat.WeaponInputHandler)held.getItem()).onWeaponAction(p,held,org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK);
        near(t,p.getPersistentData().getLong("MorStaff25_bolt")-p.level().getGameTime(),9,"actual Mor staff cast spellcaster cooldown");
        near(t,held.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getLong("MorStaff25_bolt"),p.getPersistentData().getLong("MorStaff25_bolt"),"Mor staff HUD deadline matches server");t.succeed();
    }
    @GameTest(template="empty") public static void nightActualActiveCooldown(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.karachun.NightContent.SCYTHE.get()));equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));p.setShiftKeyDown(true);
        org.slavicmyths.karachun.NightCombat.action(p,1);
        var data=org.slavicmyths.karachun.NightLedger.get(p.serverLevel()).player(p.getUUID());
        t.assertTrue(p.getPersistentData().contains(org.slavicmyths.karachun.NightCombat.KEY),"actual scythe active cast began");
        near(t,data.getLong("BreathReady")-org.slavicmyths.karachun.NightCombat.now(p),Math.ceil(org.slavicmyths.karachun.NightConfig.ticks("breathCooldown")*.85),"actual physical scythe cooldown uses weapon master");org.slavicmyths.karachun.NightCombat.cancel(p);t.succeed();
    }
    @GameTest(template="empty") public static void frostActualActiveCooldownAndTimelessRetry(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(org.slavicmyths.morozko.FrostContent.STAFF.get()));p.attackStrengthTicker=100;
        org.slavicmyths.morozko.FrostSkills.shoot(p);long now=org.slavicmyths.morozko.FrostSkills.now(p);var data=org.slavicmyths.morozko.FrostSkills.data(p);
        near(t,data.getLong("BoltReady")-now,16,"native frost cast baseline cooldown");
        equip(p,"head",0,new ItemStack(item("spellcaster_headband")));data.putLong("BoltReady",0);p.attackStrengthTicker=100;org.slavicmyths.morozko.FrostSkills.shoot(p);
        near(t,data.getLong("BoltReady")-now,12,"native frost cast uses spellcaster cooldown");
        equip(p,"ring",0,new ItemStack(item("timeless_ring")));long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        data.putLong("BoltReady",0);p.attackStrengthTicker=100;p.getRandom().setSeed(seed);org.slavicmyths.morozko.FrostSkills.shoot(p);
        near(t,data.getLong("BoltReady")-now,0,"native frost cast grants one retry");
        p.attackStrengthTicker=100;p.getRandom().setSeed(seed);org.slavicmyths.morozko.FrostSkills.shoot(p);near(t,data.getLong("BoltReady")-now,12,"native second cast cannot recursively reset cooldown");
        p.setShiftKeyDown(true);org.slavicmyths.morozko.FrostSkills.action(p,1);t.assertTrue(!data.contains("IcicleReady"),"failed no-target skill does not commit cooldown");t.succeed();
    }
    @GameTest(template="empty") public static void guardianActualShieldHealingAndCooldown(GameTestHelper t){
        var p=player(t);equip(p,"head",0,new ItemStack(item("guardian_headband")));p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        var attacker=EntityType.ZOMBIE.create(t.getLevel());attacker.moveTo(p.position().add(0,0,3));p.setYRot(0);p.setXRot(0);p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
        for(int i=0;i<6;i++){p.tick();p.doTick();}
        t.assertTrue(p.isBlocking(),"native shield is actively blocking");p.setHealth(10);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),10);
        near(t,p.getHealth(),14,"actual hostile shield block heals four HP");
        p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),10);near(t,p.getHealth(),14,"shield heal respects cooldown");
        p.stopUsingItem();p.setHealth(10);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),2);near(t,p.getHealth(),8,"holding shield without blocking does not heal");t.succeed();
    }
    @GameTest(template="empty") public static void morokActualBlinkAndSingleCounter(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));equip(p,"charm",0,new ItemStack(item("morok_cloak")));
        var floor=p.blockPosition().below();for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var attacker=EntityType.ZOMBIE.create(t.getLevel());attacker.moveTo(p.position().add(0,0,3));attacker.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);var before=p.position();p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),2);
        t.assertTrue(p.position().distanceToSqr(before)>.1,"actual hostile hit blinks to safe ground");
        float full=attacker.getMaxHealth();attacker.setHealth(full);attacker.invulnerableTime=0;attacker.hurt(p.damageSources().playerAttack(p),2);near(t,full-attacker.getHealth(),3,"one actual melee counter gains fifty percent");
        attacker.setHealth(full);attacker.invulnerableTime=0;attacker.hurt(p.damageSources().playerAttack(p),2);near(t,full-attacker.getHealth(),2,"counter consumed once");
        before=p.position();p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(attacker),2);near(t,p.position().distanceToSqr(before),0,"blink cooldown prevents repeat teleport");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=160) public static void commanderActualSummonHealthAndDamage(GameTestHelper t)throws Exception{
        var p=player(t);var other=player(t);
        equip(p,"belt",0,new ItemStack(item("commander_belt")));
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());
        players.put(p.getUUID(),p);players.put(other.getUUID(),other);
        var ally=EntityType.HUSK.create(t.getLevel());var peer=EntityType.HUSK.create(t.getLevel());
        var enemy=EntityType.PILLAGER.create(t.getLevel());
        Runnable cleanup=()->{players.remove(p.getUUID());players.remove(other.getUUID());ally.discard();peer.discard();enemy.discard();};
        try{
            int i=0;
            for(var mob:List.of(ally,peer)){
                var owner=i==0?p:other;
                mob.setNoAi(true);mob.setNoGravity(true);mob.setPersistenceRequired();mob.moveTo(p.position().add(2,0,i*3));
                mob.setHealth(10);mob.getPersistentData().putUUID(org.slavicmyths.content.accessories.MilitiaAccessories.OWNER,owner.getUUID());mob.getPersistentData().putLong("MilitiaAccessoryUntil",t.getLevel().getGameTime()+5000);
                t.getLevel().getChunk(mob.blockPosition());t.assertTrue(t.getLevel().addFreshEntity(mob),"Commander ally spawn rejected");i++;
            }
            enemy.setNoAi(true);enemy.setNoGravity(true);enemy.setPersistenceRequired();enemy.moveTo(p.position().add(4,0,0));enemy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
            t.getLevel().getChunk(enemy.blockPosition());t.assertTrue(t.getLevel().addFreshEntity(enemy),"Commander damage target spawn rejected");
        }catch(RuntimeException|AssertionError failure){cleanup.run();throw failure;}
        t.runAfterDelay(35,()->{
            try{
                System.out.println("COMMANDER_PROBE applied ages="+ally.tickCount+"/"+peer.tickCount+" alive="+ally.isAlive()+"/"+peer.isAlive()+" hp="+ally.getMaxHealth()+"/"+peer.getMaxHealth());
                t.assertTrue(ally.isAlive()&&peer.isAlive()&&ally.tickCount>=20&&peer.tickCount>=20,"Commander fixture did not receive twenty native entity ticks");
                near(t,ally.getMaxHealth(),26,"commander increases owned summon maximum health");near(t,ally.getHealth(),13,"summon health fraction preserved");
                near(t,peer.getMaxHealth(),20,"unequipped other owner unaffected");near(t,peer.getHealth(),10,"unequipped other owner health");
                for(var attacker:List.of(ally,peer)){
                    enemy.setHealth(enemy.getMaxHealth());enemy.invulnerableTime=0;float hp=enemy.getHealth();
                    t.assertTrue(enemy.hurt(enemy.damageSources().mobAttack(attacker),2),"Commander damage probe rejected");
                    near(t,hp-enemy.getHealth(),attacker==ally?2.5:2,"commander damage owner isolation");
                }
            }catch(RuntimeException|AssertionError failure){cleanup.run();throw failure;}
        });
        t.runAfterDelay(65,()->{
            try{
                near(t,ally.getMaxHealth(),26,"repeated native refresh must not stack");near(t,ally.getHealth(),13,"repeated native refresh must not heal");
                equip(p,"belt",0,ItemStack.EMPTY);equip(other,"belt",0,new ItemStack(item("commander_belt")));
            }catch(RuntimeException|AssertionError failure){cleanup.run();throw failure;}
        });
        t.runAfterDelay(100,()->{
            try{
                System.out.println("COMMANDER_PROBE transferred ages="+ally.tickCount+"/"+peer.tickCount+" hp="+ally.getMaxHealth()+"/"+peer.getMaxHealth());
                t.assertTrue(ally.isAlive()&&peer.isAlive()&&ally.tickCount>=80&&peer.tickCount>=80,"Commander fixture stopped ticking");
                near(t,ally.getMaxHealth(),20,"commander removed from first summon");near(t,ally.getHealth(),10,"first summon health fraction on removal");
                near(t,peer.getMaxHealth(),26,"second owner now gains commander bonus");near(t,peer.getHealth(),13,"second summon health fraction on apply");
                equip(other,"belt",0,ItemStack.EMPTY);
            }catch(RuntimeException|AssertionError failure){cleanup.run();throw failure;}
        });
        t.runAfterDelay(135,()->{
            try{near(t,peer.getMaxHealth(),20,"second owner cleanup");near(t,peer.getHealth(),10,"second owner fraction on cleanup");near(t,ally.getMaxHealth(),20,"first owner remains clean");System.out.println("COMMANDER_PROBE PASS two owners, four native refresh checkpoints");t.succeed();}
            finally{cleanup.run();}
        });
    }
    @GameTest(template="empty") public static void suppressionActualSummonKillAndFollowup(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("suppression_charm")));
        var boss=org.slavicmyths.marinka.MarinkaContent.MARINKA.get().create(t.getLevel());boss.setNoAi(true);boss.setNoGravity(true);boss.moveTo(p.position().add(4,0,0));t.getLevel().addFreshEntity(boss);
        t.runAfterDelay(1,()->{
            try{
                boss.active=true;var summon=org.slavicmyths.marinka.MarinkaContent.TUR.get().create(t.getLevel());summon.boss=boss.getUUID();summon.setTarget(p);float full=summon.getMaxHealth();
                summon.hurt(p.damageSources().playerAttack(p),2);near(t,full-summon.getHealth(),3,"suppression actual hostile summon damage");
                var rescued=org.slavicmyths.marinka.MarinkaContent.TUR.get().create(t.getLevel());rescued.boss=boss.getUUID();rescued.setTarget(p);
                java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDeathEvent> cancel=event->{if(event.getEntity()==rescued){rescued.setHealth(1);event.setCanceled(true);}};
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);
                try{rescued.hurt(p.damageSources().playerAttack(p),100);}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);}
                t.assertTrue(p.getPersistentData().getLong("BossAccessorySuppression")==0,"canceled death does not grant suppression bonus");rescued.discard();
                summon.invulnerableTime=0;summon.hurt(p.damageSources().playerAttack(p),100);
                var cow=EntityType.COW.create(t.getLevel());full=cow.getMaxHealth();cow.hurt(p.damageSources().playerAttack(p),2);near(t,full-cow.getHealth(),2.4,"actual summon kill starts followup damage bonus");
                equip(p,"charm",0,ItemStack.EMPTY);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),2);near(t,full-cow.getHealth(),2,"removed suppression clears followup bonus");t.succeed();
            }finally{boss.discard();}
        });
    }
    @GameTest(template="empty") public static void elementsActualAlternationAndTargetBoundary(GameTestHelper t){
        var p=player(t);equip(p,"head",0,new ItemStack(item("three_elements_headband")));var cow=EntityType.COW.create(t.getLevel());float full=cow.getMaxHealth();
        var cold=org.slavicmyths.combat.MythDamageSources.caused("morozko_frost",p);var storm=new net.minecraft.world.damagesource.DamageSource(p.damageSources().lightningBolt().typeHolder(),p);
        cow.setHealth(full);cow.hurt(cold,2);near(t,full-cow.getHealth(),2,"first elemental hit is baseline");
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(storm,2);near(t,full-cow.getHealth(),2.8,"different element same target gains forty percent once");
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(storm,2);near(t,full-cow.getHealth(),2,"same element does not chain");
        var other=EntityType.COW.create(t.getLevel());other.hurt(cold,2);near(t,other.getMaxHealth()-other.getHealth(),2,"different target does not inherit elemental chain");
        equip(p,"head",0,ItemStack.EMPTY);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(storm,2);near(t,full-cow.getHealth(),2,"removed headband does not amplify");t.succeed();
    }
    @GameTest(template="empty") public static void bossActualPoisonAttributionAndCorruption(GameTestHelper t)throws Exception{
        var p=player(t);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var cow=EntityType.COW.create(t.getLevel());
        try{
            equip(p,"ring",0,new ItemStack(item("mor_blood_ring")));equip(p,"necklace",0,new ItemStack(item("corruption_necklace")));
            cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200),p);
            float full=cow.getMaxHealth();cow.setHealth(full);cow.hurt(p.damageSources().playerAttack(p),2);
            near(t,full-cow.getHealth(),2.2,"one harmful effect amplifies direct hit once");
            cow.setHealth(full);cow.invulnerableTime=0;cow.tick();
            near(t,full-cow.getHealth(),1.4,"native poison tick uses original owner without corruption recursion");
            equip(p,"ring",0,ItemStack.EMPTY);cow.removeAllEffects();cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200),p);cow.setHealth(full);cow.invulnerableTime=0;cow.tick();
            near(t,full-cow.getHealth(),1,"removed ring does not amplify native poison");t.succeed();
        }finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void swampActualNativePoisonReduction(GameTestHelper t){
        var p=player(t);equip(p,"necklace",0,new ItemStack(item("swamp_guard_necklace")));
        p.setHealth(p.getMaxHealth());p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200));p.invulnerableTime=0;p.tick();p.doTick();
        near(t,p.getMaxHealth()-p.getHealth(),.5,"swamp necklace halves actual NeoForge poison tick");
        equip(p,"necklace",0,ItemStack.EMPTY);p.removeAllEffects();p.setHealth(p.getMaxHealth());p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200));p.invulnerableTime=0;p.tick();p.doTick();
        near(t,p.getMaxHealth()-p.getHealth(),1,"removed swamp necklace does not halve poison");t.succeed();
    }
    @GameTest(template="empty") public static void firebirdActualOwnedBurn(GameTestHelper t)throws Exception{
        var p=player(t);var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        try{
            equip(p,"necklace",0,new ItemStack(item("firebird_amulet")));
            var cow=EntityType.COW.create(t.getLevel());float full=cow.getMaxHealth();
            cow.hurt(p.damageSources().playerAttack(p),1);t.assertTrue(cow.getRemainingFireTicks()>=80,"successful hit ignites target");
            cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(cow.damageSources().onFire(),1);near(t,full-cow.getHealth(),1,"accessory ignition alone does not double burn");
            var sword=new ItemStack(Items.IRON_SWORD);sword.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT),1);p.setItemSlot(EquipmentSlot.MAINHAND,sword);
            cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),1);
            cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(cow.damageSources().onFire(),1);near(t,full-cow.getHealth(),2,"owned native ignition doubles burn once");
            equip(p,"necklace",0,ItemStack.EMPTY);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(cow.damageSources().onFire(),1);near(t,full-cow.getHealth(),1,"removed firebird stops burn amplification");t.succeed();
        }finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void polozActualHeavyHitAndCooldown(GameTestHelper t){
        var p=player(t);var zombie=EntityType.ZOMBIE.create(t.getLevel());equip(p,"belt",0,new ItemStack(item("great_poloz_belt")));
        near(t,damage(p,p.damageSources().mobAttack(zombie)),5,"poloz halves real heavy hostile hit");
        near(t,damage(p,p.damageSources().mobAttack(zombie)),10,"poloz cannot repeat during cooldown");
        near(t,damage(p,p.damageSources().fall()),10,"poloz excludes environmental fall");t.succeed();
    }
    @GameTest(template="empty") public static void reflectionActualWitchCollision(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("reflection_necklace")));equip(p,"ring",0,new ItemStack(item("lucky_ring")));
        var boss=org.slavicmyths.marinka.MarinkaContent.MARINKA.get().create(t.getLevel());boss.debug=true;boss.setNoAi(true);boss.setNoGravity(true);boss.moveTo(p.position().add(4,0,0));boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);t.getLevel().addFreshEntity(boss);
        t.runAfterDelay(1,()->{
            var bolt=org.slavicmyths.marinka.MarinkaContent.BOLT.get().create(t.getLevel());
            try{
                boss.active=true;boss.begin(org.slavicmyths.marinka.WitchAction.IDLE);boss.setTarget(p);bolt.boss=boss.getUUID();bolt.setOwner(boss);bolt.armingTicks=0;bolt.setPos(p.getEyePosition().add(3,0,0));bolt.launch(new Vec3(-1,0,0));t.getLevel().addFreshEntity(bolt);
                t.assertTrue(bolt.activeBoss()==boss,"witch projectile resolves active boss");
                t.assertTrue(org.slavicmyths.combat.CombatTargeting.canAttack(boss,p,org.slavicmyths.combat.CombatTargeting.Context.NATIVE_DAMAGE),"witch can legally hit player");
                t.assertTrue(org.slavicmyths.combat.CombatTargeting.isHostileTo(p,boss),"active attacking witch is hostile");
                long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);
                float hp=p.getHealth(),bossHp=boss.getHealth();for(int i=0;i<16&&!bolt.isRemoved();i++)bolt.tick();
                t.assertTrue(bolt.reflected&&bolt.getOwner()==p,"custom witch collision reflects and changes owner pos="+bolt.position()+" player="+p.position()+" removed="+bolt.isRemoved()+" hp="+p.getHealth());
                near(t,p.getHealth(),hp,"witch reflection protects wearer");
                near(t,bossHp-boss.getHealth(),13,"witch reflected hit preserves thirteen damage without lucky recursion");t.succeed();
            }finally{bolt.discard();boss.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void reflectionActualProjectileReturnsToCaster(GameTestHelper t)throws Exception{reflectionProjectile(t,false);}
    @GameTest(template="empty") public static void reflectionActualFrostReturnsToCaster(GameTestHelper t)throws Exception{reflectionProjectile(t,true);}
    private static void reflectionProjectile(GameTestHelper t,boolean frost)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("reflection_necklace")));equip(p,"ring",0,new ItemStack(item("lucky_ring")));
        var caster=EntityType.ZOMBIE.create(t.getLevel());caster.moveTo(p.position().add(4,0,0));caster.setNoAi(true);caster.setNoGravity(true);caster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);t.getLevel().addFreshEntity(caster);
        net.minecraft.world.entity.projectile.Projectile bolt;
        if(frost){var shard=org.slavicmyths.morozko.FrostContent.SHARD.get().create(t.getLevel());var damage=shard.getClass().getDeclaredField("damage");damage.setAccessible(true);damage.setFloat(shard,3);shard.setOwner(caster);bolt=shard;}
        else{var mor=org.slavicmyths.mor.MorContent.BOLT.get().create(t.getLevel());mor.configure(caster,false,3);bolt=mor;}bolt.setPos(p.getEyePosition().add(3,0,0));bolt.setDeltaMovement(-1,0,0);t.getLevel().addFreshEntity(bolt);
        t.runAfterDelay(1,()->{
            try{
                long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;p.getRandom().setSeed(seed);
                float hp=p.getHealth(),casterHp=caster.getHealth();
                for(int i=0;i<16&&!bolt.isRemoved();i++)bolt.tick();
                t.assertTrue(org.slavicmyths.content.accessories.ExchangeAccessories.reflected(bolt)&&bolt.getOwner()==p,"native collision changes projectile owner once");
                near(t,p.getHealth(),hp,"reflected projectile does not damage wearer");
                near(t,casterHp-caster.getHealth(),3,"reflected projectile hits original caster without lucky recursion");t.succeed();
            }finally{bolt.discard();caster.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void builderActualPlacementWithoutRemoteBreakOrChest(GameTestHelper t){
        var p=player(t);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(net.minecraft.world.level.block.Blocks.STONE,8));
        var pos=p.blockPosition().offset(5,0,0);t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        t.assertTrue(!p.canInteractWithBlock(pos,0),"target beyond ordinary block reach");
        equip(p,"belt",0,new ItemStack(item("builder_belt")));
        t.assertTrue(p.canInteractWithBlock(pos,0),"target within construction reach");
        t.assertTrue(!p.gameMode.destroyBlock(pos),"construction belt must not permit remote destruction");
        p.gameMode.useItemOn(p,t.getLevel(),p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(pos.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,pos,false));
        t.assertTrue(p.containerMenu==p.inventoryMenu,"construction belt must not open remote chest");
        t.assertTrue(t.getLevel().getBlockState(pos.above()).is(net.minecraft.world.level.block.Blocks.STONE),"actual block placed at extended reach");
        t.getLevel().setBlockAndUpdate(pos.above(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ResourceLocation.parse("slavicmyths:test_other_range"),2,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        p.gameMode.useItemOn(p,t.getLevel(),p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(pos.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,pos,false));
        t.assertTrue(p.containerMenu!=p.inventoryMenu,"independent range modifier preserves ordinary chest interaction");p.closeContainer();
        p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE).removeModifier(ResourceLocation.parse("slavicmyths:test_other_range"));
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(net.minecraft.world.level.block.Blocks.STONE,8));p.tick();p.doTick();
        var off=pos.offset(0,0,1);t.getLevel().setBlockAndUpdate(off,net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        p.gameMode.useItemOn(p,t.getLevel(),p.getOffhandItem(),net.minecraft.world.InteractionHand.OFF_HAND,new net.minecraft.world.phys.BlockHitResult(off.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,off,false));
        t.assertTrue(p.containerMenu==p.inventoryMenu&&t.getLevel().getBlockState(off.above()).is(net.minecraft.world.level.block.Blocks.STONE),"offhand construction places without opening remote chest");
        equip(p,"belt",0,ItemStack.EMPTY);t.assertTrue(!p.canInteractWithBlock(pos,0),"construction reach removed");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=700) public static void militiaActualSummonCooldownAndExpiry(GameTestHelper t)throws Exception{militiaLifecycle(t,false);}
    @GameTest(template="empty",timeoutTicks=1000) public static void voivodeActualSummonCooldownAndExpiry(GameTestHelper t)throws Exception{militiaLifecycle(t,true);}
    private static void militiaLifecycle(GameTestHelper t,boolean rare)throws Exception{
        var p=player(t);t.getLevel().addNewPlayer(p);
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var floor=p.blockPosition().below();for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(floor.offset(x,0,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        equip(p,"belt",0,new ItemStack(item(rare?"voivode_belt":"loyal_companion_belt")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        final long chanceSeed=seed;p.getRandom().setSeed(seed);p.hurt(p.damageSources().fall(),1);
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady")==0,"fall does not summon");
        var zombie=EntityType.ZOMBIE.create(t.getLevel());zombie.moveTo(p.position().add(3,0,0));zombie.setNoAi(true);zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);zombie.setHealth(1000);t.getLevel().addFreshEntity(zombie);
        p.invulnerableTime=0;p.getRandom().setSeed(seed);p.hurt(p.damageSources().mobAttack(zombie),1);
        t.assertTrue(org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady")>t.getLevel().getGameTime(),"actual hostile hit starts shared cooldown");
        final long ready=org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady");
        t.runAfterDelay(2,()->{
            var group=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(32),e->org.slavicmyths.content.accessories.MilitiaAccessories.summoned(e)&&p.getUUID().equals(e.getPersistentData().getUUID(org.slavicmyths.content.accessories.MilitiaAccessories.OWNER)));
            t.assertTrue(group.size()==(rare?4:2),"complete actual summoned group");
            float hp=p.getHealth();p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(group.get(0)),1);near(t,p.getHealth(),hp,"guard cannot damage owner");
            equip(p,"belt",0,new ItemStack(item("voivode_belt")));p.invulnerableTime=0;p.getRandom().setSeed(chanceSeed);p.hurt(p.damageSources().mobAttack(zombie),1);
            near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),ready,"shared cooldown preserved after belt swap");
            t.assertTrue(group.stream().filter(e->e instanceof net.minecraft.world.entity.animal.IronGolem).count()==(rare?1:0),"correct iron golem count");
        });
        t.runAfterDelay(rare?905:605,()->{
            try{
                t.assertTrue(t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(48),e->org.slavicmyths.content.accessories.MilitiaAccessories.summoned(e)&&p.getUUID().equals(e.getPersistentData().getUUID(org.slavicmyths.content.accessories.MilitiaAccessories.OWNER))).isEmpty(),"actual summoned group expires after thirty seconds despite belt swap");t.succeed();
            }finally{players.remove(p.getUUID());zombie.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void militiaActualTwoOwnersAndDisconnect(GameTestHelper t)throws Exception{
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)field.get(t.getLevel().getServer().getPlayerList());
        var owners=new ArrayList<ServerPlayer>();var enemies=new ArrayList<LivingEntity>();long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        for(int owner=0;owner<2;owner++){
            var p=player(t);p.moveTo(p.position().add(owner*8,0,0));t.getLevel().addNewPlayer(p);players.put(p.getUUID(),p);owners.add(p);equip(p,"belt",0,new ItemStack(item("loyal_companion_belt")));
            for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)t.getLevel().setBlockAndUpdate(p.blockPosition().offset(x,-1,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            var enemy=EntityType.ZOMBIE.create(t.getLevel());enemy.moveTo(p.position().add(3,0,0));enemy.setNoAi(true);enemy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);enemy.setHealth(1000);t.getLevel().addFreshEntity(enemy);enemies.add(enemy);p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(enemy),1);
        }
        t.runAfterDelay(2,()->{
            for(var owner:owners)t.assertTrue(t.getLevel().getEntitiesOfClass(Mob.class,owner.getBoundingBox().inflate(12),mob->org.slavicmyths.content.accessories.MilitiaAccessories.summoned(mob)&&mob.getPersistentData().getUUID(org.slavicmyths.content.accessories.MilitiaAccessories.OWNER).equals(owner.getUUID())).size()==2,"each native owner has separate two-person group owner="+owner.getUUID()+" ready="+org.slavicmyths.military.MilitaryQuests.state(owner).getLong("MilitiaAccessoryReady")+" alive="+owner.isAlive()+" mobs="+t.getLevel().getEntitiesOfClass(Mob.class,owner.getBoundingBox().inflate(40)).stream().map(m->m.getType()+":"+m.getPersistentData()).toList());
            players.remove(owners.get(0).getUUID());
        });
        t.runAfterDelay(4,()->{
            try{
                for(int index=0;index<2;index++){var owner=owners.get(index);var group=t.getLevel().getEntitiesOfClass(Mob.class,owner.getBoundingBox().inflate(12),mob->org.slavicmyths.content.accessories.MilitiaAccessories.summoned(mob)&&mob.getPersistentData().getUUID(org.slavicmyths.content.accessories.MilitiaAccessories.OWNER).equals(owner.getUUID()));t.assertTrue(group.size()==(index==0?0:2),"disconnect removes only that owner's actual group");group.forEach(Entity::discard);}t.succeed();
            }finally{for(var owner:owners){players.remove(owner.getUUID());t.getLevel().removePlayerImmediately(owner,Entity.RemovalReason.DISCARDED);}enemies.forEach(Entity::discard);}
        });
    }
    private static List<org.slavicmyths.entity.boss.bandits.BanditEntity> startActualBanditRaid(GameTestHelper t,org.slavicmyths.military.BanditRaids raids,net.minecraft.core.BlockPos anchor){
        var spawned=new ArrayList<org.slavicmyths.entity.boss.bandits.BanditEntity>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> observe=event->{if(event.getLevel()==t.getLevel()&&event.getEntity() instanceof org.slavicmyths.entity.boss.bandits.BanditEntity mob)spawned.add(mob);};
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,observe);
        try{t.assertTrue(raids.start(t.getLevel(),anchor,UUID.randomUUID(),true),"native bandit raid starts");}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(observe);}
        var ids=raids.inspect(anchor).getList("Attackers",10).stream().map(tag->((net.minecraft.nbt.CompoundTag)tag).getUUID("Id")).collect(java.util.stream.Collectors.toSet());
        t.assertTrue(spawned.size()==ids.size()&&spawned.size()>=3&&spawned.stream().allMatch(mob->ids.contains(mob.getUUID())&&!mob.isRemoved()),"actual native spawn events exactly match saved raid participants");return spawned;
    }
    @GameTest(template="empty") public static void defenderActualBanditTimeoutDoesNotReward(GameTestHelper t)throws Exception{
        var p=player(t);p.moveTo(p.position().add(-300,0,300));t.getLevel().addNewPlayer(p);var playerField=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");playerField.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)playerField.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);var raids=org.slavicmyths.military.BanditRaids.get(t.getLevel());var anchor=p.blockPosition();
        var forced=new HashSet<Long>();for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){int cx=(anchor.getX()>>4)+x,cz=(anchor.getZ()>>4)+z;long key=net.minecraft.world.level.ChunkPos.asLong(cx,cz);if(!t.getLevel().getForcedChunks().contains(key)){t.getLevel().setChunkForced(cx,cz,true);forced.add(key);}t.getLevel().getChunk(cx,cz);}
        var field=org.slavicmyths.military.BanditRaids.class.getDeclaredField("settlements");field.setAccessible(true);
        @SuppressWarnings("unchecked") var records=(Map<Long,net.minecraft.nbt.CompoundTag>)field.get(raids);
        t.runAfterDelay(5,()->{try{
            for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)t.getLevel().getChunk((anchor.getX()>>4)+x,(anchor.getZ()>>4)+z);
            var spawned=startActualBanditRaid(t,raids,anchor);var attackers=raids.inspect(anchor).getList("Attackers",10);
            // Represent a loaded raid whose saved start time has expired; keep the world clock unchanged.
            records.get(anchor.asLong()).putLong("LastStart",t.getLevel().getGameTime()-org.slavicmyths.military.Military.RAID_DURATION-1);
            raids.tick(t.getLevel());t.assertTrue(raids.inspect(anchor).getString("EndReason").equals("TIMEOUT"),"native raid tick finalizes timeout");near(t,p.getInventory().countItem(item("defender_amulet")),0,"native timeout grants no defender reward");
            for(var tag:attackers){var id=((net.minecraft.nbt.CompoundTag)tag).getUUID("Id");var mob=spawned.stream().filter(entity->entity.getUUID().equals(id)).findFirst().orElseThrow();{mob.hurt(p.damageSources().playerAttack(p),10000);mob.discard();}}
            near(t,p.getInventory().countItem(item("defender_amulet")),0,"killing former attackers after timeout cannot grant late victory");t.succeed();
        }finally{players.remove(p.getUUID());t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);for(long key:forced){var chunk=new net.minecraft.world.level.ChunkPos(key);t.getLevel().setChunkForced(chunk.x,chunk.z,false);}}});
    }
    @GameTest(template="empty") public static void militiaActualShieldAndFailedGroup(GameTestHelper t){
        var p=player(t);equip(p,"belt",0,new ItemStack(item("loyal_companion_belt")));var pos=p.blockPosition();
        var enemy=EntityType.ZOMBIE.create(t.getLevel());enemy.moveTo(p.position().add(0,0,3));enemy.setNoAi(true);enemy.setNoGravity(true);t.getLevel().addFreshEntity(enemy);
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.SHIELD));p.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);for(int i=0;i<6;i++)p.tick();p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(enemy),2);
        near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"fully blocked actual shield hit does not summon");p.stopUsingItem();
        var other=player(t);p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().playerAttack(other),1);near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"native PvP hit does not summon militia");
        var wolf=EntityType.WOLF.create(t.getLevel());wolf.tame(p);p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(wolf),1);near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"tamed pet hit does not summon militia");
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=-1;y<=2;y++)t.getLevel().setBlockAndUpdate(pos.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        t.getLevel().setBlockAndUpdate(pos.offset(2,-1,0),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());p.getRandom().setSeed(seed);p.invulnerableTime=0;p.hurt(p.damageSources().mobAttack(enemy),1);
        t.assertTrue(t.getLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(10),org.slavicmyths.content.accessories.MilitiaAccessories::summoned).isEmpty(),"one available spawn point cannot leave partial native militia group");near(t,org.slavicmyths.military.MilitaryQuests.state(p).getLong("MilitiaAccessoryReady"),0,"failed native group does not spend shared cooldown");
        enemy.discard();t.succeed();
    }
    @GameTest(template="empty") public static void cookActualKitchenApplicability(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("cook_charm")));var pos=p.blockPosition().offset(2,0,0);var state=org.slavicmyths.registry.ModBlocks.KITCHEN_TABLE.get().defaultBlockState();t.getLevel().setBlockAndUpdate(pos,state);var tile=(org.slavicmyths.kitchen.KitchenTile)t.getLevel().getBlockEntity(pos);t.assertTrue(tile!=null,"native mod kitchen block entity");tile.inventory.setItem(1,new ItemStack(item("metal_pot")));tile.inventory.setItem(2,new ItemStack(item("barley_groats"),2));tile.inventory.setItem(3,new ItemStack(Items.WATER_BUCKET));for(int tick=0;tick<162;tick++)org.slavicmyths.kitchen.KitchenTile.tick(t.getLevel(),pos,state,tile);near(t,tile.servings,3,"actual kitchen recipe produces three servings");t.assertTrue(tile.dish.is(item("barley_porridge")),"native kitchen recipe produces correct food");
        p.getInventory().setItem(0,new ItemStack(Items.BOWL,3));var menu=new org.slavicmyths.kitchen.KitchenMenu(96,p.getInventory(),pos,tile.inventory,tile);p.containerMenu=menu;long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.15F)seed++;
        for(int serving=0;serving<3;serving++){p.getRandom().setSeed(seed);t.assertTrue(menu.clickMenuButton(p,0),"native mod kitchen serving succeeds");}near(t,p.getInventory().countItem(item("barley_porridge")),3,"current cook charm contract does not add portions to mod kitchen serving");near(t,p.getInventory().countItem(Items.BOWL),0,"native kitchen consumes three bowls");near(t,tile.inventory.getItem(7).getCount(),1,"kitchen container remainder remains one bucket");t.assertTrue(!menu.clickMenuButton(p,0),"exhausted kitchen cannot serve duplicate meal");p.closeContainer();t.succeed();
    }
    @GameTest(template="empty") public static void merchantActualAllRegisteredCurrencies(GameTestHelper t){
        var currencies=new ArrayList<Item>();currencies.add(Items.EMERALD);for(String id:List.of("ancient_coin","buyan_coin","silver_coin","gold_coin","copper_coin")){var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);if(BuiltInRegistries.ITEM.containsKey(key))currencies.add(BuiltInRegistries.ITEM.get(key));}t.assertTrue(currencies.size()>=2,"native currency fixture includes registered mod coin");
        for(var currency:currencies)for(int percent:new int[]{10,25}){
            var p=player(t);t.assertTrue(!p.hasPermissions(2),"native coin customer is not operator");equip(p,percent==25?"ring":"charm",0,new ItemStack(item(percent==25?"defender_amulet":"merchant_charm")));var v=EntityType.VILLAGER.create(t.getLevel());var offer=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(currency,20),new ItemStack(Items.BREAD),1,1,.05F);int ordinary=offer.getCostA().getCount();var offers=new net.minecraft.world.item.trading.MerchantOffers();offers.add(offer);v.setOffers(offers);v.setTradingPlayer(p);var menu=new net.minecraft.world.inventory.MerchantMenu(97,p.getInventory(),v);int price=Math.max(1,ordinary*(100-percent)/100);near(t,offer.getCostA().getCount(),price,"native registered coin price");menu.getSlot(0).set(new ItemStack(currency,price));var result=menu.getSlot(2).remove(1);menu.getSlot(2).onTake(p,result);t.assertTrue(result.is(Items.BREAD)&&menu.getSlot(0).getItem().isEmpty(),"native registered coin payment consumed exactly");menu.removed(p);near(t,offer.getCostA().getCount(),ordinary,"native coin discount restores on close");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void herderActualAutomaticFeederDoesNotBreed(GameTestHelper t){
        var p=player(t);equip(p,"necklace",0,new ItemStack(item("herder_necklace")));t.getLevel().addNewPlayer(p);var pos=p.blockPosition().offset(2,0,0);for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++)t.getLevel().setBlockAndUpdate(pos.offset(x,-1,y),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());t.getLevel().setBlockAndUpdate(pos,org.slavicmyths.husbandry.Husbandry.FEEDER.get().defaultBlockState());var storage=(org.slavicmyths.husbandry.YardStorage)t.getLevel().getBlockEntity(pos);near(t,storage.insert(new ItemStack(Items.WHEAT,2),2),2,"real automatic feeder accepts two food items");
        var adult=EntityType.COW.create(t.getLevel());adult.moveTo(pos.getBottomCenter().add(-1,0,0));adult.setNoAi(true);adult.setHealth(adult.getMaxHealth()-2);t.getLevel().addFreshEntity(adult);var baby=EntityType.COW.create(t.getLevel());baby.moveTo(pos.getBottomCenter().add(0,0,-1));baby.setAge(-24000);baby.setNoAi(true);t.getLevel().addFreshEntity(baby);
        t.runAfterDelay(45,()->{try{
            for(var animal:List.of(adult,baby)){animal.setOnGround(true);var goal=(org.slavicmyths.husbandry.FeederGoal)animal.goalSelector.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal).filter(g->g instanceof org.slavicmyths.husbandry.FeederGoal).findFirst().orElseThrow();t.assertTrue(goal.canUse(),"native registered feeder AI finds actual nearby food age="+animal.getAge()+" hp="+animal.getHealth()+" max="+animal.getMaxHealth()+" food="+storage.count()+" noAI="+animal.isNoAi()+" now="+t.getLevel().getGameTime()+" ground="+animal.onGround()+" pos="+animal.position()+" actualTile="+(t.getLevel().getBlockEntity(pos)==storage)+" data="+animal.getPersistentData());int age=animal.getAge();goal.start();goal.tick();goal.stop();if(animal==baby)near(t,animal.getAge()-age,400,"automatic feeder keeps its own twenty-second baby-growth behavior without herder amplification");t.assertTrue(!animal.isInLove(),"automatic feeder does not enter love mode or attribute a player breeding event");}
            near(t,adult.getHealth(),adult.getMaxHealth(),"native feeder heals adult normally");near(t,adult.getAge(),0,"native feeder never creates shortened breeding cooldown");near(t,storage.count(),0,"two actual feeder actions consume exactly two food items");t.succeed();
        }finally{adult.discard();baby.discard();t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}});
    }
    @GameTest(template="empty") public static void cookActualFurnaceAndSmokerMenus(GameTestHelper t){
        for(boolean smoker:new boolean[]{false,true})for(int mode=0;mode<5;mode++){
            var p=player(t);equip(p,"charm",0,new ItemStack(item("cook_charm")));var pos=p.blockPosition();var state=(smoker?net.minecraft.world.level.block.Blocks.SMOKER:net.minecraft.world.level.block.Blocks.FURNACE).defaultBlockState();
            net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace=smoker?new net.minecraft.world.level.block.entity.SmokerBlockEntity(pos,state):new net.minecraft.world.level.block.entity.FurnaceBlockEntity(pos,state);furnace.setLevel(t.getLevel());furnace.setItem(2,new ItemStack(Items.COOKED_BEEF,64));
            net.minecraft.world.inventory.AbstractContainerMenu menu=smoker?new net.minecraft.world.inventory.SmokerMenu(91,p.getInventory(),furnace,new net.minecraft.world.inventory.SimpleContainerData(4)):new net.minecraft.world.inventory.FurnaceMenu(91,p.getInventory(),furnace,new net.minecraft.world.inventory.SimpleContainerData(4));
            if(mode==2||mode==3)for(int slot=0;slot<36;slot++)p.getInventory().setItem(slot,new ItemStack(Items.DIRT,64));
            var rng=net.minecraft.util.RandomSource.create(555);int expected=0;for(int i=0;i<64;i++)if(rng.nextFloat()<.15F)expected++;p.getRandom().setSeed(555);
            var before=new HashSet<UUID>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4)))before.add(drop.getUUID());
            if(mode==0||mode==2)menu.quickMoveStack(p,2);else if(mode==4)furnace.removeItem(2,64);else menu.clicked(2,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            int extra=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(4),drop->!before.contains(drop.getUUID())&&drop.getItem().is(Items.COOKED_BEEF)).stream().mapToInt(drop->drop.getItem().getCount()).sum();
            if(mode==0){near(t,p.getInventory().countItem(Items.COOKED_BEEF),64+expected,"native shift extraction plus exact bonus");near(t,furnace.getItem(2).getCount(),0,"native shift empties result");}
            if(mode==1){near(t,menu.getCarried().getCount(),64,"native cursor obtains actual output");near(t,p.getInventory().countItem(Items.COOKED_BEEF),expected,"native cursor extraction bonus once");}
            if(mode==2){near(t,furnace.getItem(2).getCount(),64,"full inventory prevents shift extraction");near(t,extra,0,"failed extraction creates no bonus");}
            if(mode==3){near(t,menu.getCarried().getCount(),64,"full inventory still permits cursor extraction");near(t,extra,expected,"full inventory drops exact earned bonus");}
            if(mode==4){near(t,p.getInventory().countItem(Items.COOKED_BEEF)+extra,0,"automation container extraction grants no player bonus");}
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void alchemistActualBatchOwnershipFailures(GameTestHelper t)throws Exception{
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(Map<UUID,ServerPlayer>)field.get(t.getLevel().getServer().getPlayerList());
        var pos=t.absolutePos(new net.minecraft.core.BlockPos(6,3,6));var state=net.minecraft.world.level.block.Blocks.BREWING_STAND.defaultBlockState();t.getLevel().setBlockAndUpdate(pos,state);
        for(int scenario=0;scenario<12;scenario++){
            var p=player(t);p.moveTo(pos.getCenter().add(0,2,0));equip(p,"head",0,new ItemStack(item("alchemist_headband")));players.put(p.getUUID(),p);
            t.getLevel().removeBlockEntity(pos);var stand=new net.minecraft.world.level.block.entity.BrewingStandBlockEntity(pos,state);t.getLevel().setBlockEntity(stand);
            int bottles=scenario<3?scenario+1:3;for(int i=0;i<bottles;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(scenario==10?Items.SPLASH_POTION:Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));stand.setItem(4,new ItemStack(Items.BLAZE_POWDER));
            var menu=new net.minecraft.world.inventory.BrewingStandMenu(90,p.getInventory(),stand,new net.minecraft.world.inventory.SimpleContainerData(4));menu.setCarried(new ItemStack(scenario==10?Items.DRAGON_BREATH:Items.NETHER_WART,2));menu.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.15F)seed++;p.getRandom().setSeed(seed);int expected=scenario<3?2:1;
            try{
                switch(scenario){
                    case 3 -> equip(p,"head",0,ItemStack.EMPTY);
                    case 4 -> p.moveTo(p.position().add(20,0,0));
                    case 5 -> players.remove(p.getUUID());
                    case 6 -> stand.setItem(0,ItemStack.EMPTY);
                    case 7 -> {stand.setItem(3,new ItemStack(Items.NETHER_WART,3));expected=2;}
                    case 8 -> {var saved=stand.saveWithFullMetadata(p.registryAccess());stand=(net.minecraft.world.level.block.entity.BrewingStandBlockEntity)net.minecraft.world.level.block.entity.BlockEntity.loadStatic(pos,state,saved,p.registryAccess());t.getLevel().removeBlockEntity(pos);t.getLevel().setBlockEntity(stand);}
                    case 9 -> p.setHealth(0);
                    case 11 -> {var other=player(t);var changed=new net.minecraft.world.inventory.BrewingStandMenu(92,other.getInventory(),stand,new net.minecraft.world.inventory.SimpleContainerData(4));changed.setCarried(new ItemStack(Items.NETHER_WART));changed.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,other);expected=2;}
                }
                for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,state,stand);
                near(t,stand.getItem(3).getCount(),expected,"native alchemy ownership scenario "+scenario);
                for(int i=scenario==6?1:0;i<bottles;i++)t.assertTrue(scenario==10?stand.getItem(i).is(Items.LINGERING_POTION):stand.getItem(i).get(net.minecraft.core.component.DataComponents.POTION_CONTENTS).is(net.minecraft.world.item.alchemy.Potions.AWKWARD),"native batch transformed before ingredient assertion "+scenario);
            }finally{players.remove(p.getUUID());}
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void alchemistActualBrewingAndAutomation(GameTestHelper t)throws Exception{
        var p=player(t);equip(p,"head",0,new ItemStack(item("alchemist_headband")));
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var players=(java.util.Map<UUID,ServerPlayer>)field.get(p.getServer().getPlayerList());players.put(p.getUUID(),p);
        var pos=t.absolutePos(new net.minecraft.core.BlockPos(3,2,3));
        t.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.BREWING_STAND.defaultBlockState());
        var stand=(net.minecraft.world.level.block.entity.BrewingStandBlockEntity)t.getLevel().getBlockEntity(pos);p.moveTo(pos.getCenter().add(0,2,0));
        try{
            for(int i=0;i<3;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));
            stand.setItem(4,new ItemStack(Items.BLAZE_POWDER));
            var menu=new net.minecraft.world.inventory.BrewingStandMenu(33,p.getInventory(),stand,new net.minecraft.world.inventory.SimpleContainerData(4));
            menu.setCarried(new ItemStack(Items.NETHER_WART,2));menu.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.15F)seed++;p.getRandom().setSeed(seed);
            for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,stand.getBlockState(),stand);
            for(int i=0;i<3;i++)t.assertTrue(stand.getItem(i).get(net.minecraft.core.component.DataComponents.POTION_CONTENTS).is(net.minecraft.world.item.alchemy.Potions.AWKWARD),"native potion transformed");
            near(t,stand.getItem(3).getCount(),2,"one ingredient saved after real manual batch");
            for(int i=0;i<3;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));
            p.getRandom().setSeed(seed);
            for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,stand.getBlockState(),stand);
            near(t,stand.getItem(3).getCount(),1,"automated next batch does not reuse manual ownership");
            for(int i=0;i<3;i++)stand.setItem(i,net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER));
            menu.setCarried(new ItemStack(Items.NETHER_WART));menu.clicked(3,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            equip(p,"head",0,ItemStack.EMPTY);p.getRandom().setSeed(seed);
            for(int i=0;i<402;i++)net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(t.getLevel(),pos,stand.getBlockState(),stand);
            near(t,stand.getItem(3).getCount(),1,"removed headband does not refund ingredient");t.succeed();
        }finally{players.remove(p.getUUID());}
    }
    @GameTest(template="empty") public static void herderActualFeedOwnersAndReload(GameTestHelper t){
        var first=player(t);var second=player(t);t.getLevel().addNewPlayer(first);t.getLevel().addNewPlayer(second);var parents=new ArrayList<net.minecraft.world.entity.animal.Cow>();var babies=new ArrayList<net.minecraft.world.entity.animal.Animal>();
        for(int pass=0;pass<5;pass++){
            equip(first,"necklace",0,pass==0||pass==3?new ItemStack(item("herder_necklace")):ItemStack.EMPTY);equip(second,"necklace",0,pass==1?new ItemStack(item("herder_necklace")):ItemStack.EMPTY);
            var a=EntityType.COW.create(t.getLevel());var b=EntityType.COW.create(t.getLevel());a.moveTo(first.position().add(pass*2,0,0));b.moveTo(a.position().add(1,0,0));a.setNoAi(true);b.setNoAi(true);t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);a.setInLove(pass==2?null:first);b.setInLove(pass==2?null:second);if(pass==3)equip(first,"necklace",0,ItemStack.EMPTY);if(pass==4)equip(first,"necklace",0,new ItemStack(item("herder_necklace")));
            java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent> observe=event->{if(event.getParentA()==a&&event.getChild() instanceof net.minecraft.world.entity.animal.Animal baby)babies.add(baby);};net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,observe);try{a.spawnChildFromBreeding(t.getLevel(),b);}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(observe);}parents.add(a);parents.add(b);
        }
        t.runAfterDelay(2,()->{
            for(int pass=0;pass<5;pass++)for(int parent=0;parent<2;parent++){int expected=pass==0||pass==4?4200:6000;t.assertTrue(Math.abs(parents.get(pass*2+parent).getAge()-expected)<6,"native feeder attribution/equip timing parent cooldown case "+pass);}
            t.assertTrue(babies.size()==5&&babies.stream().allMatch(baby->baby.getAge()<-23990),"herder never accelerates native offspring growth");
            var original=parents.get(0);var saved=original.saveWithoutId(new net.minecraft.nbt.CompoundTag());original.discard();var reloaded=EntityType.COW.create(t.getLevel());reloaded.load(saved);t.assertTrue(t.getLevel().addFreshEntity(reloaded),"native saved parent reloads");
            t.runAfterDelay(2,()->{try{t.assertTrue(reloaded.getAge()>4180&&reloaded.getAge()<=4200,"native parent reload cannot apply the thirty percent bonus twice");t.succeed();}finally{t.getLevel().removePlayerImmediately(first,Entity.RemovalReason.DISCARDED);t.getLevel().removePlayerImmediately(second,Entity.RemovalReason.DISCARDED);}});
        });
    }
    @GameTest(template="empty") public static void herderActualSpeciesAndFailedSpawn(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("herder_necklace")));
        var types=List.of(EntityType.COW,EntityType.SHEEP,EntityType.PIG,EntityType.CHICKEN,org.slavicmyths.husbandry.Husbandry.GOOSE.get(),org.slavicmyths.husbandry.Husbandry.DUCK.get(),org.slavicmyths.husbandry.Husbandry.GOAT.get());
        var parents=new ArrayList<net.minecraft.world.entity.animal.Animal>();var failed=new ArrayList<net.minecraft.world.entity.animal.Animal>();
        for(var type:types){
            var a=(net.minecraft.world.entity.animal.Animal)type.create(t.getLevel());var b=(net.minecraft.world.entity.animal.Animal)type.create(t.getLevel());a.moveTo(p.position());b.moveTo(p.position().add(1,0,0));a.setNoAi(true);b.setNoAi(true);t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);a.setInLove(p);b.setInLove(p);a.spawnChildFromBreeding(t.getLevel(),b);parents.add(a);parents.add(b);
        }
        var a=EntityType.COW.create(t.getLevel());var b=EntityType.COW.create(t.getLevel());a.moveTo(p.position());b.moveTo(p.position());a.setNoAi(true);b.setNoAi(true);t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);a.setInLove(p);b.setInLove(p);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> cancel=event->{if(event.getEntity() instanceof net.minecraft.world.entity.animal.Cow child&&child!=a&&child!=b&&child.isBaby())event.setCanceled(true);};
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);try{a.spawnChildFromBreeding(t.getLevel(),b);}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);}failed.add(a);failed.add(b);
        t.runAfterDelay(3,()->{try{for(var parent:parents)t.assertTrue(Math.abs(parent.getAge()-4200)<6,"native successful species parent cooldown "+parent.getType()+" "+parent.getAge());for(var parent:failed)t.assertTrue(parent.getAge()>5990,"failed native offspring insertion grants no herder bonus "+parent.getAge());t.succeed();}finally{t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}});
    }
    @GameTest(template="empty") public static void herderActualBreedingAndCancellation(GameTestHelper t){
        var p=player(t);t.getLevel().addNewPlayer(p);equip(p,"necklace",0,new ItemStack(item("herder_necklace")));
        var parents=new java.util.ArrayList<net.minecraft.world.entity.animal.Cow>();
        for(int pass=0;pass<2;pass++){
            var a=EntityType.COW.create(t.getLevel());var b=EntityType.COW.create(t.getLevel());
            a.moveTo(p.position().add(pass*6,0,0));b.moveTo(a.position().add(1,0,0));t.getLevel().addFreshEntity(a);t.getLevel().addFreshEntity(b);
            a.setInLove(p);b.setInLove(p);parents.add(a);parents.add(b);
            java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent> cancel=event->{if(event.getParentA()==a)event.setCanceled(true);};
            if(pass==1)net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,cancel);
            try{a.spawnChildFromBreeding(t.getLevel(),b);}finally{if(pass==1)net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);}
        }
        t.runAfterDelay(2,()->{
            try{
                for(int i=0;i<2;i++)t.assertTrue(Math.abs(parents.get(i).getAge()-4200)<5,"successful parent cooldown "+parents.get(i).getAge());
                for(int i=2;i<4;i++)t.assertTrue(parents.get(i).getAge()>5990,"canceled breeding gets no bonus "+parents.get(i).getAge());
                t.succeed();
            }finally{t.getLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
        });
    }
    @GameTest(template="empty") public static void craftsmanActualBreakAndMending(GameTestHelper t){
        var p=player(t);equip(p,"belt",0,new ItemStack(item("craftsman_belt")));var tool=new ItemStack(Items.IRON_PICKAXE);tool.setDamageValue(tool.getMaxDamage()-1);p.setItemSlot(EquipmentSlot.MAINHAND,tool);
        long save=0;while(net.minecraft.util.RandomSource.create(save).nextFloat()>=.2F)save++;p.getRandom().setSeed(save);tool.mineBlock(t.getLevel(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),p.blockPosition(),p);t.assertTrue(!tool.isEmpty(),"native last-durability mining can be saved");near(t,tool.getDamageValue(),tool.getMaxDamage()-1,"saved native action spends no final durability");
        long spend=0;while(net.minecraft.util.RandomSource.create(spend).nextFloat()<.2F)spend++;p.getRandom().setSeed(spend);tool.mineBlock(t.getLevel(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),p.blockPosition(),p);t.assertTrue(tool.isEmpty()&&p.getMainHandItem().isEmpty(),"native unsuccessful save really breaks the tool");
        tool=new ItemStack(Items.IRON_PICKAXE);tool.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING),1);tool.setDamageValue(10);p.setItemSlot(EquipmentSlot.MAINHAND,tool);p.takeXpDelay=0;new net.minecraft.world.entity.ExperienceOrb(t.getLevel(),p.getX(),p.getY(),p.getZ(),5).playerTouch(p);near(t,tool.getDamageValue(),0,"native Mending repair remains exact while craftsman is equipped");near(t,p.totalExperience,0,"repair does not duplicate spent native XP");t.succeed();
    }
    @GameTest(template="empty") public static void cookActualPartialAndTwoPlayers(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("cook_charm")));var other=player(t);var output=new net.minecraft.world.SimpleContainer(3);output.setItem(2,new ItemStack(Items.COOKED_BEEF,64));var menu=new net.minecraft.world.inventory.FurnaceMenu(94,p.getInventory(),output,new net.minecraft.world.inventory.SimpleContainerData(4));
        var rng=net.minecraft.util.RandomSource.create(555);int expected=0;for(int i=0;i<32;i++)if(rng.nextFloat()<.15F)expected++;p.getRandom().setSeed(555);menu.clicked(2,1,net.minecraft.world.inventory.ClickType.PICKUP,p);
        near(t,menu.getCarried().getCount(),32,"native right-click extracts actual half stack");near(t,p.getInventory().countItem(Items.COOKED_BEEF),expected,"half-stack extraction rolls only thirty two portions");near(t,output.getItem(2).getCount(),32,"shared native output retains remaining half");
        var next=new net.minecraft.world.inventory.FurnaceMenu(95,other.getInventory(),output,new net.minecraft.world.inventory.SimpleContainerData(4));next.quickMoveStack(other,2);near(t,other.getInventory().countItem(Items.COOKED_BEEF),32,"second player receives exact remaining output without first player's bonus");near(t,output.getItem(2).getCount(),0,"two players cannot extract original portions twice");
        var one=player(t);equip(one,"charm",0,new ItemStack(item("cook_charm")));var contents=new net.minecraft.world.SimpleContainer(3);contents.setItem(2,new ItemStack(Items.COOKED_BEEF,64));var slot=new net.minecraft.world.inventory.FurnaceResultSlot(one,contents,2,0,0);long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.15F)seed++;one.getRandom().setSeed(seed);var taken=slot.remove(1);slot.onTake(one,taken);near(t,one.getInventory().countItem(Items.COOKED_BEEF),1,"single actual portion receives one successful roll");
        one.getRandom().setSeed(555);taken=slot.remove(7);slot.onTake(one,taken);rng=net.minecraft.util.RandomSource.create(555);expected=0;for(int i=0;i<7;i++)if(rng.nextFloat()<.15F)expected++;near(t,one.getInventory().countItem(Items.COOKED_BEEF),1+expected,"partial native extraction rolls exactly seven portions");slot.onTake(one,taken);near(t,one.getInventory().countItem(Items.COOKED_BEEF),1+expected,"repeated callback cannot award same seven portions twice");t.succeed();
    }
    @GameTest(template="empty") public static void craftsmanActualDurabilityAndUnbreaking(GameTestHelper t){
        var p=player(t);equip(p,"belt",0,new ItemStack(item("craftsman_belt")));
        var enchant=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING);
        var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();int samples=4096;
        for(int level=0;level<=3;level++){
            var tool=new ItemStack(Items.IRON_PICKAXE);if(level>0)tool.enchant(enchant,level);
            p.setItemSlot(EquipmentSlot.MAINHAND,tool);p.getRandom().setSeed(555);t.getLevel().getRandom().setSeed(555);
            int lost=0;
            for(int i=0;i<samples;i++){tool.setDamageValue(0);tool.mineBlock(t.getLevel(),stone,p.blockPosition(),p);lost+=tool.getDamageValue();}
            double fraction=lost/(double)samples,expected=.8/(level+1);
            t.assertTrue(Math.abs(fraction-expected)<.03,"actual durability loss Unbreaking "+level+" fraction="+fraction+" expected="+expected);
        }
        var tool=new ItemStack(Items.IRON_PICKAXE);p.setItemSlot(EquipmentSlot.MAINHAND,tool);
        tool.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);near(t,tool.getDamageValue(),1,"generic durability outside mining not free");
        equip(p,"belt",0,ItemStack.EMPTY);tool.setDamageValue(0);tool.mineBlock(t.getLevel(),stone,p.blockPosition(),p);
        near(t,tool.getDamageValue(),1,"removed craftsman does not save durability");t.succeed();
    }
    private static int fishingTimer(net.minecraft.world.entity.projectile.FishingHook hook,String name)throws Exception{
        var field=hook.getClass().getDeclaredField(name);field.setAccessible(true);return field.getInt(hook);
    }
    private static void fishingTimer(net.minecraft.world.entity.projectile.FishingHook hook,String name,int value)throws Exception{
        var field=hook.getClass().getDeclaredField(name);field.setAccessible(true);field.setInt(hook,value);
    }
    @GameTest(template="empty") public static void fishingActualWeatherLuckAndUnequip(GameTestHelper t)throws Exception{
        var p=player(t);var level=t.getLevel();var data=(net.minecraft.world.level.storage.ServerLevelData)level.getLevelData();boolean rain=data.isRaining(),thunder=data.isThundering();int rainTime=data.getRainTime(),thunderTime=data.getThunderTime(),clear=data.getClearWeatherTime();
        float oldRain=level.getRainLevel(1),oldThunder=level.getThunderLevel(1);var roof=p.blockPosition().above(3);var prior=level.getBlockState(roof);var method=net.minecraft.world.entity.projectile.FishingHook.class.getDeclaredMethod("catchingFish",net.minecraft.core.BlockPos.class);method.setAccessible(true);
        try{
            for(int weather=0;weather<3;weather++)for(int luck:new int[]{0,3})for(int lure=0;lure<=3;lure++){
                level.setWeatherParameters(weather==0?6000:0,6000,weather>0,false);level.setRainLevel(weather>0?1:0);level.setThunderLevel(0);level.setBlockAndUpdate(roof,(weather==2?net.minecraft.world.level.block.Blocks.STONE:net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
                t.assertTrue(level.isRainingAt(p.blockPosition())==(weather==1),"actual native rain exposure matches weather/roof fixture");
                equip(p,"necklace",0,ItemStack.EMPTY);var base=new net.minecraft.world.entity.projectile.FishingHook(p,level,luck,lure*100);base.getRandom().setSeed(555);method.invoke(base,p.blockPosition());int ordinary=fishingTimer(base,"timeUntilLured");
                equip(p,"necklace",0,new ItemStack(item("fisher_necklace")));var boosted=new net.minecraft.world.entity.projectile.FishingHook(p,level,luck,lure*100);boosted.getRandom().setSeed(555);method.invoke(boosted,p.blockPosition());near(t,fishingTimer(boosted,"timeUntilLured"),Math.max(1,Math.ceil(ordinary*.8)),"actual weather/roof/Luck/Lure initial timer");
                fishingTimer(boosted,"timeUntilLured",100);method.invoke(boosted,p.blockPosition());t.assertTrue(fishingTimer(boosted,"timeUntilLured")>=98,"native subsequent tick does not repeatedly multiply existing wait timer");
                // The next stage after removal uses the ordinary native timer, even on an already cast hook.
                fishingTimer(base,"timeUntilLured",1);fishingTimer(base,"timeUntilHooked",0);fishingTimer(boosted,"timeUntilLured",1);fishingTimer(boosted,"timeUntilHooked",0);equip(p,"necklace",0,ItemStack.EMPTY);
                base.getRandom().setSeed(1234);boosted.getRandom().setSeed(1234);for(int tick=0;tick<20&&fishingTimer(base,"timeUntilHooked")==0;tick++){method.invoke(base,p.blockPosition());method.invoke(boosted,p.blockPosition());}
                t.assertTrue(fishingTimer(base,"timeUntilHooked")>0,"native rain/roof stage eventually transitions");near(t,fishingTimer(boosted,"timeUntilHooked"),fishingTimer(base,"timeUntilHooked"),"unequipped already-cast hook receives no next-stage accessory acceleration");base.discard();boosted.discard();
            }
        }finally{level.setBlockAndUpdate(roof,prior);data.setRaining(rain);data.setThundering(thunder);data.setRainTime(rainTime);data.setThunderTime(thunderTime);data.setClearWeatherTime(clear);level.setRainLevel(oldRain);level.setThunderLevel(oldThunder);}t.succeed();
    }
    @GameTest(template="empty") public static void fishingActualNativeTimers(GameTestHelper t)throws Exception{
        var p=player(t);var method=net.minecraft.world.entity.projectile.FishingHook.class.getDeclaredMethod("catchingFish",net.minecraft.core.BlockPos.class);method.setAccessible(true);
        for(int lure=0;lure<=3;lure++){
            equip(p,"necklace",0,ItemStack.EMPTY);
            var base=new net.minecraft.world.entity.projectile.FishingHook(p,t.getLevel(),0,lure*100);
            base.getRandom().setSeed(555);method.invoke(base,p.blockPosition());
            int original=fishingTimer(base,"timeUntilLured");
            equip(p,"necklace",0,new ItemStack(item("fisher_necklace")));
            var boosted=new net.minecraft.world.entity.projectile.FishingHook(p,t.getLevel(),0,lure*100);
            boosted.getRandom().setSeed(555);method.invoke(boosted,p.blockPosition());
            near(t,fishingTimer(boosted,"timeUntilLured"),Math.max(1,Math.ceil(original*.8)),"native initial lure timer "+lure);
            fishingTimer(base,"timeUntilLured",1);fishingTimer(boosted,"timeUntilLured",1);
            equip(p,"necklace",0,ItemStack.EMPTY);base.getRandom().setSeed(555);method.invoke(base,p.blockPosition());
            int hooked=fishingTimer(base,"timeUntilHooked");
            equip(p,"necklace",0,new ItemStack(item("fisher_necklace")));boosted.getRandom().setSeed(555);method.invoke(boosted,p.blockPosition());
            near(t,fishingTimer(boosted,"timeUntilHooked"),Math.max(1,Math.ceil(hooked*.8)),"native transition one to zero "+lure);
            base.discard();boosted.discard();
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void crusherActualArmorAndBeastThreshold(GameTestHelper t){
        var p=player(t);var cow=EntityType.COW.create(t.getLevel());
        cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(20);
        float full=cow.getMaxHealth();cow.setHealth(full);cow.hurt(p.damageSources().playerAttack(p),8);
        near(t,full-cow.getHealth(),2.88,"vanilla twenty armor actual damage");
        equip(p,"ring",0,new ItemStack(item("crusher_ring")));
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),8);
        near(t,full-cow.getHealth(),4.48,"crusher ignores twenty five percent actual armor points");
        equip(p,"ring",0,ItemStack.EMPTY);
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),8);
        near(t,full-cow.getHealth(),2.88,"crusher removed");
        var speed=net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED;double base=p.getAttributeValue(speed);
        p.setHealth(p.getMaxHealth()*.39F);equip(p,"ring",0,new ItemStack(item("beast_essence_ring")));
        near(t,p.getAttributeValue(speed),base*1.3,"beast low health attack speed");
        p.setHealth(p.getMaxHealth()*.4F);p.tick();p.doTick();near(t,p.getAttributeValue(speed),base,"beast strict forty percent boundary");t.succeed();
    }
    @GameTest(template="empty") public static void healerSharesActualRestoredHealth(GameTestHelper t){
        var p=player(t);var wolf=EntityType.WOLF.create(t.getLevel());wolf.setTame(true,true);wolf.setOwnerUUID(p.getUUID());wolf.moveTo(p.position());wolf.setHealth(5);t.getLevel().addFreshEntity(wolf);
        equip(p,"charm",0,new ItemStack(item("healer_charm")));
        p.setHealth(p.getMaxHealth()-1);p.heal(10);
        near(t,wolf.getHealth(),5.25,"only one actual restored HP shares one quarter HP");
        p.heal(10);near(t,wolf.getHealth(),5.25,"overhealing does not share");
        equip(p,"charm",0,ItemStack.EMPTY);p.setHealth(p.getMaxHealth()-1);p.heal(1);
        near(t,wolf.getHealth(),5.25,"removed healer does not share");wolf.discard();t.succeed();
    }
    @GameTest(template="empty") public static void exchangeActualSleepAndExhaustion(GameTestHelper t){
        var p=player(t);var zombie=EntityType.ZOMBIE.create(t.getLevel());zombie.moveTo(p.position());
        equip(p,"ring",0,new ItemStack(item("exhaustion_ring")));
        zombie.hurt(p.damageSources().indirectMagic(p,p),2);
        t.assertTrue(zombie.getPersistentData().getLong("ExchangeAccessoryExhaustion")>t.getLevel().getGameTime(),"magical hit applies exhaustion");
        near(t,damage(p,p.damageSources().mobAttack(zombie)),8.5,"exhausted enemy actual damage");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"necklace",0,new ItemStack(item("dream_necklace")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.25F)seed++;
        zombie.invulnerableTime=0;p.getRandom().setSeed(seed);zombie.hurt(p.damageSources().playerAttack(p),1);
        t.assertTrue(org.slavicmyths.content.accessories.ExchangeAccessories.asleep(zombie),"successful actual hit sleeps hostile mob");
        zombie.invulnerableTime=0;zombie.hurt(p.damageSources().playerAttack(p),1);
        t.assertTrue(!org.slavicmyths.content.accessories.ExchangeAccessories.asleep(zombie),"next hit wakes without reapplying sleep");t.succeed();
    }
    @GameTest(template="empty") public static void exchangeActualPaymentAndDuplicateRequest(GameTestHelper t){
        var p=player(t);var v=EntityType.VILLAGER.create(t.getLevel());v.moveTo(p.position());
        v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.CLERIC).setLevel(3));
        t.getLevel().addFreshEntity(v);
        var menu=new org.slavicmyths.content.accessories.ExchangeAccessoryMenu(17,p.getInventory(),v.getId(),2);
        p.getInventory().setItem(0,new ItemStack(item("ovinnaya_zola"),8));
        t.assertTrue(menu.clickMenuButton(p,0),"valid exchange succeeds");
        near(t,p.getInventory().countItem(item("ovinnaya_zola")),4,"actual resources consumed");
        near(t,p.getInventory().countItem(item("longevity_necklace")),1,"actual accessory received");
        t.assertTrue(!menu.clickMenuButton(p,0),"duplicate immediate request rejected");
        near(t,p.getInventory().countItem(item("ovinnaya_zola")),4,"duplicate does not consume resources");
        t.assertTrue(!menu.clickMenuButton(p,99),"invalid offer rejected");
        var forged=new org.slavicmyths.content.accessories.ExchangeAccessoryMenu(18,p.getInventory(),v.getId(),3);
        t.assertTrue(!forged.clickMenuButton(p,0),"wrong vendor packet rejected");t.succeed();
    }
    @GameTest(template="empty") public static void butcherActualAnvilKillCredit(GameTestHelper t){
        var p=player(t);var counts=new ArrayList<Map<Item,Integer>>();
        for(int pass=0;pass<2;pass++){
            equip(p,"necklace",0,pass==0?ItemStack.EMPTY:new ItemStack(item("butcher_amulet")));var cow=EntityType.COW.create(t.getLevel());cow.moveTo(p.position().add(2,0,0));cow.setNoAi(true);cow.setNoGravity(true);t.getLevel().addFreshEntity(cow);cow.hurt(p.damageSources().playerAttack(p),1);cow.invulnerableTime=0;
            var high=cow.blockPosition().above(3);t.getLevel().setBlockAndUpdate(high,net.minecraft.world.level.block.Blocks.ANVIL.defaultBlockState());var anvil=net.minecraft.world.entity.item.FallingBlockEntity.fall(t.getLevel(),high,net.minecraft.world.level.block.Blocks.ANVIL.defaultBlockState());anvil.moveTo(cow.position());anvil.setHurtsEntities(2,40);anvil.causeFallDamage(20,1,t.getLevel().damageSources().fall());
            t.assertTrue(!cow.isAlive()&&cow.getLastDamageSource()!=null&&cow.getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.FALLING_ANVIL),"native falling-anvil damage kills animal");t.assertTrue(cow.getKillCredit()==p,"native anvil death retains recent player loot credit");anvil.discard();
            var carcasses=t.getLevel().getEntitiesOfClass(org.slavicmyths.textile.Carcass.class,cow.getBoundingBox().inflate(2));t.assertTrue(carcasses.size()==1,"native credited environmental death creates carcass");var carcass=carcasses.get(0);carcass.getRandom().setSeed(555);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item("butchering_knife")));carcass.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);var map=new HashMap<Item,Integer>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,cow.getBoundingBox().inflate(3))){map.merge(drop.getItem().getItem(),drop.getItem().getCount(),Integer::sum);drop.discard();}counts.add(map);cow.discard();
        }
        t.assertTrue(counts.get(0).getOrDefault(Items.BEEF,0)>0,"native anvil carcass yields meat");near(t,counts.get(1).getOrDefault(Items.BEEF,0),counts.get(0).get(Items.BEEF)*2,"butcher doubles native nonliving-entity environmental kill credit");t.succeed();
    }
    @GameTest(template="empty") public static void butcherActualOtherMobFinisher(GameTestHelper t){
        var p=player(t);var zombie=EntityType.ZOMBIE.create(t.getLevel());zombie.moveTo(p.position());var counts=new ArrayList<Map<Item,Integer>>();
        for(int pass=0;pass<2;pass++){
            equip(p,"necklace",0,pass==0?ItemStack.EMPTY:new ItemStack(item("butcher_amulet")));var cow=EntityType.COW.create(t.getLevel());cow.moveTo(p.position().add(2,0,0));cow.getRandom().setSeed(555);t.getLevel().getRandomSequence(ResourceLocation.parse("minecraft:entities/cow")).setSeed(555);t.getLevel().addFreshEntity(cow);cow.hurt(p.damageSources().playerAttack(p),1);cow.invulnerableTime=0;cow.hurt(p.damageSources().mobAttack(zombie),10000);t.assertTrue(!cow.isAlive(),"actual other-mob finishing hit kills animal");
            t.assertTrue(t.getLevel().getEntitiesOfClass(org.slavicmyths.textile.Carcass.class,cow.getBoundingBox().inflate(2)).isEmpty(),"another mob's kill creates no player carcass");var map=new HashMap<Item,Integer>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,cow.getBoundingBox().inflate(3))){map.merge(drop.getItem().getItem(),drop.getItem().getCount(),Integer::sum);drop.discard();}counts.add(map);cow.discard();
        }
        t.assertTrue(!counts.get(0).isEmpty()&&counts.get(0).equals(counts.get(1)),"recent player credit does not grant butcher bonus to another mob's finishing kill");t.succeed();
    }
    @GameTest(template="empty") public static void butcherActualFireAspectKillCredit(GameTestHelper t){
        var p=player(t);var counts=new ArrayList<Map<Item,Integer>>();
        for(int pass=0;pass<3;pass++){
            equip(p,"necklace",0,pass==0?ItemStack.EMPTY:new ItemStack(item("butcher_amulet")));var sword=new ItemStack(Items.IRON_SWORD);sword.enchant(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT),2);p.setItemSlot(EquipmentSlot.MAINHAND,sword);p.tick();p.doTick();p.setOnGround(true);p.attackStrengthTicker=100;
            var cow=EntityType.COW.create(t.getLevel());cow.moveTo(p.position().add(2,0,0));cow.setNoAi(true);cow.setNoGravity(true);t.getLevel().addFreshEntity(cow);p.attack(cow);t.assertTrue(cow.isAlive()&&cow.isOnFire(),"native Fire Aspect hit ignites surviving animal");if(pass==2)equip(p,"necklace",0,ItemStack.EMPTY);
            for(int tick=0;tick<160&&cow.isAlive();tick++)cow.tick();t.assertTrue(!cow.isAlive()&&cow.getLastDamageSource()!=null&&cow.getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.ON_FIRE),"actual native fire tick delivers lethal damage");t.assertTrue(cow.getKillCredit()==p,"native fire death retains rightful player kill credit");
            var carcasses=t.getLevel().getEntitiesOfClass(org.slavicmyths.textile.Carcass.class,cow.getBoundingBox().inflate(2));t.assertTrue(carcasses.size()==1,"native player-credited fire kill creates real carcass");var carcass=carcasses.get(0);p.moveTo(carcass.position().add(1,0,0));carcass.getRandom().setSeed(555);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item("butchering_knife")));carcass.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);
            var map=new HashMap<Item,Integer>();for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,cow.getBoundingBox().inflate(3))){map.merge(drop.getItem().getItem(),drop.getItem().getCount(),Integer::sum);drop.discard();}counts.add(map);cow.discard();
        }
        t.assertTrue(counts.get(0).getOrDefault(Items.COOKED_BEEF,0)>0,"actual Fire Aspect carcass supplies cooked meat");near(t,counts.get(1).getOrDefault(Items.COOKED_BEEF,0),counts.get(0).get(Items.COOKED_BEEF)*2,"butcher doubles rightful native Fire Aspect cooked meat");for(var entry:counts.get(0).entrySet()){int factor=org.slavicmyths.content.accessories.PeacefulAccessories.loot(new ItemStack(entry.getKey()))?2:1;near(t,counts.get(1).getOrDefault(entry.getKey(),0),entry.getValue()*factor,"rightful native fire-kill whitelist material "+entry.getKey());}t.assertTrue(counts.get(2).equals(counts.get(0)),"unequip before native fire death removes all butcher bonus");t.succeed();
    }
    @GameTest(template="empty") public static void butcherActualGooseDrops(GameTestHelper t){
        var p=player(t);int[] counts=new int[2];
        var boxes=new java.util.ArrayList<net.minecraft.world.phys.AABB>();
        t.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT).set(true,t.getLevel().getServer());
        for(int pass=0;pass<2;pass++){
            if(pass==1)equip(p,"necklace",0,new ItemStack(item("butcher_amulet")));
            var goose=(LivingEntity)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("slavicmyths:goose")).create(t.getLevel());
            t.assertTrue(goose.isAlive(),"new goose alive");
            goose.moveTo(p.position().add(pass*8,0,0));goose.getRandom().setSeed(555);t.getLevel().addFreshEntity(goose);
            boxes.add(goose.getBoundingBox().inflate(3));goose.hurt(p.damageSources().playerAttack(p),1000);
            t.assertTrue(!goose.isAlive(),"goose killed through damage");
        }
        t.runAfterDelay(2,()->{
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item("butchering_knife")));
            for(int pass=0;pass<2;pass++){
                var carcasses=t.getLevel().getEntitiesOfClass(org.slavicmyths.textile.Carcass.class,boxes.get(pass));
                t.assertTrue(carcasses.size()==1,"one real carcass per kill");
                var carcass=carcasses.get(0);carcass.getRandom().setSeed(555);
                t.assertTrue(carcass.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction(),"actual knife processing");
                carcass.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);
            }
            t.runAfterDelay(2,()->{
                for(int pass=0;pass<2;pass++)for(var drop:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,boxes.get(pass))){
                    if(drop.getItem().is(item("raw_goose")))counts[pass]+=drop.getItem().getCount();drop.discard();
                }
                t.assertTrue(counts[0]>0,"real carcass meat dropped");
                near(t,counts[1],counts[0]*2,"butcher doubles real carcass meat once");t.succeed();
            });
        });
    }
    @GameTest(template="empty") public static void exchangeActualCombatAndCleanse(GameTestHelper t){
        var p=player(t);var cow=EntityType.COW.create(t.getLevel());
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
            float full=cow.getMaxHealth();cow.setHealth(full);cow.hurt(p.damageSources().playerAttack(p),2);float base=full-cow.getHealth();
        equip(p,"belt",0,new ItemStack(item("heavyweight_belt")));
        cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),2);
        near(t,full-cow.getHealth(),base*1.3,"heavyweight actual physical hit");
        equip(p,"belt",0,ItemStack.EMPTY);
        equip(p,"ring",0,new ItemStack(item("lucky_ring")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.2F)seed++;
        p.getRandom().setSeed(seed);cow.setHealth(full);cow.invulnerableTime=0;cow.hurt(p.damageSources().playerAttack(p),2);
        near(t,full-cow.getHealth(),base*2,"lucky actual double damage");
        equip(p,"ring",0,ItemStack.EMPTY);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,200));
        equip(p,"head",0,new ItemStack(item("pure_blood_headband")));
        t.assertTrue(!p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"cleanse actual harmful effect");
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,200));p.tick();p.doTick();
        t.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"cleanse respects cooldown");
        t.succeed();
    }
    @GameTest(template="empty") public static void peacefulActualExperienceAndMining(GameTestHelper t){
        var p=player(t);p.giveExperiencePoints(40);near(t,p.totalExperience,40,"base XP");
        equip(p,"ring",0,new ItemStack(item("wisdom_ring")));p.giveExperiencePoints(40);
        near(t,p.totalExperience,90,"wisdom actual XP");
        equip(p,"ring",1,new ItemStack(item("wisdom_ring")));p.giveExperiencePoints(40);
        near(t,p.totalExperience,140,"wisdom duplicates do not stack");
        p.giveExperiencePoints(-20);near(t,p.totalExperience,120,"XP expense is unchanged");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        p.setOnGround(true);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_PICKAXE));
        float base=p.getDestroySpeed(stone);
        equip(p,"ring",0,new ItemStack(item("worker_ring")));
        p.setOnGround(true);
        near(t,p.getDestroySpeed(stone),base*1.25,"actual mining speed");
        equip(p,"ring",1,new ItemStack(item("worker_ring")));
        p.setOnGround(true);
        near(t,p.getDestroySpeed(stone),base*1.25,"worker duplicates do not stack");
        p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
        near(t,p.getDestroySpeed(stone),1,"hand does not gain worker bonus");
        t.succeed();
    }
    @GameTest(template="empty") public static void bossAccessoriesSlotsAndEffects(GameTestHelper t){
        var p=player(t);
        for(var spec:org.slavicmyths.content.accessories.BossAccessories.SPECS){
            var stack=new ItemStack(item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"boss rarity "+spec.id());
            equip(p,spec.slot(),0,stack);
            t.assertTrue(org.slavicmyths.content.accessories.BossAccessories.wears(p,spec.id()),"boss equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);
            t.assertTrue(!org.slavicmyths.content.accessories.BossAccessories.wears(p,spec.id()),"boss removed "+spec.id());
        }
        equip(p,"necklace",0,new ItemStack(item("swamp_guard_necklace")));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,200));
        near(t,p.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN).getDuration(),100,"swamp slows half duration");
        p.removeAllEffects();equip(p,"necklace",0,ItemStack.EMPTY);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,200));
        near(t,p.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN).getDuration(),200,"swamp removed");
        t.succeed();
    }
    @GameTest(template="empty") public static void earlyInactiveSlots(GameTestHelper t){
        var p=player(t);var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
        for(var entry:org.slavicmyths.content.accessories.Accessories.SLOTS.entrySet()){
            equip(p,entry.getValue(),0,new ItemStack(item(entry.getKey())));
            t.assertTrue(org.slavicmyths.content.accessories.Accessories.wears(p,entry.getKey()),"active "+entry.getKey());
            inv.setSlotActive(entry.getValue(),0,false);
            t.assertTrue(!org.slavicmyths.content.accessories.Accessories.wears(p,entry.getKey()),"inactive "+entry.getKey());
            inv.setSlotActive(entry.getValue(),0,true);equip(p,entry.getValue(),0,ItemStack.EMPTY);
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeSecondWindActualLethalDamage(GameTestHelper t){
        var p=player(t);equip(p,"charm",0,new ItemStack(item("second_wind_charm")));
        p.setHealth(2);p.invulnerableTime=0;p.hurt(p.damageSources().fall(),100);
        t.assertTrue(p.isAlive(),"second wind prevents ordinary lethal damage");
        near(t,p.getHealth(),p.getMaxHealth()*.30,"second wind restores thirty percent");
        p.invulnerableTime=0;p.hurt(p.damageSources().fall(),100);
        t.assertTrue(!p.isAlive(),"second wind cannot repeat during ten minute cooldown");
        var q=player(t);equip(q,"charm",0,new ItemStack(item("second_wind_charm")));
        q.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.TOTEM_OF_UNDYING));
        q.setHealth(2);q.invulnerableTime=0;q.hurt(q.damageSources().fall(),100);
        t.assertTrue(q.isAlive()&&q.getOffhandItem().isEmpty(),"vanilla totem takes priority");
        t.assertTrue(org.slavicmyths.rpg.PathData.data(q).getLong("ExchangeAccessorySecondWind")==0,"totem does not consume accessory cooldown");
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeCatalogAndNativeSlots(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.ExchangeAccessories.SPECS;
        var catalog=org.slavicmyths.content.accessories.ExchangeAccessoryMenu.CATALOG;
        t.assertTrue(specs.size()==16&&catalog.size()==4,"sixteen accessories and four vendors");
        t.assertTrue(catalog.stream().map(List::size).toList().equals(List.of(4,4,5,3)),"approved vendor distribution");
        var ids=new HashSet<String>();int epic=0;
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique spec "+spec.id());
            var stack=new ItemStack(org.slavicmyths.content.accessories.ExchangeAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            if(spec.rarity()==Rarity.EPIC)epic++;else t.assertTrue(spec.rarity()==Rarity.RARE,"rare "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);
            t.assertTrue(org.slavicmyths.content.accessories.ExchangeAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);
            t.assertTrue(!org.slavicmyths.content.accessories.ExchangeAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var offers=new HashSet<String>();
        for(var vendor:catalog)for(var offer:vendor){
            t.assertTrue(offers.add(offer.id()),"unique exchange "+offer.id());
            t.assertTrue(offer.output().is(item(offer.id()))&&offer.needs().length>0,"exchange output and price "+offer.id());
            t.assertTrue(!org.slavicmyths.content.accessories.ExchangeAccessoryMenu.canBuyMaterials(p,offer),"empty inventory cannot purchase "+offer.id());
        }
        t.assertTrue(epic==2&&offers.equals(ids),"exact catalog and rarity coverage");t.succeed();
    }
    @GameTest(template="empty") public static void exchangeHealthAndHealing(GameTestHelper t){
        var p=player(t);var health=net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
        double base=p.getAttributeValue(health);p.setHealth(10);
        equip(p,"belt",0,new ItemStack(item("vitality_belt")));
        near(t,p.getAttributeValue(health),base*1.30,"vitality maximum health");
        near(t,p.getHealth(),10,"vitality does not heal on equip");
        p.setHealth(p.getMaxHealth());equip(p,"belt",0,ItemStack.EMPTY);
        near(t,p.getAttributeValue(health),base,"vitality removed");near(t,p.getHealth(),base,"health clamped after removal");
        equip(p,"necklace",0,new ItemStack(item("longevity_necklace")));
        p.setHealth(10);p.heal(4);near(t,p.getHealth(),16,"longevity healing multiplier");
        equip(p,"necklace",0,ItemStack.EMPTY);p.setHealth(10);p.heal(4);near(t,p.getHealth(),14,"longevity removed");
        p.setHealth(10);equip(p,"ring",0,new ItemStack(item("vital_regen_ring")));
        near(t,p.getHealth(),11,"regeneration one health");
        p.tick();p.doTick();near(t,p.getHealth(),11,"regeneration cannot repeat immediately");
        equip(p,"ring",0,ItemStack.EMPTY);p.tick();p.doTick();near(t,p.getHealth(),11,"regeneration removed");
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeAttributesAndFallDamage(GameTestHelper t){
        var p=player(t);
        var speed=net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED;
        var resistance=net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE;
        double base=p.getAttributeValue(speed),kb=p.getAttributeValue(resistance);
        equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));
        equip(p,"ring",1,new ItemStack(item("weapon_master_ring")));
        near(t,p.getAttributeValue(speed),base*1.25,"weapon master no duplicate stacking");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        near(t,p.getAttributeValue(speed),base,"weapon master removed");
        equip(p,"belt",0,new ItemStack(item("heavyweight_belt")));
        near(t,p.getAttributeValue(resistance),kb+.50,"heavyweight resistance");
        equip(p,"belt",0,new ItemStack(item("catstep_belt")));
        near(t,p.getAttributeValue(resistance),kb,"heavyweight removed");
        near(t,damage(p,p.damageSources().fall()),5,"catstep fall damage");
        equip(p,"belt",0,ItemStack.EMPTY);near(t,damage(p,p.damageSources().fall()),10,"catstep removed");
        t.succeed();
    }
    @GameTest(template="empty") public static void exchangeSkillCooldownAndRetry(GameTestHelper t){
        var p=player(t);
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"probe",true,100),100,"base cooldown");
        equip(p,"head",0,new ItemStack(item("spellcaster_headband")));
        equip(p,"ring",0,new ItemStack(item("weapon_master_ring")));
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"magic",true,100),75,"spellcaster active cooldown");
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"physical",false,100),85,"weapon master active cooldown");
        equip(p,"ring",1,new ItemStack(item("timeless_ring")));
        long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>=.20F)seed++;
        p.getRandom().setSeed(seed);
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"retry",true,100),0,"timeless grants immediate retry");
        p.getRandom().setSeed(seed);
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"retry",true,100),75,"retry cannot recursively reset itself");
        p.getRandom().setSeed(seed);
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"different",true,100),0,"retry scoped by skill");
        equip(p,"head",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        near(t,org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,"unequipped",true,100),100,"no unequipped bonus");
        t.succeed();
    }

    @GameTest(template="empty") public static void netherAccessoryRegistryAndRewards(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.NetherAccessories.SPECS;var ids=new HashSet<String>();
        t.assertTrue(specs.size()==13,"all Nether accessories");
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique Nether item "+spec.id());
            var stack=new ItemStack(org.slavicmyths.content.accessories.NetherAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.content.accessories.NetherAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.content.accessories.NetherAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);
        for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        t.assertTrue(org.slavicmyths.content.accessories.NetherAccessories.bossReward("posten")==item("four_faces_accessory_crown"),"Posten reward");
        t.assertTrue(org.slavicmyths.content.accessories.NetherAccessories.bossReward("magma")==item("volcanic_heart_ring"),"Magma reward");
        t.assertTrue(org.slavicmyths.content.accessories.NetherAccessories.bossReward("guardian_head")==item("living_roots_belt"),"Guardian reward");
        t.assertTrue(org.slavicmyths.content.accessories.NetherAccessories.bossReward("zharenitsa_head")==item("absorbed_flame_necklace"),"Zharenitsa reward");
        t.succeed();
    }
    @GameTest(template="empty") public static void salamanderActualEnvironmentalDamage(GameTestHelper t){
        var p=player(t);var sources=p.damageSources();
        float lava=damage(p,sources.lava()),floor=damage(p,sources.hotFloor()),fire=damage(p,sources.inFire());
        t.assertTrue(lava>0&&floor>0&&fire>0,"environmental baseline");
        equip(p,"belt",0,new ItemStack(item("salamander_belt")));
        near(t,damage(p,sources.lava()),0,"lava immunity");
        near(t,damage(p,sources.hotFloor()),0,"magma block immunity");
        near(t,damage(p,sources.inFire()),fire,"ordinary fire remains");
        equip(p,"belt",0,ItemStack.EMPTY);
        near(t,damage(p,sources.lava()),lava,"lava after unequip");
        near(t,damage(p,sources.hotFloor()),floor,"hot floor after unequip");
        t.succeed();
    }
    @GameTest(template="empty") public static void iceCrownFriendlyProjectilesAndDamage(GameTestHelper t){
        var p=player(t);var level=t.getLevel();level.addNewPlayer(p);
        var a=org.slavicmyths.morozko.FrostContent.MIRROR_ENTITY.get().create(level);
        var b=org.slavicmyths.morozko.FrostContent.MIRROR_ENTITY.get().create(level);
        var enemy=EntityType.ZOMBIE.create(level);
        t.assertTrue(a!=null&&b!=null&&enemy!=null,"ice copies and enemy");
        try{
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
            a.configure(p);a.crownSide(1);b.configure(p);b.crownSide(-1);
            var shot=new net.minecraft.world.entity.projectile.Arrow(level,p,new ItemStack(Items.ARROW),p.getMainHandItem());
            var ca=new net.minecraft.world.entity.projectile.Arrow(level,a,new ItemStack(Items.ARROW),a.getMainHandItem());
            var cb=new net.minecraft.world.entity.projectile.Arrow(level,b,new ItemStack(Items.ARROW),b.getMainHandItem());
            t.assertTrue(!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(shot,a)&&!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(shot,b),"owner arrow skips both copies");
            t.assertTrue(!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(ca,b)&&!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(cb,a)&&!org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(ca,p),"copies skip each other and owner");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.canCollide(ca,enemy),"enemy remains hittable");
            var base=enemy.getHealth();
            t.assertTrue(enemy.hurt(enemy.damageSources().arrow(shot,p),4),"player arrow damage");
            float after=enemy.getHealth();int window=enemy.invulnerableTime;
            t.assertTrue(after<base,"owner hit recorded");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.hurt(ca,enemy,enemy.damageSources().arrow(ca,a),4),"copy one hits during owner cooldown");
            float second=enemy.getHealth();
            t.assertTrue(second<after&&enemy.invulnerableTime==window,"first clone damage without altering native cooldown");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.hurt(cb,enemy,enemy.damageSources().arrow(cb,b),4),"copy two hits during owner cooldown");
            t.assertTrue(enemy.getHealth()<second&&enemy.invulnerableTime==window,"second clone damage without altering native cooldown");
            t.assertTrue(!enemy.hurt(enemy.damageSources().arrow(shot,p),4),"ordinary duplicate still respects native cooldown");
            t.assertTrue(org.slavicmyths.morozko.FrostMirrorProjectiles.aim(Vec3.ZERO,new Vec3(32,0,0),3).y>0,"long range arrow uses ballistic compensation");
        }finally{a.discard();b.discard();enemy.discard();p.discard();}
        t.succeed();
    }
    @GameTest(template="empty") public static void winterRegionalAccessoriesRegistry(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.SPECS;var ids=new HashSet<String>();
        t.assertTrue(specs.size()==12,"all twelve regional winter items");
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique winter item "+spec.id());var stack=new ItemStack(org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        t.succeed();
    }
    @GameTest(template="empty") public static void winterRegionalColdAndFrostbite(GameTestHelper t){
        var p=player(t);float base=damage(p,p.damageSources().freeze());
        equip(p,"necklace",0,new ItemStack(item("ice_crystal_necklace")));near(t,damage(p,p.damageSources().freeze()),base*.7,"cold resistance");
        equip(p,"head",0,new ItemStack(item("northern_traveler_headband")));near(t,damage(p,p.damageSources().freeze()),0,"freeze immunity");
        equip(p,"head",0,new ItemStack(item("auka_crown")));near(t,org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.frostDuration(p,120),180,"frost duration");near(t,org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.frostDamage(p,10),13.5,"frost damage");
        equip(p,"necklace",0,new ItemStack(item("eternal_winter_necklace")));near(t,org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.scaleRadius(p,8),10,"ice radius");t.assertTrue(org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.longShot(p),"ice range");
        equip(p,"head",0,ItemStack.EMPTY);equip(p,"necklace",0,ItemStack.EMPTY);
        near(t,org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.frostDuration(p,120),120,"duration after unequip");near(t,org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.scaleRadius(p,8),8,"radius after unequip");
        t.succeed();
    }
    @GameTest(template="empty") public static void trialKeyAndCasketRules(GameTestHelper t){
        var rng=new Random(731);var E=org.slavicmyths.dungeon.TrialRewardRules.Enemy.FINAL;var L=org.slavicmyths.dungeon.TrialRewardRules.Key.LEGENDARY;
        int doubles=0;
        for(int i=0;i<10000;i++){var keys=org.slavicmyths.dungeon.TrialRewardRules.keys(E,0,0,rng);long count=keys.stream().filter(k->k==L).count();t.assertTrue(count>=1&&count<=2,"one or two legendary final keys");if(count==2)doubles++;}
        t.assertTrue(doubles>400&&doubles<600,"5 percent bonus legendary: "+doubles);
        near(t,org.slavicmyths.dungeon.TrialRewardRules.chance(org.slavicmyths.dungeon.TrialRewardRules.Enemy.NORMAL,org.slavicmyths.dungeon.TrialRewardRules.Key.NORMAL,3,0),.0875,"Looting III relative bonus");
        for(var tier:org.slavicmyths.dungeon.TrialRewardRules.Key.values())for(int i=0;i<500;i++){
            var items=org.slavicmyths.dungeon.TrialRewardRules.casket(tier,org.slavicmyths.dungeon.TrialRegionalLoot.DESERT,5,rng);
            t.assertTrue(items.size()>=1&&items.size()<=3,"1 to 3 accessories");t.assertTrue(items.stream().map(x->x.id()).distinct().count()==items.size(),"no duplicates");
            t.assertTrue(items.stream().filter(x->x.rank()==org.slavicmyths.dungeon.TrialRewardRules.Rank.LEGENDARY).count()<=1,"one legendary maximum");
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void regionalDesertRegistryAndResistance(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.SPECS;var ids=new HashSet<String>();
        t.assertTrue(specs.size()==16,"all desert accessories");
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique desert item "+spec.id());var stack=new ItemStack(org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.catalogReady("desert"),"all desert catalog IDs registered");
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.ready("desert")==org.slavicmyths.dungeon.TrialRegionalLoot.ENABLED,"caskets remain disabled");
        equip(p,"head",0,new ItemStack(item("desert_traveler_headband")));
        var slow=new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,100);
        t.assertTrue(!p.addEffect(slow),"slowness rejected");equip(p,"head",0,ItemStack.EMPTY);
        t.assertTrue(p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,100)),"slow works after unequip");
        p.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        equip(p,"necklace",0,new ItemStack(item("chitin_necklace")));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,100));
        t.assertTrue(p.getEffect(net.minecraft.world.effect.MobEffects.POISON).getDuration()==70,"30% poison duration");
        p.removeEffect(net.minecraft.world.effect.MobEffects.POISON);equip(p,"necklace",0,ItemStack.EMPTY);
        equip(p,"necklace",0,new ItemStack(item("scorching_sun_necklace")));
        near(t,org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.solarRadius(p,5),6.5,"solar radius");
        near(t,org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.solarSkill(p,10),13.5,"solar skill");
        t.succeed();
    }
    @GameTest(template="empty") public static void regionalDesertPoisonAttribution(GameTestHelper t){
        var p=player(t);var level=t.getLevel();level.addNewPlayer(p);
        var target=EntityType.CREEPER.create(level);
        t.assertTrue(target!=null,"poison test target");
        try{
            target.setPos(p.getX()+3,p.getY(),p.getZ());target.setNoAi(true);level.addFreshEntity(target);
            equip(p,"head",0,new ItemStack(item("venom_lord_crown")));
            equip(p,"ring",0,new ItemStack(item("venom_blood_ring")));
            equip(p,"necklace",0,new ItemStack(item("serpent_venom_necklace")));
            var poison=net.minecraft.world.effect.MobEffects.POISON;
            t.assertTrue(target.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison,100),p),"player poison application");
            t.assertTrue(target.getEffect(poison).getDuration()==150,"player poison duration bonus");
            near(t,org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.poisonMultiplier(p,target),1.3*1.35*1.15,"one toxicity level");
            for(int i=1;i<=5;i++)target.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison,100+i*20),p);
            near(t,org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.poisonMultiplier(p,target),1.3*1.35*1.75,"toxicity cap");
            target.setHealth(target.getMaxHealth());target.invulnerableTime=0;
            t.assertTrue(target.hurt(target.damageSources().magic(),1),"native poison damage");
            t.assertTrue(target.getMaxHealth()-target.getHealth()>2,"native poison receives source-tracked bonus");
            equip(p,"head",0,ItemStack.EMPTY);equip(p,"ring",0,ItemStack.EMPTY);equip(p,"necklace",0,ItemStack.EMPTY);
            near(t,org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.poisonMultiplier(p,target),1,"poison bonus removed");
        }finally{target.discard();p.discard();}
        t.succeed();
    }

    @GameTest(template="empty") public static void regionalSavannaRegistryAndTradeoffs(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.SPECS;
        t.assertTrue(specs.size()==14,"all original savanna accessories");
        var ids=new HashSet<String>();
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique savanna item "+spec.id());var stack=new ItemStack(org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.refresh(p);
        double health=p.getMaxHealth();
        equip(p,"necklace",0,new ItemStack(item("fragile_might_necklace")));
        org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.refresh(p);
        near(t,p.getMaxHealth(),health*.60,"fragile might health");near(t,org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.damageBonus(p),1,"fragile might damage");
        equip(p,"necklace",0,ItemStack.EMPTY);org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.refresh(p);near(t,p.getMaxHealth(),health,"health restored");
        equip(p,"belt",0,new ItemStack(item("saiga_belt")));
        near(t,org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.exhaustion(p,4),3,"25 percent less exhaustion");
        equip(p,"belt",0,ItemStack.EMPTY);
        equip(p,"ring",0,new ItemStack(item("swift_strike_ring")));equip(p,"ring",1,new ItemStack(item("swift_strike_ring")));
        var attr=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
        org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.refresh(p);
        near(t,attr.getModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","savanna_attack")).amount(),.20,"duplicate ring not stacked");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.catalogReady("savanna"),"all savanna reward IDs registered");
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.ready("savanna")==org.slavicmyths.dungeon.TrialRegionalLoot.ENABLED,"trial rewards stay off");
        t.succeed();
    }

    @GameTest(template="empty") public static void regionalBadlandsRegistryAndDefense(GameTestHelper t){
        var p=player(t);var specs=org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.SPECS;
        t.assertTrue(specs.size()==16,"all agreed badlands accessories");
        var ids=new HashSet<String>();
        for(var spec:specs){
            t.assertTrue(ids.add(spec.id()),"unique badlands item "+spec.id());var stack=new ItemStack(org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.item(spec.id()));
            t.assertTrue(stack.getRarity()==spec.rarity(),"rarity "+spec.id());
            t.assertTrue(CuriosApi.isStackValid(new SlotContext(spec.slot(),p,0,false,true),stack),"correct slot "+spec.id());
            equip(p,spec.slot(),0,stack);t.assertTrue(org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.wears(p,spec.id()),"equipped "+spec.id());
            equip(p,spec.slot(),0,ItemStack.EMPTY);t.assertTrue(!org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.wears(p,spec.id()),"unequipped "+spec.id());
        }
        var groups=org.slavicmyths.registry.ModItemGroup.items(10);for(var id:ids)t.assertTrue(groups.contains(item(id)),"creative "+id);
        org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.refresh(p);
        double hp=p.getMaxHealth();var armor=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        double base=armor.getValue();
        equip(p,"ring",0,new ItemStack(item("malachite_signet")));equip(p,"ring",1,new ItemStack(item("malachite_signet")));
        org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.refresh(p);near(t,armor.getValue(),base+4,"duplicate ring not stacked");
        equip(p,"ring",0,ItemStack.EMPTY);equip(p,"ring",1,ItemStack.EMPTY);
        equip(p,"necklace",0,new ItemStack(item("jasper_necklace")));
        org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.refresh(p);near(t,p.getMaxHealth(),hp+4,"jasper health");
        equip(p,"necklace",0,ItemStack.EMPTY);org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.refresh(p);near(t,p.getMaxHealth(),hp,"health restored");
        equip(p,"belt",0,new ItemStack(item("stone_step_belt")));near(t,org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.physicalReduction(p),.15,"stone step protection");
        equip(p,"belt",0,ItemStack.EMPTY);
        equip(p,"charm",0,new ItemStack(item("mountain_wanderer_charm")));
        near(t,damage(p,p.damageSources().fall()),3,"fall damage reduced 70 percent");
        equip(p,"charm",0,ItemStack.EMPTY);
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.catalogReady("badlands"),"all badlands rewards registered");
        t.assertTrue(org.slavicmyths.dungeon.TrialRegionalLoot.ready("badlands")==org.slavicmyths.dungeon.TrialRegionalLoot.ENABLED,"caskets remain disabled");
        p.discard();t.succeed();
    }

    @GameTest(template="empty") public static void netherProgressionRuneContracts(GameTestHelper t){
        var boots=new ItemStack(Items.DIAMOND_BOOTS);var sword=new ItemStack(Items.DIAMOND_SWORD);var bow=new ItemStack(Items.BOW);
        for(String id:org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.IDS){
            var rune=new ItemStack(org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.item(id));
            t.assertTrue(org.slavicmyths.content.runes.Runes.rune(rune).equals(id),"registered "+id);
            t.assertTrue(org.slavicmyths.content.runes.RuneDefinition.ALL.containsKey(id),"definition "+id);
            t.assertTrue(rune.getRarity()==(id.equals("navya_roots")?Rarity.RARE:Rarity.EPIC),"rarity "+id);
            t.assertTrue(org.slavicmyths.content.runes.Runes.compatible(boots,id)==id.equals("navya_roots"),"boots "+id);
            t.assertTrue(org.slavicmyths.content.runes.Runes.compatible(sword,id)!=id.equals("navya_roots"),"melee "+id);
            t.assertTrue(!org.slavicmyths.content.runes.Runes.compatible(bow,id),"not bow "+id);
            t.assertTrue(org.slavicmyths.content.runes.Runes.installationReason(1,2,2,List.of(id),id,true).equals("duplicate_rune"),"no duplicate "+id);
        }
        for(int marks=0;marks<=5;marks++)near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.debtBonus(marks),.08*marks,"debt "+marks);
        near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.hungerHeal(20,15,20),2,"normal hunger");
        near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.hungerHeal(100,15,20),4,"normal cap");
        near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.hungerHeal(20,5,20),4,"low health hunger");
        near(t,org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.hungerHeal(100,5,20),6,"low health cap");
        near(t,.85*(1+org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.slowCorrection(0)),.925,"half slowness I");
        near(t,.70*(1+org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.slowCorrection(1)),.85,"half slowness II");
        t.succeed();
    }

    @GameTest(template="empty") public static void sisterRuneContracts(GameTestHelper t){
        var sword=new ItemStack(Items.DIAMOND_SWORD);var axe=new ItemStack(Items.DIAMOND_AXE);var bow=new ItemStack(Items.BOW);
        var crossbow=new ItemStack(Items.CROSSBOW);var shield=new ItemStack(Items.SHIELD);var helmet=new ItemStack(Items.DIAMOND_HELMET);
        var boots=new ItemStack(Items.DIAMOND_BOOTS);
        var ids=org.slavicmyths.content.runes.sisters.SisterRunes.IDS;
        t.assertTrue(ids.size()==7&&new HashSet<>(ids).size()==7,"seven new runes");
        for(String id:ids){
            var rune=new ItemStack(org.slavicmyths.content.runes.sisters.SisterRunes.item(id));
            t.assertTrue(org.slavicmyths.content.runes.Runes.rune(rune).equals(id),"registered "+id);
            t.assertTrue(org.slavicmyths.content.runes.RuneDefinition.ALL.containsKey(id),"definition "+id);
            t.assertTrue(rune.getRarity()==(Set.of("crushing_pressure","icy_fever","fiery_retribution").contains(id)?Rarity.RARE:Rarity.EPIC),"rarity "+id);
            for(var stack:List.of(sword,axe,bow,crossbow,shield,helmet,boots)){
                boolean supported=org.slavicmyths.content.runes.sisters.SisterRunes.supports(stack,id);
                t.assertTrue(org.slavicmyths.content.runes.Runes.compatible(stack,id)==(supported&&org.slavicmyths.content.runes.Runes.capacity(stack)>0),"compatibility "+id);
            }
            t.assertTrue(org.slavicmyths.content.runes.Runes.installationReason(1,2,2,List.of(id),id,true).equals("duplicate_rune"),"no duplicate "+id);
        }
        t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.supports(axe,"fracture"),"axe fracture");
        t.assertTrue(!org.slavicmyths.content.runes.sisters.SisterRunes.supports(sword,"fracture"),"not sword fracture");
        t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.supports(bow,"icy_fever")&&org.slavicmyths.content.runes.sisters.SisterRunes.supports(crossbow,"icy_fever"),"ranged fever");
        t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.supports(shield,"fiery_retribution"),"shield wave");
        t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.supports(helmet,"cursed_gaze")&&!org.slavicmyths.content.runes.sisters.SisterRunes.supports(boots,"cursed_gaze"),"helmet gaze");
        t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.nextFracture(-1)==0&&org.slavicmyths.content.runes.sisters.SisterRunes.nextFracture(0)==1&&org.slavicmyths.content.runes.sisters.SisterRunes.nextFracture(1)==2&&org.slavicmyths.content.runes.sisters.SisterRunes.nextFracture(2)==2,"fracture tiers");
        t.assertTrue(org.slavicmyths.content.runes.sisters.SisterRunes.belowHarvestThreshold(7,100)&&!org.slavicmyths.content.runes.sisters.SisterRunes.belowHarvestThreshold(8,100),"strict eight percent threshold");
        t.assertTrue(org.slavicmyths.content.runes.sisters.TremorRune.ITEM.get().getDefaultInstance().getRarity()==Rarity.EPIC,"original tremor rarity retained");
        t.succeed();
    }
}
