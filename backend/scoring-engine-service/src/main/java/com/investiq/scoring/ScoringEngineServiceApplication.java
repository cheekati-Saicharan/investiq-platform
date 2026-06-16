package com.investiq.scoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ScoringEngineServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScoringEngineServiceApplication.class, args);
    }

}
