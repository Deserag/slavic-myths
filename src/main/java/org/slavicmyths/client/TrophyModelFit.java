package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.IntFunction;

/** Uniform fit of sampled native trophy poses, with the bottom grounded and no axis stretching. */
public record TrophyModelFit(float scale,float centerX,float minY,float centerZ) {
 public static TrophyModelFit measure(int samples,IntFunction<float[]> capture,float width,float height,float depth){
  float[] b={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
  for(int n=0;n<samples;n++){float[] p=capture.apply(n);for(int axis=0;axis<3;axis++){b[axis]=Math.min(b[axis],p[axis]);b[axis+3]=Math.max(b[axis+3],p[axis+3]);}}
  for(int axis=0;axis<3;axis++)if(!Float.isFinite(b[axis])||!Float.isFinite(b[axis+3])||b[axis+3]<=b[axis])throw new IllegalStateException("Invalid trophy geometry");
  float scale=Math.min((width-.16F)/(b[3]-b[0]),Math.min((height-.14F)/(b[4]-b[1]),(depth-.16F)/(b[5]-b[2])));
  return new TrophyModelFit(scale,(b[0]+b[3])*.5F,b[1],(b[2]+b[5])*.5F);
 }
 public void apply(PoseStack pose){pose.translate(0,.04,0);pose.scale(scale,scale,scale);pose.translate(-centerX,-minY,-centerZ);}
}
