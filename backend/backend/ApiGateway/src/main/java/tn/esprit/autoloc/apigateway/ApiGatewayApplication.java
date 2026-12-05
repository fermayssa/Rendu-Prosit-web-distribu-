package tn.esprit.autoloc.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@EnableDiscoveryClient
@SpringBootApplication

public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }


    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("candidat", r -> r.path("/api/candidates/**", "/api/addresses/**")
                        .uri("lb://CANDIDAT"))
                .route("job", r -> r.path("/api/jobs/**", "/api/categories/**")
                        .uri("lb://JOB"))
                .route("candidature", r -> r.path("/api/applications/**")
                        .uri("lb://CANDIDATURE"))
                .route("meeting", r -> r.path("/api/meetings/**")
                        .uri("lb://MEETING"))
                .route("notification", r -> r.path("/api/notifications/**")
                        .uri("lb://NOTIFICATION"))
                .build();
    }
}
