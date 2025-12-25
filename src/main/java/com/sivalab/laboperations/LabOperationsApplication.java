package com.sivalab.laboperations;

import com.sivalab.laboperations.config.RateLimitingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RateLimitingProperties.class)
public class LabOperationsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LabOperationsApplication.class, args);
    }
}
