package org.slavicmyths.badlands.temple;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slavicmyths.commands.CommandTree;
public final class BasiliskTempleCommands {
    public static void register(CommandTree tree){
        var generate=Commands.literal("generate").executes(c->generate(c.getSource(),c.getSource().getLevel().random.nextLong()))
            .then(Commands.argument("seed",LongArgumentType.longArg()).executes(c->generate(c.getSource(),LongArgumentType.getLong(c,"seed"))));
        tree.add(Commands.literal("slavicmyths").then(Commands.literal("dev").requires(s->s.hasPermission(2)).then(Commands.literal("basilisk_temple").then(generate))));
    }
    private static int generate(CommandSourceStack s,long seed){
        var w=s.getLevel();var at=BlockPos.containing(s.getPosition());
        int surface=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at.getX(),at.getZ());
        int y=Math.max(w.getMinBuildHeight()+1,Math.min(surface-1,w.getMaxBuildHeight()-BasiliskTemplePlan.H));
        var origin=new BlockPos(at.getX(),y,at.getZ()+29);
        if(!BasiliskTempleBuild.start(w,origin,seed,spawned->s.sendSuccess(()->(spawned?Component.translatableWithFallback("commands.slavicmyths.temple.complete","Храм Василиска построен. Босс появился."):Component.translatableWithFallback("commands.slavicmyths.temple.await","Храм Василиска построен. Босс ожидает игрока в режиме выживания; проверьте сложность.")),true))){
            s.sendFailure(Component.translatableWithFallback("commands.slavicmyths.temple.conflict","Генерация храма уже выполняется, пересекает существующий храм или выходит за границы мира."));return 0;
        }
        s.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.temple.start","Начата генерация храма Василиска (60×60). Сид: %s; центр: %s. Не заходите в зону строительства.",seed,origin.toShortString()),true);return 1;
    }
    private BasiliskTempleCommands(){}
}
