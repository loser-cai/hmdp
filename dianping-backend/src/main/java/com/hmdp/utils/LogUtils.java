package com.hmdp.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;

/*
 * @Author: ganyi
 * @Date:2026/3/8
 * @Description:
 *
 * */
@Slf4j
public class LogUtils {
    public static void jsonLog(Object sendResult) {
        log.info(JSON.toJSONString(sendResult,SerializerFeature.PrettyFormat));
    }
}
