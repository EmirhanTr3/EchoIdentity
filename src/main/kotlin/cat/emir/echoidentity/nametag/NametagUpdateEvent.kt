package cat.emir.echoidentity.nametag

import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

class NametagUpdateEvent(player: Player, val nametag: Nametag) : PlayerEvent(player),  Cancellable {
    companion object {
        private val handlers = HandlerList()
        
        fun getHandlerList(): HandlerList {
            return handlers
        }
    }

    @JvmField
    var isCancelled = false

    override fun isCancelled() = isCancelled

    override fun setCancelled(cancel: Boolean) {
        isCancelled = cancel
    }

    override fun getHandlers(): HandlerList {
        return getHandlerList()
    }
}
