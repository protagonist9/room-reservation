package edu.campus.rooms.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

class PostgresProfileTest {

    @Test
    void takesEveryConnectionSettingFromTheEnvironment() throws IOException {
        var properties = PropertiesLoaderUtils.loadProperties(
                new ClassPathResource("application-postgres.properties"));

        assertThat(properties)
                .containsEntry("spring.datasource.url", "${DB_URL}")
                .containsEntry("spring.datasource.username", "${DB_USER}")
                .containsEntry("spring.datasource.password", "${DB_PASSWORD}");
    }
}
