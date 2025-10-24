package com.example.demo.service;

import com.example.demo.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UserService {

    // 使用ConcurrentHashMap模拟数据库存储，线程安全
    private final ConcurrentHashMap<Integer, User> userDatabase = new ConcurrentHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    // 初始化一些测试数据
    public UserService() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        // 添加初始测试数据
        addUser(new User(idCounter.getAndIncrement(), "张三", "zhangsan@example.com"));
        addUser(new User(idCounter.getAndIncrement(), "李四", "lisi@example.com"));
        addUser(new User(idCounter.getAndIncrement(), "王五", "wangwu@example.com"));
        addUser(new User(idCounter.getAndIncrement(), "赵六", "zhaoliu@example.com"));

        System.out.println("初始化测试数据完成，当前用户数量: " + userDatabase.size());
    }

    // 获取所有用户
    public List<User> getAllUsers() {
        return new ArrayList<>(userDatabase.values());
    }

    // 根据ID获取用户
    public User getUserById(Integer id) {
        return userDatabase.get(id);
    }

    // 创建新用户
    public User createUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("用户信息不能为空");
        }

        // 生成新ID
        Integer newId = idCounter.getAndIncrement();
        user.setId(newId);

        // 存储用户
        userDatabase.put(newId, user);

        System.out.println("创建用户成功: " + user);
        return user;
    }

    // 更新用户
    public User updateUser(Integer id, User updatedUser) {
        if (!userDatabase.containsKey(id)) {
            return null; // 用户不存在
        }

        // 确保ID一致
        updatedUser.setId(id);

        // 更新用户信息
        userDatabase.put(id, updatedUser);

        System.out.println("更新用户成功: " + updatedUser);
        return updatedUser;
    }

    // 删除用户
    public boolean deleteUser(Integer id) {
        User removedUser = userDatabase.remove(id);
        if (removedUser != null) {
            System.out.println("删除用户成功, ID: " + id);
            return true;
        } else {
            System.out.println("删除用户失败, 用户不存在, ID: " + id);
            return false;
        }
    }

    // 检查邮箱是否已存在
    public boolean isEmailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        return userDatabase.values().stream()
                .anyMatch(user -> email.equals(user.getEmail()));
    }

    // 根据邮箱查找用户
    public User findUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        return userDatabase.values().stream()
                .filter(user -> email.equals(user.getEmail()))
                .findFirst()
                .orElse(null);
    }

    // 获取用户数量
    public int getUserCount() {
        return userDatabase.size();
    }

    // 内部添加用户方法（用于初始化）
    private void addUser(User user) {
        userDatabase.put(user.getId(), user);
    }
}