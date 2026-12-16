package com.example.monitoreosilos.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

@RunWith(RobolectricTestRunner::class)
class SiloPhotoStorageTest {

    private lateinit var context: Context
    private lateinit var sourceFile: File
    private lateinit var sourceUri: Uri

    @Before
    fun preparar() {
        context = RuntimeEnvironment.getApplication()

        sourceFile = File(context.cacheDir, "foto_prueba.jpg")
        sourceFile.writeBytes(byteArrayOf(1, 2, 3, 4, 5))
        sourceUri = Uri.fromFile(sourceFile)
    }

@Test
    fun obtenerFotoInexistenteDevuelveNull() {
        assertNull(SiloPhotoStorage.getPhoto(context, "SILO_INEXISTENTE"))
    }

    @Test
    fun guardarFotoYRecuperarla() {
        assertTrue(SiloPhotoStorage.savePhoto(context, "S1", sourceUri))

        val saved = SiloPhotoStorage.getPhoto(context, "S1")

        assertNotNull(saved)
        assertArrayEquals(sourceFile.readBytes(), saved!!.readBytes())
    }

    @Test
    fun guardarFotoConIdentificadorEspecial() {
        assertTrue(SiloPhotoStorage.savePhoto(context, "S/1 prueba", sourceUri))

        val saved = SiloPhotoStorage.getPhoto(context, "S/1 prueba")

        assertNotNull(saved)
        assertTrue(saved!!.name.contains("S_1_prueba"))
    }

    @Test
    fun guardarFotoConUriInvalidaDevuelveFalse() {
        val uriInvalida = Uri.parse("content://archivo/inexistente")

        assertFalse(
            SiloPhotoStorage.savePhoto(context, "S2", uriInvalida)
        )
    }

    @Test
    fun eliminarFotoExistenteDevuelveTrue() {
        assertTrue(SiloPhotoStorage.savePhoto(context, "S3", sourceUri))

        assertTrue(SiloPhotoStorage.deletePhoto(context, "S3"))
        assertNull(SiloPhotoStorage.getPhoto(context, "S3"))
    }

    @Test
    fun eliminarFotoInexistenteDevuelveTrue() {
        assertTrue(SiloPhotoStorage.deletePhoto(context, "SILO_SIN_FOTO"))
    }
}


