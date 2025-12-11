package io.github.plaguewzk.qfnuleaver.service;

import io.github.plaguewzk.qfnuleaver.mapper.DataMapper;
import io.github.plaguewzk.qfnuleaver.pojo.Data;
import io.github.plaguewzk.qfnuleaver.util.IdGenerator;
import io.github.plaguewzk.qfnuleaver.util.QrCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Created on 2025/12/6 20:56
 *
 * @author PlagueWZK
 */

@Service
@RequiredArgsConstructor
public class GenerateService {

    private final DataMapper dataMapper;
    private final UserService userService;

    @Value("${qfnu-leaver.QR-code-website}")
    private String BASE_URL;

    public String generateQrCode(Data data) {
        if (!data.getStuId().equals(userService.getLocalUserInfo().getId())) {
            throw new UnsupportedOperationException("请假学号和本账号学号不同！");
        }
        String newId = IdGenerator.generateId(10);
        data.setId(newId);
        data.setTime(LocalDateTime.now(ZoneId.of("GMT+8")));
        dataMapper.insertData(data);
        String url = BASE_URL + "?id=" + newId;
        return QrCodeUtil.generateBase64QrCode(url);
    }

}
