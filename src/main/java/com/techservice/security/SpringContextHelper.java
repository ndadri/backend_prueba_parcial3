package com.techservice.security;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * SpringContextHelper — Proveedor estático del contexto de Spring.
 *
 * Permite acceder a beans gestionados por Spring en clases instanciadas
 * fuera de su ciclo de vida (como los validadores de WSS4J/Apache).
 */
@Component
public class SpringContextHelper implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    /**
     * Obtiene una instancia de un bean a partir de su clase.
     *
     * @param beanClass clase del bean
     * @param <T> tipo del bean
     * @return instancia del bean en el contexto de Spring
     */
    public static <T> T getBean(Class<T> beanClass) {
        if (context == null) {
            throw new IllegalStateException("El contexto de Spring no ha sido inicializado aún.");
        }
        return context.getBean(beanClass);
    }
}
