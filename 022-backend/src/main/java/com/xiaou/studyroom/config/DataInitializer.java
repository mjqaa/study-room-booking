package com.xiaou.studyroom.config;

import com.xiaou.studyroom.entity.User;
import com.xiaou.studyroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Check if admin user exists
        User admin = userService.getUserByUsername("admin");
        if (admin == null) {
            // Create admin user
            admin = new User();
            admin.setUsername("admin");
            // Plain text password for testing
            admin.setPassword("123456");
            admin.setRealName("Admin");
            admin.setDepartment("Admin Department");
            admin.setCreditScore(100);
            admin.setStatus(1);
            userService.save(admin);
            System.out.println("Admin user created successfully!");
        } else {
            // Update admin password to plain text for testing
            admin.setPassword("123456");
            userService.updateById(admin);
            System.out.println("Admin user password updated successfully!");
        }
    }
}
