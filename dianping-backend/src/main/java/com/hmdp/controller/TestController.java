package com.hmdp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * @Author: ganyi
 * @Date:2026/3/9
 * @Description:
 *
 * */
@RestController
public class TestController {
    @GetMapping("/")
    public String test() {
        throw new RuntimeException("test");
    }
}
