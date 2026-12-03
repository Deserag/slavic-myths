package org.slavicmyths.verify;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.ships.*;

@GameTestHolder("slavicmyths_ship_sail")
@PrefixGameTestTemplate(false)
public final class ShipSailGameTest {
    private static ItemStack banner(net.minecraft.server.level.ServerLevel level){
        var registry=level.registryAccess().registryOrThrow(Registries.BANNER_PATTERN);
        var item=new ItemStack(Items.BLUE_BANNER);
        item.set(DataComponents.BANNER_PATTERNS,new BannerPatternLayers.Builder()
            .add(registry.getHolderOrThrow(BannerPatterns.CREEPER),DyeColor.YELLOW)
            .add(registry.getHolderOrThrow(BannerPatterns.STRIPE_BOTTOM),DyeColor.WHITE).build());return item;
    }
    private static int action(int mast,int color,int type,int size,boolean banner){return 700+(mast+1)*2048+color*64+type*16+size*2+(banner?1:0);}
    private static void give(net.minecraft.server.level.ServerPlayer p,Item item,int count){if(count>0)p.getInventory().add(new ItemStack(item,count));}
    private static void fund(net.minecraft.server.level.ServerPlayer p,ShipyardModular.Materials c){
        give(p,Items.OAK_LOG,c.logs());give(p,Items.OAK_PLANKS,c.planks());give(p,Items.IRON_INGOT,c.iron());give(p,Items.STRING,c.string());
        give(p,RaftContent.DECK_SECTION.get(),c.deckSections());give(p,RaftContent.RAIL_MODULE.get(),c.railKits());give(p,RaftContent.HELM_MODULE.get(),c.helms());
        give(p,RaftContent.SAIL_MODULE.get(),c.basicSails());give(p,RaftContent.SAIL_LINEN_MODULE.get(),c.linenSails());give(p,RaftContent.SAIL_REINFORCED_MODULE.get(),c.reinforcedSails());
    }
    @GameTest(template="empty",timeoutTicks=120,batch="sail_editor")
    public static void catalogueLayerCostsAndAtomicConfirmation(GameTestHelper t){
        var level=t.getLevel();var station=t.absolutePos(new BlockPos(3,2,3));level.setBlock(station,RaftContent.SHIPYARD_BENCH.get().defaultBlockState(),2);
        var p=Ocean26GameTests.player(level,"SailEditor",net.minecraft.world.phys.Vec3.atCenterOf(station.above()));
        var catalogue=ShipSailPatterns.catalogue(level.registryAccess(),0);
        t.assertTrue(catalogue.size()>=40&&ShipSailPatterns.catalogue(level.registryAccess(),1).size()>=20,"Missing registered catalogue patterns");
        var sun=new ShipSailAppearance.Mark("slavicmyths:sail_sun",DyeColor.RED.getId());
        var moon=new ShipSailAppearance.Mark("slavicmyths:sail_moon",DyeColor.BLUE.getId());
        for(var kind:ShipSectionPlan.ShipClass.values()){
            var old=ShipBuildConfiguration.initial(kind);int units=old.sailTiers().stream().mapToInt(Integer::intValue).sum();
            for(int count:new int[]{1,2,6,16}){
                var marks=new ArrayList<ShipSailAppearance.Mark>();for(int i=0;i<count;i++)marks.add(i%2==0?sun:moon);
                var next=old.withSails(new ShipSailAppearance(0,0,marks));
                t.assertTrue(ShipSailAppearance.dyeCost(old,next)==count*units,"Layer price wrong for "+kind+" / "+count);
                t.assertTrue(next.equals(ShipBuildConfiguration.load(next.save()))&&next.equals(ShipBuildConfiguration.fromWire(next.wire())),"Sixteen-layer persistence failed");
                var reversed=new ArrayList<>(marks);Collections.reverse(reversed);
                var reordered=next.withSails(new ShipSailAppearance(0,0,reversed));
                t.assertTrue(ShipSailAppearance.dyeCost(next,reordered)==0&&ShipSailAppearance.dyeCost(next,old)==0,"Reordering/removal charged dye");
            }
        }
        p.getAbilities().instabuild=true;var old=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.LARGEST).withSail(1,2).withSail(2,3).withSail(3,3);
        var item=ShipyardModular.build(p,old);
        p.openMenu(new SimpleMenuProvider((id,inv,viewer)->new ShipyardMenu(id,inv,station),Component.literal("Shipyard")),b->b.writeBlockPos(station));
        var menu=(ShipyardMenu)p.containerMenu;menu.getSlot(0).set(item);p.getAbilities().instabuild=false;p.getInventory().clearContent();
        var next=old.withSails(new ShipSailAppearance(0,0,List.of(sun,moon)));
        give(p,Items.RED_DYE,9);
        t.assertTrue(!menu.applySails(p,menu.containerId,old.wire(),next.wire(),false)&&p.getInventory().countItem(Items.RED_DYE)==9&&ShipyardModular.configuration(menu.inspected()).equals(old),"Failed editor confirmation consumed resources");
        give(p,Items.BLUE_DYE,9);
        t.assertTrue(!menu.applySails(p,menu.containerId+1,old.wire(),next.wire(),false),"Wrong menu accepted");
        t.assertTrue(!menu.applySails(p,menu.containerId,old.wire(),next.withWood("minecraft:birch_planks").wire(),false),"Sail packet changed hull material");
        t.assertTrue(!menu.applySails(p,menu.containerId,old.wire(),next.wire(),true),"Forged banner import bypassed payment");
        t.assertTrue(menu.applySails(p,menu.containerId,old.wire(),next.wire(),false)&&p.getInventory().countItem(Items.RED_DYE)==0&&p.getInventory().countItem(Items.BLUE_DYE)==0,"Layer confirmation price mismatch");
        t.assertTrue(!menu.applySails(p,menu.containerId,old.wire(),next.wire(),false),"Stale confirmation accepted");
        var reordered=next.withSails(new ShipSailAppearance(0,0,List.of(moon,sun)));
        t.assertTrue(menu.applySails(p,menu.containerId,next.wire(),reordered.wire(),false),"Free layer reordering refused");
        var replacement=reordered.withSails(new ShipSailAppearance(0,0,List.of(moon,moon)));
        give(p,Items.BLUE_DYE,9);
        t.assertTrue(menu.applySails(p,menu.containerId,reordered.wire(),replacement.wire(),false)&&p.getInventory().countItem(Items.BLUE_DYE)==0,"Duplicate replacement was free or double charged");
        t.assertTrue(menu.applySails(p,menu.containerId,replacement.wire(),old.wire(),false),"Free clearing refused");
        menu.getSlot(1).set(banner(level));var imported=old.withSails(ShipSailAppearance.fromBanner(menu.bannerTemplate(),0,0));
        t.assertTrue(menu.applySails(p,menu.containerId,old.wire(),imported.wire(),true)&&menu.bannerTemplate().isEmpty(),"Single-banner alternative charged layer dyes");
        System.out.println("SHIP_SAIL_EDITOR_PASS catalogue="+catalogue.size()+" original="+ShipSailPatterns.catalogue(level.registryAccess(),1).size()+" classes=4 layers=1,2,6,16 payment=true stale=true import=true");
        p.closeContainer();p.discard();t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80,batch="sail_payment")
    public static void tierWeightedAppearanceQuote(GameTestHelper t){
        var old=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.LARGEST)
            .withSail(1,2).withSail(2,3).withSail(3,3);
        var next=old.withSails(old.sails().withColor(DyeColor.BLUE.getId()).withType(1));
        t.assertTrue(ShipSailAppearance.dyeCost(old,next)==9
            &&ShipSailAppearance.clothCost(old,next)==9,"Mixed tiers must cost nine units");
        var split=old.withSails(old.sails().withMast(1,new ShipSailAppearance(DyeColor.RED.getId(),0,List.of()))
            .withMast(2,new ShipSailAppearance(DyeColor.BLUE.getId(),0,List.of())));
        var quote=ShipSailAppearance.dyeCosts(old,split);
        t.assertTrue(quote.get(Items.RED_DYE)==2&&quote.get(Items.BLUE_DYE)==3&&quote.size()==2,"Dyes must be grouped by actual color and tier");
        t.assertTrue(ShipSailAppearance.dyeCost(split,split)==0&&ShipSailAppearance.clothCost(split,split)==0,"Unchanged appearance charged twice");
        var player=Ocean26GameTests.player(t.getLevel(),"TierQuote",net.minecraft.world.phys.Vec3.ZERO);
        player.getAbilities().instabuild=false;player.getInventory().clearContent();give(player,Items.RED_DYE,2);
        boolean refused=false;try{ShipSailAppearance.pay(player,old,split);}catch(IllegalStateException expected){refused=true;}
        t.assertTrue(refused&&player.getInventory().countItem(Items.RED_DYE)==2,"Partial payment on missing dye");
        player.discard();t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80,batch="sail_data")
    public static void dataAndMastIsolation(GameTestHelper t){
        var look=ShipSailAppearance.fromBanner(banner(t.getLevel()),DyeColor.BLUE.getId(),1);
        var base=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.LARGE).withWood("slavicmyths:linden_planks");
        var changed=base.withSails(base.sails().withMast(1,look)).withSail(1,2);
        t.assertTrue(changed.sails().forMast(0).equals(ShipSailAppearance.DEFAULT)&&changed.sails().forMast(1).marks().size()==2,"Editing mast changed another mast");
        t.assertTrue(changed.equals(ShipBuildConfiguration.load(changed.save()))&&changed.equals(ShipBuildConfiguration.fromWire(changed.wire())),"Sail persistence failed");
        t.assertTrue(changed.resize(1,0).sails().equals(changed.sails())&&changed.withWood("minecraft:birch_planks").sails().equals(changed.sails()),"Other upgrade reset sail data");
        var legacy=base.save();legacy.remove("SailAppearance");t.assertTrue(ShipBuildConfiguration.load(legacy).sails().equals(ShipSailAppearance.DEFAULT),"Legacy sail defaults lost");
        var bad=look.save();bad.putInt("Type",9);boolean rejected=false;try{ShipSailAppearance.load(bad);}catch(IllegalArgumentException ex){rejected=true;}t.assertTrue(rejected,"Invalid sail type accepted");
        bad=look.save();var ints=new ListTag();ints.add(IntTag.valueOf(1));bad.put("Marks",ints);rejected=false;try{ShipSailAppearance.load(bad);}catch(IllegalArgumentException ex){rejected=true;}t.assertTrue(rejected,"Malformed marks silently removed");
        var tag=new CompoundTag();tag.putInt("Version",1);tag.putString("TravelMode","WATER");tag.putInt("Waterline",70);tag.putBoolean("Detached",true);tag.put("Cargo",new ListTag());tag.put(ShipBuildConfiguration.NBT_KEY,changed.save());tag.putDouble("X",.5);tag.putDouble("Z",.5);tag.putDouble("Yaw",0);
        var body=ShipMovingContraption.load(tag);t.assertTrue(body!=null&&ShipMovingContraption.load(body.save()).modularConfiguration().equals(changed),"Moving ship lost sail data");
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80,batch="sail_payment")
    public static void authoritativeBannerAndPayment(GameTestHelper t){
        var level=t.getLevel();var station=t.absolutePos(new BlockPos(3,2,3));level.setBlock(station,RaftContent.SHIPYARD_BENCH.get().defaultBlockState(),2);
        var p=Ocean26GameTests.player(level,"SailCustomer",net.minecraft.world.phys.Vec3.atCenterOf(station.above()));p.getAbilities().instabuild=true;
        var old=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.MEDIUM);var item=ShipyardModular.build(p,old);
        p.openMenu(new SimpleMenuProvider((id,inv,viewer)->new ShipyardMenu(id,inv,station),Component.literal("Shipyard")),b->b.writeBlockPos(station));
        var menu=(ShipyardMenu)p.containerMenu;menu.getSlot(1).set(banner(level));
        t.assertTrue(menu.clickMenuButton(p,116)&&ShipyardModular.configuration(menu.inspected()).equals(old),"Banner input blocked vessel construction");
        p.getAbilities().instabuild=false;p.getInventory().clearContent();
        int apply=action(-1,DyeColor.BLUE.getId(),1,2,true);
        t.assertTrue(!menu.clickMenuButton(p,apply)&&menu.bannerTemplate().getCount()==1&&ShipyardModular.configuration(menu.inspected()).equals(old),"Unpaid sail mutation");
        var look=ShipSailAppearance.fromBanner(banner(level),DyeColor.BLUE.getId(),1);var next=old.withSails(look).withSail(0,2);
        fund(p,ShipyardModular.costs(old,next));give(p,Items.BLUE_DYE,2);give(p,Items.WHITE_WOOL,2);
        t.assertTrue(!menu.clickMenuButton(p,action(3,DyeColor.BLUE.getId(),1,2,true)),"Unknown mast accepted");
        t.assertTrue(!menu.clickMenuButton(p,action(-1,DyeColor.BLUE.getId(),1,3,true))&&p.getInventory().countItem(Items.BLUE_DYE)==2,"Oversized sail spent dye");
        t.assertTrue(menu.clickMenuButton(p,apply)&&ShipyardModular.configuration(menu.inspected()).equals(next),"Valid sail application failed");
        t.assertTrue(menu.bannerTemplate().isEmpty()&&p.getInventory().countItem(Items.BLUE_DYE)==0&&p.getInventory().countItem(Items.WHITE_WOOL)==0,"Wrong sail payment or banner duplication");
        var before=ShipyardModular.configuration(menu.inspected());
        t.assertTrue(!menu.clickMenuButton(p,action(-1,DyeColor.RED.getId(),1,0,true))&&ShipyardModular.configuration(menu.inspected()).equals(before),"Symbol copied without real banner");
        give(p,Items.RED_DYE,2);
        t.assertTrue(menu.clickMenuButton(p,action(-1,DyeColor.RED.getId(),1,0,false)),"Recolor failed");
        var recolored=ShipyardModular.configuration(menu.inspected());t.assertTrue(recolored.sails().marks().equals(look.marks()),"Recolor erased the banner pattern");
        menu.getSlot(1).set(ItemStack.EMPTY);p.getInventory().setItem(9,banner(level));menu.quickMoveStack(p,2);
        t.assertTrue(menu.bannerTemplate().getCount()==1&&p.getInventory().getItem(9).isEmpty(),"Banner quick move used wrong slot");
        p.closeContainer();t.assertTrue(p.getInventory().countItem(Items.BLUE_BANNER)==1,"Unused banner lost on close");p.discard();t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100,batch="sail_world")
    public static void placedResizeCargoAndFlightCache(GameTestHelper t){
        var level=t.getLevel();var anchor=t.absolutePos(new BlockPos(15,35,15));
        for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++){
            level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);
            for(int y=1;y<=30;y++)level.setBlock(anchor.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        var old=new ShipBuildConfiguration(ShipSectionPlan.ShipClass.MEDIUM,0,0,java.util.List.of(1),1,false,false).withWood("slavicmyths:linden_planks");
        var next=old.withTallRig().withSail(0,2).withSails(ShipSailAppearance.fromBanner(banner(level),DyeColor.BLUE.getId(),2));
        ListTag cargo=null;BlockPos chest=null;
        for(int y=1;y<20&&cargo==null;y++)for(int x=-3;x<=3&&cargo==null;x++)for(int z=-4;z<=4&&cargo==null;z++){
            var candidate=new BlockPos(x,y,z);cargo=ShipModularBlockHull.withAddedMovingCargo(level,old,new ListTag(),candidate,Blocks.CHEST.defaultBlockState());if(cargo!=null)chest=candidate;
        }
        t.assertTrue(cargo!=null,"No safe cargo cell");var stored=NonNullList.withSize(27,ItemStack.EMPTY);stored.set(3,new ItemStack(Items.DIAMOND,17));
        ContainerHelper.saveAllItems(cargo.getCompound(0).getCompound("BlockEntity"),stored,level.registryAccess());
        t.assertTrue(ShipModularBlockHull.place(level,anchor,0,old,cargo),"Could not place original rig");
        var p=Ocean26GameTests.player(level,"SailWorld",net.minecraft.world.phys.Vec3.atCenterOf(t.absolutePos(new BlockPos(2,3,2))));p.getAbilities().instabuild=true;
        var item=ShipyardModular.build(p,old);var actor=RaftContent.FIRST_SHIP.get().create(level);t.assertTrue(actor.loadPacked(item),"Could not configure vessel");actor.initializeNativeHull(anchor,0);level.addFreshEntity(actor);
        var before=ShipMovingContraption.prepare(level,anchor,0,old);
        var oldCells=ShipModularBlockHull.localPalette(old);var newCells=ShipModularBlockHull.localPalette(next);
        BlockPos obstacle=newCells.keySet().stream().filter(c->!oldCells.containsKey(c)).findFirst().orElseThrow();
        level.setBlock(anchor.offset(obstacle),Blocks.STONE.defaultBlockState(),2);
        t.assertTrue(!actor.upgradeModularInWorld(p,next)&&actor.modularConfiguration().equals(old),"Rig resized through obstacle");
        level.setBlock(anchor.offset(obstacle),Blocks.AIR.defaultBlockState(),2);
        t.assertTrue(actor.upgradeModularInWorld(p,next),"Safe placed sail refit failed");
        var body=ShipMovingContraption.prepare(level,anchor,0,next);
        t.assertTrue(body!=null&&body.save().getDouble("SailHelp")>before.save().getDouble("SailHelp"),"Flight sail assistance not refreshed at assembly");
        t.assertTrue(body.detach(level,anchor),"Could not assemble decorated vessel");
        var restored=ShipMovingContraption.load(body.save());t.assertTrue(restored!=null&&restored.modularConfiguration().equals(next)&&restored.park(level),"Sail NBT reload/restore failed");
        t.assertTrue(((Container)level.getBlockEntity(anchor.offset(chest))).getItem(3).getCount()==17,"Sail refit lost cargo");
        actor.discard();p.discard();ShipModularBlockHull.remove(level,anchor,0,next);t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80,batch="sail_tall_rig")
    public static void twoStoreyRigAndLegacyIsolation(GameTestHelper t){
        var legacy=new ShipBuildConfiguration(ShipSectionPlan.ShipClass.MEDIUM,0,0,java.util.List.of(1),1,false,false);
        var oldPalette=ShipModularBlockHull.localPalette(legacy);
        var tall=legacy.withTallRig();var larger=tall.withSail(0,2);
        t.assertTrue(ShipBuildConfiguration.load(legacy.save()).equals(legacy)&&legacy.hullRevision()==1,"Legacy rig silently migrated");
        t.assertTrue(ShipModularBlockHull.localPalette(legacy).equals(oldPalette),"Legacy world coordinates changed");
        t.assertTrue(ShipBuildConfiguration.load(larger.save()).equals(larger)&&ShipBuildConfiguration.fromWire(larger.wire()).equals(larger),"Tall rig lost in serialization");
        t.assertTrue(ShipyardModular.compatibleUpgrade(legacy,tall)&&!ShipyardModular.compatibleUpgrade(tall,legacy),"Unsafe rig migration direction");
        var a=ShipSailPresentationGeometry.panels(tall);var b=ShipSailPresentationGeometry.panels(larger);
        t.assertTrue(a.size()==2&&b.size()==2&&a.get(0).top()<a.get(1).bottom(),"Rig does not have two separated cloth tiers");
        t.assertTrue(b.get(0).halfWidth()>a.get(0).halfWidth()&&b.get(1).top()>a.get(1).top(),"Size did not extend mast and yards");
        for(var c:java.util.List.of(tall,larger)){
            var palette=ShipModularBlockHull.localPalette(c);var panels=ShipSailPresentationGeometry.panels(c);
            for(var panel:panels){
                int yard=(int)Math.round(panel.top()+.08D);
                t.assertTrue(palette.containsKey(new BlockPos(0,yard,0)),"Missing physical supporting yard");
                var centre=ShipSailPresentationGeometry.point(panel,0,.5,.5,0,0,true);
                var edge=ShipSailPresentationGeometry.point(panel,0,0,.5,0,0,false);
                t.assertTrue(centre.z()>edge.z()+.5D,"Cloth has no volume at rest");
            }
        }
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80,batch="sail_shapes")
    public static void geometryAndRealSizePower(GameTestHelper t){
        for(var kind:ShipSectionPlan.ShipClass.values()){
            var config=ShipBuildConfiguration.initial(kind);var panels=ShipSailPresentationGeometry.panels(config);
            t.assertTrue(!panels.isEmpty(),"No cloth geometry for "+kind);
            for(var panel:panels)for(int type=0;type<3;type++)for(int u=0;u<=10;u++)for(int v=0;v<=8;v++){
                var point=ShipSailPresentationGeometry.point(panel,type,u/10D,v/8D,40,1,u>=5);
                t.assertTrue(Double.isFinite(point.x())&&Double.isFinite(point.y())&&Double.isFinite(point.z())&&Math.abs(point.x())<=panel.halfWidth()+1E-7,"Sail escaped supporting envelope");
            }
        }
        var small=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.LARGE);var big=small.withSail(0,3).withSail(1,3);
        t.assertTrue(big.structure().propulsionFactor()>small.structure().propulsionFactor(),"Size did not affect propulsion");
        t.assertTrue(ShipyardModular.compatibleUpgrade(big,small),"Safe sail downsizing refused");
        var panel=ShipSailPresentationGeometry.panels(small).get(0);var a=ShipSailPresentationGeometry.point(panel,0,.7,.3,0,0,true);
        var b=ShipSailPresentationGeometry.point(panel,1,.7,.3,0,0,true);var c=ShipSailPresentationGeometry.point(panel,2,.7,.3,0,0,true);
        t.assertTrue(a.x()!=b.x()&&a.x()!=c.x()&&b.x()!=c.x(),"Sail types identical");t.succeed();
    }
}
