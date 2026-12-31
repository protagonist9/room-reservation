package edu.campus.rooms.reservation;

import java.time.LocalDateTime;

import edu.campus.rooms.shared.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Status changes only through methods here, so no caller can skip a lifecycle rule. */
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long roomId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private LocalDateTime startsAt;

    @Column(nullable = false)
    private LocalDateTime endsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String cancelledBy;

    private LocalDateTime cancelledAt;

    private String decidedBy;

    private LocalDateTime decidedAt;

    @Version
    private long version;

    protected Reservation() {
    }

    private Reservation(Long roomId, String username, LocalDateTime startsAt, LocalDateTime endsAt,
            ReservationStatus status, LocalDateTime createdAt) {
        this.roomId = roomId;
        this.username = username;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static Reservation confirmed(Long roomId, String username, LocalDateTime startsAt, LocalDateTime endsAt,
            LocalDateTime createdAt) {
        return new Reservation(roomId, username, startsAt, endsAt, ReservationStatus.CONFIRMED, createdAt);
    }

    public static Reservation pending(Long roomId, String username, LocalDateTime startsAt, LocalDateTime endsAt,
            LocalDateTime createdAt) {
        return new Reservation(roomId, username, startsAt, endsAt, ReservationStatus.PENDING, createdAt);
    }

    public void approve(String decidedBy, LocalDateTime now) {
        decide(ReservationStatus.CONFIRMED, decidedBy, now);
    }

    public void reject(String decidedBy, LocalDateTime now) {
        decide(ReservationStatus.REJECTED, decidedBy, now);
    }

    private void decide(ReservationStatus decision, String decidedBy, LocalDateTime now) {
        if (status != ReservationStatus.PENDING) {
            throw BusinessRuleException.conflict("NOT_PENDING", "This reservation is not waiting for approval.");
        }
        this.status = decision;
        this.decidedBy = decidedBy;
        this.decidedAt = now;
    }

    public void cancel(String cancelledBy, LocalDateTime now) {
        if (!status.isActive()) {
            throw BusinessRuleException.conflict("NOT_ACTIVE", "This reservation is already closed.");
        }
        if (!now.isBefore(startsAt)) {
            throw BusinessRuleException.conflict("ALREADY_STARTED", "A reservation cannot be cancelled after it starts.");
        }
        this.status = ReservationStatus.CANCELLED;
        this.cancelledBy = cancelledBy;
        this.cancelledAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getUsername() {
        return username;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}
