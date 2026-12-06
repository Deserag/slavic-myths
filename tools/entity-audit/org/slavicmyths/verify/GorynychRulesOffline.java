package org.slavicmyths.verify;

import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules;
import org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose;

/** Actual current production baseline, not the historical 3600 HP balance. */
public final class GorynychRulesOffline {
 private static int checks;
 private static void need(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
 public static void main(String[] args){
  need(GorynychRules.HP==2800&&GorynychRules.TRANSFORM_HP==1500&&GorynychRules.FLOOR==75,"current production balance");
  for(int state=0;state<=6;state++)for(float hp:new float[]{180,360,1800,3600}){CompoundTag tag=new CompoundTag();tag.putInt("State",state);tag.putFloat("HP",hp);tag.putInt("Clean",5);need(GorynychRules.migrate(tag,"HP","State"),"migration first call");float migrated=tag.getFloat("HP");need(migrated>=75&&migrated<=2800,"bounded logical health");need(state!=4&&state!=5||migrated==75,"exhausted or cleansing floor");need(state!=6||migrated==2800,"purified health");need(!GorynychRules.migrate(tag,"HP","State")&&tag.getFloat("HP")==migrated&&tag.getInt("Clean")==5&&tag.getInt("State")==state,"idempotence and state identity");}
  for(int mask=0;mask<8;mask++)for(int head=-1;head<=3;head++){int expected=head>=0&&head<3?mask|1<<head:mask;need(GorynychRules.clean(mask,head)==expected,"clean bits");for(int state=0;state<=6;state++)need(GorynychRules.canClean(state,mask,head)==((state==4||state==5)&&head>=0&&head<3&&(mask&1<<head)==0),"clean eligibility");}
  for(float hp:new float[]{75,1500,2800})for(float damage:new float[]{-1,0,1,100,Float.MAX_VALUE})need(GorynychRules.remaining(hp,damage)==Math.max(75,hp-Math.max(0,damage)),"nonlethal damage");
  for(int head=0;head<3;head++)for(int action=0;action<=4;action++)for(int age=0;age<65;age++){var v=GorynychPose.offset(head,15,12,8,age,false,false,false,action,age);need(Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z),"finite authored pose");need(v.equals(org.slavicmyths.gorynych.GorynychPose.offset(head,15,12,8,age,false,false,false,action,age)),"legacy pose delegates");need(GorynychPose.contact(action,age)==((action==1||action==2)&&age>=30&&age<=34),"contact window");}
  System.out.println("PASS Gorynych current balance, NBT migration and shared pose "+checks+" assertions");
 }
}
