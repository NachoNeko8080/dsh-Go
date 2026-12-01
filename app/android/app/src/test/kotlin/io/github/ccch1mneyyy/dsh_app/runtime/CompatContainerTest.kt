package io.github.ccch1mneyyy.dsh_app.runtime

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompatContainerTest {
    @Test fun harmonyHostWithAPKIsACompatibilityContainer() {
        assertTrue(CompatContainer.detect { key -> if (key == CompatContainer.HARMONY) "7.0.0.111" else null })
    }

    @Test fun plainAndroidIsNotAContainer() {
        assertFalse(
            CompatContainer.detect { key ->
                when (key) {
                    "ro.build.version.release" -> "16"
                    "ro.build.version.sdk" -> "36"
                    else -> null
                }
            },
        )
    }

    @Test fun anEmptiedPropertyDoesNotCount() {
        assertFalse(CompatContainer.detect { "" })
        assertFalse(CompatContainer.detect { "   " })
    }
}
