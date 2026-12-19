package edu.campus.rooms.reservation;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
class MyReservationsController {

    private final ReservationRepository reservations;
    private final CancellationService cancellations;

    MyReservationsController(ReservationRepository reservations, CancellationService cancellations) {
        this.reservations = reservations;
        this.cancellations = cancellations;
    }

    @GetMapping("/mine")
    List<ReservationView> mine(Authentication user) {
        return reservations.findByUsernameOrderByStartsAtAsc(user.getName()).stream()
                .map(ReservationView::from)
                .toList();
    }

    @PostMapping("/{id}/cancel")
    ReservationView cancel(@PathVariable Long id, Authentication user) {
        boolean admin = user.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return ReservationView.from(cancellations.cancel(id, user.getName(), admin));
    }
}
