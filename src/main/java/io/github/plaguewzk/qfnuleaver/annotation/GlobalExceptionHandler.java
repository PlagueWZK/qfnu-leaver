package io.github.plaguewzk.qfnuleaver.annotation;

import io.github.plaguewzk.qfnuleaver.annotation.exception.AuthException;
import io.github.plaguewzk.qfnuleaver.annotation.exception.NoSuchUserException;
import io.github.plaguewzk.qfnuleaver.annotation.exception.TooManyRequestException;
import io.github.plaguewzk.qfnuleaver.pojo.Result;
import io.github.plaguewzk.qfnuleaver.util.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Optional;

/**
 * 全局异常处理器
 * Created on 2025/12/4 22:47
 *
 * @author PlagueWZK
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ================== 业务自定义异常 ==================

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<Result> handleAuth(AuthException e, HttpServletRequest request) {
        log.warn("鉴权失败 [{} {}]: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Result.error(401, e.getMessage()));
    }

    @ExceptionHandler(NoSuchUserException.class)
    public ResponseEntity<Result> handleNoSuchUser(NoSuchUserException e, HttpServletRequest request) {
        log.warn("用户不存在 [{}]: {}", request.getRequestURI(), e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, e.getMessage()));
    }

    @ExceptionHandler(TooManyRequestException.class)
    public ResponseEntity<Result> handleTooManyRequest(HttpServletRequest request) {
        log.warn("限流警告 [{}]: IP{}可能在刷接口", request.getRequestURI(), request.getRemoteAddr());
        IpUtil.getIpAddr(request);
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error(HttpStatus.TOO_MANY_REQUESTS.value(), "请求过于频繁，请稍后再试"));
    }

    /**
     * 处理 @RequestBody 参数校验失败 (Bean Validation)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result> handleValid(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        // 更加安全的获取方式，防止空指针
        String msg = Optional.ofNullable(bindingResult.getFieldError())
                .map(FieldError::getDefaultMessage)
                .orElse("参数校验未通过");

        log.warn("参数校验失败: {}", msg);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, msg));
    }

    /**
     * 处理 URL 参数缺失异常 (@RequestParam 必填项没传)
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Result> handleMissingParam(MissingServletRequestParameterException e) {
        String msg = "缺少必要参数: " + e.getParameterName();
        log.warn("参数缺失: {}", msg);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, msg));
    }

    /**
     * 处理 HTTP 方法不支持 (例如接口只写了 POST，前端发了 GET)
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result> handleMethodNotSupported(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.warn("方法不支持 [{} {}]: Supported {}", request.getMethod(), request.getRequestURI(), e.getSupportedHttpMethods());
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Result.error(405, "请求方法不支持"));
    }

    /**
     * 处理 JSON 解析失败 (比如前端传了错误的 JSON 格式)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result> handleJsonError(HttpMessageNotReadableException e) {
        log.warn("JSON解析失败: {}", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, "请求体格式错误"));
    }

    /**
     * 处理 404 资源不存在 (Spring Boot 3.0+ 专用)
     * 如果你是 Spring Boot 2.x，这个异常可能不会抛出到这里，而是走 ErrorController
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result> handle404(HttpServletRequest request) {
        log.warn("路径不存在: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Result.error(404, "请求路径不存在"));
    }

    /**
     * 处理数据库唯一键冲突 (比如注册时用户名重复)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Result> handleDuplicateKey(DataIntegrityViolationException e) {
        log.warn("数据库完整性约束冲突: {}", e.getMessage());
        // 通常不把详细 SQL 报错给前端，模糊处理
        return ResponseEntity
                .status(HttpStatus.CONFLICT) // 409 Conflict
                .body(Result.error(409, "数据冲突或重复，请检查提交数据"));
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Result> handleUnsupportedOperation(UnsupportedOperationException e) {
        log.warn("不支持的操作: {}", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, e.getMessage()));
    }

    // ================== 系统兜底异常 ==================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result> handleOther(Exception e, HttpServletRequest request) {
        log.error("!!! 系统崩溃 [{} {}] !!!", request.getMethod(), request.getRequestURI());
        log.error("异常堆栈详情: ", e);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "服务器出了点小差错，请联系管理员"));
    }
}
