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
        int y=Math.max(w.getMinBuildHeight()+12,Math.min(surface-1,w.getMaxBuildHeight()-BasiliskTemplePlan.H));
        var origin=new BlockPos(at.getX(),y,at.getZ()+29);
        if(!BasiliskTempleBuild.start(w,origin,seed,spawned->s.sendSuccess(()->Component.literal("Basilisk temple complete. Boss: "+(spawned?"spawned":"awaits survival player; check difficulty")),true))){
            s.sendFailure(Component.literal("Temple generation already running, overlaps an existing temple, or exceeds world bounds."));return 0;
        }
        s.sendSuccess(()->Component.literal("Basilisk temple queued: 60x60; seed "+seed+"; center "+origin.toShortString()+". Keep clear of the construction area."),true);return 1;
    }
    private BasiliskTempleCommands(){}
}
