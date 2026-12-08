
package com.locateslite.shipment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shipmentOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Locates Lite - Shipment Service API")
                        .description(
                                "REST APIs for shipment creation, tracking, "
                                + "status management and shipment lifecycle validation."
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Nirmal Neve")
                                .url("https://github.com/Nirmal2104/locates-lite")
                        )
                );
    }
}
