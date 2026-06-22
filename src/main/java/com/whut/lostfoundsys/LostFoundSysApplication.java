package com.whut.lostfoundsys;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.whut.lostfoundsys.mapper")
public class LostFoundSysApplication {

    public static void main(String[] args) {
        SpringApplication.run(LostFoundSysApplication.class, args);
    }

}
