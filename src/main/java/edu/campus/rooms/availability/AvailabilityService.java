package edu.campus.rooms.availability;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.booking.BookingProperties;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;

@Service
public class AvailabilityService {

    private final RoomRepository rooms;
    private final ReservationRepository reservations;
    private final BookingProperties properties;
    private final Clock clock;

    public AvailabilityService(RoomRepository rooms, ReservationRepository reservations,
            BookingProperties properties, Clock clock) {
        this.rooms = rooms;
        this.reservations = reservations;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TimeSlot> freeSlots(Long roomId, LocalDate date) {
        Room room = rooms.findById(roomId)
                .orElseThrow(() -> BusinessRuleException.notFound("ROOM_NOT_FOUND", "There is no such room."));

        LocalDateTime from = date.atTime(properties.opensAt());
        LocalDateTime to = date.atTime(properties.closesAt());
        LocalDateTime nextMinute = LocalDateTime.now(clock).plusSeconds(59).truncatedTo(ChronoUnit.MINUTES);
        if (nextMinute.isAfter(from)) {
            from = nextMinute;
        }
        if (!room.isActive() || !from.isBefore(to)) {
            return List.of();
        }
        List<TimeSlot> occupied = reservations.findOverlapping(roomId, from, to, ReservationStatus.active()).stream()
                .map(r -> new TimeSlot(r.getStartsAt(), r.getEndsAt()))
                .toList();
        return FreeSlots.between(from, to, occupied);
    }
}
