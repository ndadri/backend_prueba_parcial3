package com.techservice.service;

import com.techservice.entity.Usuario;
import com.techservice.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * UsuarioService — ÚNICO servicio compartido para validación de credenciales.
 *
 * Principio de Responsabilidad Única (SRP):
 *   - Este servicio es la ÚNICA fuente de verdad de usuarios.
 *   - Implementa UserDetailsService para integración con Spring Security (JWT).
 *   - Es inyectado directamente por SoapJaasCallbackHandler (SOAP/JAAS).
 *   - NO existe ninguna otra lógica de autenticación en el sistema.
 *
 * Canal REST (JWT)  → SecurityConfig → JwtFilter → consume loadUserByUsername()
 * Canal SOAP (JAAS) → SoapJaasCallbackHandler → consume validateCredentials()
 */
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // ─── Contrato Spring Security (UserDetailsService) ────────────────────────

    /**
     * Carga el UserDetails para el sistema de seguridad de Spring.
     * Usado por el filtro JWT en autenticación REST.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = buscarPorUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + username));

        log.debug("Usuario '{}' cargado con rol '{}'", username, usuario.getRol());

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol())))
                .build();
    }

    // ─── API interna compartida ────────────────────────────────────────────────

    /**
     * Busca un Usuario por username.
     * Usado tanto por JWT como por el CallbackHandler de JAAS.
     *
     * @param username nombre de usuario
     * @return Optional con la entidad Usuario si existe
     */
    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    /**
     * Verifica si un usuario tiene el rol especificado.
     * Usado por el SoapJaasCallbackHandler para validar rol TECNICO.
     *
     * @param username nombre de usuario
     * @param rolRequerido rol a verificar (sin prefijo ROLE_)
     * @return true si el usuario existe y posee el rol indicado
     */
    public boolean tieneRol(String username, String rolRequerido) {
        return buscarPorUsername(username)
                .map(u -> u.getRol().equalsIgnoreCase(rolRequerido))
                .orElse(false);
    }

    /**
     * Crea un nuevo usuario en la base de datos con contraseña cifrada.
     */
    @Transactional
    public Usuario crearUsuario(String username, String password, String rol) {
        if (usuarioRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe: " + username);
        }
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol.toUpperCase());
        return usuarioRepository.save(usuario);
    }
}
