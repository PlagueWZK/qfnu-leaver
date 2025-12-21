package io.github.plaguewzk.qfnuleaver.controller;

import io.github.plaguewzk.qfnuleaver.pojo.Result;
import io.github.plaguewzk.qfnuleaver.service.DataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created on 2025/12/21 18:31
 *
 * @author PlagueWZK
 */

@Slf4j
@RestController
@RequestMapping("/api/operate")
@RequiredArgsConstructor
public class OperatorController {
    private final DataService dataService;

    @DeleteMapping("/delete/{id}")
    public Result deleteDataById(@PathVariable String id) {
        log.debug("删除Data{}操作", id);
        dataService.deleteDataById(id);
        return Result.success("成功删除数据");
    }
}
