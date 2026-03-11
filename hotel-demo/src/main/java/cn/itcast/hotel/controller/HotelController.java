package cn.itcast.hotel.controller;

import cn.itcast.hotel.DTO.HotelListRequestParam;
import cn.itcast.hotel.DTO.HotelListResult;
import cn.itcast.hotel.DTO.RestResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * @Author: ganyi
 * @Date:2026/3/11
 * @Description:
 *
 * */
@Slf4j
@RestController
@RequestMapping("/hotel")
public class HotelController {
    @PostMapping("/list")
    public RestResult list(@RequestBody HotelListRequestParam param) {
        log.info("查询酒店列表");
        return RestResult.success(HotelListResult.builder().hotels(List.of()).total(10).build());
    }

}
