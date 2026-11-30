package org.slavicmyths.badlands.clay;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.CreatureBossBar;
import static org.slavicmyths.badlands.clay.ClayRules.*;

public final class ClayIvanushka extends Monster {
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(ClayIvanushka.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(ClayIvanushka.class,EntityDataSerializers.INT),STAGE=SynchedEntityData.defineId(ClayIvanushka.class,EntityDataSerializers.INT),MASK=SynchedEntityData.defineId(ClayIvanushka.class,EntityDataSerializers.INT),DURATION=SynchedEntityData.defineId(ClayIvanushka.class,EntityDataSerializers.INT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.clay_ivanushka","Глиняный Иванушка"),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS);
 private final Part[] parts=new Part[11];
 private final float[] partPressure=new float[11];
 private final int[] cd=new int[LENGTH.length];
 private final List<BlockPos> lockedTombs=new ArrayList<>();
 private final List<Tomb> tombs=new ArrayList<>();
 private final Set<BlockPos> temporary=new HashSet<>();
 private record Tomb(BlockPos center,long expires,int phase){}
 private Vec3 home,aim=Vec3.ZERO;
 private int repairs,recovery,sequence,seenPhase=1,releaseAt,attackPhase=1;
 private float pressure,repairDamage,lockedYaw;
 public ClayIvanushka(EntityType<? extends ClayIvanushka> type,Level w){super(type,w);setPersistenceRequired();setHealth(HP);xpReward=350;for(int i=0;i<parts.length;i++)parts[i]=new Part(this,i);}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,1024).add(Attributes.ARMOR,24).add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.ATTACK_DAMAGE,40).add(Attributes.MOVEMENT_SPEED,MOVE_SPEED).add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);}
 @Override public float getMaxHealth(){return HP;}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?HP:super.getAttributeValue(a);}
 @Override protected void registerGoals(){}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,IDLE);b.define(AGE,0);b.define(STAGE,0);b.define(MASK,0);b.define(DURATION,40);}
 public int action(){return entityData.get(ACTION);} public int age(){return entityData.get(AGE);} public int armorStage(){return entityData.get(STAGE);} public int brokenMask(){return entityData.get(MASK);}
 public int phase(){return ClayRules.phase(getHealth());}
 public int visualAction(){return isDeadOrDying()?DEATH:action();}
 public float visualProgress(float partial){if(isDeadOrDying())return Math.clamp((deathTime+partial)/20F,0,1);int length=Math.max(1,entityData.get(DURATION));return action()<=WALK?((age()+partial)%length)/length:Math.clamp((age()+partial)/length,0,1);}
 private void state(int a){if(action()==a&&a<=WALK)return;entityData.set(ACTION,a);entityData.set(AGE,0);entityData.set(DURATION,ClayRules.duration(a,armorStage()));}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean isMultipartEntity(){return true;}
 @Override public PartEntity<?>[] getParts(){return parts;}
 @Override public boolean isPickable(){return false;}
 @Override public void setId(int id){super.setId(id);if(parts!=null)for(int i=0;i<parts.length;i++)if(parts[i]!=null)parts[i].setId(id+i+1);}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public boolean canBeAffected(MobEffectInstance effect){return !effect.getEffect().equals(MobEffects.POISON)&&super.canBeAffected(effect);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof ClayServant m&&getUUID().equals(m.ownerId())||super.isAlliedTo(e);}
 private boolean missing(int r){return (brokenMask()&(1<<r))!=0;}
 public static final class Part extends PartEntity<ClayIvanushka>{
  final int region;
  Part(ClayIvanushka owner,int r){super(owner);region=r;noPhysics=true;refreshDimensions();}
  @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
  @Override protected void addAdditionalSaveData(CompoundTag n){}
  @Override protected void readAdditionalSaveData(CompoundTag n){}
  @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(1,1);}
  @Override public boolean shouldBeSaved(){return false;}
  @Override public boolean isPickable(){return getParent().isAlive()&&!((region==3||region==4)&&getParent().missing(region));}
  @Override public boolean is(Entity e){return e==this||e==getParent();}
  @Override public boolean hurt(DamageSource s,float a){return getParent().hit(region,s,a);}
 }
 private Vec3 world(Vec3 local){return position().add(local.yRot(-getYRot()*Mth.DEG_TO_RAD));}
 private void parts(){
  ClayPose pose=ClayPose.sample(visualAction(),visualProgress(0));AABB[] boxes=new AABB[parts.length];int i=0;
  for(var c:ClayGeometry.CUBOIDS){int index=i++;if(!ClayPose.visible(c,index,armorStage(),brokenMask()))continue;int r=ClayPose.region(c);
   for(int j=0;j<8;j++){
    Vec3 v=world(pose.transform(new Vec3(c.x()+((j&1)==0?0:c.w()),c.y()+((j&2)==0?0:c.h()),c.z()+((j&4)==0?0:c.d())),c.group()));
    AABB q=new AABB(v,v);boxes[r]=boxes[r]==null?q:boxes[r].minmax(q);
   }
  }
  for(int r=0;r<parts.length;r++){AABB b=boxes[r];if(b==null)b=new AABB(position(),position());parts[r].setPos((b.minX+b.maxX)*.5,b.minY,(b.minZ+b.maxZ)*.5);parts[r].setBoundingBox(b.inflate(.015));}
 }
 @Override public boolean hurt(DamageSource source,float amount){return hit(1,source,amount);}
 private boolean hit(int r,DamageSource s,float a){
  if(!Float.isFinite(a)||a<=0||s.is(DamageTypeTags.IS_FIRE)||((r==3||r==4)&&missing(r)))return false;
  boolean core=r==2;float raw=a;
  if(core&&armorStage()>=2)a*=1.5F;
  else if(!core){if(s.getEntity() instanceof LivingEntity attacker&&attacker.getMainHandItem().getItem() instanceof PickaxeItem)a*=1.5F;if(s.is(DamageTypeTags.IS_PROJECTILE))a*=.6F;if(s.is(DamageTypeTags.IS_EXPLOSION))a*=1.35F;}
  float before=getHealth();boolean ok=super.hurt(s,a);
  if(ok&&!level().isClientSide&&isAlive()){
   if(!core){pressure+=raw;partPressure[r]+=raw;int bit=r>=7?7:r;if(r>=7&&partPressure[r]>=65)entityData.set(MASK,brokenMask()|(1<<bit));else if((r==0||r>=3&&r<=6)&&partPressure[r]>=(r==3?135:r==4?105:90))entityData.set(MASK,brokenMask()|(1<<r));}
   else if(action()==RECONSTRUCT)repairDamage+=Math.max(0,before-getHealth());
   refreshArmor();
  }
  return ok;
 }
 private void refreshArmor(){
  int n=pressure>=450?3:pressure>=260?2:pressure>=120?1:0;if(phase()==2)n=Math.max(2,n);
  entityData.set(STAGE,n);
  var armor=getAttribute(Attributes.ARMOR);if(armor!=null)armor.setBaseValue(ClayRules.armor(n));
  var movement=getAttribute(Attributes.MOVEMENT_SPEED);if(movement!=null)movement.setBaseValue(Math.min(MAX_MOVE_SPEED,MOVE_SPEED+n*.012)*(missing(5)||missing(6)?.75:1));
 }
 private boolean eligible(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&(home==null||p.position().distanceToSqr(home)<=44*44)&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);}
 private List<Player> players(ServerLevel w){return w.getEntitiesOfClass(Player.class,getBoundingBox().inflate(40),this::eligible);}
 private boolean clear(Vec3 from,Vec3 to){return level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;}
 private Vec3 floor(ServerLevel w,Vec3 v){var hit=w.clip(new ClipContext(v.add(0,2,0),v.add(0,-6,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));return hit.getType()==HitResult.Type.MISS?v:hit.getLocation().add(0,.05,0);}
 private void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 private void face(Vec3 v){Vec3 d=v.subtract(position());if(d.horizontalDistanceSqr()>.001){float y=(float)(Mth.atan2(-d.x,d.z)*Mth.RAD_TO_DEG);setYRot(y);setYBodyRot(y);setYHeadRot(y);}}
 private void turnSlow(Vec3 v){Vec3 d=v.subtract(position());if(d.horizontalDistanceSqr()>.001){float want=(float)(Mth.atan2(-d.x,d.z)*Mth.RAD_TO_DEG);float y=getYRot()+Math.clamp(Mth.wrapDegrees(want-getYRot()),-7,7);setYRot(y);setYBodyRot(y);setYHeadRot(y);}}
 @Override public void tick(){
  super.tick();if(!isAlive())return;
  if(level() instanceof ServerLevel w){
   if(home==null)home=position();bar.setProgress(getHealth()/HP);bar.setName(getDisplayName());entityData.set(AGE,age()+1);
   if(!isNoAi()){
    for(int i=0;i<cd.length;i++)if(cd[i]>0)cd[i]--;if(recovery>0)recovery--;
    if(phase()>seenPhase){seenPhase=phase();refreshArmor();state(PHASE);stop();playSound(SoundEvents.STONE_BREAK,2,.55F);}
    if(action()<=WALK)think(w);else if(action()==PHASE){stop();if(age()>=entityData.get(DURATION))state(IDLE);}else execute(w);
    tickTombs(w);
   }
  }
  parts();
 }
 private void think(ServerLevel w){
  if(home.distanceToSqr(position())>40*40){setTarget(null);getNavigation().moveTo(home.x,home.y,home.z,1);state(WALK);return;}
  if(!(getTarget() instanceof Player p)||!eligible(p)){setTarget(players(w).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null));}
  if(!(getTarget() instanceof Player p)){stop();state(IDLE);return;}
  double d=position().distanceTo(p.position());turnSlow(p.position());
  if(recovery==0&&d<=32){
   int[] choices=phase()==1?new int[]{RECONSTRUCT,BURIAL,SLAM,SWEEP,SPIKES,THROW,GRAB,QUAKE,MINIONS,WALL}:new int[]{BURST,BURIAL,SLAM,SWEEP,SPIKES,THROW,GRAB,QUAKE,MINIONS,WALL};
   for(int j=0;j<choices.length;j++){int a=choices[Math.floorMod(sequence+j,choices.length)];
    if(cd[a]>0||!allowed(a,d)||(!hasLineOfSight(p)&&a!=BURIAL&&a!=SPIKES))continue;
    begin(w,a,p);sequence+=j+1;return;
   }
  }
  if(d>4){getNavigation().moveTo(p,1);state(WALK);}else{stop();state(IDLE);}
 }
 private boolean allowed(int a,double d){
  if(a==RECONSTRUCT)return phase()==1&&repairs<MAX_REPAIRS&&(brokenMask()!=0||armorStage()>0);
  if((a==SLAM||a==SWEEP||a==SPIKES)&&missing(3))return false;
  if((a==THROW||a==GRAB||a==WALL||a==BURIAL)&&missing(4))return false;
  if(a==SLAM)return d<=8;if(a==SWEEP)return d<=7;if(a==SPIKES||a==QUAKE)return d<=18;if(a==BURST)return d<=12;if(a==WALL)return d>=8;if(a==GRAB)return d<=18;
  return true;
 }
 private void begin(ServerLevel w,int a,Player t){
  face(t.position());lockedYaw=getYRot();aim=t.position();attackPhase=phase();releaseAt=ClayRules.release(a,armorStage(),attackPhase);repairDamage=0;
  cd[a]=ClayRules.cooldown(a,armorStage(),attackPhase);state(a);stop();lockedTombs.clear();
  if(a==BURIAL)players(w).stream().sorted(Comparator.comparingDouble(this::distanceToSqr)).map(Player::blockPosition).distinct().limit(burialCount(attackPhase)).forEach(lockedTombs::add);
  playSound(SoundEvents.STONE_PLACE,2,.65F);
 }
 private void finish(){state(IDLE);lockedTombs.clear();recovery=Math.max(8,Math.round(22/speed(armorStage())));stop();}
 private void execute(ServerLevel w){
  int a=action(),n=age();stop();setYRot(lockedYaw);setYBodyRot(lockedYaw);setYHeadRot(lockedYaw);
  if(a==RECONSTRUCT&&(repairDamage>=REPAIR_INTERRUPT_HP||phase()==2)){finish();return;}
  if((a==SLAM||a==SWEEP||a==SPIKES)&&missing(3)||(a==THROW||a==GRAB||a==WALL||a==BURIAL)&&missing(4)){finish();return;}
  if(n<releaseAt&&n%4==0){
   if(a==BURIAL){for(BlockPos p:lockedTombs)ring(w,Vec3.atBottomCenterOf(p),1.5);}
   else if(a==QUAKE||a==BURST)ring(w,position(),a==BURST?12:5);
   else if(a==RECONSTRUCT)w.sendParticles(ParticleTypes.GLOW,getX(),getY()+5.3,getZ(),20,.8,.5,.5,.03);
   else ring(w,floor(w,aim),a==SLAM?5:1.6);
  }
  if(n==releaseAt){
   playSound(SoundEvents.STONE_BREAK,2,.55F);
   switch(a){
    case SLAM->{Vec3 delta=aim.subtract(position()).multiply(1,0,1);Vec3 center=floor(w,position().add(delta.length()>5?delta.normalize().scale(5):delta));area(w,center,5,2,damage(a,attackPhase),false,false);ring(w,center,5);}
    case SWEEP->area(w,position(),7,4,damage(a,attackPhase),true,false);
    case THROW->{var bolt=ClayContent.BOULDER.get().create(w);if(bolt!=null){Vec3 start=world(new Vec3(1.6,3.6,1.1));bolt.moveTo(start);bolt.setOwner(this);bolt.configure(damage(a,attackPhase));Vec3 v=aim.add(0,.9,0).subtract(start);bolt.shoot(v.x,v.y+.025*v.horizontalDistanceSqr(),v.z,1.25F,0);w.addFreshEntity(bolt);}}
    case GRAB->{for(Player p:players(w))if(p.position().distanceToSqr(aim)<4&&clear(aim.add(0,.5,0),p.getBoundingBox().getCenter())){p.hurt(damageSources().mobAttack(this),damage(a,attackPhase));if(CombatTargeting.canControl(this,p))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,2));}ring(w,floor(w,aim),2);}
    case MINIONS->summon(w);
    case RECONSTRUCT->{repairs++;repairArmor();}
    case WALL->wall(w);
    case BURST->{area(w,position(),12,6,damage(a,attackPhase),false,false);ring(w,position(),12);}
    case BURIAL->{for(BlockPos p:lockedTombs)bury(w,p);}
    default->{}
   }
  }
  if(a==SPIKES&&n>=releaseAt&&n<releaseAt+25&&(n-releaseAt)%5==0){int i=(n-releaseAt)/5;Vec3 dir=aim.subtract(position()).multiply(1,0,1).normalize();Vec3 c=floor(w,position().add(dir.scale(3+i*3)));w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,net.minecraft.world.level.block.Blocks.TERRACOTTA.defaultBlockState()),c.x,c.y+.8,c.z,35,.45,.8,.45,.08);area(w,c,1.35,2.4,damage(a,attackPhase),false,false);}
  if(a==QUAKE&&n>=releaseAt&&(n-releaseAt)%18==0&&(n-releaseAt)/18<3){double r=6+5*((n-releaseAt)/18);ring(w,position(),r);area(w,position(),r,1.5,damage(a,attackPhase),false,true);}
  if(n>=entityData.get(DURATION))finish();
 }
 private void area(ServerLevel w,Vec3 center,double radius,double height,float damage,boolean cone,boolean ground){
  Vec3 forward=Vec3.directionFromRotation(0,lockedYaw).multiply(1,0,1).normalize();
  for(Player p:players(w)){Vec3 d=p.position().subtract(center);if(d.horizontalDistanceSqr()>radius*radius||Math.abs(d.y)>height||ground&&!p.onGround()||cone&&d.multiply(1,0,1).normalize().dot(forward)<.15||!clear(center.add(0,.5,0),p.getBoundingBox().getCenter()))continue;
   if(p.hurt(damageSources().mobAttack(this),damage)&&CombatTargeting.canControl(this,p)){Vec3 push=d.multiply(1,0,1).normalize().scale(.75);p.setDeltaMovement(p.getDeltaMovement().add(push).add(0,.3,0));p.hurtMarked=true;}
  }
 }
 private void ring(ServerLevel w,Vec3 p,double radius){for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,net.minecraft.world.level.block.Blocks.TERRACOTTA.defaultBlockState()),p.x+radius*Math.cos(a),p.y+.15,p.z+radius*Math.sin(a),2,.08,.08,.08,.015);}}
 static List<BlockPos> shell(BlockPos p){List<BlockPos> out=new ArrayList<>(33);for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=0;y<4;y++)if(y==3||x!=0||z!=0)out.add(p.offset(x,y,z));return out;}
 private boolean place(ServerLevel w,List<BlockPos> positions,int ticks){
  for(BlockPos p:positions)if(!w.hasChunkAt(p)||!w.isEmptyBlock(p)||!w.getEntitiesOfClass(LivingEntity.class,new AABB(p),e->e.isAlive()).isEmpty())return false;
  List<BlockPos> placed=new ArrayList<>();
  for(BlockPos p:positions){if(!w.setBlockAndUpdate(p,ClayContent.TEMP.get().defaultBlockState())||!(w.getBlockEntity(p) instanceof TemporaryClayTile tile)){for(BlockPos q:placed)removeOwn(w,q);return false;}tile.bind(getUUID(),w.getGameTime()+ticks);temporary.add(p.immutable());placed.add(p);}
  return true;
 }
 private void bury(ServerLevel w,BlockPos p){
  if(!place(w,shell(p),burialLifetime(attackPhase)))return;
  tombs.add(new Tomb(p,w.getGameTime()+burialLifetime(attackPhase),attackPhase));
  for(Player e:players(w))if(new AABB(p).expandTowards(0,2,0).intersects(e.getBoundingBox()))e.hurt(damageSources().mobAttack(this),damage(BURIAL,attackPhase));
 }
 private void tickTombs(ServerLevel w){
  tombs.removeIf(t->w.getGameTime()>=t.expires||shell(t.center).stream().anyMatch(p->!w.hasChunkAt(p)||!(w.getBlockEntity(p) instanceof TemporaryClayTile tile)||!tile.belongs(getUUID())));
  if(tickCount%20==0){temporary.removeIf(p->w.hasChunkAt(p)&&(!(w.getBlockEntity(p) instanceof TemporaryClayTile tile)||!tile.belongs(getUUID())));for(Tomb t:tombs)for(Player e:players(w))if(new AABB(t.center).expandTowards(0,2,0).intersects(e.getBoundingBox()))e.hurt(damageSources().mobAttack(this),burialTickDamage(t.phase));}
 }
 private void wall(ServerLevel w){Vec3 d=aim.subtract(position()).multiply(1,0,1).normalize();BlockPos p=BlockPos.containing(floor(w,position().add(d.scale(4))));boolean alongX=Math.abs(d.z)>Math.abs(d.x);List<BlockPos> blocks=new ArrayList<>();for(int i=-2;i<=2;i++)for(int y=0;y<3;y++)blocks.add(p.offset(alongX?i:0,y,alongX?0:i));place(w,blocks,100);}
 private void removeOwn(ServerLevel w,BlockPos p){if(w.hasChunkAt(p)&&w.getBlockEntity(p) instanceof TemporaryClayTile t&&t.belongs(getUUID()))w.removeBlock(p,false);}
 private void summon(ServerLevel w){int count=w.getEntitiesOfClass(ClayServant.class,getBoundingBox().inflate(40),s->getUUID().equals(s.ownerId())).size();for(int i=count;i<4;i++){double a=i*Math.PI/2+.4;Vec3 v=floor(w,position().add(3.2*Math.cos(a),0,3.2*Math.sin(a)));var s=ClayContent.SERVANT.get().create(w);if(s==null)continue;s.moveTo(v);s.bind(getUUID());if(w.noCollision(s))w.addFreshEntity(s);}}
 void servantRepair(){if(phase()==1&&armorStage()>0){pressure=Math.max(0,pressure-30);refreshArmor();}}
 private void repairArmor(){if(phase()!=1)return;int mask=brokenMask();if(mask!=0){int r=Integer.numberOfTrailingZeros(mask);entityData.set(MASK,mask&~(1<<r));if(r==7)for(int i=7;i<=10;i++)partPressure[i]=0;else partPressure[r]=0;}pressure=Math.max(0,pressure-150);refreshArmor();}
 @Override public void die(DamageSource s){if(level() instanceof ServerLevel w){for(BlockPos p:temporary)removeOwn(w,p);temporary.clear();tombs.clear();bar.removeAllPlayers();}super.die(s);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putFloat("ClayPressure",pressure);n.putInt("ClayBroken",brokenMask());n.putInt("ClayRepairs",repairs);n.putInt("ClayPhase",seenPhase);n.putIntArray("ClayCooldown",cd);if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}n.putLongArray("ClayTemporary",temporary.stream().mapToLong(BlockPos::asLong).toArray());for(int i=0;i<partPressure.length;i++)n.putFloat("ClayPart"+i,partPressure[i]);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);pressure=Math.max(0,n.getFloat("ClayPressure"));entityData.set(MASK,n.getInt("ClayBroken"));repairs=Math.clamp(n.getInt("ClayRepairs"),0,MAX_REPAIRS);seenPhase=Math.clamp(n.getInt("ClayPhase"),1,2);int[] a=n.getIntArray("ClayCooldown");System.arraycopy(a,0,cd,0,Math.min(a.length,cd.length));if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));for(long p:n.getLongArray("ClayTemporary"))temporary.add(BlockPos.of(p));for(int i=0;i<partPressure.length;i++)partPressure[i]=Math.max(0,n.getFloat("ClayPart"+i));refreshArmor();state(IDLE);}
}
