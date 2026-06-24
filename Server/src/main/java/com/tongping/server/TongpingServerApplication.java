package com.tongping.server;

import com.tongping.server.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class TongpingServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(TongpingServerApplication.class, args);
    }
}

