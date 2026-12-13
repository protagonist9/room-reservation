package edu.campus.rooms.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void keepsTheRuleCodeAndStatus() {
        assertThat(handler.ruleBroken(BusinessRuleException.invalid("A", "a")).getStatus()).isEqualTo(400);
        assertThat(handler.ruleBroken(BusinessRuleException.forbidden("B", "b")).getStatus()).isEqualTo(403);
        assertThat(handler.ruleBroken(BusinessRuleException.notFound("C", "c")).getStatus()).isEqualTo(404);

        var conflict = handler.ruleBroken(BusinessRuleException.conflict("D", "explained"));
        assertThat(conflict.getStatus()).isEqualTo(409);
        assertThat(conflict.getDetail()).isEqualTo("explained");
        assertThat(conflict.getProperties()).containsEntry("code", "D");
    }

    @Test
    void reportsLostUpdatesAsConflict() {
        var problem = handler.changedMeanwhile(new OptimisticLockingFailureException("x"));
        assertThat(problem.getStatus()).isEqualTo(409);
        assertThat(problem.getProperties()).containsEntry("code", "CHANGED_MEANWHILE");
    }
}
