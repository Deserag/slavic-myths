package org.slavicmyths.quest185;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.slavicmyths.quest185.Quest185Sessions.Session;

/** Existing recipient-only dialogue projection. Sound cues and session mutation stay native. */
final class Quest185SessionView {
    private Quest185SessionView() {}

    record Projection(CompoundTag data, boolean hasLines) {}

    static List<String> lines(Session s){var result=new ArrayList<String>();if(s.kind.equals("eye")){result.add("early.0");result.add("early.1");result.add("early.2");result.add("early.3");if((s.mask&2)!=0)result.add("early.cat");if((s.mask&4)!=0)result.add("early.wolf");}else if(s.kind.equals("earth_reward")){result.add("early.reward");}else if(s.kind.equals("lesson_offer")||s.kind.equals("lesson")){result.add("early.lesson");}else if(s.kind.equals("wolfquest")){result.add("wolf."+s.ritual);}else if(s.kind.equals("intro")){result.add("intro.0");result.add("intro.1");if((s.mask&2)!=0)result.add("intro.cat");if((s.mask&4)!=0)result.add("intro.wolf");result.add("intro.4");result.add("intro.choice");result.add("intro.end");}else if(s.kind.equals("warning")){result.add("warning.yaga");if((s.mask&2)!=0)result.add("warning.cat");if((s.mask&4)!=0)result.add("warning.wolf");}else if(s.kind.equals("ritual")){result.add(s.ritual==0?"q1.claimed":s.ritual==3?"horn.already":"ritual."+s.ritual);if(s.ritual==1&&(s.mask&2)!=0)result.add("ritual.cat");if(s.ritual==2&&(s.mask&4)!=0)result.add("ritual.wolf");if(s.ritual==5)result.add("ritual.end");if(s.ritual==1)result.add("q3.offer");if(s.ritual==2)result.add("q4.offer");}return result;}

    static Projection project(ServerPlayer p, Session s) {
        var n=Quest185Story.snapshot(p);n.putUUID("Token",s.token);n.putString("Kind",s.kind);n.putInt("Sequence",s.sequence);n.putInt("Page",s.page);n.putInt("Mask",s.mask);n.putInt("Ritual",s.ritual);n.putLong("Wait",Math.max(0,s.due-Quest185Story.now(p)));if(s.door!=null)n.putLong("Door",s.door.asLong());var l=lines(s);if(!l.isEmpty()){String line=l.get(Math.clamp(s.page,0,l.size()-1));if(line.equals("intro.0")&&Quest185Story.yagaTrust(p)<2)line="intro.cautious";n.putString("Line","quest185.dialogue."+line);n.putString("Speaker",line.contains("cat")?"bayun":line.contains("wolf")?"wolf":"yaga");n.putBoolean("Last",s.page>=l.size()-1);}if(s.kind.equals("invite"))n.putString("Inviter",Quest185Story.data(p).getString("Inviter"));
        return new Projection(n, !l.isEmpty());
    }
}
