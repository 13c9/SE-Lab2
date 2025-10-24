package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:8081", "http://localhost:8080"})
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 健康检查端点
     * GET http://localhost:8080/api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Spring Boot后端服务运行正常");
        response.put("timestamp", System.currentTimeMillis());
        response.put("userCount", userService.getUserCount());

        System.out.println("健康检查请求 - 服务状态正常");
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有用户
     * GET http://localhost:8080/api/users
     */
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();

            System.out.println("获取所有用户请求 - 返回 " + users.size() + " 个用户");
            // 直接返回用户列表，而不是包装对象
            return ResponseEntity.ok(users);

        } catch (Exception e) {
            System.err.println("获取用户列表时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 根据ID获取用户
     * GET http://localhost:8080/api/users/{id}
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Integer id) {
        try {
            User user = userService.getUserById(id);

            if (user != null) {
                System.out.println("获取用户请求 - ID: " + id + " - 用户存在");
                return ResponseEntity.ok(user);
            } else {
                System.out.println("获取用户请求 - ID: " + id + " - 用户不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("获取用户时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 创建新用户
     * POST http://localhost:8080/api/users
     */
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        try {
            // 验证输入
            if (user == null) {
                System.out.println("创建用户请求 - 错误: 请求体为空");
                return ResponseEntity.badRequest().build();
            }

            if (user.getName() == null || user.getName().trim().isEmpty()) {
                System.out.println("创建用户请求 - 错误: 用户名为空");
                return ResponseEntity.badRequest().build();
            }

            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                System.out.println("创建用户请求 - 错误: 邮箱为空");
                return ResponseEntity.badRequest().build();
            }

            // 清理输入数据
            user.setName(user.getName().trim());
            user.setEmail(user.getEmail().trim());

            // 检查邮箱是否已存在
            if (userService.isEmailExists(user.getEmail())) {
                System.out.println("创建用户请求 - 错误: 邮箱已存在 - " + user.getEmail());
                return ResponseEntity.badRequest().build();
            }

            // 创建用户
            User createdUser = userService.createUser(user);

            System.out.println("创建用户请求 - 成功创建用户: " + createdUser);
            // 直接返回创建的用户对象
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);

        } catch (Exception e) {
            System.err.println("创建用户时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 更新用户
     * PUT http://localhost:8080/api/users/{id}
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Integer id, @RequestBody User updatedUser) {
        try {
            // 验证输入
            if (updatedUser == null) {
                System.out.println("更新用户请求 - 错误: 请求体为空");
                return ResponseEntity.badRequest().build();
            }

            if (updatedUser.getName() == null || updatedUser.getName().trim().isEmpty()) {
                System.out.println("更新用户请求 - 错误: 用户名为空");
                return ResponseEntity.badRequest().build();
            }

            if (updatedUser.getEmail() == null || updatedUser.getEmail().trim().isEmpty()) {
                System.out.println("更新用户请求 - 错误: 邮箱为空");
                return ResponseEntity.badRequest().build();
            }

            // 清理输入数据
            updatedUser.setName(updatedUser.getName().trim());
            updatedUser.setEmail(updatedUser.getEmail().trim());

            // 检查用户是否存在
            User existingUser = userService.getUserById(id);
            if (existingUser == null) {
                System.out.println("更新用户请求 - 错误: 用户不存在 - ID: " + id);
                return ResponseEntity.notFound().build();
            }

            // 检查邮箱是否被其他用户使用
            User userWithSameEmail = userService.findUserByEmail(updatedUser.getEmail());
            if (userWithSameEmail != null && !userWithSameEmail.getId().equals(id)) {
                System.out.println("更新用户请求 - 错误: 邮箱已被其他用户使用 - " + updatedUser.getEmail());
                return ResponseEntity.badRequest().build();
            }

            // 更新用户
            User user = userService.updateUser(id, updatedUser);

            System.out.println("更新用户请求 - 成功更新用户: " + user);
            return ResponseEntity.ok(user);

        } catch (Exception e) {
            System.err.println("更新用户时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 删除用户
     * DELETE http://localhost:8080/api/users/{id}
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        try {
            boolean deleted = userService.deleteUser(id);

            if (deleted) {
                System.out.println("删除用户请求 - 成功删除用户, ID: " + id);
                return ResponseEntity.ok().build();
            } else {
                System.out.println("删除用户请求 - 错误: 用户不存在 - ID: " + id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("删除用户时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}