package io.github.plaguewzk.qfnuleaver.controller;

import com.github.pagehelper.PageInfo;
import io.github.plaguewzk.qfnuleaver.pojo.Data;
import io.github.plaguewzk.qfnuleaver.pojo.Result;
import io.github.plaguewzk.qfnuleaver.pojo.User;
import io.github.plaguewzk.qfnuleaver.service.DataService;
import io.github.plaguewzk.qfnuleaver.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/verify/{id}")
    public Result getInfo(@PathVariable String id) {
        log.debug("扫码获取数据{}", id);
        Data dataById = dataService.getDataById(id);
        return Result.success(dataById);
    }

    @GetMapping("/getDataById/{id}")
    public Result getDataById(@PathVariable String id) {
        log.debug("获取数据{}", id);
        Data data = dataService.getDataById(id);
        return Result.success(data);
    }

    @GetMapping
    public Result getLocalUserInfo() {
        log.debug("获取用户信息");
        User user = userService.getLocalUserInfo();
        return Result.success(user);
    }

    @GetMapping("/getLatestData")
    public Result getUserLastestData() {
        User user = userService.getLocalUserInfo();
        log.debug("获取用户最近数据{}", user);
        Data data = dataService.getLastestDataByStuId(user.getId());
        return Result.success(data);
    }

    @GetMapping("/getHistory")
    public Result getHistory(@RequestParam int pageNum, @RequestParam int pageSize) {
        User user = userService.getLocalUserInfo();
        log.debug("获取所有历史数据{}", user);
        PageInfo<Data> allData = dataService.getDataPage(user.getId(), pageNum, pageSize);
        return Result.success(allData);
    }
}
