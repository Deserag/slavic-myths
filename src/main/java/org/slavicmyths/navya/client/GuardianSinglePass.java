package org.slavicmyths.navya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draw the original baked guardian cubes once, with light floors on the existing luminous parts. */
final class GuardianSinglePass {
    private final Node root;

    GuardianSinglePass(NavyaMesh.Rig rig){
        Map<String,List<String>> children=new HashMap<>();
        for(var box:rig.boxes())children.computeIfAbsent(box.parent(),ignored->new ArrayList<>()).add(box.part());
        root=build("root",rig.nodes(),children);
    }

    private static Node build(String name,Map<String,ModelPart> parts,Map<String,List<String>> children){
        Node[] nodes=children.getOrDefault(name,List.of()).stream().map(child->build(child,parts,children)).toArray(Node[]::new);
        boolean luminous=name.equals("eye_left")||name.equals("eye_right")||name.equals("core")||name.equals("vein_left")||name.equals("vein_right");
        return new Node(parts.get(name),nodes,!name.equals("root"),luminous);
    }

    void render(PoseStack pose,VertexConsumer out,int light,int overlay,int color,boolean second){
        root.render(pose,out,light,overlay,color,second?15:12);
    }

    private static final class Node {
        private final ModelPart part;
        private final Node[] children;
        private final boolean[] visibility;
        private final boolean draw,luminous;

        private Node(ModelPart part,Node[] children,boolean draw,boolean luminous){
            this.part=part;this.children=children;this.visibility=new boolean[children.length];this.draw=draw;this.luminous=luminous;
        }

        private void render(PoseStack pose,VertexConsumer out,int light,int overlay,int color,int floor){
            if(!part.visible)return;
            if(draw){
                int packed=luminous?LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light)):light;
                // Draw only this part's own cubes. Restore visibility even on render failure.
                for(int i=0;i<children.length;i++){visibility[i]=children[i].part.visible;children[i].part.visible=false;}
                try{part.render(pose,out,packed,overlay,color);}
                finally{for(int i=0;i<children.length;i++)children[i].part.visible=visibility[i];}
            }
            if(children.length==0)return;
            pose.pushPose();
            try{
                part.translateAndRotate(pose);
                for(Node child:children)child.render(pose,out,light,overlay,color,floor);
            }finally{pose.popPose();}
        }
    }
}
