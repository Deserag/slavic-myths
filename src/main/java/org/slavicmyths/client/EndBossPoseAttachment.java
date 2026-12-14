package org.slavicmyths.client;

import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** HumanoidModel stores the limbs as siblings of the torso. Apply custom torso motion to their pivots as well. */
final class EndBossPoseAttachment {
    private EndBossPoseAttachment(){}
    static Matrix4f torso(ModelPart body){
        return new Matrix4f().rotateZ(body.zRot).rotateY(body.yRot).rotateX(body.xRot);
    }
    static void attach(Matrix4f torso,ModelPart limb,float x,float y,float z){
        var pos=torso.transformPosition(new Vector3f(x,y,z));
        limb.setPos(pos.x,pos.y,pos.z);
        var m=new Matrix4f(torso).rotateZ(limb.zRot).rotateY(limb.yRot).rotateX(limb.xRot);
        double sy=Math.clamp(-m.m02(),-1.0,1.0);
        limb.yRot=(float)Math.asin(sy);
        if(Math.abs(sy)<.99999){
            limb.xRot=(float)Math.atan2(m.m12(),m.m22());
            limb.zRot=(float)Math.atan2(m.m01(),m.m00());
        }else{
            limb.xRot=(float)Math.atan2(-m.m21(),m.m11());
            limb.zRot=0;
        }
    }
}
