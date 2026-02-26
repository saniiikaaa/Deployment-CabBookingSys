package com.user.dto;

import com.user.model.Role;
import java.util.Set;

public class UserRegisterRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private String vehicleNumber;
    private String carName;
    private String location;
    // Optional: allow client to send roles; service will still ensure USER
    private Set<Role> roles;

    public UserRegisterRequest() {}

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getCarName() { return carName; }
    public String getLocation() { return location; }
    public Set<Role> getRoles() { return roles; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setCarName(String carName) { this.carName = carName; }
    public void setLocation(String location) { this.location = location; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }
}