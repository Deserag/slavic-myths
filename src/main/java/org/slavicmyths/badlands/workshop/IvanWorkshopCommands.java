package org.slavicmyths.badlands.workshop;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class IvanWorkshopCommands {
    private static final Map<ServerLevel,Job> JOBS=new IdentityHashMap<>();
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("slavicmyths").then(Commands.literal("dev")
            .requires(s->s.hasPermission(2)).then(Commands.literal("ivan_workshop")
            .then(Commands.literal("generate").executes(c->start(c.getSource()))))));
    }
    private static int start(CommandSourceStack source){
        var world=source.getLevel();
        if(JOBS.containsKey(world)){source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.active","Генерация гончарной фабрики уже выполняется."));return 0;}
        var at=BlockPos.containing(source.getPosition());
        var origin=at.offset(-22,-1,5);
        var end=origin.offset(IvanWorkshopPlan.W-1,IvanWorkshopPlan.H-1,IvanWorkshopPlan.D-1);
        if(origin.getY()<world.getMinBuildHeight()||end.getY()>=world.getMaxBuildHeight()
            ||!world.getWorldBorder().isWithinBounds(origin)||!world.getWorldBorder().isWithinBounds(end)){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.bounds","Гончарная фабрика выходит за границы мира."));return 0;
        }
        try{
            JOBS.put(world,new Job(world,source,origin,new IvanWorkshopPlan()));
            source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.workshop.start","Начата генерация гончарной фабрики: %s. Не заходите в зону строительства 45×49.",origin.toShortString()),true);
            return 1;
        }catch(RuntimeException e){source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.prototype_error","Ошибка прототипа фабрики: %s",String.valueOf(e.getMessage())));return 0;}
    }
    private static final class Job {
        final ServerLevel world;
        final CommandSourceStack source;
        final BlockPos origin;
        final IvanWorkshopPlan plan;
        int cursor,pass;
        Job(ServerLevel world,CommandSourceStack source,BlockPos origin,IvanWorkshopPlan plan){
            this.world=world;this.source=source;this.origin=origin;this.plan=plan;
        }
        boolean step(){
            int total=IvanWorkshopPlan.W*IvanWorkshopPlan.D*IvanWorkshopPlan.H;
            var pos=new BlockPos.MutableBlockPos();
            for(int i=0;i<512&&cursor<total;i++,cursor++){
                int x=cursor/(IvanWorkshopPlan.D*IvanWorkshopPlan.H);
                int z=(cursor/IvanWorkshopPlan.H)%IvanWorkshopPlan.D;
                int y=cursor%IvanWorkshopPlan.H;
                int id=plan.id(x,y,z);
                boolean attached=id==36||id==23||id==12||id==28;
                if((pass==1)!=attached)continue;
                pos.set(origin.getX()+x,origin.getY()+y,origin.getZ()+z);
                var state=plan.state(x,y,z);
                if(!world.getBlockState(pos).equals(state))world.setBlock(pos,state,2|16);
            }
            if(cursor==total){if(pass==1)return false;pass++;cursor=0;}
            return true;
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        for(var it=JOBS.entrySet().iterator();it.hasNext();){
            var job=it.next().getValue();
            if(job.world.getServer()!=event.getServer())continue;
            try{
                if(!job.step()){
                    it.remove();
                    boolean spawned=IvanWorkshopRecords.get(job.world).complete(job.world,job.origin);
                    job.source.sendSuccess(()->spawned?Component.translatableWithFallback("commands.slavicmyths.workshop.boss_ready","Глиняный Иванушка появился в главном зале."):Component.translatableWithFallback("commands.slavicmyths.workshop.boss_pending","Глиняный Иванушка появится при посещении фабрики. Сложность должна быть выше мирной."),false);
                    job.source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.workshop.complete","Гончарная фабрика построена. Вход: %s.",job.origin.offset(22,1,0).toShortString()),true);
                }
            }catch(RuntimeException e){
                it.remove();
                job.source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.error","Ошибка генерации гончарной фабрики: %s",String.valueOf(e.getMessage())));
                org.slf4j.LoggerFactory.getLogger(IvanWorkshopCommands.class).error("Workshop generation failed",e);
            }
        }
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){JOBS.entrySet().removeIf(x->x.getKey().getServer()==event.getServer());}
    private IvanWorkshopCommands(){}
}
