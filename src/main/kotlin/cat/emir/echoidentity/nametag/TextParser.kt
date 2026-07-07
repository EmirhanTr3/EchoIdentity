package cat.emir.echoidentity.nametag

import cat.emir.echoidentity.EchoIdentity
import ch.njol.skript.lang.function.Functions
import ch.njol.skript.variables.Variables
import io.leangen.geantyref.TypeToken
import me.clip.placeholderapi.PlaceholderAPI
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.entity.Player
import java.time.Instant
import java.util.*
import java.util.function.BiFunction

object TextParser {
    val placeholderCache = mutableMapOf<UUID, MutableMap<String, CachedPlaceholder>>()

    class CachedPlaceholder(val placeholder: String, val value: String) {
        var cachedAt: Instant = Instant.now()
        var cacheTime: Int = run {
            var holder = placeholder
            if (!holder.startsWith("%") && !holder.endsWith("%")) {
                holder = "%$holder%"
            }

            var values = EchoIdentity.instance.config.rootNode.node("placeholder").getList(object : TypeToken<Map<String, Int>>() {}) ?: emptyList()

            values.find { it.containsKey(placeholder) }?.let {
                it[placeholder]
            } ?: 0
        }

        fun isExpired(): Boolean {
            return cachedAt.plusSeconds(cacheTime / 20L).isBefore(Instant.now())
        }
    }

    fun cachePlaceholder(player: Player, placeholder: String, value: String) {
        if (placeholderCache.containsKey(player.uniqueId)) {
            val cachedPlaceholders = placeholderCache[player.uniqueId]!!
            cachedPlaceholders[placeholder] = CachedPlaceholder(placeholder, value)
        } else {
            val cachedPlaceholders = mutableMapOf<String, CachedPlaceholder>()
            cachedPlaceholders[placeholder] = CachedPlaceholder(placeholder, value)
            placeholderCache[player.uniqueId] = cachedPlaceholders
        }
    }

    fun clearPlaceholderCache() {
        placeholderCache.clear()
    }

    fun parse(input: String, player: Player): Component {
        return MiniMessage.builder()
            .tags(TagResolver.builder()
                .resolvers(
                    StandardTags.defaults(),
                    skriptTag(player),
                    skriptFunctionTag(player))
                .build())
            .build()
            .deserialize(
                if (EchoIdentity.instance.isPAPIEnabled)
                    PlaceholderAPI.setPlaceholders(player, input)
                else
                    input
            )
    }

    fun skriptTag(player: Player): TagResolver {
        return TagResolver.resolver(setOf("skript", "sk"), BiFunction handler@ { argumentQueue, context ->
            val strings = mutableListOf<String>()
            while (argumentQueue.hasNext()) {
                strings.add(argumentQueue.pop().value())
            }

            var variable = strings.joinToString(":")
            if (!EchoIdentity.instance.isSkriptEnabled)
                return@handler Tag.preProcessParsed(variable)

            variable = variable.replace("%uuid%", player.uniqueId.toString())

            val value = Variables.getVariable(variable, null, false).toString()
            return@handler Tag.preProcessParsed(value)
        })
    }

    fun skriptFunctionTag(player: Player): TagResolver {
        return TagResolver.resolver(setOf("skriptfunction", "skf"), BiFunction handler@ { argumentQueue, context ->
            val functionName = argumentQueue.pop().value()
            if (!EchoIdentity.instance.isSkriptEnabled)
                return@handler Tag.preProcessParsed(functionName)

            val function = Functions.getGlobalFunction(functionName) ?: return@handler Tag.preProcessParsed(functionName)
            val params = arrayOf(arrayOf(player))

            val returnValue = function.execute(params)
            val value = returnValue?.joinToString(", ") ?: "null"

            return@handler Tag.preProcessParsed(value)
        })
    }
}
