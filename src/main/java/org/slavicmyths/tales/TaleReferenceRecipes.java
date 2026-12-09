package org.slavicmyths.tales;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.znakharstvo.ZnakharRecipes;

/** Serialize the installed custom recipe list, never a second hand-maintained table. */
final class TaleReferenceRecipes {
    static void addZnakhar(CompoundTag recipes){
        for(var r:ZnakharRecipes.all()){
            if(!ZnakharRecipes.valid(r))continue;
            var n=new JsonObject();n.addProperty("type","slavicmyths:znakhar_table");
            n.addProperty("station","tales.recipe.station."+switch(ZnakharRecipes.station(r)){case "Пресс"->"press";case "Котёл"->"pot";case "Чан"->"vat";default->"table";});
            var result=new JsonObject();result.addProperty("id",BuiltInRegistries.ITEM.getKey(r.result().getItem()).toString());result.addProperty("count",r.count());n.add("result",result);
            var input=new JsonArray();for(var p:r.input())input.add(part(p,false));n.add("ingredients",input);
            var catalysts=new JsonArray();for(var p:r.catalysts())catalysts.add(part(p,true));if(!catalysts.isEmpty())n.add("catalysts",catalysts);
            recipes.putString("slavicmyths:tale_znakhar/"+r.id(),n.toString());
        }
    }
    private static JsonObject part(ZnakharRecipes.Part p,boolean catalyst){var n=new JsonObject();n.addProperty("id",p.id());n.addProperty("count",p.count());if(catalyst)n.addProperty("mode",p.mode().name());return n;}
    private TaleReferenceRecipes(){}
}
