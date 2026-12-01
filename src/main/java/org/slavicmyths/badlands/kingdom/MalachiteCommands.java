package org.slavicmyths.badlands.kingdom;

import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static org.slavicmyths.badlands.kingdom.MalachitePlan.*;

@EventBusSubscriber(modid="slavicmyths")
public final class MalachiteCommands {
    private static final Map<ServerLevel,Job> JOBS=new IdentityHashMap<>();
    @SubscribeEvent public static void register(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("slavicmyths").then(Commands.literal("dev").requires(s->s.hasPermission(2))
            .then(Commands.literal("malachite_kingdom")
                .then(Commands.literal("generate").executes(c->start(c.getSource())))
                .then(Commands.literal("status").executes(c->status(c.getSource())))
                .then(Commands.literal("cancel").executes(c->cancel(c.getSource()))))));
    }
    private static int start(CommandSourceStack s){
        var w=s.getLevel();var o=BlockPos.containing(s.getPosition()).offset(-W/2,-1,8);
        if(JOBS.containsKey(w)||o.getY()<w.getMinBuildHeight()+1||o.getY()+H>=w.getMaxBuildHeight()
            ||!w.getWorldBorder().isWithinBounds(o.offset(-RING,0,-RING))
            ||!w.getWorldBorder().isWithinBounds(o.offset(W+RING-1,0,D+RING-1))
            ||MalachitePopulation.get(w).overlaps(o)){
            s.sendFailure(Component.translatableWithFallback("commands.slavicmyths.kingdom.conflict","Генерация царства уже выполняется, участок выходит за границы мира или пересекает существующее царство."));return 0;
        }
        try{JOBS.put(w,new Job(w,s,o));}catch(RuntimeException ex){s.sendFailure(Component.translatableWithFallback("commands.slavicmyths.kingdom.load_error","Не удалось загрузить царство: %s",String.valueOf(ex.getMessage())));return 0;}
        s.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.kingdom.start","Начата генерация Малахитового царства: %s. Изменяется ландшафт 212×184 блока. Только для тестового мира. Не заходите в зону строительства.",o.toShortString()),true);
        return 1;
    }
    private static int status(CommandSourceStack s){
        var job=JOBS.get(s.getLevel());s.sendSuccess(()->(job==null?Component.translatableWithFallback("commands.slavicmyths.kingdom.inactive","Генерация царства не выполняется."):Component.translatableWithFallback("commands.slavicmyths.kingdom.status","Генерация царства: %s/%s столбцов.",job.cursor,Job.COLUMNS)),false);return 1;
    }
    private static int cancel(CommandSourceStack s){
        if(JOBS.remove(s.getLevel())==null){s.sendFailure(Component.translatableWithFallback("commands.slavicmyths.kingdom.inactive","Генерация царства не выполняется."));return 0;}
        s.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.kingdom.cancel","Генерация отменена. Уже размещённые блоки остаются. Заселение не запущено."),true);return 1;
    }
    private static final class Job {
        static final int COLUMNS=(W+2*RING)*(D+2*RING);
        final ServerLevel w;final CommandSourceStack s;final BlockPos o;final MalachiteBuild build=MalachitePiece.build();
        int cursor;
        Job(ServerLevel w,CommandSourceStack s,BlockPos o){this.w=w;this.s=s;this.o=o;}
        boolean step(){
            int end=Math.min(COLUMNS,cursor+32);
            for(;cursor<end;cursor++){
                int x=cursor/(D+2*RING)-RING,z=cursor%(D+2*RING)-RING;
                build.column(w,o,x,z,w.getMinBuildHeight()+1,w.getMaxBuildHeight()-1);
            }
            return cursor<COLUMNS;
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        for(var it=JOBS.entrySet().iterator();it.hasNext();){
            var job=it.next().getValue();if(job.w.getServer()!=e.getServer())continue;
            try{
                if(!job.step()){
                    it.remove();MalachitePopulation.get(job.w).manual(job.o);
                    job.s.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.kingdom.complete","Малахитовое царство построено. Вход: %s. Жители появятся при приближении.",job.o.offset(92,9,12).toShortString()),true);
                }
            }catch(RuntimeException ex){it.remove();job.s.sendFailure(Component.translatableWithFallback("commands.slavicmyths.kingdom.error","Генерация Малахитового царства прервана: %s",String.valueOf(ex.getMessage())));org.slf4j.LoggerFactory.getLogger(MalachiteCommands.class).error("Kingdom placement failed",ex);}
        }
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent e){JOBS.entrySet().removeIf(x->x.getKey().getServer()==e.getServer());}
}
