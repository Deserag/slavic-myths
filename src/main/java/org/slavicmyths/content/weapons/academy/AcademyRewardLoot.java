package org.slavicmyths.content.weapons.academy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.slavicmyths.entity.boss.end.academy.*;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyRewardLoot {
 @SubscribeEvent public static void drop(LivingDropsEvent e){
  var b=e.getEntity();if(b.level().isClientSide||b.isAlive()||!b.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
  var p=e.getSource().getEntity() instanceof ServerPlayer direct?direct:b.getKillCredit() instanceof ServerPlayer credited?credited:null;
  if(p==null||!p.isAlive()||p.isCreative()||p.isSpectator()||p instanceof FakePlayer||p.level()!=b.level())return;
  if(!AcademyVictory.claim(b,p))return;
  if(b instanceof PrimordialMor){for(var item:AcademyRewards.armor())add(e,new ItemStack(item));if(b.getRandom().nextInt(100)<org.slavicmyths.content.runes.end.EndRuneRules.MOR_DROP)add(e,new ItemStack(org.slavicmyths.content.runes.end.EndRunes.item("primordial_mor_v")));return;}
  var spec=b instanceof DreamEater?AcademyWeaponSpec.DREAM:b instanceof Magister?AcademyWeaponSpec.REALITY:b instanceof Mentor?AcademyWeaponSpec.MENTOR:b instanceof Bookworm?AcademyWeaponSpec.ARCHIVE:b instanceof Archalchemist?AcademyWeaponSpec.ALCHEMY:b instanceof VoidArchitect?AcademyWeaponSpec.RING:null;
  if(spec!=null){
   add(e,new ItemStack(AcademyRewards.item(spec)));
   String seal=b instanceof DreamEater?"dream":b instanceof Magister?"reality":b instanceof Mentor?"mentor":b instanceof Bookworm?"archive":b instanceof Archalchemist?"alchemy":"architect";
   add(e,new ItemStack(org.slavicmyths.content.armor.end.EndArmor.seal(seal),2));
  }
 }
 private static void add(LivingDropsEvent e,ItemStack stack){var b=e.getEntity();var drop=new ItemEntity(b.level(),b.getX(),b.getY()+.8,b.getZ(),stack);drop.setDefaultPickUpDelay();e.getDrops().add(drop);}
 private AcademyRewardLoot(){}
}
