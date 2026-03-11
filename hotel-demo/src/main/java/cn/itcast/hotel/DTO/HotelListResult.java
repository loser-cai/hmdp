package cn.itcast.hotel.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*
 * @Author: ganyi
 * @Date:2026/3/11
 * @Description:
 *
 * */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HotelListResult {
    Integer total;
    List<Object> hotels;
}
