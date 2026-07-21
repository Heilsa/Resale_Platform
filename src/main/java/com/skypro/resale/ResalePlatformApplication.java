package com.skypro.resale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"com.skypro"})
@EnableJpaRepositories(basePackages = {"com.skypro.repository"})
@EntityScan(basePackages = {"com.skypro.model"})
public class ResalePlatformApplication {
	public static void main(String[] args) {
		SpringApplication.run(ResalePlatformApplication.class, args);
	}
}