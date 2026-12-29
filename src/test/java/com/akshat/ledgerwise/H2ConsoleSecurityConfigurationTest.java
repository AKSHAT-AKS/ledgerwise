package com.akshat.ledgerwise;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.junit.jupiter.api.Test;

class H2ConsoleSecurityConfigurationTest {

    @Test
    void h2ConsoleIsDisabledAndRemoteAccessIsNotAllowedByDefault() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new IllegalStateException("application.properties was not found on the test classpath");
            }
            properties.load(input);
        }

        assertEquals("false", properties.getProperty("spring.h2.console.enabled"));
        assertEquals("false", properties.getProperty("spring.h2.console.settings.web-allow-others"));
    }
}
