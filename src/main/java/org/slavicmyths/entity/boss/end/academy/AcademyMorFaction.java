package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
public final class AcademyMorFaction {
    public static final TagKey<EntityType<?>> MEMBERS=TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_mor_faction"));
    public static boolean member(Entity e){return e!=null&&!org.slavicmyths.content.weapons.academy.AcademyRewardSummons.owned(e)&&(e.getType().is(MEMBERS)||e instanceof PrimordialMor||e instanceof MorStudent||e instanceof Magister||e instanceof Mentor||e instanceof MentorSupport||e instanceof Bookworm||e instanceof ArchiveBook||e instanceof Archalchemist||e instanceof DreamEater||e instanceof DreamMirror||e instanceof VoidArchitect||e.getTags().contains("slavicmyths_archalchemist_experiment"));}
    public static boolean enemy(LivingEntity e){return e!=null&&e.isAlive()&&!e.isSpectator()&&!(e instanceof Player p&&p.isCreative())&&!member(e);}
    private AcademyMorFaction(){}
}
