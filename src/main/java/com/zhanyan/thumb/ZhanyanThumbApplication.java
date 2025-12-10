package com.zhanyan.thumb;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.zhanyan.thumb.mapper")
public class ZhanyanThumbApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhanyanThumbApplication.class, args);
    }

}
