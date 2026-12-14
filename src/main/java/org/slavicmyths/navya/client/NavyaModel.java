package org.slavicmyths.navya.client;

import org.slavicmyths.entity.boss.nether.navya.NavyaMob;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import org.slavicmyths.navya.*;
public final class NavyaModel extends HierarchicalModel<NavyaMob> {
    public final NavyaMesh.Rig rig;
    private final GuardianSinglePass guardianDraw;
    private boolean guardianSecond;
    public NavyaModel(NavyaContent.Kind kind){rig=NavyaMesh.create(kind);guardianDraw=kind==NavyaContent.Kind.GUARDIAN?new GuardianSinglePass(rig):null;}
    @Override public ModelPart root(){return rig.root();}
    @Override public void setupAnim(NavyaMob mob,float walk,float amount,float age,float yaw,float pitch){
        guardianSecond=mob.secondPhase();
        float partial=age-mob.tickCount;
        NavyaPose.pose(rig,mob.kind,mob.action(),mob.actionTime(partial),age,walk,amount,yaw,pitch,mob.hurtTime,mob.deathTime);
    }
    @Override public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer out,int light,int overlay,int color){
        if(guardianDraw==null)super.renderToBuffer(pose,out,light,overlay,color);
        else guardianDraw.render(pose,out,light,overlay,color,guardianSecond);
    }
}
