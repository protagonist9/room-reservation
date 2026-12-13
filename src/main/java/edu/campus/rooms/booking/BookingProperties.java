package edu.campus.rooms.booking;

import java.time.Duration;
import java.time.LocalTime;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("booking")
public record BookingProperties(
        @DefaultValue("08:00") LocalTime opensAt,
        @DefaultValue("22:00") LocalTime closesAt,
        @DefaultValue("3h") Duration maxDuration) {
}
