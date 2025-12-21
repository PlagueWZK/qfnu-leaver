package io.github.plaguewzk.qfnuleaver.service;

import io.github.plaguewzk.qfnuleaver.annotation.exception.AuthException;
import io.github.plaguewzk.qfnuleaver.mapper.UserMapper;
import io.github.plaguewzk.qfnuleaver.pojo.User;
import io.github.plaguewzk.qfnuleaver.util.JwtUtil;
import io.github.plaguewzk.qfnuleaver.util.UserContext;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Created on 2025/12/4 20:27
 *
 * @author PlagueWZK
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public void register(User user) {
        User userById = userMapper.getUserById(user.getId());
        if (userById != null) {
            throw new AuthException("用户已注册");
        }
        String rawPassword = user.getPassword();
        String password = passwordEncoder.encode(rawPassword);
        user.setPassword(password);
        user.setAddTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insertUser(user);
    }

    public String login(User user) {
        String id = user.getId();
        String rawPassword = user.getPassword();
        User rightUser = userMapper.getUserById(id);
        if (rightUser == null) {
            log.info("用户不存在:{}", user);
            throw new AuthException("用户不存在!");
        }
        boolean check = passwordEncoder.matches(rawPassword, rightUser.getPassword());
        if (!check) {
            log.info("用户名或密码错误:{}", user);
            throw new AuthException("用户名或密码错误");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", rightUser.getId());
        claims.put("name", rightUser.getName());
        return jwtUtil.generateToken(claims);
    }

    public User getUserById(String id) {
        return userMapper.getUserById(id);
    }

    public User getLocalUserInfo() {
        Claims claims = UserContext.getUserContext();
        String id = claims.get("id").toString();
        String name = claims.get("name").toString();
        log.info("用户获取信息id={}, name={}", id, name);
        return new User(id, name, null, null, null);
    }
}