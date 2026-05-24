package com.kannan.project.DeskHub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DeskHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeskHubApplication.class, args);
    }
}
