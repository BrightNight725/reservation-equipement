package fr.reunisport.reservation;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Branche l'intercepteur ControleRoles sur toutes les routes. */
@Configuration
public class ConfigWeb implements WebMvcConfigurer {

    private final ControleRoles controleRoles;

    public ConfigWeb(ControleRoles controleRoles) {
        this.controleRoles = controleRoles;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registre) {
        registre.addInterceptor(controleRoles);
    }
}
