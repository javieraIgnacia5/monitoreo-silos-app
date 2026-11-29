package com.example.monitoreosilos

import com.example.monitoreosilos.data.repository.UserRepository
import com.example.monitoreosilos.viewmodel.LoginViewModel
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    @Before
    fun setUp() {
        mockkObject(UserRepository)
    }

    @After
    fun tearDown() {
        unmockkObject(UserRepository)
    }

    @Test
    fun `onSubmit detecta campos invalidos y limpia errores al corregir`() {
        val viewModel = LoginViewModel()
        viewModel.onEmailChange("correo-invalido")
        viewModel.onPasswordChange("")
        viewModel.onSubmit()

        assertFalse(viewModel.state.value.success)
        assertNotNull(viewModel.state.value.emailError)
        assertNotNull(viewModel.state.value.passwordError)

        viewModel.onEmailChange("operador@silocontrol.cl")
        viewModel.onPasswordChange("clave123")
        assertNull(viewModel.state.value.emailError)
        assertNull(viewModel.state.value.passwordError)
    }

    @Test
    fun `onSubmit muestra error de credenciales cuando login devuelve false`() {
        every { UserRepository.login("operador@silocontrol.cl", "mala") } returns false

        val viewModel = LoginViewModel()
        viewModel.onEmailChange("operador@silocontrol.cl")
        viewModel.onPasswordChange("mala")
        viewModel.onSubmit()

        assertFalse(viewModel.state.value.success)
        assertEquals("Correo o contraseña incorrectos", viewModel.state.value.passwordError)
    }

    @Test
    fun `onSubmit marca success true cuando las credenciales son correctas`() {
        every { UserRepository.login("operador@silocontrol.cl", "Pass2026") } returns true

        val viewModel = LoginViewModel()
        viewModel.onEmailChange("operador@silocontrol.cl")
        viewModel.onPasswordChange("Pass2026")
        viewModel.onSubmit()

        assertTrue(viewModel.state.value.success)
        assertNull(viewModel.state.value.emailError)
        assertNull(viewModel.state.value.passwordError)
    }
}