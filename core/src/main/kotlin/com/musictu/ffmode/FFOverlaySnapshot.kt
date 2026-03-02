package com.musictu.ffmode

/**
 * Modelo de datos para overlay en tiempo real.
 * Se mantiene independiente de Android para poder probar lógica.
 */
data class FFOverlaySnapshot(
    val fps: Int,
    val pingMs: Int,
    val batteryTempC: Float,
    val sensitivityX: Float,
    val sensitivityY: Float,
) {
    fun temperatureAlertLevel(): AlertLevel {
        return when {
            batteryTempC >= 65f -> AlertLevel.CRITICAL
            batteryTempC >= 58f -> AlertLevel.WARNING
            else -> AlertLevel.NORMAL
        }
    }

    enum class AlertLevel {
        NORMAL,
        WARNING,
        CRITICAL,
    }
}
