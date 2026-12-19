package edu.campus.rooms.admin;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.ReservationView;
import edu.campus.rooms.room.RoomView;

/** SecurityConfig limits everything under /api/admin to administrators. */
@RestController
@RequestMapping("/api/admin")
class AdminController {

    private final AdminService admin;

    AdminController(AdminService admin) {
        this.admin = admin;
    }

    @GetMapping("/reservations")
    List<ReservationView> reservations(@RequestParam LocalDate date, @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) ReservationStatus status) {
        return admin.reservationsOn(date, roomId, status).stream().map(ReservationView::from).toList();
    }

    @PostMapping("/rooms/{id}/close")
    RoomView close(@PathVariable Long id) {
        return RoomView.from(admin.closeRoom(id));
    }

    @PostMapping("/rooms/{id}/reopen")
    RoomView reopen(@PathVariable Long id) {
        return RoomView.from(admin.reopenRoom(id));
    }
}
