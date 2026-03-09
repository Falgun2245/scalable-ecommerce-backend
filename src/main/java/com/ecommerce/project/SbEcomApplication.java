package com.ecommerce.project;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class SbEcomApplication {

    public static void main(String[] args) {

        Dotenv dotenv  = Dotenv.configure().ignoreIfMissing().load();

        System.setProperty("DB_USERNAME",dotenv.get("DB_USERNAME"));
        System.setProperty("DB_PASSWORD",dotenv.get("DB_PASSWORD"));
        System.setProperty("SECRET_KEY",dotenv.get("SECRET_KEY"));
        System.setProperty("COOKIE_NAME",dotenv.get("COOKIE_NAME"));
        SpringApplication.run(SbEcomApplication.class, args);
    }
}