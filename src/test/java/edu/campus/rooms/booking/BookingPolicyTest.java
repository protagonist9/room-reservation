package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import edu.campus.rooms.shared.BusinessRuleException;
import edu.campus.rooms.shared.FixedClockConfig;

class BookingPolicyTest {

    private final BookingPolicy policy = new BookingPolicy(
            new BookingProperties(LocalTime.of(8, 0), LocalTime.of(22, 0), Duration.ofHours(3)),
            FixedClockConfig.fixedClock());

    private void check(String start, String end) {
        policy.check(LocalDateTime.parse(start), LocalDateTime.parse(end));
    }

    @ParameterizedTest
    @CsvSource({
            "2027-03-02T08:00, 2027-03-02T09:00",  // starts exactly at opening
            "2027-03-02T21:00, 2027-03-02T22:00",  // ends exactly at closing
            "2027-03-02T10:00, 2027-03-02T13:00"   // exactly the maximum duration
    })
    void acceptsTheExactBoundaries(String start, String end) {
        assertThatCode(() -> check(start, end)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "2027-03-02T07:59, 2027-03-02T09:00, OUTSIDE_OPENING_HOURS",
            "2027-03-02T21:00, 2027-03-02T22:01, OUTSIDE_OPENING_HOURS",
            "2027-03-02T21:00, 2027-03-03T09:00, OUTSIDE_OPENING_HOURS",
            "2027-03-02T10:00, 2027-03-02T13:01, DURATION_TOO_LONG",
            "2027-03-01T08:59, 2027-03-01T10:00, START_IN_PAST"
    })
    void rejectsOneMinuteBeyondEachBoundary(String start, String end, String code) {
        assertThatThrownBy(() -> check(start, end))
                .isInstanceOfSatisfying(BusinessRuleException.class, e -> assertThat(e.code()).isEqualTo(code));
    }

    @Test
    void acceptsAStartAtThisVeryMoment() {
        assertThatCode(() -> policy.check(NOW, NOW.plusHours(1))).doesNotThrowAnyException();
    }
}
