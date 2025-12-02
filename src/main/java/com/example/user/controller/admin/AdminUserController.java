package com.example.user.controller.admin;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user.dto.AdminLoginRequestDto;
import com.example.user.dto.AdminLoginResponseDto;
import com.example.user.dto.UserRequestDto;
import com.example.user.dto.UserResponseDto;
import com.example.user.security.JwtUtil;
import com.example.user.security.PasswordUtil;
import com.example.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin")
public class AdminUserController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AdminUserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public AdminLoginResponseDto login(@Valid @RequestBody AdminLoginRequestDto request) {
        String username = request.getUsername();
        String password = request.getPassword();
        
        Map<String, Object> user = userService.sqlGetAdmin(username);
        String passwordHash = (String) user.get("password_hash");
        long id = (long) user.get("admin_id");
        
        String role = "ADMIN";
        boolean isMatch = PasswordUtil.matches(password, passwordHash);
        
        if(isMatch) {
            String token = jwtUtil.generateToken(request.getUsername(), role, id);
            return new AdminLoginResponseDto(token);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }

    @GetMapping("/getUser/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public UserResponseDto getUserById(@PathVariable long id) {
        return userService.getUserById(id);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto editUserByAdmin(@PathVariable Long id, @RequestBody @Valid UserRequestDto userRequestDto) {
        int rows = userService.updateUserByAdmin(id, userRequestDto);
        if (rows > 0) {
            return userService.getUserById(id);
        } else {
            throw new RuntimeException("Update failed or user not found");
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        
        int rows = userService.deleteUserById(id);
            if (rows > 0) {
                return "Deleted user";
            } else {
                throw new RuntimeException("Update failed or user not found");
        }

    }

}