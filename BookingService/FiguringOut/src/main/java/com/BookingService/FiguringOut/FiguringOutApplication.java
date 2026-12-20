package com.BookingService.FiguringOut;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@EnableCaching
public class FiguringOutApplication {

	public static void main(String[] args) {
		SpringApplication.run(FiguringOutApplication.class, args);
	}

}
