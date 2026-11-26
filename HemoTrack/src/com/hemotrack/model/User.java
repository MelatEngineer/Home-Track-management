package com.hemotrack.model;

/**
 * Represents an application login account for demonstration access.
 */
public class User {
    private String username;
    private String password;
    private String role;
    private String fullName;
    private String staffId;

    public User(String username, String password, String role,
                String fullName, String staffId) throws HemoTrackException {
        setUsername(username);
        setPassword(password);
        setRole(role);
        setFullName(fullName);
        setStaffId(staffId);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) throws HemoTrackException {
        if (username == null || username.trim().isEmpty()) {
            throw new HemoTrackException("Username cannot be empty.");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) throws HemoTrackException {
        if (password == null || password.isEmpty()) {
            throw new HemoTrackException("Password cannot be empty.");
        }
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) throws HemoTrackException {
        if (role == null || role.trim().isEmpty()) {
            throw new HemoTrackException("User role cannot be empty.");
        }
        this.role = role.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws HemoTrackException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new HemoTrackException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = (staffId == null) ? "" : staffId.trim();
    }
}
