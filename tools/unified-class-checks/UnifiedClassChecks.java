import java.util.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.client.ClassTreeLayout;
import org.slavicmyths.client.ClassInputRules;
import org.slavicmyths.client.ClassPathsLayout;
import org.slavicmyths.client.ClassTreeViewport;
import org.slavicmyths.rpg.classes.*;

/** Catalog and geometry verification, independent of Minecraft world loading. */
public final class UnifiedClassChecks {
    static int checks;
    static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
    static CompoundTag data(String base){
        var d=new CompoundTag();d.putString("Base",base);d.putInt("Level",1);d.put("Ranks",new CompoundTag());d.put("Cooldowns",new CompoundTag());
        switch(base){case "mage"->MageClasses.initialize(d);case "druzhinnik"->DruzhinnikClasses.initialize(d);case "okhotnik"->HunterClasses.initialize(d);}
        return d;
    }
    static void select(CompoundTag d,String id){
        switch(d.getString("Base")){case "mage"->MageClasses.select(d,MageClasses.ALL.get(id));case "druzhinnik"->DruzhinnikClasses.select(d,DruzhinnikClasses.ALL.get(id));case "okhotnik"->HunterClasses.select(d,HunterClasses.ALL.get(id));}
    }
    static final Path TEXTURES=Path.of("src/main/resources/assets/slavicmyths/textures/gui/classes");
    static final Map<String,BufferedImage> ART=new HashMap<>();
    static BufferedImage art(String file) throws Exception {var im=ART.get(file);if(im==null){im=ImageIO.read(TEXTURES.resolve(file+".png").toFile());check(im!=null,"Invalid PNG: "+file);ART.put(file,im);}return im;}
    static Set<Integer> tile(String file,int x,int y,int size,int w,int h)throws Exception{
        var im=art(file);check(im.getWidth()==w&&im.getHeight()==h,"Atlas size "+file);check(x+size<=w&&y+size<=h,"Atlas bounds "+file);
        var colors=new HashSet<Integer>();for(int j=y;j<y+size;j++)for(int i=x;i<x+size;i++){int v=im.getRGB(i,j);if((v>>>24)!=0)colors.add(v);}
        check(colors.size()>=2,"Empty texture "+file+" "+x+","+y);return colors;
    }
    static Map<String,String> locale(String lang)throws Exception{
        var m=new HashMap<String,String>();for(String ns:List.of("slavicmyths","slavicmyths_classes","slavicmyths_mage")){
            var json=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets",ns,"lang",lang+".json"))).getAsJsonObject();
            for(var e:json.entrySet())if(e.getValue().isJsonPrimitive())m.put(e.getKey(),e.getValue().getAsString());
        }return m;
    }
    public static void main(String[] args)throws Exception{
        check(ClassInputRules.activeSlot(true,0,0)==-1,"No matching binding");
        check(ClassInputRules.activeSlot(true,1,1)==0,"First chord dispatch");
        check(ClassInputRules.activeSlot(true,2,2)==1,"Second chord dispatch");
        check(ClassInputRules.activeSlot(true,3,2)==1,"Modified key takes precedence");
        check(ClassInputRules.activeSlot(true,3,3)==0,"Duplicate bindings dispatch at most one");
        check(ClassInputRules.activeSlot(true,4,4)==-1,"Disabled third slot");
        check(ClassInputRules.activeSlot(false,4,4)==2,"Legacy third slot");
        check(!ClassInputRules.conflict(true,false,false,false),"Plain hotbar and modified key coexist");
        check(!ClassInputRules.conflict(false,false,true,true),"Vanilla sprint/sneak modifier is not a conflict");
        check(ClassInputRules.conflict(true,true,false,false),"Identical binding is a conflict");
        check(ClassInputRules.conflict(false,false,true,false),"Other modifier-only action remains a conflict");
        check(ClassDefinitions.SELECTABLE_BASES.equals(List.of("druzhinnik","mage","okhotnik")),"Exactly three selectable paths");
        var ru=locale("ru_ru");var en=locale("en_us");
        for(var lang:List.of(ru,en))for(String key:List.of("skills_level_short","cast_empty","cast_cooldown","cast_conditions"))check(lang.containsKey("classes.slavicmyths."+key),"Class feedback localization: "+key);
        var ids=new HashSet<String>();var skillIds=new HashSet<String>();
        var artSignatures=new HashSet<Integer>();
        for(String base:ClassDefinitions.SELECTABLE_BASES){
            var d=data(base);var nodes=ClassCatalog.nodes(base);check(nodes.size()==31,"Catalog size "+base);check(ClassCatalog.current(d).id().equals(base),"Root "+base);
            var tree=ClassTreeLayout.create(base);check(tree.nodes().size()==31,"Complete tree "+base);
            var layout=new HashMap<String,ClassTreeLayout.Node>();for(var n:tree.nodes())check(layout.put(n.id(),n)==null,"Duplicate visual node");
            int[] tiers=new int[5];
            for(var n:nodes){
                check(ids.add(n.id()),"Duplicate class "+n.id());tiers[n.stage()-1]++;
                check(n.skills().size()==4,"Skill count "+n.id());
                check(n.skills().stream().map(ClassDefinitions.SKILLS::get).filter(s->s.kind()==ClassDefinitions.Kind.ACTIVE).count()==2,"Two active "+n.id());
                check(n.skills().stream().map(ClassDefinitions.SKILLS::get).filter(s->s.kind()==ClassDefinitions.Kind.PASSIVE).count()==2,"Two passive "+n.id());
                check(ru.containsKey("class.slavicmyths."+n.id())&&en.containsKey("class.slavicmyths."+n.id()),"Class localization "+n.id());
                check(layout.get(n.id()).parent().equals(n.parent()),"Parent layout "+n.id());
                if(n.stage()>1){var parent=ClassCatalog.node(d,n.parent());check(parent!=null&&parent.stage()+1==n.stage(),"Parent stage "+n.id());}
                select(d,n.id());check(ClassCatalog.current(d).id().equals(n.id()),"Class selection "+n.id());
                String[] slots={"Active0","Active1","Passive","Passive2"};
                for(int i=0;i<4;i++){String id=n.skills().get(i);check(skillIds.add(id),"Duplicate skill "+id);check(d.getString(slots[i]).isEmpty()&&d.getCompound("Ranks").getInt(id)==0,"Promotion must not auto-learn or equip "+id);check(ClassState.available(d,id),"Current node skill available "+id);check(ClassDefinitions.SKILLS.get(id).maxRank()==1,"Fixed rank "+id);for(var lang:List.of(ru,en)){check(lang.containsKey("classskill.slavicmyths."+id)&&lang.containsKey("classskill.slavicmyths."+id+".description"),"Skill localization "+id);}
                    if(base.equals("mage")){int idx=MageClasses.skillIconIndex(id);tile("mage_skill_atlas",idx%16*32,idx/16*32,32,512,256);}
                    else if(base.equals("okhotnik")){int idx=HunterClasses.skillIconIndex(id);tile("hunter_skills_atlas",idx%16*32,idx/16*32,32,512,256);}
                    else {int idx=DruzhinnikClasses.iconIndex(id);if(idx<4)tile(id,0,0,32,32,32);else tile("druzhinnik_skills_atlas",idx%16*32,idx/16*32,32,512,256);}
                }
                for(var ancestor:nodes)for(String id:ancestor.skills())check(ClassState.available(d,id)==ClassCatalog.onPath(d,ancestor.id()),"Ancestry gating "+id+" at "+n.id());
                check(!ClassCatalog.canAdvance(d,n.id(),true),"Repeat selection "+n.id());check(ClassCatalog.next(d).size()==(n.stage()==5?0:2),"Binary children "+n.id());
                for(var child:ClassCatalog.next(d)){d.putInt("Level",1);check(!ClassCatalog.canAdvance(d,child.id(),false),"Survival level gate");check(ClassCatalog.canAdvance(d,child.id(),true),"Creative bypass");d.putInt("Level",child.level());check(ClassCatalog.canAdvance(d,child.id(),false),"Survival allowed");}
                if(base.equals("mage")){int idx=MageClasses.classIconIndex(n.id());if(idx<15){tile("mage_class_atlas",idx%4*32,idx/4*32,32,128,128);var im=art("mage_class_atlas");check(artSignatures.add(Arrays.hashCode(im.getRGB(idx%4*32,idx/4*32,32,32,null,0,32))),"Duplicate mage art");}else tile(n.id(),0,0,64,64,64);}
                else if(base.equals("okhotnik")){int idx=HunterClasses.classIconIndex(n.id());tile("hunter_atlas",idx%8*32,idx/8*32,32,256,128);}
            }
            check(Arrays.equals(tiers,new int[]{1,2,4,8,16}),"Tier widths "+base);
            for(int[] res:new int[][]{{1280,720},{1649,928},{1920,1080}})for(int scale:new int[]{2,3,4}){
                int width=(int)Math.ceil(res[0]/(double)scale),height=(int)Math.ceil(res[1]/(double)scale);
                var skills=ClassPathsLayout.create(width,height,true);check(!skills.list().overlaps(skills.details()),"Skill catalog separation");
                for(int r=0;r<skills.rowCount();r++)for(int col=0;col<4;col++){var hit=skills.icon(r,col);check(hit.x()>=skills.list().x()&&hit.right()<=skills.list().right(),"Skill icon horizontal bounds");check(hit.bottom()<=skills.list().bottom(),"Skill icon vertical bounds");}
                for(int j=0;j<4;j++)check(!ClassPathsLayout.slot(width,height,j).overlaps(skills.list())&&!ClassPathsLayout.slot(width,height,j).overlaps(skills.details()),"Skill slots separate from content");
                var canvas=ClassTreeViewport.canvas(width,height,false);var dock=ClassTreeViewport.inspector(width,height);var narrow=ClassTreeViewport.canvas(width,height,true);
                check(!dock.overlaps(narrow)&&dock.bottom()<=height-46&&dock.y()>=68,"Inspector separation");
                var camera=new ClassTreeViewport();camera.resize(canvas);camera.overview(tree);
                for(var n:tree.nodes()){var r=camera.node(n);check(r.x()>=canvas.x()&&r.right()<=canvas.right()&&r.y()>=canvas.y()&&r.bottom()<=canvas.bottom(),"Fit "+n.id());check(camera.hit(tree,r.x()+r.width()/2.0,r.y()+r.height()/2.0).equals(n.id()),"Exact hit "+n.id());}
                camera.resize(narrow);camera.fit(tree);check(camera.hit(tree,dock.x()+2,dock.y()+2).isEmpty(),"Inspector ignores tree hit");
                double x=narrow.x()+narrow.width()*.4,y=narrow.y()+narrow.height()*.5,wx=camera.worldX(x),wy=camera.worldY(y);camera.zoom(x,y,5);check(Math.abs(camera.worldX(x)-wx)<1e-8&&Math.abs(camera.worldY(y)-wy)<1e-8,"Zoom anchor");
                for(int i:new int[]{0,1,3,4}){var r=ClassTreeViewport.mageSlot(width,height,i);check(!r.overlaps(canvas)&&!r.overlaps(dock),"Quickbar separation");}
            }
        }
        check(ids.size()==93&&skillIds.size()==372,"Unified totals");
        System.out.println("PASS unified class checks: "+checks+" checks; 93 classes; 372 skills; 27 resolution/scale/path combinations");
    }
}
