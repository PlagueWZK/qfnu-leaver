package io.github.plaguewzk.qfnuleaver.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Created on 2025/12/4 20:28
 *
 * @author PlagueWZK
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String id;
    private String name;
    private String password;
    private LocalDateTime addTime;
    private LocalDateTime updateTime;
}
