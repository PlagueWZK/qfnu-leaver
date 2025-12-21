package io.github.plaguewzk.qfnuleaver.aspect;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Created on 2025/12/20 14:49
 *
 * @author PlagueWZK
 */

@Slf4j
@Aspect
@Component
public class WebLogAspect {

    @Pointcut("execution(public * io.github.plaguewzk.qfnuleaver.controller.*.*(..))")
    public void controllerPointcut() {
    }

    @Pointcut("@annotation(io.github.plaguewzk.qfnuleaver.annotation.log.HttpLog)")
    public void httpLogPointcut() {
    }

    @Around("controllerPointcut() || httpLogPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("==========请求开始========");
        long startTime = System.currentTimeMillis();
        ServletRequestAttributes requestAttributes = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes());
        HttpServletRequest request = Objects.requireNonNull(requestAttributes).getRequest();
        String safeArgs = filterArgs(joinPoint.getArgs());
        log.info("URL          : {}", request.getRequestURL().toString());
        log.info("HTTP Method  : {}", request.getMethod());
        log.info("IP           : {}", request.getRemoteAddr());
        log.info("Class Method : {}.{}", joinPoint.getSignature().getDeclaringTypeName(), joinPoint.getSignature().getName());
        log.info("Request Args : {}", safeArgs);
        Object proceed = joinPoint.proceed();
        log.info("Response     : {}", proceed != null ? "Success (Content Hidden)" : "Null");
        log.info("TIME COST: {}", System.currentTimeMillis() - startTime);
        log.info("==========请求结束========");
        return proceed;
    }

    private String filterArgs(Object[] args) {
        List<Object> safeArgs = new ArrayList<>();
        for (Object arg : args) {
            if (arg instanceof MultipartFile file) {
                safeArgs.add("FILE: " + file.getName() + " (SIZE: " + file.getSize() + ")");
            } else {
                if (!(arg instanceof HttpServletRequest) && !(arg instanceof HttpServletResponse)) {
                    safeArgs.add(arg);
                }
            }
        }
        return safeArgs.toString();
    }
}
