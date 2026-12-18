package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.hunt.PouchMenu;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.travel.KotomkaItem;
import org.slavicmyths.travel.KotomkaMenu;

@EventBusSubscriber(modid="slavicmyths")
public final class ContainerServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB";
    private static int ticks,stage,requestedAt,ackedAt,passed,failed,aid,bid;
    private static boolean initialized,done;
    private static UUID uuidA,uuidB;
    private static Item trophyA,trophyB;
    private static ChestBlockEntity chest;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void check(String id,boolean ok,String detail){rows.add((ok?"PASS ":"FAIL ")+id+" "+detail);if(ok)passed++;else failed++;System.out.println("MP_CONTAINER_RESULT "+rows.getLast());}
    private static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    private static Item item(String id){Item i=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));require(i!=Items.AIR,"missing fixture "+id);return i;}
    private static ItemStack pouch(ServerPlayer p){return p.getInventory().getItem(0);}
    private static int inside(ServerPlayer p,Item item){return ItemState.inventory(pouch(p),false,p.registryAccess()).stream().filter(s->s.is(item)).mapToInt(ItemStack::getCount).sum();}
    private static int stored(ServerPlayer p){return ItemState.inventory(pouch(p),false,p.registryAccess()).stream().mapToInt(ItemStack::getCount).sum();}
    private static int inv(ServerPlayer p,Item i){return p.getInventory().countItem(i);}
    private static boolean isolated(ServerPlayer a,ServerPlayer b){return inside(a,trophyB)==0&&inside(b,trophyA)==0&&inv(a,trophyB)==0&&inv(b,trophyA)==0;}
    private static boolean totals(ServerPlayer a,ServerPlayer b){return inside(a,trophyA)+inv(a,trophyA)==12&&inside(b,trophyB)+inv(b,trophyB)==19&&isolated(a,b);}
    private static void ask(Path dir,int next,String who,String kind,String action,int slot,ServerPlayer a,ServerPlayer b)throws Exception{
        stage=next;requestedAt=ticks;ackedAt=0;aid=a.containerMenu.containerId;bid=b.containerMenu.containerId;
        write(dir.resolve("request.txt"),stage+"|"+who+"|"+kind+"|"+aid+"|"+bid+"|"+action+"|"+slot);
    }
    private static boolean ackOne(Path dir,ServerPlayer p,int id,String action,int slot)throws Exception{
        Path file=dir.resolve("ack-"+stage+"-"+p.getScoreboardName()+".txt");if(!Files.isRegularFile(file))return false;
        require(Files.readString(file).equals(stage+"|"+p.getUUID()+"|"+id+"|"+action+"|"+slot),"bad client receipt "+stage);return true;
    }
    private static boolean ack(Path dir,ServerPlayer a,ServerPlayer b,String who,String action,int slot)throws Exception{
        boolean ok=(!who.equals(B)?ackOne(dir,a,aid,action,slot):true)&&(!who.equals(A)?ackOne(dir,b,bid,action,slot):true);
        if(!ok){require(ticks-requestedAt<1200,"no client receipt stage "+stage);return false;}
        if(ackedAt==0){ackedAt=ticks;return false;}return ticks-ackedAt>=30;
    }
    private static void open(ServerPlayer p){require(p.containerMenu==p.inventoryMenu,"unexpected open menu");PouchMenu.open(p,InteractionHand.MAIN_HAND);}
    private static ItemStack bag(ServerPlayer p){return p.getInventory().getItem(0);}
    private static int bagCount(ServerPlayer p,Item item){
        var items=net.minecraft.core.NonNullList.withSize(27,ItemStack.EMPTY);
        bag(p).getOrDefault(ItemState.KOTOMKA_CONTENTS.get(),net.minecraft.world.item.component.ItemContainerContents.EMPTY).copyInto(items);
        return items.stream().filter(s->s.is(item)).mapToInt(ItemStack::getCount).sum();
    }
    private static boolean bagTotals(ServerPlayer a,ServerPlayer b){
        return bagCount(a,Items.STONE)+inv(a,Items.STONE)==12&&bagCount(b,Items.OAK_PLANKS)+inv(b,Items.OAK_PLANKS)==19
                &&bagCount(a,Items.OAK_PLANKS)==0&&bagCount(b,Items.STONE)==0;
    }
    private static void openBag(ServerPlayer p){
        require(p.containerMenu==p.inventoryMenu,"unexpected open menu");
        // Exercise the real use method; the client then operates the actual synchronized screen.
        bag(p).getItem().use(p.level(),p,InteractionHand.MAIN_HAND);
        require(p.containerMenu instanceof KotomkaMenu&&p.containerMenu.slots.size()==63,"27+36 slot menu required");
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.mpcontainers");if(root==null||done)return;
        ticks++;var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<20000,"dedicated suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(a==null||b==null){
                if(initialized&&stage==8&&a==null&&b!=null){check("MP-C08",b.containerMenu instanceof PouchMenu&&inside(b,trophyB)==19,"B menu and content survive A disconnect");write(dir.resolve("reconnect-ready"),"ready");stage=9;return;}
                if(initialized&&stage==22&&a==null&&b!=null){check("MP-K09",b.containerMenu instanceof KotomkaMenu&&bagCount(b,Items.OAK_PLANKS)==19,"B kotomka survives A disconnect");write(dir.resolve("kotomka-reconnect-ready"),"ready");stage=23;return;}
                require(!initialized||(stage==9||stage==23)&&b!=null,"unexpected disconnect stage "+stage);return;
            }
            var w=server.overworld();
            if(!initialized){
                require(server.getPlayerList().getPlayers().size()==2&&!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two TCP clients required");
                uuidA=a.getUUID();uuidB=b.getUUID();trophyA=item("ovinnaya_zola");trophyB=item("klyk_volkolaka");
                require(PouchMenu.allowed(new ItemStack(trophyA))&&PouchMenu.allowed(new ItemStack(trophyB))&&!PouchMenu.allowed(new ItemStack(Items.STONE)),"fixture tag mismatch");
                var spawn=w.getSharedSpawnPos();int x=spawn.getX(),z=spawn.getZ(),y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
                for(int dx=-2;dx<=5;dx++)for(int dz=-2;dz<=2;dz++){w.setBlock(new BlockPos(x+dx,y-1,z+dz),Blocks.STONE.defaultBlockState(),2);for(int dy=0;dy<3;dy++)w.setBlock(new BlockPos(x+dx,y+dy,z+dz),Blocks.AIR.defaultBlockState(),2);}
                var pos=new BlockPos(x+1,y,z+1);w.setBlockAndUpdate(pos,Blocks.CHEST.defaultBlockState());chest=(ChestBlockEntity)w.getBlockEntity(pos);require(chest!=null,"chest fixture missing");
                chest.setItem(0,new ItemStack(Items.DIAMOND,32));chest.setChanged();
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().selected=0;p.getInventory().setItem(0,new ItemStack(ModItems.MESHOCHEK_TROFEEV.get()));p.getInventory().setItem(9,new ItemStack(p==a?trophyA:trophyB,p==a?12:19));p.getInventory().setItem(10,new ItemStack(Items.STONE,3));p.getInventory().setItem(11,new ItemStack(ModItems.MESHOCHEK_TROFEEV.get()));}
                a.teleportTo(w,x+.5,y,z+.5,0,0);b.teleportTo(w,x+3.5,y,z+.5,0,0);
                initialized=true;requestedAt=ticks;return;
            }
            if(stage==0){if(ticks-requestedAt<60)return;open(a);open(b);ask(dir,1,"both","pouch","quick",9,a,b);return;}
            if(stage==1&&ack(dir,a,b,"both","quick",9)){
                check("MP-C01",inside(a,trophyA)==12&&inside(b,trophyB)==19&&inv(a,trophyA)==0&&inv(b,trophyB)==0,"both deposit via real shift-click");
                check("MP-C02",totals(a,b)&&stored(a)==12&&stored(b)==19,"isolated pouches and conserved totals");
                ask(dir,2,"both","pouch","quick",10,a,b);return;
            }
            if(stage==2&&ack(dir,a,b,"both","quick",10)){
                check("MP-C03",inv(a,Items.STONE)==3&&inv(b,Items.STONE)==3&&stored(a)==12&&stored(b)==19,"non-trophies rejected");
                ask(dir,3,"both","pouch","quick",11,a,b);return;
            }
            if(stage==3&&ack(dir,a,b,"both","quick",11)){
                check("MP-C04",inv(a,ModItems.MESHOCHEK_TROFEEV.get())==2&&inv(b,ModItems.MESHOCHEK_TROFEEV.get())==2&&stored(a)==12&&stored(b)==19,"nested pouch rejected");
                ask(dir,4,"both","pouch","swap",0,a,b);return;
            }
            if(stage==4&&ack(dir,a,b,"both","swap",0)){
                check("MP-C05",pouch(a).is(ModItems.MESHOCHEK_TROFEEV.get())&&pouch(b).is(ModItems.MESHOCHEK_TROFEEV.get())&&totals(a,b)&&stored(a)==12&&stored(b)==19,"hotbar swap cannot move held pouch");
                ask(dir,5,"both","pouch","quick",36,a,b);return;
            }
            if(stage==5&&ack(dir,a,b,"both","quick",36)){
                check("MP-C06",pouch(a).is(ModItems.MESHOCHEK_TROFEEV.get())&&pouch(b).is(ModItems.MESHOCHEK_TROFEEV.get())&&totals(a,b),"held slot locked against shift-click");
                ask(dir,6,A,"pouch","close",0,a,b);return;
            }
            if(stage==6&&ack(dir,a,b,A,"close",0)){
                check("MP-C07",a.containerMenu==a.inventoryMenu&&b.containerMenu instanceof PouchMenu&&inside(a,trophyA)==12&&inside(b,trophyB)==19,"close saves A and leaves B open");
                open(a);ask(dir,7,A,"pouch","observe",0,a,b);return;
            }
            if(stage==7&&ack(dir,a,b,A,"observe",0)){
                write(dir.resolve("disconnect-a"),"disconnect");stage=8;return;
            }
            if(stage==8)return;
            if(stage==9){
                require(a.getUUID().equals(uuidA)&&b.getUUID().equals(uuidB),"changed identity after reconnect");
                check("MP-C09",totals(a,b)&&inside(a,trophyA)==12&&inside(b,trophyB)==19,"saved pouch state after actual reconnect");
                open(a);ask(dir,10,"both","pouch","quick",0,a,b);return;
            }
            if(stage==10&&ack(dir,a,b,"both","quick",0)){
                check("MP-C10",inside(a,trophyA)==0&&inside(b,trophyB)==0&&inv(a,trophyA)==12&&inv(b,trophyB)==19&&totals(a,b),"withdraw preserves original counts");
                ask(dir,11,"both","pouch","close",0,a,b);return;
            }
            if(stage==11&&ack(dir,a,b,"both","close",0)){
                require(a.containerMenu==a.inventoryMenu&&b.containerMenu==b.inventoryMenu,"close not processed");
                a.openMenu(chest);b.openMenu(chest);ask(dir,12,"both","chest","quick",0,a,b);return;
            }
            if(stage==12&&ack(dir,a,b,"both","quick",0)){
                int aa=inv(a,Items.DIAMOND),bb=inv(b,Items.DIAMOND),cc=chest.getItem(0).getCount();
                check("MP-C11",aa+bb+cc==32&&cc==0,"shared chest conservation A="+aa+" B="+bb+" chest="+cc);
                check("MP-C12",(aa==32&&bb==0||aa==0&&bb==32)&&totals(a,b),"only one player receives contested stack");
                ask(dir,13,"both","chest","close",0,a,b);return;
            }
            if(stage==13&&ack(dir,a,b,"both","close",0)){
                check("MP-C13",a.containerMenu==a.inventoryMenu&&b.containerMenu==b.inventoryMenu&&inv(a,Items.DIAMOND)+inv(b,Items.DIAMOND)==32&&totals(a,b),"final closed menu conservation");
                check("MP-K01",KotomkaRecipeQa.craftAndDye(w),"normal recipe, all sixteen colors, 27 occupied slots, custom name, serialization and invalid inputs");
                for(var p:List.of(a,b)){
                    p.getInventory().clearContent();p.getInventory().selected=0;
                    p.getInventory().setItem(0,new ItemStack(ModItems.KOTOMKA.get()));
                    p.getInventory().setItem(9,new ItemStack(p==a?Items.STONE:Items.OAK_PLANKS,p==a?12:19));
                    p.getInventory().setItem(10,new ItemStack(ModItems.KOTOMKA.get()));
                    p.getInventory().setItem(11,new ItemStack(Items.SHULKER_BOX));
                }
                openBag(a);openBag(b);ask(dir,14,"both","kotomka","quick",27,a,b);return;
            }
            if(stage==14&&ack(dir,a,b,"both","quick",27)){
                check("MP-K02",bagTotals(a,b)&&bagCount(a,Items.STONE)==12&&bagCount(b,Items.OAK_PLANKS)==19,"real deposits into isolated kotomkas");
                ask(dir,15,"both","kotomka","quick",28,a,b);return;
            }
            if(stage==15&&ack(dir,a,b,"both","quick",28)){
                check("MP-K03",inv(a,ModItems.KOTOMKA.get())==2&&inv(b,ModItems.KOTOMKA.get())==2&&bagTotals(a,b),"nested kotomka rejected");
                ask(dir,16,"both","kotomka","quick",29,a,b);return;
            }
            if(stage==16&&ack(dir,a,b,"both","quick",29)){
                check("MP-K04",inv(a,Items.SHULKER_BOX)==1&&inv(b,Items.SHULKER_BOX)==1&&bagTotals(a,b),"shulker rejected");
                ask(dir,17,"both","kotomka","swap",0,a,b);return;
            }
            if(stage==17&&ack(dir,a,b,"both","swap",0)){
                check("MP-K05",bag(a).is(ModItems.KOTOMKA.get())&&bag(b).is(ModItems.KOTOMKA.get())&&bagCount(a,Items.STONE)==12&&bagCount(b,Items.OAK_PLANKS)==19,"held item cannot swap into storage");
                ask(dir,18,"both","kotomka","swap_offhand",0,a,b);return;
            }
            if(stage==18&&ack(dir,a,b,"both","swap_offhand",0)){
                check("MP-K06",a.getOffhandItem().isEmpty()&&b.getOffhandItem().isEmpty()&&bagCount(a,Items.STONE)==12&&bagCount(b,Items.OAK_PLANKS)==19,"offhand swap cannot remove storage contents");
                ask(dir,19,"both","kotomka","quick",54,a,b);return;
            }
            if(stage==19&&ack(dir,a,b,"both","quick",54)){
                check("MP-K07",bag(a).is(ModItems.KOTOMKA.get())&&bag(b).is(ModItems.KOTOMKA.get())&&bagTotals(a,b),"held slot locked against shift click");
                ask(dir,20,A,"kotomka","close",0,a,b);return;
            }
            if(stage==20&&ack(dir,a,b,A,"close",0)){
                check("MP-K08",a.containerMenu==a.inventoryMenu&&b.containerMenu instanceof KotomkaMenu&&bagCount(a,Items.STONE)==12&&bagCount(b,Items.OAK_PLANKS)==19,"close saves independently");
                openBag(a);ask(dir,21,A,"kotomka","observe",0,a,b);return;
            }
            if(stage==21&&ack(dir,a,b,A,"observe",0)){
                write(dir.resolve("disconnect-a"),"disconnect");stage=22;return;
            }
            if(stage==22)return;
            if(stage==23){
                require(a.getUUID().equals(uuidA)&&b.getUUID().equals(uuidB),"changed identity after kotomka reconnect");
                check("MP-K10",bagTotals(a,b)&&bagCount(a,Items.STONE)==12&&bagCount(b,Items.OAK_PLANKS)==19,"kotomka contents survive actual reconnect");
                openBag(a);ask(dir,24,"both","kotomka","quick",0,a,b);return;
            }
            if(stage==24&&ack(dir,a,b,"both","quick",0)){
                check("MP-K11",bagCount(a,Items.STONE)==0&&bagCount(b,Items.OAK_PLANKS)==0&&inv(a,Items.STONE)==12&&inv(b,Items.OAK_PLANKS)==19&&bagTotals(a,b),"withdraw preserves original counts");
                ask(dir,25,"both","kotomka","close",0,a,b);return;
            }
            if(stage==25&&ack(dir,a,b,"both","close",0)){
                check("MP-K12",a.containerMenu==a.inventoryMenu&&b.containerMenu==b.inventoryMenu&&bagTotals(a,b),"final closed kotomka conservation");
                done=true;write(dir.resolve("containers-result.txt"),String.join("\n",rows)+"\nMP_CONTAINERS_COMPLETE passed="+passed+" failed="+failed+"\n");server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
