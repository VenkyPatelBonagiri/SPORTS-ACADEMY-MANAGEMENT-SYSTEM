package com.sportsacademy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sports Academy Management System
 * Main entry point for the Spring Boot application.
 */
@SpringBootApplication
public class SportsAcademyApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportsAcademyApplication.class, args);
        System.out.println("=========================================");
        System.out.println("  Sports Academy Management System");
        System.out.println("  Running at: http://localhost:8080");
        System.out.println("=========================================");
    }
}
