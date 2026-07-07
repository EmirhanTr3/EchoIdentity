package cat.emir.echoidentity.nametag

import cat.emir.echoidentity.EchoIdentity
import org.bukkit.entity.TextDisplay
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerTeleportEvent
import java.util.UUID

class NametagManager(val plugin: EchoIdentity) : Listener {
    val nametags = mutableMapOf<UUID, Nametag>()
    var interval: Long = 1
        private set

    fun load() {
        interval = plugin.config.rootNode.node("nametag", "interval").long

        plugin.server.scheduler.runTaskTimer(plugin, Runnable {
            nametags.values.forEach { it.update() }
        }, 0, interval)

        plugin.server.scheduler.runTaskTimer(plugin, Runnable {
            plugin.server.worlds.forEach worldLoop@ { world ->
                world.entities
                    .filterIsInstance<TextDisplay>()
                    .filter { it.persistentDataContainer.has(Nametag.NAMETAG_KEY) }
                    .filter { entity -> nametags.values.none { it.getEntity() == entity } }
                    .forEach { it.remove() }
            }
        }, 100, 100)
    }

    fun reloadNametags() {
        this.nametags.values.forEach(Nametag::remove)
        this.nametags.clear()
        for (player in plugin.server.onlinePlayers) {
            nametags[player.uniqueId] = Nametag(plugin, player)
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    fun onPlayerJoin(event: PlayerJoinEvent) {
        nametags[event.player.uniqueId] = Nametag(plugin, event.getPlayer())
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    fun onPlayerQuit(event: PlayerQuitEvent) {
        nametags.remove(event.player.uniqueId)
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    fun onPlayerTeleport(event: PlayerTeleportEvent) {
        nametags[event.player.uniqueId]?.remove()
    }
}
