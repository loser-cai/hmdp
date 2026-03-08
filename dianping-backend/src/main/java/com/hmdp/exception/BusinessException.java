package com.hmdp.exception;

/*
 * @Author: ganyi
 * @Date:2026/3/7
 * @Description:
 *
 * */
public class BusinessException extends RuntimeException {
    //T data;
    public static void main(String[] args) {

    }

    public <T extends Throwable> void r(T a) throws T {
        throw a;
    }
}
