package org.slavicmyths.client;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;

/** Bake the real registered model geometry and export exact faces/UVs without starting Minecraft. */
public final class CaveFolkloreModelChecks {
    private static int checks;
    private static Object field(Object owner,String name)throws Exception{var f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);}
    private static void check(boolean value,String name){checks++;if(!value)throw new AssertionError(name);}
    @SuppressWarnings("unchecked")
    private static int export(ModelPart part,PoseStack pose,JsonArray faces)throws Exception{
        int count=0;pose.pushPose();part.translateAndRotate(pose);
        for(var cube:(List<?>)field(part,"cubes")){
            count++;
            for(var face:(Object[])field(cube,"polygons")){
                var polygon=new JsonArray();
                for(var vertex:(Object[])field(face,"vertices")){
                    var p=pose.last().pose().transformPosition(new Vector3f((Vector3f)field(vertex,"pos")).div(16)).mul(16);
                    float u=(float)field(vertex,"u"),v=(float)field(vertex,"v");
                    check(Float.isFinite(p.x)&&Float.isFinite(p.y)&&Float.isFinite(p.z),"Finite vertex");
                    check(u>=0&&u<=1&&v>=0&&v<=1,"UV inside 256px atlas");
                    var row=new JsonArray();for(float value:new float[]{p.x,p.y,p.z,u,v})row.add(value);polygon.add(row);
                }
                faces.add(polygon);
            }
        }
        for(var child:((Map<String,ModelPart>)field(part,"children")).values())count+=export(child,pose,faces);
        pose.popPose();return count;
    }
    public static void main(String[] args)throws Exception{
        var all=new JsonObject();String[] kinds={"shubin","zlyden","skarbnik"};
        for(int i=0;i<3;i++){
            var root=CaveFolkloreClient.mesh(i);var body=root.getChild("body");
            check(root.hasChild("left_leg")&&root.hasChild("right_leg")&&body.hasChild("head"),"Complete native skeleton");
            if(i==0)check(body.hasChild("humped_pack")&&body.getChild("right_arm").hasChild("pickaxe"),"Shubin silhouette");
            if(i==1)check(body.hasChild("rag_left")&&body.getChild("head").hasChild("cap_knot"),"Zlyden silhouette");
            if(i==2)check(body.hasChild("ore_core")&&body.hasChild("plate_left")&&body.hasChild("lantern_case"),"Skarbnik silhouette");
            var faces=new JsonArray();int cubes=export(root,new PoseStack(),faces);check(cubes>=25,"Detailed species geometry");all.add(kinds[i],faces);
            if(i==2){body.getChild("plate_left").yRot=-.9F;body.getChild("plate_right").yRot=.9F;var exposed=new JsonArray();export(root,new PoseStack(),exposed);check(!exposed.equals(faces),"Visible exposure pose differs");all.add("skarbnik_exposed",exposed);}
            System.out.println(kinds[i]+": "+cubes+" original cuboids, "+faces.size()+" native UV faces");
        }
        check(!all.get("shubin").equals(all.get("zlyden"))&&!all.get("zlyden").equals(all.get("skarbnik")),"Three distinct meshes");
        Path out=Path.of("qa/output/cave-folklore/native-models.json");Files.createDirectories(out.getParent());Files.writeString(out,new GsonBuilder().create().toJson(all));
        System.out.println("PASS cave folklore native models: "+checks+" vertex/UV/structure checks; no game launch");
    }
}
