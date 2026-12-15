package com.studybuddy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class StudybuddyApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudybuddyApiApplication.class, args);
    }
}
