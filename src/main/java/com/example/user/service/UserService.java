package com.example.user.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.example.user.dto.UserRequestDto;
import com.example.user.dto.UserResponseDto;
import com.example.user.dto.UserSignUpDto;
import com.example.user.security.PasswordUtil;

@Service
public class UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final JdbcTemplate jdbcTemplate;

    public UserService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UserResponseDto getUserById(Long id) {
        String sql = "SELECT user_id, email, phone, full_name, address, status FROM users WHERE id = ?";

        return jdbcTemplate.query(sql, new Object[]{id}, rs -> {
            if (rs.next()) {
                return mapToUserResponseDto(rs);
            } else {
                // TODO define exception
                return mapToUserResponseDto(rs);
                // throw new UserNotFoundException("User with ID " + id + " not found");
            }
        });
    }
    
    private UserResponseDto mapToUserResponseDto(ResultSet rs) throws SQLException {
        UserResponseDto dto = new UserResponseDto();
        dto.setUserId(rs.getLong("user_id"));
        dto.setEmail(rs.getString("email"));
        dto.setPhone(rs.getString("phone"));
        dto.setFullName(rs.getString("full_name"));
        dto.setAddress(rs.getString("address"));
        dto.setStatus(rs.getBoolean("status"));
        return dto;
    }

    public void userSignUp(UserSignUpDto userSignUpDto) {
        String sqlCheck = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sqlCheck, Integer.class, userSignUpDto.getEmail());
        if (count != null && count > 0) {
            throw new IllegalArgumentException("Email already exist!!");
        }

        String hashedPassword = PasswordUtil.encodePassword(userSignUpDto.getPasswordHash());
        String sql = "INSERT INTO users (user_id, email, phone, full_name, address, status, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, 
            userSignUpDto.getUserId(), 
            userSignUpDto.getEmail(), 
            userSignUpDto.getPhone(), 
            userSignUpDto.getFullName(), 
            userSignUpDto.getAddress(), 
            userSignUpDto.getStatus(), 
            hashedPassword);
    }

    public Map<String, Object> sqlGetUser(String email) {
        String sql = "SELECT password_hash, id FROM users WHERE email = ?";
        Map<String, Object> user = jdbcTemplate.queryForMap(sql, email);
        return user;
    }

    public Map<String, Object> sqlGetAdmin(String username) {
        String sql = "SELECT password_hash, admin_id, status FROM admins WHERE username = ?";
        Map<String, Object> user = jdbcTemplate.queryForMap(sql, username);
        return user;
    }

   
    public int updateUserByAdmin(Long userId, UserRequestDto dto) {
        String sql = "UPDATE users SET phone = ?, full_name = ?, address = ?, status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, dto.getPhone(), dto.getFullName(), dto.getAddress(), dto.getStatus(), userId);
    }

    public int updateUserBySelf(Long userId, UserRequestDto dto) {
        String sql = "UPDATE users SET full_name = ?, address = ? WHERE id = ?";
        return jdbcTemplate.update(sql, dto.getFullName(), dto.getAddress(), userId);
    }

    public int deleteUserById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public int activeUser(String email) {
        // Update status user trong DB
        String sql = "UPDATE users SET status = 'ACTIVE' WHERE email = ?";
        return jdbcTemplate.update(sql, email);
    }
}

