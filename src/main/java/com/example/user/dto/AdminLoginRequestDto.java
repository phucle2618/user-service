package com.example.user.dto;

import jakarta.validation.constraints.NotBlank;

public class AdminLoginRequestDto {
    
    @NotBlank(message = "username is not blank")
    private String username;

    @NotBlank(message = "password is not blank")
    private String password;

    public AdminLoginRequestDto(){}
    public AdminLoginRequestDto(String username, String password){
        this.username = username;
        this.password = password;
    }

    public String getUsername() {return username;}
    public void setUserId(String username) {this.username = username;}

    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}
}

