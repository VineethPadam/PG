package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.FoodMenuRequestDto;
import com.example.pgmanagement.pg.dto.FoodMenuResponseDto;

import java.util.List;

public interface FoodMenuService {
    FoodMenuResponseDto createOrUpdateMenuItem(FoodMenuRequestDto requestDto);
    List<FoodMenuResponseDto> getMenuByDay(String dayOfWeek);
    List<FoodMenuResponseDto> getFullWeekMenu();
    void deleteMenuItem(Long id);
}
