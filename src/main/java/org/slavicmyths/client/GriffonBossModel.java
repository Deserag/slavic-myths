package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
import org.slavicmyths.entity.boss.badlands.geometry.GriffonBossPose;
import static org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules.*;

/** Python Mesh.bird cuboids, mapped X,Y,Z -> X,-Z,Y; 7 model units per prototype block.
 * Three nested axes preserve Python's Rz*Ry*Rx composition. Renderer scales to 1.14 game blocks per reference block. */
public final class GriffonBossModel extends EntityModel<GriffonBoss>{
    private static final float U=7;
    private final FolkModelGeometry g=new FolkModelGeometry();
    private final ModelPart root=part(null,0,24,0);
    private record Joint(ModelPart first,ModelPart middle,ModelPart last){
        void angles(double x,double y,double z){first.yRot=(float)Math.toRadians(-z);middle.zRot=(float)Math.toRadians(y);last.xRot=(float)Math.toRadians(x);}
    }
    private ModelPart part(ModelPart parent,float x,float y,float z){var p=g.part(256,256);p.setPos(x,y,z);if(parent!=null)g.attach(parent,p);return p;}
    private Joint joint(ModelPart parent,double x,double y,double z,double rx,double ry,double rz){
        var a=part(parent,(float)x*U,(float)-z*U,(float)y*U);var b=part(a,0,0,0);var c=part(b,0,0,0);var q=new Joint(a,b,c);q.angles(rx,ry,rz);return q;
    }
    private void box(ModelPart p,int col,double x,double y,double z,double w,double d,double h,double rx,double ry,double rz){
        var q=joint(p,x,y,z,rx,ry,rz).last();
        g.box(q,(col%4)*64,(col/4)*64,(float)(-w*U/2),(float)(-h*U/2),(float)(-d*U/2),(float)(w*U),(float)(h*U),(float)(d*U));
    }
    private void b(ModelPart p,int c,double x,double y,double z,double w,double d,double h){box(p,c,x,y,z,w,d,h,0,0,0);}
    private final Joint base,neck,head,jaw,tail;
    private final Joint[] wing=new Joint[2],tip=new Joint[2],leg=new Joint[2],damaged=new Joint[2];
    private final double[] damagedLength=new double[2];
    public GriffonBossModel(){
        base=joint(root,0,0,0,0,0,0);ModelPart body=joint(base.last(),0,0,2,0,0,0).last();
        b(body,0,0,0,0,1.65,2.45,1.48);b(body,1,0,-.55,.18,1.78,1.55,1.32);b(body,2,0,.30,.68,1.48,1.9,.45);b(body,10,0,.82,-.18,1.25,1.1,1.2);b(body,0,0,-.68,-.54,1.36,1.2,.52);
        for(int s:new int[]{-1,1}){
            for(int i=0;i<4;i++)box(body,i%2==0?2:1,s*(.55-.035*i),-.91+.16*i,.39-.28*i,.53,.58,.35,-10,0,s*7);
            for(int i=0;i<4;i++)box(body,i%2==0?1:0,s*(.72-.04*i),-.15+i*.32,.24-.08*i,.32,.68,.45,-14,0,0);
        }
        neck=joint(body,0,-.98,.37,0,0,0);ModelPart n=neck.last();
        box(n,3,0,-.10,.59,.59,.65,1.23,-12,0,0);box(n,4,0,-.22,1.05,.58,.58,.46,-12,0,0);
        for(int i=0;i<14;i++){double a=i*Math.PI*2/14;var f=joint(n,.52*Math.cos(a),.51*Math.sin(a),.13,0,0,Math.toDegrees(a)-90);box(f.last(),i%3==0?5:4,0,.06,.02,.31,.45,i%2==0?.61:.77,30,0,0);}
        head=joint(n,0,-.33,1.23,0,0,0);ModelPart h=head.last();
        b(h,4,0,-.04,.24,.85,.90,.72);b(h,5,0,-.05,.55,.65,.72,.24);b(h,3,0,-.31,.10,.72,.49,.40);b(h,6,0,-.66,.14,.48,.62,.34);b(h,6,0,-.91,-.06,.40,.27,.39);b(h,9,0,-.96,-.26,.31,.18,.17);
        jaw=joint(h,0,-.31,-.10,0,0,0);b(jaw.last(),10,0,-.30,-.04,.38,.60,.14);
        for(int s:new int[]{-1,1}){
            int k=s<0?0:1;
            b(h,9,s*.390,-.25,.25,.045,.31,.23);b(h,8,s*.417,-.26,.25,.033,.20,.16);b(h,7,s*.439,-.29,.25,.025,.095,.105);box(h,5,s*.35,-.28,.40,.18,.39,.13,0,s*8,0);
            wing[k]=joint(body,s*.75,-.30,.46,0,0,0);ModelPart w=wing[k].last();
            b(w,1,s*1.12,.02,0,2.35,1.12,.38);b(w,2,s*1.05,-.38,.15,2.15,.42,.25);
            for(int i=0;i<7;i++){double x=.20+i*.31,len=1.42+.12*i;box(w,i%2==0?9:10,s*x,.64+len*.30,-.10,.37,len,.21,0,0,s*(6+i*2));box(w,i%2==0?2:1,s*x,.20,.22,.40,.85,.23,0,0,s*5);}
            tip[k]=joint(w,s*2.18,.13,-.04,0,0,0);ModelPart e=tip[k].last();
            b(e,1,s*1.05,.02,0,2.15,.86,.27);
            for(int i=0;i<9;i++){
                double x=.15+i*.34,len=2.03+.16*i,a=s*(-7-i*4);
                if(s==1&&(i==6||i==8)){int slot=i==6?0:1;damagedLength[slot]=len;damaged[slot]=joint(e,s*x,.32+len*.33,-.03,0,0,a);b(damaged[slot].last(),i%3==0?10:9,0,0,0,.35,len,.19);}
                else box(e,i%3==0?10:9,s*x,.32+len*.33,-.03,.35,len,.19,0,0,a);
                if(i<7)box(e,i%2==0?1:2,s*x,.15,.13,.36,.88,.17,0,0,a);
            }
            leg[k]=joint(body,s*.49,.02,-.64,0,0,0);ModelPart l=leg[k].last();
            b(l,1,0,0,-.26,.56,.64,.65);b(l,11,0,0,-.70,.26,.26,.60);b(l,11,0,-.14,-1.05,.37,.48,.20);
            for(int i=-1;i<=1;i++){box(l,11,i*.15,-.38,-1.06,.14,.43,.14,0,0,i*11);b(l,6,i*.16,-.63,-1.11,.14,.20,.17);}
            b(l,11,0,.25,-1.06,.17,.28,.15);b(l,6,0,.40,-1.10,.14,.19,.16);
        }
        tail=joint(body,0,.98,-.19,-14,0,0);
        for(int i=0;i<7;i++){int k=i-3;box(tail.last(),i%2==0?9:10,k*.20,.72,0,.27,1.65-Math.abs(k)*.13,.19,0,0,k*-8);}
    }
    @Override public void setupAnim(GriffonBoss e,float walk,float amount,float age,float yaw,float pitch){
        double t=e.actionAge()+Math.max(0,Math.min(1,age-e.tickCount));
        var p=GriffonBossPose.sample(e.action(),e.phase(),t,e.airborne(),Math.sin(walk*.8)*amount*25);
        base.angles(p.pitch(),p.bank(),0);neck.angles(p.neck(),0,0);head.angles(-p.neck()*.30,0,0);jaw.angles(p.jaw(),0,0);tail.angles(-14+p.pitch()*.2,0,0);
        for(int i=0;i<2;i++){int s=i==0?-1:1;wing[i].angles(0,p.wingY(s),p.wingZ(s));tip[i].angles(0,p.tipY(s),p.tipZ(s));leg[i].angles(p.legs()+s*p.stride(),0,0);}
        for(int i=0;i<2;i++){double scale=1-.36*p.damage();damaged[i].first().z=(float)((.32+damagedLength[i]*.33*scale)*U);damaged[i].last().zScale=(float)scale;}
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,light,overlay,color);}
}
