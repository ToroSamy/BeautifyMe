package net.torosamy.beautifyMe.api

import net.kyori.adventure.text.Component as AdventureComponent
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundBossEventPacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.world.BossEvent as NmsBossEvent
import net.torosamy.beautifyMe.BeautifyMe
import net.torosamy.beautifyMe.data.ScoreBoard
import net.torosamy.beautifyMe.data.Userdata
import net.torosamy.beautifyMe.utils.ConfigUtil
import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.boss.BossBar
import org.bukkit.craftbukkit.boss.CraftBossBar
import org.bukkit.craftbukkit.util.CraftChatMessage
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.ConcurrentHashMap


object BeautifyMeAPI {
    private val bossBarNamespacedKey: NamespacedKey = NamespacedKey(BeautifyMe.plugin, BeautifyMe.plugin.name)

    private val bossBarUuid: UUID = UUID.fromString("6a1f0c93-3d8b-4c1e-9f27-5b6e8d0a4c31")

    public val UPDATE_DISPLAY_NAME_SET: EnumSet<Action> = EnumSet.of(Action.UPDATE_DISPLAY_NAME)

    private val gsonComponentSerializer: GsonComponentSerializer = GsonComponentSerializer.gson()

    private val userdatas: ConcurrentHashMap<String, Userdata> = ConcurrentHashMap()

    private val scoreboards: ConcurrentHashMap<String, ScoreBoard> = ConcurrentHashMap()

    private var bossBar: BossBar? = null

    fun nmsComponent(text: String): Component {
        return nmsComponent(null, text)
    }

    fun nmsComponent(player: Player?, text: String): Component {
        return CraftChatMessage.fromJSON(gsonComponentSerializer.serialize(MessageUtil.component(player, text)))
    }

    fun loadUserdata() {
        userdatas.clear()

        TorosamyCoreAPI.getConfigs(BeautifyMe.plugin, listOf("userdata")).values.forEach {
            val userdata = Userdata.generate(it)

            if (userdata != null) {
                userdatas[userdata.username] = userdata
            }
        }
    }

    fun saveUserdata() {
        userdatas.values.forEach {
            it.saveConfig()
        }
    }

    fun getScoreboard(username: String): ScoreBoard {
        return scoreboards.computeIfAbsent(username) {
            ScoreBoard(username)
        }
    }

    fun getUserdata(username: String): Userdata {
        return userdatas.computeIfAbsent(username) {
            Userdata(username)
        }
    }

    fun getBossbar(): BossBar {
        bossBar?.let {
            return it
        }

        val bar = CraftBossBar(
            ServerBossEvent(bossBarUuid, Component.empty(), NmsBossEvent.BossBarColor.WHITE, NmsBossEvent.BossBarOverlay.PROGRESS)
        )

        setBossbarTitle(bar, MessageUtil.component(ConfigUtil.mainConfig.bossbar.info.text))

        bar.color = BarColor.valueOf(ConfigUtil.mainConfig.bossbar.info.color)

        bar.style = BarStyle.valueOf(ConfigUtil.mainConfig.bossbar.info.style)

        bossBar = bar

        return bar
    }

    fun setBossbarTitle(bossBar: BossBar, title: AdventureComponent) {
        val handle = (bossBar as CraftBossBar).handle

        handle.name = CraftChatMessage.fromJSON(gsonComponentSerializer.serialize(title))

        handle.broadcast { event -> ClientboundBossEventPacket.createUpdateNamePacket(event) }
    }

    fun hideBossbar(player: Player) {
        bossBar?.removePlayer(player)
    }


    fun cleanupLegacyBossbar() {
        Bukkit.getBossBars().asSequence()
            .filter { it.key.namespace == bossBarNamespacedKey.namespace }
            .toList()
            .forEach {
                it.removeAll()
                Bukkit.removeBossBar(it.key)
            }
    }
}