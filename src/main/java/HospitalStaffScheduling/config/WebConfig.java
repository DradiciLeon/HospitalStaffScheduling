// [Comun] CORS: permite site-ului (port 8080) sa apeleze serverul
package HospitalStaffScheduling.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// CORS: browserul blocheaza implicit cererile de pe alta adresa (frontend-ul Vue ruleaza pe
// portul 8080, serverul pe 8083). Aici ii spunem serverului ca frontend-ul nostru are voie.
@Configuration
public class WebConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        // 8081 e portul folosit de Vue daca 8080 e deja ocupat
                        .allowedOrigins("http://localhost:8080", "http://localhost:8081")
                        // Implicit sunt permise doar GET si POST; noi folosim si PUT si DELETE
                        .allowedMethods("GET", "POST", "PUT", "DELETE");
            }
        };
    }
}
