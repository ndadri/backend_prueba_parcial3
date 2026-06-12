package com.techservice.security;

import com.techservice.entity.Usuario;
import com.techservice.service.UsuarioService;
import lombok.extern.slf4j.Slf4j;
import org.apache.wss4j.common.ext.WSSecurityException;
import org.apache.wss4j.dom.handler.RequestData;
import org.apache.wss4j.dom.message.token.UsernameToken;
import org.apache.wss4j.dom.validate.Credential;
import org.apache.wss4j.dom.validate.UsernameTokenValidator;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

/**
 * BCryptUsernameTokenValidator — Validador personalizado de UsernameToken de WSS4J.
 *
 * Utiliza el helper estático SpringContextHelper para obtener los servicios y
 * validar la contraseña en texto plano contra el hash BCrypt de la base de datos.
 */
@Slf4j
public class BCryptUsernameTokenValidator extends UsernameTokenValidator {

    @Override
    public Credential validate(Credential credential, RequestData data) throws WSSecurityException {
        // 1. Obtener los datos del token
        UsernameToken usernameToken = credential.getUsernametoken();
        if (usernameToken == null) {
            log.warn("SOAP Auth — No se encontró UsernameToken en el objeto Credential.");
            throw new WSSecurityException(WSSecurityException.ErrorCode.FAILED_AUTHENTICATION);
        }

        String username = usernameToken.getName();
        String password = usernameToken.getPassword(); // Contraseña en texto plano enviada en la petición

        log.debug("SOAP Auth — Validando credenciales para técnico: {}", username);

        // 2. Obtener beans de Spring mediante el helper estático
        UsuarioService usuarioService = SpringContextHelper.getBean(UsuarioService.class);
        PasswordEncoder passwordEncoder = SpringContextHelper.getBean(PasswordEncoder.class);

        // 3. Buscar usuario en base de datos
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorUsername(username);
        if (usuarioOpt.isEmpty()) {
            log.warn("SOAP Auth — Usuario '{}' no existe", username);
            throw new WSSecurityException(WSSecurityException.ErrorCode.FAILED_AUTHENTICATION);
        }

        Usuario usuario = usuarioOpt.get();

        // 4. Validar rol TECNICO (solo técnicos acceden a SOAP)
        if (!"TECNICO".equalsIgnoreCase(usuario.getRol())) {
            log.warn("SOAP Auth — Acceso SOAP denegado: Usuario '{}' no tiene rol TECNICO (tiene: {})",
                    username, usuario.getRol());
            throw new WSSecurityException(WSSecurityException.ErrorCode.FAILED_AUTHENTICATION);
        }

        // 5. Validar contraseña cifrada con BCrypt
        if (password == null || !passwordEncoder.matches(password, usuario.getPassword())) {
            log.warn("SOAP Auth — Contraseña incorrecta para técnico: {}", username);
            throw new WSSecurityException(WSSecurityException.ErrorCode.FAILED_AUTHENTICATION);
        }

        log.info("SOAP Auth — Credenciales verificadas exitosamente para técnico '{}'", username);

        // Retornar el credential para indicar éxito
        return credential;
    }
}
