package com.example.Emp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmpApplication {
    public static void main(String[] args) {
        // helpful debug if you run into headless issues:
        System.out.println("java.awt.headless = " + System.getProperty("java.awt.headless"));
        System.out.println("GraphicsEnvironment.isHeadless() = " + java.awt.GraphicsEnvironment.isHeadless());
        SpringApplication.run(EmpApplication.class, args);
    }
}
