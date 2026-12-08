package dev.lumenmc.locator

import net.minecraft.world.phys.Vec3
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.UUID

class MarkerDiffTest {
    private val me = UUID(0, 1)
    private val other = UUID(0, 2)
    private val world = "overworld"
    private fun at(x: Double, w: String = world) = Snapshot(Vec3(x, 0.0, 0.0), w, 0)

    /** Direction only, as with sendDistance = false. */
    private val direction = { _: UUID, a: Snapshot, b: Snapshot -> Math.signum(b.pos.x - a.pos.x) }

    @Test
    fun comingIntoRangeInAStraightLineShowsTheMarker() {
        val diff = MarkerDiff.between(me, at(0.0), at(0.0), mapOf(other to at(90.0)), mapOf(other to at(110.0)), 100, direction)
        assertEquals(listOf(1.0), diff.updates)
    }

    @Test
    fun leavingTheRangeRemovesTheMarker() {
        val diff = MarkerDiff.between(me, at(0.0), at(0.0), mapOf(other to at(110.0)), mapOf(other to at(90.0)), 100, direction)
        assertEquals(setOf(other), diff.removes)
        assertTrue(diff.updates.isEmpty())
    }

    @Test
    fun changingWorldIsAlwaysSent() {
        val diff = MarkerDiff.between(me, at(0.0, "nether"), at(0.0), emptyMap(), emptyMap(), 0, direction)
        assertFalse(diff.isEmpty)
        assertTrue(diff.fullReset)
    }

    @Test
    fun nothingChangedSendsNothing() {
        val same = mapOf(other to at(10.0))
        assertTrue(MarkerDiff.between(me, at(0.0), at(0.0), same, same, 0, direction).isEmpty)
    }
}
