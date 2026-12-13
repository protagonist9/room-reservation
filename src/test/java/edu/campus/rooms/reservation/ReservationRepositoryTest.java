package edu.campus.rooms.reservation;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Integration test: the overlap query must agree with the half-open interval rule. */
@SpringBootTest
@Transactional
class ReservationRepositoryTest {

    @Autowired
    ReservationRepository reservations;

    private Reservation save(long roomId, int startHour, int endHour) {
        return reservations.saveAndFlush(Reservation.confirmed(roomId, "student1",
                NOW.plusHours(startHour), NOW.plusHours(endHour), NOW));
    }

    @Test
    void findsOverlapsButNotNeighbours() {
        save(1, 0, 1);
        Reservation wanted = save(1, 1, 2);
        save(1, 2, 3);
        save(2, 1, 2);

        assertThat(reservations.findOverlapping(1L, NOW.plusHours(1), NOW.plusHours(2), ReservationStatus.active()))
                .extracting(Reservation::getId)
                .containsExactly(wanted.getId());
    }

    @Test
    void ignoresCancelledReservations() {
        save(1, 1, 2).cancel("student1", NOW);
        reservations.flush();

        assertThat(reservations.findOverlapping(1L, NOW, NOW.plusHours(5), ReservationStatus.active())).isEmpty();
    }
}
