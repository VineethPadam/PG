package com.example.pgmanagement.pg.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for incoming login requests.
 * Contains username and password with validation constraints.
 */
public class LoginRequestDto {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    // ───────────────────────── Constructors ─────────────────────────

    public LoginRequestDto() {
    }

    public LoginRequestDto(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // ───────────────────────── toString ─────────────────────────

    @Override
    public String toString() {
        return "LoginRequestDto{" +
                "username='" + username + '\'' +
                '}';
    }
}
