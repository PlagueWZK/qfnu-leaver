package io.github.plaguewzk.qfnuleaver.exception;

import io.github.plaguewzk.qfnuleaver.exception.exceptions.AuthException;
import io.github.plaguewzk.qfnuleaver.exception.exceptions.NoSuchUserException;
import io.github.plaguewzk.qfnuleaver.exception.exceptions.TooManyRequestException;
import io.github.plaguewzk.qfnuleaver.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

/**
 * Created on 2025/12/4 22:47
 *
 * @author PlagueWZK
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

@ExceptionHandler(AuthException.class)
    public ResponseEntity<Result> handleAuth(AuthException e) {
        // 登录相关失败：HTTP 401
        log.info("登录失败");
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Result.error(401, e.getMessage()));
    }

    @ExceptionHandler(NoSuchUserException.class)
    public ResponseEntity<Result> handleNoSuchUser(NoSuchUserException e) {
        log.info("没有相关用户");
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, e.getMessage()));
    }

    @ExceptionHandler(TooManyRequestException.class)
    public ResponseEntity<Result> handleException(TooManyRequestException e) {
        log.info(e.getMessage());
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error(HttpStatus.TOO_MANY_REQUESTS.value(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result> handleValid(MethodArgumentNotValidException e) {
        // 参数校验失败：HTTP 400
        String msg = Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage();
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, msg));
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Result> handleUnsupportedOperation(UnsupportedOperationException e) {
        String msg = e.getMessage();
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result> handleOther(Exception e) {
        log.error(e.getMessage());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "服务器异常!请联系网站管理员"));
    }
}
