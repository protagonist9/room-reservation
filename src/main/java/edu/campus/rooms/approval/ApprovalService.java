package edu.campus.rooms.approval;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.shared.BusinessRuleException;

/** CR-002: an administrator decides about laboratory requests. */
@Service
public class ApprovalService {

    private final ReservationRepository reservations;
    private final Clock clock;

    public ApprovalService(ReservationRepository reservations, Clock clock) {
        this.reservations = reservations;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Reservation> waiting() {
        return reservations.findByStatusOrderByStartsAtAscIdAsc(ReservationStatus.PENDING);
    }

    @Transactional
    public Reservation approve(Long id, String admin) {
        Reservation reservation = reservation(id);
        reservation.approve(admin, LocalDateTime.now(clock));
        return reservation;
    }

    @Transactional
    public Reservation reject(Long id, String admin) {
        Reservation reservation = reservation(id);
        reservation.reject(admin, LocalDateTime.now(clock));
        return reservation;
    }

    private Reservation reservation(Long id) {
        return reservations.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("RESERVATION_NOT_FOUND",
                        "There is no such reservation."));
    }
}
