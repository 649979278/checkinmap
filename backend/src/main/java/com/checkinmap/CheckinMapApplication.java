package com.checkinmap;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.checkinmap.mapper")
public class CheckinMapApplication {
    public static void main(String[] args) {
        SpringApplication.run(CheckinMapApplication.class, args);
    }
}
