package cz.skola.meteodenik

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // kontrola balíčku aplikace
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("cz.skola.meteodenik", appContext.packageName)
    }
}