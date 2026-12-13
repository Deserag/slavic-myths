package org.slavicmyths.world.dimensions.end;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;

public final class EndNaturalHomesLayout {
    public static final int GRID=3072;
    public enum Kind { ACADEMY, KOSCHEI }
    public record Site(Kind kind,BlockPos origin) {
        public BoundingBox bounds() {
            int x=origin.getX(), y=origin.getY(), z=origin.getZ();
            if(kind==Kind.ACADEMY)
                return new BoundingBox(x+AcademyCampusPlan.MIN_X,y+AcademyCampusPlan.BOTTOM,z+AcademyCampusPlan.MIN_Z,
                    x+AcademyCampusPlan.MAX_X,y+AcademyCampusPlan.TOP,z+AcademyCampusPlan.MAX_Z);
            int r=KoscheiCastlePlan.RADIUS;
            return new BoundingBox(x-r,y-20,z-r,x+r,y+KoscheiCastlePlan.TOP,z+r);
        }
        public BlockPos marker(int chunkX,int chunkZ) {
            return new BlockPos((chunkX<<4)+8,bounds().minY()-1,(chunkZ<<4)+8);
        }
    }

    /** At most one complex in each 3 by 3 region grid. Leave custom biome cells to their own terrain. */
    public static Optional<Site> at(long seed,int x,int z) {
        int gx=Math.floorDiv(x,GRID),gz=Math.floorDiv(z,GRID);
        long mix=seed^((long)gx*341873128712L)^((long)gz*132897987541L)^0x4BEC95E872AC1121L;
        mix=(mix^(mix>>>33))*0xff51afd7ed558ccdL;
        mix^=mix>>>33;
        Kind kind=(mix&1)==0?Kind.ACADEMY:Kind.KOSCHEI;
        int first=Math.floorMod(mix>>>1,9);
        for(int i=0;i<9;i++){
            int index=(first+i)%9,cx=gx*3+index%3,cz=gz*3+index/3;
            int centerX=cx*1024+512,centerZ=cz*1024+512;
            if(Math.hypot(centerX,centerZ)<2550||EndRegionLayout.reservedKind(seed,cx,cz)!=EndRegionLayout.Kind.VANILLA)continue;
            // Both crowns must fit below the vanilla End's exclusive height limit of 256.
            int y=kind==Kind.ACADEMY?150:86;
            return Optional.of(new Site(kind,new BlockPos(centerX,y,centerZ)));
        }
        return Optional.empty();
    }

    public static boolean overlaps(long seed,BoundingBox bounds) {
        for(int gz=Math.floorDiv(bounds.minZ(),GRID);gz<=Math.floorDiv(bounds.maxZ(),GRID);gz++)
            for(int gx=Math.floorDiv(bounds.minX(),GRID);gx<=Math.floorDiv(bounds.maxX(),GRID);gx++){
                var site=at(seed,gx*GRID,gz*GRID);
                if(site.isPresent()&&site.get().bounds().intersects(bounds))return true;
            }
        return false;
    }

    private EndNaturalHomesLayout(){}
}
