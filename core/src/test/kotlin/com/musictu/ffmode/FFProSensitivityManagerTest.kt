package com.musictu.ffmode

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FFProSensitivityManagerTest {
    @Test
    fun `sanitize clamps range between 0_01 and 10_0`() {
        val manager = FFProSensitivityManager(
            environment = FakeEnvironment(false, true),
            idcStrategy = IdcSensitivityStrategy { true },
            pointerStrategy = PointerSensitivityStrategy { true },
        )

        val low = manager.sanitize(-9f, 0f)
        val high = manager.sanitize(99f, 999f)

        assertEquals(0.01f, low.xFactor)
        assertEquals(0.01f, low.yFactor)
        assertEquals(10.0f, high.xFactor)
        assertEquals(10.0f, high.yFactor)
    }

    @Test
    fun `uses root strategy when root is available`() {
        var idcCalled = false
        var pointerCalled = false

        val manager = FFProSensitivityManager(
            environment = FakeEnvironment(hasRoot = true, androidO = true),
            idcStrategy = IdcSensitivityStrategy {
                idcCalled = true
                true
            },
            pointerStrategy = PointerSensitivityStrategy {
                pointerCalled = true
                true
            },
        )

        val result = manager.applySensitivity(1.2f, 1.1f)
        assertTrue(result is FFProSensitivityManager.ApplyResult.AppliedViaIdc)
        assertTrue(idcCalled)
        assertTrue(!pointerCalled)
    }

    private data class FakeEnvironment(
        val hasRoot: Boolean,
        val androidO: Boolean,
    ) : Environment {
        override fun hasRootAccess(): Boolean = hasRoot
        override fun isAndroidOOrAbove(): Boolean = androidO
    }
}
