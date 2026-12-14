package com.studybuddy;

import org.springframework.boot.SpringApplication;

public class TestStudybuddyApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(StudybuddyApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
