package cat.emir.echoidentity.commands;

import cat.emir.echoidentity.EchoIdentity
import cat.emir.echolib.command.PluginCommand
import cat.emir.echolib.extensions.toComponent
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class MainCommand(plugin: EchoIdentity) : PluginCommand<EchoIdentity>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("echoidentity") {
            requires { it.sender.hasPermission("echoidentity.command") }
            subcommand("reload") {
                requires { it.sender.hasPermission("echoidentity.command.reload") }
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        ctx.source.sender.sendMessage("<green>Reloading EchoIdentity...".toComponent())
        val time = plugin.reload()
        ctx.source.sender.sendMessage("<green>Reloaded EchoIdentity in <u>${time}</u>ms.".toComponent())
        return 1
    }
}
