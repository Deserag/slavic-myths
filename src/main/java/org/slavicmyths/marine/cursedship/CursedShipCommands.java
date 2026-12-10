package org.slavicmyths.marine.cursedship;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.slavicmyths.commands.CommandTree;

public final class CursedShipCommands {
    public static void register(CommandTree tree) {
        tree.add(Commands.literal("slavicmyths").then(Commands.literal("dev").requires(s->s.hasPermission(2))
            .then(Commands.literal("generate").then(Commands.literal("cursed_ship").executes(c->spawn(c.getSource()))))
            .then(Commands.literal("cursed_ship")
                .then(Commands.literal("start").executes(c->start(c.getSource())))
                .then(Commands.literal("stop").executes(c->action(c.getSource(),"stop")))
                .then(Commands.literal("vanish").executes(c->action(c.getSource(),"vanish")))
                .then(Commands.literal("status").executes(c->action(c.getSource(),"status"))))));
    }

    private static int spawn(CommandSourceStack s) {
        var ship=CursedShipEncounter.spawnNear(s.getLevel(),BlockPos.containing(s.getPosition()),false);
        if(ship==null){s.sendFailure(Component.literal("Не найден свободный участок воды в загруженных чанках. Встаньте над глубокой открытой водой."));return 0;}
        s.sendSuccess(()->Component.literal("Корабль проклятых появился: "+ship.blockPosition().toShortString()),true);
        return 1;
    }

    private static int start(CommandSourceStack s) {
        var ship=CursedShipEncounter.nearby(s.getLevel(),BlockPos.containing(s.getPosition()),160);
        if(ship==null)return spawn(s);
        ship.setCursedStopped(false);
        s.sendSuccess(()->Component.literal("Патрулирование разрешено; корабль тронется, когда закончится бой и путь будет свободен."),true);
        return 1;
    }

    private static int action(CommandSourceStack s,String action) {
        var ship=CursedShipEncounter.nearby(s.getLevel(),BlockPos.containing(s.getPosition()),160);
        if(ship==null){s.sendFailure(Component.literal("Корабль проклятых поблизости не найден."));return 0;}
        switch(action){
            case "stop" -> {ship.setCursedStopped(true);s.sendSuccess(()->Component.literal("Корабль проклятых останавливается."),true);}
            case "vanish" -> {
                if(org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.protectFromVanish(ship)){s.sendFailure(Component.literal("Нельзя удалить корабль во время битвы или сбора наград."));return 0;}
                // Refuse to remove a ship while someone is aboard or close to the hull.
                if(s.getLevel().players().stream().anyMatch(p->!p.isSpectator()&&p.distanceToSqr(ship)<Math.pow(ship.modularConfiguration().physicalRadius()+6D,2))){
                    s.sendFailure(Component.literal("Отойдите от корпуса корабля на безопасное расстояние."));return 0;
                }
                ship.discard();s.sendSuccess(()->Component.literal("Корабль проклятых исчез."),true);
            }
            default -> s.sendSuccess(()->Component.literal("Корабль проклятых: "+(org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.engaged(ship)?"бой, на якоре":ship.cursedStopped()||Math.abs(ship.serverMovingSpeed())<.001D?"остановлен":"патрулирует")
                    +"; экипаж "+org.slavicmyths.marine.cursedship.crew.CursedCrewSpawner.count(s.getLevel(),ship)
                    +"; координаты "+ship.blockPosition().toShortString()+"; скорость "+String.format(java.util.Locale.ROOT,"%.2f",ship.serverMovingSpeed()*20)+" бл/с."),false);
        }
        return 1;
    }
    private CursedShipCommands(){}
}
