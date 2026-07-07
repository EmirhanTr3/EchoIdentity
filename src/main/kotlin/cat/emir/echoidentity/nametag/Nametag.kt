package cat.emir.echoidentity.nametag

import cat.emir.echoidentity.EchoIdentity
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.GameMode
import org.bukkit.NamespacedKey
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Display
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player
import org.bukkit.entity.TextDisplay
import org.bukkit.event.entity.CreatureSpawnEvent
import org.bukkit.persistence.PersistentDataType
import org.bukkit.potion.PotionEffectType
import org.bukkit.util.Transformation
import org.joml.Vector3f

class Nametag(val plugin: EchoIdentity, val player: Player) {

    companion object {
        val NAMETAG_KEY = NamespacedKey(EchoIdentity.instance, "nametag")
    }

    var textDisplay: TextDisplay? = null
    
    fun createDisplayEntity() {
        if (textDisplay != null && !textDisplay!!.isDead) return

        val location = player.eyeLocation.apply {
            yaw = 0f
            pitch = 0f
        }

        textDisplay = player.world.spawnEntity(
            location,
            EntityType.TEXT_DISPLAY,
            CreatureSpawnEvent.SpawnReason.CUSTOM
        ) { entity ->
            val display = entity as TextDisplay
            display.text(parseText())
            display.billboard = Display.Billboard.valueOf(plugin.config.rootNode.node("nametag", "billboard").string ?: "VERTICAL")
            display.backgroundColor = (plugin.config.rootNode.node("nametag", "bgcolor").string ?: "0, 0, 0, 0")
                .split(", ")
                .map { it.toInt() }
                .let {
                    Color.fromARGB(it[0], it[1], it[2], it[3])
                }
            display.viewRange = plugin.config.rootNode.node("nametag", "viewrange").float
            display.isPersistent = false

            display.persistentDataContainer.set(NAMETAG_KEY, PersistentDataType.STRING, player.name)

            val transformation = display.transformation
            display.transformation = Transformation(
                Vector3f(0f, plugin.config.rootNode.node("nametag", "offset-y").float, 0f),
                transformation.leftRotation,
                transformation.scale,
                transformation.rightRotation
            )
        } as TextDisplay

        player.addPassenger(textDisplay!!)
    }

    fun remove() {
        if (textDisplay == null || textDisplay!!.isDead) return
        textDisplay!!.remove()
    }

    fun update() {
        if (player.isDead) {
            remove()
            return
        }

        if (player.gameMode == GameMode.SPECTATOR) {
            remove()
            return
        }

        if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            remove()
            return
        }

        val event = NametagUpdateEvent(player, this)
        plugin.server.pluginManager.callEvent(event)
        if (event.isCancelled) {
            remove()
            return
        }

        createDisplayEntity()
        val display = textDisplay
        if (display == null || display.isDead) return

        if (!player.passengers.contains(display)) {
            player.addPassenger(display)
        }

        display.text(parseText())

        if (player.isSneaking) {
            if (display.textOpacity != 100.toByte()) {
                display.textOpacity = 100

                val transformation = display.transformation
                display.transformation = Transformation(
                    Vector3f(0f, plugin.config.rootNode.node("nametag", "sneak-offset-y").float, 0f),
                    transformation.leftRotation,
                    transformation.scale,
                    transformation.rightRotation
                )
            }
        } else if (display.textOpacity == 100.toByte()) {
            display.textOpacity = -1

            val transformation = display.transformation
            display.transformation = Transformation(
                Vector3f(0f, plugin.config.rootNode.node("nametag", "offset-y").float, 0f),
                transformation.leftRotation,
                transformation.scale,
                transformation.rightRotation
            )
        }

        if (!EchoIdentity.instance.config.rootNode.node("nametag", "seeself").boolean) {
            if (player.canSee(display)) {
                player.hideEntity(EchoIdentity.instance, display)
            }
        } else if (!player.canSee(display)) {
            player.showEntity(EchoIdentity.instance, display)
        }

        for (oPlayer in plugin.server.onlinePlayers) {
            if (oPlayer.uniqueId == player.uniqueId) continue

            if (!oPlayer.canSee(this.player) && oPlayer.canSee(display)) {
                oPlayer.hideEntity(EchoIdentity.instance, display)
            } else if (oPlayer.canSee(this.player) && !oPlayer.canSee(display)) {
                oPlayer.showEntity(EchoIdentity.instance, display)
            }
        }

        val scale = player.getAttribute(Attribute.SCALE)!!.value.toFloat()
        val transformation = display.transformation
        val scaleVector = Vector3f(scale, scale, scale)

        if (transformation.scale != scaleVector) {
            display.transformation = Transformation(
                transformation.translation,
                transformation.leftRotation,
                scaleVector,
                transformation.rightRotation
            )
        }

    }

    fun getEntity(): TextDisplay? {
        return textDisplay
    }

    fun parseText(): Component {
        val string = plugin.config.rootNode.node("nametag", "text").getList(String::class.java)?.joinToString("\n")
        return TextParser.parse(string ?: "", player)
    }
}
