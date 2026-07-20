package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.LoginRequestDto;
import com.example.pgmanagement.pg.dto.LoginResponseDto;
import com.example.pgmanagement.pg.dto.ResetPasswordRequestDto;
import com.example.pgmanagement.pg.security.CustomUserDetails;
import com.example.pgmanagement.pg.security.JwtUtil;
import com.example.pgmanagement.pg.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomerService customerService;

    // Constructor Injection
    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, CustomerService customerService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.customerService = customerService;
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

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @RequestParam String email,
            HttpServletRequest request) {
        
        // Build base application URL dynamically
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();
        String appUrl = scheme + "://" + serverName + ":" + serverPort + contextPath + "/";
        
        customerService.sendForgotPasswordOtp(email, appUrl);
        return ResponseEntity.ok(ApiResponse.success("OTP sent to your registered email address.", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDto resetRequest) {
        customerService.resetPasswordWithOtp(
                resetRequest.getEmail(),
                resetRequest.getOtp(),
                resetRequest.getNewPassword()
        );
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully. You can now login with your new password.", null));
    }
}
