package org.slavicmyths.commands;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** One contribution pass per resource reload. No static dispatcher or server state. */
@EventBusSubscriber(modid="slavicmyths")
public final class SlavicCommands {
 @SubscribeEvent public static void register(RegisterCommandsEvent event) {
  CommandTree tree=contributions();
  tree.install(event.getDispatcher());
 }
 public static CommandTree contributions() {
  var tree=new CommandTree();
  CommandContributors.collect(tree);
  return tree;
 }
 /** Ordered contributor manifest, independent of the current dispatcher. */
 public static java.util.List<String> contributorOwners() { return CommandContributors.owners(); }
 private SlavicCommands() {}
}
