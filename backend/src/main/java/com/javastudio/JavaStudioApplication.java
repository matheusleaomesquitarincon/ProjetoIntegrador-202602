package com.javastudio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class JavaStudioApplication {

    public static void main(String[] args) {
        SpringApplication.run(JavaStudioApplication.class, args);
    }
}
