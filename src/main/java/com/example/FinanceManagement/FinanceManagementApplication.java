package com.example.FinanceManagement;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FinanceManagementApplication {

	public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .directory("./")     // <— NÓ BIẾT .env Ở ĐÂY
                .filename(".env")
                .load();
        System.setProperty("app.jwt.secret", dotenv.get("SECRET_KEY"));
		SpringApplication.run(FinanceManagementApplication.class, args);
	}

}
