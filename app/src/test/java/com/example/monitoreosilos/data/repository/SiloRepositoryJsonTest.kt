package com.example.monitoreosilos.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.monitoreosilos.data.repository.SiloRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SiloRepositoryJsonTest {

    private lateinit var context: Context
    private lateinit var preferencias: SharedPreferences
    private lateinit var campoPrefs: java.lang.reflect.Field
    private var prefsAnteriores: Any? = null

    @Before
    fun preparar() {
        context = RuntimeEnvironment.getApplication()
        campoPrefs = SiloRepository::class.java.getDeclaredField("prefs")
        campoPrefs.isAccessible = true
        prefsAnteriores = campoPrefs.get(SiloRepository)

        preferencias = context.getSharedPreferences(
            "silocontrol-pruebas-json",
            Context.MODE_PRIVATE
        )
        preferencias.edit().clear().commit()
        campoPrefs.set(SiloRepository, preferencias)
    }

    @After
    fun restaurar() {
        campoPrefs.set(SiloRepository, prefsAnteriores)
        preferencias.edit().clear().commit()
    }

    private fun ejecutar(nombre: String): Any? {
        val metodo = SiloRepository::class.java.getDeclaredMethod(nombre)
        metodo.isAccessible = true
        return metodo.invoke(SiloRepository)
    }

    @Test
    fun loadSilosSinDatosDevuelveNull() {
        assertNull(ejecutar("loadSilos"))
    }

    @Test
    fun loadSilosJsonIncorrectoDevuelveNull() {
        preferencias.edit().putString("silos", "{incorrecto").commit()
        assertNull(ejecutar("loadSilos"))
    }

    @Test
    fun loadSilosJsonValidoDevuelveUnSilo() {
        val json = """[{"id":"S1","name":"Silo Maiz","grain":"Maiz","farm":"Predio","capacity":320,"current":150.0,"updatedAt":"2026-12-15"}]"""
        preferencias.edit().putString("silos", json).commit()

        val resultado = ejecutar("loadSilos") as List<*>

        assertEquals(1, resultado.size)
    }

    @Test
    fun loadMovementsSinDatosDevuelveNull() {
        assertNull(ejecutar("loadMovements"))
    }

    @Test
    fun loadMovementsJsonIncorrectoDevuelveNull() {
        preferencias.edit().putString("movements", "{incorrecto").commit()
        assertNull(ejecutar("loadMovements"))
    }

    @Test
    fun loadMovementsJsonValidoDevuelveUnMovimiento() {
        val json = """[{"id":1,"siloId":"S1","siloName":"Silo Maiz","grain":"Maiz","type":"INGRESO","tons":10.0,"date":"2026-12-15","notes":"Prueba"}]"""
        preferencias.edit().putString("movements", json).commit()

        val resultado = ejecutar("loadMovements") as List<*>

        assertEquals(1, resultado.size)
    }
}
