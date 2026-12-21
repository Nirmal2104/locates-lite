
package com.locateslite.tracking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI trackingServiceOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Locates Lite - Tracking Service API")
                        .description(
                                "REST APIs for shipment tracking events, "
                                + "tracking history and latest shipment status."
                        )
                        .version("1.0.0"));
    }
}
