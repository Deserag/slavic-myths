package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.*;
import org.slavicmyths.entity.boss.end.chernorizets.*;
import static org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.Skill;

/** Original authored voxel rig. The sleeves are connected deforming surfaces, not two bracers.
 * The weapon is a separate grip child, offset outside a single Minecraft-style fist. */
public final class ChernorizetsRenderer extends MobRenderer<Chernorizets,ChernorizetsRenderer.Model>{
    static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/end/chernorizets.png");
    public ChernorizetsRenderer(EntityRendererProvider.Context c){super(c,new Model(),.85F);}
    @Override public ResourceLocation getTextureLocation(Chernorizets e){return TEX;}
    public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerEntityRenderer(ChernorizetsContent.TYPE.get(),ChernorizetsRenderer::new);
        e.registerEntityRenderer(ChernorizetsContent.IDOL.get(),IdolRenderer::new);
        e.registerEntityRenderer(ChernorizetsContent.SPIRIT.get(),SpiritRenderer::new);
    }
    private static final int CLOTH=0,FOLD=1,PLUM=2,BLACK=3,WOOD=4,CARVED=5,GOLD=6,IVORY=7,SKIN=8,BEARD=9,SHADOW=10,CRYSTAL=11,OBSIDIAN=12,EDGE=13,ORNAMENT=14,WEAVE=15;
    private static final int FULL=0xf000f0;
    private static ModelPart p(FolkModelGeometry g,ModelPart parent,float x,float y,float z){var q=g.part(512,512);if(parent!=null)g.attach(parent,q);q.setPos(x,y,z);return q;}
    private static void box(FolkModelGeometry g,ModelPart p,int tile,float x,float y,float z,float w,float h,float d){g.box(p,tile%4*128,tile/4*128,x,y,z,w,h,d);}
    private static Vector3f v(float x,float y,float z){return new Vector3f(x,y,z);}
    private static Vector3f[] ring(float y,float w,float d,float b){
        return new Vector3f[]{v(-w+b,y,-d),v(w-b,y,-d),v(w,y,-d+b),v(w,y,d-b),v(w-b,y,d),v(-w+b,y,d),v(-w,y,d-b),v(-w,y,-d+b)};
    }
    private static void quad(PoseStack pose,VertexConsumer out,int light,int overlay,int color,int tile,Vector3f a,Vector3f b,Vector3f c,Vector3f d){
        var normal=new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));if(normal.lengthSquared()<.00001F)return;normal.normalize();
        for(int i=0;i<4;i++){var pt=switch(i){case 0->a;case 1->b;case 2->c;default->d;};
            out.addVertex(pose.last().pose(),pt.x/16,pt.y/16,pt.z/16).setColor(color)
                .setUv((tile%4*128+2+(i==1||i==2?124:0))/512F,(tile/4*128+2+(i>=2?124:0))/512F)
                .setOverlay(overlay).setLight(light).setNormal(pose.last(),normal.x,normal.y,normal.z);
        }
    }
    private record Face(int tile,Vector3f a,Vector3f b,Vector3f c,Vector3f d){}
    private record Surface(ModelPart part,List<Face> faces){}
    public static final class Model extends EntityModel<Chernorizets>{
        private final FolkModelGeometry g=new FolkModelGeometry();
        private final IdentityHashMap<ModelPart,ModelPart> parents=new IdentityHashMap<>();
        private final List<Surface> surfaces=new ArrayList<>();
        private final List<ModelPart> phaseII=new ArrayList<>(),phaseIII=new ArrayList<>(),charms=new ArrayList<>();
        private final ModelPart root,hips,body,head,beard,cape,robe,tabard,weapon,apparition;
        private final ModelPart[] arms=new ModelPart[2],fore=new ModelPart[2],legs=new ModelPart[2],shins=new ModelPart[2];
        private int triangles,phase=1;private boolean manifestation;
        private ModelPart part(ModelPart parent,float x,float y,float z){var q=p(g,parent,x,y,z);if(parent!=null)parents.put(q,parent);return q;}
        private void b(ModelPart p,int tile,float x,float y,float z,float w,float h,float d){box(g,p,tile,x,y,z,w,h,d);triangles+=12;}
        private void loft(ModelPart part,int tile,float[]... desc){
            List<Face> f=new ArrayList<>();var rings=new Vector3f[desc.length][];
            for(int i=0;i<desc.length;i++){var r=desc[i];rings[i]=ring(r[0],r[1],r[2],r[3]);}
            for(int j=0;j<rings.length-1;j++)for(int i=0;i<8;i++){int k=(i+1)&7;
                f.add(new Face(tile,rings[j][i],rings[j+1][i],rings[j+1][k],rings[j][k]));}
            for(int j:new int[]{0,rings.length-1})for(int i=1;i<7;i++){var r=rings[j];f.add(j==0?new Face(tile,r[0],r[i],r[i+1],r[i+1]):new Face(tile,r[0],r[i+1],r[i],r[i]));}
            surfaces.add(new Surface(part,List.copyOf(f)));triangles+=f.size()*2;
        }
        private void ornament(ModelPart part,int tile,float x,float y,float z,float w,float h){
            surfaces.add(new Surface(part,List.of(new Face(tile,v(x,y,z),v(x+w,y,z),v(x+w,y+h,z),v(x,y+h,z)))));triangles+=2;
        }
        private void branch(ModelPart parent,int s,float x,float y,float z,float angle,float h){
            var q=part(parent,x,y,z);q.zRot=angle;b(q,CARVED,-1.15F,-h,-1.3F,2.3F,h,2.6F);
            b(q,GOLD,-1.18F,-h+.3F,-1.34F,2.36F,.8F,2.68F);
            var tip=part(q,0,-h+1,0);tip.zRot=s*.42F;b(tip,WOOD,-.95F,-3.6F,-.95F,1.9F,3.8F,1.9F);
        }
        private void charm(ModelPart parent,float x,float y,float z,int tile){
            var q=part(parent,x,y,z);charms.add(q);b(q,PLUM,-.32F,0,-.32F,.64F,3.4F,.64F);
            b(q,CARVED,-.95F,3.4F,-.52F,1.9F,2.4F,1.04F);ornament(q,ORNAMENT,-.78F,3.6F,-.53F,1.56F,1.9F);
            b(q,tile,-.46F,5.9F,-.52F,.92F,1.5F,1.04F);
        }
        Model(){
            root=part(null,0,24,0);hips=part(root,0,-23,0);body=part(hips,0,-4.8F,0);
            loft(body,CLOTH,new float[]{-18,5.8F,4,1.3F},new float[]{-14,8.2F,4.6F,1.7F},new float[]{-8,7.3F,4.3F,1.3F},new float[]{4.4F,6.6F,4.2F,1.3F});
            b(body,PLUM,-7,1.6F,-4.5F,14,2.6F,9);b(body,CARVED,-2.1F,1.4F,-5.1F,4.2F,3.2F,.65F);
            ornament(body,ORNAMENT,-1.8F,1.65F,-5.12F,3.6F,2.7F);
            for(int s:new int[]{-1,1}){
                b(body,PLUM,s<0?-5.7F:3.4F,-14.5F,-4.87F,2.3F,14,.32F);
                ornament(body,ORNAMENT,s<0?-5.5F:3.6F,-14,-5.2F,1.9F,12.8F);
                for(int k=0;k<4;k++){var q=part(body,s*(2+k*1.1F),-12+k*.74F,-5.0F);q.zRot=s*k*.16F;b(q,IVORY,-.44F,0,-.45F,.88F,1.65F,.9F);}
                charm(body,s*5.5F,-11,-5.2F,IVORY);
            }
            var chest=part(body,0,-9,-5.1F);chest.zRot=.785F;b(chest,CRYSTAL,-1.3F,-1.3F,-.45F,2.6F,2.6F,.9F);
            robe=part(hips,0,0,0);
            loft(robe,CLOTH,new float[]{0,6.45F,4.0F,1.2F},new float[]{6,7.4F,4.9F,1.5F},new float[]{13,9.3F,6.2F,1.7F},new float[]{20.3F,12.1F,7.7F,2.5F});
            tabard=part(robe,0,-.2F,-4.25F);
            // Slanted fabric is part of the robe silhouette; its woven design is a texture, not floating cubes.
            var panel=List.of(new Face(ORNAMENT,v(-3.3F,0,-.1F),v(3.3F,0,-.1F),v(3.7F,19.5F,-3.8F),v(-3.7F,19.5F,-3.8F)));
            surfaces.add(new Surface(tabard,panel));triangles+=2;
            for(int s:new int[]{-1,1}){
                var skirt=part(robe,s*4.5F,0,-3.0F);
                surfaces.add(new Surface(skirt,List.of(new Face(PLUM,v(-1.1F,0,-.7F),v(1.1F,0,-.7F),v(1.5F+s*3.1F,20,-3.9F),v(-1.5F+s*3.1F,20,-3.9F)))));triangles+=2;
                charm(robe,s*6.2F,1,-4.25F,IVORY);
                int i=s<0?0:1;legs[i]=part(hips,s*3.0F,0,0);b(legs[i],BLACK,-2.35F,0,-2.4F,4.7F,10,4.8F);
                shins[i]=part(legs[i],0,10,0);b(shins[i],BLACK,-2.25F,0,-2.3F,4.5F,9.6F,4.6F);b(shins[i],BLACK,-2.4F,9.7F,-3.5F,4.8F,3.0F,6.1F);
                b(shins[i],GOLD,-2.32F,10.05F,-3.54F,4.64F,.6F,.16F);
            }
            cape=part(body,0,-14,4.6F);
            loft(cape,BLACK,new float[]{0,7.2F,1.4F,.4F},new float[]{12,8.4F,1.8F,.5F},new float[]{26,10.2F,2.1F,.5F},new float[]{35,11.4F,2.6F,.7F});
            for(int s:new int[]{-1,1}){
                var edge=part(cape,s*6.2F,0,1.4F);edge.zRot=-s*.12F;b(edge,WEAVE,-.85F,0,0,1.7F,35,.4F);
                int i=s<0?0:1;var shoulder=part(body,s*8.15F,-14.8F,0);
                loft(shoulder,PLUM,new float[]{-1.6F,3.7F,4.1F,.8F},new float[]{.8F,4.1F,4.8F,.9F},new float[]{3.5F,3.3F,4.0F,.9F});
                b(shoulder,CARVED,-3.95F,-1.1F,-4.8F,7.9F,1.3F,.65F);ornament(shoulder,ORNAMENT,-3.6F,-.9F,-4.82F,7.2F,.95F);
                for(int k=0;k<3;k++){var q=part(shoulder,s*(.5F+k*1.12F),-1.4F,-1.3F+k*.9F);q.zRot=-s*(.12F+k*.1F);
                    loft(q,CRYSTAL,new float[]{-3.8F-k*.65F,.25F,.25F,.06F},new float[]{-2.7F-k*.5F,.9F,.9F,.25F},new float[]{0,.82F,.82F,.22F});}
                arms[i]=part(body,s*9.15F,-13.7F,0);
                fore[i]=part(arms[i],0,7.85F,0);
                // One closed fist, no fingers; grip sits on the front/outside surface.
                b(fore[i],SKIN,-1.8F,6.8F,-1.8F,3.6F,3.4F,3.6F);
            }
            triangles+=2*(7*8*2+24); // connected animated sleeve sides and closed ends
            head=part(body,0,-21.6F,0);
            loft(head,SKIN,new float[]{-6.7F,4.1F,3.7F,.75F},new float[]{-3.5F,4.65F,4,.9F},new float[]{2,4.0F,3.5F,.9F});
            var hood=part(head,0,0,1.8F);loft(hood,BLACK,new float[]{-9.5F,3.0F,2.9F,.7F},new float[]{-7.5F,5.2F,4.5F,1.1F},new float[]{-1,5.5F,4.7F,1.4F},new float[]{4,4.4F,3.7F,1.1F});
            for(int s:new int[]{-1,1}){
                b(head,CLOTH,s<0?-5.4F:4.15F,-7,-4.0F,1.25F,9.4F,2.8F);
                b(head,GOLD,s<0?-5.46F:4.83F,-7.2F,-4.22F,.65F,9.4F,.35F);
                b(head,BLACK,s<0?-3.45F:1.0F,-2.8F,-4.04F,2.45F,1.4F,.22F);
                b(head,CRYSTAL,s<0?-3.02F:1.39F,-2.55F,-4.29F,1.55F,.85F,.26F);
                var brow=part(head,s*2.15F,-3.3F,-4.15F);brow.zRot=s*.13F;b(brow,SHADOW,-1.3F,-.45F,-.3F,2.6F,.9F,.5F);
                b(head,IVORY,s<0?-3.7F:2.2F,-.9F,-3.7F,1.5F,2.4F,.7F);
            }
            b(head,SKIN,-.8F,-2,-5.1F,1.6F,3,1.1F);b(head,BLACK,-1.2F,1,-4.15F,2.4F,.6F,.25F);
            beard=part(head,0,1.2F,-4.0F);
            loft(beard,BEARD,new float[]{0,2.8F,1.0F,.5F},new float[]{3.7F,2.7F,1.4F,.5F},new float[]{8.0F,1.7F,1.1F,.4F},new float[]{11.2F,.65F,.65F,.2F});
            for(int s:new int[]{-1,1}){
                var lock=part(beard,s*2.05F,.5F,-.4F);lock.zRot=s*.10F;b(lock,BEARD,-.64F,0,-.65F,1.28F,8.3F,1.3F);
                b(lock,GOLD,-.70F,6.7F,-.70F,1.4F,.75F,1.4F);
            }
            for(int k=0;k<3;k++)b(beard,k%2==0?BEARD:SHADOW,-1.35F+k*1.05F,.5F,-1.6F,.6F,6.2F+(k==1?2:0),.35F);
            b(head,CARVED,-6.1F,-8.6F,-4.8F,12.2F,1.5F,9.0F);
            ornament(head,ORNAMENT,-2.0F,-8.4F,-4.81F,4,1.1F);
            for(int s:new int[]{-1,1}){
                branch(head,s,s*6.0F,-8.2F,.2F,s*.85F,5.3F);
                branch(head,s,s*10.0F,-10.9F,.2F,s*.26F,4.9F);
                charm(head,s*8.7F,-8.7F,-.4F,IVORY);charm(head,s*12.3F,-11.2F,-.3F,IVORY);
            }
            var sun=part(head,0,-13.4F,0);b(sun,GOLD,-.65F,0,-.6F,1.3F,5,1.2F);
            for(int i=0;i<4;i++){var spoke=part(sun,0,0,0);spoke.zRot=i*Mth.PI/4;b(spoke,GOLD,-.5F,-3.6F,-.5F,1,7.2F,1);}
            b(sun,CARVED,-1,-1,-.8F,2,2,1.6F);
            // Magic ornaments on separate phase branches: no second coincident render pass.
            for(int i=0;i<4;i++){int s=i%2==0?-1:1;var q=part(body,s*(6.8F+i*.2F),-8+i*1.4F,-5.0F);
                b(q,CRYSTAL,-.7F,-.7F,-.4F,1.4F,1.4F,.8F);q.zRot=.785F;phaseII.add(q);}
            for(int s:new int[]{-1,1}){var q=part(head,s*4,-12,1);branch(q,s,s*1.8F,0,0,s*.45F,5);phaseIII.add(q);}
            weapon=part(fore[1],.6F,8.4F,-2.15F);
            b(weapon,WOOD,-.9F,-15.0F,-.9F,1.8F,26.5F,1.8F);
            b(weapon,BLACK,-1.12F,-2.4F,-1.12F,2.24F,5.0F,2.24F);
            for(float y:new float[]{-13.2F,-5.2F,4.5F,10.2F})b(weapon,GOLD,-1.3F,y,-1.3F,2.6F,.85F,2.6F);
            b(weapon,CARVED,-1.8F,-19.5F,-1.8F,3.6F,5.2F,3.6F);
            // Two broad blades begin at the wood socket. Geometry uses an explicit bevel, not overlay squares.
            for(int s:new int[]{-1,1})blade(s);
            loft(weapon,CRYSTAL,new float[]{-25,.35F,.35F,.12F},new float[]{-21.7F,2.2F,1.65F,.55F},new float[]{-16.5F,1.65F,1.35F,.4F});
            for(int s:new int[]{-1,1})charm(weapon,s*3.8F,-12.1F,.1F,IVORY);
            // Separate apparition, rendered only during the great rite.
            apparition=p(g,null,0,0,0);
            box(g,apparition,PLUM,-9,-7,-4,18,14,8);box(g,apparition,OBSIDIAN,-6,-17,-5,12,10,10);
            box(g,apparition,CRYSTAL,-4.6F,-14,-5.15F,3,1.7F,.4F);box(g,apparition,CRYSTAL,1.6F,-14,-5.15F,3,1.7F,.4F);
            box(g,apparition,BEARD,-2.8F,-8.5F,-5.4F,5.6F,10,2.5F);
            for(int s:new int[]{-1,1}){var horn=p(g,apparition,s*5,-17,0);horn.zRot=s*.5F;box(g,horn,CRYSTAL,-1.5F,-12,-1.5F,3,12,3);
                var end=p(g,horn,0,-10,0);end.zRot=-s*.6F;box(g,end,CRYSTAL,-1,-7,-1,2,7,2);
                var arm=p(g,apparition,s*10,-5,0);arm.zRot=s*.9F;box(g,arm,PLUM,-3,0,-3,6,13,6);}
            if(triangles>3000)throw new IllegalStateException("Chernorizets geometry "+triangles);
            com.mojang.logging.LogUtils.getLogger().info("CHERNORIZETS_MODEL triangles={} (conservative, excluding separate apparition)",triangles);
        }
        private void blade(int s){
            float[][] outer={{1.5F,-18},{5.6F,-19.8F},{10.7F,-23.8F},{15.8F,-25.1F},{18.2F,-22.2F},{19,-18},{18,-13.9F},{15.5F,-11},{10.5F,-12.6F},{5.5F,-15},{1.5F,-14.8F}};
            float[][] inner=new float[outer.length][2];for(int i=0;i<outer.length;i++){inner[i][0]=outer[i][0]-(i>=3&&i<=8?1.5F:0);inner[i][1]=-18+(outer[i][1]+18)*.85F;}
            List<Face> f=new ArrayList<>();
            for(int i=0;i<outer.length;i++){int k=(i+1)%outer.length;
                for(int z:new int[]{-1,1}){
                    Vector3f a=v(s*outer[i][0],outer[i][1],z*.48F),b=v(s*outer[k][0],outer[k][1],z*.48F),
                        c=v(s*inner[k][0],inner[k][1],z*1.35F),d=v(s*inner[i][0],inner[i][1],z*1.35F);
                    f.add(new Face(i>=3&&i<=7?EDGE:OBSIDIAN,a,b,c,d));
                    // Triangulated fan from interior of the blade, all triangles inside the concave contour.
                    var center=v(s*9.3F,-18,z*1.35F);
                    f.add(new Face(OBSIDIAN,center,d,c,c));
                }
                f.add(new Face(EDGE,v(s*outer[i][0],outer[i][1],-.48F),v(s*outer[k][0],outer[k][1],-.48F),v(s*outer[k][0],outer[k][1],.48F),v(s*outer[i][0],outer[i][1],.48F)));
            }
            // Engraved channel entirely within the blade, epsilon offset, no projecting cubes.
            for(int z:new int[]{-1,1})f.add(new Face(WEAVE,v(s*3.5F,-18,z*1.37F),v(s*11,-20.3F,z*1.37F),v(s*14.5F,-18,z*1.37F),v(s*10,-15.8F,z*1.37F)));
            surfaces.add(new Surface(weapon,List.copyOf(f)));triangles+=f.size()*2;
        }
        private static Vector3f local(ModelPart p,Vector3f a){
            return new Vector3f(a).rotate(new Quaternionf().rotationZYX(p.zRot,p.yRot,p.xRot)).add(p.x,p.y,p.z);
        }
        private void sleeve(int i,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
            float[][] desc={{.1F,3.3F,3.6F,.72F},{3.3F,3.5F,3.8F,.75F},{7.1F,3.8F,4,.8F},{0,4.0F,4.1F,.86F},{2.4F,4.5F,4.5F,.9F},{4.8F,5.2F,4.8F,.95F},{5.9F,5.2F,4.8F,.95F},{6.7F,4.7F,4.4F,.85F}};
            Vector3f[][] rings=new Vector3f[8][];
            for(int k=0;k<8;k++){float[] r=desc[k];rings[k]=ring(r[0],r[1],r[2],r[3]);
                for(int j=0;j<8;j++){var pt=rings[k][j];if(k<3)rings[k][j]=local(arms[i],pt);
                    else if(k==3)rings[k][j]=local(arms[i],new Vector3f(pt).add(0,7.85F,0)).lerp(local(arms[i],local(fore[i],pt)),.5F);
                    else rings[k][j]=local(arms[i],local(fore[i],pt));}
            }
            for(int k=0;k<7;k++)for(int j=0;j<8;j++){int n=(j+1)&7;
                int tile=k==5?ORNAMENT:k==6?GOLD:(j%3==0?FOLD:CLOTH);
                quad(pose,out,light,overlay,color,tile,rings[k][j],rings[k+1][j],rings[k+1][n],rings[k][n]);}
            for(int k:new int[]{0,7})for(int j=1;j<7;j++)quad(pose,out,light,overlay,color,k==0?CLOTH:BLACK,rings[k][0],rings[k][j],rings[k][j+1],rings[k][j+1]);
        }
        private boolean path(ModelPart part,PoseStack pose){
            var list=new ArrayList<ModelPart>();for(var q=part;q!=null;q=parents.get(q)){if(!q.visible)return false;list.add(q);}
            for(int i=list.size()-1;i>=0;i--)list.get(i).translateAndRotate(pose);return true;
        }
        private static float pulse(float t,float frame,float radius){return Mth.clamp(1-Math.abs(t-frame)/radius,0,1);}
        @Override public void setupAnim(Chernorizets e,float walk,float amount,float age,float yaw,float pitch){
            phase=e.phase();manifestation=e.skill()==Skill.MANIFEST&&e.age()>=26;
            for(var p:phaseII)p.visible=phase>=2;for(var p:phaseIII)p.visible=phase>=3;
            float gait=Mth.cos(walk*.65F)*Math.min(amount,1),t=e.age(),sway=Mth.sin(age*.12F);
            root.y=24;hips.xRot=0;body.xRot=.02F*gait;body.yRot=.07F*gait;body.zRot=0;cape.yRot=0;
            head.yRot=Mth.clamp(yaw,-30,30)*Mth.DEG_TO_RAD;head.xRot=Mth.clamp(pitch,-25,25)*Mth.DEG_TO_RAD*.55F;
            cape.xRot=.06F+.08F*gait;cape.zRot=.035F*sway;robe.xRot=.025F*gait;robe.yScale=1;tabard.xRot=.035F*sway;
            beard.xRot=.045F*sway;
            for(int i=0;i<2;i++){int s=i==0?-1:1;legs[i].xRot=s*gait*.50F;shins[i].xRot=Math.max(0,-s*gait*.40F);
                arms[i].xRot=i==0?-.12F-.18F*gait:-.10F+.10F*gait;arms[i].zRot=-s*.45F;arms[i].yRot=0;
                fore[i].xRot=i==0?-.20F:-.38F;fore[i].zRot=-s*.08F;fore[i].yRot=0;}
            weapon.xRot=.32F;weapon.yRot=0;weapon.zRot=1.16F;
            for(int i=0;i<charms.size();i++){var q=charms.get(i);q.xRot=.08F*Mth.sin(age*.16F+i*.8F);q.zRot=.05F*Mth.cos(age*.13F+i);}
            if(e.skill().melee()){
                float a=e.skill()==Skill.DOUBLE?Math.max(pulse(t,18,16),pulse(t,36,13)):e.skill()==Skill.SPIN?Math.max(pulse(t,20,15),pulse(t,40,15)):pulse(t,e.skill()==Skill.LAST?34:24,23);
                body.yRot=.85F*Mth.sin(Mth.clamp(t/Math.max(1,e.skill().duration),0,1)*2*Mth.PI);
                arms[1].xRot=-.28F-1.8F*a;arms[1].zRot=-.66F+.45F*a;fore[1].xRot=-.3F-.6F*a;
                weapon.xRot=.40F+.8F*a;weapon.zRot=1.16F*(1-a);
                arms[0].xRot=-.7F*a;arms[0].zRot=.38F;fore[0].xRot=-.6F*a;cape.yRot=-.15F*a;
            }else if(e.skill().channel()){
                float a=Mth.sin(Mth.clamp(t/18F,0,1)*Mth.HALF_PI);
                root.y=24+5*a;body.xRot=.25F*a;head.xRot=.33F*a;robe.yScale=1-.23F*a;
                legs[0].xRot=-.9F*a;shins[0].xRot=1.25F*a;legs[1].xRot=.65F*a;shins[1].xRot=-.45F*a;
                arms[1].xRot=-.75F*a;fore[1].xRot=-.2F;weapon.xRot=.15F;weapon.zRot=.65F;
                arms[0].xRot=-.9F*a;fore[0].xRot=-.55F*a;cape.xRot=.25F*a;
            }else if(e.skill()!=Skill.IDLE&&e.skill()!=Skill.EXHAUSTED){
                float a=Mth.sin(Mth.clamp(t/Math.max(1,e.skill().duration),0,1)*Mth.PI);
                arms[0].xRot=-.3F-1.45F*a;arms[0].zRot=.6F+.25F*a;fore[0].xRot=-.45F*a;
                arms[1].xRot=-.45F*a;weapon.zRot=1.16F-.7F*a;cape.xRot=.2F*a;
            }else if(e.skill()==Skill.EXHAUSTED){body.xRot=.25F;head.xRot=.2F;}
            if(e.deathTime>0){body.xRot=.55F;head.xRot=.3F;arms[0].xRot=.4F;arms[1].xRot=.4F;}
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
            root.render(pose,out,light,overlay,color);
            for(var surface:surfaces){pose.pushPose();if(path(surface.part(),pose)){
                for(var f:surface.faces())quad(pose,out,f.tile()==CRYSTAL?FULL:light,overlay,color,f.tile(),f.a(),f.b(),f.c(),f.d());
            }pose.popPose();}
            pose.pushPose();if(path(body,pose)){sleeve(0,pose,out,light,overlay,color);sleeve(1,pose,out,light,overlay,color);}pose.popPose();
        }
    }
    @Override public void render(Chernorizets e,float yaw,float partial,PoseStack pose,MultiBufferSource out,int light){
        super.render(e,yaw,partial,pose,out,light);
        if(getModel().manifestation){
            pose.pushPose();pose.translate(0,6.2,0);pose.mulPose(new Quaternionf().rotationY(-yaw*Mth.DEG_TO_RAD));float scale=e.phase()==1?1.55F:e.phase()==2?1.95F:2.4F;pose.scale(scale,-scale,-scale);
            getModel().apparition.render(pose,out.getBuffer(RenderType.entityTranslucent(TEX)),FULL,OverlayTexture.NO_OVERLAY,0xa0e6bfff);pose.popPose();
        }
    }
    private static final class IdolRenderer extends EntityRenderer<RitualIdol>{
        private final FolkModelGeometry g=new FolkModelGeometry();private final ModelPart base=p(g,null,0,0,0),head,eye;
        private final ModelPart[] crests=new ModelPart[8];
        IdolRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.5F;
            box(g,base,OBSIDIAN,-12,-5,-12,24,5,24);box(g,base,CARVED,-9,-16,-7,18,11,14);
            box(g,base,WOOD,-8,-38,-6,16,22,12);box(g,base,CARVED,-9,-41,-7,18,3,14);
            box(g,base,ORNAMENT,-5,-36,-6.2F,10,16,.3F);
            head=p(g,base,0,-45,0);box(g,head,CARVED,-10,-9,-8,20,14,16);
            box(g,head,IVORY,-6,-1,-9,12,7,1.7F);box(g,head,WOOD,-1.2F,-3,-9.6F,2.4F,4,1.5F);
            eye=p(g,head,0,0,0);box(g,eye,CRYSTAL,-6,-4,-8.6F,4,2.3F,.7F);box(g,eye,CRYSTAL,2,-4,-8.6F,4,2.3F,.7F);
            for(int i=0;i<8;i++){var q=crests[i]=p(g,head,0,-9,0);
                for(int s:new int[]{-1,1}){var branch=p(g,q,s*(5+i%3),0,0);branch.zRot=s*(.25F+i*.075F);
                    box(g,branch,i%2==0?WOOD:CARVED,-1.3F,-5-i%4,-1.3F,2.6F,5+i%4,2.6F);}
                box(g,q,i%2==0?CRYSTAL:GOLD,-2,-3-i%3,-2,4,3+i%3,4);
            }
        }
        @Override public ResourceLocation getTextureLocation(RitualIdol e){return TEX;}
        @Override public void render(RitualIdol e,float yaw,float partial,PoseStack pose,MultiBufferSource out,int light){
            pose.pushPose();pose.mulPose(new Quaternionf().rotationY((180-yaw)*Mth.DEG_TO_RAD));pose.scale(-1,-1,1);
            for(int i=0;i<8;i++)crests[i].visible=i==e.slot();
            head.yRot=e.state()==RitualIdol.WARN?.14F*Mth.sin((e.age()+partial)*.16F):0;
            eye.visible=false;base.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(TEX)),light,OverlayTexture.NO_OVERLAY,0xffffffff);
            if(e.state()!=RitualIdol.SLEEP&&e.state()!=RitualIdol.EXHAUSTED){pose.pushPose();base.translateAndRotate(pose);head.translateAndRotate(pose);eye.visible=true;eye.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(TEX)),FULL,OverlayTexture.NO_OVERLAY,0xffffffff);eye.visible=false;pose.popPose();}
            pose.popPose();super.render(e,yaw,partial,pose,out,light);
        }
    }
    private static final class SpiritRenderer extends MobRenderer<RitualSpirit,SpiritModel>{
        SpiritRenderer(EntityRendererProvider.Context c){super(c,new SpiritModel(),.2F);}
        @Override public ResourceLocation getTextureLocation(RitualSpirit e){return TEX;}
    }
    private static final class SpiritModel extends EntityModel<RitualSpirit>{
        private final FolkModelGeometry g=new FolkModelGeometry();private final ModelPart root=p(g,null,0,24,0),l,r,head;private final ModelPart mirrorCrown;
        SpiritModel(){box(g,root,PLUM,-4,-17,-3,8,12,6);box(g,root,BLACK,-5,-7,-3.5F,10,6,7);
            head=p(g,root,0,-17,0);box(g,head,OBSIDIAN,-4,-8,-4,8,8,8);box(g,head,CRYSTAL,-3,-4,-4.2F,2,1.1F,.5F);box(g,head,CRYSTAL,1,-4,-4.2F,2,1.1F,.5F);
            l=p(g,root,-5,-15,0);r=p(g,root,5,-15,0);for(var q:new ModelPart[]{l,r}){box(g,q,PLUM,-1.6F,0,-1.6F,3.2F,10,3.2F);box(g,q,IVORY,-1.4F,10,-1.4F,2.8F,2.5F,2.8F);}
            mirrorCrown=p(g,head,0,-8,0);box(g,mirrorCrown,GOLD,-5,-1,-4.5F,10,1.4F,9);
            for(int s:new int[]{-1,1}){var horn=p(g,mirrorCrown,s*4,0,0);horn.zRot=s*.52F;box(g,horn,CRYSTAL,-.9F,-4,-.9F,1.8F,4,1.8F);}
        }
        @Override public void setupAnim(RitualSpirit e,float walk,float amount,float age,float yaw,float pitch){mirrorCrown.visible=e.mirror();l.xRot=-.7F+.2F*Mth.sin(age*.16F);r.xRot=-.7F-.2F*Mth.sin(age*.16F);head.yRot=yaw*Mth.DEG_TO_RAD;root.y=24+.8F*Mth.sin(age*.14F);}
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,FULL,overlay,color);}
    }
}
