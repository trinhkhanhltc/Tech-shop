package com.example;

import com.example.config.CryptionAES;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.example.config.StorageProperties;
import com.example.service.StorageService;
import org.springframework.core.env.Environment;

@Slf4j
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
@EnableConfigurationProperties(StorageProperties.class)
public class MollaShopApplication {
	public static void main(String[] args) {
		Environment env = SpringApplication
				.run(MollaShopApplication.class, args)
				.getEnvironment();
		String port = env.getProperty("server.port");
		log.info("Application is runing at: http://localhost:" + port + "/molla/home");
		log.info("Admin management: http://localhost:" + port + "/auth/login");
	}

	@Bean
	CommandLineRunner init(StorageService storageService) {
		return (args -> {
			storageService.init();
		});
	}

}
