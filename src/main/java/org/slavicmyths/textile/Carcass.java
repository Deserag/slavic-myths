package org.slavicmyths.textile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.syncher.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
import org.slavicmyths.husbandry.Husbandry;

public final class Carcass extends Entity {
    public enum Kind {COW,PIG,SHEEP,RABBIT,GOOSE,DUCK,DOMESTIC_GOAT,GENERIC}
    private static final EntityDataAccessor<Integer> VARIANT=SynchedEntityData.defineId(Carcass.class,EntityDataSerializers.INT);
    private int life=6000;private boolean burning,processed;
    private boolean storedLoot;
    private final List<ItemStack> contents=new ArrayList<>();
    private static final net.minecraft.tags.TagKey<Item> KNIVES=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,Textiles.id("butchering_knives"));
    private static final net.minecraft.tags.TagKey<Item> BONUS_DROPS=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,Textiles.id("carcass_bonus_drops"));
    public Carcass(EntityType<? extends Carcass> type,Level l){super(type,l);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(VARIANT,0);}
    public Kind kind(){return Kind.values()[Math.max(0,Math.min(Kind.values().length-1,entityData.get(VARIANT)))];}
    public void setup(Kind k,boolean fire){entityData.set(VARIANT,k.ordinal());burning=fire;refreshDimensions();}
    public void storeLoot(java.util.Collection<net.minecraft.world.entity.item.ItemEntity> drops){storedLoot=true;contents.clear();for(var drop:drops)if(!drop.getItem().isEmpty())contents.add(drop.getItem().copy());}
    public String textureKind(){return (kind()==Kind.GENERIC?Kind.COW:kind()).name().toLowerCase(java.util.Locale.ROOT);}
    public float visualScale(){return switch(kind()){case COW->1;case PIG->.9F;case SHEEP,DOMESTIC_GOAT->.8F;case GOOSE->.55F;case DUCK->.5F;case RABBIT->.35F;case GENERIC->.7F;};}
    @Override public EntityDimensions getDimensions(Pose pose){return getType().getDimensions().scale(visualScale());}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key==VARIANT)refreshDimensions();}
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean isPushable(){return false;}
    @Override public void push(Entity e){}
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource d,float amount){return false;}
    @Override public void tick(){super.tick();if(!level().isClientSide){if(!onGround())move(MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.08,0));if(--life<=0)finish(false);}}
    @Override public InteractionResult interact(Player p,InteractionHand hand){
        ItemStack tool=p.getItemInHand(hand);
        if(p.isSpectator()||processed||isRemoved())return InteractionResult.PASS;
        if(!tool.is(KNIVES)){
            var other=hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            if(p.getItemInHand(other).is(KNIVES)){hand=other;tool=p.getItemInHand(other);}
        }
        boolean knife=tool.is(KNIVES);
        if(!level().isClientSide){
            if(level() instanceof net.minecraft.server.level.ServerLevel server)server.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM,new ItemStack(Textiles.item("animal_fat"))),getX(),getY()+.15,getZ(),3,.1,.05,.1,.01);
            finish(knife);if(knife)tool.hurtAndBreak(1,p,LivingEntity.getSlotForHand(hand));p.playSound(knife?SoundEvents.SHEEP_SHEAR:SoundEvents.BUNDLE_DROP_CONTENTS,.55F,.85F);}
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    private void emit(ItemStack source,int count){
        if(getPersistentData().getBoolean("ButcherAccessoryBonus")&&(org.slavicmyths.content.accessories.PeacefulAccessories.loot(source)||source.is(net.minecraft.tags.ItemTags.WOOL)))count*=2;
        while(count>0){int part=Math.min(count,source.getMaxStackSize());spawnAtLocation(source.copyWithCount(part));count-=part;}
    }
    private void drop(Item item,int min,int max){emit(new ItemStack(item),min+random.nextInt(max-min+1));}
    public static boolean knifeBonus(ItemStack stack){return stack.has(net.minecraft.core.component.DataComponents.FOOD)||stack.is(net.minecraft.tags.ItemTags.WOOL)||stack.is(BONUS_DROPS);}
    private void chance(Item item,float probability){if(random.nextFloat()<probability)drop(item,1,1);}
    private void meat(Item raw,Item cooked,int min,int max){drop(burning?cooked:raw,min,max);}
    private void finish(boolean enhanced){
        if(processed||isRemoved())return;processed=true;
        if(storedLoot){
            for(var stack:contents)emit(stack,enhanced&&knifeBonus(stack)?CarcassHarvestRules.knifeYield(stack.getCount()):stack.getCount());
            contents.clear();
            if(enhanced&&kind()==Kind.DOMESTIC_GOAT)drop(Textiles.item("goat_hide"),1,1);
        }else switch(kind()){
            case COW->{meat(Items.BEEF,Items.COOKED_BEEF,enhanced?4:2,enhanced?6:4);drop(Items.LEATHER,enhanced?1:0,enhanced?3:2);}
            case PIG->meat(Items.PORKCHOP,Items.COOKED_PORKCHOP,enhanced?4:1,enhanced?6:3);
            case SHEEP->meat(Items.MUTTON,Items.COOKED_MUTTON,enhanced?3:1,enhanced?5:2);
            case RABBIT->{meat(Items.RABBIT,Items.COOKED_RABBIT,1,enhanced?2:1);if(enhanced)drop(Items.RABBIT_HIDE,1,1);else chance(Items.RABBIT_HIDE,.5F);}
            case GOOSE->{meat(Husbandry.RAW_GOOSE.get(),Husbandry.COOKED_GOOSE.get(),enhanced?2:1,enhanced?4:2);drop(Items.FEATHER,enhanced?1:0,enhanced?3:2);}
            case DUCK->{meat(Husbandry.RAW_DUCK.get(),Husbandry.COOKED_DUCK.get(),enhanced?2:1,enhanced?4:2);drop(Items.FEATHER,enhanced?1:0,enhanced?3:2);}
            case DOMESTIC_GOAT->{meat(Husbandry.RAW_GOAT.get(),Husbandry.COOKED_GOAT.get(),enhanced?3:1,enhanced?5:3);if(enhanced)drop(Textiles.item("goat_hide"),1,1);}
            case GENERIC->{}
        }
        if(enhanced){
            switch(kind()){
                case COW,SHEEP,DOMESTIC_GOAT->{drop(Textiles.item("animal_fat"),1,2);drop(Items.BONE,1,2);}
                case PIG->{drop(Textiles.item("animal_fat"),2,4);drop(Items.BONE,1,2);}
                case RABBIT->{chance(Textiles.item("animal_fat"),.25F);chance(Items.BONE,.5F);}
                case GOOSE->{drop(Textiles.item("animal_fat"),1,1);chance(Items.BONE,.5F);}
                case DUCK->{chance(Textiles.item("animal_fat"),.5F);chance(Items.BONE,.5F);}
                case GENERIC->{}
            }
        }
        discard();
    }
    @Override protected void addAdditionalSaveData(CompoundTag n){n.putInt("Variant",kind().ordinal());n.putBoolean("WasBurning",burning);n.putInt("RemainingLife",life);if(storedLoot){var rows=new ListTag();for(var stack:contents)rows.add(stack.save(registryAccess()));n.put("HarvestLoot",rows);}}
    @Override protected void readAdditionalSaveData(CompoundTag n){entityData.set(VARIANT,Math.max(0,Math.min(Kind.values().length-1,n.getInt("Variant"))));burning=n.getBoolean("WasBurning");life=n.contains("RemainingLife")?Math.max(0,Math.min(6000,n.getInt("RemainingLife"))):6000;storedLoot=n.contains("HarvestLoot");contents.clear();for(var row:n.getList("HarvestLoot",10))ItemStack.parse(registryAccess(),row).filter(s->!s.isEmpty()).ifPresent(contents::add);}
}
