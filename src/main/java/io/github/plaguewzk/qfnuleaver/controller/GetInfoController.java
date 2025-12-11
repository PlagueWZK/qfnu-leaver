package io.github.plaguewzk.qfnuleaver.controller;

import io.github.plaguewzk.qfnuleaver.pojo.Data;
import io.github.plaguewzk.qfnuleaver.pojo.Result;
import io.github.plaguewzk.qfnuleaver.pojo.User;
import io.github.plaguewzk.qfnuleaver.service.DataService;
import io.github.plaguewzk.qfnuleaver.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created on 2025/12/7 01:35
 *
 * @author PlagueWZK
 */

@RestController
@RequestMapping("/api/info")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Slf4j
public class GetInfoController {
    private final DataService dataService;
    private final UserService userService;

    @GetMapping("/{id}")
    public Result getInfo(@PathVariable String id) {
        log.info("扫码获取数据{}", id);
        Data dataById = dataService.getDataById(id);
        return Result.success(dataById);
    }

    @GetMapping
    public Result getLocalUserInfo() {
        log.info("获取用户信息");
        User user = userService.getLocalUserInfo();
        return Result.success(user);
    }

    @GetMapping("/getLatestData")
    public Result getUserLastestData() {
        User user = userService.getLocalUserInfo();
        log.info("获取用户最近数据{}", user);
        Data data = dataService.getLastestDataByStuId(user.getId());
        return Result.success(data);
    }
}
