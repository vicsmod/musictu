package com.musictu.ffmode

/**
 * Controla sensibilidad X/Y para el modo de juego.
 *
 * Esta implementación separa estrategias por capacidad del dispositivo:
 * - Root (si existe) para configuración a bajo nivel.
 * - Pointer capture (sin root) para procesar deltas raw de mouse dentro de la app.
 */
class FFProSensitivityManager(
    private val environment: Environment,
    private val idcStrategy: IdcSensitivityStrategy,
    private val pointerStrategy: PointerSensitivityStrategy,
) {
    data class Sensitivity(val xFactor: Float, val yFactor: Float)

    sealed class ApplyResult {
        data object AppliedViaIdc : ApplyResult()
        data object AppliedViaPointerCapture : ApplyResult()
        data class NotSupported(val reason: String) : ApplyResult()
    }

    fun applySensitivity(xFactor: Float, yFactor: Float): ApplyResult {
        val sanitized = sanitize(xFactor, yFactor)

        if (environment.hasRootAccess()) {
            return if (idcStrategy.apply(sanitized)) {
                ApplyResult.AppliedViaIdc
            } else {
                ApplyResult.NotSupported("Fallo al aplicar estrategia IDC")
            }
        }

        if (environment.isAndroidOOrAbove()) {
            return if (pointerStrategy.apply(sanitized)) {
                ApplyResult.AppliedViaPointerCapture
            } else {
                ApplyResult.NotSupported("Fallo al aplicar pointer capture")
            }
        }

        return ApplyResult.NotSupported("Android no compatible para modo sin root")
    }

    fun sanitize(xFactor: Float, yFactor: Float): Sensitivity {
        return Sensitivity(
            xFactor = xFactor.coerceIn(MIN_SENSITIVITY, MAX_SENSITIVITY),
            yFactor = yFactor.coerceIn(MIN_SENSITIVITY, MAX_SENSITIVITY),
        )
    }

    companion object {
        const val MIN_SENSITIVITY = 0.01f
        const val MAX_SENSITIVITY = 10.0f
    }
}

interface Environment {
    fun hasRootAccess(): Boolean
    fun isAndroidOOrAbove(): Boolean
}

fun interface IdcSensitivityStrategy {
    fun apply(sensitivity: FFProSensitivityManager.Sensitivity): Boolean
}

fun interface PointerSensitivityStrategy {
    fun apply(sensitivity: FFProSensitivityManager.Sensitivity): Boolean
}
