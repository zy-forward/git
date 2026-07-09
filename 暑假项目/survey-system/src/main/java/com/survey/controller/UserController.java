package com.survey.controller;

import com.survey.common.Constants;
import com.survey.common.Result;
import com.survey.dto.ChangePasswordDTO;
import com.survey.dto.LoginDTO;
import com.survey.dto.RegisterDTO;
import com.survey.dto.UpdateProfileDTO;
import com.survey.entity.User;
import com.survey.security.JwtUtils;
import com.survey.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    // 游客ID自增计数器（使用负数区分正式用户）
    private static final AtomicLong guestIdCounter = new AtomicLong(-1);

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterDTO dto) {
        User user = userService.register(dto);
        return Result.success(user);
    }

    /**
     * 用户登录，返回token和用户信息
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        Map<String, Object> data = userService.login(dto);
        return Result.success(data);
    }

    /**
     * 游客登录，生成临时GUEST角色JWT（24小时有效）
     */
    @PostMapping("/guest-login")
    public Result<Map<String, Object>> guestLogin(HttpServletRequest request) {
        Long guestId = guestIdCounter.getAndDecrement();
        String guestName = "guest_" + Math.abs(guestId);

        // 生成24小时有效的游客token
        String token = jwtUtils.generateToken(guestId, guestName, Constants.ROLE_GUEST,
                Constants.GUEST_TOKEN_EXPIRATION);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", guestId);
        data.put("username", guestName);
        data.put("role", Constants.ROLE_GUEST);
        data.put("nickname", "游客");
        return Result.success(data);
    }

    /**
     * 获取当前用户信息（从request属性获取userId）
     */
    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserById(userId);
        // 不返回密码字段
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 修改个人信息（昵称）
     */
    @PutMapping("/profile")
    public Result<User> updateProfile(@Valid @RequestBody UpdateProfileDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User updated = userService.updateProfile(userId, dto);
        updated.setPassword(null);
        return Result.success(updated);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.changePassword(userId, dto);
        return Result.success();
    }

    // ========== 管理员接口 ==========

    /**
     * 获取所有用户列表（管理员）
     */
    @GetMapping("/list")
    public Result<java.util.List<User>> listAllUsers(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(role)) {
            throw new RuntimeException("无权访问");
        }
        java.util.List<User> users = userService.getAllUsers();
        // 不返回密码
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    /**
     * 删除用户（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(role)) {
            throw new RuntimeException("无权操作");
        }
        if (id.equals(request.getAttribute("userId"))) {
            throw new RuntimeException("不能删除自己");
        }
        // 检查目标用户是否是管理员
        User targetUser = userService.getUserById(id);
        if (targetUser != null && Constants.ROLE_ADMIN.equals(targetUser.getRole())) {
            throw new RuntimeException("不能删除管理员账号");
        }
        userService.deleteUser(id);
        return Result.success();
    }

    /**
     * 重置用户密码（管理员）
     */
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(role)) {
            throw new RuntimeException("无权操作");
        }
        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }
        userService.resetPassword(id, newPassword);
        return Result.success();
    }
}
