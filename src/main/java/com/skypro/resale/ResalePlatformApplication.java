package com.skypro.resale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.skypro.resale", "com.skypro"})
public class ResalePlatformApplication {
	public static void main(String[] args) {
		SpringApplication.run(ResalePlatformApplication.class, args);
	}
}