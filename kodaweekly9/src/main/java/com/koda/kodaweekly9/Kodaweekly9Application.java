package com.koda.kodaweekly9;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Kodaweekly9Application {

	public static void main(String[] args) {
		SpringApplication.run(Kodaweekly9Application.class, args);
	}

}
