package com.tribe.onecolive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class OneColiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(OneColiveApplication.class, args);
    }
}
