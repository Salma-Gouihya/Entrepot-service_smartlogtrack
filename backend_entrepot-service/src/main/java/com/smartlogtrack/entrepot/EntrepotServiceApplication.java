package com.smartlogtrack.entrepot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.smartlogtrack.entrepot")
public class EntrepotServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(EntrepotServiceApplication.class, args);
	}

}
