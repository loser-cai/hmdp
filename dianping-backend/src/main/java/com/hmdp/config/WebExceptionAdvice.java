package com.hmdp.config;

import com.hmdp.dto.Result;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.remoting.exception.RemotingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class WebExceptionAdvice {

    @SneakyThrows
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException e) {
        log.error(e.toString(),e);
        throw new Exception(e);
        //return Result.fail("服务器异常");
    }

    @ExceptionHandler(Exception.class)
    public Result handlerMessageException(RuntimeException e) {
        log.error(e.toString(),e);
        try {
        } catch(RuntimeException e2) {
            e2.printStackTrace();
        } catch(Exception exception) {
            exception.printStackTrace();
        }
        return Result.fail("服务器异常2");
    }
    //@ExceptionHandler
}
