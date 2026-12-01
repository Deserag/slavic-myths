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
    private static Vector3f direction(Vector3f rotation,Vector3f scale,boolean left,boolean first,float ticks,int duration,Vector3f local){
        var pose=new PoseStack();
        if(first)BowDrawClient.drawObjPose(pose,left,0,ticks,BowDrawClient.visualPower(ticks,duration));
        new ItemTransform(rotation,new Vector3f(),scale).apply(left,pose);
        return pose.last().pose().transformDirection(local,new Vector3f()).normalize();
    }
    public static void main(String[] args)throws Exception{
        int count=0;
        var models=Path.of("build/resources/main/assets/slavicmyths/models/item");
        for(String bow:new String[]{"badlands_bow","badlands_great_bow"}){
            int duration=bow.equals("badlands_great_bow")?50:20;
            String[] stages={"","_pull_0","_pull_1","_pull_2"};
            float[] fractions={0,.25F,.65F,1};
            for(int stage=0;stage<stages.length;stage++){
                String suffix=stages[stage];
                var model=JsonParser.parseString(Files.readString(models.resolve(bow+suffix+".json"))).getAsJsonObject();
                var display=(model.has("base")?model.getAsJsonObject("base"):model).getAsJsonObject("display");
                for(boolean left:new boolean[]{false,true})for(boolean first:new boolean[]{false,true}){
                    String key=(first?"firstperson_":"thirdperson_")+(left?"lefthand":"righthand");
                    var d=display.getAsJsonObject(key);
                    var actual=direction(vec(d.getAsJsonArray("rotation")),vec(d.getAsJsonArray("scale")),left,first,duration*fractions[stage],duration,new Vector3f(1,0,0));
                    var expected=new Vector3f(0,0,-1);
                    if(expected.dot(actual)<.99999F)throw new AssertionError(bow+" arrow axis: "+suffix+" "+key+" "+actual+" != "+expected);
                    count++;
                }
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
        System.out.println("Badlands bow native orientation PASS "+count+" cases (32 hand/stage transforms, 25 projectile directions)");
    }
}
