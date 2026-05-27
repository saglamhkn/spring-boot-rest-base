package com.example.springbase;

import org.springframework.boot.SpringApplication;

public class TestSpringBootRestBaseApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpringBootRestBaseApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
