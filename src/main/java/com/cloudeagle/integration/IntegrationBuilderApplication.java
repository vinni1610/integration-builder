package com.cloudeagle.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class IntegrationBuilderApplication {

	public static void main(String[] args) {
		SpringApplication.run(IntegrationBuilderApplication.class, args);

		System.out.println("\n" +
				"=================================================\n" +
				"   Integration Builder Started Successfully!   \n" +
				"=================================================\n" +
				"API Documentation: http://localhost:8080\n" +
				"Health Check: http://localhost:8080/api/v1/integrations/health\n" +
				"=================================================\n"
		);
	}
}