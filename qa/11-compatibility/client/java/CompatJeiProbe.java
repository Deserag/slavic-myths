package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public final class CompatJeiProbe implements IModPlugin {
    public ResourceLocation getPluginUid(){return ResourceLocation.fromNamespaceAndPath("slavicmyths","qa_compat_probe");}
    @Override public void onRuntimeAvailable(IJeiRuntime runtime){
        String root=System.getProperty("slavicmyths.compatqa");if(root==null)return;
        try{
            var manager=runtime.getRecipeManager();var counts=new TreeMap<String,Long>();
            manager.createRecipeCategoryLookup().get().forEach(category->{
                var type=category.getRecipeType();
                if(type.getUid().getNamespace().equals("slavicmyths"))counts.put(type.getUid().getPath(),manager.createRecipeLookup(type).get().count());
            });
            boolean pass=counts.getOrDefault("rune_crafting",0L)>0&&counts.getOrDefault("kitchen",0L)>0;
            Files.writeString(Path.of(root,"jei-receipt.txt"),(pass?"PASS ":"FAIL ")+counts);
        }catch(Exception error){try{Files.writeString(Path.of(root,"jei-receipt.txt"),"FAIL "+error);}catch(Exception ignored){}}
    }
}
