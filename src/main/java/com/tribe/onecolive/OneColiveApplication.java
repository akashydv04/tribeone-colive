package com.tribe.onecolive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@ComponentScan(basePackages = "com.tribe.onecolive")
public class OneColiveApplication {
    public static void main(String[] args) {
        SpringApplication.run(OneColiveApplication.class, args);
    }
}

