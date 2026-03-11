package cn.itcast.hotel.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
 * @Author: ganyi
 * @Date:2026/3/11
 * @Description:
 *
 * */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestResult {
    Object data;
    String message;
    int code;

    public static RestResult success(Object result) {
        RestResult res = RestResult.builder().code(200).message("操作成功").data(result).build();
        return res;
    }

    public static RestResult fail(int code,String message) {
        RestResult res = RestResult.builder().code(code).message(message).build();
        return res;
    }
}
