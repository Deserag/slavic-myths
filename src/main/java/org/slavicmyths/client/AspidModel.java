package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import org.slavicmyths.entity.boss.badlands.Aspid;
import org.slavicmyths.entity.boss.badlands.geometry.AspidCombatPose;
import org.slavicmyths.entity.boss.badlands.geometry.AspidCombatPose.Point;
import org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack;

/** Provisional copper-armored model, evaluated directly from server V2 sockets. */
public final class AspidModel extends EntityModel<Aspid>{
    private static final int N=AspidCombatPose.LINKS;
    private final FolkModelGeometry g=new FolkModelGeometry();
    private final ModelPart root=g.part(256,256);
    private final ModelPart[] body=new ModelPart[N],armor=new ModelPart[N],belly=new ModelPart[N],spines=new ModelPart[16];
    private final ModelPart head,jaw,snout,tail;
    private final ModelPart[] eyes=new ModelPart[2],horns=new ModelPart[2],teeth=new ModelPart[8];
    private final ModelPart[][] bones=new ModelPart[2][8],web=new ModelPart[2][8],rim=new ModelPart[2][8];
    private ModelPart cube(int color){
        var p=g.part(256,256);g.attach(root,p);g.box(p,(color%4)*64,(color/4)*64,-8,-8,-8,16,16,16);return p;
    }
    public AspidModel(){
        root.setPos(0,24,0);
        for(int i=0;i<N;i++){body[i]=cube(i%4==0?1:0);armor[i]=cube(i%4==0?3:2);belly[i]=cube(4);}
        for(int i=0;i<spines.length;i++)spines[i]=cube(3);
        head=cube(2);jaw=cube(4);snout=cube(1);tail=cube(3);
        for(int s=0;s<2;s++){
            eyes[s]=cube(5);horns[s]=cube(3);
            for(int i=0;i<8;i++){bones[s][i]=cube(2);web[s][i]=cube(i%2==0?6:7);rim[s][i]=cube(3);}
        }
        for(int i=0;i<teeth.length;i++)teeth[i]=cube(5);
    }
    private static Point up(Point p,double h){return p.add(new Point(0,h,0));}
    private static void box(ModelPart p,Point a,Point b,double width,double height){
        Point c=a.add(b).mul(.5),d=b.sub(a);double dx=-d.x(),dy=-d.y(),dz=d.z();
        p.setPos((float)(-c.x()*16),(float)(-c.y()*16),(float)(c.z()*16));
        p.yRot=(float)Math.atan2(dx,dz);p.xRot=(float)-Math.atan2(dy,Math.hypot(dx,dz));p.zRot=0;
        p.xScale=(float)width;p.yScale=(float)height;p.zScale=(float)Math.max(.08,d.length());
    }
    @Override public void setupAnim(Aspid e,float walk,float amount,float age,float yaw,float pitch){
        Attack action=e.action();int t=e.age();boolean air=e.airborne();
        var p=AspidCombatPose.line(air,action,t,e.coilDirection());
        for(int i=0;i<N;i++){
            double r=AspidCombatPose.radius((i+.5)/N);
            box(body[i],p[i],p[i+1],2*r,1.66*r);
            box(armor[i],up(p[i],r*.66),up(p[i+1],r*.66),r*1.7,r*.47);
            box(belly[i],up(p[i],-r*.64),up(p[i+1],-r*.64),r*1.45,r*.36);
        }
        for(int i=0;i<spines.length;i++){int j=i*4;double r=AspidCombatPose.radius(j/(double)N);Point a=up(p[j],r*.88);box(spines[i],a,a.add(new Point(0,.35+r*.28,.36)),r*.27,r*.28);}
        Point h=p[0],m=AspidCombatPose.mouth(p,t,action),dir=h.sub(m).unit(),side=dir.cross(new Point(0,1,0)).unit();
        Point middle=h.add(m).mul(.5);
        box(head,h,middle,2.1,1.55);box(snout,middle,m,1.48,.88);
        double gape=action==Attack.BITE?.55:0;
        box(jaw,up(h,-.68),up(m,-.55-gape),1.35,.35);
        for(int k=0;k<2;k++){
            int sign=k==0?-1:1;
            Point eye=up(middle,.23).add(side.mul(sign*.9));box(eyes[k],eye,eye.add(dir.mul(.28)),.19,.24);
            Point horn=up(h,.63).add(side.mul(sign*.65));box(horns[k],horn,horn.add(dir.mul(.85)).add(new Point(0,.7,0)),.23,.25);
            for(int j=0;j<4;j++){Point tooth=up(middle.add(m.sub(middle).mul(j/4.0)),-.34).add(side.mul(sign*.58));box(teeth[k*4+j],tooth,up(tooth,-.26),.12,.12);}
            for(int i=0;i<8;i++){
                double x0=i*.825,x1=(i+1)*.825;
                Point a=AspidCombatPose.wing(p,sign,x0,.2,.3,air,action,t),b=AspidCombatPose.wing(p,sign,x1,.2,.3,air,action,t);
                Point c=AspidCombatPose.wing(p,sign,x0,3.8-x0*.25,.48,air,action,t),d=AspidCombatPose.wing(p,sign,x1,3.8-x1*.25,.48,air,action,t);
                box(bones[k][i],a,b,.26,.23);box(rim[k][i],c,d,.16,.17);
                box(web[k][i],a.add(b).mul(.5),c.add(d).mul(.5),.94,.13);
            }
        }
        box(tail,p[N],AspidCombatPose.tail(p),.53,.47);
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,light,overlay,color);}
}
