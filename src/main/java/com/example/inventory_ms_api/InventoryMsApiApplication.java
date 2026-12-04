package com.example.inventory_ms_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class InventoryMsApiApplication {
	public static void main(String[] args) {
		SpringApplication.run(InventoryMsApiApplication.class, args);
	}
}
