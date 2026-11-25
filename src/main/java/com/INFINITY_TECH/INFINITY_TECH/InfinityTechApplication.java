package com.INFINITY_TECH.INFINITY_TECH;

import com.INFINITY_TECH.INFINITY_TECH.config.AdminProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(AdminProperties.class)
@EnableScheduling
public class InfinityTechApplication {

	public static void main(String[] args) {
		SpringApplication.run(InfinityTechApplication.class, args);
	}

}
