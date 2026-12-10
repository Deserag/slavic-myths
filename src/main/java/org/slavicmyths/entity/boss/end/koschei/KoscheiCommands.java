package org.slavicmyths.entity.boss.end.koschei;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
public final class KoscheiCommands {
    public static int spawn(CommandSourceStack source){return spawn(source,1);}
    public static int spawn(CommandSourceStack source,int phase){
        var w=source.getLevel();var p=source.getPosition();var e=KoscheiContent.TYPE.get().create(w);
        if(e==null)return 0;
        e.moveTo(p.x,p.y,p.z,source.getRotation().y,0);e.bind(BlockPos.containing(p));e.previewPhase(phase);
        if(!w.noCollision(e,e.getBoundingBox())||!w.addFreshEntity(e)){source.sendFailure(Component.literal("Нет свободного места для Кощея."));return 0;}
        source.sendSuccess(()->Component.literal("Кощей создан на тестовой арене: "+e.arena().toShortString()),true);return 1;
    }
    /** Called only after successful one-time manual castle generation. */
    public static boolean spawnAtCastle(net.minecraft.server.level.ServerLevel w,BlockPos center){
        var e=KoscheiContent.TYPE.get().create(w);if(e==null)return false;
        Vec3 p=Vec3.atBottomCenterOf(center).add(0,.125,0);e.moveTo(p.x,p.y,p.z,0,0);e.bind(center);
        return w.hasChunkAt(center)&&w.noCollision(e,e.getBoundingBox())&&w.addFreshEntity(e);
    }
    private KoscheiCommands(){}
}
