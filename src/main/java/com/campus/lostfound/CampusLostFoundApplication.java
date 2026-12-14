package com.campus.lostfound;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园失物招领平台 —— 启动类。
 *
 * <p>技术栈：Spring Boot 4.1.1 + Java 21 + MySQL 8 + Spring Data JPA + Thymeleaf。</p>
 */
@SpringBootApplication
public class CampusLostFoundApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLostFoundApplication.class, args);
    }
}
