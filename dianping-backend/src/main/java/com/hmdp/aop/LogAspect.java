package com.hmdp.aop;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.ognl.ASTBitNegate;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.aop.AfterAdvice;
import org.springframework.aop.MethodBeforeAdvice;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;

/*
 * @Author: ganyi
 * @Date:2026/3/8
 * @Description:
 *
 * */
@Slf4j
@Aspect
@Component
public class LogAspect implements MethodBeforeAdvice {
    //@
    @Before("execution(public Integer com.hmdp.controller.*.*(Integer,Integer))")
    public void before3Integer(JoinPoint jp) throws JsonProcessingException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        log.info(jp.getSignature().toLongString());
        log.info(Arrays.toString(jp.getArgs()));
        log.info(jp.getKind());
        log.info(jp.getThis().toString());
        log.info(jp.getTarget().toString());
        //Arrays.sort(new int[],);
        //Method sum1 = jp.getThis().getClass().getMethod("sum1",Integer.class,Integer.class);
        //Method originMethod = jp.getThis().getClass().getMethod("sum1",Integer.class,Integer.class);
        //sum1.invoke(jp.getThis(),1,2);
    }


    //@Around("pointcut()")
    @Pointcut("execution(public * com.hmdp.controller.*.*(..))")
    public void pointcut() {

    }

    @Override
    public void before(Method method,Object[] args,@Nullable Object target) throws Throwable {
        log.info("方法名：{}",method.getName());
        log.info(JSON.toJSONString(target));
    }
}

