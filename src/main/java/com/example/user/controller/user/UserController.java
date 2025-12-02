package com.example.user.controller.user;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.user.dto.LoginRequestDto;
import com.example.user.dto.LoginResponseDto;
import com.example.user.dto.UserRequestDto;
import com.example.user.dto.UserResponseDto;
import com.example.user.dto.UserSignUpDto;
import com.example.user.security.JwtUtil;
import com.example.user.security.PasswordUtil;
import com.example.user.service.UserService;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signUpUser(@RequestBody UserSignUpDto userSignUpDto) {
        try {
            userService.userSignUp(userSignUpDto);
            return ResponseEntity.ok("User created successfully!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        String email = request.getEmail();
        String password = request.getPassword();
        
        Map<String, Object> user = userService.sqlGetUser(email);
        String passwordHash = (String) user.get("password_hash");
        long id = (long) user.get("id");

        String role = "USER";
        boolean isMatch = PasswordUtil.matches(password, passwordHash);
        
        if(isMatch) {
            String token = jwtUtil.generateToken(request.getEmail(), role, id);
            return new LoginResponseDto(token);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public UserResponseDto getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        // get token from header
        String token = authHeader.replace("Bearer ", "");
        // extract user id
        Long userId = jwtUtil.extractUserId(token);
        // get user's infomation from DB
        return userService.getUserById(userId);
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public UserResponseDto editCurrentUser(@RequestHeader("Authorization") String authHeader,
                                        @RequestBody @Valid UserRequestDto userRequestDto) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        int rows = userService.updateUserBySelf(userId, userRequestDto);
        if (rows > 0) {
            return userService.getUserById(userId);
        } else {
            throw new RuntimeException("Update failed or user not found");
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        try {
            String email = jwtUtil.extractUsername(token);
            Boolean isTokenExpired = jwtUtil.isTokenExpired(token);

            if (isTokenExpired)  throw new JwtException("Token is Expired");
            int rows = userService.activeUser(email);

            return rows > 0 ? ResponseEntity.ok("Email verified successfully")
                            : ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        } catch (JwtException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired token");
        }
    }

}
