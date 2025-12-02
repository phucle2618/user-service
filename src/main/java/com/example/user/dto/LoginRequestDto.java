package com.example.user.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequestDto {
    
    @NotBlank(message = "email is not blank")
    private String email;

    @NotBlank(message = "password is not blank")
    private String password;

    public LoginRequestDto(){}
    public LoginRequestDto(String email, String password){
        this.email = email;
        this.password = password;
    }

    public String getEmail() {return email;}
    public void setUserId(String email) {this.email = email;}

    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}
}

