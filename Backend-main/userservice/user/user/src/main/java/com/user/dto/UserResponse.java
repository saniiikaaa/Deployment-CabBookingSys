package com.user.dto;

import com.user.model.Role;
import java.util.Set;

public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private Set<Role> roles;

    public UserResponse() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Set<Role> getRoles() { return roles; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }
}