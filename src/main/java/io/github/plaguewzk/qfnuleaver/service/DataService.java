package io.github.plaguewzk.qfnuleaver.service;

import io.github.plaguewzk.qfnuleaver.mapper.DataMapper;
import io.github.plaguewzk.qfnuleaver.pojo.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created on 2025/12/7 00:27
 *
 * @author PlagueWZK
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class DataService {
    private final DataMapper dataMapper;

    public Data getDataById(String id) {
        return dataMapper.getDataById(id);
    }

    public List<Data> getDataByStuId(String stuId) {
        return dataMapper.getDataByStuId(stuId);
    }

    public Data getLastestDataByStuId(String stuId) {
        List<Data> data = getDataByStuId(stuId);
        if (data.isEmpty()) {
            return null;
        }
        return data.getFirst();
    }
}
