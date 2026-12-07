package com.apress.crm.management.configuration;

import com.apress.crm.management.reactive.ManagementHandlers;
import com.apress.crm.management.service.ManagementService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ManagementConfiguration {

    @Bean
    ApplicationListener<ApplicationReadyEvent> managementReady(ManagementService managementService) {
        return _ -> {};
    }

    @Bean
    RouterFunction<ServerResponse> managementRoutes(ManagementHandlers handlers) {
        return route(GET("/api/v1/management/customers/{id}"), handlers::getCustomerDetails);
    }

}
