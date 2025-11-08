package com.example.demo.config;

import com.example.demo.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;

    public DataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Инициализация ролей
        userService.initializeRoles();
        
        // Создание администратора по умолчанию
        userService.createAdminUser();
        
        System.out.println("✅ Данные инициализированы: созданы роли и пользователь admin/admin");
    }
}