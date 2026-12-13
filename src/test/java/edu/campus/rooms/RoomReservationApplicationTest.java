package edu.campus.rooms;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RoomReservationApplicationTest {

    @Autowired
    Clock clock;

    @Test
    void startsInTheCampusTimeZone() {
        assertThat(clock.getZone().getId()).isEqualTo("Europe/Istanbul");
    }
}
