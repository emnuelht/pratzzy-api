package com.emnuelht.API.Delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@SpringBootApplication
@EnableScheduling
public class ApiDeliveryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiDeliveryApplication.class, args);
	}

}
