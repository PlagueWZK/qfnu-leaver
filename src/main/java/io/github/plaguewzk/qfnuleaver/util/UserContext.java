package io.github.plaguewzk.qfnuleaver.util;

import io.jsonwebtoken.Claims;

/**
 * Created on 2025/12/7 16:36
 *
 * @author PlagueWZK
 */

public class UserContext {
    public static final ThreadLocal<Claims> threadLocal = new ThreadLocal<>();

    private UserContext() {
    }

    public static Claims getUserContext() {
        return threadLocal.get();
    }

    public static void setUserContext(Claims claims) {
        threadLocal.set(claims);
    }

    public static void removeUserContext() {
        threadLocal.remove();
    }
}
