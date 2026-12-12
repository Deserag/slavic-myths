package org.slavicmyths.world.dimensions.end.academy;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
/** Orthographic block-plan preview, without shaders, texture packs or imagined architecture. */
public final class AcademyResearchPreview {
    static final int X=AcademyResearchPlan.R,Z=AcademyResearchPlan.R,B=AcademyResearchPlan.BOTTOM,T=AcademyResearchPlan.TOP;
    static final int W=1100,H=1000;
    static final AcademyMainPlan.Material[] MATERIALS=AcademyMainPlan.Material.values();
    static final byte[] voxels=new byte[(2*X+1)*(2*Z+1)*(T-B+1)];
    static int idx(int x,int y,int z){return ((y-B)*(2*Z+1)+z+Z)*(2*X+1)+x+X;}
    static AcademyMainPlan.Material at(int x,int y,int z,int cut){if(x<-X||x>X||z<-Z||z>cut||y<B||y>T)return null;int n=voxels[idx(x,y,z)]&255;return n==0?null:MATERIALS[n-1];}
    static Color color(AcademyMainPlan.Material m){return new Color(switch(m){
        case BED_N_FOOT,BED_N_HEAD,BED_S_FOOT,BED_S_HEAD -> 0x7d263c;case FURNACE -> 0x50505a;case MOSS_PLANTER -> 0x45513b;case POTTED_FERN,POTTED_WARPED_ROOTS -> 0x548c71;case POTTED_CRIMSON_ROOTS -> 0x922c59;case POTTED_ALLIUM,POTTED_AZURE_BLUET -> 0xc499d9;case WATER -> 0x385c8c;case WINDOW_GREEN -> 0x78a952;case WINDOW_LIGHT -> 0xc5c8e5;case MAGMA -> 0xb35c2e;case BLUE_ICE -> 0x599ddd;case LAND -> 0xaaa18a;case ROCK -> 0x37313e;case BRICK -> 0x504956;case TRIM,MULLION -> 0x302b39;case COLUMN -> 0x625e68;
        case TUFF -> 0x787781;case ROOF_TEAL -> 0x24494d;case GLASS -> 0x633f8d;case WINDOW_AMBER -> 0xb88a54;
        case WINDOW_VIOLET -> 0x9a55ac;case BRASS,FENCE -> 0x997546;case FLOOR -> 0x77727b;case DARK_TILE -> 0x43404d;case TILE -> 0x68567c;
        case AMETHYST,CRYSTAL,ARCANE_CORE,ARCANE_TIP_UP,ARCANE_TIP_DOWN -> 0xab71e1;case ARCANE_ORRERY,ARCANE_LAMP -> 0xb98d5c;case ARCANE_DIAGRAM,PURPLE_RUNE,BANNER -> 0x79539f;case STONE_RIB -> 0x4c4754;case ARCANE_BOOKS,ROOM_SIGN_N,ROOM_SIGN_S -> 0x8c694d;case SOUL_LIGHT,SOUL_WALL_N,SOUL_WALL_S -> 0x5ca7ac;
        case CANDLE_LIGHT -> 0xf3cb84;case BOOKS,BOOK_CASE,LIBRARY_SHELF_X,LIBRARY_SHELF_Z -> 0x76604a;case CHISELED -> 0x514c62;case IRON_BARS -> 0x777984;
        case LIBRARY_CASE -> 0x805a9b;case LIBRARY_ATLAS -> 0x496b66;case TARGET -> 0xd8b898;case DUMMY_N_LOWER,DUMMY_N_UPPER,DUMMY_S_LOWER,DUMMY_S_UPPER,WEAPON_RACK_N,WEAPON_RACK_S -> 0x987245;case TABLE,CHAIR_N,CHAIR_S,CHAIR_E,CHAIR_W,BENCH_N,BENCH_S,CABINET,CRATE,WOOD,BEAM,BARREL,LECTERN,WARDROBE_N_LOWER,WARDROBE_N_UPPER,WARDROBE_S_LOWER,WARDROBE_S_UPPER,DOOR_NORTH_LOWER,DOOR_NORTH_UPPER,DOOR_SOUTH_LOWER,DOOR_SOUTH_UPPER -> 0x624b3d;
        default -> 0x454050;
    });}
    static int sx(double x,double z){return (int)Math.round(W/2.0+(x-z)*5.5);}
    static int sy(double x,double y,double z){return (int)Math.round(570+(x+z)*1.6-y*5.0);}
    static void face(Graphics2D g,Color c,double shade,int x,int y,int z,int side){
        double[][] corners=switch(side){
            case 0 -> new double[][]{{x,y+1,z},{x+1,y+1,z},{x+1,y+1,z+1},{x,y+1,z+1}};
            case 1 -> new double[][]{{x+1,y,z},{x+1,y+1,z},{x+1,y+1,z+1},{x+1,y,z+1}};
            default -> new double[][]{{x,y,z+1},{x,y+1,z+1},{x+1,y+1,z+1},{x+1,y,z+1}};
        };
        int[] a=new int[4],b=new int[4];for(int i=0;i<4;i++){a[i]=sx(corners[i][0],corners[i][2]);b[i]=sy(corners[i][0],corners[i][1],corners[i][2]);}
        g.setColor(new Color(Math.min(255,(int)(c.getRed()*shade)),Math.min(255,(int)(c.getGreen()*shade)),Math.min(255,(int)(c.getBlue()*shade))));
        g.fillPolygon(a,b,4);
    }
    static void render(Path path,int cut,String label)throws Exception{
        BufferedImage image=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();
        g.setColor(new Color(0x17141e));g.fillRect(0,0,W,H);
        for(int d=-X-Z+B;d<=X+cut+T;d++)for(int y=B;y<=T;y++)for(int z=-Z;z<=cut;z++){
            int x=d-y-z;if(x<-X||x>X)continue;
            var m=at(x,y,z,cut);if(m==null)continue;Color c=color(m);
            if(at(x,y,z+1,cut)==null)face(g,c,.91,x,y,z,2);
            if(at(x+1,y,z,cut)==null)face(g,c,.72,x,y,z,1);
            if(at(x,y+1,z,cut)==null)face(g,c,1.12,x,y,z,0);
        }
        g.setColor(new Color(0xd8d3e2));g.setFont(new Font("SansSerif",Font.BOLD,19));g.drawString(label,25,32);
        g.setFont(new Font("SansSerif",Font.PLAIN,13));g.drawString("AcademyResearch | seed 581 | block geometry, schematic colors",25,53);
        g.dispose();ImageIO.write(image,"png",path.toFile());
    }
    static void floorPlan(Path path,int floor)throws Exception{
        BufferedImage image=new BufferedImage(1000,780,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();
        g.setColor(new Color(0x17141e));g.fillRect(0,0,1000,780);
        int y=floor*10;
        for(int z=-Z;z<=Z;z++)for(int x=-X;x<=X;x++){
            var under=at(x,y,z,Z);var m=at(x,y+1,z,Z);
            if(under==null&&m==null)continue;
            g.setColor(m!=null?color(m):color(under).darker());g.fillRect(50+(x+X)*4,80+(z+Z)*4,4,4);
        }
        g.setColor(new Color(0xe5d6f1));g.setFont(new Font("SansSerif",Font.BOLD,22));g.drawString("Academy alchemy | Floor "+(floor==-1?"B1":String.valueOf(floor+1)),28,32);
        g.setFont(new Font("SansSerif",Font.PLAIN,14));g.drawString("Exact plan at walking level; furniture shown as block footprint",28,55);
        g.dispose();ImageIO.write(image,"png",path.toFile());
    }
    public static void main(String[] args)throws Exception{
        Path out=Path.of(args[0]);Files.createDirectories(out);
        for(var kind:AcademyResearchPlan.Kind.values()){
            var p=new AcademyResearchPlan(kind,581);
            for(int y=B;y<=T;y++)for(int z=-Z;z<=Z;z++)for(int x=-X;x<=X;x++){
                var m=p.material(x,y,z);voxels[idx(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            String name="research-"+kind.name().toLowerCase(java.util.Locale.ROOT);
            render(out.resolve(name+"-exterior.png"),Z,kind.label+" / actual generated blocks");
            render(out.resolve(name+"-section.png"),8,kind.label+" / cutaway");
            for(int f=0;f<kind.floors;f++)floorPlan(out.resolve(name+"-floor-"+(f+1)+".png"),f);
        }
    }
}
