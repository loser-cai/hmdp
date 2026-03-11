package com.hmdp.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/*
 * @Author: ganyi
 * @Date:2026/3/8
 * @Description:
 *
 * */
@Data
@Slf4j
@Component
public class SnowFlakeGenerator implements IdentifierGenerator {
    @Autowired
    private StringRedisTemplate redisTemplate;

    public static final int EXPIRE_TTL = 60;
    public static final int REFRESH_TTL = 50;
    private DefaultRedisScript<Long> GET_MACHINE_ID_SCRIPT;
    private volatile AtomicLong seq = new AtomicLong(0);
    private volatile AtomicLong standbySeq = new AtomicLong(0);
    private long lastTimeStamp = -1L;
    private long machineId = -1;
    private long sign = 0;
    private String startIp;


    //
    // sign-1 time-41 machineId-7 standbySeq-3 seq -
    public static final Integer MAX_SEQ = (1 << 12) - 1;
    public static final Integer MAX_STANDBY_SEQ = 1 << 3;
    public static final Integer MAX_MACHINE_ID = 1 << 3;

    //if current timeStamp is
    //this may be con modified
    public SnowFlakeGenerator(StringRedisTemplate redisTemplate) throws IOException {
        startIp = InetAddress.getLocalHost().getHostAddress();
        ClassPathResource resource = new ClassPathResource("lua/getMachineId.lua");
        //GET_MACHINE_ID_SCRIPT.setLocation(resource);
        GET_MACHINE_ID_SCRIPT = new DefaultRedisScript<>(new String(new FileInputStream(resource.getFile()).readAllBytes()),Long.class);
    }

    @Override
    public Number nextId(Object entity) {
        long timeStamp = System.currentTimeMillis();
        //use the lower bit of timestamp
        long timeStampBits = timeStamp;
        long thisSeq = 0;
        if(Objects.equals(lastTimeStamp,System.currentTimeMillis())){
            if(seq.get() == MAX_SEQ){
                seq.compareAndSet(MAX_SEQ,-1);
            }
            thisSeq = seq.getAndIncrement();
        }
        //        1 41
        long standbySeqBits = standbySeq.get();
        return timeStampBits << 22 | standbySeqBits << 19 | machineId << 12 | thisSeq;
    }

    //renew machine id from redis
    private void renewMachineIdFromRedis() {
        //start a new thread to renew the time;
        //    60 s every time 50 seconds to renew
        new Thread(()->{
            log.info("start renew machine id thread");
            int retryTime = 10;
            while(true) {
                try {
                    redisTemplate.opsForValue().set("machineId:" + startIp,startIp,EXPIRE_TTL);
                    Thread.sleep(TimeUnit.SECONDS.toMillis(REFRESH_TTL));
                } catch(InterruptedException e) {
                    //try renew again for serval times;
                    log.error("renew machine id interrupted",e);
                    if(retryTime-- < 0){
                        throw new RuntimeException(e);
                    }
                    //throw new RuntimeException(e);
                }
            }
        });
    }

    @PostConstruct
    public void getMachineIdFromRedis() {
        //    get a free id from redis and return it
        //    we should quickly return it rather than send multi request
        //    write a lua script to get a free id and set the expire time for it
        Long execute = redisTemplate.execute(GET_MACHINE_ID_SCRIPT,List.of(),startIp,String.valueOf(EXPIRE_TTL));
        if(Objects.equals(execute,-1)){
            System.exit(-1);
            return;
        }
        this.machineId = execute;
        this.renewMachineIdFromRedis();
        log.info("get machine id:{}",machineId);
        return;

    }
}
