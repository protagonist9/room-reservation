package edu.campus.rooms.booking;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;

@Service
public class BookingService {

    private final RoomRepository rooms;
    private final ReservationRepository reservations;
    private final BookingPolicy policy;
    private final List<BookingRule> rules;
    private final Clock clock;

    public BookingService(RoomRepository rooms, ReservationRepository reservations, BookingPolicy policy,
            List<BookingRule> rules, Clock clock) {
        this.rooms = rooms;
        this.reservations = reservations;
        this.policy = policy;
        this.rules = rules;
        this.clock = clock;
    }

    @Transactional
    public Reservation book(Long roomId, String username, TimeSlot slot) {
        policy.check(slot.start(), slot.end());

        // The lock comes before the overlap check. Without it, two requests could both see a free room.
        Room room = rooms.findForUpdate(roomId)
                .orElseThrow(() -> BusinessRuleException.notFound("ROOM_NOT_FOUND", "There is no such room."));
        if (!room.isActive()) {
            throw BusinessRuleException.conflict("ROOM_CLOSED", "This room is closed for reservations.");
        }
        rules.forEach(rule -> rule.check(room, username, slot));
        if (!reservations.findOverlapping(roomId, slot.start(), slot.end(), ReservationStatus.active()).isEmpty()) {
            throw BusinessRuleException.conflict("SLOT_TAKEN", "The room is already reserved at that time.");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        return reservations.save(room.getCategory().isApprovalRequired()
                ? Reservation.pending(roomId, username, slot.start(), slot.end(), now)
                : Reservation.confirmed(roomId, username, slot.start(), slot.end(), now));
    }
}
