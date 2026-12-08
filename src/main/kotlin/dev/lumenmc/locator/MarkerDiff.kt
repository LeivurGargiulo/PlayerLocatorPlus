package dev.lumenmc.locator

import net.minecraft.world.phys.Vec3
import java.util.UUID

/** Where somebody was at one update. [world] is only compared. */
data class Snapshot(val pos: Vec3, val world: Any, val color: Int)

/** What one viewer has to be told since the previous update. */
data class MarkerDiff<T>(val updates: List<T>, val removes: Set<UUID>, val fullReset: Boolean, val worldChanged: Boolean) {
    /** A viewer who changed world is always told, even with nothing to show, so no marker of the old world stays behind. */
    val isEmpty get() = updates.isEmpty() && removes.isEmpty() && !worldChanged

    companion object {
        fun <T> between(
            viewer: UUID,
            now: Snapshot,
            before: Snapshot?,
            current: Map<UUID, Snapshot>,
            previous: Map<UUID, Snapshot>,
            maxDistance: Int,
            relative: (UUID, Snapshot, Snapshot) -> T,
        ): MarkerDiff<T> {
            fun tooFar(a: Snapshot, b: Snapshot) = maxDistance != 0 && a.pos.distanceTo(b.pos) > maxDistance

            val removes = mutableSetOf<UUID>()
            for ((uuid, prev) in previous) {
                if (uuid == viewer) continue
                val cur = current[uuid]
                // they left our world, the game, or started hiding
                if (prev.world != cur?.world && now.world == prev.world) removes.add(uuid)
                // we left the world they are in
                if (before?.world != now.world && before?.world == cur?.world) removes.add(uuid)
                // they are now farther than the limit
                if (cur != null && before != null && cur.world == now.world && cur.world == prev.world &&
                    tooFar(now, cur) && !tooFar(before, prev)
                ) removes.add(uuid)
            }

            val updates = mutableListOf<T>()
            for ((uuid, cur) in current) {
                if (uuid == viewer || cur.world != now.world || tooFar(now, cur)) continue
                // only compare with what was really sent: nothing is, across worlds or beyond the limit
                val prev = previous[uuid]
                val sent = if (prev != null && before != null && before.world == now.world && prev.world == now.world &&
                    !tooFar(before, prev)
                ) relative(uuid, before, prev) else null
                val value = relative(uuid, now, cur)
                if (sent != value) updates.add(value)
            }

            val fullReset = before?.world != now.world
            return MarkerDiff(updates, removes, fullReset, before != null && fullReset)
        }
    }
}
