package cat.emir.echoidentity

import cat.emir.echoidentity.nametag.NametagManager
import cat.emir.echoidentity.nametag.TextParser
import cat.emir.echolib.EchoPlugin
import cat.emir.echolib.PluginConfig
import cat.emir.echolib.command.CommandLib
import net.luckperms.api.LuckPerms
import net.luckperms.api.LuckPermsProvider

class EchoIdentity : EchoPlugin() {

    companion object {
        lateinit var instance: EchoIdentity
            private set
    }

    var luckPerms: LuckPerms? = null
        private set

    val config = PluginConfig(this, "config.yml")
    val nametagManager = NametagManager(this)
    var isPAPIEnabled = false
    var isSkriptEnabled = false

    override fun onEnable() {
        instance = this
        if (server.pluginManager.isPluginEnabled("LuckPerms")) {
            luckPerms = LuckPermsProvider.get()
        }
        isPAPIEnabled = server.pluginManager.isPluginEnabled("PlaceholderAPI")
        isSkriptEnabled = server.pluginManager.isPluginEnabled("Skript")

        config.load()

        nametagManager.load()

        CommandLib.registerCommands(this, "cat.emir.echoidentity.commands")
        server.pluginManager.registerEvents(nametagManager, this)
    }

    fun reload(): Long {
        val start = System.currentTimeMillis()

        TextParser.clearPlaceholderCache()
        config.load()
        nametagManager.reloadNametags()

        return System.currentTimeMillis() - start
    }
}
