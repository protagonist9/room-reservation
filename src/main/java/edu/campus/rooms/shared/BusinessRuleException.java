package edu.campus.rooms.shared;

import org.springframework.http.HttpStatus;

/** A request broke a named rule. The code is stable: tests and the UI rely on it. */
public class BusinessRuleException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    private BusinessRuleException(HttpStatus status, String code, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public static BusinessRuleException invalid(String code, String message) {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, code, message);
    }

    public static BusinessRuleException forbidden(String code, String message) {
        return new BusinessRuleException(HttpStatus.FORBIDDEN, code, message);
    }

    public static BusinessRuleException notFound(String code, String message) {
        return new BusinessRuleException(HttpStatus.NOT_FOUND, code, message);
    }

    public static BusinessRuleException conflict(String code, String message) {
        return new BusinessRuleException(HttpStatus.CONFLICT, code, message);
    }

    public String code() {
        return code;
    }

    public HttpStatus status() {
        return status;
    }
}
