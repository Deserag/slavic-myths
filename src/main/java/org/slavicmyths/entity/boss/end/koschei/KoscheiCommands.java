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
    private KoscheiCommands(){}
}
