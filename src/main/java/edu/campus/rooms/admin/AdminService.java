package edu.campus.rooms.admin;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;

@Service
public class AdminService {

    private final ReservationRepository reservations;
    private final RoomRepository rooms;
    private final Clock clock;

    public AdminService(ReservationRepository reservations, RoomRepository rooms, Clock clock) {
        this.reservations = reservations;
        this.rooms = rooms;
        this.clock = clock;
    }

    /** Room and status are optional filters; null means "all". */
    @Transactional(readOnly = true)
    public List<Reservation> reservationsOn(LocalDate date, Long roomId, ReservationStatus status) {
        return reservations.findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAscIdAsc(
                        date.atStartOfDay(), date.plusDays(1).atStartOfDay()).stream()
                .filter(r -> roomId == null || r.getRoomId().equals(roomId))
                .filter(r -> status == null || r.getStatus() == status)
                .toList();
    }

    @Transactional
    public Room closeRoom(Long id) {
        Room room = room(id);
        // Reservations start and end on whole minutes, so the current minute stands for "now".
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
        if (!reservations.findOverlapping(id, now, now.plusMinutes(1), ReservationStatus.active()).isEmpty()) {
            throw BusinessRuleException.conflict("ROOM_IN_USE",
                    "A reservation is running in this room. Close it after the reservation ends.");
        }
        room.close();
        return room;
    }

    @Transactional
    public Room reopenRoom(Long id) {
        Room room = room(id);
        room.reopen();
        return room;
    }

    private Room room(Long id) {
        return rooms.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("ROOM_NOT_FOUND", "There is no such room."));
    }
}
