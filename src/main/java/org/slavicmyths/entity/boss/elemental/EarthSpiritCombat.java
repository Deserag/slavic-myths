package org.slavicmyths.entity.boss.elemental;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.earth.EarthArena;
import org.slavicmyths.earth.EarthContent;
import org.slavicmyths.earth.EarthRules;
import org.slavicmyths.earth.EarthSeal;
import org.slavicmyths.earth.EarthRules.Action;

/** Authoritative attack timeline, cooldowns, armor/pressure and reserved summon positions.
 * The native boss retains network data, arena identity, membership and lifecycle hooks.
 */
final class EarthSpiritCombat {
    private final EarthSpirit owner;
    private final List<UUID> servants;
    private final EnumMap<Action,Integer> cooldowns=new EnumMap<>(Action.class);
    private final Map<UUID,Integer> pressure=new HashMap<>(),meleeLast=new HashMap<>();
    private int elapsed,duration,summonIn=EarthRules.INTERVAL,attackId,armorIn;
    private Action lastHeavy=Action.IDLE;
    private Vec3 aim=Vec3.ZERO;
    private List<BlockPos> spawnPoints=List.of();
    EarthSpiritCombat(EarthSpirit owner,List<UUID> servants){this.owner=owner;this.servants=servants;}
    int elapsed(){return elapsed;}
    int armorIn(){return armorIn;}
    Vec3 aim(){return aim;}
    void clearArmor(){armorIn=0;}
    void resumeSummon(){summonIn=Math.max(40,summonIn);}
    void recordMelee(UUID id){meleeLast.put(id,owner.tickCount);}
    void tickCooldowns(){
        cooldowns.replaceAll((a,n)->Math.max(0,n-1));if(armorIn>0){armorIn--;owner.setArmorTicks(armorIn);if(armorIn==14)owner.cue("pillar_rip");}if(owner.action()!=Action.AWAKEN)summonIn=Math.max(0,summonIn-1);
    }
    void tickPressure(ServerLevel w){
        pressure.replaceAll((id,n)->{var p=w.getServer().getPlayerList().getPlayer(id);return p!=null&&owner.valid(p)&&surfaceDistance(p)<=4.5&&owner.tickCount-meleeLast.getOrDefault(id,-1000)<=30?Math.min(EarthRules.PRESSURE,n+1):Math.max(0,n-2);});for(var id:meleeLast.keySet())pressure.putIfAbsent(id,1);
    }
    void tickAction(){elapsed++;step();if(elapsed>=duration&&owner.action()!=Action.IDLE&&owner.action()!=Action.DORMANT){if(owner.action()==Action.RECOVER)begin(Action.IDLE,0);else finish();}}
    private boolean ready(Action a){return cooldowns.getOrDefault(a,0)==0;}
    void begin(Action a,int ticks){owner.startAction(a);elapsed=0;duration=ticks;if(a==Action.MELEE)cooldowns.put(a,a.cooldown);attackId++;owner.getNavigation().stop();aim=owner.valid(owner.getTarget())?owner.getTarget().position():owner.position().add(owner.getLookAngle().scale(8));}
    private void finish(){Action a=owner.action();if(a!=Action.MELEE&&a!=Action.PHASE&&a!=Action.AWAKEN&&a!=Action.APPROACH)cooldowns.put(a,(int)(a.cooldown*(owner.phase()==3&&(a==Action.VOLLEY||a==Action.TREMOR)?.9:1)));if(a!=Action.MELEE&&a!=Action.RECOVER&&a!=Action.PHASE)lastHeavy=a;owner.clearAttackParts();begin(Action.RECOVER,a==Action.MELEE?6:EarthRules.HEAVY_GAP);}
    double surfaceDistance(LivingEntity p){var box=owner.getBoundingBox();double x=Math.max(box.minX,Math.min(box.maxX,p.getX())),z=Math.max(box.minZ,Math.min(box.maxZ,p.getZ()));return Math.hypot(p.getX()-x,p.getZ()-z);}
    void choose(){var w=(ServerLevel)owner.level();var t=owner.getTarget();double d=owner.distanceTo(t);
        if(surfaceDistance(t)<=4.4&&ready(Action.MELEE)&&owner.hasLineOfSight(t)){begin(Action.MELEE,24);owner.cue("melee_windup");return;}
        if(summonIn==0){servants.removeIf(id->{var entity=w.getEntity(id);return entity!=null&&!entity.isAlive();});if(servants.size()<=3){spawnPoints=planSummons(w);if(EarthRules.canSummon(servants.size(),spawnPoints.size())){begin(Action.SUMMON,44);owner.cue("summon_warning");for(var at:spawnPoints)EarthActor.marker(w,owner,at.getCenter().add(0,-.45,0),1,44);return;}}summonIn=EarthRules.INTERVAL;}
        if(ready(Action.COUNTER)&&pressure.values().stream().anyMatch(n->n>=EarthRules.PRESSURE)){begin(Action.COUNTER,50);EarthActor.marker(w,owner,owner.position(),6.5,26);return;}
        var options=new ArrayList<Action>();var e=owner.entry();int selected=-1;if(e!=null&&d>=9&&d<=28&&ready(Action.PILLAR)){for(int i=0;i<5;i++)if(EarthArena.available(w,e,i)&&(selected==-1||e.pillar(i).distSqr(owner.blockPosition())<e.pillar(selected).distSqr(owner.blockPosition())))selected=i;if(selected>=0)options.add(Action.PILLAR);}
        if(d>=4.5&&d<=30&&owner.hasLineOfSight(t)&&ready(Action.VOLLEY))options.add(Action.VOLLEY);if(d<15&&ready(Action.TREMOR))options.add(Action.TREMOR);if(owner.phase()>1&&d<16&&ready(Action.SPIKES))options.add(Action.SPIKES);if(owner.phase()>1&&ready(Action.ARMOR)&&armorIn==0)options.add(Action.ARMOR);
        if(options.size()>1)options.remove(lastHeavy);if(!options.isEmpty()){Action a=options.get(owner.getRandom().nextInt(options.size()));if(a==Action.PILLAR){owner.selectPillar(selected);begin(Action.APPROACH,100);}else{begin(a,a==Action.VOLLEY?26+(EarthRules.VOLLEY_MAX-1)*EarthRules.SHOT_INTERVAL+16:a.duration);if(a==Action.VOLLEY){int count=4+owner.getRandom().nextInt(3);owner.startVolley(count);duration=26+(count-1)*EarthRules.SHOT_INTERVAL+16;owner.cue("volley_charge");}if(a==Action.TREMOR)EarthActor.marker(w,owner,owner.position(),11,33);if(a==Action.SPIKES)EarthActor.line(w,owner,aim.subtract(owner.position()),true);if(a==Action.ARMOR)owner.cue("armor_activate");}return;}
        if(surfaceDistance(t)<=4.4&&ready(Action.MELEE)&&owner.hasLineOfSight(t)){begin(Action.MELEE,24);owner.cue("melee_windup");}
    }
    private void step(){var w=(ServerLevel)owner.level();var e=owner.entry();switch(owner.action()){
        case AWAKEN->{if(elapsed==8)owner.cue("awaken_rumble");if(e!=null&&elapsed==16)w.setBlock(e.center,EarthContent.SEAL.get().defaultBlockState().setValue(EarthSeal.CRACK,2),3);if(e!=null&&elapsed==24)w.setBlock(e.center,Blocks.AIR.defaultBlockState(),3);if(elapsed==80)owner.cue("roar_1");if(elapsed==88){if(e!=null){e.state=EarthArena.State.ACTIVE;EarthArena.get(w).setDirty();}summonIn=EarthRules.INTERVAL;}}
        case APPROACH->{if(e==null||!EarthArena.available(w,e,owner.pillar())){finish();return;}if(e.pillar(owner.pillar()).distSqr(owner.blockPosition())<=20){owner.setPillarOrigin(e.pillar(owner.pillar()));begin(Action.PILLAR,76);}else if(elapsed>=100)finish();}
        case PILLAR->{if(elapsed==12)owner.cue("pillar_grip");if(elapsed==20){if(e==null||!EarthArena.consume(w,e,owner.pillar())){finish();return;}owner.cue("pillar_rip");EarthActor.held(w,owner,e.pillar(owner.pillar()).getCenter().add(.5,2.5,.5));}if(elapsed==46){owner.cue("pillar_throw");EarthActor.projectile(w,owner,owner.hand(),predicted(7),true);}}
        case VOLLEY->{if(elapsed>=26&&(elapsed-26)%EarthRules.SHOT_INTERVAL==0&&owner.pending()>0){EarthActor.projectile(w,owner,owner.hand(),predicted(5),false);owner.setPending(owner.pending()-1);owner.cue("volley_release");}}
        case COUNTER->{if(elapsed==6)owner.cue("melee_windup");if(elapsed==26){owner.cue("melee_impact");owner.cue("shockwave");EarthActor.wave(w,owner,6.5,9,false);pressure.clear();}}
        case TREMOR->{if(elapsed==6)owner.cue("tremor_warning");if(elapsed==33){owner.cue("tremor_impact");EarthActor.wave(w,owner,11,16,true);}}
        case MELEE->{if(elapsed==12){owner.cue("melee_impact");Vec3 forward=aim.subtract(owner.position()).multiply(1,0,1).normalize();for(var p:w.getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(4.4,0,4.4),owner::valid)){Vec3 v=p.position().subtract(owner.position()).multiply(1,0,1).normalize();if(surfaceDistance(p)<=4.4&&v.dot(forward)>=Math.cos(Math.toRadians(50))&&owner.hasLineOfSight(p))p.hurt(owner.attackSource(owner),EarthRules.MELEE_RAW);}}}
        case SUMMON->{if(elapsed==24){var wave=new ArrayList<EarthServant>();boolean safe=spawnPoints.size()==3;for(var at:spawnPoints)if(!safeSpawn(w,at))safe=false;if(safe)for(var at:spawnPoints){var s=EarthContent.SERVANT.get().create(w);if(s==null){safe=false;break;}s.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);s.bind(owner.getUUID(),owner.arenaId(),owner.home());if(!w.addFreshEntity(s)){safe=false;break;}wave.add(s);}if(!safe)wave.forEach(Entity::discard);else{wave.forEach(s->servants.add(s.getUUID()));EarthArena.cue(w,spawnPoints.getFirst(),"servant_emerge",.55F);}}if(elapsed==44)summonIn=EarthRules.INTERVAL;}
        case SPIKES->{if(elapsed==6)owner.cue("tremor_warning");if(elapsed==24){EarthActor.line(w,owner,aim.subtract(owner.position()),false);owner.cue("volley_impact");}}
        case ARMOR->{if(elapsed==20){armorIn=EarthRules.ARMOR_DURATION;owner.setArmorTicks(armorIn);}}
        case PHASE->{if(elapsed==22)owner.cue("roar_2");if(elapsed==1&&owner.phase()==3)owner.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(EarthRules.SPEED*1.08);}
        default->{}
    }}
    private Vec3 predicted(int ticks){var t=owner.getTarget();return owner.valid(t)?t.position().add(0,.7,0).add(t.getDeltaMovement().multiply(ticks,0,ticks)):aim.add(0,.7,0);}
    private List<BlockPos> planSummons(ServerLevel w){var points=new ArrayList<BlockPos>();for(int i=0;i<12&&points.size()<3;i++){double a=i*Math.PI*2/12+owner.getRandom().nextDouble()*.2;var p=BlockPos.containing(owner.getX()+Math.cos(a)*8,owner.getY(),owner.getZ()+Math.sin(a)*8);if(safeSpawn(w,p)&&points.stream().allMatch(q->q.distSqr(p)>=9))points.add(p);}return List.copyOf(points);}
    private boolean safeSpawn(ServerLevel w,BlockPos p){if(!owner.inside(p.getCenter())||!w.hasChunkAt(p)||!w.getBlockState(p.below()).isCollisionShapeFullBlock(w,p.below()))return false;var box=new AABB(p.getX()+.05,p.getY(),p.getZ()+.05,p.getX()+.95,p.getY()+1.5,p.getZ()+.95);return w.noCollision(box)&&w.getEntitiesOfClass(Player.class,box.inflate(3),Player::isAlive).isEmpty()&&w.getEntitiesOfClass(EarthServant.class,box.inflate(1)).isEmpty();}

    void writeSummon(CompoundTag n){n.putInt("EarthSummonIn",summonIn);}
    void writeAction(CompoundTag n){n.putInt("EarthElapsed",elapsed);n.putInt("EarthAttackId",attackId);n.putString("EarthLastHeavy",lastHeavy.name());}
    void writeCooldowns(CompoundTag n){var c=new CompoundTag();cooldowns.forEach((a,v)->c.putInt(a.name(),v));n.put("EarthCooldowns",c);}
    void readSummonAndId(CompoundTag n){summonIn=Math.clamp(n.getInt("EarthSummonIn"),40,EarthRules.INTERVAL);attackId=n.getInt("EarthAttackId");}
    void readCooldowns(CompoundTag n){for(var a:Action.values())cooldowns.put(a,Math.max(0,n.getCompound("EarthCooldowns").getInt(a.name())));}
    void readLastHeavy(CompoundTag n){try{lastHeavy=Action.valueOf(n.getString("EarthLastHeavy"));}catch(IllegalArgumentException ignored){}}
    int restoreAwaken(CompoundTag n){elapsed=Math.clamp(n.getInt("EarthElapsed"),0,87);return elapsed;}
}
