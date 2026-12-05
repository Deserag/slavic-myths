package org.slavicmyths.commands;

import java.util.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/** Reads the freshly composed tree; no hidden or inaccessible commands in help/completion. */
final class CommandHelp {
    static void attach(CommandNode<CommandSourceStack> root,Set<String> canonical) {
        var catalog = new CommandCatalog(root, canonical);
        root.addChild(Commands.literal("help").executes(c->show(c.getSource(),root,canonical,""))
            .then(Commands.literal("all").executes(c -> showAll(c.getSource(), catalog.accessibleSyntax(c.getSource()), 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                    .executes(c -> showAll(c.getSource(), catalog.accessibleSyntax(c.getSource()), IntegerArgumentType.getInteger(c, "page"))))
                .then(Commands.literal("category")
                    .then(Commands.argument("page", IntegerArgumentType.integer(1))
                        .then(Commands.argument("path", StringArgumentType.greedyString())
                            .suggests((c,b) -> SharedSuggestionProvider.suggest(categories(c.getSource(),root,canonical),b))
                            .executes(c -> showCategory(c.getSource(), root, canonical, catalog,
                                    StringArgumentType.getString(c, "path"),
                                    IntegerArgumentType.getInteger(c, "page")))))))
            .then(Commands.argument("category",StringArgumentType.greedyString())
                .suggests((c,b)->SharedSuggestionProvider.suggest(categories(c.getSource(),root,canonical),b))
                .executes(c->show(c.getSource(),root,canonical,StringArgumentType.getString(c,"category")))).build());
    }

    private static int showCategory(CommandSourceStack source, CommandNode<CommandSourceStack> root,
            Set<String> canonical, CommandCatalog catalog, String category, int page) {
        String normalized = String.join(" ", category.trim().split(" +"));
        var node = resolve(root, normalized, source);
        if (node == null || !visible(node, "slavicmyths " + normalized, source, canonical)) {
            source.sendFailure(Component.translatable("command.slavicmyths.help.unknown"));
            return 0;
        }
        return showPage(source, catalog.accessibleSyntax(source, normalized), page, normalized);
    }

    private static int showAll(CommandSourceStack source, List<String> syntax, int page) {
        return showPage(source, syntax, page, "");
    }

    private static int showPage(CommandSourceStack source, List<String> syntax, int page, String category) {
        int pageSize = 20;
        int pages = Math.max(1, (syntax.size() + pageSize - 1) / pageSize);
        if (page > pages) {
            source.sendFailure(Component.translatable("command.slavicmyths.help.all.invalid", pages));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.slavicmyths.help.all.title", page, pages, syntax.size()), false);
        int start = (page - 1) * pageSize;
        for (String line : syntax.subList(start, Math.min(start + pageSize, syntax.size()))) {
            source.sendSuccess(() -> Component.translatable("command.slavicmyths.help.usage", line), false);
        }
        if (page < pages) {
            if (category.isEmpty()) {
                source.sendSuccess(() -> Component.translatable("command.slavicmyths.help.all.next", page + 1), false);
            } else {
                String next = "/slavicmyths help all category " + (page + 1) + " " + category;
                source.sendSuccess(() -> Component.translatable("command.slavicmyths.help.usage", next), false);
            }
        }
        return 1;
    }

    private static List<String> categories(CommandSourceStack source,CommandNode<CommandSourceStack> root,Set<String> canonical) {
        return canonical.stream().filter(p->p.startsWith("slavicmyths ")&&!p.contains("<"))
            .map(p->p.substring(12)).filter(p->{var n=resolve(root,p,source);return n!=null&&visible(n,"slavicmyths "+p,source,canonical);}).toList();
    }

    private static CommandNode<CommandSourceStack> resolve(CommandNode<CommandSourceStack> root,String category,CommandSourceStack source) {
        var node=root;
        if(!category.isBlank())for(String token:category.trim().split(" +")) {
            node=node.getChild(token);if(node==null||node instanceof ArgumentCommandNode||!node.canUse(source))return null;
        }
        return node;
    }

    private static int show(CommandSourceStack source,CommandNode<CommandSourceStack> root,Set<String> canonical,String category) {
        var node=resolve(root,category,source);
        String prefix="slavicmyths"+(category.isBlank()?"":" "+category.trim());
        if(node==null||!canonical.contains(prefix)&&node!=root||node!=null&&!visible(node,prefix,source,canonical)) {
            source.sendFailure(Component.translatable("command.slavicmyths.help.unknown"));return 0;
        }
        source.sendSuccess(()->Component.translatable("command.slavicmyths.help.title","/"+prefix),false);
        if(node.getCommand()!=null&&(!CommandTree.playerOnly(prefix)||source.getEntity() instanceof net.minecraft.server.level.ServerPlayer))source.sendSuccess(()->Component.translatable("command.slavicmyths.help.usage","/"+prefix),false);
        int count=0;
        for(var child:node.getChildren()) {
            String path=prefix+" "+child.getName();
            if(child.getName().equals("help")||!canonical.contains(path)||!visible(child,path,source,canonical))continue;
            if(child instanceof ArgumentCommandNode&&!child.getChildren().isEmpty()) {
                count+=argumentUsages(source,child,path,"/"+prefix+" "+child.getUsageText(),canonical);
                continue;
            }
            String usage="/"+prefix+" "+child.getUsageText()+(child.getChildren().isEmpty()?"":" …");
            var summary=summary(child.getName());
            source.sendSuccess(()->summary.isEmpty()?Component.translatable("command.slavicmyths.help.usage",usage):Component.translatable("command.slavicmyths.help.entry",usage,Component.translatable("command.slavicmyths.help.summary."+summary)),false);count++;
        }
        source.sendSuccess(()->Component.translatable("command.slavicmyths.help.more",category.isBlank()?"navigation":category.trim()),false);
        return Math.max(1,count);
    }
    private static int argumentUsages(CommandSourceStack source,CommandNode<CommandSourceStack> node,String path,String syntax,Set<String> canonical) {
        if(!visible(node,path,source,canonical))return 0;
        int count=0;
        if(node.getCommand()!=null&&(!CommandTree.playerOnly(path)||source.getEntity() instanceof net.minecraft.server.level.ServerPlayer)) {
            source.sendSuccess(()->Component.translatable("command.slavicmyths.help.usage",syntax),false);count++;
        }
        for(var child:node.getChildren())if(canonical.contains(path+" "+child.getName()))
            count+=argumentUsages(source,child,path+" "+child.getName(),syntax+" "+child.getUsageText(),canonical);
        return count;
    }
    private static boolean visible(CommandNode<CommandSourceStack> node,String path,CommandSourceStack source,Set<String> canonical) {
        if(!node.canUse(source)||!canonical.contains(path))return false;
        if(node.getCommand()!=null&&(!CommandTree.playerOnly(path)||source.getEntity() instanceof net.minecraft.server.level.ServerPlayer))return true;
        for(var child:node.getChildren())if(visible(child,path+" "+child.getName(),source,canonical))return true;
        return false;
    }
    private static String summary(String name) {
        return switch(name) {
            case "dev","hero","navigation","kalin","kartaus","wolf","city","abandoned","class","test","debug","generate","generation","search","locate","place","status","info","validate","tp","clear_owned","quest185","boss","hunt","yaga","growtree" -> name;
            default -> "";
        };
    }
    private CommandHelp(){}
}
