package edu.campus.rooms.reservation;

import java.time.LocalDateTime;

public record ReservationView(Long id, Long roomId, String username, LocalDateTime startsAt, LocalDateTime endsAt,
        ReservationStatus status) {

    public static ReservationView from(Reservation reservation) {
        return new ReservationView(reservation.getId(), reservation.getRoomId(), reservation.getUsername(),
                reservation.getStartsAt(), reservation.getEndsAt(), reservation.getStatus());
    }
}
