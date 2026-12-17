package org.slavicmyths.perfqa;
import java.nio.file.*;
import java.util.*;
import java.lang.management.ManagementFactory;
import com.google.gson.Gson;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class WeaponLoadClientQa {
    static final String PROPERTY="slavicmyths.mpweaponload";
    static final List<Double> intervals=new ArrayList<>();
    static final List<Integer> particles=new ArrayList<>();
    static final Gson JSON=new Gson();
    static String active="idle", ready="";
    static long last,first,heapStart,gcStart;
    static boolean joined,configured;
    static int frames;
    static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(x->Math.max(0,x.getCollectionTime())).sum();}
    static void write(Path path,String value)throws Exception{var tmp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(tmp,value);Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
    static void finish(Path dir,String name)throws Exception{
        require(intervals.size()>0,"No actual rendered frame intervals "+active);
        var a=intervals.stream().mapToDouble(Double::doubleValue).sorted().toArray();var row=new LinkedHashMap<String,Object>();
        double duration=(last-first)/1e9;
        row.put("phase",active);row.put("client",name);row.put("intervals",a.length);row.put("seconds",duration);row.put("fps",a.length/duration);row.put("p95_frame_ms",a[(int)Math.ceil(a.length*.95)-1]);row.put("p99_frame_ms",a[(int)Math.ceil(a.length*.99)-1]);row.put("max_frame_ms",a[a.length-1]);row.put("particle_samples",particles.size());row.put("particles_peak_sampled",particles.stream().mapToInt(Integer::intValue).max().orElse(0));row.put("heap_start_bytes",heapStart);row.put("heap_end_bytes",heap());row.put("gc_ms",gc()-gcStart);
        write(dir.resolve("frames-"+active+"-"+name+".json"),JSON.toJson(row));System.out.println("WEAPON_LOAD_CLIENT "+JSON.toJson(row));
    }
    static void require(boolean ok,String msg){if(!ok)throw new IllegalStateException(msg);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty(PROPERTY);if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        if(!configured){mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(120);mc.options.enableVsync().set(false);mc.options.renderDistance().set(2);mc.options.hideGui=false;mc.options.setCameraType(CameraType.FIRST_PERSON);configured=true;}
        if(joined&&(mc.screen instanceof DisconnectedScreen||Files.isRegularFile(dir.resolve("server-result.json")))){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null||mc.screen!=null)return;
        joined=true;String name=mc.getUser().getName();
        var req=dir.resolve("request.txt");
        if(Files.isRegularFile(req)){
            var fields=Files.readString(req).split("\\|",-1);
            if(fields.length==3&&!ready.equals(fields[0])&&BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(fields[name.equals("QaPlayerA")?1:2])){
                ready=fields[0];write(dir.resolve("ready-"+ready+"-"+name+".txt"),mc.player.getUUID().toString());
            }
        }
        var measure=dir.resolve("measure.txt");if(!Files.isRegularFile(measure))return;
        String next=Files.readString(measure).trim();
        if(next.equals(active))return;
        if(!active.equals("idle"))finish(dir,name);
        active=next;intervals.clear();particles.clear();last=0;first=0;frames=0;heapStart=heap();gcStart=gc();
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){
        if(System.getProperty(PROPERTY)==null||active.equals("idle"))return;
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.screen!=null||mc.getOverlay()!=null)return;
        long now=System.nanoTime();if(last!=0)intervals.add((now-last)/1e6);else first=now;last=now;
        if(++frames%20==0)particles.add(Integer.parseInt(mc.particleEngine.countParticles()));
    }
}
