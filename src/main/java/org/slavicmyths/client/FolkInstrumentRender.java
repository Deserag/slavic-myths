package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.slavicmyths.music.FolkInstrumentItem;
import org.slavicmyths.music.FolkInstrumentItem.Kind;
import org.slavicmyths.registry.ModItems;

/** One instrument geometry and two visible wrists; custom poses also apply while carrying. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class FolkInstrumentRender {
    private static final ModelResourceLocation BOW=ModelResourceLocation.standalone(
        ResourceLocation.fromNamespaceAndPath("slavicmyths","item/folk_gudok_bow"));
    private static PlayerRenderer normal,slim;
    private static boolean replacing;
    public static void registerModels(ModelEvent.RegisterAdditional event){event.register(BOW);}
    public static void renderers(EntityRendererProvider.Context context){
        normal=new Musician(context,false);slim=new Musician(context,true);
    }
    private static Kind selected(AbstractClientPlayer player){
        if(!player.isAlive()||player.isSpectator()||!player.getOffhandItem().isEmpty())return null;
        var item=player.getMainHandItem().getItem();
        if(item instanceof FolkInstrumentItem folk)return folk.kind();
        if(item==ModItems.GUSLI.get())return Kind.GUSLI;
        return null;
    }
    private static boolean playing(AbstractClientPlayer p){return p.isUsingItem()&&p.getUsedItemHand()==InteractionHand.MAIN_HAND;}
    private static int sign(AbstractClientPlayer p){return p.getMainArm()==HumanoidArm.RIGHT?1:-1;}
    private static float motion(AbstractClientPlayer p,float age,Kind kind){
        if(!playing(p))return 0;
        return Mth.sin(age*(kind==Kind.BUBEN?.95F:kind==Kind.GUDOK?.48F:.70F));
    }
    @SubscribeEvent public static void player(RenderPlayerEvent.Pre event){
        if(replacing||event.isCanceled()||!(event.getEntity() instanceof AbstractClientPlayer p)
            ||selected(p)==null||p.isInvisible()||normal==null)return;
        event.setCanceled(true);replacing=true;
        try{
            (p.getSkin().model()==PlayerSkin.Model.SLIM?slim:normal).render(p,p.getYRot(),event.getPartialTick(),
                event.getPoseStack(),event.getMultiBufferSource(),event.getPackedLight());
        }finally{replacing=false;}
    }
    private static final class Musician extends PlayerRenderer{
        Musician(EntityRendererProvider.Context c,boolean slim){
            super(c,slim);
            model=new PlayerModel<AbstractClientPlayer>(c.bakeLayer(slim?ModelLayers.PLAYER_SLIM:ModelLayers.PLAYER),slim){
                @Override public void setupAnim(AbstractClientPlayer p,float swing,float amount,float age,float yaw,float pitch){
                    super.setupAnim(p,swing,amount,age,yaw,pitch);
                    Kind k=selected(p);if(k==null)return;
                    if(k==Kind.SVIREL){
                        poseSvirel(this,p,age);
                        return;
                    }
                    float m=motion(p,age,k);
                    var main=sign(p)>0?rightArm:leftArm;
                    var other=sign(p)>0?leftArm:rightArm;
                    main.xRot=-1.05F;
                    other.xRot=-1.08F;
                    main.yRot=-sign(p)*.18F;other.yRot=sign(p)*.18F;
                    main.zRot=-sign(p)*.32F;other.zRot=sign(p)*.32F;
                    switch(k){
                        case GUSLI -> {main.xRot+=m*.14F;main.zRot+=m*.13F;}
                        case BALALAIKA,DOMRA -> {main.xRot+=m*.18F;main.zRot+=m*.15F;other.xRot=-1.24F;}
                        case GUDOK -> {main.zRot+=m*.28F;other.xRot=-1.20F;}
                        case SVIREL -> { /* handled by head-relative grip solver above */ }
                        case BUBEN -> {main.xRot+=m*.30F;main.zRot+=m*.13F;}
                    }
                    rightSleeve.copyFrom(rightArm);leftSleeve.copyFrom(leftArm);
                }
            };
            // Only used while both hands are available. Replace vanilla one-hand item layer.
            layers.removeIf(layer->layer instanceof ItemInHandLayer);
            addLayer(new FolkEquipmentLayer(this));addLayer(new Held(this));
        }
    }
    private static final class Held extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>>{
        Held(PlayerRenderer r){super(r);}
        @Override public void render(PoseStack pose,MultiBufferSource buffer,int light,AbstractClientPlayer p,
                float swing,float amount,float partial,float age,float yaw,float pitch){
            Kind k=selected(p);if(k==null||p.isInvisible())return;
            if(k==Kind.SVIREL){
                pose.pushPose();
                try{
                    // ModelPart applies exactly the same head-local transform used by the arms.
                    getParentModel().head.translateAndRotate(pose);
                    pose.translate(0,FLUTE_MOUTH_Y/16.0,FLUTE_MOUTH_Z/16.0);
                    pose.mulPose(Axis.XP.rotationDegrees(180-FLUTE_ANGLE));
                    pose.scale(FLUTE_SCALE,FLUTE_SCALE,FLUTE_SCALE);
                    // The upper end (model Y=15) is the mouthpiece, not the item centre.
                    pose.translate(0,-7.0/16.0,0);
                    draw(p.getMainHandItem(),pose,buffer,light,p);
                }finally{pose.popPose();}
                return;
            }
            float m=motion(p,age,k);int s=sign(p);
            pose.pushPose();
            pose.translate(0,.57,p.isCrouching()?-.48:-.55);
            pose.mulPose(Axis.XP.rotationDegrees(180));
            instrumentPose(pose,k,s,p.getMainHandItem().getItem()==ModItems.GUSLI.get(),m,false);
            draw(p.getMainHandItem(),pose,buffer,light,p);pose.popPose();
            if(k==Kind.GUDOK){
                pose.pushPose();pose.translate(s*(-.12+.11*m),.57,-.66);
                pose.mulPose(Axis.XP.rotationDegrees(180));pose.mulPose(Axis.ZP.rotationDegrees(s*8));
                pose.scale(.73F,.73F,.73F);bow(p.getMainHandItem(),pose,buffer,light,s<0);pose.popPose();
            }
        }
    }
    // All coordinates are vanilla player-model pixels: Y down, front is -Z.
    private static final float FLUTE_MOUTH_Y=-1.7F,FLUTE_MOUTH_Z=-4.15F;
    private static final float FLUTE_ANGLE=42F,FLUTE_SCALE=.84F;
    private static void poseSvirel(PlayerModel<AbstractClientPlayer> model,AbstractClientPlayer p,float age){
        // A wind instrument is held to the lips: don't let a free-look yaw twist
        // the mouthpiece behind the shoulders. The player's actual camera is unchanged.
        model.head.yRot=Mth.clamp(model.head.yRot,-.28F,.28F);
        model.head.xRot=Mth.clamp(model.head.xRot,-.22F,.28F);
        model.hat.copyFrom(model.head);
        int s=sign(p);
        var main=s>0?model.rightArm:model.leftArm;
        var other=s>0?model.leftArm:model.rightArm;
        float motion=playing(p)?Mth.sin(age*.7F)*.12F:0;
        // Upper/lower grip positions derived from the mouthpiece axis.
        // Small lateral offset keeps the tube between the cubic hands.
        aimGrip(main,fluteGrip(model.head,-s*1.35F,8.5F,motion));
        aimGrip(other,fluteGrip(model.head,s*1.35F,5.4F,-motion));
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
    }
    private static org.joml.Vector3f fluteGrip(net.minecraft.client.model.geom.ModelPart head,float x,float along,float motion){
        float rad=FLUTE_ANGLE*Mth.DEG_TO_RAD;
        var v=new org.joml.Vector3f(x,FLUTE_MOUTH_Y+along*Mth.cos(rad)+motion,
            FLUTE_MOUTH_Z-along*Mth.sin(rad));
        v.rotate(new org.joml.Quaternionf().rotationZYX(head.zRot,head.yRot,head.xRot));
        return v.add(head.x,head.y,head.z);
    }
    private static void aimGrip(net.minecraft.client.model.geom.ModelPart arm,org.joml.Vector3f target){
        float dx=target.x-arm.x,dy=target.y-arm.y,dz=target.z-arm.z;
        float horizontal=(float)Math.sqrt(dx*dx+dz*dz);
        arm.xRot=(float)Math.atan2(-horizontal,dy);
        arm.yRot=(float)Math.atan2(-dx,-dz);
        arm.zRot=0;
    }
    private static void instrumentPose(PoseStack pose,Kind k,int s,boolean magical,float m,boolean first){
        float scale=first?.84F:.71F;
        if(k==Kind.GUSLI){
            pose.mulPose(Axis.XP.rotationDegrees(magical?65: first? -30:-38));
        }else if(k==Kind.BALALAIKA||k==Kind.DOMRA){
            pose.mulPose(Axis.ZP.rotationDegrees(s*-32));
        }else if(k==Kind.GUDOK){
            pose.mulPose(Axis.ZP.rotationDegrees(s*-10));pose.translate(-s*.07,0,0);
        }else if(k==Kind.SVIREL){
            pose.mulPose(Axis.XP.rotationDegrees(first?30:20));scale*=.87F;
        }else if(k==Kind.BUBEN){
            pose.mulPose(Axis.YP.rotationDegrees(s*-20));pose.mulPose(Axis.ZP.rotationDegrees(s*6));
            pose.translate(-s*.09,0,0);
        }
        pose.scale(scale,scale,scale);
    }
    @SubscribeEvent public static void hand(RenderHandEvent event){
        Minecraft mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||mc.level==null||p.isInvisible())return;
        Kind k=selected(p);if(k==null)return;
        if(event.getHand()==InteractionHand.OFF_HAND){if(event.getItemStack().isEmpty())event.setCanceled(true);return;}
        if(event.getItemStack().getItem()!=p.getMainHandItem().getItem())return;
        event.setCanceled(true);
        var pose=event.getPoseStack();int s=sign(p);float m=motion(p,p.tickCount+event.getPartialTick(),k);
        pose.pushPose();
        try{
            pose.translate(0,(k==Kind.SVIREL?-.31:-.49)-event.getEquipProgress()*.55,-.94);
            float support=k==Kind.SVIREL?.12F:.29F;
            float active=k==Kind.SVIREL?.12F:k==Kind.GUDOK?.24F:.25F;
            pose.pushPose();try{
                pose.translate(-s*support,-.08,.04);
                if(k==Kind.BALALAIKA||k==Kind.DOMRA){pose.translate(-s*.03,.22,0);}
                WeaponHands.renderGrip(event,-s);
            }finally{pose.popPose();}
            pose.pushPose();try{
                pose.translate(s*(active-(k==Kind.GUDOK?.12F:.07F)*m),.02+(k==Kind.BUBEN?.09:.04)*m,.05);
                pose.mulPose(Axis.ZP.rotationDegrees(s*m*12));
                WeaponHands.renderGrip(event,s);
            }finally{pose.popPose();}
            pose.pushPose();try{
                instrumentPose(pose,k,s,p.getMainHandItem().getItem()==ModItems.GUSLI.get(),m,true);
                draw(event.getItemStack(),pose,event.getMultiBufferSource(),event.getPackedLight(),p);
            }finally{pose.popPose();}
            if(k==Kind.GUDOK){
                pose.pushPose();try{
                    pose.translate(s*(.12-.12*m),.04,.12);pose.mulPose(Axis.ZP.rotationDegrees(s*8));
                    pose.scale(.78F,.78F,.78F);
                    bow(event.getItemStack(),pose,event.getMultiBufferSource(),event.getPackedLight(),s<0);
                }finally{pose.popPose();}
            }
        }finally{pose.popPose();}
    }
    private static void draw(ItemStack stack,PoseStack pose,MultiBufferSource buffer,int light,AbstractClientPlayer p){
        Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.NONE,light,OverlayTexture.NO_OVERLAY,
            pose,buffer,p.level(),0);
    }
    private static void bow(ItemStack stack,PoseStack pose,MultiBufferSource buffer,int light,boolean left){
        var mc=Minecraft.getInstance();var model=mc.getModelManager().getModel(BOW);
        mc.getItemRenderer().render(stack,ItemDisplayContext.NONE,left,pose,buffer,light,OverlayTexture.NO_OVERLAY,model);
    }
    private FolkInstrumentRender(){}
}
