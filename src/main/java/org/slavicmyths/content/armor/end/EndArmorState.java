package org.slavicmyths.content.armor.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;

public final class EndArmorState {
    public static final String SHIELD="EndLordShield",CHARGE="EndLordCharge",STEP="EndLordStep",RESCUE="EndWandererRescue",CLOCK="EndArmorClock";
    static long now(ServerPlayer p){return p.getServer().overworld().getGameTime();}
    static CompoundTag data(ServerPlayer p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var saved=root.getCompound(Player.PERSISTED_NBT_TAG);
        if(!saved.contains("EndArmor",10))saved.put("EndArmor",new CompoundTag());
        return saved.getCompound("EndArmor");
    }
    static float shield(ServerPlayer p){
        var d=data(p);
        if(!d.contains(SHIELD))d.putFloat(SHIELD,EndArmorDefinition.SHIELD_MAX);
        return Math.max(0,Math.min(EndArmorDefinition.SHIELD_MAX,d.getFloat(SHIELD)));
    }
    static boolean safe(ServerPlayer p,Vec3 at){
        var w=p.serverLevel();var box=p.getBoundingBox().move(at.subtract(p.position()));BlockPos floor=BlockPos.containing(at.x,at.y-.08,at.z);
        return floor.getY()>=w.getMinBuildHeight()&&at.y+2<w.getMaxBuildHeight()&&w.getWorldBorder().isWithinBounds(box)
            &&w.hasChunkAt(floor)&&w.getBlockState(floor).isFaceSturdy(w,floor,Direction.UP)
            &&w.getFluidState(floor).isEmpty()&&w.getFluidState(BlockPos.containing(at)).isEmpty()&&w.noCollision(p,box);
    }
    static void remember(ServerPlayer p){
        if(!p.onGround()||p.isPassenger()||!safe(p,p.position()))return;
        var d=data(p);d.putString("SafeDimension",p.level().dimension().location().toString());
        d.putDouble("SafeX",p.getX());d.putDouble("SafeY",p.getY());d.putDouble("SafeZ",p.getZ());
    }
    static Vec3 anchor(ServerPlayer p){
        var d=data(p);
        if(!p.level().dimension().location().toString().equals(d.getString("SafeDimension"))||!d.contains("SafeY"))return null;
        Vec3 at=new Vec3(d.getDouble("SafeX"),d.getDouble("SafeY"),d.getDouble("SafeZ"));
        if(!Double.isFinite(at.x)||!Double.isFinite(at.y)||!Double.isFinite(at.z))return null;
        // The last safe island can be outside the current view distance.
        p.serverLevel().getChunkAt(BlockPos.containing(at));
        if(safe(p,at))return at;
        for(int r=1;r<=4;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
            if(Math.max(Math.abs(x),Math.abs(z))!=r)continue;
            for(int y=-2;y<=3;y++){Vec3 v=at.add(x,y,z);if(safe(p,v))return v;}
        }
        return null;
    }
    static void sync(ServerPlayer p){
        var d=data(p);
        for(var slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}){
            ItemStack stack=p.getItemBySlot(slot);if(!(stack.getItem() instanceof EndArmor.Piece))continue;
            var t=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();var before=t.copy();
            if(slot==EquipmentSlot.HEAD)t.putFloat(SHIELD,EndArmor.worn(p,EndArmorDefinition.LORD,slot)?shield(p):0);
            if(slot==EquipmentSlot.CHEST){t.putInt(CHARGE,d.getInt(CHARGE));t.putLong(STEP,d.getLong(STEP));t.putLong(RESCUE,d.getLong(RESCUE));}
            t.putLong(CLOCK,now(p)-p.level().getGameTime());
            if(!before.equals(t))stack.set(DataComponents.CUSTOM_DATA,CustomData.of(t));
        }
    }
    private EndArmorState(){}
}
