package com.aftersale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AftersaleSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(AftersaleSystemApplication.class, args);
    }
}
