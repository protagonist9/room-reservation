package edu.campus.rooms.approval;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.campus.rooms.reservation.ReservationView;

/** SecurityConfig limits everything under /api/admin to administrators. */
@RestController
@RequestMapping("/api/admin/approvals")
class ApprovalController {

    private final ApprovalService approvals;

    ApprovalController(ApprovalService approvals) {
        this.approvals = approvals;
    }

    @GetMapping
    List<ReservationView> waiting() {
        return approvals.waiting().stream().map(ReservationView::from).toList();
    }

    @PostMapping("/{id}/approve")
    ReservationView approve(@PathVariable Long id, Principal admin) {
        return ReservationView.from(approvals.approve(id, admin.getName()));
    }

    @PostMapping("/{id}/reject")
    ReservationView reject(@PathVariable Long id, Principal admin) {
        return ReservationView.from(approvals.reject(id, admin.getName()));
    }
}
