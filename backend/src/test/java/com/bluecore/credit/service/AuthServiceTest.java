package com.bluecore.credit.service;

import com.bluecore.credit.dto.AuthResponse;
import com.bluecore.credit.dto.ClienteRegistroRequest;
import com.bluecore.credit.dto.ClienteResponse;
import com.bluecore.credit.dto.LoginRequest;
import com.bluecore.credit.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private ClienteService clienteService;

    @InjectMocks private AuthService service;

    @Test
    void login_debeRetornarTokenYRolAdministrador() {
        Authentication auth = mock(Authentication.class);
        when(auth.getAuthorities()).thenAnswer(inv ->
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")));
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtService.generateToken("admin")).thenReturn("token-admin");

        AuthResponse r = service.login(new LoginRequest("admin", "admin1234"));

        assertThat(r.token()).isEqualTo("token-admin");
        assertThat(r.rol()).isEqualTo("ADMINISTRADOR");
    }

    @Test
    void login_debeRetornarTokenYRolUsuario() {
        Authentication auth = mock(Authentication.class);
        when(auth.getAuthorities()).thenAnswer(inv ->
                List.of(new SimpleGrantedAuthority("ROLE_USUARIO")));
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtService.generateToken("jperez")).thenReturn("token-usuario");

        AuthResponse r = service.login(new LoginRequest("jperez", "pass1234"));

        assertThat(r.token()).isEqualTo("token-usuario");
        assertThat(r.rol()).isEqualTo("USUARIO");
    }

    @Test
    void login_debeFallbackARolUsuarioSiSinAuthorities() {
        Authentication auth = mock(Authentication.class);
        when(auth.getAuthorities()).thenAnswer(inv -> List.of());
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtService.generateToken(any())).thenReturn("token");

        AuthResponse r = service.login(new LoginRequest("x", "y"));

        assertThat(r.rol()).isEqualTo("USUARIO");
    }

    @Test
    void registrarCliente_debeRetornarTokenConRolUsuario() {
        ClienteRegistroRequest req = new ClienteRegistroRequest(
                "Juan", "jperez", "j@test.com", 25, "M", "123", "7000", "pass1234");
        when(clienteService.registrar(req)).thenReturn(
                new ClienteResponse(1L, "Juan", "jperez", "j@test.com", 25, "M", "123", "7000"));
        when(jwtService.generateToken("jperez")).thenReturn("token-nuevo");

        AuthResponse r = service.registrarCliente(req);

        assertThat(r.token()).isEqualTo("token-nuevo");
        assertThat(r.rol()).isEqualTo("USUARIO");
    }
}
