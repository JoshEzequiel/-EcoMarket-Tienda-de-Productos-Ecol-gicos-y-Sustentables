package cl.duoc.ecomarket;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(info = @Info(
        title = "API EcoMarket",
        description = "Servicios para la tienda EcoMarket",
        version = "1.0"))
public class EcoMarketApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcoMarketApplication.class, args);
    }
}
