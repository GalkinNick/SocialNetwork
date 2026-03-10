package ru.skillbox.socialnetwork.dialog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class DialogApplication {

	public static void main(String[] args) {
		SpringApplication.run(DialogApplication.class, args);
	}

}
