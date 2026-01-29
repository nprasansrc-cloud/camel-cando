package com.example.camel.routes;

import org.apache.camel.CamelContext;
import org.apache.camel.EndpointInject;
import org.apache.camel.Produce;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.component.mock.MockEndpoint;
import org.apache.camel.test.spring.junit5.CamelSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.apache.camel.test.junit5.TestSupport.assertIsInstanceOf;

@CamelSpringBootTest
@SpringBootTest
public class SampleRouteTest {

    @Produce("direct:process")
    protected ProducerTemplate template;

    @EndpointInject("mock:file:data/important")
    protected MockEndpoint importantEndpoint;

    @EndpointInject("mock:file:data/regular")
    protected MockEndpoint regularEndpoint;

    @Test
    public void testImportantMessageRouting() throws InterruptedException {
        importantEndpoint.expectedMessageCount(1);
        regularEndpoint.expectedMessageCount(0);

        template.sendBody("This is important");

        importantEndpoint.assertIsSatisfied();
        regularEndpoint.assertIsSatisfied();
    }

    @Test
    public void testRegularMessageRouting() throws InterruptedException {
        importantEndpoint.expectedMessageCount(0);
        regularEndpoint.expectedMessageCount(1);

        template.sendBody("This is a regular message");

        importantEndpoint.assertIsSatisfied();
        regularEndpoint.assertIsSatisfied();
    }
}
