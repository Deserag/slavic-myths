package org.slavicmyths.hellqa;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.armorer.ArmorerInput;
import org.slavicmyths.armorer.ArmorerRecipe;
import org.slavicmyths.kitchen.KitchenInput;
import org.slavicmyths.kitchen.KitchenRecipe;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class EconomyQA {
    private static JsonObject manifest(){
        try{return JsonParser.parseString(Files.readString(Path.of(System.getProperty("economy.manifest")))).getAsJsonObject();}
        catch(Exception e){throw new AssertionError("Native resource manifest absent",e);}
    }
    private static List<ResourceLocation> ids(JsonObject data,String key){
        List<ResourceLocation> out=new ArrayList<>();
        for(var value:data.getAsJsonArray(key))out.add(ResourceLocation.parse(value.getAsString()));
        if(out.isEmpty())throw new AssertionError("Empty native coverage "+key);
        return out;
    }
    @GameTest(template="empty")
    public static void allUnconditionalRecipeIdsLoad(GameTestHelper t){
        var expected=ids(manifest(),"recipe_ids");
        var manager=t.getLevel().getRecipeManager();
        List<String> absent=new ArrayList<>();
        for(var id:expected)if(manager.byKey(id).isEmpty())absent.add(id.toString());
        System.out.println("ECO_NATIVE_RECIPES expected="+expected.size()+" missing="+absent);
        t.assertTrue(absent.isEmpty(),"Recipes missing from live manager: "+absent);
        t.succeed();
    }
    @GameTest(template="empty")
    public static void allConcreteItemReferencesExist(GameTestHelper t){
        var expected=ids(manifest(),"item_ids");
        List<String> absent=new ArrayList<>();
        for(var id:expected)if(!BuiltInRegistries.ITEM.containsKey(id))absent.add(id.toString());
        System.out.println("ECO_NATIVE_ITEMS expected="+expected.size()+" missing="+absent);
        t.assertTrue(absent.isEmpty(),"Unknown item references: "+absent);
        t.succeed();
    }
    @GameTest(template="empty")
    public static void itemIngredientTagsResolve(GameTestHelper t){
        var expected=ids(manifest(),"tag_ids");
        var registry=t.getLevel().registryAccess().registryOrThrow(Registries.ITEM);
        List<String> absent=new ArrayList<>(),empty=new ArrayList<>();
        for(var id:expected){
            var tag=registry.getTag(TagKey.create(Registries.ITEM,id));
            if(tag.isEmpty())absent.add(id.toString());
            else if(tag.get().size()==0)empty.add(id.toString());
        }
        System.out.println("ECO_NATIVE_TAGS expected="+expected.size()+" absent="+absent+" empty="+empty);
        t.assertTrue(absent.isEmpty()&&empty.isEmpty(),"Missing or empty ingredient tags: "+absent+" / "+empty);
        t.succeed();
    }
    @GameTest(template="empty")
    public static void kitchenCountedOverlapAndInsufficientInputs(GameTestHelper t){
        var r=new KitchenRecipe("ROLLING",List.of(
            new KitchenRecipe.Part(Ingredient.of(Items.APPLE,Items.CARROT),2),
            new KitchenRecipe.Part(Ingredient.of(Items.APPLE),2)),
            Ingredient.of(Items.STICK),20,new ItemStack(Items.BREAD,2),0,List.of());
        var valid=new KitchenInput(List.of(new ItemStack(Items.APPLE,2),new ItemStack(Items.CARROT,2),ItemStack.EMPTY,ItemStack.EMPTY));
        var used=r.allocation(valid);
        t.assertTrue(used!=null&&used[0]==2&&used[1]==2,"Overlapping ingredient allocation loses or duplicates items");
        t.assertTrue(r.matches(valid,t.getLevel()),"Valid kitchen recipe rejected");
        var shortInput=new KitchenInput(List.of(new ItemStack(Items.APPLE,1),new ItemStack(Items.CARROT,3),ItemStack.EMPTY,ItemStack.EMPTY));
        t.assertTrue(!r.matches(shortInput,t.getLevel()),"Missing mandatory apples accepted");
        var unrelated=new KitchenInput(List.of(new ItemStack(Items.APPLE,2),new ItemStack(Items.CARROT,2),new ItemStack(Items.DIAMOND),ItemStack.EMPTY));
        t.assertTrue(!r.matches(unrelated,t.getLevel()),"Unrelated stack accepted");
        var out=r.assemble(valid,t.getLevel().registryAccess());
        t.assertTrue(out.is(Items.BREAD)&&out.getCount()==2,"Wrong output");
        out.setCount(1);
        t.assertTrue(r.assemble(valid,t.getLevel().registryAccess()).getCount()==2,"Output aliases recipe state");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void armorerGridRejectsMissingAndExtraIngredients(GameTestHelper t){
        var r=new ArmorerRecipe(2,2,false,List.of(Ingredient.of(Items.IRON_INGOT),Ingredient.of(Items.GOLD_INGOT),Ingredient.EMPTY,Ingredient.of(Items.STICK)),new ItemStack(Items.SHEARS));
        var grid=new ArrayList<ItemStack>();
        for(int i=0;i<16;i++)grid.add(ItemStack.EMPTY);
        grid.set(5,new ItemStack(Items.IRON_INGOT));grid.set(6,new ItemStack(Items.GOLD_INGOT));grid.set(10,new ItemStack(Items.STICK));
        var in=new ArmorerInput(4,4,grid);
        t.assertTrue(r.matches(in,t.getLevel()),"Valid offset 4x4 recipe rejected");
        t.assertTrue(r.assemble(in,t.getLevel().registryAccess()).is(Items.SHEARS),"Wrong assembled result");
        grid.set(0,new ItemStack(Items.DIAMOND));
        t.assertTrue(!r.matches(new ArmorerInput(4,4,grid),t.getLevel()),"Extra unrelated slot accepted");
        grid.set(0,ItemStack.EMPTY);grid.set(10,ItemStack.EMPTY);
        t.assertTrue(!r.matches(new ArmorerInput(4,4,grid),t.getLevel()),"Missing ingredient accepted");
        t.succeed();
    }
}
