package com.akshat.ledgerwise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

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

    @Test
    void documentedEnvironmentVariableCanExplicitlyEnableTheConsole() {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource(
                "test-environment", Map.of("SPRING_H2_CONSOLE_ENABLED", "true")));

        boolean enabled = Binder.get(environment)
                .bind("spring.h2.console.enabled", Boolean.class)
                .orElse(false);

        assertTrue(enabled, "SPRING_H2_CONSOLE_ENABLED should override the secure default when explicitly set");
    }
}
