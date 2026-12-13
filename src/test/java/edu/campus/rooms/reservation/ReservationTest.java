package edu.campus.rooms.reservation;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import edu.campus.rooms.shared.BusinessRuleException;

class ReservationTest {

    private final Reservation reservation =
            Reservation.confirmed(1L, "student1", NOW.plusHours(1), NOW.plusHours(2), NOW);

    @Test
    void cancellingRecordsWhoAndWhen() {
        reservation.cancel("admin", NOW);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(reservation.getStatus().isActive()).isFalse();
        assertThat(reservation.getCancelledBy()).isEqualTo("admin");
        assertThat(reservation.getCancelledAt()).isEqualTo(NOW);
    }

    @Test
    void cannotBeCancelledTwice() {
        reservation.cancel("student1", NOW);

        assertThatThrownBy(() -> reservation.cancel("admin", NOW))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("NOT_ACTIVE"));
        assertThat(reservation.getCancelledBy()).isEqualTo("student1");
    }

    @Test
    void cannotBeCancelledFromTheStartTimeOn() {
        assertThatThrownBy(() -> reservation.cancel("student1", NOW.plusHours(1)))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("ALREADY_STARTED"));
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }
}
