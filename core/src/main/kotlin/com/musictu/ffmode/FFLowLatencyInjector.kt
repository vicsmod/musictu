package com.musictu.ffmode

/**
 * Acumula movimiento de mouse y lo inyecta por lotes cada 40ms.
 */
class FFLowLatencyInjector(
    private val intervalMs: Long = 40L,
    private val movementSink: MovementSink,
) {
    data class Delta(val x: Int, val y: Int)

    private val pendingMovements = mutableListOf<Delta>()

    fun getIntervalMs(): Long = intervalMs

    @Synchronized
    fun onMouseMoved(deltaX: Int, deltaY: Int) {
        pendingMovements += Delta(deltaX, deltaY)
    }

    /**
     * Ejecuta un tick de inyección.
     * En Android real este método se invocaría con Handler.postDelayed(intervalMs).
     */
    @Synchronized
    fun flushTick(): Delta? {
        if (pendingMovements.isEmpty()) return null

        val totalX = pendingMovements.sumOf { it.x }
        val totalY = pendingMovements.sumOf { it.y }
        pendingMovements.clear()

        val delta = Delta(totalX, totalY)
        movementSink.inject(delta)
        return delta
    }
}

fun interface MovementSink {
    fun inject(delta: FFLowLatencyInjector.Delta)
}
