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
    private static final int STRICT_LIMIT_COUNT = 5;
    private static final int GLOBAL_LIMIT_COUNT = 60;
    private static final int LIMIT_TIME = 60;
    private static final long BAN_DURATION = 24 * 60 * 60 * 1000L;
    private static final int MAX_CACHE_SIZE = 10000;
    private static final Map<String, long[]> limitMap = new ConcurrentHashMap<>();
    private static final Map<String, Long> blockMap = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String ip = getIpAddress(request);
        long now = System.currentTimeMillis();
        if (blockMap.containsKey(ip)) {
            if (blockMap.get(ip) > now) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
            blockMap.remove(ip);
            limitMap.remove(ip);
        }

        if (limitMap.size() > MAX_CACHE_SIZE) {
            limitMap.clear();
            log.warn("Clean limit map due to size limit");
        }
        if (blockMap.size() > MAX_CACHE_SIZE) {
            blockMap.entrySet().removeIf(entry -> entry.getValue() < now);
            if (blockMap.size() > MAX_CACHE_SIZE) {
                blockMap.clear();
                log.warn("Block map cleared due to size limit");
            }
        }

        String uri = request.getRequestURI();
        int currentLimitCount;

        currentLimitCount = (uri.contains("/api/auth/register") || uri.contains("/api/generate")) ? STRICT_LIMIT_COUNT : GLOBAL_LIMIT_COUNT;

        long[] stats = limitMap.computeIfAbsent(ip, (k) -> new long[]{0L, now});
        if (now - stats[1] >= LIMIT_TIME * 1000) {
            stats[0] = 0L;
            stats[1] = now;
        }
        stats[0]++;
        if (stats[0] > currentLimitCount) {
            blockMap.put(ip, now + BAN_DURATION);
            log.warn("IP [{}] blocked due to excessive requests on [{}]. Count: {}", ip, uri, stats[0]);
            throw new TooManyRequestException("操作过于频繁，系统已自动封禁您的IP 24小时!");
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