package com.megamovie.megamovie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MegamovieApplication {

	public static void main(String[] args) {
		SpringApplication.run(MegamovieApplication.class, args);
	}

}
