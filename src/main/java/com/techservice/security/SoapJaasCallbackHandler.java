package com.techservice.security;

import com.techservice.entity.Usuario;
import com.techservice.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.ws.soap.security.callback.AbstractCallbackHandler;

import org.apache.wss4j.common.ext.WSPasswordCallback;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.callback.UnsupportedCallbackException;
import java.io.IOException;
import java.util.Optional;

/**
 * SoapJaasCallbackHandler — autentica peticiones SOAP/WS-Security.
 *
 * PILAR ARQUITECTÓNICO (SRP cumplido):
 * ► Delega la validación de credenciales al UsuarioService compartido.
 * ► NO replica ninguna lógica de BD ni de contraseñas.
 * ► Solo gestiona el protocolo de callbacks de JAAS.
 *
 * Flujo:
 * 1. Spring WS intercepta la petición SOAP con encabezado WS-Security.
 * 2. Extrae username/password del encabezado UsernameToken.
 * 3. Llama a handle() → delega a UsuarioService para validar.
 * 4. Verifica que el usuario tenga rol TECNICO.
 *
 * Integración: inyectado en WebServiceConfig como interceptor de seguridad.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SoapJaasCallbackHandler extends AbstractCallbackHandler {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    @Override
    protected void handleInternal(Callback callback)
            throws IOException, UnsupportedCallbackException {

        if (callback instanceof WSPasswordCallback wsCallback) {
            // Spring WS (WSS4J) llama a este callback para validar el UsernameToken
            String username = wsCallback.getIdentifier();
            String password = wsCallback.getPassword(); // Contraseña en texto plano enviada por el cliente

            log.debug("SOAP Auth — Validando credenciales para técnico: {}", username);

            Optional<Usuario> usuarioOpt = usuarioService.buscarPorUsername(username);

            if (usuarioOpt.isEmpty()) {
                log.warn("SOAP Auth — Usuario '{}' no existe", username);
                throw new IOException("Credenciales SOAP inválidas para: " + username);
            }

            Usuario usuario = usuarioOpt.get();

            // Validar rol TECNICO (solo técnicos acceden a SOAP)
            if (!"TECNICO".equalsIgnoreCase(usuario.getRol())) {
                log.warn("SOAP Auth — Usuario '{}' no tiene rol TECNICO (tiene: {})",
                        username, usuario.getRol());
                throw new IOException("Acceso SOAP denegado: rol insuficiente para " + username);
            }

            // Validar la contraseña usando BCrypt
            if (password == null || !passwordEncoder.matches(password, usuario.getPassword())) {
                log.warn("SOAP Auth — Contraseña incorrecta para técnico: {}", username);
                throw new IOException("Credenciales SOAP inválidas para: " + username);
            }

            // Si es correcto, establecemos la contraseña esperada igual a la enviada
            // para que la validación interna de WSS4J sea exitosa.
            wsCallback.setPassword(password);
            log.info("SOAP Auth — Credenciales verificadas exitosamente para técnico '{}'", username);

        } else if (callback instanceof NameCallback nameCallback) {
            // Solo logueamos; el username ya viene en el callback
            log.debug("SOAP Auth — Usuario solicitado: {}", nameCallback.getName());

        } else if (callback instanceof PasswordCallback passwordCallback) {
            String username = passwordCallback.getPrompt();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorUsername(username);
            if (usuarioOpt.isPresent()) {
                passwordCallback.setPassword(usuarioOpt.get().getPassword().toCharArray());
            }

        } else {
            throw new UnsupportedCallbackException(callback,
                    "Callback no soportado: " + callback.getClass().getName());
        }
    }
}
