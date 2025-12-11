package io.github.plaguewzk.qfnuleaver.interceptor;

import io.github.plaguewzk.qfnuleaver.exception.exceptions.TooManyRequestException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created on 2025/12/10 02:00
 *
 * @author PlagueWZK
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class LimitInterceptor implements HandlerInterceptor {
    private static final int LIMIT_COUNT = 5;
    private static final int LIMIT_TIME = 60;
    private static final Map<String, long[]> limitMap = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String ip = getIpAddress(request);
        long now = System.currentTimeMillis();
        long[] stats = limitMap.computeIfAbsent(ip, (k) -> new long[]{0L, now});
        if (now - stats[1] >= LIMIT_TIME * 1000) {
            stats[0] = 0L;
            stats[1] = now;
        }
        stats[0]++;
        if (stats[0] > LIMIT_COUNT) {
            throw new TooManyRequestException("操作过于频繁，请稍后再试!");
        }
        return true;
    }


    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (isNullIp(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (isNullIp(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    private boolean isNullIp(String ip) {
        return ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip);
    }
}