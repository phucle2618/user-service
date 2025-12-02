package com.example.user.dto;

public class UserSignUpDto {
    private Long userId;
    private String email;
    private String phone;
    private String fullName;
    private String address;
    private Boolean status;
    private String passwordHash;
    
    public UserSignUpDto(){}
    public UserSignUpDto(long userId, String email, String phone, String fullName, String address, Boolean status, String passwordHash) {
        this.userId = userId;
        this.email = email;
        this.phone = phone;
        this.fullName = fullName;
        this.address = address;
        this.status = status;
        this.passwordHash = passwordHash;
    }
    
    public Long getUserId() {return userId;}
    public void setUserId(Long userId) {this.userId = userId;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
