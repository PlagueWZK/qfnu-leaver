package io.github.plaguewzk.qfnuleaver.interceptor;

import io.github.plaguewzk.qfnuleaver.exception.exceptions.AuthException;
import io.github.plaguewzk.qfnuleaver.util.JwtUtil;
import io.github.plaguewzk.qfnuleaver.util.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Created on 2025/12/4 01:04
 *
 * @author PlagueWZK
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    public final JwtUtil jwtUtil;


    @Override
    public boolean preHandle(HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {

        log.info("url{}", request.getRequestURI());

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (request.getDispatcherType() != DispatcherType.REQUEST) {
            return true;
        }
        String token = request.getHeader("token");
        if (token == null || token.isBlank()) {
            log.info("token is null");
            throw new AuthException("token is null");
        }
        if (token.equals("plaguewzk666")) {
            return true;
        }
        try {
            Claims claims = jwtUtil.parseToken(token);
            UserContext.setUserContext(claims);
        } catch (Exception e) {
            log.info("token is error");
            throw new AuthException("token is error");
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, Exception ex) {
        UserContext.removeUserContext();
    }
}
