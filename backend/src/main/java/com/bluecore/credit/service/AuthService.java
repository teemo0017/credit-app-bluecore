package com.bluecore.credit.service;

import com.bluecore.credit.dto.AuthResponse;
import com.bluecore.credit.dto.ClienteRegistroRequest;
import com.bluecore.credit.dto.LoginRequest;
import com.bluecore.credit.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ClienteService clienteService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       ClienteService clienteService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.clienteService = clienteService;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        String rol = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USUARIO");

        String token = jwtService.generateToken(request.username());
        return new AuthResponse(token, rol);
    }

    public AuthResponse registrarCliente(ClienteRegistroRequest request) {
        clienteService.registrar(request);
        String token = jwtService.generateToken(request.usuario());
        return new AuthResponse(token, "USUARIO");
    }
}
