package io.github.plaguewzk.qfnuleaver.mapper;

import io.github.plaguewzk.qfnuleaver.pojo.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * Created on 2025/12/4 21:00
 *
 * @author PlagueWZK
 */

@Mapper
public interface UserMapper {

    void insertUser(User user);

    User getUserById(String id);
}
