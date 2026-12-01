package org.slavicmyths.badlands.kingdom;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;

/** Version 1: the owner's approved 188 x 160 x 103 X/Z/Y voxel array, losslessly column-RLE encoded. */
public final class MalachitePlan {
    public static final int W=188,D=160,H=103,RING=12,VOLUME=W*D*H;
    public static final long CRC=859389833L;
    public static final int NON_AIR=601555;
    private static final String RESOURCE="/data/slavicmyths/malachite_kingdom/approved_v1.rle";
    private final byte[] cells;
    private final int[] top=new int[W*D];
    private final int ew=W+2*RING,ed=D+2*RING;
    private final byte[] distance=new byte[ew*ed];
    private final byte[] edgeHeight=new byte[ew*ed];

    private static class Holder { static final MalachitePlan INSTANCE=read(); }
    public static MalachitePlan get(){return Holder.INSTANCE;}
    private static MalachitePlan read(){
        try(var stream=MalachitePlan.class.getResourceAsStream(RESOURCE)){
            if(stream==null)throw new IOException("Missing approved Malachite Kingdom geometry");
            return decode(stream);
        }catch(IOException e){throw new IllegalStateException("Cannot load approved Malachite Kingdom geometry",e);}
    }
    public static MalachitePlan decode(InputStream stream) throws IOException {
        try(var in=new BufferedReader(new InputStreamReader(stream,StandardCharsets.US_ASCII))){
            if(!"MALACHITE_V1 188 160 103 859389833".equals(in.readLine()))throw new IOException("Unknown plan version or dimensions");
            int count=Integer.parseInt(in.readLine());
            if(count!=2432)throw new IOException("Unexpected column dictionary size: "+count);
            byte[][] dictionary=new byte[count][H];
            for(int i=0;i<count;i++){
                String line=in.readLine();if(line==null)throw new EOFException("Missing column "+i);
                int y=0;
                for(String pair:line.split(",")){
                    String[] parts=pair.split(":");
                    if(parts.length!=2)throw new IOException("Invalid RLE token");
                    int len=Integer.parseInt(parts[0],36),id=Integer.parseInt(parts[1],36);
                    if(len<=0||y+len>H||id<0||id>25)throw new IOException("Invalid RLE run");
                    Arrays.fill(dictionary[i],y,y+len,(byte)id);y+=len;
                }
                if(y!=H)throw new IOException("Invalid column height");
            }
            byte[] data=new byte[VOLUME];
            for(int x=0;x<W;x++){
                String line=in.readLine();if(line==null)throw new EOFException("Missing row "+x);
                String[] row=line.split(" ");
                if(row.length!=D)throw new IOException("Invalid row depth");
                for(int z=0;z<D;z++){
                    int id=Integer.parseInt(row[z],36);
                    if(id<0||id>=count)throw new IOException("Invalid column index");
                    System.arraycopy(dictionary[id],0,data,key(x,z,0),H);
                }
            }
            if(in.readLine()!=null)throw new IOException("Unexpected trailing geometry");
            CRC32 checksum=new CRC32();checksum.update(data);int solid=0;
            for(byte id:data)if(id!=0)solid++;
            if(checksum.getValue()!=CRC||solid!=NON_AIR)throw new IOException("Approved voxel checksum/count mismatch");
            return new MalachitePlan(data);
        }catch(NumberFormatException e){throw new IOException("Invalid numeric geometry token",e);}
    }
    private MalachitePlan(byte[] data){
        cells=data;Arrays.fill(top,-1);Arrays.fill(distance,(byte)127);
        int[] queue=new int[distance.length];int tail=0;
        for(int x=0;x<W;x++)for(int z=0;z<D;z++){
            int t=-1;for(int y=H-1;y>=0;y--)if(id(x,z,y)!=0){t=y;break;}
            top[x*D+z]=t;
            if(t>=0){int k=edgeKey(x,z);distance[k]=0;edgeHeight[k]=(byte)Math.min(8,t+1);queue[tail++]=k;}
        }
        // Multi-source Manhattan distance transform. The outer ring tapers into unmodified terrain.
        for(int head=0;head<tail;head++){
            int k=queue[head],d=distance[k];if(d>=RING)continue;
            int x=k/ed,z=k%ed;
            for(int n:new int[]{x>0?k-ed:-1,x+1<ew?k+ed:-1,z>0?k-1:-1,z+1<ed?k+1:-1}){
                if(n<0||distance[n]!=127)continue;
                distance[n]=(byte)(d+1);edgeHeight[n]=edgeHeight[k];queue[tail++]=n;
            }
        }
        for(int x=58;x<135;x++)for(int z=104;z<148;z++)
            if((x==58||x==134||z==104||z==147)&&id(x,z,52)==0)
                throw new IllegalStateException("Unsupported palace foundation");
    }
    public static int key(int x,int z,int y){return (x*D+z)*H+y;}
    public int id(int x,int z,int y){
        return x<0||x>=W||z<0||z>=D||y<0||y>=H?0:Byte.toUnsignedInt(cells[key(x,z,y)]);
    }
    public int top(int x,int z){return x<0||x>=W||z<0||z>=D?-1:top[x*D+z];}
    private int edgeKey(int x,int z){return (x+RING)*ed+z+RING;}
    public int distance(int x,int z){return x< -RING||x>=W+RING||z< -RING||z>=D+RING?127:distance[edgeKey(x,z)];}
    public int edgeHeight(int x,int z){return edgeHeight[edgeKey(x,z)];}
    public boolean standable(int x,int z,int y){return y>0&&y<H-1&&id(x,z,y-1)!=0&&id(x,z,y)==0&&id(x,z,y+1)==0;}
    public record Home(int x,int z,int y,int width){}
    public static final java.util.List<Home> HOMES=java.util.List.of(new Home(73,43,18,12),new Home(132,43,18,12),new Home(50,65,29,12),new Home(66,65,29,12),new Home(39,87,40,12),new Home(54,87,40,12),new Home(70,87,40,12),new Home(113,87,40,12),new Home(128,87,40,12),new Home(140,87,40,11));
    public static final int[][] GUARD_POINTS={{100,24,9},{100,44,19},{100,68,30},{100,88,41}};
}
