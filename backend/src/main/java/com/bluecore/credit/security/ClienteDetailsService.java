package com.bluecore.credit.security;

import com.bluecore.credit.repository.ClienteRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteDetailsService implements UserDetailsService {

    private final ClienteRepository clienteRepository;

    public ClienteDetailsService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usuario) throws UsernameNotFoundException {
        return clienteRepository.findByUsuario(usuario)
                .map(c -> new User(
                        c.getUsuario(),
                        c.getContrasena(),
                        List.of(new SimpleGrantedAuthority("ROLE_" + c.getRol().name()))
                ))
                .orElseThrow(() -> new UsernameNotFoundException("Cliente no encontrado: " + usuario));
    }
}
