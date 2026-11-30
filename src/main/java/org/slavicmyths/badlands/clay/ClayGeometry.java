package org.slavicmyths.badlands.clay;

import java.io.*;
import java.util.*;
import java.util.zip.InflaterInputStream;
import java.nio.charset.StandardCharsets;

/** Exact 251 approved Python V1 cuboids. Coordinates: X lateral, Y up, Z forward. */
public final class ClayGeometry {
 public static final int LEFT_LEG=0,RIGHT_LEG=1,PELVIS=2,BELT=3,HIP=4,TABARD=5,TORSO=6,SOCKET=7,CHEST=8,CORE=9,BACK=10,NECK=11,HEAD=12,HEAVY=13,HEAVY_HAND=14,LIGHT=15,LIGHT_HAND=16;
 private static final int[] COLORS={0xff391c17,0xff672d23,0xff883923,0xffa64729,0xffb55b32,0xffc77c40,0xffd28b4b,0xffff9c22,0xffffc347,0xffffe071};
 public record Cuboid(float x,float y,float z,float w,float h,float d,int color,int group,boolean emissive){}
 public static final List<Cuboid> CUBOIDS=load();
 private static List<Cuboid> load(){
  try(var resource=ClayGeometry.class.getResourceAsStream("/assets/slavicmyths/clay/ivanushka_v1.b64")){
   if(resource==null)throw new IOException("missing clay geometry");
   byte[] packed=Base64.getDecoder().decode(new String(resource.readAllBytes(),StandardCharsets.US_ASCII).trim());
   try(var in=new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(packed)))){
    List<Cuboid> result=new ArrayList<>(251);
    for(int i=0;i<251;i++){
     float x=in.readShort()/1000F,z=in.readShort()/1000F,y=in.readShort()/1000F,w=in.readShort()/1000F,d=in.readShort()/1000F,h=in.readShort()/1000F;
     int c=in.readUnsignedByte(),g=in.readUnsignedByte();
     if(c>=COLORS.length||g>LIGHT_HAND||w<=0||d<=0||h<=0)throw new IOException("invalid clay cuboid "+i);
     result.add(new Cuboid(x,y,-z-d,w,h,d,COLORS[c],g,c>=7));
    }
    if(in.read()!=-1)throw new IOException("unexpected clay geometry trailing bytes");
    return List.copyOf(result);
   }
  }catch(IOException|IllegalArgumentException ex){throw new IllegalStateException("Cannot load Clay Ivanushka V1 geometry",ex);}
 }
 private ClayGeometry(){}
}
