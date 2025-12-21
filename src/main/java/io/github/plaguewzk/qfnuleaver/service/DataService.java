package io.github.plaguewzk.qfnuleaver.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.github.plaguewzk.qfnuleaver.annotation.exception.NotFoundException;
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
        Data dataById = dataMapper.getDataById(id);
        if (dataById == null) {
            throw new NotFoundException("数据不存在");
        }
        return dataById;
    }

    public void deleteDataById(String id) {
        dataMapper.deleteDataById(id);
    }

    public List<Data> getDataByStuId(String stuId) {
        return dataMapper.getDataByStuId(stuId);
    }

    public PageInfo<Data> getDataPage(String stuId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Data> data = dataMapper.getDataByStuId(stuId);
        return new PageInfo<>(data);
    }

    public Data getLastestDataByStuId(String stuId) {
        List<Data> data = getDataByStuId(stuId);
        if (data.isEmpty()) {
            return null;
        }
        return data.getFirst();
    }
}