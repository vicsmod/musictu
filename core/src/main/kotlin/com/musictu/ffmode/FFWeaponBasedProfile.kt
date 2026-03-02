package com.musictu.ffmode

class FFWeaponBasedProfile {
    data class WeaponSens(val x: Float, val y: Float, val description: String)

    private val weaponProfiles = mapOf(
        "M1887" to WeaponSens(1.6f, 1.2f, "Flick rápido"),
        "MP40" to WeaponSens(1.3f, 1.0f, "Seguimiento de enemigos"),
        "SCAR" to WeaponSens(1.0f, 0.8f, "Control de retroceso"),
        "AWM" to WeaponSens(0.4f, 0.3f, "Puntería de sniper"),
        "UMP" to WeaponSens(1.2f, 1.0f, "Versátil"),
        "M1014" to WeaponSens(1.5f, 1.1f, "Escopeta de precisión"),
        "GROZA" to WeaponSens(1.1f, 0.9f, "Alto daño, control medio"),
        "AK" to WeaponSens(0.9f, 0.7f, "Mucho retroceso"),
    )

    fun getProfile(weaponName: String): WeaponSens? = weaponProfiles[weaponName]

    fun applyWeaponProfile(
        weaponName: String,
        manager: FFProSensitivityManager,
    ): FFProSensitivityManager.ApplyResult? {
        val profile = weaponProfiles[weaponName] ?: return null
        return manager.applySensitivity(profile.x, profile.y)
    }

    fun listWeapons(): Set<String> = weaponProfiles.keys
}
