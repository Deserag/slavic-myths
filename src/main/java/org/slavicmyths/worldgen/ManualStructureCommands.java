package org.slavicmyths.worldgen;

import org.slavicmyths.world.structures.StructureFamilies;
import net.minecraft.commands.*;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
public final class ManualStructureCommands {
 public static void register(org.slavicmyths.commands.CommandTree tree){
  var ids=new java.util.ArrayList<String>();for(String id:org.slavicmyths.world.structures.StructureRegistry.SWAMP_IDS)if(!id.equals("swamp_remnants"))ids.add(id);ids.addAll(StructureFamilies.CAMP_IDS);ids.addAll(StructureFamilies.KURGAN_IDS);
  for(String id:ids)tree.add(Commands.literal("locate").requires(s->s.hasPermission(2)).then(Commands.literal("structure").then(Commands.literal("slavicmyths:"+id).executes(c->OnDemandStructures.locate(c.getSource(),id)))));

  for(String id:StructureFamilies.LARGE_SITE_IDS)tree.add(Commands.literal("locate").requires(s->s.hasPermission(2)).then(Commands.literal("structure").then(Commands.literal("slavicmyths:"+id).executes(c->LargeSiteJobs.locate(c.getSource(),id)))));
  var academy=Commands.literal("academy_main").executes(c->AcademyGenerationJobs.start(c.getSource(),AcademyGenerationJobs.defaultOrigin(c.getSource()))).then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c->AcademyGenerationJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"))));
  var campus=Commands.literal("academy").executes(c->AcademyGenerationJobs.startCampus(c.getSource(),AcademyGenerationJobs.defaultOrigin(c.getSource()))).then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c->AcademyGenerationJobs.startCampus(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"))));
  var lighthouse=Commands.literal("great_lighthouse")
    .executes(c->LighthouseGenerationJobs.start(c.getSource(),LighthouseGenerationJobs.defaultOrigin(c.getSource())))
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(c->LighthouseGenerationJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"))))
    .then(Commands.literal("force")
        .executes(c->LighthouseGenerationJobs.start(c.getSource(),LighthouseGenerationJobs.defaultOrigin(c.getSource()),true))
        .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
            .executes(c->LighthouseGenerationJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),true))));
  var observatory=Commands.literal("star_observatory")
    .executes(c->ObservatoryGenerationJobs.start(c.getSource(),ObservatoryGenerationJobs.defaultOrigin(c.getSource())))
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(c->ObservatoryGenerationJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"))))
    .then(Commands.literal("force")
        .executes(c->ObservatoryGenerationJobs.start(c.getSource(),ObservatoryGenerationJobs.defaultOrigin(c.getSource()),true))
        .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
            .executes(c->ObservatoryGenerationJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),true))));
  var palace=Commands.literal("sirin_palace")
    .executes(c->LighthouseGenerationJobs.startPalace(c.getSource(),LighthouseGenerationJobs.palaceOrigin(c.getSource()),false))
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(c->LighthouseGenerationJobs.startPalace(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),false)))
    .then(Commands.literal("force")
        .executes(c->LighthouseGenerationJobs.startPalace(c.getSource(),LighthouseGenerationJobs.palaceOrigin(c.getSource()),true))
        .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
            .executes(c->LighthouseGenerationJobs.startPalace(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),true))));
  var koschei=Commands.literal("koschei_castle")
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(c->KoscheiCastleJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"))))
    .then(Commands.literal("prepare")
        .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
            .executes(c->KoscheiCastleJobs.start(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),true))));
  var dragon=Commands.literal("dragon_mother_island")
    .executes(c->LighthouseGenerationJobs.startDragon(c.getSource(),LighthouseGenerationJobs.dragonOrigin(c.getSource()),false))
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(c->LighthouseGenerationJobs.startDragon(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),false)))
    .then(Commands.literal("force")
        .executes(c->LighthouseGenerationJobs.startDragon(c.getSource(),LighthouseGenerationJobs.dragonOrigin(c.getSource()),true))
        .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
            .executes(c->LighthouseGenerationJobs.startDragon(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),true))));
  var temple=Commands.literal("chernorizets_temple")
    .executes(c->LighthouseGenerationJobs.startTemple(c.getSource(),LighthouseGenerationJobs.templeOrigin(c.getSource()),false))
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(c->LighthouseGenerationJobs.startTemple(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),false)))
    .then(Commands.literal("force")
        .executes(c->LighthouseGenerationJobs.startTemple(c.getSource(),LighthouseGenerationJobs.templeOrigin(c.getSource()),true))
        .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
            .executes(c->LighthouseGenerationJobs.startTemple(c.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c,"center"),true))));
  var forbidden=Commands.literal("forbidden_city")
    .executes(ctx->ForbiddenCityGenerationJobs.start(ctx.getSource(),net.minecraft.core.BlockPos.containing(ctx.getSource().getPosition())))
    .then(Commands.argument("center",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
        .executes(ctx->ForbiddenCityGenerationJobs.start(ctx.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(ctx,"center"))));
  tree.add(Commands.literal("slavicmyths").then(Commands.literal("dev").requires(s->s.hasPermission(2)).then(Commands.literal("generate").then(lighthouse).then(observatory).then(palace).then(dragon).then(koschei).then(temple).then(forbidden).then(academy).then(campus))));
  tree.add(Commands.literal("slavicmyths").then(Commands.literal("dev").requires(s->s.hasPermission(2)).then(Commands.literal("spawn").then(Commands.literal("koschei").executes(c->org.slavicmyths.entity.boss.end.koschei.KoscheiCommands.spawn(c.getSource())).then(Commands.argument("phase",com.mojang.brigadier.arguments.IntegerArgumentType.integer(1,4)).executes(c->org.slavicmyths.entity.boss.end.koschei.KoscheiCommands.spawn(c.getSource(),com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"phase"))))))));
  var generate=Commands.literal("generate").requires(s->s.hasPermission(2));
  var kurgan=Commands.literal("kurgan");var camps=Commands.literal("bandit_camp");
  String[] k={"small","warrior","great"},b={"small","fortified","large"};
  for(int i=0;i<3;i++){kurgan.then(size(k[i],"kurgan",i));camps.then(size(b[i],"bandit_camp",i));}camps.then(size("medium","bandit_camp",1));
  generate.then(kurgan).then(camps);
  var create=Commands.literal("create").requires(s->s.hasPermission(2));
  for(String id:StructureFamilies.LARGE_SITE_IDS)create.then(Commands.literal(id).executes(c->LargeSiteJobs.create(c.getSource(),id)));
  tree.add(Commands.literal("slavicmyths").then(Commands.literal("dev").then(create)));
  tree.add(Commands.literal("slavicmyths").then(generate).then(Commands.literal("search").requires(x->x.hasPermission(2)).then(Commands.literal("status").executes(c->BoundedStructureSearch.status(c.getSource()))).then(Commands.literal("cancel").executes(c->BoundedStructureSearch.cancel(c.getSource())))).then(Commands.literal("generation").requires(s->s.hasPermission(2)).then(Commands.literal("status").executes(c->ManualStructureJobs.status(c.getSource()))).then(Commands.literal("cancel").executes(c->ManualStructureJobs.cancel(c.getSource())))));
 }
 private static LiteralArgumentBuilder<CommandSourceStack> size(String name,String family,int tier){return Commands.literal(name).executes(c->ManualStructureJobs.start(c.getSource(),family,tier,c.getSource().getLevel().random.nextLong())).then(Commands.argument("seed",LongArgumentType.longArg()).executes(c->ManualStructureJobs.start(c.getSource(),family,tier,LongArgumentType.getLong(c,"seed"))));}
 private ManualStructureCommands(){}
}
