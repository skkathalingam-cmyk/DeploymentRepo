package com.application.DeploymentApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Objects;

@SpringBootApplication
public class DeploymentApplication {
	public static void main(String[] args) {
		SpringApplication.run(DeploymentApplication.class, args);
	}

	@Component
	public static class ShowEffectiveDbProps implements CommandLineRunner {
		private final Environment env;

		public ShowEffectiveDbProps(Environment env) {
			this.env = env;
		}

		@Override
		public void run(String... args) {
			System.out.println("=== Effective datasource properties ===");
			System.out.println("spring.datasource.url = " + Objects.toString(env.getProperty("spring.datasource.url"), "<not-set>"));
			System.out.println("spring.datasource.username = " + Objects.toString(env.getProperty("spring.datasource.username"), "<not-set>"));
			String pw = env.getProperty("spring.datasource.password");
			System.out.println("spring.datasource.password = " + (pw == null ? "<not-set>" : "*****"));
			System.out.println("spring.datasource.driver-class-name = " + Objects.toString(env.getProperty("spring.datasource.driver-class-name"), "<not-set>"));
			System.out.println("spring.jpa.hibernate.ddl-auto = " + Objects.toString(env.getProperty("spring.jpa.hibernate.ddl-auto"), "<not-set>"));
			System.out.println("=======================================");
		}
	}
}
