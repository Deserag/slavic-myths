package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.dragonmother.*;
import org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill;
import java.util.ArrayList;
import java.util.List;

/** Two authored rigs; phase armor is attached to the same animated bones, not floating overlays. */
public final class MotherDragonRenderer extends MobRenderer<MotherDragon,MotherDragonRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/end/mother_of_dragons.png");
    public MotherDragonRenderer(EntityRendererProvider.Context c){super(c,new Model(),.85F);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MotherDragonContent.TYPE.get(),MotherDragonRenderer::new);}
    @Override public ResourceLocation getTextureLocation(MotherDragon e){return TEXTURE;}
    @Override public boolean shouldRender(MotherDragon e,Frustum f,double x,double y,double z){
        return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(e.dragon()?17:1));
    }
    @Override protected void scale(MotherDragon e,PoseStack pose,float partial){
        shadowRadius=e.dragon()?4.5F:.85F;
        float age=e.age()+partial,factor=1;
        if(e.skill()==Skill.TRANSFORM)factor=e.dragon()?Mth.lerp(Mth.clamp((age-30)/25,0,1),.13F,1):Mth.lerp(Mth.clamp(age/30,0,1),1,.13F);
        else if(e.skill()==Skill.YIELD)factor=e.dragon()?Mth.lerp(Mth.clamp(age/30,0,1),1,.13F):Mth.lerp(Mth.clamp((age-30)/25,0,1),.13F,1);
        // MobRenderer scales around the entity origin, keeping both silhouettes on the ground.
        pose.scale(factor,factor,factor);
    }
    public static final class Model extends EntityModel<MotherDragon>{
        private static final int DARK=0,SCALE=1,PURPLE=2,MEMBRANE=3,BONE=4,IVORY=5,SHADOW=6,CRYSTAL=7,SKIN=8,HAIR=9,HAIR_LIGHT=10,DRESS=11,FOLD=12,EYE=13,GOLD=14,BLACK=15;
        private final FolkModelGeometry g=new FolkModelGeometry();
        private final ModelPart human,dragon,hBody,hHead,hHair,hSkirt,axe,hammer,body,neck,head,jaw;
        private final ModelPart[] arms=new ModelPart[2],humanLegs=new ModelPart[2],legs=new ModelPart[4],shins=new ModelPart[4],wings=new ModelPart[6],wingTips=new ModelPart[6];
        private final ModelPart[][] tails=new ModelPart[2][6];
        private final List<ModelPart> armorIII=new ArrayList<>(),armorIV=new ArrayList<>();
        private int cubes,dragonCubes,membraneTriangles,anatomyTriangles;
        private record Face(float[] a,float[] b,float[] c,float[] d,float nx,float ny,float nz){}
        private record Loft(ModelPart part,int tile,List<Face> faces){}
        private final List<Loft> anatomy=new ArrayList<>();
        private final float[][] innerX=new float[6][],innerFront=new float[6][],innerBack=new float[6][],outerX=new float[6][],outerFront=new float[6][],outerBack=new float[6][];
        private final java.util.IdentityHashMap<ModelPart,ModelPart> parents=new java.util.IdentityHashMap<>();
        private final List<ModelPart> luminous=new ArrayList<>();
        private ModelPart part(ModelPart parent,float x,float y,float z){var p=g.part(512,512);if(parent!=null){g.attach(parent,p);parents.put(p,parent);}p.setPos(x,y,z);return p;}
        private void box(ModelPart p,int color,float x,float y,float z,float w,float h,float d){
            if(color==CRYSTAL||color==EYE){p=part(p,0,0,0);p.visible=false;luminous.add(p);}
            g.box(p,color%4*128,color/4*128,x,y,z,w,h,d);cubes++;
        }
        // Closed, bevelled eight-sided lofts replace stacks of intersecting body boxes.
        // Each ring is z, center Y, half-width, half-height, corner bevel.
        private void loft(ModelPart parent,int tile,float[]... rings){
            var faces=new ArrayList<Face>();
            for(int j=0;j<rings.length-1;j++)for(int i=0;i<8;i++){
                int next=(i+1)&7;
                faces.add(face(point(rings[j],i),point(rings[j],next),point(rings[j+1],next),point(rings[j+1],i)));
            }
            for(int side:new int[]{0,rings.length-1})for(int i=1;i<7;i++){
                var a=point(rings[side],0);var b=point(rings[side],i);var c=point(rings[side],i+1);
                faces.add(side==0?face(a,c,b,b):face(a,b,c,c));
            }
            anatomy.add(new Loft(parent,tile,List.copyOf(faces)));
            anatomyTriangles+=faces.size()*2;
        }
        private ModelPart armor(ModelPart parent,List<ModelPart> tier,float x,float y,float z){var p=part(parent,x,y,z);tier.add(p);return p;}
        // Bone spars are rotated around their true endpoints. No overlapping rectangular membrane boxes.
        private void spar(ModelPart parent,int material,float x1,float z1,float x2,float z2,float thickness,float lift){
            float dx=x2-x1,dz=z2-z1,len=(float)Math.hypot(dx,dz);
            var bone=part(parent,x1,lift,z1);bone.yRot=(float)-Math.atan2(dz,dx);
            box(bone,material,0,-thickness/2,-thickness/2,len,thickness,thickness);
        }
        private void crest(ModelPart parent,float x,float y,float z,float roll,float size){
            var horn=part(parent,x,y,z);horn.zRot=roll;
            box(horn,BONE,-size/2,-size*1.25F,-size/2,size,size*1.25F,size);
            box(horn,IVORY,-size*.35F,-size*2,-size*.35F,size*.7F,size*.85F,size*.7F);
            box(horn,IVORY,-size*.18F,-size*2.7F,-size*.2F,size*.36F,size*.75F,size*.4F);
        }
        Model(){
            human=part(null,0,24,0);hBody=part(human,0,-23,0);
            // Player-derived proportions, articulated sleeves, fitted bodice and layered floor-length gown.
            // Single fitted torso with distinct raised front panels; avoid coincident inner surfaces.
            box(hBody,DRESS,-6.3F,-17,-3.9F,12.6F,17,7.8F);
            box(hBody,FOLD,-5.7F,-15.8F,-6.6F,11.4F,7.1F,2.85F);
            box(hBody,DRESS,-5.2F,-8.5F,-5.5F,10.4F,6.1F,1.8F);
            box(hBody,SKIN,-2.8F,-17.2F,-4.4F,5.6F,1.4F,.7F);
            box(hBody,GOLD,-6.5F,-2,-4.5F,13,1.65F,9);
            box(hBody,CRYSTAL,-1.15F,-13.1F,-7.12F,2.3F,2.5F,.65F);
            for(int s:new int[]{-1,1}){
                box(hBody,GOLD,s<0?-5.75F:4.85F,-15.4F,-6.78F,.9F,6.4F,.45F);
                box(hBody,IVORY,s<0?-5.25F:4.45F,-8.2F,-5.72F,.8F,5.5F,.45F);
            }
            hHead=part(hBody,0,-18,0);box(hHead,SKIN,-6.5F,-13,-6.5F,13,13,13);
            box(hHead,HAIR,-7,-14,-7,14,2,14);
            box(hHead,HAIR,-7.45F,-12.8F,-3.5F,1.4F,10.9F,9.8F);box(hHead,HAIR,6.05F,-12.8F,-3.5F,1.4F,10.9F,9.8F);
            for(int i=0;i<5;i++)box(hHead,i%2==0?HAIR:HAIR_LIGHT,-6.8F+i*2.7F,-13,-7,2.7F,2.5F+(i%3)*.65F,1);
            for(int s:new int[]{-1,1}){
                float x=s<0?-5.2F:1.5F;
                box(hHead,IVORY,x,-7.2F,-6.58F,3.7F,1.8F,.12F);
                box(hHead,EYE,x+1,-7.2F,-6.75F,1.6F,1.8F,.18F);
                box(hHead,SHADOW,x,-7.9F,-6.72F,3.7F,.6F,.2F);
            }
            box(hHead,SHADOW,-1.1F,-3,-6.58F,2.2F,.5F,.15F);
            box(hHead,BONE,-7.4F,-13.7F,-7.4F,14.8F,2,14.8F);
            for(int i=0;i<5;i++)box(hHead,IVORY,-6.5F+i*2.8F,-16-(i==2?2:0),-7.5F,1.5F,3+(i==2?2:0),1.5F);
            box(hHead,CRYSTAL,-1.2F,-15.5F,-8,2.4F,3,1.2F);
            hHair=part(hHead,0,-13.2F,0);
            // Locks originate at the crown, not at ear height. Their moving root is at the scalp.
            box(hHair,HAIR,-6.6F,.25F,6.2F,13.2F,16.3F,3.0F);
            for(int i=0;i<7;i++){
                float x=-6.55F+i*1.9F;
                box(hHair,i%2==0?HAIR_LIGHT:HAIR,x,1.1F,9.28F,1.8F,27+(i%3)*1.8F,1.5F);
            }
            for(int i=0;i<2;i++){
                int s=i==0?-1:1;
                var lock=part(hHair,s*6.9F,.6F,-4.9F);lock.zRot=s*.035F;
                box(lock,HAIR,-1.25F,0,-.8F,2.5F,11.5F,2.8F);
                box(lock,HAIR_LIGHT,-1.0F,11.65F,-.65F,2,17.0F,2.35F);
                arms[i]=part(hBody,s*8,-16,0);
                box(arms[i],DRESS,-2.5F,2.15F,-2.5F,5,8.85F,5);box(arms[i],FOLD,-2.8F,11.1F,-2.8F,5.6F,4.0F,5.6F);
                box(arms[i],BONE,-2.9F,0,-2.9F,5.8F,2.05F,5.8F);box(arms[i],GOLD,-2.85F,15.2F,-2.85F,5.7F,1.7F,5.7F);
                box(arms[i],SKIN,-2,17,-2,4,3,4);
                humanLegs[i]=part(human,s*3,-23,0);box(humanLegs[i],DRESS,-2.35F,0,-2.4F,4.7F,18.3F,4.8F);
                box(humanLegs[i],BLACK,-2.25F,18.4F,-2.2F,4.5F,2.65F,4.4F);
                box(humanLegs[i],BLACK,-2.35F,21.15F,-3.2F,4.7F,1.8F,5.4F);
                box(humanLegs[i],GOLD,-2.28F,19,-2.35F,4.56F,.7F,.3F);
            }
            hSkirt=part(human,0,-23,0);
            // Full front, back and sides with a flared silhouette; no floor-sized hem slab.
            // Bands have disjoint height intervals and different widths/depths.
            for(int i=0;i<5;i++){
                float w=5.8F+i*.68F,d=3.9F+i*.36F,y=i*4;
                box(hSkirt,DRESS,-w,y,-d,2*w,4,2*d);
                float trim=.48F;
                for(int s:new int[]{-1,1}){
                    float x=s<0?-w+.65F:w-1.13F;
                    box(hSkirt,GOLD,x,y+.18F,-d-.13F,trim,3.64F,.22F);
                    box(hSkirt,FOLD,s<0?-w+.15F:w-.60F,y+.12F,d+.02F,.45F,3.76F,.24F);
                }
                if(i==4)box(hSkirt,GOLD,-w+.12F,y+3.1F,-d-.18F,2*w-.24F,.64F,.2F);
            }
            // Distinct sculpted weapons, open silhouette and bright ivory edges against dark cores.
            axe=part(arms[0],0,18,0);axe.xScale=axe.yScale=axe.zScale=.83F;
            box(axe,DARK,-.82F,-23,-.82F,1.64F,40,1.64F);
            for(int y:new int[]{-21,-4,12})box(axe,GOLD,-1.05F,y,-1.05F,2.1F,1.6F,2.1F);
            box(axe,SCALE,-3.1F,-25,-2.25F,6.2F,8,4.5F);
            box(axe,GOLD,-2.7F,-26.2F,-2.5F,5.4F,1.15F,5);
            for(int s:new int[]{-1,1}){
                var blade=part(axe,s*3,-22,0);blade.zRot=s*.12F;
                box(blade,BONE,s<0?-5.1F:0,-3.1F,-1.65F,5.1F,6.2F,3.3F);
                box(blade,IVORY,s<0?-7:4.7F,-4.8F,-1.3F,2.3F,9.6F,2.6F);
                box(blade,IVORY,s<0?-8:7,-3.35F,-.85F,1.0F,6.7F,1.7F);
                box(blade,GOLD,s<0?-4.6F:2.6F,-.5F,-1.87F,2.0F,1, .32F);
            }
            box(axe,EYE,-1.5F,-23.9F,-2.6F,3,3.8F,.65F);
            box(axe,CRYSTAL,-.8F,-23.2F,2.3F,1.6F,2.4F,.7F);
            hammer=part(arms[1],0,18,0);hammer.xScale=hammer.yScale=hammer.zScale=.83F;
            box(hammer,DARK,-.9F,-22,-.9F,1.8F,38,1.8F);
            for(int y:new int[]{-20,-4,11})box(hammer,GOLD,-1.15F,y,-1.15F,2.3F,1.5F,2.3F);
            box(hammer,SCALE,-5.4F,-27,-3.7F,10.8F,9,7.4F);
            for(int s:new int[]{-1,1}){
                float x=s<0?-8:5.6F;
                box(hammer,BONE,x,-27.8F,-4.4F,2.4F,10.6F,8.8F);
                box(hammer,IVORY,s<0?-9.2F:8,-26.8F,-3.8F,1.2F,8.6F,7.6F);
                box(hammer,GOLD,s<0?-7.7F:6.1F,-25,-4.65F,1.6F,4.8F,.36F);
            }
            box(hammer,GOLD,-4.5F,-27.5F,-3.0F,9, .45F,6);
            box(hammer,EYE,-1.65F,-25.1F,-4.0F,3.3F,4.4F,.75F);
            box(hammer,CRYSTAL,-1.2F,-25,3.75F,2.4F,3.4F,.65F);
            int start=cubes;
            dragon=part(null,0,24,0);body=part(dragon,0,-16,0);
            loft(body,SCALE,new float[]{-19,0,5.6F,5.5F,.35F},new float[]{-14,-.2F,8.8F,8.2F,.34F},
                new float[]{-7,.1F,10,8.7F,.32F},new float[]{1,.6F,8.6F,7.9F,.34F},
                new float[]{10,1.1F,6.6F,5.9F,.37F},new float[]{17,.5F,7.4F,5.7F,.38F},
                new float[]{22,.4F,4.8F,4.1F,.4F});
            // Raised belly scutes: separated from the skin and from one another.
            for(int i=0;i<5;i++){
                float w=5.8F-i*.55F, y=8.2F-i*.48F;
                var scute=part(body,0,y,-12+i*5.2F);scute.xRot=-.08F;
                box(scute,i%2==0?PURPLE:SHADOW,-w,-.3F,-1.7F,2*w,1.35F,3.4F);
            }
            for(int i=0;i<5;i++)box(body,BONE,-1.3F,-11,-12+i*6,2.6F,4,3);
            for(int s:new int[]{-1,1}){
                for(int i=0;i<4;i++){var rib=part(body,s*(8.7F-i*.55F),-.4F,-12+i*6);rib.zRot=s*.44F;box(rib,BONE,-.95F,-3,-1.2F,1.9F,8.7F,2.4F);var end=part(rib,0,5.3F,0);end.zRot=s*.67F;box(end,IVORY,-.8F,0,-1.05F,1.6F,4,2.1F);}
                var extra=armor(body,armorIII,s*10,-3,-7);box(extra,IVORY,-2,-3,-4,4,7,8);box(extra,BONE,-2.8F,-4,-2,5.6F,3,4);
                var heavy=armor(body,armorIV,s*10,1,8);box(heavy,BONE,-2,-4,-5,4,8,10);box(heavy,IVORY,-2.65F,-3.15F,-3,5.3F,6.3F,5);
            }
            neck=part(body,0,-3,-13);
            // The neck rises from a broad chest and tapers toward the skull.
            var neckCore=part(neck,0,0,0);neckCore.xRot=-1.05F;
            loft(neckCore,SCALE,new float[]{-1,0,4.8F,4.4F,.36F},new float[]{-7,-.6F,4.25F,4.1F,.35F},
                new float[]{-14,-1.4F,3.65F,3.6F,.37F},new float[]{-20,-2.8F,3.0F,3.0F,.38F});
            box(neck,DARK,-3.15F,-19,-8,6.3F,7.4F,6.8F);
            for(int i=0;i<4;i++){float w=3.0F+i*.35F;box(neck,i%2==0?BONE:IVORY,-w,-17+i*4,-9.6F+i*.22F,2*w,3.4F,1.7F);}
            for(int i=0;i<3;i++)box(neck,BONE,-.65F,-17+i*5,-.4F,1.3F,2.1F,2.4F);
            var collar=armor(neck,armorIII,0,-9,-5);collar.xRot=-.45F;box(collar,IVORY,-4.75F,-3,-3.9F,9.5F,2.1F,7.8F);box(collar,BONE,-4.3F,1,-3.6F,8.6F,2,7.2F);
            head=part(neck,0,-18,-6);head.xScale=.51F;head.yScale=.62F;head.zScale=.61F;
            loft(head,SCALE,new float[]{-8,-.4F,4.7F,4.3F,.32F},new float[]{-4,-.8F,6,5.3F,.34F},new float[]{2,-.4F,5.6F,4.7F,.37F},new float[]{6,0,3.6F,3.4F,.40F});
            loft(head,DARK,new float[]{-15,.4F,3.4F,1.9F,.35F},new float[]{-11,.2F,4.2F,2.5F,.36F},new float[]{-6,.1F,4.8F,2.9F,.32F});
            box(head,BONE,-3.4F,-2.1F,-15.35F,6.8F,1.15F,4.9F);box(head,BONE,-4.6F,-6.3F,-6.2F,9.2F,1.6F,7.8F);
            for(int s:new int[]{-1,1}){
                box(head,IVORY,s<0?-6.15F:5.05F,-4.3F,-6.5F,1.1F,1.8F,3.9F);
                box(head,EYE,s<0?-6.35F:5.95F,-2.8F,-5.4F,.40F,1.25F,2.25F);
                box(head,SHADOW,s<0?-2.8F:1.6F,-.85F,-15.48F,1.2F,.65F,.24F);
                crest(head,s*3.5F,-5.8F,0,s*.46F,3.2F);
                crest(head,s*5.7F,-3.7F,3,s*1.04F,2.5F);
                box(head,BONE,s<0?-7:5,-1,2,2,3,5);
            }
            box(head,CRYSTAL,-1.4F,-7.5F,-7.2F,2.8F,3,2);
            jaw=part(head,0,3,-4);box(jaw,DARK,-4.8F,0,-11,9.6F,3.5F,12);
            box(jaw,BONE,-4.45F,3.55F,-10.7F,8.9F,.9F,11.4F);
            for(int s:new int[]{-1,1})for(int i=0;i<3;i++)box(jaw,IVORY,s<0?-4.6F:3.3F,-1.6F,-9+i*3,1.3F,2,1.4F);
            for(int i=0;i<4;i++){
                int s=i%2==0?-1:1;float z=i<2?-10:11;
                legs[i]=part(body,s*8,3,z);box(legs[i],SCALE,-3.8F,-1,-3.8F,7.6F,8,7.6F);
                box(legs[i],SCALE,-4.05F,.15F,-3.15F,8.1F,4.7F,6.3F);box(legs[i],BONE,-3.6F,2.2F,-4.35F,7.2F,2.7F,1.8F);
                shins[i]=part(legs[i],0,7,0);box(shins[i],SCALE,-2.7F,0,-2.7F,5.4F,6,5.4F);
                box(shins[i],SCALE,-3.7F,5.15F,-4.9F,7.4F,1.9F,7.8F);
                for(int k=0;k<3;k++)box(shins[i],IVORY,-3.4F+k*2.4F,4.5F,-6,1.8F,1.5F,2.5F);
                var guard=armor(shins[i],armorIV,0,1,0);box(guard,BONE,-3.4F,-1,-3.6F,6.8F,5,2);box(guard,IVORY,-2.4F,0,-4,4.8F,2,1);
            }
            for(int s=0;s<2;s++){
                ModelPart previous=body;int sign=s==0?-1:1;
                for(int i=0;i<6;i++){
                    float w=6.4F-i*.8F;
                    var tail=part(previous,i==0?sign*5:0,0,i==0?17:8);tails[s][i]=tail;previous=tail;
                    box(tail,SCALE,-w/2,-w/2,.03F,w,w,8.0F);
                    box(tail,BONE,-.8F,-w*.5F-2,2,1.6F,2.3F,3);
                    if(i==2||i==4){var cuff=armor(tail,armorIV,0,0,0);box(cuff,IVORY,-w*.65F,-w*.5F,3,w*1.3F,w,2);}
                }
                var tip=tails[s][5];box(tip,CRYSTAL,-1.5F,-1.5F,8,3,3,5);
                for(int k=0;k<2;k++){int sign2=k==0?-1:1;var barb=part(tip,sign2*1.5F,-.5F,6);barb.yRot=sign2*.42F;box(barb,BONE,-.7F,-.8F,0,1.4F,1.6F,6);box(barb,IVORY,-.42F,-.5F,5,.84F,1,3.3F);}
            }
            for(int i=0;i<6;i++){
                int pair=i/2,sign=i%2==0?-1:1;
                float length=pair==0?33:pair==1?31:26,tipLength=pair==0?27:pair==1?25:22;
                float depth=pair==0?1.28F:pair==1?1.13F:.99F;
                var wing=part(body,sign*(8-pair*.6F),-8+pair*4.2F,-15+pair*14);wings[i]=wing;
                // Piecewise boundary: scalloped trailing edge, tapered pointed leading edge.
                // Each strip occupies its own x interval; the joints match exactly at the wrist.
                innerX[i]=new float[]{0,length*.18F,length*.40F,length*.61F,length*.80F,length};
                innerFront[i]=new float[]{0,-2,-3.2F,-4,-4.5F,-5};
                innerBack[i]=new float[]{4*depth,19*depth,10*depth,24*depth,12*depth,13*depth-5};
                spar(wing,BONE,0,0,sign*innerX[i][2],innerFront[i][2],2.35F,-.31F);
                spar(wing,IVORY,sign*innerX[i][2],innerFront[i][2],sign*length,-5,1.65F,-.38F);
                spar(wing,BONE,sign*length,-5,sign*length*.18F,19*depth,1.1F,-.08F);
                spar(wing,IVORY,sign*length,-5,sign*length*.61F,24*depth,1.0F,-.13F);
                var tip=part(wing,sign*length,0,-5);wingTips[i]=tip;
                outerX[i]=new float[]{0,tipLength*.27F,tipLength*.48F,tipLength*.74F,tipLength};
                outerFront[i]=new float[]{0,-1.3F,-1.1F,.2F,3};
                outerBack[i]=new float[]{13*depth,18*depth,10*depth,13*depth,3};
                spar(tip,IVORY,0,0,sign*outerX[i][2],outerFront[i][2],1.45F,-.36F);
                spar(tip,IVORY,sign*outerX[i][2],outerFront[i][2],sign*tipLength,3,.82F,-.42F);
                spar(tip,BONE,0,0,sign*tipLength*.27F,18*depth,.9F,-.06F);
                spar(tip,IVORY,0,0,sign*tipLength*.74F,13*depth,.75F,-.10F);
                var shoulder=armor(wing,armorIII,0,0,0);box(shoulder,BONE,sign<0?-5:0,-2.4F,-2.1F,5,3.7F,4.2F);
                var brace=armor(wing,armorIV,sign*length*.61F,0,-4);box(brace,IVORY,-1.4F,-2.1F,-1.6F,2.8F,3.1F,3.2F);
                membraneTriangles+=2*(innerX[i].length+outerX[i].length-2);
            }
            dragonCubes=cubes-start;
            if(dragonCubes*12+membraneTriangles+anatomyTriangles>3000)throw new IllegalStateException("Mother dragon triangle budget: "+(dragonCubes*12+membraneTriangles+anatomyTriangles));
            System.out.println("MOTHER_DRAGON_MODEL cuboids="+dragonCubes+" membraneTriangles="+membraneTriangles+" anatomyTriangles="+anatomyTriangles+" total="+(dragonCubes*12+membraneTriangles+anatomyTriangles));
        }
        private static float[] point(float[] r,int i){
            float w=r[2],h=r[3],b=r[4];float x,y;
            switch(i&7){
                case 0->{x=-w*(1-b);y=-h;}case 1->{x=w*(1-b);y=-h;}
                case 2->{x=w;y=-h*(1-b);}case 3->{x=w;y=h*(1-b);}
                case 4->{x=w*(1-b);y=h;}case 5->{x=-w*(1-b);y=h;}
                case 6->{x=-w;y=h*(1-b);}default->{x=-w;y=-h*(1-b);}
            }return new float[]{x,y+r[1],r[0]};
        }
        private static Face face(float[] a,float[] b,float[] c,float[] d){
            float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2];
            float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
            float norm=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
            if(norm<.0001F)throw new IllegalArgumentException("Degenerate dragon surface");
            return new Face(a,b,c,d,nx/norm,ny/norm,nz/norm);
        }
        private void quad(PoseStack pose,VertexConsumer out,int light,int overlay,int color,int tile,Face f){
            for(int i=0;i<4;i++){float[] p=switch(i){case 0->f.a();case 1->f.b();case 2->f.c();default->f.d();};
                out.addVertex(pose.last().pose(),p[0]/16,p[1]/16,p[2]/16).setColor(color)
                    .setUv((tile%4*128+1+(i==1||i==2?94:0))/512F,(tile/4*128+1+(i>=2?94:0))/512F)
                    .setOverlay(overlay).setLight(light).setNormal(pose.last(),f.nx(),f.ny(),f.nz());
            }
        }
        private void renderAnatomy(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
            for(var mesh:anatomy){
                pose.pushPose();dragon.translateAndRotate(pose);body.translateAndRotate(pose);
                if(mesh.part()!=body){
                    neck.translateAndRotate(pose);
                    if(mesh.part()==head)head.translateAndRotate(pose);else mesh.part().translateAndRotate(pose);
                }
                for(var f:mesh.faces())quad(pose,out,light,overlay,color,mesh.tile(),f);
                pose.popPose();
            }
        }
        private void membraneVertex(PoseStack pose,VertexConsumer out,int light,int overlay,int color,float x,float z,float u,float v){
            out.addVertex(pose.last().pose(),x/16,0,z/16).setColor(color)
                .setUv((385+u*124)/512F,(1+v*124)/512F).setOverlay(overlay).setLight(light).setNormal(pose.last(),0,-1,0);
        }
        private void membrane(PoseStack pose,VertexConsumer out,int light,int overlay,int color,int sign,float[] x,float[] front,float[] back,boolean outer){
            float length=x[x.length-1];
            for(int i=0;i<x.length-1;i++){
                float u0=(outer?.55F:0)+x[i]/length*(outer?.45F:.55F),u1=(outer?.55F:0)+x[i+1]/length*(outer?.45F:.55F);
                // One double-sided quad per strip, not two coincident thin-box faces.
                membraneVertex(pose,out,light,overlay,color,sign*x[i],front[i],u0,0);
                membraneVertex(pose,out,light,overlay,color,sign*x[i],back[i],u0,1);
                membraneVertex(pose,out,light,overlay,color,sign*x[i+1],back[i+1],u1,1);
                membraneVertex(pose,out,light,overlay,color,sign*x[i+1],front[i+1],u1,0);
            }
        }
        private void renderMembranes(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
            pose.pushPose();dragon.translateAndRotate(pose);body.translateAndRotate(pose);
            for(int i=0;i<6;i++){
                int sign=i%2==0?-1:1;
                pose.pushPose();wings[i].translateAndRotate(pose);
                membrane(pose,out,light,overlay,color,sign,innerX[i],innerFront[i],innerBack[i],false);
                wingTips[i].translateAndRotate(pose);
                membrane(pose,out,light,overlay,color,sign,outerX[i],outerFront[i],outerBack[i],true);
                pose.popPose();
            }
            pose.popPose();
        }
        private boolean dragonForm;
        private static float strike(float age,float frame,float radius){return Mth.clamp(1-Math.abs(age-frame)/radius,0,1);}
        @Override public void setupAnim(MotherDragon e,float walk,float amount,float age,float yaw,float pitch){
            dragonForm=e.dragon();float t=e.age(),gait=Mth.cos(walk*.65F)*Math.min(amount,1);
            float pulse=switch(e.skill()){
                case AXE->strike(t,18,16);case HAMMER->strike(t,25,20);case COMBO->Math.max(strike(t,18,15),strike(t,40,15));
                case BITE,JAWS->strike(t,20,17);case BREATH->Math.max(strike(t,25,18),strike(t,42,12));
                default->Mth.sin(Mth.clamp(t/35F,0,1)*Mth.PI);
            };
            if(!dragonForm){
                hHead.yRot=Mth.clamp(yaw,-30,30)*Mth.DEG_TO_RAD;hHead.xRot=pitch*Mth.DEG_TO_RAD*.5F;
                hHair.xRot=.04F*Mth.sin(age*.12F);hSkirt.xRot=.04F*gait;
                for(int i=0;i<2;i++){int s=i==0?-1:1;arms[i].xRot=s*gait*.55F;arms[i].zRot=-s*.12F;arms[i].yRot=0;humanLegs[i].xRot=-s*gait*.45F;}
                boolean wieldHammer=e.skill()==Skill.HAMMER||e.skill()==Skill.COMBO&&t>=30;
                axe.visible=hammer.visible=!e.passed();
                boolean weaponAttack=e.skill()==Skill.AXE||e.skill()==Skill.HAMMER||e.skill()==Skill.COMBO;
                if(!e.passed()){
                    // Both weapons remain in separate hands, with an independent ready pose.
                    arms[0].xRot=-.28F;arms[0].yRot=.05F;arms[0].zRot=.32F;
                    arms[1].xRot=-.22F;arms[1].yRot=-.05F;arms[1].zRot=-.32F;
                    axe.xRot=1.58F;hammer.xRot=1.58F;axe.zRot=-.32F;hammer.zRot=.32F;
                    if(weaponAttack){
                        int active=wieldHammer?1:0;int other=1-active;
                        float swing=e.skill()==Skill.COMBO&&t>=30?strike(t,40,15):pulse;
                        arms[active].xRot=-.72F-1.45F*swing;
                        arms[active].yRot=active==0?.32F:-.32F;
                        arms[active].zRot=active==0?.26F:-.26F;
                        arms[other].xRot=-.4F;
                        if(active==0){axe.xRot=.70F;axe.zRot=0;}else{hammer.xRot=.70F;hammer.zRot=0;}
                    }else if(e.skill()!=Skill.IDLE){arms[1].xRot=-1.05F;arms[1].zRot=-.38F;}
                }else hHead.xRot=.12F;
                return;
            }
            for(var p:armorIII)p.visible=e.phase()>=3;for(var p:armorIV)p.visible=e.phase()>=4;
            boolean air=e.flying();body.xRot=air?Mth.clamp((float)-e.getDeltaMovement().y*.5F,-.3F,.3F):.03F*Mth.sin(age*.15F);
            neck.xRot=-.05F+.06F*Mth.sin(age*.13F);head.yRot=Mth.clamp(yaw,-35,35)*Mth.DEG_TO_RAD;head.xRot=Mth.clamp(pitch,-30,30)*Mth.DEG_TO_RAD;
            jaw.xRot=.05F+.04F*Mth.sin(age*.18F);
            if(e.skill()==Skill.STOMP){float impact=strike(t,22,18);body.xRot=.18F*impact;neck.xRot=.18F*impact;}
            if(e.skill()==Skill.BITE||e.skill()==Skill.JAWS||e.skill()==Skill.BREATH){jaw.xRot=.8F*pulse;neck.xRot=.25F*pulse;}
            for(int i=0;i<4;i++){legs[i].xRot=air?.36F:gait*(i==0||i==3?1:-1)*.45F;shins[i].xRot=air?-.6F:0;if(e.skill()==Skill.STOMP&&i<2){legs[i].xRot=-.65F*strike(t,15,12);shins[i].xRot=.45F*strike(t,15,12);}}
            for(int i=0;i<6;i++){
                int pair=i/2,sign=i%2==0?-1:1;float beat=Mth.cos(age*.24F-pair*.8F);
                // Three distinct elevations and fore/aft fans, with independent phase-shifted beats.
                float elevation=pair==0?-.75F:pair==1?-.10F:.57F,fan=pair==0?.52F:pair==1?-.10F:-.88F;
                wings[i].zRot=sign*(air?elevation+.19F*beat:elevation+.18F);
                wings[i].yRot=sign*(air?fan:fan+.50F);
                wingTips[i].zRot=sign*(air?.18F*Mth.cos(age*.24F-pair*.8F-.6F):.35F);
                wingTips[i].yRot=0;
                if(e.skill()==Skill.WINGS)wings[i].zRot=sign*(elevation-.48F*Mth.sin(Mth.clamp((t-pair*4)/30,0,1)*Mth.PI));
            }
            for(int i=0;i<2;i++)for(int j=0;j<6;j++){
                float s=i==0?-1:1;tails[i][j].yRot=(j==0?s*.28F:s*.055F)+.13F*Mth.sin(age*.14F-j*.45F+i*1.4F);
                tails[i][j].xRot=(j<2?-.07F:j>3?.12F:0)+.065F*Mth.cos(age*.17F-j*.3F+i);
                if(e.skill()==Skill.TAILS)tails[i][j].yRot+=s*.55F*Mth.sin(Mth.clamp((t-i*16)/25,0,1)*Mth.PI);
            }
        }
        private void renderLuminous(ModelPart root,PoseStack pose,VertexConsumer out,int overlay,int color){
            for(var p:luminous){
                var path=new ArrayList<ModelPart>();ModelPart node=parents.get(p);
                while(node!=null){path.add(node);if(node==root)break;node=parents.get(node);}
                if(node!=root||path.stream().anyMatch(x->!x.visible))continue;
                pose.pushPose();
                for(int i=path.size()-1;i>=0;i--)path.get(i).translateAndRotate(pose);
                // Emissive geometry is drawn exactly once; no second coincident overlay pass.
                p.visible=true;p.render(pose,out,0xF000F0,overlay,color);p.visible=false;
                pose.popPose();
            }
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
            if(!dragonForm){human.render(pose,out,light,overlay,color);renderLuminous(human,pose,out,overlay,color);return;}
            pose.pushPose();pose.translate(0,1.5,0);pose.scale(4,2.8F,4);pose.translate(0,-1.5,0);
            dragon.render(pose,out,light,overlay,color);renderAnatomy(pose,out,light,overlay,color);renderMembranes(pose,out,light,overlay,color);renderLuminous(dragon,pose,out,overlay,color);pose.popPose();
        }
    }
}
