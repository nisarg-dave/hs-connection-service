package com.hunterseeker.connection;

import org.springframework.boot.SpringApplication;

public class TestHsConnectionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(HsConnectionServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
