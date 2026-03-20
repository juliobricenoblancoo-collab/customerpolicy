package com.idm.claims.api.router;

import com.idm.claims.api.handler.ClaimHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ClaimRouter {

    @Bean
    public RouterFunction<ServerResponse> routes(ClaimHandler handler) {
        return route(POST("/claims"), handler::createClaim)
                .andRoute(GET("/claims/{id}"), handler::getClaimById)
                .andRoute(GET("/policies/{policyId}/claims"), handler::getClaimsByPolicyId);
    }
}
