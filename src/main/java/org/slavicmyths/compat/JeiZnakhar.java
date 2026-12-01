package org.slavicmyths.compat;

import java.util.*;
import mezz.jei.api.*;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.slavicmyths.znakharstvo.*;
import org.slavicmyths.znakharstvo.client.ZnakharScreen;

@JeiPlugin public final class JeiZnakhar implements IModPlugin {
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","znakharstvo");
    private static final RecipeType<ZnakharRecipes.Recipe> TYPE=new RecipeType<>(ID,ZnakharRecipes.Recipe.class);
    public ResourceLocation getPluginUid(){return ID;}
    public void registerCategories(IRecipeCategoryRegistration r){r.addRecipeCategories(new Category(r.getJeiHelpers().getGuiHelper()));}
    public void registerRecipes(IRecipeRegistration r){
        r.addRecipes(TYPE,ZnakharRecipes.all().stream().filter(ZnakharRecipes::valid).filter(x->ZnakharRecipes.station(x).isEmpty()).toList());
        // Other stations have their own JEI recipes; press is a manual process and gets an explicit guide.
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("healing_extract")),VanillaTypes.ITEM_STACK,Component.literal("Пресс: стеклянная бутылка, ромашка, тысячелистник и алоэ. ПКМ пустой рукой — 8 секунд."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("berry_extract")),VanillaTypes.ITEM_STACK,Component.literal("Пресс: стеклянная бутылка и три любые ягоды. ПКМ пустой рукой — 8 секунд."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_rebirth")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Жар-птицу."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_death_call")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Девятиглавого Змея."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_nature")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Лешего."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_frost")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Ауку."));
    }
    public void registerRecipeCatalysts(IRecipeCatalystRegistration r){r.addRecipeCatalyst(new ItemStack(ZnakharContent.TABLE_ITEM.get()),TYPE);}
    public void registerGuiHandlers(IGuiHandlerRegistration r){
        r.addGuiContainerHandler(ZnakharScreen.class,new IGuiContainerHandler<ZnakharScreen>(){
            @Override public List<Rect2i> getGuiExtraAreas(ZnakharScreen s){return s.isBookOpen()?List.of(new Rect2i(s.bookX(),s.bookY(),s.bookWidth(),s.bookHeight())):List.of();}
        });
    }
    private static final class Category implements IRecipeCategory<ZnakharRecipes.Recipe>{
        private final IDrawable icon;
        Category(IGuiHelper h){icon=h.createDrawableIngredient(VanillaTypes.ITEM_STACK,new ItemStack(ZnakharContent.TABLE_ITEM.get()));}
        public RecipeType<ZnakharRecipes.Recipe> getRecipeType(){return TYPE;}
        public Component getTitle(){return Component.translatableWithFallback("block.slavicmyths.znakhar_table","Знахарский стол");}
        public IDrawable getIcon(){return icon;}
        public int getWidth(){return 164;}
        public int getHeight(){return 105;}
        public void setRecipe(IRecipeLayoutBuilder b,ZnakharRecipes.Recipe r,IFocusGroup f){
            for(int i=0;i<r.catalysts().size();i++){
                var p=r.catalysts().get(i);b.addSlot(p.mode()==ZnakharRecipes.CatalystMode.KEEP?RecipeIngredientRole.CATALYST:RecipeIngredientRole.INPUT,7,17+i*18).addItemStack(p.stack());
            }
            for(int i=0;i<r.input().size();i++)b.addSlot(RecipeIngredientRole.INPUT,48+i%3*18,24+i/3*18).addItemStack(r.input().get(i).stack());
            b.addSlot(RecipeIngredientRole.OUTPUT,133,42).addItemStack(r.result());
        }
        public void draw(ZnakharRecipes.Recipe r,IRecipeSlotsView slots,GuiGraphics g,double mx,double my){
            var font=Minecraft.getInstance().font;
            g.drawString(font,"Кат.",5,5,0xff333333,false);g.drawString(font,"Сырьё",49,5,0xff333333,false);g.drawString(font,"→",110,46,0xff333333,false);
            if(r.id().equals("doll_bound"))g.drawString(font,"Нужна игла с образцом",30,90,0xff333333,false);
            else if(r.catalysts().stream().anyMatch(p->p.mode()==ZnakharRecipes.CatalystMode.DAMAGE))g.drawString(font,"Тратится прочность",30,90,0xff333333,false);
        }
    }
}
