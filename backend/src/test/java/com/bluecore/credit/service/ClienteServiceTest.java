package com.bluecore.credit.service;

import com.bluecore.credit.dto.ClienteRegistroRequest;
import com.bluecore.credit.dto.ClienteResponse;
import com.bluecore.credit.exception.BusinessException;
import com.bluecore.credit.model.Cliente;
import com.bluecore.credit.model.Rol;
import com.bluecore.credit.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock private ClienteRepository clienteRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private ClienteService service;

    private ClienteRegistroRequest requestValido() {
        return new ClienteRegistroRequest(
                "Juan Perez", "jperez", "juan@test.com",
                30, "M", "12345678", "7000-0000", "segura123");
    }

    private Cliente clienteGuardado() {
        return Cliente.builder()
                .id(1L).nombre("Juan Perez").usuario("jperez")
                .correo("juan@test.com").edad(30).sexo("M")
                .identificacion("12345678").telefono("7000-0000")
                .contrasena("$2a$hash").rol(Rol.USUARIO)
                .build();
    }

    // ── happy path ────────────────────────────────────────────────────────────

    @Test
    void registrar_debeGuardarClienteConRolUsuario() {
        when(clienteRepository.existsByUsuario(anyString())).thenReturn(false);
        when(clienteRepository.existsByCorreo(anyString())).thenReturn(false);
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$hash");
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteGuardado());

        ClienteResponse r = service.registrar(requestValido());

        assertThat(r.usuario()).isEqualTo("jperez");
        assertThat(r.nombre()).isEqualTo("Juan Perez");
        assertThat(r.id()).isEqualTo(1L);
    }

    @Test
    void registrar_debeEncriptarContrasena() {
        when(clienteRepository.existsByUsuario(anyString())).thenReturn(false);
        when(clienteRepository.existsByCorreo(anyString())).thenReturn(false);
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(passwordEncoder.encode("segura123")).thenReturn("$2a$hash");
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            assertThat(c.getContrasena()).isEqualTo("$2a$hash");
            c.setId(1L);
            return c;
        });

        service.registrar(requestValido());
    }

    // ── duplicados ────────────────────────────────────────────────────────────

    @Test
    void registrar_debeLanzarSiUsuarioDuplicado() {
        when(clienteRepository.existsByUsuario("jperez")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(requestValido()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("USUARIO_DUPLICADO"));
    }

    @Test
    void registrar_debeLanzarSiCorreoDuplicado() {
        when(clienteRepository.existsByUsuario(anyString())).thenReturn(false);
        when(clienteRepository.existsByCorreo("juan@test.com")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(requestValido()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("CORREO_DUPLICADO"));
    }

    @Test
    void registrar_debeLanzarSiIdentificacionDuplicada() {
        when(clienteRepository.existsByUsuario(anyString())).thenReturn(false);
        when(clienteRepository.existsByCorreo(anyString())).thenReturn(false);
        when(clienteRepository.existsByIdentificacion("12345678")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(requestValido()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("IDENTIFICACION_DUPLICADA"));
    }
}
