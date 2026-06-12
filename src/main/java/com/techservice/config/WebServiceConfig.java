package com.techservice.config;

import com.techservice.security.SoapJaasCallbackHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.List;

/**
 * WebServiceConfig — Configuración de Spring Web Services (SOAP).
 *
 * Responsabilidades:
 * 1. Registrar el MessageDispatcherServlet en /ws/**
 * 2. Definir el WSDL automático desde el XSD
 * 3. Configurar el interceptor WS-Security con el SoapJaasCallbackHandler
 * que delega al UsuarioService compartido.
 *
 * El interceptor Wss4jSecurityInterceptor valida el UsernameToken
 * del encabezado SOAP y llama al CallbackHandler para verificar
 * credenciales — sin duplicar lógica de autenticación.
 */
@EnableWs
@Configuration
@RequiredArgsConstructor
public class WebServiceConfig extends WsConfigurerAdapter {

    private final SoapJaasCallbackHandler soapJaasCallbackHandler;

    // ── Servlet SOAP ───────────────────────────────────────────────────────────

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext context) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    // ── WSDL automático ────────────────────────────────────────────────────────

    @Bean(name = "techservice")
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema techserviceSchema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("TechServicePort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace("http://techservice.com/ws");
        definition.setSchema(techserviceSchema);
        return definition;
    }

    @Bean
    public XsdSchema techserviceSchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/techservice.xsd"));
    }

    // ── Interceptor WS-Security (JAAS) ─────────────────────────────────────────

    /**
     * Interceptor de seguridad WSS4J que autentica el UsernameToken
     * del encabezado SOAP usando el SoapJaasCallbackHandler.
     *
     * El CallbackHandler a su vez delega al UsuarioService compartido.
     */
    @Bean
    public Wss4jSecurityInterceptor securityInterceptor() {
        Wss4jSecurityInterceptor interceptor = new Wss4jSecurityInterceptor();

        // Acción: validar UsernameToken en requests entrantes
        interceptor.setValidationActions("UsernameToken");

        // Configurar WSSConfig con el validador personalizado para UsernameToken
        org.apache.wss4j.dom.engine.WSSConfig wssConfig = org.apache.wss4j.dom.engine.WSSConfig.getNewInstance();
        wssConfig.setValidator(org.apache.wss4j.dom.WSConstants.USERNAME_TOKEN, 
                com.techservice.security.BCryptUsernameTokenValidator.class);
        interceptor.setWssConfig(wssConfig);

        // Se requiere un CallbackHandler para inicializar el interceptor, 
        // aunque WSS4J usará nuestro BCryptUsernameTokenValidator para validar el token.
        interceptor.setValidationCallbackHandler(soapJaasCallbackHandler);

        // Requerir PasswordText (o PasswordDigest para producción)
        interceptor.setSecurementPasswordType("PasswordText");

        return interceptor;
    }

    // ── Registro del interceptor en todos los endpoints ────────────────────────

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        interceptors.add(securityInterceptor());
    }
}
