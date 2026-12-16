package com.example.monitoreosilos.data.repository

import android.content.Context
import androidx.room.Room
import com.example.monitoreosilos.data.SampleData
import com.example.monitoreosilos.data.local.SiloDatabase
import com.example.monitoreosilos.data.remote.SiloRemoteDataSource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SiloRepositoryInitTest {

    private lateinit var context: Context
    private lateinit var database: SiloDatabase
    private lateinit var remote: SiloRemoteDataSource

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()

        database = Room.inMemoryDatabaseBuilder(
            context,
            SiloDatabase::class.java
        ).allowMainThreadQueries().build()

        remote = mockk(relaxed = true)
        coEvery { remote.obtenerSilos() } returns SampleData.silos

        SiloRepository.remoteDataSource = remote

        context.getSharedPreferences(
            "silocontrol",
            Context.MODE_PRIVATE
        ).edit().clear().commit()

        val prefs = SiloRepository::class.java.getDeclaredField("prefs")
        prefs.isAccessible = true
        prefs.set(SiloRepository, null)

        val db = SiloRepository::class.java.getDeclaredField("database")
        db.isAccessible = true
        db.set(SiloRepository, database)

        val ready = SiloRepository::class.java.getDeclaredField("_isReady")
        ready.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val flow = ready.get(SiloRepository) as kotlinx.coroutines.flow.MutableStateFlow<Boolean>
        flow.value = false
    }

    @After
    fun tearDown() {
        database.close()
        SiloRepository.remoteDataSource = SiloRemoteDataSource()
    }

    @Test
    fun initMigraDatosYCargaRoom() = runBlocking {
        SiloRepository.init(context)

        repeat(100) {
            if (!SiloRepository.isReady.value) {
                delay(50)
            }
        }

        assertTrue(SiloRepository.isReady.value)
        assertTrue(SiloRepository.silos.value.isNotEmpty())
    }
}


