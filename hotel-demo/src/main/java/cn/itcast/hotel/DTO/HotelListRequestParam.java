package cn.itcast.hotel.DTO;

import lombok.Data;

/*
 * @Author: ganyi
 * @Date:2026/3/11
 * @Description:
 *
 * */
//{"key":"","page":1,"size":5,"sortBy":"default"}
@Data
public class HotelListRequestParam {
    Integer page;
    String key;
    Integer size;
    String sortBy;
}
