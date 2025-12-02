package com.example.user.dto;

public class UserRequestDto {
    private String phone;
    private String fullName;
    private String address;
    private String status;

    public UserRequestDto(){}
    public UserRequestDto(String phone, String fullName, String address, String status){
        this.phone = phone;
        this.fullName = fullName;
        this.address = address;
        this.status = status;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
