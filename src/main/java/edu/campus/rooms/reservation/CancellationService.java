package edu.campus.rooms.reservation;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.shared.BusinessRuleException;

@Service
public class CancellationService {

    private static final int STUDENT_DEADLINE_MINUTES = 30;

    private final ReservationRepository reservations;
    private final Clock clock;

    public CancellationService(ReservationRepository reservations, Clock clock) {
        this.reservations = reservations;
        this.clock = clock;
    }

    @Transactional
    public Reservation cancel(Long id, String username, boolean admin) {
        Reservation reservation = reservations.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("RESERVATION_NOT_FOUND",
                        "There is no such reservation."));
        if (!admin && !reservation.getUsername().equals(username)) {
            throw BusinessRuleException.forbidden("NOT_YOUR_RESERVATION",
                    "Only the owner or an administrator can cancel a reservation.");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        if (!admin && !now.isBefore(reservation.getStartsAt().minusMinutes(STUDENT_DEADLINE_MINUTES))) {
            throw BusinessRuleException.conflict("TOO_LATE_TO_CANCEL",
                    "From %d minutes before the start, only an administrator can cancel."
                            .formatted(STUDENT_DEADLINE_MINUTES));
        }
        reservation.cancel(username, now);
        return reservation;
    }
}
