package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.LoginRequestDto;
import com.example.pgmanagement.pg.dto.LoginResponseDto;
import com.example.pgmanagement.pg.security.CustomUserDetails;
import com.example.pgmanagement.pg.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
-
 
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    // Constructor Injection
    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(
            @Valid @RequestBody LoginRequestDto loginRequest) {

         
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // 2. Extract the authenticated user details
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // 3. Generate JWT token with username and role
        String token = jwtUtil.generateToken(
                userDetails.getUsername(),
                userDetails.getRole()
        );

        // 4. Build the response DTO
        LoginResponseDto responseDto = new LoginResponseDto(
                token,
                userDetails.getUsername(),
                userDetails.getRole()
        );

        // 5. Return wrapped in ApiResponse
        return ResponseEntity.ok(
                ApiResponse.success("Login successful", responseDto)
        );
    }
}
