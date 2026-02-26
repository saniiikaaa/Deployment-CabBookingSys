package com.user.dto;

import com.user.model.Role;

public class RoleChangeRequest {
    private Role role;

    public RoleChangeRequest() {}

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}