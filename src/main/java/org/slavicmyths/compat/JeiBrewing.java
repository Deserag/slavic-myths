package org.slavicmyths.compat;

import java.util.*;
import mezz.jei.api.*;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.brewing.*;
import org.slavicmyths.registry.ModItems;

/** Uses loaded vat recipes and the production beverage/quality functions. Client-only JEI entry. */
@JeiPlugin public final class JeiBrewing implements IModPlugin {
    private static final RecipeType<VatRecipe> VAT=new RecipeType<>(Brewing.id("vat"),VatRecipe.class);
    private static final RecipeType<Process> PROCESS=new RecipeType<>(Brewing.id("brew_process"),Process.class);
    private static final RecipeType<Guide> GUIDE=new RecipeType<>(Brewing.id("brew_technology"),Guide.class);
    public record Guide(VatRecipe preparation,String beverage,String quality,boolean fermented){}
    public record Process(List<ItemStack> input,List<ItemStack> output,String equipment,String instruction){}
    public ResourceLocation getPluginUid(){return Brewing.id("brewing_guide");}
    @Override public void registerItemSubtypes(ISubtypeRegistration r){
        // Shared intermediate item IDs must not cause all their variants to appear
        // as the same recipe when the player opens one particular wort/must stack.
        var bases=new LinkedHashSet<String>();
        for(var d:DrinkCatalog.ALL)if(d.fermented())bases.add(d.base());
        for(String base:bases)r.registerSubtypeInterpreter(Brewing.item(base),new ISubtypeInterpreter<ItemStack>(){
            @Override public Object getSubtypeData(ItemStack stack,UidContext context){
                String v=DrinkCatalog.batchBeverage(stack);return v==null?"":v;
            }
            @Override public String getLegacyStringSubtypeInfo(ItemStack stack,UidContext context){
                return (String)getSubtypeData(stack,context);
            }
        });
    }
    public void registerCategories(IRecipeCategoryRegistration r){var h=r.getJeiHelpers().getGuiHelper();r.addRecipeCategories(new Vat(h),new Steps(h),new Technology(h));}
    public void registerRecipeCatalysts(IRecipeCatalystRegistration r){r.addRecipeCatalyst(new ItemStack(Brewing.item("fermentation_vat")),VAT);r.addRecipeCatalyst(new ItemStack(Brewing.item("fermentation_vat")),GUIDE);r.addRecipeCatalyst(new ItemStack(Brewing.item("small_keg")),GUIDE);for(String s:List.of("fermentation_vat","fruit_press","small_keg"))r.addRecipeCatalyst(new ItemStack(Brewing.item(s)),PROCESS);r.addRecipeCatalyst(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Brewing.id("wooden_barrel"))),PROCESS);}
    public void registerRecipes(IRecipeRegistration r){
        var world=Minecraft.getInstance().level;
        if(world!=null){
            var vat=world.getRecipeManager().getAllRecipesFor(VatRecipe.TYPE.get()).stream().map(h->h.value()).toList();
            r.addRecipes(VAT,vat);
            var guides=new ArrayList<Guide>();
            for(var recipe:vat){
                String beverage=DrinkCatalog.batchBeverage(recipe.result());
                if(beverage!=null){
                    for(String q:List.of("young","ready","aged"))guides.add(new Guide(recipe,beverage,q,true));
                }else{
                    var d=DrinkCatalog.get(BeverageItem.beverage(recipe.result()));
                    if(d!=null&&!d.fermented())guides.add(new Guide(recipe,d.id(),"ready",false));
                }
            }
            r.addRecipes(GUIDE,guides);
            for(var guide:guides){
                if(!guide.quality().equals("ready"))continue;
                var recipe=guide.preparation();
                var lines=new ArrayList<Component>();
                lines.add(Component.literal("1. Подготовка сырья"));
                for(var part:recipe.parts()){
                    var names=Arrays.stream(part.ingredient().getItems()).map(s->s.getHoverName().getString()).distinct().toList();
                    lines.add(Component.literal("• "+part.count()+" × "+String.join(" / ",names)));
                    for(var raw:part.ingredient().getItems()){
                        String id=Brewing.key(raw);
                        if(id.equals("apple_juice_bottle")||id.equals("berry_mash"))lines.add(Component.literal(id.equals("apple_juice_bottle")?"Пресс: загрузите 4 яблока и кружку из акации, трижды нажмите ПКМ пустой рукой, затем заберите сок и жмых.":"Пресс: загрузите 4 одинаковые ягоды, трижды нажмите ПКМ пустой рукой, заберите мезгу и жмых."));
                        else if(id.startsWith("znakhar_"))lines.add(Component.literal("Знахарский состав: откройте его собственный рецепт в JEI."));
                        else for(var upstream:vat){
                            if(upstream==recipe||!upstream.result().is(raw.getItem())||DrinkCatalog.batchBeverage(upstream.result())!=null)continue;
                            String ingredients=upstream.parts().stream().map(p->p.count()+" × "+Arrays.stream(p.ingredient().getItems()).map(s->s.getHoverName().getString()).distinct().findFirst().orElse("?")).collect(java.util.stream.Collectors.joining(", "));
                            lines.add(Component.literal("Чан: "+ingredients+" → "+raw.getHoverName().getString()+" ("+upstream.time()/20+" сек.)"));
                        }
                    }
                }
                if(!recipe.catalyst().isEmpty())lines.add(Component.literal("Катализатор: "+Arrays.stream(recipe.catalyst().getItems()).map(s->s.getHoverName().getString()).collect(java.util.stream.Collectors.joining(" / "))+(recipe.retainCatalyst()?" (сохраняется)":" (расходуется)")));
                lines.add(Component.literal("2. Чан: сначала загрузите дополнительные ингредиенты, затем жидкость или пустую тару. Обработка начнётся автоматически, когда состав совпадёт. Время: "+recipe.time()/20+" сек."));
                if(guide.fermented()){
                    lines.add(Component.literal("3. Заберите сусло из выходного слота; освободите чан. Нажмите суслом ПКМ по пустому чану."));
                    lines.add(Component.literal("4. Подождите 2 минуты для готового напитка или 7 минут для выдержанного. С 10 минут начинается порча. Время идёт, пока чанк загружен."));
                    lines.add(Component.literal("5. ПКМ подходящей пустой тарой. Выход: "+DrinkCatalog.servings(guide.beverage())+" порций. Бочонок служит для хранения и розлива, а не для дополнительного повышения качества."));
                }else lines.add(Component.literal("3. Готовые кружки заберите из выходного слота; брожение не требуется."));
                lines.add(Component.literal("Очки опьянения: "+BeverageItem.load(guide.beverage())));
                var result=BeverageItem.filled(guide.beverage(),"ready",BeverageItem.vessel(guide.beverage()),1);
                r.addIngredientInfo(result,VanillaTypes.ITEM_STACK,lines.toArray(Component[]::new));
            }
        }
        var steps=new ArrayList<Process>();
        steps.add(new Process(List.of(new ItemStack(Items.APPLE,4),new ItemStack(Brewing.item("acacia_mug"))),List.of(new ItemStack(Brewing.item("apple_juice_bottle")),new ItemStack(Brewing.item("fruit_pomace"))),"fruit_press","guide.brewing.press"));
        var fruits=new LinkedHashSet<Item>();
        for(ItemStack berry:net.minecraft.world.item.crafting.Ingredient.of(org.slavicmyths.kitchen.KitchenII.tag("berries")).getItems())
            fruits.add(berry.getItem());
        fruits.add(ModItems.HEAT_BERRIES.get());
        fruits.add(ModItems.COAL_PLUM.get());
        fruits.remove(Items.APPLE);
        for(Item fruit:fruits){
            var input=new ItemStack(fruit,4);
            var product=Brewing.pressProduct(input);
            if(product!=Items.AIR)steps.add(new Process(List.of(input),List.of(new ItemStack(product,2),
                new ItemStack(Brewing.item("fruit_pomace"))),"fruit_press","guide.brewing.press"));
        }
        Brewing.BATCHES.forEach((batch,beverage)->{
            String vessel=BeverageItem.vessel(beverage);
            for(String quality:List.of("young","ready","aged")){
                var out=BeverageItem.filled(beverage,quality,vessel,1);out.setCount(8);
                steps.add(new Process(List.of(new ItemStack(Brewing.item(batch)),new ItemStack(Brewing.item(vessel),8)),List.of(out),"fermentation_vat","guide.brewing."+quality));
                if(quality.equals("ready"))steps.add(new Process(List.of(out.copy()),List.of(out.copy()),"small_keg","guide.brewing.keg"));
            }
        });
        r.addRecipes(PROCESS,steps);
        for(var d:DrinkCatalog.ALL){var lines=new ArrayList<Component>();lines.add(Component.literal("Оборудование: бродильный чан. "+(d.fermented()?"Выход "+d.servings()+" порций. Брожение: 0–2 мин. молодое, 2–7 готовое, 7–10 выдержанное, затем порча.":"Без брожения.")));for(String q:d.fermented()?List.of("young","ready","aged"):List.of("ready")){lines.add(Component.translatable("brewing.slavicmyths."+q));lines.addAll(DrinkCatalog.details(d,q));}r.addIngredientInfo(new ItemStack(Brewing.item(d.itemId())),VanillaTypes.ITEM_STACK,lines.toArray(Component[]::new));}
        for(var h:Brewing.ITEMS.values())r.addIngredientInfo(new ItemStack(h.get()),VanillaTypes.ITEM_STACK,Component.translatable("guide.brewing.overview"));
    }
    private static final class Technology implements IRecipeCategory<Guide>{
        private final IDrawable icon;
        Technology(IGuiHelper h){icon=h.createDrawableIngredient(VanillaTypes.ITEM_STACK,new ItemStack(Brewing.item("fermentation_vat")));}
        public RecipeType<Guide> getRecipeType(){return GUIDE;}
        public Component getTitle(){return Component.translatableWithFallback("guide.brewing.technology","Технология пивоварения");}
        public IDrawable getIcon(){return icon;}
        public int getWidth(){return 188;}
        public int getHeight(){return 176;}
        public void setRecipe(IRecipeLayoutBuilder b,Guide g,IFocusGroup f){
            var r=g.preparation();
            for(int i=0;i<r.parts().size();i++){
                var p=r.parts().get(i);
                b.addSlot(RecipeIngredientRole.INPUT,4+i*21,17).addItemStacks(Arrays.stream(p.ingredient().getItems()).map(s->s.copyWithCount(p.count())).toList());
            }
            if(!r.catalyst().isEmpty())b.addSlot(r.retainCatalyst()?RecipeIngredientRole.CATALYST:RecipeIngredientRole.INPUT,89,17).addIngredients(r.catalyst());
            b.addSlot(RecipeIngredientRole.CATALYST,115,17).addItemStack(new ItemStack(Brewing.item("fermentation_vat")));
            if(g.fermented()){
                b.addSlot(RecipeIngredientRole.INPUT,4,43).addItemStack(r.result());
                int count=DrinkCatalog.servings(g.beverage());
                var vessels=new ArrayList<ItemStack>();
                vessels.add(new ItemStack(Brewing.item(BeverageItem.vessel(g.beverage())),count));
                b.addSlot(RecipeIngredientRole.INPUT,57,43).addItemStacks(vessels);
                var output=BeverageItem.filled(g.beverage(),g.quality(),BeverageItem.vessel(g.beverage()),1);
                b.addSlot(RecipeIngredientRole.OUTPUT,165,43).addItemStack(output.copyWithCount(count));
            }else b.addSlot(RecipeIngredientRole.OUTPUT,165,17).addItemStack(r.result());
        }
        private int line(GuiGraphics g,net.minecraft.client.gui.Font font,String value,int y,int color){
            var lines=font.split(Component.literal(value),184);
            for(var text:lines){g.drawString(font,text,2,y,color,false);y+=10;}
            return y;
        }
        public void draw(Guide g,mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,GuiGraphics graphics,double x,double y){
            var font=Minecraft.getInstance().font;int ink=0xff33271f,accent=0xff79542b;
            graphics.fill(0,0,188,176,0xffeee0c4);
            var d=DrinkCatalog.get(g.beverage());String title=d!=null?d.name().getString():BeverageItem.filled(g.beverage(),g.quality(),BeverageItem.vessel(g.beverage()),1).getHoverName().getString();
            graphics.drawString(font,font.plainSubstrByWidth(title,184),2,3,ink,false);
            graphics.drawString(font,"1. Сырьё → чан",2,35,accent,false);
            int next=65;
            if(g.fermented()){
                graphics.drawString(font,"2. Сусло + тара → напиток",2,61,accent,false);
                next=line(graphics,font,"Сырьё, жидкость последней. "+g.preparation().time()/20+" сек. Заберите сусло, освободите чан, ПКМ суслом.",74,ink);
                String timing=switch(g.quality()){case "young"->"Молодой: до 2 мин.";case "aged"->"Выдержанный: 7–10 мин.";default->"Готовый: 2–7 мин.";};
                next=line(graphics,font,timing+" Брожение в загруженном чане. После 10 мин. порча.",next,ink);
                next=line(graphics,font,"3. ПКМ пустой тарой. Выход: "+DrinkCatalog.servings(g.beverage())+" порц. Бочонок — хранение.",next,ink);
            }else next=line(graphics,font,"Приготовление: "+g.preparation().time()/20+" сек. Заберите готовый напиток из выходного слота. Брожение не требуется.",47,ink);
            next=line(graphics,font,"Эффекты / опьянение: "+BeverageItem.load(g.beverage())+" оч.",next+2,accent);
            if(d!=null)for(var detail:DrinkCatalog.details(d,g.quality())){
                if(next>=166)break;
                for(var text:font.split(detail,184)){if(next>=166)break;graphics.drawString(font,text,2,next,ink,false);next+=10;}
            }
        }
    }
    private static final class Vat implements IRecipeCategory<VatRecipe>{
        final IDrawable icon;Vat(IGuiHelper h){icon=h.createDrawableIngredient(VanillaTypes.ITEM_STACK,new ItemStack(Brewing.item("fermentation_vat")));}
        public RecipeType<VatRecipe> getRecipeType(){return VAT;}public Component getTitle(){return Component.translatable("block.slavicmyths.fermentation_vat");}public IDrawable getIcon(){return icon;}public int getWidth(){return 180;}public int getHeight(){return 100;}
        public void setRecipe(IRecipeLayoutBuilder b,VatRecipe r,IFocusGroup f){for(int i=0;i<r.parts().size();i++){var part=r.parts().get(i);b.addSlot(RecipeIngredientRole.INPUT,i*20,4).addItemStacks(Arrays.stream(part.ingredient().getItems()).map(s->s.copyWithCount(part.count())).toList());}if(!r.catalyst().isEmpty())b.addSlot(r.retainCatalyst()?RecipeIngredientRole.CATALYST:RecipeIngredientRole.INPUT,90,4).addIngredients(r.catalyst());b.addSlot(RecipeIngredientRole.OUTPUT,156,4).addItemStack(r.result());for(int i=0;i<r.remainders().size();i++)b.addSlot(RecipeIngredientRole.OUTPUT,130+i*22,27).addItemStack(r.remainders().get(i));}
        public void draw(VatRecipe r,mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,GuiGraphics g,double x,double y){var font=Minecraft.getInstance().font;g.drawString(font,Component.translatable("guide.brewing.time",r.time()/20),0,50,0xff333333,false);g.drawWordWrap(font,Component.translatable("guide.brewing.vat"),0,64,178,0xff333333);}
    }
    private static final class Steps implements IRecipeCategory<Process>{
        final IDrawable icon;Steps(IGuiHelper h){icon=h.createDrawableIngredient(VanillaTypes.ITEM_STACK,new ItemStack(Brewing.item("fruit_press")));}
        public RecipeType<Process> getRecipeType(){return PROCESS;}public Component getTitle(){return Component.translatable("guide.brewing.title");}public IDrawable getIcon(){return icon;}public int getWidth(){return 180;}public int getHeight(){return 112;}
        public void setRecipe(IRecipeLayoutBuilder b,Process r,IFocusGroup f){for(int i=0;i<r.input.size();i++)b.addSlot(RecipeIngredientRole.INPUT,i*22,4).addItemStack(r.input.get(i));for(int i=0;i<r.output.size();i++)b.addSlot(RecipeIngredientRole.OUTPUT,130+i*22,4).addItemStack(r.output.get(i));b.addSlot(RecipeIngredientRole.CATALYST,88,4).addItemStack(new ItemStack(Brewing.item(r.equipment)));}
        public void draw(Process r,mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,GuiGraphics g,double x,double y){g.drawWordWrap(Minecraft.getInstance().font,Component.translatable(r.instruction),0,30,178,0xff333333);}
    }
}
