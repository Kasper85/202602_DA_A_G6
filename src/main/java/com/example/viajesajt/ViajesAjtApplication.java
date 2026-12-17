package com.example.viajesajt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ServletComponentScan
@EnableScheduling
@ConfigurationPropertiesScan
public class ViajesAjtApplication {

    public static void main(String[] args) {
        SpringApplication.run(ViajesAjtApplication.class, args);
    }
}
