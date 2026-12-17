package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.content.weapons.end.EndWeaponSpec;
import org.slavicmyths.content.weapons.end.EndWeapons;

@EventBusSubscriber(modid="slavicmyths")
public final class SkillServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB";
    private static final String KEY=EndWeaponSpec.CHOIR.key(Action.LEFT_CLICK);
    private static final String SHIFT=EndWeaponSpec.CHOIR.key(Action.SHIFT_LEFT_CLICK);
    private static final String CHALICE=EndWeaponSpec.CHALICE.key(Action.LEFT_CLICK);
    private static int ticks,stage,requestedAt,ackedAt,passed,failed;
    private static boolean initialized,done;
    private static long first,second,previous;
    private static CompoundTag baseline;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void check(String id,boolean ok,String detail){
        String line=(ok?"PASS ":"FAIL ")+id+" "+detail;
        rows.add(line);if(ok)passed++;else failed++;System.out.println("MP_SKILL_RESULT "+line);
    }
    private static void write(Path file,String data)throws Exception{
        var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,data);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
    }
    private static CompoundTag ledger(ServerPlayer p){return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("EndWeaponCooldowns");}
    private static long ready(ServerPlayer p,String key){return ledger(p).getLong(key);}
    private static long mirror(ServerPlayer p,String key){return p.getMainHandItem().getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getLong(key);}
    private static void equip(ServerPlayer p,EndWeaponSpec spec){p.getInventory().setItem(0,new ItemStack(EndWeapons.item(spec)));p.getInventory().selected=0;}
    private static void ask(Path dir,ServerPlayer p,int action,String item,boolean menu,String key)throws Exception{
        requestedAt=ticks;ackedAt=0;write(dir.resolve("request.txt"),stage+"|"+p.getScoreboardName()+"|"+action+"|"+item+"|"+menu+"|"+key);
    }
    private static String[] ack(Path dir,ServerPlayer p,ServerPlayer peer)throws Exception{
        var file=dir.resolve("ack-"+stage+".txt");
        if(!Files.exists(file)){require(ticks-requestedAt<1200,"no client receipt stage "+stage);return null;}
        var a=Files.readString(file).split("\\|",-1);
        require(a.length==4&&a[0].equals(Integer.toString(stage))&&a[1].equals(p.getUUID().toString()),"bad receipt stage "+stage);
        require(a[3].equals(peer.getUUID().toString()),"peer not visible stage "+stage+" "+a[3]);
        if(ackedAt==0){ackedAt=ticks;return null;}
        return ticks-ackedAt>=20?a:null;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.mpskills");if(root==null||done)return;
        ticks++;var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer(),"not dedicated");require(ticks<16000,"suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(a==null||b==null){require(!initialized,"client disconnected during skills");return;}
            var w=server.overworld();long now=w.getGameTime();
            if(!initialized){
                require(server.getPlayerList().getPlayers().size()==2&&!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two distinct TCP players required");
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                w.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,server);
                var spawn=w.getSharedSpawnPos();int x=spawn.getX(),z=spawn.getZ(),y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
                for(int dx=-2;dx<=22;dx++)for(int dz=-2;dz<=2;dz++){w.setBlock(new BlockPos(x+dx,y-1,z+dz),Blocks.STONE.defaultBlockState(),2);for(int dy=0;dy<3;dy++)w.setBlock(new BlockPos(x+dx,y+dy,z+dz),Blocks.AIR.defaultBlockState(),2);}
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();equip(p,EndWeaponSpec.CHOIR);p.removeAllEffects();}
                a.teleportTo(w,x+.5,y,z+.5,0,0);b.teleportTo(w,x+20.5,y,z+.5,0,0);
                require(ready(a,KEY)==0&&ready(b,KEY)==0,"dirty cooldown fixture");
                initialized=true;requestedAt=ticks;return;
            }
            if(stage==0){if(ticks-requestedAt<80)return;stage=1;ask(dir,a,Action.LEFT_CLICK.id(),"slavicmyths:end_sphere_choir",false,KEY);return;}
            if(stage==1&&ack(dir,a,b)!=null){
                first=ready(a,KEY);check("MP-SK01",first>now&&a.hasEffect(MobEffects.DAMAGE_RESISTANCE),"A activation deadline="+first+" now="+now);
                check("MP-SK02",ready(b,KEY)==0&&!b.hasEffect(MobEffects.DAMAGE_RESISTANCE),"B remains unaffected outside radius");
                stage=2;ask(dir,a,Action.LEFT_CLICK.id(),"slavicmyths:end_sphere_choir",false,KEY);return;
            }
            if(stage==2){var r=ack(dir,a,b);if(r==null)return;
                check("MP-SK03",first>now&&ready(a,KEY)==first,"repeat did not extend cooldown: "+first+" -> "+ready(a,KEY));
                check("MP-SK04",first>0&&Long.parseLong(r[2])==first&&mirror(a,KEY)==first,"client HUD source equals server deadline");
                stage=3;ask(dir,b,Action.LEFT_CLICK.id(),"slavicmyths:end_sphere_choir",false,KEY);return;
            }
            if(stage==3&&ack(dir,b,a)!=null){
                second=ready(b,KEY);check("MP-SK05",second>now&&b.hasEffect(MobEffects.DAMAGE_RESISTANCE)&&ready(a,KEY)==first,"B independently activated");
                stage=4;ask(dir,b,-100,"slavicmyths:end_sphere_choir",false,KEY);return;
            }
            if(stage==4){var r=ack(dir,b,a);if(r==null)return;
                check("MP-SK06",second>0&&Long.parseLong(r[2])==second&&mirror(b,KEY)==second,"B client HUD source equals own deadline");
                stage=5;previous=ready(a,SHIFT);ask(dir,a,Action.SHIFT_LEFT_CLICK.id(),"slavicmyths:end_sphere_choir",false,SHIFT);return;
            }
            if(stage==5&&ack(dir,a,b)!=null){
                check("MP-SK07",!a.isShiftKeyDown()&&ready(a,SHIFT)==previous&&!a.hasEffect(MobEffects.MOVEMENT_SPEED),"wrong modifier rejected");
                stage=6;baseline=ledger(a).copy();ask(dir,a,99,"slavicmyths:end_sphere_choir",false,KEY);return;
            }
            if(stage==6&&ack(dir,a,b)!=null){
                check("MP-SK08",ledger(a).equals(baseline),"invalid wire action rejected");
                equip(a,EndWeaponSpec.BONE);baseline=ledger(a).copy();stage=7;ask(dir,a,Action.LEFT_CLICK.id(),"slavicmyths:end_primordial_bone",false,KEY);return;
            }
            if(stage==7&&ack(dir,a,b)!=null){
                check("MP-SK09",ledger(a).equals(baseline)&&a.getMainHandItem().getDamageValue()==0,"unsupported base attack packet rejected");
                equip(a,EndWeaponSpec.CHALICE);a.setHealth(8);previous=ready(a,CHALICE);
                a.openMenu(new SimpleMenuProvider((id,inv,p)->ChestMenu.threeRows(id,inv,new SimpleContainer(27)),Component.literal("QA container")));
                stage=8;ask(dir,a,Action.LEFT_CLICK.id(),"slavicmyths:end_living_star_chalice",true,CHALICE);return;
            }
            if(stage==8&&ack(dir,a,b)!=null){
                check("MP-SK10",a.containerMenu!=a.inventoryMenu&&ready(a,CHALICE)==previous&&Math.abs(a.getHealth()-8)<.01,"open container blocks healing skill");
                a.closeContainer();equip(a,EndWeaponSpec.CHOIR);stage=9;return;
            }
            if(stage==9){if(now<=Math.max(first,ready(a,KEY))+2)return;stage=10;ask(dir,a,Action.LEFT_CLICK.id(),"slavicmyths:end_sphere_choir",false,KEY);return;}
            if(stage==10&&ack(dir,a,b)!=null){
                check("MP-SK11",first>0&&ready(a,KEY)>now&&ready(a,KEY)>first&&a.hasEffect(MobEffects.DAMAGE_RESISTANCE),"real cooldown expiry and recast");
                done=true;write(dir.resolve("skills-result.txt"),String.join("\n",rows)+"\nMP_SKILLS_COMPLETE passed="+passed+" failed="+failed+"\n");server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),failure.toString());}catch(Exception ignored){}server.halt(false);}
    }
}
