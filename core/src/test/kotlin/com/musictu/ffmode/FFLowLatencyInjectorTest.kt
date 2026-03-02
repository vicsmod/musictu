package com.musictu.ffmode

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FFLowLatencyInjectorTest {
    @Test
    fun `flushTick aggregates all movement into one delta`() {
        var injected: FFLowLatencyInjector.Delta? = null
        val injector = FFLowLatencyInjector(movementSink = MovementSink { injected = it })

        injector.onMouseMoved(3, 2)
        injector.onMouseMoved(4, -1)
        injector.onMouseMoved(-2, 5)

        val result = injector.flushTick()

        assertEquals(5, result?.x)
        assertEquals(6, result?.y)
        assertEquals(result, injected)
        assertNull(injector.flushTick())
    }
}
