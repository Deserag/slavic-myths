package org.slavicmyths.badlands.mine;

import java.util.*;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** OP-only test placement. Uses the same geometry as natural worldgen. */
@EventBusSubscriber(modid="slavicmyths")
public final class MountainMineCommands {
    private static final Map<ServerLevel,Job> JOBS=new IdentityHashMap<>();
    private static final int COLUMNS_PER_TICK=32;
    public static LiteralArgumentBuilder<CommandSourceStack> command(){
        var root=Commands.literal("mountain_mine")
            .executes(c->generate(c.getSource(),c.getSource().getLevel().random.nextLong()))
            .then(Commands.argument("seed",LongArgumentType.longArg())
                .executes(c->generate(c.getSource(),LongArgumentType.getLong(c,"seed"))));
        for(var variant:MountainMinePlan.Variant.values()){
            root.then(Commands.literal(variant.name().toLowerCase(Locale.ROOT))
                .executes(c->generateVariant(c.getSource(),variant)));
        }
        return root;
    }
    private static int generateVariant(CommandSourceStack source,MountainMinePlan.Variant variant){
        for(int i=0;i<128;i++){
            long seed=source.getLevel().random.nextLong();
            if(new MountainMinePlan(seed).variant==variant)return generate(source,seed);
        }
        source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.mine.variant_error","Не удалось выбрать вариант рудника. Повторите попытку."));
        return 0;
    }
    private static int generate(CommandSourceStack source,long seed){
        ServerLevel world=source.getLevel();
        if(JOBS.containsKey(world)){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.mine.active","Генерация горного рудника уже выполняется."));return 0;
        }
        var plan=new MountainMinePlan(seed);
        BlockPos at=BlockPos.containing(source.getPosition());
        int surface=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at.getX(),at.getZ());
        int y=surface-MountainMinePlan.TOP-5;
        boolean raised=y+MountainMinePlan.BOTTOM<world.getMinBuildHeight()+5;
        if(raised)y=surface-MountainMinePlan.BOTTOM+2;
        int entranceHeight=Math.max(surface-y,MountainMinePlan.TOP+5);
        var origin=new BlockPos(at.getX()-plan.entry.x(),y,at.getZ()-plan.entry.z());
        var piece=new MountainMinePiece(plan,origin,entranceHeight);
        var box=piece.getBoundingBox();
        if(box.minY()<world.getMinBuildHeight()||box.maxY()>=world.getMaxBuildHeight()
            ||!world.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),box.minY(),box.minZ()))
            ||!world.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),box.maxY(),box.maxZ()))){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.mine.bounds","Горный рудник выходит за границы мира."));return 0;
        }
        var entrance=origin.offset(plan.entry.x(),entranceHeight+1,plan.entry.z());
        JOBS.put(world,new Job(world,piece,source,entrance));
        source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.mine.start","Начата генерация горного рудника: %s; сид: %s; %s; вход: %s; начало: %s. Не заходите в зону строительства до завершения.",switch(plan.variant){case ABANDONED_MINE->Component.translatableWithFallback("commands.slavicmyths.mine.abandoned","Заброшенная шахта");case CRYSTAL_CAVERN->Component.translatableWithFallback("commands.slavicmyths.mine.crystal","Кристаллическая пещера");case MINERAL_RIFT->Component.translatableWithFallback("commands.slavicmyths.mine.rift","Минеральный разлом");},seed,(raised?Component.translatableWithFallback("commands.slavicmyths.placement.above_test","над землёй (тест)"):Component.translatableWithFallback("commands.slavicmyths.placement.underground","под землёй")),entrance.toShortString(),origin.toShortString()),true);
        return 1;
    }
    private static final class Job {
        final ServerLevel world;
        final MountainMinePiece piece;
        final CommandSourceStack source;
        final BlockPos entrance;
        final BoundingBox box;
        int x,z;
        Job(ServerLevel world,MountainMinePiece piece,CommandSourceStack source,BlockPos entrance){
            this.world=world;this.piece=piece;this.source=source;this.entrance=entrance;
            box=piece.getBoundingBox();x=box.minX();z=box.minZ();
        }
        boolean step(){
            if(z>box.maxZ())return false;
            // Each batch is confined to one chunk and at most 32 columns.
            int end=Math.min(Math.min(x+COLUMNS_PER_TICK-1,box.maxX()),x|15);
            world.getChunk(x>>4,z>>4);
            piece.render(world,new BoundingBox(x,box.minY(),z,end,box.maxY(),z));
            x=end+1;
            if(x>box.maxX()){x=box.minX();z++;}
            return true;
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        for(var it=JOBS.entrySet().iterator();it.hasNext();){
            var job=it.next().getValue();
            if(job.world.getServer()!=e.getServer())continue;
            try{
                if(!job.step()){
                    it.remove();job.piece.completeManual(job.world);
                    job.source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.mine.complete","Горный рудник построен. Вход: %s.",job.entrance.toShortString()),true);
                }
            }catch(RuntimeException ex){
                it.remove();
                job.source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.mine.error","Генерация горного рудника прервана: %s",String.valueOf(ex.getMessage())));
                org.slf4j.LoggerFactory.getLogger(MountainMineCommands.class).error("Mountain mine test generation failed",ex);
            }
        }
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){JOBS.entrySet().removeIf(x->x.getKey().getServer()==e.getServer());}
    private MountainMineCommands(){}
}
