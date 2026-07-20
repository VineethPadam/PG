package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.FoodMenuRequestDto;
import com.example.pgmanagement.pg.dto.FoodMenuResponseDto;
import com.example.pgmanagement.pg.service.FoodMenuService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/food-menu")
@PreAuthorize("hasRole('ADMIN')")
public class AdminFoodMenuController {

    private final FoodMenuService foodMenuService;

    public AdminFoodMenuController(FoodMenuService foodMenuService) {
        this.foodMenuService = foodMenuService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FoodMenuResponseDto>> createOrUpdateMenuItem(@Valid @RequestBody FoodMenuRequestDto dto) {
        FoodMenuResponseDto responseDto = foodMenuService.createOrUpdateMenuItem(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Menu item saved successfully", responseDto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodMenuResponseDto>>> getFullMenu() {
        List<FoodMenuResponseDto> menu = foodMenuService.getFullWeekMenu();
        return ResponseEntity.ok(new ApiResponse<>(true, "Full menu retrieved", menu));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMenuItem(@PathVariable Long id) {
        foodMenuService.deleteMenuItem(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Menu item deleted", null));
    }
}
