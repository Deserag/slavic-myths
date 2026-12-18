package org.slavicmyths.verify;

import java.util.List;
import java.util.HashSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.*;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.travel.KotomkaItem;

final class KotomkaRecipeQa {
    private static boolean full(ItemStack stack) {
        var items=NonNullList.withSize(27,ItemStack.EMPTY);
        stack.getOrDefault(ItemState.KOTOMKA_CONTENTS.get(),ItemContainerContents.EMPTY).copyInto(items);
        for(int i=0;i<27;i++)if(!items.get(i).is(Items.COBBLESTONE)||items.get(i).getCount()!=i+1)return false;
        return true;
    }

    static boolean craftAndDye(ServerLevel level) {
        var input=CraftingInput.of(3,3,List.of(
                new ItemStack(Items.STRING),new ItemStack(Items.WHITE_WOOL),new ItemStack(Items.STRING),
                new ItemStack(Items.LEATHER),new ItemStack(Items.GREEN_WOOL),new ItemStack(Items.LEATHER),
                new ItemStack(Items.LEATHER),new ItemStack(Items.BLUE_WOOL),new ItemStack(Items.LEATHER)));
        var recipe=level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,level);
        if(recipe.isEmpty()||!recipe.get().id().equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","kotomka")))return false;
        var bag=recipe.get().value().assemble(input,level.registryAccess());
        if(!bag.is(ModItems.KOTOMKA.get())||bag.getCount()!=1||bag.getMaxStackSize()!=1
                ||KotomkaItem.color(bag)!=(DyeColor.RED.getTextureDiffuseColor()&0xffffff))return false;
        var items=NonNullList.withSize(27,ItemStack.EMPTY);
        for(int i=0;i<27;i++)items.set(i,new ItemStack(Items.COBBLESTONE,i+1));
        bag.set(ItemState.KOTOMKA_CONTENTS.get(),ItemContainerContents.fromItems(items));
        var name=Component.literal("QA travel");
        bag.set(DataComponents.CUSTOM_NAME,name);
        var colors=new HashSet<Integer>();
        for(DyeColor dye:DyeColor.values()){
            var old=bag;
            int oldColor=KotomkaItem.color(old);
            var dyeInput=CraftingInput.of(2,1,List.of(bag,new ItemStack(DyeItem.byColor(dye))));
            var dyeRecipe=level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,dyeInput,level);
            if(dyeRecipe.isEmpty()||!dyeRecipe.get().id().equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","kotomka_dye")))return false;
            bag=dyeRecipe.get().value().assemble(dyeInput,level.registryAccess());
            int expected=dye.getTextureDiffuseColor()&0xffffff;
            if(bag==old||!bag.is(ModItems.KOTOMKA.get())||KotomkaItem.color(bag)!=expected
                    ||!colors.add(expected)||!full(bag)||!full(old)||KotomkaItem.color(old)!=oldColor
                    ||!name.equals(bag.get(DataComponents.CUSTOM_NAME)))return false;
            var saved=ItemStack.parseOptional(level.registryAccess(),(CompoundTag)bag.save(level.registryAccess()));
            if(!full(saved)||KotomkaItem.color(saved)!=expected||!name.equals(saved.get(DataComponents.CUSTOM_NAME)))return false;
        }
        var invalid=CraftingInput.of(3,1,List.of(bag,new ItemStack(Items.BLUE_DYE),new ItemStack(Items.STONE)));
        var duplicate=CraftingInput.of(3,1,List.of(bag,bag.copy(),new ItemStack(Items.BLUE_DYE)));
        return colors.size()==16&&level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,invalid,level).isEmpty()
                &&level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,duplicate,level).isEmpty();
    }
}
