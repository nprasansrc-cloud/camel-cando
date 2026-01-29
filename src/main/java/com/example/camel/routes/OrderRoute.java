package com.example.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Order processing route demonstrating message transformation
 */
@Component
public class OrderRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        // REST endpoint for order processing
        rest("/api/orders")
            .post()
            .to("direct:processOrder");

        // Process order and return response
        from("direct:processOrder")
            .log("Received order: ${body}")
            .setHeader("OrderId", simple("${exchangeId}"))
            .transform().simple("Order ${header.OrderId} has been received and will be processed.")
            .setHeader("Content-Type", constant("application/json"));

        // Error handling
        onException(Exception.class)
            .log("Error processing order: ${exception.message}")
            .handled(true)
            .transform().simple("Error: ${exception.message}");
    }
}
