package edu.campus.rooms.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.shared.FixedClockConfig;
import tools.jackson.databind.JsonNode;

/** The main workflow over real HTTP, with real sign-in, against a running server. Room 1 is Study Room A. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(FixedClockConfig.class)
class AcceptanceTest {

    private static final String TEN_TO_ELEVEN = """
            {"roomId": 1, "startsAt": "2027-03-02T10:00", "endsAt": "2027-03-02T11:00"}
            """;

    @LocalServerPort
    int port;

    @Autowired
    ReservationRepository reservations;

    private Browser student1;
    private Browser student2;

    @BeforeEach
    void signIn() throws Exception {
        student1 = new Browser(port).signIn("student1", "demo-pass");
        student2 = new Browser(port).signIn("student2", "demo-pass");
    }

    @AfterEach
    void cleanUp() {
        reservations.deleteAll();
    }

    private JsonNode freeTime(Browser browser) throws Exception {
        return browser.get("/api/rooms/1/availability?date=2027-03-02").body().get("free");
    }

    @Test
    void aRoomIsReservedCancelledAndReservedBySomeoneElse() throws Exception {
        assertThat(freeTime(student1).size()).isEqualTo(1);

        var booked = student1.post("/api/reservations", TEN_TO_ELEVEN);
        assertThat(booked.status()).isEqualTo(201);
        assertThat(freeTime(student2).size()).isEqualTo(2);

        var refused = student2.post("/api/reservations", TEN_TO_ELEVEN);
        assertThat(refused.status()).isEqualTo(409);
        assertThat(refused.body().get("code").asString()).isEqualTo("SLOT_TAKEN");

        long id = booked.body().get("id").asLong();
        assertThat(student1.post("/api/reservations/" + id + "/cancel", "").status()).isEqualTo(200);
        assertThat(student2.post("/api/reservations", TEN_TO_ELEVEN).status()).isEqualTo(201);
    }

    @Test
    void anInvalidRequestIsExplainedAndStoresNothing() throws Exception {
        var refused = student1.post("/api/reservations", """
                {"roomId": 1, "startsAt": "2027-03-02T21:30", "endsAt": "2027-03-02T22:30"}
                """);

        assertThat(refused.status()).isEqualTo(400);
        assertThat(refused.body().get("code").asString()).isEqualTo("OUTSIDE_OPENING_HOURS");
        assertThat(student1.get("/api/reservations/mine").body().size()).isZero();
    }

    @Test
    void onlyTheAdministratorSeesAndCancelsOtherPeoplesReservations() throws Exception {
        long id = student1.post("/api/reservations", TEN_TO_ELEVEN).body().get("id").asLong();

        assertThat(student2.get("/api/admin/reservations?date=2027-03-02").status()).isEqualTo(403);
        assertThat(student2.post("/api/reservations/" + id + "/cancel", "").status()).isEqualTo(403);

        Browser admin = new Browser(port).signIn("admin", "demo-pass");
        assertThat(admin.get("/api/admin/reservations?date=2027-03-02").body().size()).isEqualTo(1);
        assertThat(admin.post("/api/reservations/" + id + "/cancel", "").status()).isEqualTo(200);
        assertThat(student1.get("/api/reservations/mine").body().get(0).get("status").asString())
                .isEqualTo("CANCELLED");
    }

    /** NFR-01: 1,000 stored reservations, 10 signed-in sessions at once, 200 requests, p95 at most 300 ms. */
    @Test
    void availabilityStaysFastUnderLoad() throws Exception {
        List<Reservation> stored = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            var start = FixedClockConfig.NOW.plusDays(1 + i / 10).withHour(8 + i % 10);
            stored.add(Reservation.confirmed(1L, "student2", start, start.plusHours(1), FixedClockConfig.NOW));
        }
        reservations.saveAll(stored);

        List<Browser> signedIn = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            signedIn.add(new Browser(port).signIn(i % 2 == 0 ? "student1" : "student2", "demo-pass"));
        }

        List<Callable<Long>> requests = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            Browser browser = signedIn.get(i % signedIn.size());
            requests.add(() -> {
                long begin = System.nanoTime();
                assertThat(browser.get("/api/rooms/1/availability?date=2027-03-02").status()).isEqualTo(200);
                return (System.nanoTime() - begin) / 1_000_000;
            });
        }

        List<Long> millis = new ArrayList<>();
        try (var users = Executors.newFixedThreadPool(signedIn.size())) {
            for (var result : users.invokeAll(requests)) {
                millis.add(result.get());
            }
        }
        millis.sort(null);
        long p95 = millis.get((int) Math.ceil(millis.size() * 0.95) - 1);
        System.out.println("NFR-01 p95 = " + p95 + " ms");

        assertThat(p95).isLessThanOrEqualTo(300);
    }
}
