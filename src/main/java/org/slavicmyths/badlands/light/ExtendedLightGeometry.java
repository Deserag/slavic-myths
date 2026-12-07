package org.slavicmyths.badlands.light;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
/** Sparse Manhattan rays. Every intermediate cell must be passable. */
public final class ExtendedLightGeometry {
    public static Set<BlockPos> targets(BlockPos source,int reach,Predicate<BlockPos> passable){
        Set<BlockPos> out=new LinkedHashSet<>();
        if(reach<=14)return out;
        int offset=reach-14;
        for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){
            if(dx==0&&dy==0&&dz==0)continue;
            int[] axes=new int[3];int count=0;
            if(dx!=0)axes[count++]=0;if(dy!=0)axes[count++]=1;if(dz!=0)axes[count++]=2;
            BlockPos p=source;
            for(int step=1;step<=offset;step++){
                int a=axes[(step-1)%count];
                p=p.offset(a==0?dx:0,a==1?dy:0,a==2?dz:0);
                if(!passable.test(p))break;
                if(step==offset||offset>=18&&step==9)out.add(p);
            }
        }
        return out;
    }
    private ExtendedLightGeometry(){}
}
