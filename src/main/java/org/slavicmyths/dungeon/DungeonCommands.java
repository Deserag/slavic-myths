package org.slavicmyths.dungeon;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slavicmyths.commands.CommandTree;

public final class DungeonCommands {
    public static void register(CommandTree tree){
        var generate = Commands.literal("generate")
            .then(region("desert", false))
            .then(region("badlands", true))
            .then(org.slavicmyths.badlands.mine.MountainMineCommands.command());
        var dungeon = Commands.literal("dungeon").then(generate)
            .then(Commands.literal("info").executes(c->info(c.getSource())));
        var dev = Commands.literal("dev").requires(s -> s.hasPermission(2)).then(dungeon);
        tree.add(Commands.literal("slavicmyths").then(dev));
    }
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> region(String name,boolean badlands){
        return Commands.literal(name)
            .executes(c->generate(c.getSource(),4,c.getSource().getLevel().random.nextLong(),badlands))
            .then(Commands.argument("floors",IntegerArgumentType.integer(3,5))
                .executes(c->generate(c.getSource(),IntegerArgumentType.getInteger(c,"floors"),c.getSource().getLevel().random.nextLong(),badlands))
                .then(Commands.argument("seed",LongArgumentType.longArg())
                    .executes(c->generate(c.getSource(),IntegerArgumentType.getInteger(c,"floors"),LongArgumentType.getLong(c,"seed"),badlands))));
    }
    private static int generate(CommandSourceStack source,int floors,long seed,boolean badlands){
        ServerLevel world=source.getLevel();
        BlockPos at=BlockPos.containing(source.getPosition());
        try{
            DungeonPlan plan=DungeonPlan.create(seed,floors,badlands);
            int surface=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at.getX(),at.getZ());
            int y=plan.anchorY(surface,world.getMinBuildHeight(),world.getMaxBuildHeight());
            var entrance=plan.entrance();
            BlockPos origin=new BlockPos(at.getX()-entrance.x(),y,at.getZ()-entrance.z());
            BlockPos well=new BlockPos(at.getX(),Math.max(surface,y+plan.top()+4),at.getZ());
            int expected=plan.expectedBosses();
            if(!DungeonBuild.start(world,origin,plan,surface,spawned->source.sendSuccess(()->(spawned<expected?Component.translatableWithFallback("commands.slavicmyths.dungeon.partial","Подземелье построено. Боссы: %s/%s (проверьте сложность и свободное место на аренах).",spawned,expected):Component.translatableWithFallback("commands.slavicmyths.dungeon.complete","Подземелье построено. Боссы: %s/%s.",spawned,expected)),true),badlands)){
                source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.dungeon.conflict","Генерация подземелья уже выполняется или участок выходит за границы мира."));return 0;
            }
            source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.dungeon.start","Начата генерация подземелья (%s). Этажей: %s; сид: %s; %s; колодец: %s; начало: %s.",(badlands?Component.translatableWithFallback("commands.slavicmyths.region.badlands","Пустоши"):Component.translatableWithFallback("commands.slavicmyths.region.desert","Пустыня")),floors,seed,(y<surface?Component.translatableWithFallback("commands.slavicmyths.placement.underground","под землёй"):Component.translatableWithFallback("commands.slavicmyths.placement.above","над землёй")),well.toShortString(),origin.toShortString()),true);
            for(var floor:plan.floors){
                source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.dungeon.floor","Этаж %s. Боссы: %s",floor.index()+1,String.join(", ",floor.bosses())),false);
            }
            return 1;
        }catch(IllegalArgumentException|IllegalStateException ex){source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.dungeon.error","Ошибка генерации подземелья: %s",String.valueOf(ex.getMessage())));return 0;}
    }
    private static int info(CommandSourceStack source){
        var lines=DungeonRecords.get(source.getLevel()).describe(BlockPos.containing(source.getPosition()));
        if(lines.isEmpty()){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.dungeon.not_found","В этой точке нет сохранённого подземелья испытаний. Войдите в одно из его помещений."));
            return 0;
        }
        for(String line:lines)source.sendSuccess(()->Component.literal(line),false);
        return 1;
    }
    private DungeonCommands(){}
}
