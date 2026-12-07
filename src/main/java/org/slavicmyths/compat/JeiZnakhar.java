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
    private static final RecipeType<ZnakharRecipes.Recipe> PRESS=new RecipeType<>(ResourceLocation.fromNamespaceAndPath("slavicmyths","znakhar_press"),ZnakharRecipes.Recipe.class);
    public ResourceLocation getPluginUid(){return ID;}
    public void registerCategories(IRecipeCategoryRegistration r){r.addRecipeCategories(new Category(r.getJeiHelpers().getGuiHelper(),false),new Category(r.getJeiHelpers().getGuiHelper(),true));}
    public void registerRecipes(IRecipeRegistration r){
        r.addRecipes(TYPE,ZnakharRecipes.all().stream().filter(ZnakharRecipes::valid).filter(x->ZnakharRecipes.station(x).isEmpty()).toList());
        r.addRecipes(PRESS,ZnakharRecipes.all().stream().filter(ZnakharRecipes::valid).filter(x->ZnakharRecipes.station(x).equals("Пресс")).toList());
        // Vat and metal pot use existing JEI categories.
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("healing_extract")),VanillaTypes.ITEM_STACK,Component.literal("Пресс: стеклянная бутылка, ромашка, тысячелистник и алоэ. ПКМ пустой рукой — 8 секунд."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("berry_extract")),VanillaTypes.ITEM_STACK,Component.literal("Пресс: стеклянная бутылка и три любые ягоды. ПКМ пустой рукой — 8 секунд."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_rebirth")),VanillaTypes.ITEM_STACK,Component.literal("Один дар во время естественного визита Жар-птицы, вместе с её обычными дарами."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_death_call")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Девятиглавого Змея."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_nature")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Лешего."));
        r.addIngredientInfo(new ItemStack(ZnakharContent.item("relic_frost")),VanillaTypes.ITEM_STACK,Component.literal("Награда за Ауку."));
    }
    public void registerRecipeCatalysts(IRecipeCatalystRegistration r){r.addRecipeCatalyst(new ItemStack(ZnakharContent.TABLE_ITEM.get()),TYPE);r.addRecipeCatalyst(new ItemStack(org.slavicmyths.brewing.Brewing.item("fruit_press")),PRESS);}
    public void registerGuiHandlers(IGuiHandlerRegistration r){
        r.addGuiContainerHandler(ZnakharScreen.class,new IGuiContainerHandler<ZnakharScreen>(){
            @Override public List<Rect2i> getGuiExtraAreas(ZnakharScreen s){return s.isBookOpen()?List.of(new Rect2i(s.bookX(),s.bookY(),s.bookWidth(),s.bookHeight())):List.of();}
        });
    }
    private static final class Category implements IRecipeCategory<ZnakharRecipes.Recipe>{
        private final IDrawable icon;
        private final boolean press;
        Category(IGuiHelper h,boolean press){this.press=press;icon=h.createDrawableIngredient(VanillaTypes.ITEM_STACK,new ItemStack(press?org.slavicmyths.brewing.Brewing.item("fruit_press"):ZnakharContent.TABLE_ITEM.get()));}
        public RecipeType<ZnakharRecipes.Recipe> getRecipeType(){return press?PRESS:TYPE;}
        public Component getTitle(){return press?Component.literal("Пресс: экстракты"):Component.translatableWithFallback("block.slavicmyths.znakhar_table","Знахарский стол");}
        public IDrawable getIcon(){return icon;}
        public int getWidth(){return 164;}
        public int getHeight(){return 105;}
        public void setRecipe(IRecipeLayoutBuilder b,ZnakharRecipes.Recipe r,IFocusGroup f){
            for(int i=0;i<r.catalysts().size();i++){
                var p=r.catalysts().get(i);b.addSlot(p.mode()==ZnakharRecipes.CatalystMode.KEEP?RecipeIngredientRole.CATALYST:RecipeIngredientRole.INPUT,7,17+i*18).addItemStack(p.stack());
            }
            if(press&&r.id().equals("berry_extract")){
                var berries=Ingredient.of(org.slavicmyths.kitchen.KitchenII.tag("berries"));
                for(int i=0;i<3;i++)b.addSlot(RecipeIngredientRole.INPUT,48+i*18,24).addIngredients(berries);
                b.addSlot(RecipeIngredientRole.INPUT,48,42).addItemStack(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            }else for(int i=0;i<r.input().size();i++)b.addSlot(RecipeIngredientRole.INPUT,48+i%3*18,24+i/3*18).addItemStack(r.input().get(i).stack());
            b.addSlot(RecipeIngredientRole.OUTPUT,133,42).addItemStack(r.result());
        }
        public void draw(ZnakharRecipes.Recipe r,IRecipeSlotsView slots,GuiGraphics g,double mx,double my){
            var font=Minecraft.getInstance().font;
            g.drawString(font,"Кат.",5,5,0xff333333,false);g.drawString(font,"Сырьё",49,5,0xff333333,false);g.drawString(font,"→",110,46,0xff333333,false);
            if(press)g.drawString(font,"Отжим: 8 сек.",30,90,0xff333333,false);
            else if(r.id().equals("doll_bound"))g.drawString(font,"Нужна игла с образцом",30,90,0xff333333,false);
            else if(r.catalysts().stream().anyMatch(p->p.mode()==ZnakharRecipes.CatalystMode.DAMAGE))g.drawString(font,"Тратится прочность",30,90,0xff333333,false);
        }
    }
}
