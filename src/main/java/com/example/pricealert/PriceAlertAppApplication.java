package com.example.pricealert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PriceAlertAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(PriceAlertAppApplication.class, args);
	}

}
