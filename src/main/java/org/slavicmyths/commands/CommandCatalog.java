package org.slavicmyths.commands;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

/** Canonical executable syntax from the installed tree, not a second registry of actions. */
final class CommandCatalog {
    private final List<Entry> entries;

    private record Entry(String path, String syntax, List<CommandNode<CommandSourceStack>> lineage) {
        boolean accessible(CommandSourceStack source) {
            for (var node : lineage) {
                if (!node.canUse(source)) {
                    return false;
                }
            }
            return !CommandTree.playerOnly(path) || source.getEntity() instanceof ServerPlayer;
        }
    }

    CommandCatalog(CommandNode<CommandSourceStack> root, Set<String> canonical) {
        List<Entry> collected = new ArrayList<>();
        collect(root, root.getName(), "/" + root.getUsageText(), List.of(), canonical, collected);
        collected.sort(Comparator.comparing(Entry::syntax));
        entries = List.copyOf(collected);
    }

    private static void collect(CommandNode<CommandSourceStack> node, String path, String syntax,
            List<CommandNode<CommandSourceStack>> ancestors, Set<String> canonical, List<Entry> out) {
        if (!canonical.contains(path)) {
            return;
        }
        var lineage = new ArrayList<>(ancestors);
        lineage.add(node);
        if (node.getCommand() != null) {
            out.add(new Entry(path, syntax, List.copyOf(lineage)));
        }
        for (var child : node.getChildren()) {
            collect(child, path + " " + child.getName(), syntax + " " + child.getUsageText(),
                    lineage, canonical, out);
        }
    }

    List<String> accessibleSyntax(CommandSourceStack source, String category) {
        String prefix = category.isBlank() ? "slavicmyths" : "slavicmyths " + category.trim();
        return entries.stream()
                .filter(entry -> entry.path().equals(prefix) || entry.path().startsWith(prefix + " "))
                .filter(entry -> entry.accessible(source))
                .map(Entry::syntax)
                .toList();
    }

    List<String> accessibleSyntax(CommandSourceStack source) {
        return entries.stream().filter(entry -> entry.accessible(source)).map(Entry::syntax).toList();
    }
}
