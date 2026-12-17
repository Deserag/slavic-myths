package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.weapons.academy.*;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid="slavicmyths")
public final class WeaponLifecycleServerQa {
    static final String A="QaPlayerA", B="QaPlayerB", RING="academy_arsenal_ring", BONE="end_primordial_bone";
    static final String KEY="EndWeapon_end_primordial_bone_2";
    static final BlockPos HOME=new BlockPos(0,100,0), DROP=new BlockPos(16,100,0);
    static final List<String> rows=new ArrayList<>();
    static int stage,ticks,asked; static boolean done;
    static UUID ua,ub; static ServerPlayer deadA,deadB,oldA;
    static String mode; static long ringReady,boneReady;
    static void require(boolean ok,String msg){if(!ok)throw new IllegalStateException(msg);}
    static void check(String id,boolean ok,String msg){rows.add((ok?"PASS ":"FAIL ")+id+" "+msg);System.out.println("WEAPON_LIFECYCLE "+rows.getLast());}
    static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    static Item item(String id){var i=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));require(i!=Items.AIR,"Missing "+id);return i;}
    static ItemStack marked(ServerPlayer p,String id,String rune){var s=new ItemStack(item(id));require(Runes.compatible(s,rune),"Illegal fixture rune");Runes.write(s,2,List.of(rune));s.setDamageValue(37);s.set(DataComponents.CUSTOM_NAME,Component.literal("QA "+id));s.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING),1);CustomData.update(DataComponents.CUSTOM_DATA,s,n->n.putUUID("QaWeaponOwner",p.getUUID()));return s;}
    static boolean components(ItemStack s,UUID owner,String id,String rune,int wear,ServerPlayer p){
        var tag=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        var enchant=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING);
        return s.is(item(id))&&s.getCount()==1&&s.getDamageValue()==wear&&s.getHoverName().getString().equals("QA "+id)
            &&Runes.slots(s)==2&&Runes.list(s).equals(List.of(rune))&&s.getEnchantmentLevel(enchant)==1
            &&tag.hasUUID("QaWeaponOwner")&&tag.getUUID("QaWeaponOwner").equals(owner);
    }
    static boolean ring(ServerPlayer p){return p.getUUID().equals(ua)&&components(p.getMainHandItem(),ua,RING,"rift_v",37,p)&&p.getInventory().countItem(item(RING))==1;}
    static boolean bone(ServerPlayer p){return p.getUUID().equals(ub)&&components(p.getMainHandItem(),ub,BONE,"stolen_soul_v",38,p)&&p.getInventory().countItem(item(BONE))==1;}
    static boolean curio(ServerPlayer p){return CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("necklace").orElseThrow().getStacks().getStackInSlot(0).is(item("longevity_necklace"));}
    static long endReady(ServerPlayer p){return p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getCompound("EndWeaponCooldowns").getLong(KEY);}
    static boolean ringState(ServerPlayer p){var m=AcademyRewardState.active(p);return m!=null&&m.name().equals(mode)&&AcademyRewardState.ledger(p).getLong("AcademyRingSwitch")==ringReady;}
    static boolean ringMirror(ServerPlayer p){return AcademyRewards.mode(p.getMainHandItem(),AcademyRewardMode.DAGGER).name().equals(mode);}
    static void ask(Path dir,int n,String who,String action)throws Exception{stage=n;asked=ticks;write(dir.resolve("request.txt"),n+"|"+who+"|"+action);}
    static boolean ack(Path dir,int n,String name,UUID id,String action)throws Exception{var f=dir.resolve("ack-"+n+"-"+name+".txt");if(!Files.exists(f))return false;require(Files.readString(f).equals(n+"|"+id+"|"+action),"Bad client receipt "+n);return true;}
    static boolean both(Path dir,int n)throws Exception{return ack(dir,n,A,ua,"observe")&&ack(dir,n,B,ub,"observe");}
    static void platform(ServerLevel w,BlockPos p){for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){w.getChunk(p.offset(x,0,z));w.setBlock(p.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<4;y++)w.setBlock(p.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}}
    static void at(ServerPlayer p,BlockPos pos){p.teleportTo(p.serverLevel(),pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);}
    static List<ItemEntity> drops(ServerLevel w,UUID id){return w.getEntitiesOfClass(ItemEntity.class,new AABB(DROP).inflate(8),e->{var tag=e.getItem().getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();return e.isAlive()&&tag.hasUUID("QaWeaponOwner")&&tag.getUUID("QaWeaponOwner").equals(id);});}
    static void finish(MinecraftServer server,Path dir,String phase)throws Exception{done=true;write(dir.resolve(phase+"-result.txt"),String.join("\n",rows)+"\nWEAPON_LIFECYCLE_COMPLETE "+phase+"\n");server.halt(false);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.mpweaponlife");if(root==null||done)return;
        ticks++;var server=e.getServer();var w=server.overworld();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<24000,"Dedicated lifecycle deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(stage!=0)require(ticks-asked<1800,"Stage timeout "+stage);
            if(stage==0){
                if(a==null||b==null)return;
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"Real TCP clients required");
                if(Files.exists(dir.resolve("restart-mode"))){
                    var cp=Files.readAllLines(dir.resolve("checkpoint.txt"));ua=UUID.fromString(cp.get(0));ub=UUID.fromString(cp.get(1));mode=cp.get(2);ringReady=Long.parseLong(cp.get(3));boneReady=Long.parseLong(cp.get(4));
                    check("WL-08",ring(a)&&bone(b)&&curio(a),"disk restart preserves both weapons, runes, enchantments, wear, names and Curios");
                    check("WL-09",ringState(a)&&endReady(b)==boneReady,"absolute cooldowns and player-owned form survive restart");
                    ask(dir,20,"both","observe");return;
                }
                ua=a.getUUID();ub=b.getUUID();platform(w,HOME);platform(w,DROP);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                w.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true,server);
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().selected=0;p.setRespawnPosition(Level.OVERWORLD,HOME,0,true,false);at(p,HOME);}
                a.setItemSlot(EquipmentSlot.MAINHAND,marked(a,RING,"rift_v"));
                b.setItemSlot(EquipmentSlot.MAINHAND,marked(b,BONE,"stolen_soul_v"));
                CuriosApi.getCuriosInventory(a).orElseThrow().setEquippedCurio("necklace",0,new ItemStack(item("longevity_necklace")));
                ((WeaponInputHandler)a.getMainHandItem().getItem()).onWeaponAction(a,a.getMainHandItem(),WeaponInputHandler.Action.RIGHT_CLICK);
                mode=AcademyRewardState.active(a).name();ringReady=AcademyRewardState.ledger(a).getLong("AcademyRingSwitch");
                b.setShiftKeyDown(true);((WeaponInputHandler)b.getMainHandItem().getItem()).onWeaponAction(b,b.getMainHandItem(),WeaponInputHandler.Action.SHIFT_LEFT_CLICK);b.setShiftKeyDown(false);boneReady=endReady(b);
                require(!mode.equals("DAGGER")&&ringReady-w.getGameTime()==300&&boneReady-w.getGameTime()==320&&ring(a)&&bone(b)&&curio(a),"Native skill fixture did not commit");
                ask(dir,1,"both","observe");return;
            }
            if(stage==1&&a!=null&&b!=null&&both(dir,1)){check("WL-01",ring(a)&&bone(b)&&ringState(a)&&endReady(b)==boneReady,"initial legal loadouts and actual server casts");deadA=a;a.kill();ask(dir,2,A,"respawn");return;}
            if(stage==2&&a!=null&&b!=null&&ack(dir,2,A,ua,"respawn")&&a!=deadA&&a.isAlive()){
                check("WL-02",ring(a)&&curio(a),"keepInventory death preserves one runed ring and necklace");
                check("WL-03",ringState(a)&&bone(b)&&endReady(b)==boneReady,"form/cooldown survive clone and peer unaffected");
                w.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(false,server);at(b,DROP);deadB=b;b.kill();ask(dir,3,B,"respawn");return;
            }
            if(stage==3&&a!=null&&b!=null&&ack(dir,3,B,ub,"respawn")&&b!=deadB&&b.isAlive()){
                var list=drops(w,ub);check("WL-04",b.getInventory().countItem(item(BONE))==0&&list.size()==1&&components(list.getFirst().getItem(),ub,BONE,"stolen_soul_v",38,b),"normal death yields exactly one intact marked weapon");
                require(list.size()==1,"Cannot recover unique weapon");at(b,DROP);
                var drop=list.getFirst();drop.setNoPickUpDelay();drop.playerTouch(b);
                // Recovered item can occupy any free inventory slot. Select it without copying.
                for(int i=0;i<9;i++)if(b.getInventory().getItem(i).is(item(BONE))){b.getInventory().selected=i;break;}
                check("WL-05",bone(b)&&drops(w,ub).isEmpty()&&endReady(b)==boneReady&&ring(a),"native pickup conserves components and cooldown, A unaffected");
                at(b,HOME);at(a,HOME);oldA=a;ask(dir,4,A,"disconnect");return;
            }
            if(stage==4&&a==null&&b!=null&&ack(dir,4,A,ua,"disconnect")){
                check("WL-06",bone(b)&&endReady(b)==boneReady,"peer remains connected with own loadout");
                write(dir.resolve("reconnect-ready"),"ready");stage=5;asked=ticks;return;
            }
            if(stage==5&&a!=null&&b!=null){
                require(a!=oldA&&a.getUUID().equals(ua),"Reconnect must create new player with same UUID");
                ask(dir,6,"both","observe");return;
            }
            if(stage==6&&a!=null&&b!=null&&both(dir,6)){
                check("WL-07",ring(a)&&curio(a)&&ringState(a)&&ringMirror(a)&&bone(b),"real reconnect restores mode, rune, necklace, inventory and client mirror");
                write(dir.resolve("checkpoint.txt"),String.join("\n",ua.toString(),ub.toString(),mode,Long.toString(ringReady),Long.toString(boneReady))+"\n");finish(server,dir,"initial");return;
            }
            if(stage==20&&a!=null&&b!=null&&both(dir,20)){
                check("WL-10",ring(a)&&bone(b)&&ringMirror(a)&&curio(a)&&a.isAlive()&&b.isAlive(),"two new TCP clients observe restored equipment");
                finish(server,dir,"restart");
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
