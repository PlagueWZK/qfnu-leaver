package io.github.plaguewzk.qfnuleaver.controller;

import io.github.plaguewzk.qfnuleaver.service.GenerateService;
import io.github.plaguewzk.qfnuleaver.pojo.Data;
import io.github.plaguewzk.qfnuleaver.pojo.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created on 2025/12/6 20:55
 *
 * @author PlagueWZK
 */

@RestController
@RequestMapping("/api/generate")
@RequiredArgsConstructor
@Slf4j
public class GenerateController {
    private final GenerateService generateService;
    @PostMapping("/upload")
    public Result upload(@RequestBody Data data) {
        log.debug("上传数据{}", data);
        String qrCodeUrl = generateService.generateQrCode(data);
        return Result.success(qrCodeUrl);
    }
}
