package com.codehck.BooksWave;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "httpSessionAuditorAware")
public class BooksWaveApplication {

	public static void main(String[] args) {
        SpringApplication.run(BooksWaveApplication.class, args);
	}
}
