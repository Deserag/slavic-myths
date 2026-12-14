package org.slavicmyths.content.weapons.badlands;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.badlands.BasiliskStone;
import org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind;

@EventBusSubscriber(modid="slavicmyths")
public final class BadlandsCombat {
    private static final String SHOT=BadlandsWeaponState.SPEAR_SHOT,HEAT=BadlandsWeaponState.HEAT,HOT=BadlandsWeaponState.OVERHEATED,WARD=BadlandsWeaponState.WARD;
    private record Zone(ServerLevel world,Vec3 at,long expires,int mode){}
    private record Pulse(ServerLevel world,Vec3 at,long due,float damage,int kind){}
    private static final class State {final List<Zone> zones=new ArrayList<>();final List<Pulse> pulses=new ArrayList<>();}
    private static final Map<UUID,State> ACTIVE=new HashMap<>();
    private static final net.minecraft.resources.ResourceLocation ARMOR=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","badlands_gold_armor");
    public static int cooldown(Kind kind,int slot){return kind.spec.cooldownTicks(slot);}
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    public static boolean ready(ServerPlayer p,Kind k,int i){return PathData.data(p).getLong(k.key(i))<=now(p);}
    private static void commit(ServerPlayer p,ItemStack s,Kind k,int i,int wear){
        PathData.data(p).putLong(k.key(i),now(p)+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,cooldown(k,i)));if(!p.hasInfiniteMaterials())s.hurtAndBreak(wear,p,EquipmentSlot.MAINHAND);p.swing(InteractionHand.MAIN_HAND,true);
    }
    public static ItemStack ammo(Player p,Item type){for(var s:p.getInventory().offhand)if(s.is(type))return s;for(var s:p.getInventory().items)if(s.is(type))return s;return ItemStack.EMPTY;}
    private static boolean control(ServerPlayer p,LivingEntity t){return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t);}
    private static boolean legal(ServerPlayer p,LivingEntity t){return CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA);}
    private static boolean enemy(ServerPlayer p,LivingEntity t){return legal(p,t)&&(CombatTargeting.isEnemy(p,t,CombatTargeting.Context.ACQUIRE)||t==p.getLastHurtMob()||t==p.getLastHurtByMob()||t instanceof ServerPlayer);}
    private static boolean clear(ServerPlayer p,Vec3 a,Vec3 b){return p.serverLevel().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;}
    private static List<LivingEntity> area(ServerPlayer p,Vec3 c,double radius){return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(c,c).inflate(radius),t->enemy(p,t)&&t.getBoundingBox().getCenter().distanceToSqr(c)<=radius*radius&&clear(p,c,t.getBoundingBox().getCenter())).stream().limit(32).toList();}
    private static boolean hit(ServerPlayer p,LivingEntity t,float d){return legal(p,t)&&t.hurt(MythDamageSources.periodic("badlands_weapon_skill",p),d);}
    private static void effect(ServerPlayer p,LivingEntity t,net.minecraft.core.Holder<MobEffect> e,int ticks,int amp){if(control(p,t))t.addEffect(new MobEffectInstance(e,ticks,amp));}
    private static void fx(ServerPlayer p,Vec3 c,ParticleOptions type,int n,double spread){p.serverLevel().sendParticles(type,c.x,c.y,c.z,n,spread,spread,spread,.025);}
    private static BlockParticleOption mineral(int kind){return new BlockParticleOption(ParticleTypes.BLOCK,(kind==1?Blocks.GOLD_ORE:kind==2?Blocks.TERRACOTTA:kind==3?Blocks.STONE:Blocks.COPPER_ORE).defaultBlockState());}
    private static void ring(ServerPlayer p,Vec3 c,double radius,ParticleOptions part){for(int i=0;i<16;i++){double a=i*Math.PI/8;fx(p,c.add(Math.cos(a)*radius,.1,Math.sin(a)*radius),part,1,0);}}
    private static void push(ServerPlayer p,LivingEntity t,Vec3 c,double n,double y){if(!control(p,t))return;Vec3 v=t.position().subtract(c).multiply(1,0,1).normalize();t.push(v.x*n,y,v.z*n);t.hurtMarked=true;}
    private static void pulse(ServerPlayer p,Vec3 pos,int delay,float damage,int kind){
        var s=ACTIVE.computeIfAbsent(p.getUUID(),x->new State());if(s.pulses.size()<24&&p.serverLevel().hasChunkAt(BlockPos.containing(pos)))s.pulses.add(new Pulse(p.serverLevel(),pos,now(p)+delay,damage,kind));
    }
    public static boolean shot(ServerPlayer p,ItemStack model,float damage,int mode,float yaw,float speed,boolean gravity){
        var a=new WeaponProjectile(p.serverLevel(),p,model.copyWithCount(1),false,true);
        a.configureDesert(damage,mode==1?100:0,false,mode==2?4:0);a.setNoGravity(!gravity);a.getPersistentData().putBoolean(BadlandsWeaponState.WEAPON_SHOT,true);
        if(mode>=0)a.getPersistentData().putInt(SHOT,mode+1);
        a.shootFromRotation(p,p.getXRot(),p.getYRot()+yaw,0,speed,0);
        return p.serverLevel().addFreshEntity(a);
    }
    public static void bowRelease(ServerPlayer p,ItemStack s,int duration){
        if(p.getMainHandItem()!=s||!p.isAlive()||p.isSpectator()||BasiliskStone.frozen(p)||duration<12)return;
        int mode=BadlandsWeapons.mode(s);if(!ready(p,Kind.GREAT_BOW,mode)||mode!=0&&duration<30)return;
        var ammo=ammo(p,BadlandsWeapons.SPEAR_ARROW.get());if(!p.hasInfiniteMaterials()&&ammo.isEmpty())return;
        float charge=Math.min(1,duration/30F),speed=1.2F+2.0F*charge;
        int count=mode==3?5:1;boolean fired=false;
        for(int i=0;i<count;i++){
            if(!p.hasInfiniteMaterials()&&ammo.isEmpty()){ammo=ammo(p,BadlandsWeapons.SPEAR_ARROW.get());if(ammo.isEmpty())break;}
            float damage=mode==0?50*charge:mode==1?54:mode==2?60:28;
            if(shot(p,new ItemStack(BadlandsWeapons.SPEAR_ARROW.get()),damage,mode,(i-(count-1)/2F)*5,speed,true)){fired=true;if(!p.hasInfiniteMaterials())ammo.shrink(1);}
        }
        if(fired){BadlandsWeapons.mode(s,0);commit(p,s,Kind.GREAT_BOW,mode,1);p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.ARROW_SHOOT,SoundSource.PLAYERS,1,.65F);}
    }
    public static boolean basiliskShot(WeaponProjectile a){return a.getPersistentData().getInt(SHOT)>0;}
    public static void impact(WeaponProjectile a,Vec3 location,LivingEntity target){
        if(!(a.getOwner() instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||p.level()!=a.level()||!basiliskShot(a))return;
        int mode=a.getPersistentData().getInt(SHOT)-1;Vec3 c=target==null?location:target.position();
        // Keep the zone just above the impact surface and never replace blocks.
        if(target==null)c=c.add(0,.15,0);
        var s=ACTIVE.computeIfAbsent(p.getUUID(),x->new State());while(s.zones.size()>=3)s.zones.removeFirst();
        s.zones.add(new Zone(p.serverLevel(),c,now(p)+160,mode));ring(p,c,3,mineral(3));
        if(target!=null)stone(p,target,mode==0?20:30,mode==1);
    }
    private static void stone(ServerPlayer p,LivingEntity t,int gain,boolean poison){
        if(!control(p,t))return;
        if(poison)t.addEffect(new MobEffectInstance(MobEffects.POISON,60,0));
        if(t instanceof ServerPlayer q){BasiliskStone.expose(q,gain);return;}
        var n=t.getPersistentData();long time=t.level().getGameTime();
        if(n.getLong("BadlandsStoneImmune")>time||t.getType().is(CombatTargeting.BOSS))return;
        int amount=n.getLong("BadlandsStoneLast")+60<time?0:n.getInt("BadlandsStone");
        amount=Math.min(100,amount+gain);n.putLong("BadlandsStoneLast",time);n.putInt("BadlandsStone",amount);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,amount>=75?3:amount>=50?2:0));
        if(amount==100){n.putLong("BadlandsStoneFrozenUntil",time+50);t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,6));t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,50,4));n.putLong("BadlandsStoneImmune",time+140);n.putInt("BadlandsStone",0);}
    }
    public static void armorWear(ServerPlayer p,LivingEntity t){
        if(!legal(p,t))return;var a=t.getAttribute(Attributes.ARMOR);if(a==null)return;
        var n=t.getPersistentData();long now=t.level().getGameTime();
        int stacks=n.getLong(BadlandsWeaponState.ARMOR_END)>now?Math.min(3,n.getInt(BadlandsWeaponState.ARMOR_STACKS)+1):1;
        a.removeModifier(ARMOR);a.addTransientModifier(new AttributeModifier(ARMOR,-2.0*stacks,AttributeModifier.Operation.ADD_VALUE));
        n.putLong(BadlandsWeaponState.ARMOR_END,now+160);n.putInt(BadlandsWeaponState.ARMOR_STACKS,stacks);
    }
    @SubscribeEvent public static void suppressPetrifiedAttack(LivingIncomingDamageEvent e){
        if(e.getSource().getEntity() instanceof LivingEntity t&&t.getPersistentData().getLong("BadlandsStoneFrozenUntil")>t.level().getGameTime())e.setCanceled(true);
    }
    @SubscribeEvent public static void expireArmor(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof LivingEntity t)||t.level().isClientSide)return;
        long time=t.level().getGameTime();
        if(t.getPersistentData().getLong("BadlandsStoneFrozenUntil")>time){
            if(t instanceof Mob m)m.getNavigation().stop();
            t.setDeltaMovement(0,Math.min(0,t.getDeltaMovement().y),0);t.hurtMarked=true;
        }
        if(!t.getPersistentData().contains(BadlandsWeaponState.ARMOR_END))return;
        if(t.level().getGameTime()>=t.getPersistentData().getLong(BadlandsWeaponState.ARMOR_END)){
            var a=t.getAttribute(Attributes.ARMOR);if(a!=null)a.removeModifier(ARMOR);t.getPersistentData().remove(BadlandsWeaponState.ARMOR_END);t.getPersistentData().remove(BadlandsWeaponState.ARMOR_STACKS);
        }
    }
    /** A breakable, temporary clay shell. Never overwrite blocks, fluids or occupied cells. */
    private static boolean burial(ServerPlayer p,LivingEntity t,ItemStack held){
        if(!control(p,t)||t.getBbWidth()>1.2F||t.getBbHeight()>2.7F)return false;
        var w=p.serverLevel();
        var plan=org.slavicmyths.badlands.ClayGolemBurialPlan.at(t.getX(),t.getY(),t.getZ());
        if(!plan.valid())return false;
        var shell=plan.shell().stream().map(c->new BlockPos(c.x(),c.y(),c.z())).toList();
        var block=org.slavicmyths.registry.ModBlocks.CLAY_GOLEM_TEMP.get();
        for(var b:shell)if(!w.hasChunkAt(b)||b.getY()<=w.getMinBuildHeight()||b.getY()>=w.getMaxBuildHeight()||!w.getWorldBorder().isWithinBounds(b)||!w.getBlockState(b).isAir()||!w.getFluidState(b).isEmpty()||!w.mayInteract(p,b)||!p.mayUseItemAt(b,net.minecraft.core.Direction.UP,held)||!w.getEntitiesOfClass(LivingEntity.class,new AABB(b),LivingEntity::isAlive).isEmpty())return false;
        var made=new ArrayList<BlockPos>();
        for(var b:shell){
            var snapshot=net.neoforged.neoforge.common.util.BlockSnapshot.create(w.dimension(),w,b);
            if(!w.setBlock(b,block.defaultBlockState(),3))break;
            if(net.neoforged.neoforge.event.EventHooks.onBlockPlace(p,snapshot,net.minecraft.core.Direction.UP)){
                w.removeBlock(b,false);break;
            }
            if(!(w.getBlockEntity(b) instanceof org.slavicmyths.badlands.ClayTemporaryTile tile)){w.removeBlock(b,false);break;}
            tile.bind(p.getUUID(),w.getGameTime()+100);w.scheduleTick(b,block,100);made.add(b);
        }
        if(made.size()==shell.size())return true;
        for(var b:made)if(w.getBlockEntity(b) instanceof org.slavicmyths.badlands.ClayTemporaryTile tile&&tile.belongsTo(p.getUUID()))w.removeBlock(b,false);
        return false;
    }
    private static boolean summon(ServerPlayer p,boolean clay){
        boolean ok=false;
        // Two at most per owner and type, with the old constructs removed before replacement.
        var w=p.serverLevel();
        for(var e:w.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(40),e->e.getPersistentData().hasUUID(BadlandsWeaponState.PLAYER_OWNER)&&e.getPersistentData().getUUID(BadlandsWeaponState.PLAYER_OWNER).equals(p.getUUID())&&(clay?e instanceof org.slavicmyths.entity.boss.badlands.ClayGolemMinion:e instanceof org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem)))e.discard();
        for(int i=0;i<2;i++){
            var at=p.position().add(i==0?1.8:-1.8,0,0);
            Mob m;if(clay){var g=org.slavicmyths.registry.ModEntities.CLAY_GOLEM_MINION.get().create(w);if(g==null)continue;g.bindPlayer(p);m=g;}else{var g=org.slavicmyths.registry.ModEntities.COPPER_TRIAL_GOLEM.get().create(w);if(g==null)continue;g.bindPlayer(p);m=g;}
            m.setPos(at);if(w.noCollision(m)&&w.addFreshEntity(m))ok=true;
        }return ok;
    }
    public static LivingEntity summonTarget(ServerPlayer p,Mob m){
        var t=p.getLastHurtMob();if(t!=null&&t.isAlive()&&t.distanceToSqr(m)<400&&enemy(p,t)&&m.hasLineOfSight(t))return t;
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,m.getBoundingBox().inflate(12),q->q instanceof Enemy&&enemy(p,q)&&m.hasLineOfSight(q)).stream().min(Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
    }
    private static int heat(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(HEAT);}
    private static void heat(ItemStack s,int h){var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();int value=Math.clamp(h,0,100);n.putInt(HEAT,value);if(value==100)n.putBoolean(HOT,true);else if(value<=40)n.remove(HOT);s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));}
    public static void use(ServerPlayer p,ItemStack s,Kind k,WeaponInputHandler.Action action){
        int i=k.slot(action);if(i<0||!p.isAlive()||p.isSpectator()||p.getMainHandItem()!=s||p.isShiftKeyDown()!=(action.id()>=2)||!ready(p,k,i)||BasiliskStone.frozen(p))return;
        var ray=org.slavicmyths.content.weapons.desert.DesertWeaponTargeting.trace(p,k.rank==0?7:22);var t=ray.target();
        Vec3 aim=t==null?ray.end().subtract(p.getLookAngle().scale(.2)):t.position();
        Vec3 dir=p.getLookAngle().multiply(1,0,1).normalize();boolean ok=true;
        switch(k){
            case SWORD,AXE,BERDYSH,MACE,SCYTHE -> {double radius=k==Kind.BERDYSH||k==Kind.SCYTHE?5:3.5;for(var q:area(p,p.position().add(0,1,0),radius)){if(k!=Kind.MACE&&q.position().subtract(p.position()).normalize().dot(dir)<-.1)continue;hit(p,q,k.damage+5);push(p,q,p.position(),.45,.08);}ring(p,p.position(),radius,mineral(0));}
            case SPEAR -> ok=shot(p,s,25,-1,0,2.4F,true);
            case HORN -> {if(i==0){for(var q:area(p,p.position().add(dir.scale(3)).add(0,1,0),6)){hit(p,q,32);push(p,q,p.position(),1.1,.25);}for(int n=1;n<=6;n++)ring(p,p.position().add(dir.scale(n)),n*.4,ParticleTypes.CLOUD);}else for(int n=1;n<=6;n++)pulse(p,p.position().add(dir.scale(n*1.6)),n*8,11,4);}
            case TONGS -> {if(i==0){if(t==null||t.distanceToSqr(p)>36)return;hit(p,t,40);effect(p,t,MobEffects.MOVEMENT_SLOWDOWN,60,4);push(p,t,p.position(),-.7,.04);armorWear(p,t);fx(p,aim,mineral(1),25,.4);}else for(int n=1;n<=7;n++)pulse(p,p.position().add(dir.scale(n*1.35)),n*5,25,1);}
            case HEART -> {if(i==0)pulse(p,aim,12,38,2);else if(i==1){if(t==null||!legal(p,t))return;boolean trapped=burial(p,t,s);hit(p,t,28);effect(p,t,MobEffects.MOVEMENT_SLOWDOWN,trapped?100:40,5);effect(p,t,MobEffects.WEAKNESS,100,1);fx(p,aim,mineral(2),35,.5);}else if(i==2)ok=summon(p,true);else{p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,240,1));p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,240,1));p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,240,2));fx(p,p.position().add(0,1,0),mineral(2),40,.5);}}
            case FURNACE -> {
                int h=heat(s);if((h>=100||s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(HOT))&&i!=3)return;float factor=h>=80?1.3F:h>=40?1.15F:1;
                if(i==0)ok=shot(p,new ItemStack(Items.FIRE_CHARGE),24*factor,-1,0,1.6F,false);
                else if(i==1)for(int n=1;n<=8;n++)pulse(p,p.position().add(dir.scale(n)),n*4,12*factor,5);
                else if(i==2){ok=false;for(int n=-3;n<=3;n++)ok|=shot(p,new ItemStack(Items.COPPER_INGOT),15*factor,-1,n*7,2.2F,false);}
                else {if(h<20)return;for(var q:area(p,p.position().add(0,1,0),7)){hit(p,q,42+h*.25F);q.setRemainingFireTicks(100);push(p,q,p.position(),1,.3);}ring(p,p.position(),7,ParticleTypes.FLAME);}
                if(ok)heat(s,i==3?0:h+new int[]{12,26,32,0}[i]);
            }
            case GAUNTLETS -> {if(i==0){float power=BadlandsWeapons.crownWorn(p)?30:25;pulse(p,aim,16,power,6);pulse(p,aim,36,power,6);}else if(i==1){for(var q:area(p,p.position().add(0,1,0),6))if(q.position().subtract(p.position()).normalize().dot(dir)>=0)hit(p,q,45);ring(p,p.position(),5,mineral(0));}else if(i==2){for(int n=1;n<=5;n++)pulse(p,p.position().add(dir.scale(n*2)),n*5,16,7);}else for(int n=1;n<=5;n++)pulse(p,aim.add(Math.cos(n*1.26)*2,0,Math.sin(n*1.26)*2),n*4,23,5);}
            case CROWN -> {if(i==0){ok=false;for(int n=-2;n<=2;n++)ok|=shot(p,new ItemStack(Items.RAW_COPPER),18,-1,n*5,2.2F,false);}else if(i==1){for(int n=1;n<=5;n++)pulse(p,p.position().add(dir.scale(n*2)),n*6,28,8);}else if(i==2){for(var q:area(p,p.position().add(0,1,0),8)){push(p,q,p.position(),-1,.12);hit(p,q,20);}ring(p,p.position(),8,ParticleTypes.END_ROD);}else ok=summon(p,false);}
            default -> {return;}
        }
        if(ok){
            commit(p,s,k,i,1);
            // Reuse the existing recorded folk horn sounds; broadcast once on accepted casts.
            if(k==Kind.HORN){
                p.serverLevel().playSound(null,p.blockPosition(),org.slavicmyths.registry.ModSounds.NIGHTINGALE_HORN.get(),SoundSource.PLAYERS,0.9F,i==0?1.0F:1.15F);
            }else if(k==Kind.FURNACE){
                p.serverLevel().playSound(null,p.blockPosition(),org.slavicmyths.poloz.PolozContent.sound("mor_horn_call"),SoundSource.PLAYERS,0.75F,i==3?0.65F:0.85F);
                p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.BLAZE_SHOOT,SoundSource.PLAYERS,0.5F,i==3?0.65F:1.1F);
            }
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(!p.isAlive()||p.isSpectator()){ACTIVE.remove(p.getUUID());return;}
        State state=ACTIVE.get(p.getUUID());
        if(state!=null){
            state.pulses.removeIf(a->{if(a.world()!=p.serverLevel()||!a.world().hasChunkAt(BlockPos.containing(a.at())))return true;if(a.due()>now(p)){if((a.due()-now(p))%10==0)ring(p,a.at(),1.4,ParticleTypes.HAPPY_VILLAGER);return false;}
                double radius=a.kind()==4?2.4:2;
                for(var q:area(p,a.at().add(0,.6,0),radius)){hit(p,q,a.damage());if(a.kind()==4)push(p,q,a.at(),.35,.8);if(a.kind()==5)q.setRemainingFireTicks(80);if(a.kind()==7){effect(p,q,MobEffects.MOVEMENT_SLOWDOWN,60,1);push(p,q,p.position(),.65,.12);}}
                ParticleOptions part=switch(a.kind()){case 4->ParticleTypes.CLOUD;case 5->ParticleTypes.FLAME;case 7->ParticleTypes.SPLASH;default->mineral(a.kind()==1?1:a.kind()==2?2:0);};
                for(int n=0;n<5;n++)fx(p,a.at().add(0,n*.4,0),part,5,.3);return true;});
            state.zones.removeIf(z->{if(z.world()!=p.serverLevel()||now(p)>=z.expires()||!z.world().hasChunkAt(BlockPos.containing(z.at())))return true;
                if(p.tickCount%10==0){ring(p,z.at(),3,mineral(3));for(var t:area(p,z.at().add(0,.6,0),3))stone(p,t,12,z.mode()==1);}return false;});
            if(state.zones.isEmpty()&&state.pulses.isEmpty())ACTIVE.remove(p.getUUID());
        }
        ItemStack s=p.getMainHandItem();Kind k=BadlandsWeapons.kind(s);
        if(p.tickCount%200==0&&(k==Kind.CROWN||BadlandsWeapons.crownWorn(p)))p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,40,0));
        if(k==null)return;
        if(k==Kind.HEART&&p.tickCount%240==0&&p.getAbsorptionAmount()<2)p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,160,0));
        if(k==Kind.FURNACE&&p.tickCount%10==0&&heat(s)>0)heat(s,heat(s)-(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(HOT)?3:1));
        var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();boolean changed=false;
        for(int i=0;i<k.skills.length;i++){long v=PathData.data(p).getLong(k.key(i));if(n.getLong(k.key(i))!=v){n.putLong(k.key(i),v);changed=true;}}
        if(changed)s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){ACTIVE.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void fall(LivingFallEvent e){if(e.getEntity() instanceof ServerPlayer p&&BadlandsWeapons.kind(p.getMainHandItem())==Kind.HORN)e.setDamageMultiplier(e.getDamageMultiplier()*.65F);}
    private BadlandsCombat(){}
}
