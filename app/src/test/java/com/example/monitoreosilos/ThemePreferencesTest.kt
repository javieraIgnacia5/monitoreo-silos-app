package com.example.monitoreosilos.settings

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ThemePreferencesTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()

        context.getSharedPreferences(
            "silocontrol_settings",
            Context.MODE_PRIVATE
        ).edit().clear().commit()

        ThemePreferences.init(context)
    }

    @Test
    fun iniciarSinTemaGuardadoUsaTemaAutomatico() {
        assertEquals(ThemeMode.SYSTEM, ThemePreferences.themeMode.value)
    }

    @Test
    fun guardarYRecuperarTemaClaro() {
        ThemePreferences.setTheme(context, ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, ThemePreferences.themeMode.value)

        ThemePreferences.init(context)

        assertEquals(ThemeMode.LIGHT, ThemePreferences.themeMode.value)
    }

    @Test
    fun guardarYRecuperarTemaOscuro() {
        ThemePreferences.setTheme(context, ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, ThemePreferences.themeMode.value)

        ThemePreferences.init(context)

        assertEquals(ThemeMode.DARK, ThemePreferences.themeMode.value)
    }

    @Test
    fun temaGuardadoInvalidoVuelveAlAutomatico() {
        context.getSharedPreferences(
            "silocontrol_settings",
            Context.MODE_PRIVATE
        ).edit().putString("theme_mode", "INVALIDO").commit()

        ThemePreferences.init(context)

        assertEquals(ThemeMode.SYSTEM, ThemePreferences.themeMode.value)
    }

    @Test
    fun comprobarEtiquetasDeLosTemas() {
        assertEquals("Automático", ThemeMode.SYSTEM.label)
        assertEquals("Claro", ThemeMode.LIGHT.label)
        assertEquals("Oscuro", ThemeMode.DARK.label)
    }
}
