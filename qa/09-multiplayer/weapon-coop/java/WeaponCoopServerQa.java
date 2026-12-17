package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.rpg.PathData;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid="slavicmyths")
public final class WeaponCoopServerQa {
    static final String A="QaPlayerA",B="QaPlayerB",BONE="end_primordial_bone",ORGAN="end_whale_resonator";
    static final String ORGAN_KEY="EndWeapon_end_whale_resonator_1";
    static final BlockPos PA=new BlockPos(0,100,0),PB=new BlockPos(32,100,0);
    static final List<String> rows=new ArrayList<>();
    static final List<Pillager> mobs=new ArrayList<>();
    static int stage,ticks,asked; static boolean done;
    static UUID ua,ub; static ServerPlayer oldA;
    static Pillager ta,tb,na,nb,far,ally,rain,logout;
    static float beforeA,beforeB,beforeRain,logoutHP;
    static long dueA,dueB,started,castA=-1,castB=-1;
    static void require(boolean ok,String msg){if(!ok)throw new IllegalStateException(msg);}
    static boolean near(double x,double y){return Math.abs(x-y)<.02;}
    static void check(String id,boolean ok,String msg){rows.add((ok?"PASS ":"FAIL ")+id+" "+msg);System.out.println("WEAPON_COOP "+rows.getLast());}
    static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    static Item item(String id){var i=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));require(i!=Items.AIR,"Missing "+id);return i;}
    static void equip(ServerPlayer p,String id,String rune){var s=new ItemStack(item(id));if(rune!=null){require(Runes.compatible(s,rune),"Illegal fixture rune "+rune);Runes.write(s,1,List.of(rune));}p.setItemSlot(EquipmentSlot.MAINHAND,s);}
    static void curio(ServerPlayer p,String slot,String id){CuriosApi.getCuriosInventory(p).orElseThrow().setEquippedCurio(slot,0,id==null?ItemStack.EMPTY:new ItemStack(item(id)));}
    static net.minecraft.nbt.CompoundTag rune(ServerPlayer p){return PathData.data(p).getCompound("EndRuneV");}
    static long skillReady(ServerPlayer p){return p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getCompound("EndWeaponCooldowns").getLong(ORGAN_KEY);}
    static void platform(ServerLevel w,BlockPos p){for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){w.getChunk(p.offset(x,0,z));w.setBlock(p.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<4;y++)w.setBlock(p.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}}
    static void at(ServerPlayer p,BlockPos pos){p.teleportTo(p.serverLevel(),pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);}
    static Pillager mob(ServerLevel w,BlockPos p){var t=EntityType.PILLAGER.create(w);require(t!=null,"Missing mob");t.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);t.setNoAi(true);t.setNoGravity(true);t.setPersistenceRequired();t.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);t.setHealth(1000);t.getAttribute(Attributes.ARMOR).setBaseValue(0);t.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);require(w.addFreshEntity(t),"Spawn rejected");mobs.add(t);return t;}
    static void clear(){mobs.forEach(Entity::discard);mobs.clear();}
    static double hit(ServerPlayer p,Pillager t){float hp=t.getHealth();t.invulnerableTime=0;p.attackStrengthTicker=100;p.fallDistance=0;p.setSprinting(false);p.attack(t);return hp-t.getHealth();}
    static void cast(ServerPlayer p,WeaponInputHandler.Action action){p.setShiftKeyDown(action.shifted());var s=p.getMainHandItem();((WeaponInputHandler)s.getItem()).onWeaponAction(p,s,action);p.setShiftKeyDown(false);}
    static void ask(Path dir,int n,String action,String item)throws Exception{stage=n;asked=ticks;write(dir.resolve("request.txt"),n+"|"+action+"|"+item);}
    static boolean ack(Path dir,int n,String name,UUID id,String action)throws Exception{var f=dir.resolve("ack-"+n+"-"+name+".txt");if(!Files.exists(f))return false;require(Files.readString(f).equals(n+"|"+id+"|"+action),"Bad client receipt "+n);return true;}
    static boolean both(Path dir,int n,String action)throws Exception{return ack(dir,n,A,ua,action)&&ack(dir,n,B,ub,action);}
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e){
        if(stage!=5||done||System.getProperty("slavicmyths.mpweaponcoop")==null||!e.getSource().getMsgId().equals("reward_sweep")||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
        if(p.getUUID().equals(ua)&&e.getEntity()==ta)castA=p.serverLevel().getGameTime();
        if(p.getUUID().equals(ub)&&e.getEntity()==tb)castB=p.serverLevel().getGameTime();
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.mpweaponcoop");if(root==null||done)return;
        ticks++;var server=e.getServer();var w=server.overworld();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<24000,"Dedicated coop deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(stage!=0)require(ticks-asked<1800,"Stage timeout "+stage);
            if(stage==0){
                if(a==null||b==null)return;
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"Real TCP clients required");
                ua=a.getUUID();ub=b.getUUID();platform(w,PA);platform(w,PB);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                w.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,server);
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().selected=0;p.setHealth(p.getMaxHealth());equip(p,BONE,"rift_v");}
                at(a,PA);at(b,PB);curio(a,"belt","heavyweight_belt");
                var board=w.getScoreboard();var team=board.addPlayerTeam("qa_coop");team.setAllowFriendlyFire(false);
                board.addPlayerToTeam(a.getScoreboardName(),team);board.addPlayerToTeam(b.getScoreboardName(),team);
                ta=mob(w,PA.offset(0,0,2));na=mob(w,PA.offset(2,0,2));far=mob(w,PA.offset(0,0,7));ally=mob(w,PA.offset(-2,0,2));
                board.addPlayerToTeam(ally.getScoreboardName(),team);
                tb=mob(w,PB.offset(0,0,2));nb=mob(w,PB.offset(2,0,2));
                require(!CombatTargeting.canAttack(a,ally,CombatTargeting.Context.AREA),"Allied fixture must be protected");
                ask(dir,1,"observe",BONE);return;
            }
            if(stage==1&&a!=null&&b!=null&&both(dir,1,"observe")){
                double da=0,db=0;
                for(int i=0;i<3;i++){da+=hit(a,ta);db+=hit(b,tb);}
                beforeA=ta.getHealth();beforeB=tb.getHealth();started=w.getGameTime();
                var ra=rune(a).getCompound("rift_pending");var rb=rune(b).getCompound("rift_pending");dueA=ra.getLong("due");dueB=rb.getLong("due");
                check("WC-01",near(da,191.1)&&near(db,147)&&ra.hasUUID("target")&&rb.hasUUID("target")&&ra.getUUID("target").equals(ta.getUUID())&&rb.getUUID("target").equals(tb.getUUID())&&dueA-started==40&&dueB-started==40,
                    "simultaneous independent native attacks, A="+da+" B="+db+" separate pending targets");
                stage=2;asked=ticks;return;
            }
            if(stage==2&&a!=null&&b!=null&&w.getGameTime()>=started+38){
                check("WC-02",near(ta.getHealth(),beforeA)&&near(tb.getHealth(),beforeB)&&near(na.getHealth(),1000)&&near(nb.getHealth(),1000),"no early rift damage before deadline");
                stage=3;asked=ticks;return;
            }
            if(stage==3&&a!=null&&b!=null&&w.getGameTime()>=started+43){
                check("WC-03",near(beforeA-ta.getHealth(),38.22)&&near(beforeB-tb.getHealth(),29.4)&&near(1000-na.getHealth(),38.22)&&near(1000-nb.getHealth(),29.4)&&!rune(a).contains("rift_pending")&&!rune(b).contains("rift_pending"),
                    "natural delayed rift A="+(beforeA-ta.getHealth())+" B="+(beforeB-tb.getHealth())+" nearby="+(1000-na.getHealth())+"/"+(1000-nb.getHealth()));
                check("WC-04",near(far.getHealth(),1000)&&near(ally.getHealth(),1000)&&near(a.getHealth(),a.getMaxHealth())&&near(b.getHealth(),b.getMaxHealth()),"radius, allied mob and players protected");
                clear();curio(a,"belt",null);equip(a,BONE,"constellations_v");at(a,PA);
                rain=mob(w,PA.offset(0,0,5));
                cast(a,WeaponInputHandler.Action.RIGHT_CLICK);rain.invulnerableTime=0;cast(a,WeaponInputHandler.Action.SHIFT_LEFT_CLICK);rain.invulnerableTime=0;cast(a,WeaponInputHandler.Action.SHIFT_RIGHT_CLICK);
                beforeRain=rain.getHealth();started=w.getGameTime();var q=rune(a).getCompound("constellation_rain");
                check("WC-05",near(1000-beforeRain,147)&&q.hasUUID("target")&&q.getUUID("target").equals(rain.getUUID())&&q.getInt("left")==3&&!rune(b).contains("constellation_rain")&&rune(a).getLong("constellations_v_ready")-started==400,"three real skills, one rain ledger, B unaffected");
                stage=4;asked=ticks;return;
            }
            if(stage==4&&a!=null&&b!=null&&w.getGameTime()>=started+26){
                check("WC-06",near(beforeRain-rain.getHealth(),36)&&!rune(a).contains("constellation_rain"),"three natural star hits expected 36 actual "+(beforeRain-rain.getHealth()));
                clear();at(a,PA);at(b,PB);equip(a,ORGAN,"sky_resonance_v");equip(b,ORGAN,null);curio(a,"head","spellcaster_headband");
                ta=mob(w,PA.offset(0,0,5));tb=mob(w,PB.offset(0,0,5));castA=-1;castB=-1;ask(dir,5,"cast",ORGAN);return;
            }
            if(stage==5&&a!=null&&b!=null&&both(dir,5,"cast")&&castA>=0&&castB>=0){
                check("WC-07",near(1000-ta.getHealth(),66)&&near(1000-tb.getHealth(),44)&&a.getMainHandItem().getDamageValue()==1&&b.getMainHandItem().getDamageValue()==1&&Math.abs(castA-castB)<=100,"two production TCP skill packets, independent damage and wear; tick separation="+Math.abs(castA-castB));
                check("WC-08",skillReady(a)-castA==120&&skillReady(b)-castB==160,"separate cooldowns A="+(skillReady(a)-castA)+" B="+(skillReady(b)-castB));
                ask(dir,6,"cast",ORGAN);return;
            }
            if(stage==6&&a!=null&&b!=null&&both(dir,6,"cast")){
                // Acknowledgement is written after sending, so wait for the packet queue.
                stage=7;asked=ticks;return;
            }
            if(stage==7&&a!=null&&b!=null&&ticks-asked>=8){
                check("WC-09",near(1000-ta.getHealth(),66)&&near(1000-tb.getHealth(),44)&&a.getMainHandItem().getDamageValue()==1&&b.getMainHandItem().getDamageValue()==1,"repeated packets during cooldown do not damage or consume wear");
                clear();curio(a,"head",null);equip(a,BONE,"rift_v");at(a,PA);at(b,PA.offset(0,0,4));logout=mob(w,PA.offset(0,0,2));
                for(int i=0;i<3;i++)hit(a,logout);
                logoutHP=logout.getHealth();started=w.getGameTime();require(rune(a).contains("rift_pending"),"Logout setup requires pending rift");
                oldA=a;a.connection.disconnect(Component.literal("QA scheduled disconnect"));stage=8;asked=ticks;return;
            }
            if(stage==8&&a==null&&b!=null&&w.getGameTime()>=started+90){
                check("WC-10",near(logout.getHealth(),logoutHP)&&logout.isAlive()&&b.isAlive(),"no delayed damage while owner disconnected, peer keeps target loaded");
                write(dir.resolve("reconnect-ready"),"ready");stage=9;asked=ticks;return;
            }
            if(stage==9&&a!=null&&b!=null){
                require(a!=oldA&&a.getUUID().equals(ua),"Reconnect must restore same UUID in new player");
                stage=10;asked=ticks;return;
            }
            if(stage==10&&a!=null&&b!=null&&ticks-asked>=20){
                check("WC-11",near(logout.getHealth(),logoutHP)&&!rune(a).contains("rift_pending")&&b.isAlive(),"expired delayed effect does not replay after reconnect");
                done=true;clear();write(dir.resolve("coop-result.txt"),String.join("\n",rows)+"\nWEAPON_COOP_COMPLETE\n");server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
