package edu.campus.rooms.shared;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Freezes "now" at Monday 1 March 2027, 09:00, so time rules have exact boundaries. */
@TestConfiguration
public class FixedClockConfig {

    public static final LocalDateTime NOW = LocalDateTime.of(2027, 3, 1, 9, 0);
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    public static Clock fixedClock() {
        return Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
    }

    @Bean
    @Primary
    Clock testClock() {
        return fixedClock();
    }
}
