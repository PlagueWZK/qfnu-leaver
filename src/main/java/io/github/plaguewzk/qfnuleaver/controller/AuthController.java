package io.github.plaguewzk.qfnuleaver.controller;

import io.github.plaguewzk.qfnuleaver.pojo.Result;
import io.github.plaguewzk.qfnuleaver.pojo.User;
import io.github.plaguewzk.qfnuleaver.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Created on 2025/12/4 01:01
 *r
 * @author PlagueWZK
 */

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    public Result register(@RequestBody User user){
        log.debug("用户注册{}", user);
        userService.register(user);
        return Result.success();
    }

    @PostMapping("/login")
    public Result login(@RequestBody User user){
        log.debug("用户登录{}", user);
        String token = userService.login(user);
        return Result.success(token);
    }

    @GetMapping("/check")
    public Result check(){
        return Result.success();
    }
}
