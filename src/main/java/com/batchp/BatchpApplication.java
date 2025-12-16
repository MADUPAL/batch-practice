package com.batchp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class BatchpApplication {

	public static void main(String[] args) {
		SpringApplication.run(BatchpApplication.class, args);
	}

}
