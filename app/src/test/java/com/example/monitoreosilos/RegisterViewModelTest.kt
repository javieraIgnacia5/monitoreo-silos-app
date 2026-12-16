package com.example.monitoreosilos

import com.example.monitoreosilos.data.repository.UserRepository
import com.example.monitoreosilos.viewmodel.RegisterViewModel
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.verify
import io.mockk.unmockkObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RegisterViewModelTest {

    @Before
    fun setUp() {
        mockkObject(UserRepository)
    }

    @After
    fun tearDown() {
        unmockkObject(UserRepository)
    }

    @Test
    fun cambiosDeCamposActualizanEstado() {
        val vm = RegisterViewModel()

        vm.onNameChange("Javiera Perez")
        vm.onEmailChange("javiera@test.cl")
        vm.onPasswordChange("Clave123")
        vm.onConfirmChange("Clave123")

        assertEquals("Javiera Perez", vm.state.value.name)
        assertEquals("javiera@test.cl", vm.state.value.email)
        assertEquals("Clave123", vm.state.value.password)
        assertEquals("Clave123", vm.state.value.confirm)
    }

    @Test
    fun submitConCamposVaciosMuestraErrores() {
        every { UserRepository.emailExists(any()) } returns false

        val vm = RegisterViewModel()
        vm.onSubmit()

        assertFalse(vm.state.value.success)
        assertNotNull(vm.state.value.nameError)
        assertNotNull(vm.state.value.emailError)
        assertNotNull(vm.state.value.passwordError)
        assertNotNull(vm.state.value.confirmError)
        assertNotNull(vm.state.value.termsError)
    }

    @Test
    fun corregirNombreLimpiaError() {
        val vm = RegisterViewModel()
        vm.onSubmit()

        vm.onNameChange("Javiera Perez")

        assertNull(vm.state.value.nameError)
    }

    @Test
    fun corregirCorreoLimpiaError() {
        every { UserRepository.emailExists(any()) } returns false

        val vm = RegisterViewModel()
        vm.onSubmit()
        vm.onEmailChange("javiera@test.cl")

        assertNull(vm.state.value.emailError)
    }

    @Test
    fun corregirContrasenaLimpiaErrores() {
        val vm = RegisterViewModel()
        vm.onSubmit()

        vm.onPasswordChange("Clave123")

        assertNull(vm.state.value.passwordError)
    }

    @Test
    fun corregirConfirmacionLimpiaError() {
        val vm = RegisterViewModel()
        vm.onPasswordChange("Clave123")
        vm.onSubmit()

        vm.onConfirmChange("Clave123")

        assertNull(vm.state.value.confirmError)
    }

    @Test
    fun aceptarTerminosLimpiaError() {
        val vm = RegisterViewModel()
        vm.onSubmit()

        vm.onTermsChange(true)

        assertTrue(vm.state.value.acceptedTerms)
        assertNull(vm.state.value.termsError)
    }

    @Test
    fun rechazarTerminosConservaError() {
        val vm = RegisterViewModel()
        vm.onSubmit()

        vm.onTermsChange(false)

        assertNotNull(vm.state.value.termsError)
    }

    @Test
    fun correoExistenteMuestraError() {
        every { UserRepository.emailExists("javiera@test.cl") } returns true

        val vm = RegisterViewModel()
        vm.onNameChange("Javiera Perez")
        vm.onEmailChange("javiera@test.cl")
        vm.onPasswordChange("Clave123")
        vm.onConfirmChange("Clave123")
        vm.onTermsChange(true)
        vm.onSubmit()

        assertFalse(vm.state.value.success)
        assertEquals("Este correo ya está registrado", vm.state.value.emailError)
    }

    @Test
    fun registroCorrectoMarcaSuccessYRegistraUsuario() {
        every { UserRepository.emailExists("javiera@test.cl") } returns false
        every {
            UserRepository.register("Javiera Perez", "javiera@test.cl", "Clave123")
        } returns Unit

        val vm = RegisterViewModel()
        vm.onNameChange("Javiera Perez")
        vm.onEmailChange("javiera@test.cl")
        vm.onPasswordChange("Clave123")
        vm.onConfirmChange("Clave123")
        vm.onTermsChange(true)
        vm.onSubmit()

        assertTrue(vm.state.value.success)
        assertNull(vm.state.value.nameError)
        assertNull(vm.state.value.emailError)
        assertNull(vm.state.value.passwordError)
        assertNull(vm.state.value.confirmError)
        assertNull(vm.state.value.termsError)

        verify(exactly = 1) {
            UserRepository.register("Javiera Perez", "javiera@test.cl", "Clave123")
        }
    }
}
