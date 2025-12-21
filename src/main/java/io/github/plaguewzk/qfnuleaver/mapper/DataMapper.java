package io.github.plaguewzk.qfnuleaver.mapper;

import io.github.plaguewzk.qfnuleaver.pojo.Data;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Created on 2025/12/6 21:00
 *
 * @author PlagueWZK
 */

@Mapper
public interface DataMapper {
    void insertData(Data data);
    Data getDataById(String id);
    List<Data> getDataByStuId(String stuId);
    void deleteDataById(String id);
}
