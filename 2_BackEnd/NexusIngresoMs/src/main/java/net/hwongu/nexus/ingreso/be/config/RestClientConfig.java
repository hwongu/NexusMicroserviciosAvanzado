package net.hwongu.nexus.ingreso.be.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

/**
 * Configuracion minima para disponer de un constructor de clientes HTTP.
 *
 * <p>Se centraliza este bean para mantener la creacion de clientes remotos
 * simple, reutilizable y visible para fines didacticos.</p>
 *
 * @author Henry Wong
 */
@Configuration
public class RestClientConfig {

    /**
     * Expone un {@link RestClient.Builder} normal para clientes con URL real.
     *
     * <p>Se marca como primario para que componentes internos como Eureka
     * sigan usando URLs fijas sin pasar por Spring Cloud LoadBalancer.</p>
     *
     * @return builder HTTP normal.
     */
    @Bean("defaultRestClientBuilder")
    @Primary
    public RestClient.Builder defaultRestClientBuilder() {
        return RestClient.builder();
    }

    /**
     * Expone un {@link RestClient.Builder} load-balanced solo para nombres
     * logicos de microservicios registrados en Eureka.
     *
     * @return builder HTTP con balanceo por nombre de servicio.
     */
    @Bean("loadBalancedRestClientBuilder")
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}
