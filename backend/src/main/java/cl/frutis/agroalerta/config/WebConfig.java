package cl.frutis.agroalerta.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableScheduling
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Registro, login, estado y la entrada de estaciones (usa su propia clave) son públicos;
        // todo lo demás requiere sesión.
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/usuarios/**", "/api/auth/logout",
                        "/api/predio", "/api/cuarteles/**", "/api/sensores/**",
                        "/api/actuadores/**", "/api/eventos-tecnicos/**");
    }
}
