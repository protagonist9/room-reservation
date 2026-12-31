package edu.campus.rooms.booking;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import edu.campus.rooms.account.AppUser;
import edu.campus.rooms.account.AppUserRepository;
import edu.campus.rooms.account.Role;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.shared.BusinessRuleException;

/** CR-001: a student may hold only a limited number of active reservations. */
@Component
class StudentQuotaRule implements BookingRule {

    private final AppUserRepository users;
    private final ReservationRepository reservations;
    private final Clock clock;
    private final int quota;

    StudentQuotaRule(AppUserRepository users, ReservationRepository reservations, Clock clock,
            @Value("${booking.student-quota:3}") int quota) {
        this.users = users;
        this.reservations = reservations;
        this.clock = clock;
        this.quota = quota;
    }

    @Override
    public void check(Room room, String username, TimeSlot slot) {
        // The room lock is not enough: one student can book two different rooms at the same moment.
        AppUser user = users.findForUpdate(username).orElseThrow();
        if (user.getRole() != Role.STUDENT) {
            return;
        }
        long held = reservations.countByUsernameAndStatusInAndEndsAtAfter(
                username, ReservationStatus.active(), LocalDateTime.now(clock));
        if (held >= quota) {
            throw BusinessRuleException.conflict("QUOTA_REACHED",
                    "You already hold %d active reservations. Cancel one first.".formatted(quota));
        }
    }
}
