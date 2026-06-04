package com.bluecore.credit.config;

import com.bluecore.credit.model.Cliente;
import com.bluecore.credit.model.Rol;
import com.bluecore.credit.repository.ClienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsuario;
    private final String adminContrasena;

    public DataSeeder(ClienteRepository clienteRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin.usuario}") String adminUsuario,
                      @Value("${app.admin.contrasena}") String adminContrasena) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsuario = adminUsuario;
        this.adminContrasena = adminContrasena;
    }

    @Override
    public void run(String... args) {
        if (clienteRepository.existsByUsuario(adminUsuario)) {
            return;
        }
        Cliente admin = Cliente.builder()
                .nombre("Administrador")
                .usuario(adminUsuario)
                .correo("admin@bluecore.com")
                .edad(30)
                .sexo("M")
                .identificacion("ADMIN-001")
                .telefono("000-000-0000")
                .contrasena(passwordEncoder.encode(adminContrasena))
                .rol(Rol.ADMINISTRADOR)
                .build();
        clienteRepository.save(admin);
        log.info("Administrador inicial creado con usuario: '{}'", adminUsuario);
    }
}
