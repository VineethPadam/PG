package com.example.pgmanagement.pg.dto;

/**
 * DTO for the login response.
 * Returns the JWT token along with user identity information.
 */
public class LoginResponseDto {

    private String token;
    private String username;
    private String role;

    // ───────────────────────── Constructors ─────────────────────────

    public LoginResponseDto() {
    }

    public LoginResponseDto(String token, String username, String role) {
        this.token = token;
        this.username = username;
        this.role = role;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // ───────────────────────── toString ─────────────────────────

    @Override
    public String toString() {
        return "LoginResponseDto{" +
                "token='" + token + '\'' +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
