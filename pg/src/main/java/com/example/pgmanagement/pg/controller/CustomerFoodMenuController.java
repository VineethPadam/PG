package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.FoodMenuResponseDto;
import com.example.pgmanagement.pg.service.FoodMenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/customer/food-menu")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerFoodMenuController {

    private final FoodMenuService foodMenuService;

    public CustomerFoodMenuController(FoodMenuService foodMenuService) {
        this.foodMenuService = foodMenuService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodMenuResponseDto>>> getFullMenu() {
        List<FoodMenuResponseDto> menu = foodMenuService.getFullWeekMenu();
        return ResponseEntity.ok(new ApiResponse<>(true, "Full menu retrieved", menu));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<FoodMenuResponseDto>>> getTodaysMenu() {
        String today = LocalDate.now().getDayOfWeek().name();
        List<FoodMenuResponseDto> menu = foodMenuService.getMenuByDay(today);
        return ResponseEntity.ok(new ApiResponse<>(true, "Today's menu retrieved", menu));
    }
}
