package com.sidysy.reclamations.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ConfigurationWeb implements WebMvcConfigurer {

    @Bean
    Clock horloge() { return Clock.system(ZoneId.of("Europe/Paris")); }

    /** Développement : l'interface Angular (ng serve, port 4200) appelle l'API. En production, Nginx sert les deux sous la même adresse. */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins("http://localhost:4200").allowedMethods("GET", "POST");
    }
}
