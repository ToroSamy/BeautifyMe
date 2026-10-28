package net.torosamy.beautifyMe.data

import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundResetScorePacket
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket
import net.minecraft.network.protocol.game.ClientboundSetScorePacket
import net.minecraft.world.scores.DisplaySlot
import net.minecraft.world.scores.Objective
import net.minecraft.world.scores.Scoreboard
import net.minecraft.world.scores.criteria.ObjectiveCriteria
import net.torosamy.beautifyMe.api.BeautifyMeAPI
import net.torosamy.beautifyMe.utils.ConfigUtil
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import java.util.*


class ScoreBoard {
    private val empty: Objective

    private val scoreboard: Scoreboard

    private val objective: Objective

    private val username: String

    private val lines: ArrayList<String> = arrayListOf()

    private var inited: Boolean = false

    public constructor(username: String) {
        this.username = username

        this.scoreboard = Scoreboard()

        val title = BeautifyMeAPI.getUserdata(username).scoreBoardTitle ?: ConfigUtil.mainConfig.scoreboard.board.title

        this.objective = Objective(
            scoreboard,
            this.username,
            ObjectiveCriteria.DUMMY,
            BeautifyMeAPI.nmsComponent(title),
            ObjectiveCriteria.RenderType.INTEGER,
            false,
            null
        )

        this.empty = Objective(
            Scoreboard(),
            this.username,
            ObjectiveCriteria.DUMMY,
            Component.empty(),
            ObjectiveCriteria.RenderType.INTEGER,
            false,
            null
        );
    }

    private fun init(player: Player) {
        if (inited) {
            return
        }

        if (player.name != username || !player.isOnline) {
            return
        }

        val nms = (player as CraftPlayer).handle

        nms.connection.send(ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD))
        nms.connection.send(ClientboundSetDisplayObjectivePacket(DisplaySlot.SIDEBAR, objective))

        this.lines.clear()

        val userdata = BeautifyMeAPI.getUserdata(username)

        if (!player.hasPermission(ConfigUtil.mainConfig.scoreboard.customPermission) || userdata.scoreBoardLines.isEmpty()) {
            this.lines.addAll(ConfigUtil.mainConfig.scoreboard.board.lines)
        }else {
            this.lines.addAll(userdata.scoreBoardLines)
        }

        inited = true
    }

    public fun update(player: Player) {
        init(player)

        if (player.name != username || !player.isOnline) {
            return
        }

        val nms = (player as CraftPlayer).handle

        for (i in 0 until lines.size) {
            val line = this.lines[i]

            val packet = ClientboundSetScorePacket(
                line,
                player.name,
                this.lines.size - i,
                Optional.of(BeautifyMeAPI.nmsComponent(player, line)),
                Optional.empty()
            )

            nms.connection.send(packet)
        }
    }

    public fun clear(player: Player) {
        if (!inited) {
            return
        }

        if (player.name != username || !player.isOnline) {
            return
        }

        (player as CraftPlayer).handle.connection.send(ClientboundSetObjectivePacket(empty, ClientboundSetObjectivePacket.METHOD_REMOVE))

        this.lines.forEach{
            player.handle.connection.send(ClientboundResetScorePacket(it, player.name))
        }

        inited = false
    }
}