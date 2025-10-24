package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RgSb1Application {

    public static void main(String[] args) {
        SpringApplication.run(RgSb1Application.class, args);
        System.out.println("=========================================");
        System.out.println("Spring Boot 后端服务启动成功!");
        System.out.println("服务地址: http://localhost:8080");
        System.out.println("API文档:");
        System.out.println("  GET    http://localhost:8080/api/health");
        System.out.println("  GET    http://localhost:8080/api/users");
        System.out.println("  POST   http://localhost:8080/api/users");
        System.out.println("  PUT    http://localhost:8080/api/users/{id}");
        System.out.println("  DELETE http://localhost:8080/api/users/{id}");
        System.out.println("=========================================");
    }
}