package org.slavicmyths.verify;

import java.util.UUID;
import org.slavicmyths.entity.boss.sisters.combat.ViyGazeHistory;

public final class ViyGazeHistoryOffline {
 private static int checks;
 private static void need(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
 public static void main(String[] args){
  UUID id=new UUID(1,2),other=new UUID(3,4);int[] hits={0};Runnable curse=()->hits[0]++;ViyGazeHistory g=new ViyGazeHistory();
  for(int i=1;i<=39;i++)g.observe(id,i,()->false,()->true,curse);need(hits[0]==0,"39 continuous ticks");g.observe(id,40,()->false,()->true,curse);need(hits[0]==1,"40th tick");
  for(int i=41;i<=79;i++)g.observe(id,i,()->false,()->true,curse);g.observe(id,80,()->true,()->{throw new AssertionError("held must skip look");},curse);need(hits[0]==1,"held skips look");g.observe(other,80,()->false,()->true,curse);need(hits[0]==1,"independent UUID");g.observe(id,81,()->false,()->true,curse);need(hits[0]==2,"held contact retains prior count");
  ViyGazeHistory glances=new ViyGazeHistory();hits[0]=0;long now=100;for(int i=0;i<10;i++){for(int k=0;k<3;k++)glances.observe(id,now++,()->false,()->true,curse);for(int k=0;k<3;k++)glances.observe(id,now++,()->false,()->false,curse);need(hits[0]==(i==9?1:0),"glance threshold "+i);}
  ViyGazeHistory shortLooks=new ViyGazeHistory();hits[0]=0;for(int i=0;i<12;i++){for(int k=0;k<2;k++)shortLooks.observe(id,now++,()->false,()->true,curse);for(int k=0;k<3;k++)shortLooks.observe(id,now++,()->false,()->false,curse);}need(hits[0]==0,"two ticks are not a glance");
  ViyGazeHistory expiry=new ViyGazeHistory();for(int i=0;i<9;i++){for(int k=0;k<3;k++)expiry.observe(id,now++,()->false,()->true,curse);for(int k=0;k<3;k++)expiry.observe(id,now++,()->false,()->false,curse);}now+=3601;for(int k=0;k<3;k++)expiry.observe(id,now++,()->false,()->true,curse);for(int k=0;k<3;k++)expiry.observe(id,now++,()->false,()->false,curse);need(hits[0]==0,"old glances expire");
  ViyGazeHistory pruned=new ViyGazeHistory();for(int i=1;i<40;i++)pruned.observe(id,i,()->false,()->true,curse);pruned.prune(3700);pruned.observe(id,3701,()->false,()->true,curse);need(hits[0]==0,"stale contact ledger pruned");
  System.out.println("PASS Viy gaze timing, glance expiry and held-player lazy guards "+checks+" assertions");
 }
}
