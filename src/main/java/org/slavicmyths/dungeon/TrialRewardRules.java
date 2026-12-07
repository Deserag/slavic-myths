package org.slavicmyths.dungeon;
import java.util.*;
import java.util.random.RandomGenerator;
public final class TrialRewardRules {
 public enum Key { NORMAL, UNCOMMON, LEGENDARY }
 public enum Enemy { NORMAL, ROAMING, ROOM, FLOOR, FINAL }
 public enum Rank { UNCOMMON, RARE, LEGENDARY }
 public enum Source { CASKET, BOSS, CRAFT }
 public record Reward(String id,Rank rank,Source source) {}
 private static final double[][] BASE={{.05,0,0},{.50,.15,0},{.75,.30,0},{1,.60,.15},{1,1,1}};
 private static final int[][] COUNTS={{65,30,5},{35,45,20},{15,45,40}};
 private static final int[][] RANKS={{80,18,2},{55,37,8},{30,50,20}};
 private static final int[] SOURCES={85,10,5};
 public static double boost(int looting,double luck){return Math.min(2.5,1+.25*Math.max(0,looting)+.05*Math.max(0,luck));}
 public static double chance(Enemy enemy,Key key,int looting,double luck){double b=BASE[enemy.ordinal()][key.ordinal()];return b==0||b==1?b:Math.min(.95,b*boost(looting,luck));}
 public static double extraLegendary(int looting,double luck){return .05*boost(looting,luck);}
 public static List<Key> keys(Enemy enemy,int looting,double luck,RandomGenerator random){
  List<Key> result=new ArrayList<>();for(Key key:Key.values())if(random.nextDouble()<chance(enemy,key,looting,luck))result.add(key);
  if(enemy==Enemy.FINAL&&random.nextDouble()<extraLegendary(looting,luck))result.add(Key.LEGENDARY);return List.copyOf(result);
 }
 private static int choose(int[] weights,RandomGenerator random){int sum=Arrays.stream(weights).sum();if(sum<=0)return -1;int draw=random.nextInt(sum);for(int i=0;i<weights.length;i++){draw-=weights[i];if(draw<0)return i;}throw new AssertionError();}
 public static List<Reward> casket(Key tier,List<Reward> pool,double luck,RandomGenerator random){
  List<Reward> remaining=new ArrayList<>(pool),result=new ArrayList<>();int[] counts=COUNTS[tier.ordinal()].clone();int bonus=(int)Math.min(10,Math.max(0,luck)*2);counts[0]-=bonus;counts[2]+=bonus;
  int count=1+choose(counts,random);
  for(int i=0;i<count&&!remaining.isEmpty();i++){
   int[] ranks=RANKS[tier.ordinal()].clone();int shift=Math.min(ranks[0],bonus);ranks[0]-=shift;ranks[2]+=shift;
   for(Rank rank:Rank.values())if(remaining.stream().noneMatch(r->r.rank()==rank))ranks[rank.ordinal()]=0;
   int roll=choose(ranks,random);if(roll<0)break;Rank rank=Rank.values()[roll];int[] sources=SOURCES.clone();
   for(Source source:Source.values())if(remaining.stream().noneMatch(r->r.rank()==rank&&r.source()==source))sources[source.ordinal()]=0;
   Source source=Source.values()[choose(sources,random)];var choices=remaining.stream().filter(r->r.rank()==rank&&r.source()==source).toList();
   Reward item=choices.get(random.nextInt(choices.size()));result.add(item);remaining.removeIf(r->r.id().equals(item.id())||item.rank()==Rank.LEGENDARY&&r.rank()==Rank.LEGENDARY);
  }return List.copyOf(result);
 }
 private TrialRewardRules(){}
}
