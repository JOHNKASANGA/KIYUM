package com.MEALONE.KIYUM;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KiyumApplication {

	public static void main(String[] args) {
		SpringApplication.run(KiyumApplication.class, args);
	}

}
