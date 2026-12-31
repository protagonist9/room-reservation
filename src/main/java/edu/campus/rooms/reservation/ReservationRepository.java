package edu.campus.rooms.reservation;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Reservations of one room that share at least one instant with [from, to). */
    @Query("""
            select r from Reservation r
            where r.roomId = :roomId and r.status in :statuses
              and r.startsAt < :to and r.endsAt > :from
            order by r.startsAt
            """)
    List<Reservation> findOverlapping(Long roomId, LocalDateTime from, LocalDateTime to,
            Collection<ReservationStatus> statuses);

    /** Reservations of one user that are running or still to come. */
    long countByUsernameAndStatusInAndEndsAtAfter(String username, Collection<ReservationStatus> statuses,
            LocalDateTime now);

    List<Reservation> findByUsernameOrderByStartsAtAsc(String username);

    List<Reservation> findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAscIdAsc(
            LocalDateTime from, LocalDateTime to);

    List<Reservation> findByStatusOrderByStartsAtAscIdAsc(ReservationStatus status);
}
