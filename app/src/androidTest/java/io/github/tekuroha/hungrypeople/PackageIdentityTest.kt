package io.github.tekuroha.hungrypeople

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PackageIdentityTest {
    @Test
    fun packageIdentity() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("io.github.tekuroha.hungrypeople", context.packageName)
    }
}
