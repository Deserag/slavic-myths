package org.slavicmyths.badlands;

import java.nio.file.*;
import com.google.gson.*;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.block.model.ItemTransform;
import org.slavicmyths.client.BowDrawClient;
import org.slavicmyths.client.WeaponProjectileRenderer;

/** Native transform regression: no client or screenshot is claimed. */
public final class BadlandsBowOrientationOffline {
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static Vector3f direction(Vector3f rotation,Vector3f scale,boolean left,boolean first,Vector3f local){
        var pose=new PoseStack();
        if(first)BowDrawClient.drawPose(pose,left,0,50,50);
        new ItemTransform(rotation,new Vector3f(),scale).apply(left,pose);
        return pose.last().pose().transformDirection(local,new Vector3f()).normalize();
    }
    public static void main(String[] args)throws Exception{
        int count=0;
        var models=Path.of("src/main/resources/assets/slavicmyths/models/item");
        for(String suffix:new String[]{"","_pull_0","_pull_1","_pull_2"}){
            var model=JsonParser.parseString(Files.readString(models.resolve("badlands_great_bow"+suffix+".json"))).getAsJsonObject();
            var display=model.getAsJsonObject("base").getAsJsonObject("display");
            for(boolean left:new boolean[]{false,true})for(boolean first:new boolean[]{false,true}){
                String key=(first?"firstperson_":"thirdperson_")+(left?"lefthand":"righthand");
                var d=display.getAsJsonObject(key);
                var rotation=first?new Vector3f(0,left?90:-90,left?-25:25):new Vector3f(-80,left?-280:260,left?40:-40);
                var expected=direction(rotation,new Vector3f(1,1,1),left,first,new Vector3f(-1,1,0));
                var actual=direction(vec(d.getAsJsonArray("rotation")),vec(d.getAsJsonArray("scale")),left,first,new Vector3f(1,0,0));
                if(expected.dot(actual)<.99999F)throw new AssertionError("Greatbow arrow axis: "+suffix+" "+key+" "+actual+" != "+expected);
                count++;
            }
        }
        for(float yaw:new float[]{0,90,180,-90,35})for(float pitch:new float[]{-60,-20,0,25,60}){
            var pose=new PoseStack();WeaponProjectileRenderer.flightPose(pose,yaw,pitch,false);
            var actual=pose.last().pose().transformDirection(new Vector3f(0,1,0),new Vector3f()).normalize();
            double y=Math.toRadians(yaw),p=Math.toRadians(pitch);
            var expected=new Vector3f((float)(Math.sin(y)*Math.cos(p)),(float)Math.sin(p),(float)(Math.cos(y)*Math.cos(p)));
            if(actual.dot(expected)<.99999F)throw new AssertionError("Projectile arrow axis "+yaw+" "+pitch);
            count++;
        }
        System.out.println("Badlands bow native orientation PASS "+count+" cases (16 hand/stage transforms, 25 projectile directions)");
    }
}
