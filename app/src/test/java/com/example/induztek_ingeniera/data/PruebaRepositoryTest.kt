package com.example.induztek_ingeniera.data

import com.example.induztek_ingeniera.Datos
import com.example.induztek_ingeniera.data.local.PruebaDao
import com.example.induztek_ingeniera.data.local.toEntity
import com.example.induztek_ingeniera.data.repository.PruebaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

/** Repositorio local (Room): el DAO se simula con MockK. */
class PruebaRepositoryTest {

    private val dao = mockk<PruebaDao>()
    private val repo = PruebaRepository(dao)

    @Test
    fun observar_convierte_las_filas_al_modelo() = runTest {
        every { dao.observarTodas() } returns flowOf(listOf(Datos.prueba(id = 7).toEntity()))
        assertEquals(7L, repo.observarPruebas().first().single().id)
    }

    @Test
    fun guardar_devuelve_el_id_generado() = runTest {
        coEvery { dao.insertar(any()) } returns 42L
        assertEquals(42L, repo.guardar(Datos.prueba(id = 0)))
    }

    @Test
    fun obtener_devuelve_null_si_no_existe() = runTest {
        coEvery { dao.obtenerPorId(1) } returns Datos.prueba().toEntity()
        coEvery { dao.obtenerPorId(99) } returns null
        assertEquals("TR-0142", repo.obtener(1)?.codigoEquipo)
        assertNull(repo.obtener(99))
    }

    @Test
    fun actualizar_devuelve_true_solo_si_cambio_una_fila() = runTest {
        val prueba = Datos.prueba(id = 5)
        coEvery { dao.actualizar(prueba.toEntity()) } returns 1
        assertTrue(repo.actualizar(prueba))
        coEvery { dao.actualizar(prueba.toEntity()) } returns 0              // No existía
        assertFalse(repo.actualizar(prueba))
    }

    @Test
    fun eliminar_envia_la_fila_al_dao() = runTest {
        val prueba = Datos.prueba(id = 5)
        coEvery { dao.eliminar(any()) } returns 1
        assertTrue(repo.eliminar(prueba))
        coVerify { dao.eliminar(prueba.toEntity()) }
        coEvery { dao.eliminar(any()) } returns 0
        assertFalse(repo.eliminar(prueba))
    }
}
