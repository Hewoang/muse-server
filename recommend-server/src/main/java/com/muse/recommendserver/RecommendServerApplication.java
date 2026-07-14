package com.muse.recommendserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.muse.recommendserver", "com.muse.commonbase", "com.muse.commoncore"})
public class RecommendServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(RecommendServerApplication.class, args);
    }
}
