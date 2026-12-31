package edu.campus.rooms.booking;

import org.springframework.stereotype.Component;

import edu.campus.rooms.account.AppUserRepository;
import edu.campus.rooms.account.Role;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.shared.BusinessRuleException;

/** A student cannot hold two overlapping reservations in different rooms. */
@Component
class OnePlaceAtATimeRule implements BookingRule {

    private final AppUserRepository users;
    private final ReservationRepository reservations;

    OnePlaceAtATimeRule(AppUserRepository users, ReservationRepository reservations) {
        this.users = users;
        this.reservations = reservations;
    }

    @Override
    public void check(Room room, String username, TimeSlot slot) {
        // Locks the student first: two requests for different rooms do not share a room lock.
        if (users.findForUpdate(username).orElseThrow().getRole() != Role.STUDENT) {
            return;
        }
        // An overlap in the same room is SLOT_TAKEN, which BookingService reports.
        boolean busyElsewhere = reservations.findByUsernameOrderByStartsAtAsc(username).stream()
                .filter(r -> r.getStatus().isActive() && !r.getRoomId().equals(room.getId()))
                .anyMatch(r -> new TimeSlot(r.getStartsAt(), r.getEndsAt()).overlaps(slot));
        if (busyElsewhere) {
            throw BusinessRuleException.conflict("ALREADY_BUSY",
                    "You already have a reservation in another room at that time.");
        }
    }
}
