package com.bluecore.credit.service;

import com.bluecore.credit.dto.ClienteRegistroRequest;
import com.bluecore.credit.dto.ClienteResponse;
import com.bluecore.credit.exception.BusinessException;
import com.bluecore.credit.model.Cliente;
import com.bluecore.credit.model.Rol;
import com.bluecore.credit.repository.ClienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepository clienteRepository, PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ClienteResponse registrar(ClienteRegistroRequest request) {
        if (clienteRepository.existsByUsuario(request.usuario())) {
            throw new BusinessException("USUARIO_DUPLICADO",
                    "El usuario '" + request.usuario() + "' ya esta en uso");
        }
        if (clienteRepository.existsByCorreo(request.correo())) {
            throw new BusinessException("CORREO_DUPLICADO",
                    "El correo '" + request.correo() + "' ya esta registrado");
        }
        if (clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new BusinessException("IDENTIFICACION_DUPLICADA",
                    "La identificacion '" + request.identificacion() + "' ya esta registrada");
        }

        Cliente cliente = Cliente.builder()
                .nombre(request.nombre())
                .usuario(request.usuario())
                .correo(request.correo())
                .edad(request.edad())
                .sexo(request.sexo())
                .identificacion(request.identificacion())
                .telefono(request.telefono())
                .contrasena(passwordEncoder.encode(request.contrasena()))
                .rol(Rol.USUARIO)
                .build();

        Cliente guardado = clienteRepository.save(cliente);
        return toResponse(guardado);
    }

    private ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(
                c.getId(),
                c.getNombre(),
                c.getUsuario(),
                c.getCorreo(),
                c.getEdad(),
                c.getSexo(),
                c.getIdentificacion(),
                c.getTelefono()
        );
    }
}
