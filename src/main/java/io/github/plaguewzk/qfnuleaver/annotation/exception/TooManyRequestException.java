package io.github.plaguewzk.qfnuleaver.annotation.exception;

public class TooManyRequestException extends RuntimeException {
    public TooManyRequestException(String message) {
        super(message);
    }
}
