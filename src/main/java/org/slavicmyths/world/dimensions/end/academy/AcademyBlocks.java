package org.slavicmyths.world.dimensions.end.academy;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

/** Decorative, non-reward academic fixtures. No boss behavior or special loot. */
public final class AcademyBlocks {
    public static final DeferredHolder<Block,Block> CORE=decor("academy_arcane_core",5);
    public static final DeferredHolder<Block,Block> TIP_UP=decor("academy_crystal_tip",4);
    public static final DeferredHolder<Block,Block> TIP_DOWN=decor("academy_crystal_tip_down",4);
    public static final DeferredHolder<Block,Block> ORRERY=decor("academy_orrery",0);
    public static final DeferredHolder<Block,Block> BOOKS=decor("academy_book_stack",0);
    public static final DeferredHolder<Block,Block> DIAGRAM=decor("academy_arcane_diagram",0);
    public static final DeferredHolder<Block,Block> LAMP=decor("academy_caged_lamp",7);
    public static final DeferredHolder<Block,Block> BANNER=decor("academy_banner",0);
    public static final DeferredHolder<Block,Block> RUNE=add("academy_rune_tile",false,0);
    public static final DeferredHolder<Block,RotatedPillarBlock> LIBRARY_SHELF=shelf();
    public static final DeferredHolder<Block,Block> LIBRARY_CASE=add("academy_library_display",false,0);
    public static final DeferredHolder<Block,Block> LIBRARY_ATLAS=add("academy_library_atlas",false,0);
    public static final DeferredHolder<Block,AcademyMechanismBlock> ENERGY_CORE=mechanism("academy_energy_core",AcademyMechanismBlock.Role.SOURCE);
    public static final DeferredHolder<Block,AcademyMechanismBlock> CONDUIT=mechanism("academy_conduit",AcademyMechanismBlock.Role.CONDUIT);
    public static final DeferredHolder<Block,AcademyMechanismBlock> ENERGY_CELL=mechanism("academy_energy_cell",AcademyMechanismBlock.Role.CELL);
    public static final DeferredHolder<Block,AcademyMechanismBlock> ACTIVATOR=mechanism("academy_activator",AcademyMechanismBlock.Role.ACTIVATOR);
    public static final DeferredHolder<Block,AcademyMechanismBlock> SEAL=mechanism("academy_seal",AcademyMechanismBlock.Role.SEAL);
    public static final DeferredHolder<Block,AcademyMechanismBlock> ANCHOR=mechanism("academy_anchor",AcademyMechanismBlock.Role.ANCHOR);
    public static final DeferredHolder<Block,AcademyMechanismBlock> PORTAL=mechanism("academy_portal_frame",AcademyMechanismBlock.Role.PORTAL);
    public static final DeferredHolder<Block,AcademyMechanismBlock> ELEMENT_ALTAR=mechanism("academy_element_altar",AcademyMechanismBlock.Role.DEVICE);
    public static final DeferredHolder<Block,AcademyMechanismBlock> RUNE_DESK=mechanism("academy_rune_desk",AcademyMechanismBlock.Role.DEVICE);
    public static final DeferredHolder<Block,AcademyMechanismBlock> CULTIVATOR=mechanism("academy_cultivator",AcademyMechanismBlock.Role.DEVICE);
    public static final DeferredHolder<Block,AcademyMechanismBlock> REACTOR=mechanism("academy_reactor",AcademyMechanismBlock.Role.DEVICE);
    public static final DeferredHolder<Block,AcademyMechanismBlock> CONTAINMENT=mechanism("academy_containment",AcademyMechanismBlock.Role.DEVICE);
    public static final DeferredHolder<Block,AcademyMechanismBlock> ABSORBER=mechanism("academy_absorber",AcademyMechanismBlock.Role.ABSORBER);
    private static DeferredHolder<Block,AcademyMechanismBlock> mechanism(String id,AcademyMechanismBlock.Role role){
        var b=ModBlocks.BLOCKS.register(id,()->new AcademyMechanismBlock(role,BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE).strength(3).noOcclusion().lightLevel(AcademyMechanismBlock::light)));
        ModItems.ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));return b;
    }
    private static DeferredHolder<Block,RotatedPillarBlock> shelf(){
        var b=ModBlocks.BLOCKS.register("academy_library_shelf",()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF).noOcclusion()));
        ModItems.ITEMS.register("academy_library_shelf",()->new BlockItem(b.get(),new Item.Properties()));return b;
    }
    private static DeferredHolder<Block,Block> decor(String id,int light){return add(id,true,light);}
    private static DeferredHolder<Block,Block> add(String id,boolean decorative,int light){
        var b=ModBlocks.BLOCKS.register(id,()->{
            var p=BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE).strength(2).lightLevel(s->light);
            if(decorative)p.noOcclusion().noCollission();
            else if(id.startsWith("academy_library_"))p.noOcclusion();
            return new Block(p);
        });
        ModItems.ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));return b;
    }
    public static void init(){}
    private AcademyBlocks(){}
}
