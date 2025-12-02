package com.example.user.dto;

public class AdminLoginResponseDto {
    private final String token;

    public AdminLoginResponseDto(String token){
        this.token = token;
    }

    public String getToken() {return token;}
}
