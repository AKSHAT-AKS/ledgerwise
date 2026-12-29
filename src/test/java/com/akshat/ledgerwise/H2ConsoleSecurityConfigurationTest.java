package com.akshat.ledgerwise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

class H2ConsoleSecurityConfigurationTest {

    @Test
    void h2ConsoleIsDisabledAndRemoteAccessIsNotAllowedByDefault() throws IOException {
        Properties properties = loadApplicationProperties();

        assertEquals("false", properties.getProperty("spring.h2.console.enabled"));
        assertEquals("false", properties.getProperty("spring.h2.console.settings.web-allow-others"));
    }

    @Test
    void documentedEnvironmentVariableCanEnableConsoleWithoutAllowingRemoteAccess() throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource(
                "test-environment", Map.of("SPRING_H2_CONSOLE_ENABLED", "true")));
        environment.getPropertySources().addLast(
                new PropertiesPropertySource("application-properties", loadApplicationProperties()));

        Binder binder = Binder.get(environment);
        boolean enabled = binder.bind("spring.h2.console.enabled", Boolean.class).orElse(false);
        boolean remoteAccessAllowed = binder
                .bind("spring.h2.console.settings.web-allow-others", Boolean.class)
                .orElse(true);

        assertTrue(enabled, "SPRING_H2_CONSOLE_ENABLED should override the secure default");
        assertFalse(remoteAccessAllowed, "Local opt-in must not enable remote H2 console access");
    }

    private Properties loadApplicationProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new IllegalStateException("application.properties was not found on the test classpath");
            }
            properties.load(input);
        }
        return properties;
    }
}
