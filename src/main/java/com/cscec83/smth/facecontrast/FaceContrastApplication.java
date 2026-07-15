package com.cscec83.smth.facecontrast;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.cscec83.smth.facecontrast")
@EnableScheduling
public class FaceContrastApplication {
    public static void main(String[] args) {
        SpringApplication.run(FaceContrastApplication.class, args);
    }

}
