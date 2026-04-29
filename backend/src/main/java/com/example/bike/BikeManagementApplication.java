package com.example.bike;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.bike.mapper")
public class BikeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(BikeManagementApplication.class, args);
    }

}
