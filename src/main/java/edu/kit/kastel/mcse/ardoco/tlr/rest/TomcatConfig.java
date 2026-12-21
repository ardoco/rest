/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.tomcat.ConfigurableTomcatWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Tomcat connector configuration.
 */
@Configuration
public class TomcatConfig {

    /**
     * Limits the number of locales Tomcat parses from an Accept-Language header (Tomcat's default is 10).
     *
     * @param maxLocaleCount the maximum number of locales
     * @return a web server customizer
     */
    @Bean
    public WebServerFactoryCustomizer<ConfigurableTomcatWebServerFactory> maxLocaleCountCustomizer(
            @Value("${server.tomcat.max-locale-count:20}") int maxLocaleCount) {
        return factory -> factory.addConnectorCustomizers(connector -> connector.setMaxLocaleCount(maxLocaleCount));
    }
}
