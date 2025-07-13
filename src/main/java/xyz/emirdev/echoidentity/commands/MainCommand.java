package xyz.emirdev.echoidentity.commands;

import org.bukkit.command.CommandSender;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.bukkit.annotation.CommandPermission;
import xyz.emirdev.echoidentity.EchoIdentity;
import xyz.emirdev.echoidentity.Utils;

@Command("echoidentity")
@CommandPermission("echoidentity.command")
public class MainCommand {

    @Subcommand("reload")
    @CommandPermission("echoidentity.command.reload")
    public void reload(CommandSender sender) {
        EchoIdentity.get().reloadPluginConfig();
        Utils.sendMessage(sender, "<green>Successfully reloaded EchoIdentity.</green>");
    }
}
