package io.github.plaguewzk.qfnuleaver.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created on 2025/12/4 01:08
 *
 * @author PlagueWZK
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result {
    public static final Integer SUCCESS = 200;
    public static final Integer FAILURE = 500;

    private Integer code;
    private String msg;
    private Object data;

    public static Result success() {
        return new Result(200, "success", null);
    }

    public static Result success(Object data) {
        Result success = success();
        success.setData(data);
        return success;
    }

    public static Result error() {
        return new Result(0, "error", null);
    }

    public static Result error(Integer code, String msg) {
        Result error = error();
        error.setCode(code);
        error.setMsg(msg);
        return error;
    }

    public static Result error(String msg) {
        return error(FAILURE, msg);
    }
}
