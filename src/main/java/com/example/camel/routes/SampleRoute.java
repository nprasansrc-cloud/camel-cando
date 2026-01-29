package com.example.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Sample Camel route that demonstrates basic file processing and REST endpoints
 */
@Component
public class SampleRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        
        // Route 1: Simple timer route that logs every 10 seconds
        from("timer:hello?period=10000")
            .setBody(constant("Hello from Camel!"))
            .log("${body}");

        // Route 2: REST endpoint that returns a greeting
        rest("/api")
            .get("/greeting/{name}")
            .to("direct:greeting");

        from("direct:greeting")
            .log("Processing greeting request for: ${header.name}")
            .transform()
            .simple("Hello ${header.name}! Welcome to Apache Camel.")
            .setHeader("Content-Type", constant("text/plain"));

        // Route 3: File processing route
        // Watches a folder and processes files
        from("file:data/input?noop=true&include=.*\\.txt$")
            .log("Processing file: ${header.CamelFileName}")
            .to("file:data/output");

        // Route 4: Direct route with content-based routing
        from("direct:process")
            .log("Input message: ${body}")
            .choice()
                .when(body().contains("important"))
                    .log("This is an important message!")
                    .to("file:data/important")
                .otherwise()
                    .log("Regular message")
                    .to("file:data/regular")
            .end();
    }
}
