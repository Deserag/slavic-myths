package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.nether.ritual.NetherSummonBoss;

/** Generated from owner-approved Nether boss editable .bbmodel sources.
 * Phase, action and walk are client-rendered only; server handles collision and hits.
 * Technical SVG reference interpretation; original raster fidelity remains owner acceptance.
 */
public final class NetherSummonBossModel extends EntityModel<NetherSummonBoss> {
    private final ModelPart root,body,head,leftArm,rightArm,leftLeg,rightLeg,cape;
    private final java.util.List<ModelPart> cloth=new java.util.ArrayList<>(),hairMotion=new java.util.ArrayList<>(),ornaments=new java.util.ArrayList<>();
    private ModelPart leftForearm,rightForearm,leftHand,rightHand,leftShin,rightShin;
    private final boolean morova;
    private final java.util.List<ModelPart> hem=new java.util.ArrayList<>(),ribbons=new java.util.ArrayList<>();
    public float opacity=1;
    boolean renderingCopy;
    public NetherSummonBossModel(boolean morova) {
        this.morova=morova;
        var geometry=new FolkModelGeometry();
        root=geometry.part(128,256);
        if(morova) {
        ModelPart part_body=geometry.part(128,256);part_body.setPos(0F,-3.296F,0F);geometry.attach(root,part_body);
        geometry.box(part_body,0,0,-4.2F,-5.459F,-3.5F,8.4F,10.918F,7F);
        geometry.box(part_body,0,192,-4.4F,-4.549F,-3.9F,8.8F,6.369F,7.8F);
        geometry.box(part_body,0,0,-3.4F,-4.549F,-4.15F,6.8F,7.278F,0.3F);
        geometry.box(part_body,0,0,-3.4F,1.82F,-3.6F,6.8F,4.549F,7.2F);
        geometry.box(part_body,0,96,-3.7F,3.639F,-4.35F,7.4F,0.91F,0.6F);
        geometry.box(part_body,0,96,-1.1F,-3.185F,-4.7F,2.2F,2.275F,0.7F);
        ModelPart part_head=geometry.part(128,256);part_head.setPos(0F,-4.549F,0F);geometry.attach(part_body,part_head);
        geometry.box(part_head,0,64,-3.7F,-7.279F,-3.5F,7.4F,6.369F,7F);
        geometry.box(part_head,0,96,-2.7F,-4.368F,-3.78F,1.3F,0.728F,0.32F);
        geometry.box(part_head,0,96,1.4F,-4.368F,-3.78F,1.3F,0.728F,0.32F);
        geometry.box(part_head,0,32,-1.3F,-2.457F,-3.76F,2.6F,0.364F,0.3F);
        ModelPart part_left_arm=geometry.part(128,256);part_left_arm.setPos(6F,-2.73F,0F);geometry.attach(part_body,part_left_arm);
        leftForearm=geometry.part(128,256);leftForearm.setPos(0F,9.099F,0F);geometry.attach(part_left_arm,leftForearm);
        leftHand=geometry.part(128,256);leftHand.setPos(0F,5.1F,0F);geometry.attach(leftForearm,leftHand);
        geometry.box(part_left_arm,0,64,-1.6F,-0.91F,-2.5F,3.2F,9.75F,5F);
        geometry.box(part_left_arm,0,0,-2.1F,0.91F,-3.1F,4.2F,8.05F,6.2F);
        geometry.box(leftForearm,0,0,-2.6F,0.0000F,-3.3F,5.2F,5.459F,6.6F);
        ModelPart detail_1=geometry.part(128,256);geometry.attach(part_left_arm,detail_1);cloth.add(detail_1);
        geometry.box(detail_1,0,96,-0.9F,2.73F,-3.8F,0.8F,6.15F,0.6F);
        geometry.box(leftHand,0,64,-1.1F,0.6390F,-2.1F,2.2F,3.64F,4.2F);
        geometry.box(leftHand,0,128,-1.3F,3.0050F,-2.1F,0.45F,3.731F,0.5F);
        geometry.box(leftHand,0,128,-0.6F,3.0050F,-2.1F,0.45F,3.731F,0.5F);
        geometry.box(leftHand,0,128,0.1F,3.0050F,-2.1F,0.45F,3.731F,0.5F);
        ModelPart part_right_arm=geometry.part(128,256);part_right_arm.setPos(-6F,-2.73F,0F);geometry.attach(part_body,part_right_arm);
        rightForearm=geometry.part(128,256);rightForearm.setPos(0F,9.099F,0F);geometry.attach(part_right_arm,rightForearm);
        rightHand=geometry.part(128,256);rightHand.setPos(0F,5.1F,0F);geometry.attach(rightForearm,rightHand);
        geometry.box(part_right_arm,0,64,-1.6F,-0.91F,-2.5F,3.2F,9.75F,5F);
        geometry.box(part_right_arm,0,0,-2.1F,0.91F,-3.1F,4.2F,8.05F,6.2F);
        geometry.box(rightForearm,0,0,-2.6F,0.0000F,-3.3F,5.2F,5.459F,6.6F);
        ModelPart detail_2=geometry.part(128,256);geometry.attach(part_right_arm,detail_2);cloth.add(detail_2);
        geometry.box(detail_2,0,96,-0.9F,2.73F,-3.8F,0.8F,6.15F,0.6F);
        geometry.box(rightHand,0,64,-1.1F,0.6390F,-2.1F,2.2F,3.64F,4.2F);
        geometry.box(rightHand,0,128,-1.3F,3.0050F,-2.1F,0.45F,3.731F,0.5F);
        geometry.box(rightHand,0,128,-0.6F,3.0050F,-2.1F,0.45F,3.731F,0.5F);
        geometry.box(rightHand,0,128,0.1F,3.0050F,-2.1F,0.45F,3.731F,0.5F);
        ModelPart part_left_leg=geometry.part(128,256);part_left_leg.setPos(2F,7.622F,0F);geometry.attach(root,part_left_leg);
        ModelPart part_right_leg=geometry.part(128,256);part_right_leg.setPos(-2F,7.622F,0F);geometry.attach(root,part_right_leg);
        ModelPart part_hair=geometry.part(128,256);part_hair.setPos(0F,-5.46F,0F);geometry.attach(part_head,part_hair);
        ModelPart detail_3=geometry.part(128,256);geometry.attach(part_hair,detail_3);hairMotion.add(detail_3);
        geometry.box(detail_3,0,32,-4.2F,-2.729F,-4F,8.4F,2.729F,8F);
        ModelPart detail_4=geometry.part(128,256);geometry.attach(part_hair,detail_4);hairMotion.add(detail_4);
        geometry.box(detail_4,0,32,-4.3F,-1.547F,-4.2F,1.6F,7.007F,1F);
        ModelPart detail_5=geometry.part(128,256);geometry.attach(part_hair,detail_5);hairMotion.add(detail_5);
        geometry.box(detail_5,0,32,2.7F,-1.547F,-4.2F,1.6F,7.007F,1F);
        ModelPart detail_6=geometry.part(128,256);geometry.attach(part_hair,detail_6);hairMotion.add(detail_6);
        geometry.box(detail_6,0,32,-4.3F,-0.728F,3.2F,8.6F,20.745F,0.9F);
        ModelPart detail_7=geometry.part(128,256);geometry.attach(part_hair,detail_7);hairMotion.add(detail_7);
        geometry.box(detail_7,0,32,-5.3F,2.73F,-1.7F,1.8F,16.378F,5.7F);
        ModelPart detail_8=geometry.part(128,256);geometry.attach(part_hair,detail_8);hairMotion.add(detail_8);
        geometry.box(detail_8,0,32,3.5F,2.73F,-1.7F,1.8F,20.017F,5.7F);
        ModelPart detail_9=geometry.part(128,256);geometry.attach(part_hair,detail_9);ornaments.add(detail_9);
        geometry.box(detail_9,0,128,-4.5F,-3.275F,-3.6F,9F,1.092F,7.2F);
        ModelPart detail_10=geometry.part(128,256);geometry.attach(part_hair,detail_10);ornaments.add(detail_10);
        geometry.box(detail_10,0,128,-3.85F,-6.005F,-2F,0.9F,3.185F,0.9F);
        ModelPart detail_11=geometry.part(128,256);geometry.attach(part_hair,detail_11);ornaments.add(detail_11);
        geometry.box(detail_11,0,128,-2.15F,-5.004F,-2F,0.9F,2.184F,0.9F);
        ModelPart detail_12=geometry.part(128,256);geometry.attach(part_hair,detail_12);ornaments.add(detail_12);
        geometry.box(detail_12,0,128,-0.45F,-6.005F,-2F,0.9F,3.185F,0.9F);
        ModelPart detail_13=geometry.part(128,256);geometry.attach(part_hair,detail_13);ornaments.add(detail_13);
        geometry.box(detail_13,0,128,1.25F,-5.004F,-2F,0.9F,2.184F,0.9F);
        ModelPart detail_14=geometry.part(128,256);geometry.attach(part_hair,detail_14);ornaments.add(detail_14);
        geometry.box(detail_14,0,128,2.95F,-6.005F,-2F,0.9F,3.185F,0.9F);
        ModelPart part_dress=geometry.part(128,256);part_dress.setPos(0F,2.163F,0F);geometry.attach(root,part_dress);
        geometry.box(part_dress,0,0,-5.5F,-0.91F,-4.2F,11F,18.198F,8.4F);
        geometry.box(part_dress,0,192,-6.8F,6.369F,-5.2F,13.6F,12.738F,10.4F);
        ModelPart fold1=geometry.part(128,256);fold1.setPos(-7.5F,0.91F,-5.5F);geometry.attach(part_dress,fold1);hem.add(fold1);
        geometry.box(fold1,0,0,0F,0F,0F,1.65F,18.197F,11F);
        ModelPart fold2=geometry.part(128,256);fold2.setPos(-5.5F,1.82F,-5.8F);geometry.attach(part_dress,fold2);hem.add(fold2);
        geometry.box(fold2,0,192,0F,0F,0F,1.65F,15.923F,11.3F);
        ModelPart fold3=geometry.part(128,256);fold3.setPos(-3.5F,2.73F,-5.5F);geometry.attach(part_dress,fold3);hem.add(fold3);
        geometry.box(fold3,0,0,0F,0F,0F,1.65F,13.648F,11F);
        ModelPart fold4=geometry.part(128,256);fold4.setPos(-1.5F,0.91F,-5.8F);geometry.attach(part_dress,fold4);hem.add(fold4);
        geometry.box(fold4,0,0,0F,0F,0F,1.65F,18.197F,11.3F);
        ModelPart fold5=geometry.part(128,256);fold5.setPos(0.5F,1.82F,-5.5F);geometry.attach(part_dress,fold5);hem.add(fold5);
        geometry.box(fold5,0,192,0F,0F,0F,1.65F,15.923F,11F);
        ModelPart fold6=geometry.part(128,256);fold6.setPos(2.5F,2.73F,-5.8F);geometry.attach(part_dress,fold6);hem.add(fold6);
        geometry.box(fold6,0,0,0F,0F,0F,1.65F,13.648F,11.3F);
        ModelPart fold7=geometry.part(128,256);fold7.setPos(4.5F,0.91F,-5.5F);geometry.attach(part_dress,fold7);hem.add(fold7);
        geometry.box(fold7,0,0,0F,0F,0F,1.65F,18.197F,11F);
        ModelPart fold8=geometry.part(128,256);fold8.setPos(6.5F,1.82F,-5.8F);geometry.attach(part_dress,fold8);hem.add(fold8);
        geometry.box(fold8,0,192,0F,0F,0F,1.65F,15.923F,11.3F);
        ModelPart detail_15=geometry.part(128,256);geometry.attach(part_dress,detail_15);cloth.add(detail_15);
        geometry.box(detail_15,0,96,-5F,-0.91F,-6F,1F,16.378F,0.8F);
        ModelPart detail_16=geometry.part(128,256);geometry.attach(part_dress,detail_16);cloth.add(detail_16);
        geometry.box(detail_16,0,96,-1F,-0.91F,-6F,1F,16.378F,0.8F);
        ModelPart detail_17=geometry.part(128,256);geometry.attach(part_dress,detail_17);cloth.add(detail_17);
        geometry.box(detail_17,0,96,3F,-0.91F,-6F,1F,16.378F,0.8F);
        ModelPart detail_18=geometry.part(128,256);geometry.attach(part_dress,detail_18);cloth.add(detail_18);
        geometry.box(detail_18,0,160,-5F,14.558F,4.5F,2F,6.369F,0.7F);
        ModelPart detail_19=geometry.part(128,256);geometry.attach(part_dress,detail_19);cloth.add(detail_19);
        geometry.box(detail_19,0,160,3F,14.558F,4.5F,2F,6.369F,0.7F);
        for(int side:new int[]{-1,1}){
            ModelPart ribbon=geometry.part(128,256);geometry.attach(part_body,ribbon);ribbon.setPos(side*4.65F,-3.6F,2.95F);ribbon.zRot=side*.16F;ribbons.add(ribbon);
            geometry.box(ribbon,0,96,-.55F,0,-.24F,1.1F,10.8F,.48F);
            ModelPart ribbonTip=geometry.part(128,256);geometry.attach(ribbon,ribbonTip);ribbonTip.setPos(0,10.55F,.02F);ribbons.add(ribbonTip);
            geometry.box(ribbonTip,0,96,-.45F,0,-.2F,.9F,side<0?8.7F:6.4F,.4F);
            ModelPart crownBranch=geometry.part(128,256);geometry.attach(part_hair,crownBranch);crownBranch.setPos(side*3.65F,-3.65F,-1.85F);crownBranch.zRot=side*.27F;
            geometry.box(crownBranch,0,128,-.42F,-4.5F,-.42F,.84F,4.6F,.84F);
            geometry.box(crownBranch,0,128,side<0?-.98F:.32F,-4.05F,-.36F,.66F,1.5F,.72F);
            ModelPart pendant=geometry.part(128,256);geometry.attach(part_body,pendant);pendant.setPos(side*2.35F,-2.7F,-4.55F);ornaments.add(pendant);
            geometry.box(pendant,0,128,-.42F,0,-.22F,.84F,1.1F,.44F);
            geometry.box(pendant,0,96,-.24F,1.12F,-.18F,.48F,1.35F,.36F);
            ModelPart lock=geometry.part(128,256);geometry.attach(part_hair,lock);lock.setPos(side*4.05F,1.8F,2.5F);hairMotion.add(lock);
            geometry.box(lock,0,32,-.7F,0,-.65F,1.4F,8.1F,1.3F);
        }
        body=part_body;head=part_head;leftArm=part_left_arm;rightArm=part_right_arm;leftLeg=part_left_leg;rightLeg=part_right_leg;cape=part_dress;
        } else {
        ModelPart part_body=geometry.part(128,256);part_body.setPos(0F,-10F,0F);geometry.attach(root,part_body);
        geometry.box(part_body,0,0,-7.6F,-5F,-4.5F,15.2F,16F,9F);
        geometry.box(part_body,0,32,-6.3F,-3F,-5.3F,12.6F,11F,0.8F);
        ModelPart detail_20=geometry.part(128,256);geometry.attach(part_body,detail_20);ornaments.add(detail_20);
        geometry.box(detail_20,0,224,-1.3F,-2F,-5.8F,2.6F,6F,0.6F);
        geometry.box(part_body,0,96,-5F,1F,-5.7F,0.8F,6F,0.43F);
        geometry.box(part_body,0,96,-1F,0.4F,-5.7F,0.8F,6F,0.43F);
        geometry.box(part_body,0,96,3F,-0.2F,-5.7F,0.8F,6F,0.43F);
        geometry.box(part_body,0,32,-7.8F,8F,-5F,15.6F,3F,10F);
        ModelPart detail_21=geometry.part(128,256);geometry.attach(part_body,detail_21);ornaments.add(detail_21);
        geometry.box(detail_21,0,224,-2.1F,7.8F,-5.5F,4.2F,2.7F,0.6F);
        ModelPart detail_22=geometry.part(128,256);geometry.attach(part_body,detail_22);ornaments.add(detail_22);
        geometry.box(detail_22,0,160,-10F,-5F,3.6F,20F,3F,2.9F);
        ModelPart detail_23=geometry.part(128,256);geometry.attach(part_body,detail_23);ornaments.add(detail_23);
        geometry.box(detail_23,0,160,-8.2F,-4F,-6F,16.4F,2F,1.2F);
        ModelPart part_head=geometry.part(128,256);part_head.setPos(0F,-5F,0F);geometry.attach(part_body,part_head);
        geometry.box(part_head,0,32,-4.8F,-5F,-4.5F,9.6F,6F,9F);
        geometry.box(part_head,0,192,-3.6F,-4.5F,-5.1F,7.2F,5.7F,0.6F);
        geometry.box(part_head,0,96,-3.1F,-3F,-5.55F,2F,1F,0.5F);
        geometry.box(part_head,0,96,1.1F,-3F,-5.55F,2F,1F,0.5F);
        geometry.box(part_head,0,64,-2.7F,-0.1F,-5.7F,5.4F,0.9F,0.62F);
        geometry.box(part_head,0,0,-5.1F,-4.2F,-5.1F,10.2F,2.2F,0.8F);
        geometry.box(part_head,0,0,-4.9F,-5.5F,-4.7F,9.8F,1.5F,9.4F);
        geometry.box(part_head,0,224,-4F,-8.5F,-2.4F,0.7F,3F,1.2F);
        geometry.box(part_head,0,224,-2F,-7.6F,-2.4F,0.7F,2.1F,1.2F);
        geometry.box(part_head,0,224,0F,-9.5F,-2.4F,0.7F,4F,1.2F);
        geometry.box(part_head,0,224,2F,-8.3F,-2.4F,0.7F,2.8F,1.2F);
        geometry.box(part_head,0,224,4F,-9.1F,-2.4F,0.7F,3.6F,1.2F);
        ModelPart part_left_arm=geometry.part(128,256);part_left_arm.setPos(8F,0F,0F);geometry.attach(part_body,part_left_arm);
        leftForearm=geometry.part(128,256);leftForearm.setPos(0F,9F,0F);geometry.attach(part_left_arm,leftForearm);
        leftHand=geometry.part(128,256);leftHand.setPos(0F,5.1F,0F);geometry.attach(leftForearm,leftHand);
        geometry.box(part_left_arm,0,0,-1.6F,-5F,-5.2F,6.6F,8F,10.4F);
        geometry.box(part_left_arm,0,160,-2.1F,-5.4F,-5.7F,7.6F,3.4F,11.4F);
        geometry.box(part_left_arm,0,32,-0.6F,1F,-4.1F,4.6F,7.8F,8.2F);
        geometry.box(leftForearm,0,32,-.8F,-.45F,-3.85F,5F,5.5F,7.7F);
        geometry.box(leftForearm,0,64,-1F,3.1F,-4.5F,5.4F,1.8F,9F);
        geometry.box(leftHand,0,0,-1.2F,0.0000F,-4.4F,5.8F,5F,8.8F);
        geometry.box(part_left_arm,0,96,-0.1F,3F,-4.8F,1F,4F,0.6F);
        ModelPart part_right_arm=geometry.part(128,256);part_right_arm.setPos(-8F,0F,0F);geometry.attach(part_body,part_right_arm);
        rightForearm=geometry.part(128,256);rightForearm.setPos(0F,9F,0F);geometry.attach(part_right_arm,rightForearm);
        rightHand=geometry.part(128,256);rightHand.setPos(0F,5.1F,0F);geometry.attach(rightForearm,rightHand);
        geometry.box(part_right_arm,0,0,-5F,-5F,-5.2F,6.6F,8F,10.4F);
        geometry.box(part_right_arm,0,160,-5.5F,-5.4F,-5.7F,7.6F,3.4F,11.4F);
        geometry.box(part_right_arm,0,32,-4F,1F,-4.1F,4.6F,7.8F,8.2F);
        geometry.box(rightForearm,0,32,-4.2F,-.45F,-3.85F,5F,5.5F,7.7F);
        geometry.box(rightForearm,0,64,-4.4F,3.1F,-4.5F,5.4F,1.8F,9F);
        geometry.box(rightHand,0,0,-4.6F,0.0000F,-4.4F,5.8F,5F,8.8F);
        geometry.box(part_right_arm,0,96,-3.5F,3F,-4.8F,1F,4F,0.6F);
        ModelPart part_left_leg=geometry.part(128,256);part_left_leg.setPos(4F,5F,0F);geometry.attach(root,part_left_leg);
        geometry.box(part_left_leg,0,32,-2.8F,-5F,-3.8F,5F,17F,7.6F);
        geometry.box(part_left_leg,0,0,-3.3F,-1F,-4.4F,6F,13F,8.8F);
        geometry.box(part_left_leg,0,64,-3.3F,4F,-5F,6F,4F,9F);
        leftShin=geometry.part(128,256);leftShin.setPos(0F,12F,0F);geometry.attach(part_left_leg,leftShin);
        geometry.box(leftShin,0,0,-3.5F,0F,-5.5F,6.4F,7F,9.8F);
        ModelPart part_right_leg=geometry.part(128,256);part_right_leg.setPos(-4F,5F,0F);geometry.attach(root,part_right_leg);
        geometry.box(part_right_leg,0,32,-2.2F,-5F,-3.8F,5F,17F,7.6F);
        geometry.box(part_right_leg,0,0,-2.7F,-1F,-4.4F,6F,13F,8.8F);
        geometry.box(part_right_leg,0,64,-2.7F,4F,-5F,6F,4F,9F);
        rightShin=geometry.part(128,256);rightShin.setPos(0F,12F,0F);geometry.attach(part_right_leg,rightShin);
        geometry.box(rightShin,0,0,-2.9F,0F,-5.5F,6.4F,7F,9.8F);
        ModelPart part_cape=geometry.part(128,256);part_cape.setPos(0F,-2F,5F);geometry.attach(part_body,part_cape);
        ModelPart detail_24=geometry.part(128,256);geometry.attach(part_cape,detail_24);cloth.add(detail_24);
        geometry.box(detail_24,0,128,-8.7F,-2F,0.5F,17.4F,4F,1.5F);
        ModelPart detail_25=geometry.part(128,256);geometry.attach(part_cape,detail_25);cloth.add(detail_25);
        detail_25.setPos(-9.7F,3F,1.300F);geometry.box(detail_25,0,128,0F,0F,0F,2.65F,31F,1.4F);
        ModelPart detail_26=geometry.part(128,256);geometry.attach(part_cape,detail_26);cloth.add(detail_26);
        detail_26.setPos(-7F,4F,1.335F);geometry.box(detail_26,0,128,0F,0F,0F,2.65F,27F,2F);
        ModelPart detail_27=geometry.part(128,256);geometry.attach(part_cape,detail_27);cloth.add(detail_27);
        detail_27.setPos(-4.3F,5F,1.370F);geometry.box(detail_27,0,128,0F,0F,0F,2.65F,23F,1.4F);
        ModelPart detail_28=geometry.part(128,256);geometry.attach(part_cape,detail_28);cloth.add(detail_28);
        detail_28.setPos(-1.6F,3F,1.300F);geometry.box(detail_28,0,128,0F,0F,0F,2.65F,30F,2F);
        ModelPart detail_29=geometry.part(128,256);geometry.attach(part_cape,detail_29);cloth.add(detail_29);
        detail_29.setPos(1.1F,4F,1.335F);geometry.box(detail_29,0,128,0F,0F,0F,2.65F,26F,1.4F);
        ModelPart detail_30=geometry.part(128,256);geometry.attach(part_cape,detail_30);cloth.add(detail_30);
        detail_30.setPos(3.8F,5F,1.370F);geometry.box(detail_30,0,128,0F,0F,0F,2.65F,22F,2F);
        ModelPart detail_31=geometry.part(128,256);geometry.attach(part_cape,detail_31);cloth.add(detail_31);
        detail_31.setPos(6.5F,3F,1.300F);geometry.box(detail_31,0,128,0F,0F,0F,2.65F,29F,1.4F);
        ModelPart detail_32=geometry.part(128,256);geometry.attach(part_cape,detail_32);cloth.add(detail_32);
        detail_32.setPos(9.2F,4F,1.335F);geometry.box(detail_32,0,128,0F,0F,0F,2.65F,25F,2F);
        ModelPart detail_33=geometry.part(128,256);geometry.attach(part_cape,detail_33);cloth.add(detail_33);
        geometry.box(detail_33,0,96,-8.5F,29F,2.8F,1.7F,5F,0.4F);
        ModelPart detail_34=geometry.part(128,256);geometry.attach(part_cape,detail_34);cloth.add(detail_34);
        geometry.box(detail_34,0,96,-1.5F,26F,2.8F,1.7F,5F,0.4F);
        ModelPart detail_35=geometry.part(128,256);geometry.attach(part_cape,detail_35);cloth.add(detail_35);
        geometry.box(detail_35,0,96,5.5F,23F,2.8F,1.7F,5F,0.4F);
        ModelPart furTufts=geometry.part(128,256);geometry.attach(part_body,furTufts);
        for(int i=0;i<7;i++)geometry.box(furTufts,0,160,-10F+i*2.8F,-5.7F+(i%2)*.8F,-6.2F,2.9F,4.1F,3.2F);
        ModelPart chains=geometry.part(128,256);geometry.attach(part_body,chains);ornaments.add(chains);
        for(int i=0;i<8;i++)geometry.box(chains,0,224,-6.3F+i*1.7F,9.5F+(i%2)*.5F,-5.55F,.65F,2.2F,.6F);
        for(int side:new int[]{-1,1}){
            for(int i=0;i<3;i++){
                ModelPart ridge=geometry.part(128,256);geometry.attach(part_body,ridge);ridge.setPos(side*(6.1F+i*.32F),-3.1F+i*1.6F,-5.7F+i*.12F);ridge.zRot=side*.19F;
                geometry.box(ridge,0,160,-.8F,-.7F,-.5F,1.6F,1.4F,1F);
            }
            ModelPart arm=side>0?leftForearm:rightForearm;
            geometry.box(arm,0,96,side>0?.4F:-2.1F,1.2F,-4.08F,1.7F,1.2F,.38F);
        }
        body=part_body;head=part_head;leftArm=part_left_arm;rightArm=part_right_arm;leftLeg=part_left_leg;rightLeg=part_right_leg;cape=part_cape;
        }
        // These parts are built directly, not baked from PartPose; retain authored pivots.
        root.getAllParts().forEach(part -> part.setInitialPose(part.storePose()));
    }
    @Override public void setupAnim(NetherSummonBoss e,float walk,float walkAmount,float age,float yaw,float pitch){
        // Prevent previous attack, stagger or transition transforms leaking into idle.
        root.getAllParts().forEach(ModelPart::resetPose);
        head.xRot=pitch*((float)Math.PI/180F);head.yRot=yaw*((float)Math.PI/180F);
        float stride=Mth.clamp(walkAmount,0,1);
        leftLeg.xRot=Mth.cos(walk*.6662F)*1.1F*stride;rightLeg.xRot=Mth.cos(walk*.6662F+(float)Math.PI)*1.1F*stride;
        rightArm.xRot=Mth.cos(walk*.6662F)*.65F*stride;leftArm.xRot=Mth.cos(walk*.6662F+(float)Math.PI)*.65F*stride;
        float breathe=Mth.sin(age*.095F);
        body.xRot=morova?.02F*breathe:.012F*breathe;
        cape.xRot=morova?.04F*Mth.sin(age*.15F):.08F+.06F*Mth.sin(age*.13F);
        if(e.action()!=0){
            float chant=.1F*Mth.sin(age*.4F);
            leftArm.xRot=morova?-1.7F+chant:-1.25F+chant;
            rightArm.xRot=morova?-1.7F-chant:-2.2F-chant;
            head.xRot-=morova?.22F:.12F;
        }
        for(int i=0;i<cloth.size();i++){var part=cloth.get(i);part.xRot=(morova?.05F:.035F)*Mth.sin(age*.09F+i*.8F);part.zRot=.025F*Mth.sin(age*.08F+i);}
        for(int i=0;i<ribbons.size();i++){var part=ribbons.get(i);part.xRot+=.045F*Mth.sin(age*.12F-i*.7F)+.07F*stride;part.zRot+=.035F*Mth.sin(age*.1F+i*.9F);}
        for(int i=0;i<hem.size();i++){var part=hem.get(i);part.xRot=.022F*Mth.sin(age*.11F+i*.72F)+.032F*stride;part.zRot=.009F*Mth.sin(age*.1F+i);}
        for(int i=0;i<hairMotion.size();i++){var part=hairMotion.get(i);part.xRot=.018F*Mth.sin(age*.06F+i);part.zRot=.012F*Mth.sin(age*.07F+i);}
        for(int i=0;i<ornaments.size();i++)ornaments.get(i).zRot=morova?0:.012F*Mth.sin(age*.09F+i);
        leftArm.zRot=0;rightArm.zRot=0;
        leftForearm.xRot=rightForearm.xRot=e.action()!=0?-.3F:0;
        leftHand.xRot=rightHand.xRot=morova?.06F*Mth.sin(age*.13F):0;
        if(leftShin!=null){leftShin.xRot=Math.max(0,-leftLeg.xRot)*.35F;rightShin.xRot=Math.max(0,-rightLeg.xRot)*.35F;}
        if(e.action()!=0){
            float progress=Mth.clamp((e.actionFrame()+Mth.clamp(age-e.tickCount,0F,1F))/(e.action()==8?36F:30F),0,1);progress=progress*progress*(3-2*progress);
            switch(e.action()){
                case 1 -> {leftArm.xRot=-1.25F*progress;rightArm.xRot=-1.25F*progress;head.xRot-=.35F*progress;}
                case 2 -> {rightArm.xRot=-2.6F*progress;leftArm.xRot=-.55F*progress;body.yRot=.35F*progress;}
                case 4,11 -> {leftArm.xRot=-1.8F*progress;rightArm.xRot=-1.8F*progress;leftArm.zRot=-.55F*progress;rightArm.zRot=.55F*progress;}
                case 3 -> {leftArm.xRot=-.4F;leftArm.zRot=-1.4F*progress;rightArm.xRot=-1.1F;}
                case 5,6,10 -> {leftArm.xRot=-2.6F*progress;rightArm.xRot=-2.6F*progress;}
                case 8 -> {rightArm.xRot=-2.8F*progress;leftArm.xRot=-1.3F*progress;body.xRot=.18F*progress;}
                case 9 -> {body.xRot=.35F;leftArm.xRot=.6F;rightArm.xRot=-.8F;}
                case 7,12 -> {leftArm.zRot=-1.3F;rightArm.zRot=1.3F;}
                default -> {leftArm.xRot=-1.6F*progress;rightArm.xRot=-1.6F*progress;}
            }
        }
        int contact=e.action()==8?36:30;
        float frame=e.actionFrame()+Mth.clamp(age-e.tickCount,0F,1F);
        if(e.action()!=0&&frame>contact-5F){
            float strike=Mth.clamp((frame-(contact-5F))/5F,0F,1F);strike=strike*strike*(3-2*strike);
            if(e.action()==2||e.action()==8){
                rightForearm.xRot=Mth.lerp(strike,rightForearm.xRot,.25F);
                rightArm.xRot=Mth.lerp(strike,rightArm.xRot,.85F);
                leftArm.xRot=Mth.lerp(strike,leftArm.xRot,-.3F);body.xRot=Mth.lerp(strike,body.xRot,.25F);
            }else if(e.action()==1||e.action()==3){
                rightArm.xRot=Mth.lerp(strike,rightArm.xRot,-.9F);leftArm.xRot=Mth.lerp(strike,leftArm.xRot,-.9F);leftArm.zRot=Mth.lerp(strike,leftArm.zRot,-.8F);
            }
        }
        if(e.action()!=0&&frame>=contact){
            float recovery=1-Mth.clamp((frame-contact)/12F,0,1);recovery=recovery*recovery*(3-2*recovery);
            leftArm.xRot*=recovery;rightArm.xRot*=recovery;leftArm.zRot*=recovery;rightArm.zRot*=recovery;leftForearm.xRot*=recovery;rightForearm.xRot*=recovery;body.yRot*=recovery;body.xRot*=recovery;
            if(e.action()==2||e.action()==8){rightForearm.xRot=.25F*recovery;rightArm.xRot=.85F*recovery;leftArm.xRot=-.3F*recovery;body.xRot=.25F*recovery;}
            else if(e.action()==1||e.action()==3){rightArm.xRot=-.9F*recovery;leftArm.xRot=-.9F*recovery;leftArm.zRot=-.8F*recovery;}
        }
        if(e.transitionTicks()>0){
            float pulse=Mth.sin((40-e.transitionTicks())*(float)Math.PI/40);
            head.xRot-=.22F*pulse;leftArm.zRot-=.75F*pulse;rightArm.zRot+=.75F*pulse;
            for(var segment:cloth)segment.xRot+=.06F*pulse;
        }
        if(e.hurtTime>0)body.xRot-=.12F;
        if(e.phase()>=3){cape.xRot*=1.35F;body.zRot=.025F*Mth.sin(age*.22F);}else body.zRot=0;
        if(e.deathTime>0){
            float fall=Mth.clamp(e.deathTime/20F,0F,1F);fall=fall*fall*(3-2*fall);
            root.zRot=(morova?.48F:1.28F)*fall;root.y+=(morova?3F:9F)*fall;
            leftArm.xRot*=1-fall;rightArm.xRot*=1-fall;leftArm.zRot*=1-fall;rightArm.zRot*=1-fall;
            leftForearm.xRot*=1-fall;rightForearm.xRot*=1-fall;head.xRot+=.26F*fall;cape.xRot+=.19F*fall;
        }
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer buffer,int light,int overlay,int color){
        root.render(pose,buffer,light,overlay,((int)(((color>>>24)&255)*opacity)<<24)|(color&0xffffff));
    }
}
