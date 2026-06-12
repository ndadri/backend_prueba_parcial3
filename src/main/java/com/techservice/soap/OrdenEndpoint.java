package com.techservice.soap;

import com.techservice.entity.OrdenTrabajo;
import com.techservice.service.OrdenTrabajoService;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/**
 * OrdenEndpoint — Endpoint SOAP para técnicos de campo.
 *
 * Operación expuesta: completarOrden
 * → Equivalente a PUT /ordenes/{id}/completar en REST.
 * → Accesible SOLO vía SOAP con autenticación JAAS (rol TECNICO).
 * → La seguridad es validada por Wss4jSecurityInterceptor →
 * SoapJaasCallbackHandler
 * → UsuarioService (SRP cumplido: misma lógica de autenticación).
 *
 * Namespace: http://techservice.com/ws
 */
@Slf4j
@Endpoint
@RequiredArgsConstructor
public class OrdenEndpoint {

    private static final String NAMESPACE_URI = "http://techservice.com/ws";

    private final OrdenTrabajoService ordenService;

    /**
     * Procesa la solicitud SOAP para completar una orden de trabajo.
     * Antes de llegar aquí, el Wss4jSecurityInterceptor ya validó
     * las credenciales del técnico contra UsuarioService.
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "completarOrdenRequest")
    @ResponsePayload
    public CompletarOrdenResponse completarOrden(
            @RequestPayload CompletarOrdenRequest request) {

        log.info("SOAP — Técnico '{}' solicita completar orden #{}",
                request.getTecnicoUsername(), request.getOrdenId());

        CompletarOrdenResponse response = new CompletarOrdenResponse();

        try {
            OrdenTrabajo orden = ordenService.completarOrden(request.getOrdenId());
            response.setOrdenId(orden.getId());
            response.setEstado(orden.getEstado());
            response.setMensaje("Orden #" + orden.getId() + " completada exitosamente.");
            response.setExitoso(true);
            log.info("SOAP — Orden #{} completada por técnico '{}'",
                    orden.getId(), request.getTecnicoUsername());

        } catch (Exception ex) {
            log.error("SOAP — Error al completar orden #{}: {}", request.getOrdenId(), ex.getMessage());
            response.setOrdenId(request.getOrdenId());
            response.setEstado("ERROR");
            response.setMensaje("Error: " + ex.getMessage());
            response.setExitoso(false);
        }

        return response;
    }

    // ─── DTOs JAXB (mapean al XSD) ────────────────────────────────────────────

    @XmlRootElement(name = "completarOrdenRequest", namespace = NAMESPACE_URI)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class CompletarOrdenRequest {
        @XmlElement(required = true)
        private Long ordenId;
        @XmlElement(required = true)
        private String tecnicoUsername;

        public Long getOrdenId() {
            return ordenId;
        }

        public String getTecnicoUsername() {
            return tecnicoUsername;
        }

        public void setOrdenId(Long id) {
            this.ordenId = id;
        }

        public void setTecnicoUsername(String u) {
            this.tecnicoUsername = u;
        }
    }

    @XmlRootElement(name = "completarOrdenResponse", namespace = NAMESPACE_URI)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class CompletarOrdenResponse {
        private Long ordenId;
        private String estado;
        private String mensaje;
        private boolean exitoso;

        public Long getOrdenId() {
            return ordenId;
        }

        public String getEstado() {
            return estado;
        }

        public String getMensaje() {
            return mensaje;
        }

        public boolean isExitoso() {
            return exitoso;
        }

        public void setOrdenId(Long id) {
            this.ordenId = id;
        }

        public void setEstado(String e) {
            this.estado = e;
        }

        public void setMensaje(String m) {
            this.mensaje = m;
        }

        public void setExitoso(boolean ex) {
            this.exitoso = ex;
        }
    }
}
